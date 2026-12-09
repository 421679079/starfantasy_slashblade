package com.starfantasy.slashart.mechanic;

import com.starfantasy.slashart.config.DayBreakConfig;
import com.starfantasy.slashart.mixin.LightWingsCollisionAccess;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.LightWingsStateMessage;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import com.starfantasy.slashart.util.HeldBladeState;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.library.vfx.StarFantasyVfx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class LightWingsFlight {
    public static final int DASH_TICKS=10, DASH_COOLDOWN=20, REENTRY_COOLDOWN=20;
    private static final Map<UUID,Flight> ACTIVE=new HashMap<>();
    private static final Map<UUID,Long> READY=new HashMap<>();
    private static final String REMAINDER="starfantasy_light_wings_durability_remainder";
    private static final Map<UUID,Snapshot> CLIENT=new HashMap<>();
    public record Snapshot(boolean active,long started,long dash,boolean held,int color) {}
    private static final class Flight {
        final ServerPlayer player;final ItemStack blade;final long started;
        long dash=-100,readyDash,lastDrain;boolean held;int color;double debt;
        final Map<UUID,Long> nextHit=new HashMap<>();
        Flight(ServerPlayer p){player=p;blade=p.getMainHandItem();started=now(p);lastDrain=started;color=HeldBladeState.resolve(p).getColorCode();
            debt=Math.max(0,Math.min(.999999,blade.getOrCreateTag().getDouble(REMAINDER)));}
        Snapshot snapshot(){return new Snapshot(true,started,dash,held,color);}
    }
    private LightWingsFlight() {}
    private static long now(Player p){return p.level().getGameTime();}
    private static long clock(ServerPlayer p){return p.server.overworld().getGameTime();}
    public static boolean eligible(Player p){
        var s=HeldBladeState.resolve(p);
        return s!=null&&!s.isBroken()&&!s.isSealed()&&s.getMaxDamage()>s.getDamage()
                &&s.hasSpecialEffect(CSASpecialEffectRegistry.LIGHT_WINGS.getId());
    }
    public static boolean active(Player p){return p.level().isClientSide?CLIENT.getOrDefault(p.getUUID(),OFF).active:ACTIVE.containsKey(p.getUUID());}
    private static final Snapshot OFF=new Snapshot(false,0,-100,false,0xFFFFFF);
    public static Snapshot snapshot(Player p){var f=ACTIVE.get(p.getUUID());return p.level().isClientSide?CLIENT.getOrDefault(p.getUUID(),OFF):f==null?OFF:f.snapshot();}
    public static void clientState(UUID id,Snapshot state){if(state.active)CLIENT.put(id,state);else CLIENT.remove(id);}
    public static void clearClientState(){CLIENT.clear();}
    public static boolean start(ServerPlayer p){
        if(active(p)||!p.isAlive()||p.isRemoved()||p.onGround()||p.isShiftKeyDown()||p.isPassenger()
                ||p.isInWaterOrBubble()||p.getAbilities().flying||p.isSpectator()||!eligible(p)
                ||p.experienceLevel<DayBreakConfig.LIGHT_WINGS_REQUIRED_LEVEL.get()
                ||clock(p)<READY.getOrDefault(p.getUUID(),Long.MIN_VALUE)
                ||SlashArtActionLock.isActionLocked(p))return false;
        var f=new Flight(p);if(!pay(f,DayBreakConfig.DURABILITY_PER_SECOND.get())){saveDebt(f);return false;}
        f.dash=f.started;f.readyDash=f.started+DASH_COOLDOWN;
        ACTIVE.put(p.getUUID(),f);p.stopUsingItem();p.startFallFlying();p.fallDistance=0;
        send(f);return true;
    }
    public static void toggle(ServerPlayer p){if(active(p))stop(p);else start(p);}
    public static boolean use(ServerPlayer p,boolean held){
        var f=ACTIVE.get(p.getUUID());if(f==null)return false;
        if(!valid(f)){stop(p);return false;}
        boolean rising=held&&!f.held;f.held=held;
        if(rising&&now(p)>=f.readyDash){
            if(!pay(f,DayBreakConfig.DURABILITY_PER_SECOND.get())){stop(p);return false;}
            f.dash=now(p);f.readyDash=f.dash+DASH_COOLDOWN;
        }
        send(f);return true;
    }
    public static boolean consume(ServerPlayer p,int cost){
        var s=HeldBladeState.resolve(p);if(s==null||s.isBroken())return false;
        int max=s.getMaxDamage();long damage=(long)s.getDamage()+cost;
        s.setDamage((int)Math.min(max,damage));
        if(damage>=max){s.setBroken(true);p.broadcastBreakEvent(net.minecraft.world.InteractionHand.MAIN_HAND);return false;}
        return true;
    }
    private static boolean pay(Flight f,double cost){
        double total=f.debt+cost;int whole=(int)Math.floor(total+1e-9);f.debt=Math.max(0,total-whole);
        return whole==0||consume(f.player,whole);
    }
    private static void saveDebt(Flight f){if(f.debt>1e-9)f.blade.getOrCreateTag().putDouble(REMAINDER,f.debt);else if(f.blade.hasTag())f.blade.getTag().remove(REMAINDER);}
    public static double speed(Snapshot s,double tick){
        double age=tick-s.dash;
        if(age>=0&&age<DASH_TICKS){double t=(age+1)/DASH_TICKS;return 2+3*t;}
        return s.held?3:2;
    }
    private static boolean valid(Flight f){return f.player.isAlive()&&!f.player.isRemoved()
            &&f.player.getMainHandItem()==f.blade&&eligible(f.player)&&!f.player.isPassenger()&&!f.player.isInWaterOrBubble();}
    public static void stop(ServerPlayer p){
        var f=ACTIVE.remove(p.getUUID());if(f==null)return;
        saveDebt(f);
        READY.put(p.getUUID(),clock(p)+REENTRY_COOLDOWN);
        p.stopFallFlying();p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        send(p,new Snapshot(false,f.started,f.dash,false,f.color));
    }
    public static boolean blocked(Player p,Vec3 velocity){
        var end=p.getBoundingBox().expandTowards(velocity);
        if(!p.level().hasChunksAt(net.minecraft.core.BlockPos.containing(end.minX,end.minY,end.minZ),
                net.minecraft.core.BlockPos.containing(end.maxX,end.maxY,end.maxZ)))return true;
        return ((LightWingsCollisionAccess)p).starFantasy$clipFlight(velocity).distanceToSqr(velocity)>1e-8;
    }
    public static void travel(Player p){
        Vec3 velocity=p.getLookAngle().normalize().scale(speed(snapshot(p),now(p)));
        p.setDeltaMovement(velocity);p.move(MoverType.SELF,velocity);p.fallDistance=0;p.calculateEntityAnimation(false);
        if((p.horizontalCollision||p.verticalCollision)&&p instanceof ServerPlayer server)stop(server);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.START||!(e.player instanceof ServerPlayer p))return;
        var f=ACTIVE.get(p.getUUID());if(f==null)return;
        if(!valid(f)||p.onGround()||blocked(p,p.getLookAngle().scale(speed(f.snapshot(),now(p))))){stop(p);return;}
        if(now(p)>f.lastDrain){
            f.lastDrain=now(p);
            if(!pay(f,DayBreakConfig.DURABILITY_PER_SECOND.get()/20D*(speed(f.snapshot(),now(p))>2?2:1))){stop(p);return;}
        }
        var s=HeldBladeState.resolve(p);if(s.getColorCode()!=f.color){f.color=s.getColorCode();send(f);}
        p.startFallFlying();p.fallDistance=0;p.setDeltaMovement(p.getLookAngle().scale(speed(f.snapshot(),now(p))));
        collideEnemies(f);
    }
    private static void collideEnemies(Flight f){
        var p=f.player;long time=now(p);
        f.nextHit.entrySet().removeIf(entry->entry.getValue()<=time);
        double boost=speed(f.snapshot(),time)>2?1.5D:1D;
        float damage=(float)DamageScalingHelper.applyGlobalDamageMultipliers(p,
                p.getAttributeValue(Attributes.ATTACK_DAMAGE)*DayBreakConfig.COLLISION_DAMAGE_MULTIPLIER.get()*boost);
        if(damage<=0)return;
        Vec3 center=p.getBoundingBox().getCenter();AABB area=new AABB(center,center).inflate(4);
        var attackable=TargetSelector.getAreaAttackPredicate(0);
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,area,
                target->target.isAlive()&&!target.isRemoved()&&target!=p&&!p.isAlliedTo(target)
                        &&(!(target instanceof Player other)||!other.isCreative()&&!other.isSpectator())
                        &&attackable.test(p,target))){
            if(!valid(f)||ACTIVE.get(p.getUUID())!=f)break;
            if(time<f.nextHit.getOrDefault(target.getUUID(),Long.MIN_VALUE))continue;
            boolean[] accepted={false};
            AttackManager.doManagedAttack(entity->accepted[0]=entity.hurt(p.damageSources().indirectMagic(p,p),damage),target,true,true);
            if(accepted[0]){
                f.nextHit.put(target.getUUID(),time+20);
                Vec3 hit=target.getBoundingBox().getCenter();
                StarFantasyVfx.swordExplosion(p,hit,2);
                p.serverLevel().playSound(null,hit.x,hit.y,hit.z,SoundEvents.GENERIC_EXPLODE,SoundSource.PLAYERS,1.4F,1F);
            }
        }
    }
    private static void send(Flight f){send(f.player,f.snapshot());}
    private static void send(ServerPlayer p,Snapshot s){
        if(p.connection==null)return;
        CSANetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new LightWingsStateMessage(p.getId(),p.getUUID(),s));
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer watcher&&e.getTarget() instanceof Player target){
            var f=ACTIVE.get(target.getUUID());if(f!=null)CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(()->watcher),new LightWingsStateMessage(target.getId(),target.getUUID(),f.snapshot()));
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)stop(p);READY.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)stop(p);}
    public static void clearRuntimeState(){ACTIVE.values().forEach(LightWingsFlight::saveDebt);ACTIVE.clear();READY.clear();}
}
