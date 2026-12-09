package com.starfantasy.slashart.specialeffects;

import com.starfantasy.slashart.config.CarveMyFormsConfig;
import com.starfantasy.slashart.config.BearTheirNamesConfig;
import com.starfantasy.slashart.entity.CarvedSwordEntity;
import com.starfantasy.slashart.registry.*;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.art.BearTheirNames;
import com.starfantasy.slashart.mechanic.CarvePlungePattern;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class CarveMyForms {
    public static final int BLUE=0, PURPLE=1, GREEN=2;
    public static final int BUFF_TICKS=51;
    private record Mark(LivingEntity user, ItemStack blade, int kind) {}
    private record HitKey(ItemStack blade, ResourceLocation combo, long actionTime) {}
    private record Pending(Mark mark, Vec3 target) {}
    private record Landing(LivingEntity user, ItemStack blade, ServerLevel level, Vec3 position,float yaw,int color) {}
    private static final List<Landing> LANDINGS=new ArrayList<>();
    private static final ThreadLocal<Deque<ArtAttempt>> TRANSITIONS=ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<Deque<ArtAttempt>> ARTS=ThreadLocal.withInitial(ArrayDeque::new);
    private static final class ArtAttempt {
        final LivingEntity user; final ISlashBladeState state; final ItemStack blade;
        boolean committed;
        ArtAttempt(LivingEntity user,ISlashBladeState state){this.user=user;this.state=state;blade=user.getMainHandItem();}
    }
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static final List<Pending> PENDING=new ArrayList<>();
    private static int scriptedDamage;
    public static final class State {
        public final LivingEntity user;
        public final ServerLevel level;
        public final CarvedSwordEntity[] ground=new CarvedSwordEntity[3], carried=new CarvedSwordEntity[3];
        final LinkedHashSet<HitKey> consumed=new LinkedHashSet<>();
        ItemStack recalledBlade=ItemStack.EMPTY;
        ItemStack plungeBlade=ItemStack.EMPTY;
        State(LivingEntity user) { this.user=user;level=(ServerLevel)user.level(); }
    }
    public static State state(LivingEntity user) {
        var previous=STATES.get(user.getUUID());
        if(previous!=null && previous.user==user && previous.level==user.level())return previous;
        if(previous!=null) clear(previous);
        var value=new State(user);STATES.put(user.getUUID(),value);return value;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hit(SlashBladeEvent.HitEvent event) {
        var user=event.getUser();
        var blade=event.getBlade();
        var nativeState=event.getSlashBladeState();
        if(event.isCanceled() || scriptedDamage>0 || nativeState==null || user.getMainHandItem()!=blade
                || !eligible(user,nativeState) || event.getTarget()==user || user.isAlliedTo(event.getTarget()))return;
        ResourceLocation combo=nativeState.getComboSeq();
        int kind=switch(combo.toString()) {
            case "slashblade:combo_c" -> GREEN;
            case "slashblade:combo_a4", "slashblade:combo_a5ex" -> BLUE;
            default -> -1;
        };
        if(kind<0)return;
        State s=state(user);
        if(!s.consumed.add(new HitKey(blade,combo,nativeState.getLastActionTime())))return;
        while(s.consumed.size()>32)s.consumed.remove(s.consumed.iterator().next());
        PENDING.add(new Pending(new Mark(user,blade,kind),spawnPosition(user,kind)));
    }
    public static Vec3 spawnPosition(LivingEntity user,int kind) {
        float offset=kind==GREEN?60:kind==BLUE?-60:0;
        return user.position().add(Vec3.directionFromRotation(0,user.getYRot()+offset).scale(5));
    }
    private static boolean eligible(LivingEntity user,ISlashBladeState blade) {
        return user instanceof Player player && player.experienceLevel>=CSASpecialEffectRegistry.CARVE_MY_FORMS.get().getRequestLevel()
            && !user.level().isClientSide() && user.isAlive() && !user.isRemoved()
            && user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null)==blade
            && !blade.isBroken() && !blade.isSealed() && blade.hasSpecialEffect(CSASpecialEffectRegistry.CARVE_MY_FORMS.getId());
    }
    public static void beginArt(LivingEntity user,ISlashBladeState blade) {
        if(!user.level().isClientSide())ARTS.get().push(new ArtAttempt(user,blade));
    }
    public static void endArt(LivingEntity user,ISlashBladeState blade,boolean success) {
        if(user.level().isClientSide())return;
        var stack=ARTS.get();if(stack.isEmpty())return;
        ArtAttempt attempt=stack.pop();if(stack.isEmpty())ARTS.remove();
        if(!success||attempt.user!=user||attempt.state!=blade||!attempt.committed||user.getMainHandItem()!=attempt.blade
                ||!eligible(user,blade)||BearTheirNames.isSuperActive(user))return;
        PENDING.add(new Pending(new Mark(user,attempt.blade,PURPLE),spawnPosition(user,PURPLE)));
    }
    public static void beginTransition(LivingEntity user,ISlashBladeState blade) {
        if(!user.level().isClientSide())TRANSITIONS.get().push(new ArtAttempt(user,blade));
    }
    public static void transitionWritten(ISlashBladeState blade) {
        var stack=TRANSITIONS.get();if(!stack.isEmpty()&&stack.peek().state==blade)stack.peek().committed=true;
    }
    public static void endTransition(LivingEntity user,ISlashBladeState blade,boolean success) {
        if(user.level().isClientSide())return;
        var stack=TRANSITIONS.get();if(stack.isEmpty())return;
        var transition=stack.pop();if(stack.isEmpty())TRANSITIONS.remove();
        if(success&&transition.committed)comboCommitted(user,blade);
    }
    public static void comboCommitted(LivingEntity user,ISlashBladeState blade) {
        if(user.level().isClientSide())return;
        var stack=ARTS.get();
        if(!stack.isEmpty()&&stack.peek().user==user&&stack.peek().state==blade
                &&!blade.getComboSeq().equals(new ResourceLocation("slashblade","none")))stack.peek().committed=true;
        if(!eligible(user,blade))return;
        State s=state(user);String combo=blade.getComboSeq().toString();
        if(combo.equals("slashblade:aerial_cleave"))s.plungeBlade=user.getMainHandItem();
        else if(combo.equals("slashblade:aerial_cleave_landing")) {
            boolean armed=s.plungeBlade==user.getMainHandItem();s.plungeBlade=ItemStack.EMPTY;
            if(armed&&user.onGround())LANDINGS.add(new Landing(user,user.getMainHandItem(),s.level,user.position(),user.getYRot(),blade.getColorCode()));
        } else if(!combo.equals("slashblade:aerial_cleave_loop"))s.plungeBlade=ItemStack.EMPTY;
    }
    private static void sustain(LivingEntity user,int kind) {
        for(var buff:CarveMyFormsConfig.effects(kind)){
            var effect=user.getEffect(buff.type());
            if(effect==null||effect.getAmplifier()<buff.amplifier()||effect.getAmplifier()==buff.amplifier()&&effect.getDuration()<=1)
                user.addEffect(new MobEffectInstance(buff.type(),BUFF_TICKS,buff.amplifier(),false,false,true));
        }
    }
    public static CarvedSwordEntity summon(LivingEntity user,int kind,Vec3 target) {
        State s=state(user);discard(s.ground[kind]);
        var hit=s.level.clip(new ClipContext(target.add(0,1,0),target.add(0,-64,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,user));
        Vec3 ground=hit.getType()==HitResult.Type.MISS?target:hit.getLocation();
        CarvedSwordEntity sword=CSAEntityRegistry.CARVED_SWORD.get().create(s.level);
        sword.configure(user,kind,ground);
        if(s.level.addFreshEntity(sword)) {
            s.ground[kind]=sword;
            s.level.playSound(null,ground.x,ground.y,ground.z,CSASoundRegistry.DEFIER_THORN_SWORD_FALL.get(),
                net.minecraft.sounds.SoundSource.PLAYERS,1F,1.5F);
        }
        return sword;
    }
    public static float scaledDamage(LivingEntity user,double multiplier) {
        return (float)DamageScalingHelper.applyGlobalDamageMultipliers(user,user.getAttributeValue(Attributes.ATTACK_DAMAGE)*multiplier);
    }
    public static void areaDamage(LivingEntity user,Vec3 center,double radius,float damage) {
        if(!(user.level() instanceof ServerLevel level)||damage<=0)return;
        var predicate=TargetSelector.getAreaAttackPredicate(0);
        var targets=level.getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),
                e->e!=user&&e.isAlive()&&!user.isAlliedTo(e)&&predicate.test(user,e));
        scriptedDamage++;
        try { for(var e:targets) {
            var box=e.getBoundingBox();
            Vec3 closest=new Vec3(net.minecraft.util.Mth.clamp(center.x,box.minX,box.maxX),net.minecraft.util.Mth.clamp(center.y,box.minY,box.maxY),net.minecraft.util.Mth.clamp(center.z,box.minZ,box.maxZ));
            if(closest.distanceToSqr(center)<=radius*radius) AttackManager.doAttackWith(user instanceof Player p?level.damageSources().playerAttack(p):level.damageSources().mobAttack(user),damage,e,true,true);
        }} finally {scriptedDamage--;}
    }
    public static int recalledCount(LivingEntity user) {
        var s=STATES.get(user.getUUID());if(s==null||s.user!=user||s.recalledBlade!=user.getMainHandItem())return 0;
        int count=0;for(var sword:s.carried)if(live(sword,s.level.getGameTime()))count++;return count;
    }
    public static int recall(LivingEntity user) {
        State s=state(user);int count=0;long now=s.level.getGameTime();
        for(int k=0;k<3;k++)if(live(s.ground[k],now)&&s.ground[k].distanceToSqr(user)<=24*24) {
            discard(s.carried[k]);s.carried[k]=s.ground[k];s.ground[k]=null;s.carried[k].recall();count++;
            sustain(user,k);
        }
        s.recalledBlade=user.getMainHandItem();return count;
    }
    public static void extendRecalled(LivingEntity user) {var s=state(user);for(var sword:s.carried)if(live(sword,s.level.getGameTime()))sword.expires+=60;}
    public static boolean consume(LivingEntity user,int kind) {
        State s=state(user);var sword=s.carried[kind];if(!live(sword,s.level.getGameTime()))return false;
        s.carried[kind]=null;discard(sword);
        int duration=BearTheirNamesConfig.RECALLED_BUFF_DURATION.get();
        if(duration>0)for(var buff:BearTheirNamesConfig.effects(kind))
            user.addEffect(new MobEffectInstance(buff.type(),duration,buff.amplifier(),false,false,true));
        return true;
    }
    public static boolean live(CarvedSwordEntity sword,long now) {return sword!=null&&!sword.isRemoved()&&now<sword.expires;}
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        var pending=List.copyOf(PENDING);PENDING.clear();
        for(var p:pending)if(p.mark.user.isAlive()&&!p.mark.user.isRemoved()&&p.mark.user.getMainHandItem()==p.mark.blade)summon(p.mark.user,p.mark.kind,p.target);
        var landings=List.copyOf(LANDINGS);LANDINGS.clear();
        for(var landing:landings)if(landing.user.isAlive()&&!landing.user.isRemoved()&&landing.user.level()==landing.level
                &&landing.user.getMainHandItem()==landing.blade) {
            float attack=scaledDamage(landing.user,1);
            int count=recall(landing.user);
            if(count>0){
                double diagonal=CarveMyFormsConfig.recallSize(count);
                Vec3 center=CarvePlungePattern.center(landing.position,landing.yaw,diagonal);
                scriptedDamage++;
                try{BearTheirNames.squareHit(landing.user,center,CarvePlungePattern.squareYaw(landing.yaw),
                    (float)(attack*CarveMyFormsConfig.recallDamage(count)),CarvePlungePattern.squareSide(diagonal));}
                finally{scriptedDamage--;}
                var visual=CSAEntityRegistry.CARVE_PLUNGE.get().create(landing.level);
                visual.configure(center,landing.level.getGameTime(),landing.yaw,(float)diagonal,landing.color);
                landing.level.addFreshEntity(visual);
                landing.level.playSound(null,center.x,center.y,center.z,CSASoundRegistry.DEFIER_THORN_SWORD_FALL.get(),net.minecraft.sounds.SoundSource.PLAYERS,1F,1F);
            }
        }
        for(State s:List.copyOf(STATES.values())) {
            if(!s.user.isAlive()||s.user.isRemoved()||s.user.level()!=s.level){clear(s);STATES.remove(s.user.getUUID(),s);continue;}
            long now=s.level.getGameTime();
            for(int k=0;k<3;k++) {
                var sword=s.ground[k];
                if(sword!=null) {
                    if(!live(sword,now)||sword.distanceToSqr(s.user)>24*24){discard(sword);s.ground[k]=null;}
                    else sustain(s.user,k);
                }
                sword=s.carried[k];
                if(sword!=null) {
                    if(!live(sword,now)||s.recalledBlade!=s.user.getMainHandItem()){discard(sword);s.carried[k]=null;}
                    else {sword.setPos(s.user.position());sustain(s.user,k);}
                }
            }
        }
    }
    private static void discard(CarvedSwordEntity e){if(e!=null&&!e.isRemoved())e.discard();}
    private static void clear(State s){for(var e:s.ground)discard(e);for(var e:s.carried)discard(e);}
    public static void clearRuntimeState(){for(var s:List.copyOf(STATES.values()))clear(s);STATES.clear();PENDING.clear();LANDINGS.clear();ARTS.remove();TRANSITIONS.remove();}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){STATES.clear();PENDING.clear();LANDINGS.clear();ARTS.remove();TRANSITIONS.remove();}
    private CarveMyForms() {}
}
