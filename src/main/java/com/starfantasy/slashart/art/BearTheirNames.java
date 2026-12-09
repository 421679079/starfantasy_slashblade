package com.starfantasy.slashart.art;

import com.starfantasy.slashart.config.BearTheirNamesConfig;
import com.starfantasy.slashart.entity.bear.BearBladeEntity;
import com.starfantasy.slashart.entity.BearSpinEffectEntity;
import com.starfantasy.slashart.entity.CinematicSlashEntity;
import com.starfantasy.slashart.mechanic.*;
import com.starfantasy.slashart.registry.*;
import com.starfantasy.slashart.specialeffects.CarveMyForms;
import java.util.*;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class BearTheirNames {
    public static final ResourceLocation ID=new ResourceLocation("star_fantasy","bear_their_names");
    public static final int SPEED_CHANGE=64, STRIKE=73, BURST=93, RELEASE=103;
    private static final Map<UUID,Cast> ACTIVE=new HashMap<>();
    public static ResourceLocation activate(LivingEntity user) {
        if(!SakuraEndArt.hasGround(user)||ACTIVE.containsKey(user.getUUID()))return ComboStateRegistry.NONE.getId();
        return CSAComboRegistry.BEAR_ENTRY.getId();
    }
    public static boolean permitsBurst(BearBladeEntity effect) {
        var cast=effect.casterId().map(ACTIVE::get).orElse(null);
        return cast!=null && cast.effect==effect && cast.valid();
    }
    public static void completeBurst(BearBladeEntity effect) {
        var cast=effect.casterId().map(ACTIVE::get).orElse(null);
        if(cast!=null&&cast.effect==effect)SlashArtRankHelper.setDisplayedRankLevel(cast.user,cast.postBurstRank);
    }
    public static boolean isActive(LivingEntity user){return ACTIVE.containsKey(user.getUUID());}
    public static boolean isNormalActive(LivingEntity user){var c=ACTIVE.get(user.getUUID());return c!=null&&!c.superMode&&!c.cancelled&&c.valid();}
    public static boolean isSuperActive(LivingEntity user){var c=ACTIVE.get(user.getUUID());return c!=null&&c.superMode&&c.valid();}
    public static void begin(LivingEntity user) {
        if(!(user.level() instanceof ServerLevel level)||!SakuraEndArt.hasGround(user)||isActive(user))return;
        var blade=user.getMainHandItem();var state=blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if(state==null||!ID.equals(state.getSlashArtsKey())||state.isBroken()||state.isSealed())return;
        boolean superMode=SlashArtRankHelper.getDisplayedRankLevel(user)+1e-6>=BearTheirNamesConfig.SUPER_REQUIRED_RANK.get()&&CarveMyForms.recalledCount(user)==3;
        var cast=new Cast(level,user,blade,superMode);ACTIVE.put(user.getUUID(),cast);
        if(superMode) {
            CarveMyForms.extendRecalled(user);
            CinematicArtMotion.lockMovement(user,2);
        }
        int cooldown=superMode?BearTheirNamesConfig.SUPER_COOLDOWN.get():BearTheirNamesConfig.COOLDOWN.get();
        SlashArtCooldownHelper.setCooldown(blade,level.getGameTime()+cooldown,cooldown);
    }
    public static boolean entryProtection(LivingEntity user) {var cast=ACTIVE.get(user.getUUID());return cast!=null&&cast.valid()&&!cast.started;}
    public static void cancelMotion(LivingEntity user) {var cast=ACTIVE.get(user.getUUID());if(cast!=null&&(!cast.superMode||cast.age()>=RELEASE))cast.cancelled=true;}
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e) {
        if(e.phase!=TickEvent.Phase.END)return;
        for(var cast:List.copyOf(ACTIVE.values())) {
            if(cast.cancelled||!cast.valid()){finish(cast);continue;}
            if(!cast.started) {
                if(cast.age()<0)continue;
                cast.started=true;
                CinematicArtMotion.play(cast.user,cast.superMode?CinematicArtMotion.BEAR_SLOW:CinematicArtMotion.BEAR_SPIN);
                if(cast.superMode) {
                    cast.effect=CSAEntityRegistry.BEAR_BLADE.get().create(cast.level);
                    cast.effect.start(cast.origin,cast.yaw,cast.user.getUUID(),!BearTheirNamesConfig.DESTROY_TERRAIN.get());
                    cast.effect.totalDamage=CarveMyForms.scaledDamage(cast.user,BearTheirNamesConfig.SUPER_DAMAGE.get());
                    cast.effect.hitCount=BearTheirNamesConfig.SUPER_HITS.get();
                    cast.level.addFreshEntity(cast.effect);
                    cast.level.playSound(null,cast.origin.x,cast.origin.y,cast.origin.z,CSASoundRegistry.BEAR_CAST.get(),SoundSource.PLAYERS,3,1);
                } else {
                    cast.damage=CarveMyForms.scaledDamage(cast.user,BearTheirNamesConfig.DAMAGE.get());
                    CinematicArtMotion.setInvulnerable(cast.user,false);
                    cast.spinEffect=CSAEntityRegistry.BEAR_SPIN.get().create(cast.level);
                    cast.spinEffect.configure(cast.origin,cast.start,cast.yaw,cast.size,cast.color);
                    cast.level.addFreshEntity(cast.spinEffect);
                }
            }
            long age=cast.age();
            if(cast.superMode) {
                int[] at={10,18,32};
                for(int k=0;k<3;k++)if(!cast.consumed[k]&&age>=at[k]){cast.consumed[k]=true;CarveMyForms.consume(cast.user,k);}
                if(!cast.fast&&age>=SPEED_CHANGE){cast.fast=true;CinematicArtMotion.play(cast.user,CinematicArtMotion.BEAR_FAST);}
                if(age>=RELEASE)CinematicArtMotion.unlockMovement(cast.user);
                if(age>=165||cast.cancelled)finish(cast);
            } else {
                while(cast.hits<BearSpinPattern.HITS&&age>=BearSpinPattern.FIRST_HIT+cast.hits) {
                    float yaw=BearSpinPattern.yaw(cast.yaw,cast.hits);
                    squareHit(cast.user,cast.origin,yaw,cast.damage/8,cast.size);
                    if((cast.hits&1)==0){
                        var ribbon=CinematicSlashEntity.circleVisual(cast.user,BearSpinPattern.yaw(cast.user.getYRot(),cast.hits)+180F-22.5F,cast.color);
                        cast.level.addFreshEntity(ribbon);
                    }
                    cast.hits++;
                    cast.spinEffect.commit(cast.hits);
                }
                if(age>=CinematicArtMotion.BEAR_SPIN.ticks()||cast.cancelled)finish(cast);
            }
        }
    }
    private static void finish(Cast c) {
        if(!ACTIVE.remove(c.user.getUUID(),c))return;
        if(c.effect!=null&&!c.effect.hasBurst())c.effect.discard();
        CinematicArtMotion.stopIfOwnedBy(c.user,CinematicArtMotion.BEAR_SLOW,CinematicArtMotion.BEAR_FAST,CinematicArtMotion.BEAR_SPIN);
    }
    public static void squareHit(LivingEntity user,Vec3 center,float yaw,float damage) {
        squareHit(user,center,yaw,damage,BearTheirNamesConfig.SQUARE_SIZE);
    }
    public static void squareHit(LivingEntity user,Vec3 center,float yaw,float damage,double size) {
        if(!(user.level() instanceof ServerLevel level)||damage<=0)return;
        double extent=size*.5*Math.sqrt(2);
        var bounds=new net.minecraft.world.phys.AABB(center.x-extent,center.y-.5,center.z-extent,center.x+extent,center.y+user.getBbHeight()+.5,center.z+extent);
        var predicate=mods.flammpfeil.slashblade.util.TargetSelector.getAreaAttackPredicate(0);
        var targets=level.getEntitiesOfClass(LivingEntity.class,bounds,e->e!=user&&e.isAlive()&&!user.isAlliedTo(e)&&predicate.test(user,e));
        for(var target:targets)if(squareIntersects(center,yaw,target.getBoundingBox(),size))
            mods.flammpfeil.slashblade.util.AttackManager.doAttackWith(user instanceof net.minecraft.world.entity.player.Player player?level.damageSources().playerAttack(player):level.damageSources().mobAttack(user),damage,target,true,true);
    }
    public static boolean squareIntersects(Vec3 center,float yaw,net.minecraft.world.phys.AABB box) {
        return squareIntersects(center,yaw,box,BearTheirNamesConfig.SQUARE_SIZE);
    }
    public static boolean squareIntersects(Vec3 center,float yaw,net.minecraft.world.phys.AABB box,double size) {
        double a=Math.toRadians(yaw),c=Math.cos(a),s=Math.sin(a),half=size*.5,extent=half*(Math.abs(c)+Math.abs(s));
        double x=(box.minX+box.maxX)/2-center.x,z=(box.minZ+box.maxZ)/2-center.z;
        double ex=(box.maxX-box.minX)/2,ez=(box.maxZ-box.minZ)/2;
        return Math.abs(x)<=extent+ex&&Math.abs(z)<=extent+ez
            &&Math.abs(x*c+z*s)<=half+ex*Math.abs(c)+ez*Math.abs(s)
            &&Math.abs(-x*s+z*c)<=half+ex*Math.abs(s)+ez*Math.abs(c);
    }
    public static void clearRuntimeState(){for(var c:List.copyOf(ACTIVE.values()))finish(c);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){ACTIVE.clear();}
    private static final class Cast {
        final ServerLevel level;final LivingEntity user;final ItemStack blade;final boolean superMode;
        final long start;final Vec3 origin;final boolean[] consumed=new boolean[3];
        final float yaw,size;final int color;
        final double postBurstRank;
        boolean started,fast,cancelled;int hits;float damage;BearBladeEntity effect;BearSpinEffectEntity spinEffect;
        Cast(ServerLevel level,LivingEntity user,ItemStack blade,boolean superMode){this.level=level;this.user=user;this.blade=blade;this.superMode=superMode;postBurstRank=BearTheirNamesConfig.POST_BURST_RANK.get();start=level.getGameTime()+1;origin=user.position();yaw=user.getYRot();size=(float)BearTheirNamesConfig.SQUARE_SIZE;color=blade.getCapability(ItemSlashBlade.BLADESTATE).map(s->s.getColorCode()).orElse(0x62DCFF);}
        long age(){return level.getGameTime()-start;}
        boolean valid(){return user.isAlive()&&!user.isRemoved()&&user.level()==level&&user.getMainHandItem()==blade
            &&blade.getCapability(ItemSlashBlade.BLADESTATE).map(s->!s.isBroken()&&!s.isSealed()&&ID.equals(s.getSlashArtsKey())
                &&(!started||cancelled||CinematicArtMotion.clip(s.getComboSeq())!=null)).orElse(false);}
    }
    private BearTheirNames() {}
}
