package com.starfantasy.slashart.art;

import com.starfantasy.library.vfx.StarFantasyVfx;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.ScreenShakeMessage;
import com.starfantasy.slashart.network.XDriveFinalSuperSoundMessage;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.util.DamageScalingHelper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class XDriveFinalSuperArt {
    private static final Map<UUID, SuperState> SUPER_STATES = new ConcurrentHashMap<>();
    private static final int[] SLAM_STEP_TICKS = new int[]{0, 2, 4, 6, 8, 10, 12, 14, 16, 18};

    public static void clearRuntimeState() {
        SUPER_STATES.clear();
    }

    private XDriveFinalSuperArt() {
    }

    public static boolean isSuperActive(LivingEntity user) {
        return user != null && SUPER_STATES.containsKey(user.getUUID());
    }

    public static boolean tryStartSuper(LivingEntity user, DriveBase base) {
        if (user == null || user.level().isClientSide() || !user.onGround()) {
            return false;
        }
        var bladeState=user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if(bladeState==null||bladeState.isBroken()||bladeState.isSealed()
                ||!new net.minecraft.resources.ResourceLocation("star_fantasy","x_drive_final").equals(bladeState.getSlashArtsKey()))return false;
        AddonConfig.XDriveFinalSuperTuning tuning = AddonConfig.xDriveFinalSuper();
        double displayedRank = SlashArtRankHelper.getDisplayedRankLevel(user);
        if (displayedRank + 1.0E-6 < tuning.superRequiredRank()) {
            return false;
        }
        SuperState state = new SuperState(user, base);
        SUPER_STATES.put(user.getUUID(), state);
        CinematicArtMotion.lockMovement(user, 2);
        applyLock(user, state);
        return true;
    }

    public static void tickActiveSuper(LivingEntity user) {
        if (user == null || user.level().isClientSide()) return;
        SuperState state = SUPER_STATES.get(user.getUUID());
        if (state == null) return;
        long now = user.level().getGameTime();
        if (!user.isAlive() || user.isRemoved() || user.level() != state.level || user.getMainHandItem() != state.blade
                || state.blade.getCapability(ItemSlashBlade.BLADESTATE).map(b -> b.isBroken() || b.isSealed()).orElse(true)) {
            finish(user, false); return;
        }
        AddonConfig.XDriveFinalSuperTuning tuning = AddonConfig.xDriveFinalSuper();
        if (!state.a4Started) {
            if (now <= state.startedTick) return;
            state.a4Started = true;
            state.motionStartedTick = now;
            user.setOnGround(true);
            CinematicArtMotion.play(user, CinematicArtMotion.A4);
        }
        long age = now - state.motionStartedTick;
        if (state.a5Started && age >= CinematicArtMotion.A5.ticks()) {
            finish(user, true); return;
        }
        if (!state.motionCancelled && !CinematicArtMotion.isPlaying(user, state.a5Started ? CinematicArtMotion.A5 : CinematicArtMotion.A4)) {
            finish(user, false); return;
        }
        if (!state.motionCancelled) applyLock(user, state);
        if (!state.a5Started) {
            while (state.a4SlashCount < 2 && age >= (state.a4SlashCount == 0 ? 7 : 14)) {
                CinematicArtMotion.slashVisual(user, state.a4SlashCount == 0 ? 70 : 255,
                        (float)tuning.slashSizeScale(), false);
                spawnStaticBlade(user, state, tuning);
            }
            if (age >= 15) {
                state.a5Started = true;
                state.motionStartedTick = now;
                CinematicArtMotion.play(user, CinematicArtMotion.A5);
            }
            return;
        }
        while (state.a5SlashCount < 3 && age >= 15 + state.a5SlashCount * 2) {
            CinematicArtMotion.slashVisual(user, state.a5SlashCount == 0 ? 35 : state.a5SlashCount == 1 ? 40 : 30,
                    1, false, true, state.a5SlashCount > 0);
            state.a5SlashCount++;
            if (!state.bladesLaunched) {
                state.bladesLaunched = true;
                state.launchTick = now;
                launchStaticBlades(user, state, tuning);
            }
        }
        if (!state.burstTriggered) {
            decelerateBlades(user, state, tuning, now);
            if (state.bladesLaunched && now - state.launchTick >= tuning.burstDelayTicks()) {
                finishWithBurst(user, state, tuning);
                state.burstTriggered = true;
                CinematicArtMotion.unlockMovement(user);
            }
        }
        if (state.motionCancelled && state.burstTriggered) SUPER_STATES.remove(user.getUUID());
    }

    public static void cancelMotion(LivingEntity user) {
        var state = SUPER_STATES.get(user.getUUID());
        if (state != null) state.motionCancelled = true;
    }
    public static boolean hasEntryProtection(LivingEntity user) {
        var state = SUPER_STATES.get(user.getUUID());
        return state != null && !state.a4Started && !state.motionCancelled && user.isAlive()
                && user.level() == state.level && user.getMainHandItem() == state.blade;
    }

    private static void spawnStaticBlade(LivingEntity user, SuperState state, AddonConfig.XDriveFinalSuperTuning tuning) {
        DriveBase base = state.base;
        Vec3 dir = Vec3.directionFromRotation(0.0F, state.launchYaw);
        Vec3 pos = new Vec3(user.getX(), user.getY() + tuning.bladeYOffset(), user.getZ()).add(dir.scale(0.3D));
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), user.level());
        drive.setPos(pos.x, pos.y, pos.z);
        drive.setOwner((Entity)user);
        drive.setBladeVariant(CrossDriveEntity.BladeVariant.SCALED_DRIVE);
        drive.setColor(XDriveFinalSuperArt.readColor(user.getMainHandItem()));
        float scaledHitbox = (float)(base.hitboxScale * tuning.staticBladeSizeScale());
        drive.setVisualScale((float)(base.visualScale * tuning.staticBladeSizeScale()));
        drive.starFantasy$setLibraryVisual(true);
        drive.setHitboxScale(scaledHitbox);
        drive.setBaseSize(scaledHitbox);
        drive.setLifetime((float)tuning.bladeLifetime());
        drive.setRotationRoll(state.a4SlashCount % 2 == 0 ? 45.0F : -45.0F);
        drive.setSpeed(0.01F);
        drive.setDamage(tuning.bladeDamage());
        drive.setDamageKind(base.physicalBladeDamage ? CrossDriveEntity.DamageKind.PHYSICAL : CrossDriveEntity.DamageKind.ORIGINAL);
        drive.setIsCritical(false);
        drive.setKnockBack(KnockBacks.cancel);
        drive.setPhaseThroughBlocks(true);
        drive.setSlowOnHit(true);
        drive.shoot(dir.x, dir.y, dir.z, 0.01F, 0.0F);
        user.level().addFreshEntity((Entity)drive);
        state.staticBlades.add(drive.getUUID());
        state.a4SlashCount++;
        user.level().playSound(null, pos.x, pos.y, pos.z, CSASoundRegistry.X_DRIVE_FINAL_SUPER_1.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void launchStaticBlades(LivingEntity user, SuperState state, AddonConfig.XDriveFinalSuperTuning tuning) {
        if (!(user.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 dir = Vec3.directionFromRotation(0.0F, state.launchYaw);
        float speed = (float)tuning.bladeSpeed();
        boolean firstBlade = true;
        for (UUID bladeId : state.staticBlades) {
            Entity entity = serverLevel.getEntity(bladeId);
            if (entity instanceof CrossDriveEntity drive) {
                drive.setLifetime((float)tuning.bladeLifetime());
                drive.setSpeed(speed);
                drive.shoot(dir.x, dir.y, dir.z, speed, 0.0F);
                if (firstBlade) {
                    drive.setRingLaunchTick(drive.tickCount);
                    drive.setRingOrigin(drive.position());
                    drive.setRingsActive(true);
                    firstBlade = false;
                } else {
                    drive.setRingsActive(false);
                }
            }
        }
        SlashArtScreenEffects.playDimensionalSlashExBlackHoleChromatic(user, dir.scale(1.0D).add(user.position().add(0.0D, (double)user.getBbHeight() * 0.5D, 0.0D)), 30, 0.08D);
        user.level().playSound(null, user.getX(), user.getY() + (double)user.getBbHeight() * 0.5D, user.getZ(), CSASoundRegistry.X_DRIVE_FINAL_SUPER_2.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void decelerateBlades(LivingEntity user, SuperState state, AddonConfig.XDriveFinalSuperTuning tuning, long now) {
        if (!state.bladesLaunched || !(user.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double decelPerTick = tuning.bladeSpeed() / (double)Math.max(1, tuning.bladeDecelTicks());
        double velocity = Math.max(0.01D, tuning.bladeSpeed() - decelPerTick * (double)(now - state.launchTick));
        Vec3 dir = Vec3.directionFromRotation(0.0F, state.launchYaw);
        Vec3 move = dir.scale(velocity);
        for (UUID bladeId : state.staticBlades) {
            Entity entity = serverLevel.getEntity(bladeId);
            if (entity instanceof CrossDriveEntity drive) {
                drive.setDeltaMovement(move);
            }
        }
    }

    private static void playAllSlams(LivingEntity user, SuperState state, AddonConfig.XDriveFinalSuperTuning tuning) {
        if (user.level().isClientSide()) {
            return;
        }
        Vec3 dir = Vec3.directionFromRotation(0.0F, state.launchYaw);
        Vec3 origin = new Vec3(user.getX(), user.getY() + tuning.bladeYOffset(), user.getZ()).add(dir.scale(0.3D));
        for (int tick : SLAM_STEP_TICKS) {
            Vec3 point = origin.add(dir.scale(XDriveFinalSuperArt.stepTravelDistance(tick, tuning)));
            Vec3 slamPos = new Vec3(point.x, point.y - 0.5D, point.z);
            StarFantasyVfx.slamShockwaveDirected(user, slamPos, dir, 6.0D, 10);
        }
    }

    private static double stepTravelDistance(int tick, AddonConfig.XDriveFinalSuperTuning tuning) {
        double v0 = tuning.bladeSpeed();
        int decelTicks = Math.max(1, tuning.bladeDecelTicks());
        double decel = v0 / (double)decelTicks;
        double t = Math.min(tick, decelTicks);
        double distance = v0 * t - 0.5D * decel * t * t;
        if (tick > decelTicks) {
            distance += 0.01D * (double)(tick - decelTicks);
        }
        return distance;
    }

    private static void finishWithBurst(LivingEntity user, SuperState state, AddonConfig.XDriveFinalSuperTuning tuning) {
        if (user.level() instanceof ServerLevel serverLevel) {
            for (UUID bladeId : state.staticBlades) {
                Entity entity = serverLevel.getEntity(bladeId);
                if (entity != null) {
                    entity.discard();
                }
            }
        }
        XDriveFinalSuperArt.dealBurstDamage(user, state, tuning);
        SlashArtRankHelper.setDisplayedRankLevel(user, tuning.postBurstRank());
        Vec3 dir = Vec3.directionFromRotation(0.0F, state.launchYaw);
        Vec3 origin = new Vec3(user.getX(), user.getY() + tuning.bladeYOffset(), user.getZ()).add(dir.scale(0.3D));
        Vec3 end = origin.add(dir.scale(XDriveFinalSuperArt.stepTravelDistance(18, tuning)));
        Vec3 burstCenter = origin.add(end).scale(0.5D);
        if (user.level() instanceof ServerLevel serverLevel) {
            double radiusSqr = 25.0D * 25.0D;
            for (ServerPlayer player : serverLevel.players()) {
                if (player.getUUID().equals(user.getUUID()) || player.distanceToSqr(burstCenter) <= radiusSqr) {
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new XDriveFinalSuperSoundMessage(burstCenter.x, burstCenter.y, burstCenter.z));
                }
            }
        }
        XDriveFinalSuperArt.playAllSlams(user, state, tuning);
        if (user.level() instanceof ServerLevel serverLevel) {
            double shakeRangeSqr = 32.0D * 32.0D;
            for (ServerPlayer player : serverLevel.players()) {
                if (player.getUUID().equals(user.getUUID()) || player.distanceToSqr(user.position()) <= shakeRangeSqr) {
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new ScreenShakeMessage(0, 5, 15, 1.0F));
                }
            }
        }
    }

    private static void dealBurstDamage(LivingEntity user, SuperState state, AddonConfig.XDriveFinalSuperTuning tuning) {
        if (user.level().isClientSide()) {
            return;
        }
        Vec3 dir = Vec3.directionFromRotation(0.0F, state.launchYaw);
        Vec3 origin = new Vec3(user.getX(), user.getY() + tuning.bladeYOffset(), user.getZ()).add(dir.scale(0.3D));
        Vec3 end = origin.add(dir.scale(XDriveFinalSuperArt.stepTravelDistance(Math.max(1, tuning.bladeDecelTicks()), tuning)));
        AABB burstBox = new AABB(origin, end).inflate(6.0D, 6.0D, 6.0D);
        Set<Integer> seen = new HashSet<>();
        List<LivingEntity> targets = user.level().getEntities(user, burstBox, entity -> entity.isAlive() && entity.isPickable()).stream()
                .map(XDriveFinalSuperArt::resolveLivingTarget)
                .filter(candidate -> candidate != null && candidate != user && candidate.isAlive())
                .filter(candidate -> seen.add(candidate.getId()))
                .filter(candidate -> XDriveFinalSuperArt.passesSlashBladeTargetFilter(user, candidate))
                .toList();
        if (targets.isEmpty()) {
            return;
        }
        int splitHits = Math.max(1, tuning.burstHitCount());
        double totalDamageMultiplier = tuning.burstTotalDamageMultiplier();
        float perHitDamage = (float)(DamageScalingHelper.applyGlobalDamageMultipliers(user, user.getAttributeValue(Attributes.ATTACK_DAMAGE) * totalDamageMultiplier) / (double)splitHits);
        if (perHitDamage <= 0.0F) {
            return;
        }
        DamageSource source = user.damageSources().indirectMagic(user, user);
        Set<Integer> damagedTargetIds = new HashSet<>();
        for (LivingEntity target : targets) {
            if (!damagedTargetIds.add(target.getId())) {
                continue;
            }
            KnockBacks.toss.action.accept(target);
            target.removeEffect(CSAMobEffectRegistry.IMMOBILIZE.get());
            for (int i = 0; i < splitHits; ++i) {
                AttackManager.doAttackWith(source, perHitDamage, target, true, true);
            }
        }
    }

    private static LivingEntity resolveLivingTarget(Entity entity) {
        Entity resolved = entity;
        if (entity instanceof net.minecraftforge.entity.PartEntity part) {
            resolved = part.getParent();
        }
        return resolved instanceof LivingEntity living ? living : null;
    }

    private static boolean passesSlashBladeTargetFilter(LivingEntity user, LivingEntity target) {
        TargetingConditions attackable = TargetSelector.getAreaAttackPredicate(0.0D);
        return attackable.test(user, target);
    }

    private static void applyLock(LivingEntity user, SuperState state) {
        if (!CinematicArtMotion.isMovementLocked(user)) return;
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(bladeState -> bladeState.setOnClick(false));
        user.setDeltaMovement(Vec3.ZERO);
        user.hasImpulse = true;
        user.hurtMarked = true;
        if (state.lockedPosition != null) {
            user.teleportTo(state.lockedPosition.x, state.lockedPosition.y, state.lockedPosition.z);
            user.setYRot(state.lockedYRot);
            user.setXRot(state.lockedXRot);
            user.yRotO = state.lockedYRot;
            user.xRotO = state.lockedXRot;
            user.yHeadRot = state.lockedYRot;
            user.yBodyRot = state.lockedYRot;
            user.yHeadRotO = state.lockedYRot;
            user.yBodyRotO = state.lockedYRot;
        }
    }

    public static void finish(LivingEntity user, boolean clearRank) {
        SuperState state = SUPER_STATES.remove(user.getUUID());
        if (state == null) {
            return;
        }
        CinematicArtMotion.stopIfOwnedBy(user,CinematicArtMotion.A4,CinematicArtMotion.A5);
        if (!state.burstTriggered && state.level instanceof ServerLevel serverLevel) {
            for (UUID bladeId : state.staticBlades) {
                Entity entity = serverLevel.getEntity(bladeId);
                if (entity != null) {
                    entity.discard();
                }
            }
        }
        if (clearRank && !state.burstTriggered) {
            SlashArtRankHelper.setDisplayedRankLevel(user, AddonConfig.xDriveFinalSuper().postBurstRank());
        }
    }

    private static int readColor(ItemStack stack) {
        return stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getColorCode()).orElse(65520);
    }

    public record DriveBase(double visualScale, double hitboxScale, boolean physicalBladeDamage) {
    }

    private static final class SuperState {
        final long startedTick;
        final net.minecraft.world.level.Level level;
        final ItemStack blade;
        final Vec3 lockedPosition;
        final float lockedYRot, lockedXRot, launchYaw;
        final DriveBase base;
        final List<UUID> staticBlades = new ArrayList<>();
        int a4SlashCount, a5SlashCount;
        boolean a4Started, a5Started, bladesLaunched, burstTriggered, motionCancelled;
        long motionStartedTick, launchTick;

        SuperState(LivingEntity user, DriveBase base) {
            this.startedTick = user.level().getGameTime();
            this.level = user.level();
            this.blade = user.getMainHandItem();
            this.lockedPosition = user.position();
            this.lockedYRot = this.launchYaw = user.getYRot();
            this.lockedXRot = user.getXRot();
            this.base = base;
        }
    }
}
