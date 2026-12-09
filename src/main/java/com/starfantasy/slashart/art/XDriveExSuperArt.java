package com.starfantasy.slashart.art;

import com.starfantasy.library.vfx.TimeStopOptions;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.config.XDriveExSuperSettings;
import com.starfantasy.slashart.entity.HeavenfallEffectEntity;
import com.starfantasy.slashart.entity.XDriveExSuperEntity;
import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import com.starfantasy.slashart.util.StarFantasyScreenShake;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class XDriveExSuperArt {
    public static final ResourceLocation ID = new ResourceLocation("star_fantasy", "x_drive_ex");
    public static final int WINDUP = 20, DASH = 10, SHEATH = 36, BURST = WINDUP + SHEATH, END = WINDUP + 49;
    public static final double DISTANCE = 10, CUT_RADIUS = 10, CUT_SCALE = .75 * 1.5 * 1.5;
    public static final int CUT_COUNT = 24, CUT_DURATION = 20, CUT_HEIGHT = 6;
    public static double cutBirth(int index) {
        return HeavenfallEffectEntity.CUTS.get(index % 12).birth() / 2.0 + (index / 12) * 10;
    }
    private static final Map<UUID, Cast> ACTIVE = new HashMap<>();
    private XDriveExSuperArt() {}

    public static ResourceLocation activate(LivingEntity user) {
        if (!user.onGround()) return ComboStateRegistry.NONE.getId();
        var tuning = AddonConfig.xDriveExSuper();
        if (SlashArtRankHelper.getDisplayedRankLevel(user) + 1e-6 < tuning.superRequiredRank())
            return CSAComboRegistry.X_DRIVE_EX_COMBO_B.getId();
        return CinematicArtMotion.X_DRIVE_WINDUP.id();
    }
    public static void begin(LivingEntity user) {
        if(!user.onGround())return;
        var tuning=AddonConfig.xDriveExSuper();
        if(SlashArtRankHelper.getDisplayedRankLevel(user)+1e-6<tuning.superRequiredRank())return;
        if (user.level() instanceof ServerLevel level && !ACTIVE.containsKey(user.getUUID())) {
            var blade = user.getMainHandItem();
            var state = blade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
            if (blade.isEmpty() || state == null || state.isBroken() || state.isSealed() || !ID.equals(state.getSlashArtsKey()))
                return;
            ACTIVE.put(user.getUUID(), new Cast(level, user, blade, tuning));
            CinematicArtMotion.lockMovement(user, 2);
            user.setDeltaMovement(Vec3.ZERO);
        }
    }
    public static boolean entryProtection(LivingEntity user) {
        var cast = ACTIVE.get(user.getUUID());
        return cast != null && cast.visual == null && cast.valid();
    }
    public static void cancelMotion(LivingEntity user) {
        var cast = ACTIVE.get(user.getUUID());
        if (cast == null || !CinematicArtMotion.canCancel(user)) return;
        if (cast.age() >= BURST) cast.burst();
        cast.cancelled = true;
        if (cast.visual != null) cast.visual.releasePose();
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        for (var cast : List.copyOf(ACTIVE.values())) {
            if (!cast.valid()) { finish(cast); continue; }
            if (cast.visual == null) {
                if (cast.level.getGameTime() < cast.started) continue;
                CinematicArtMotion.play(cast.user, CinematicArtMotion.X_DRIVE_WINDUP);
                cast.visual = new XDriveExSuperEntity(cast.level, cast.user, cast.origin, cast.yaw, cast.color, cast.tuning.burstRadius(), cast.started);
                cast.level.addFreshEntity(cast.visual);
                cast.startRadial();
                cast.level.playSound(null,cast.origin.x,cast.origin.y,cast.origin.z,CSASoundRegistry.SWORD_ATTACK_1.get(),SoundSource.PLAYERS,1F,1F);
                SlashArtCooldownHelper.setCooldown(cast.blade, cast.started - 1 + cast.tuning.cooldownTicks(), cast.tuning.cooldownTicks());
            }
            long age = cast.age();
            if (age >= WINDUP && !cast.rapid) {
                cast.rapid = true; cast.clearRadial();
                CinematicArtMotion.play(cast.user, CinematicArtMotion.X_DRIVE_RAPID);
                cast.level.playSound(null,cast.endpoint.x,cast.endpoint.y,cast.endpoint.z,
                        CSASoundRegistry.FIREFLY_SLASH_COMBO.get(),SoundSource.PLAYERS,3F,1F);
            }
            while (cast.cuts < CUT_COUNT
                    && age >= WINDUP + Math.ceil(cutBirth(cast.cuts))) {
                cast.cuts++; cast.damage(CUT_RADIUS, cast.totalDamage * .1F / CUT_COUNT, true);
            }
            if (age >= BURST) cast.burst();
            if (cast.cancelled || age >= END) finish(cast);
        }
    }
    private static void finish(Cast cast) {
        if (!ACTIVE.remove(cast.user.getUUID(), cast)) return;
        cast.clearRadial();
        if (cast.visual != null) {
            cast.visual.releasePose();
            if (!cast.burst) cast.visual.discard();
        }
        if (!cast.cancelled) CinematicArtMotion.stopIfOwnedBy(cast.user,CinematicArtMotion.X_DRIVE_WINDUP,CinematicArtMotion.X_DRIVE_RAPID);
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) { ACTIVE.clear(); }
    private static final class Cast {
        final ServerLevel level; final LivingEntity user; final ItemStack blade;
        final XDriveExSuperSettings.Tuning tuning; final long started; final Vec3 origin, endpoint;
        final float yaw, totalDamage; final int color; final UUID radialId = UUID.randomUUID();
        final List<ServerPlayer> recipients;
        XDriveExSuperEntity visual; int cuts; boolean rapid, burst, cancelled;
        Cast(ServerLevel level, LivingEntity user, ItemStack blade, XDriveExSuperSettings.Tuning tuning) {
            this.level=level; this.user=user; this.blade=blade; this.tuning=tuning;
            started=level.getGameTime()+1; origin=user.position(); yaw=user.getYRot();
            endpoint=origin.add(Vec3.directionFromRotation(0,yaw).scale(DISTANCE));
            color=blade.getCapability(ItemSlashBlade.BLADESTATE).map(s->s.getColorCode()).orElse(0x34EDC5);
            totalDamage=(float)DamageScalingHelper.applyGlobalDamageMultipliers(user,
                    user.getAttributeValue(Attributes.ATTACK_DAMAGE)*tuning.burstTotalDamageMultiplier());
            var sync=AddonConfig.sectorSlashDriveFinal();
            recipients=new java.util.ArrayList<>();
            StarFantasyScreenShake.collectRecipients(user,level,endpoint,sync.syncScreenEffectsToNearbyPlayers(),sync.screenEffectSyncRange()).forEach(recipients::add);
        }
        long age() { return level.getGameTime()-started; }
        Vec3 center() { return endpoint.add(0,CUT_HEIGHT,0); }
        boolean valid() {
            if (!user.isAlive() || user.isRemoved() || user.level()!=level || user.getMainHandItem()!=blade || blade.isEmpty()) return false;
            return blade.getCapability(ItemSlashBlade.BLADESTATE).map(s -> !s.isBroken() && !s.isSealed()
                    && ID.equals(s.getSlashArtsKey()) && (cancelled || (rapid
                    ? CinematicArtMotion.X_DRIVE_RAPID.id() : CinematicArtMotion.X_DRIVE_WINDUP.id()).equals(s.getComboSeq())
                    || age()>=END && ComboStateRegistry.NONE.getId().equals(s.getComboSeq()))).orElse(false);
        }
        void startRadial() {
            for (var player:recipients) SlashArtScreenEffects.radial(player,radialId,center(),started,
                    new TimeStopOptions(0,WINDUP,0,.3136F,.025F,0,4));
        }
        void clearRadial() { for(var p:recipients) if(p.level()==level) SlashArtScreenEffects.clear(p,radialId); }
        List<LivingEntity> targets(double radius, Vec3 center) {
            var predicate=TargetSelector.getAreaAttackPredicate(0);
            return level.getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),
                    t->t!=user && t.isAlive() && !t.isRemoved() && predicate.test(user,t)
                            && HeavenfallEffectEntity.intersectsSphere(t.getBoundingBox(),center,radius));
        }
        void damage(double radius, float amount, boolean root) {
            for (var target:targets(radius,root?center():endpoint)) hit(target,amount,root);
        }
        void hit(LivingEntity target, float amount, boolean root) {
                if(!target.isAlive()||target.isRemoved())return;
                Vec3 movement=target.getDeltaMovement();
                if(amount>0) AttackManager.doAttackWith(user instanceof net.minecraft.world.entity.player.Player player ? level.damageSources().playerAttack(player) : level.damageSources().mobAttack(user),amount,target,true,true);
                target.setDeltaMovement(movement); target.hurtMarked=true;
                if(root) target.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(),40,0,false,false,true));
        }
        void burst() {
            if(burst || visual==null) return;
            burst=true; visual.burst(level.getGameTime());
            for(var target:targets(tuning.burstRadius(),endpoint))
                for(int i=0;i<tuning.burstHitCount();i++) hit(target,totalDamage/tuning.burstHitCount(),false);
            SlashArtRankHelper.setDisplayedRankLevel(user,tuning.postBurstRank());
            AttackManager.playQuickSheathSoundAction(user);
            level.playSound(null,endpoint.x,endpoint.y,endpoint.z,CSASoundRegistry.FIREFLY_BURST.get(),SoundSource.PLAYERS,3F,1F);
            UUID burstRadialId=UUID.randomUUID();
            for(var p:recipients) if(p.level()==level){
                SlashArtScreenEffects.impactShake(p,0,10,30,1F);
                SlashArtScreenEffects.radial(p,burstRadialId,endpoint,level.getGameTime(),
                        new TimeStopOptions(0,20,0,.3136F,.025F,0,4));
            }
            CinematicArtMotion.unlockMovement(user);
        }
    }
}
