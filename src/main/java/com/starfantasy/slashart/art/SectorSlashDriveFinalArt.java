package com.starfantasy.slashart.art;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.DimensionalSlashVfxMessage;
import com.starfantasy.slashart.network.ScreenShakeMessage;
import com.starfantasy.slashart.network.SectorSlashDriveSoundMessage;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import com.starfantasy.slashart.specialeffects.ExplosionSwordHelper;
import com.starfantasy.slashart.util.StarFantasyScreenShake;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.PacketDistributor;

public final class SectorSlashDriveFinalArt {
    private static final ResourceLocation FINAL_ART_ID = StarFantasySlashArtMod.id("sector_slash_drive_final");
    private static final String ACTIVE_PATH = "star_fantasy.sector_slash_drive_final.active";
    private static final String STAGE_PATH = "star_fantasy.sector_slash_drive_final.stage";
    private static final String TRIGGERED_PATH = "star_fantasy.sector_slash_drive_final.triggered";
    private static final String CONTROL_TRIGGERED_PATH = "star_fantasy.sector_slash_drive_final.control_triggered";
    private static final String BURST_TRIGGERED_PATH = "star_fantasy.sector_slash_drive_final.burst_triggered";
    private static final String TARGETS_PATH = "star_fantasy.sector_slash_drive_final.targets";
    private static final String PENDING_STAGE_PATH = "star_fantasy.sector_slash_drive_final.pending_stage";
    private static final String PENDING_COMBO_PATH = "star_fantasy.sector_slash_drive_final.pending_combo";
    private static final String PENDING_TICK_PATH = "star_fantasy.sector_slash_drive_final.pending_tick";
    private static final String VOID_STARTED_PATH = "star_fantasy.sector_slash_drive_final.void_started";
    private static final int STAGE_VERTICAL = 1;
    private static final int STAGE_HORIZONTAL = 2;
    private static final int STAGE_VOID_SLASH = 3;
    private static final float VERTICAL_ROLL = 90.0f;
    private static final int VOID_SLASH_CONTROL_TICK = 16;
    private static final double CONTROL_HALF_FAN_DOT = 0.0;
    private static final int SLOW_AMPLIFIER = 9;
    private static final int JUDGEMENT_CUT_EFFECT_COPIES = 1;

    private SectorSlashDriveFinalArt() {
    }

    public static ResourceLocation activate(LivingEntity user) {
        SectorSlashDriveFinalArt.markActivated(user);
        return ComboStateRegistry.DRIVE_VERTICAL.getId();
    }

    public static void tickActiveSectorSlashDriveFinal(LivingEntity user) {
        if (user.level().isClientSide() || !user.getPersistentData().getBoolean(ACTIVE_PATH)) {
            return;
        }
        ISlashBladeState state = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) {
            SectorSlashDriveFinalArt.clearActivation(user, true);
            return;
        }
        if (SectorSlashDriveFinalArt.hasPendingTransition(user) && !SectorSlashDriveFinalArt.processPendingTransitionIfReady(user, state)) {
            return;
        }
        Map.Entry comboStateTicks = state.resolvCurrentComboStateTicks(user);
        ResourceLocation comboId = (ResourceLocation)comboStateTicks.getValue();
        int stage = user.getPersistentData().getInt(STAGE_PATH);
        switch (stage) {
            case 1: {
                SectorSlashDriveFinalArt.tickDriveStage(user, comboId, ComboStateRegistry.DRIVE_VERTICAL.getId(), AddonConfig.sectorSlashDriveFinal().stageOne(), 2, ComboStateRegistry.DRIVE_HORIZONTAL.getId());
                break;
            }
            case 2: {
                SectorSlashDriveFinalArt.tickDriveStage(user, comboId, ComboStateRegistry.DRIVE_HORIZONTAL.getId(), AddonConfig.sectorSlashDriveFinal().stageTwo(), 3, CinematicArtMotion.VOID.id());
                break;
            }
            case 3: {
                SectorSlashDriveFinalArt.tickVoidSlashStage(user);
                break;
            }
            default: {
                SectorSlashDriveFinalArt.clearActivation(user, true);
            }
        }
    }

    public static boolean shouldCancelVanillaDriveBlade(LivingEntity user) {
        if (user == null || !user.getPersistentData().getBoolean(ACTIVE_PATH)) {
            return false;
        }
        ResourceLocation slashArtId = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getSlashArtsKey).orElse(null);
        return FINAL_ART_ID.equals((Object)slashArtId);
    }

    private static void tickDriveStage(LivingEntity user, ResourceLocation comboId, ResourceLocation activeCombo, AddonConfig.SectorSlashDriveFinalDriveTuning tuning, int nextStage, ResourceLocation nextCombo) {
        if (activeCombo.equals((Object)comboId)) {
            long elapsed = ComboState.getElapsed((LivingEntity)user);
            if (!user.getPersistentData().getBoolean(TRIGGERED_PATH) && elapsed >= 2L) {
                SectorSlashDriveFinalArt.spawnSectorSlashDrive(user, tuning);
                user.getPersistentData().putBoolean(TRIGGERED_PATH, true);
            }
            if (user.getPersistentData().getBoolean(TRIGGERED_PATH) && elapsed >= 2L + (long)AddonConfig.sectorSlashDriveFinal().chainIntervalTicks() && SectorSlashDriveFinalArt.shouldContinueToNextStage(user, nextStage)) {
                SectorSlashDriveFinalArt.transitionToStage(user, nextStage, nextCombo);
            }
            return;
        }
        SectorSlashDriveFinalArt.clearActivation(user, true);
    }

    private static void tickVoidSlashStage(LivingEntity user) {
        long elapsed = user.level().getGameTime() - user.getPersistentData().getLong(VOID_STARTED_PATH);
        if (elapsed >= CinematicArtMotion.VOID.ticks() || !CinematicArtMotion.isPlaying(user, CinematicArtMotion.VOID)) {
            clearActivation(user, !user.getPersistentData().getBoolean(BURST_TRIGGERED_PATH));
            return;
        }
        applyVoidSlashInvulnerability(user);
        if (elapsed >= VOID_SLASH_CONTROL_TICK && !user.getPersistentData().getBoolean(CONTROL_TRIGGERED_PATH)) {
            CinematicArtMotion.slashVisual(user, 0, 1, false);
            triggerControlPhase(user);
            user.getPersistentData().putBoolean(CONTROL_TRIGGERED_PATH, true);
        }
        if (elapsed >= 52 && !user.getPersistentData().getBoolean(BURST_TRIGGERED_PATH)) {
            triggerBurstPhase(user);
            user.getPersistentData().putBoolean(BURST_TRIGGERED_PATH, true);
            CinematicArtMotion.unlockMovement(user);
        }
    }

    private static void applyVoidSlashInvulnerability(LivingEntity user) {
        CinematicArtMotion.setInvulnerable(user, AddonConfig.sectorSlashDriveFinal().voidSlashInvulnerable());
    }

    private static void triggerControlPhase(LivingEntity user) {
        AddonConfig.SectorSlashDriveFinalTuning tuning = AddonConfig.sectorSlashDriveFinal();
        SlashArtScreenEffects.playSectorSlashDriveFinalControlCombo(user);
        StarFantasyScreenShake.playImpactShake(user, StarFantasyScreenShake.effectPosition(user));
        user.level().playSound(null, user.getX(), user.getY(), user.getZ(), CSASoundRegistry.DIMENSIONALSLASH_1.get(), SoundSource.PLAYERS, 1.2f, 1.0f);
        List<LivingEntity> targets = SectorSlashDriveFinalArt.findControlledTargets(user, tuning.maxTargets(), tuning.controlRange());
        SectorSlashDriveFinalArt.storeTargets(user, targets);
        Vec3 vfxPos = user.position().add(SectorSlashDriveFinalArt.resolveHorizontalLook(user).scale(5.0D));
        CSANetwork.INSTANCE.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(vfxPos.x, vfxPos.y, vfxPos.z, 64.0D, user.level().dimension())), (Object)new DimensionalSlashVfxMessage(vfxPos.x, vfxPos.y, vfxPos.z, user.getYRot(), 61, SectorSlashDriveFinalArt.readColor(user.getMainHandItem())));
        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(CSAMobEffectRegistry.IMMOBILIZE.get(), tuning.controlDurationTicks(), 0, false, false, false));
            ExplosionSwordHelper.spawnExplosionSword(user, target, tuning.controlDurationTicks(), tuning.controlSwordCount(), 0.0, tuning.explosionDamageMultiplier(), 0, tuning.explosionSplitHits(), "sector_slash_drive_final", tuning.controlSwordVisualScale());
        }
    }

    private static void triggerBurstPhase(LivingEntity user) {
        SlashArtScreenEffects.clearSectorSlashDriveFinalChromatic(user);
        AddonConfig.SectorSlashDriveFinalTuning tuning = AddonConfig.sectorSlashDriveFinal();
        if (user.level() instanceof ServerLevel serverLevel) {
            double shakeRangeSqr = 32.0D * 32.0D;
            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(user.position()) <= shakeRangeSqr) {
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new ScreenShakeMessage(10));
                }
            }
        }
        user.level().playSound(null, user.getX(), user.getY(), user.getZ(), CSASoundRegistry.DIMENSIONALSLASH_2.get(), SoundSource.PLAYERS, 1.3f, 1.0f);
        if (user.level() instanceof ServerLevel serverLevel) {
            double soundRangeSqr = 25.0D * 25.0D;
            for (ServerPlayer player : serverLevel.players()) {
                if (player.getUUID().equals(user.getUUID()) || player.distanceToSqr(user.position()) <= soundRangeSqr) {
                    CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), (Object)new SectorSlashDriveSoundMessage(user.getX(), user.getY() + (double)user.getBbHeight() * 0.5D, user.getZ()));
                }
            }
        }
        SlashArtScreenEffects.playSectorSlashDriveFinalBurstImpact(user);
        if (user instanceof ServerPlayer player) {
            user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
                if (state.hasSpecialEffect(CSASpecialEffectRegistry.EXPLOSION_SWORD.getId())
                        || state.hasSpecialEffect(CSASpecialEffectRegistry.EXPLOSION_SWORD_EX.getId())) {
                    ExplosionSwordHelper.triggerOwnedExplosions(player);
                }
            });
        }
        ExplosionSwordHelper.triggerOwnedExplosionsFixedDamage(user, "sector_slash_drive_final", tuning.explosionDamageMultiplier());
        SlashArtRankHelper.setDisplayedRankLevel(user, tuning.postBurstRank());
        SectorSlashDriveFinalArt.clearStoredSlow(user);
        SectorSlashDriveFinalArt.clearStoredTargets(user);
    }

    private static boolean shouldContinueToNextStage(LivingEntity user, int nextStage) {
        if (nextStage != 3) {
            return true;
        }
        return SlashArtRankHelper.getDisplayedRankLevel(user) + 1.0E-6 >= AddonConfig.sectorSlashDriveFinal().superRequiredRank();
    }

    private static List<LivingEntity> findControlledTargets(LivingEntity user, int maxTargets, double controlRange) {
        Vec3 origin = user.position();
        Vec3 forward = SectorSlashDriveFinalArt.resolveHorizontalLook(user);
        double safeRange = Math.max(1.0, controlRange);
        AABB searchBox = new AABB(origin, origin).inflate(safeRange);
        return TargetSelector.getTargettableEntitiesWithinAABB((Level)user.level(), (LivingEntity)user, (AABB)searchBox, (double)safeRange).stream().map(SectorSlashDriveFinalArt::resolveLivingTarget).filter(Objects::nonNull).filter(candidate -> candidate != user && candidate.isAlive()).filter(candidate -> candidate.position().distanceToSqr(origin) <= safeRange * safeRange).filter(candidate -> SectorSlashDriveFinalArt.isInsideForwardFan(origin, forward, candidate.position())).sorted(Comparator.comparingDouble(candidate -> candidate.position().distanceToSqr(origin))).limit(Math.max(1, maxTargets)).toList();
    }

    private static LivingEntity resolveLivingTarget(Entity entity) {
        LivingEntity living;
        Entity entity2;
        if (entity instanceof PartEntity) {
            PartEntity part = (PartEntity)entity;
            entity2 = part.getParent();
        } else {
            entity2 = entity;
        }
        Entity resolved = entity2;
        return resolved instanceof LivingEntity ? (living = (LivingEntity)resolved) : null;
    }

    private static boolean isInsideForwardFan(Vec3 origin, Vec3 forward, Vec3 targetPos) {
        Vec3 offset = new Vec3(targetPos.x - origin.x, 0.0, targetPos.z - origin.z);
        if (offset.lengthSqr() < 1.0E-6) {
            return true;
        }
        return offset.normalize().dot(forward) >= 0.0;
    }

    private static void spawnSectorSlashDrive(LivingEntity user, AddonConfig.SectorSlashDriveFinalDriveTuning tuning) {
        if (user.level().isClientSide()) {
            return;
        }
        int bladeCount = Math.max(1, tuning.bladeCount());
        Vec3 horizontalLook = SectorSlashDriveFinalArt.resolveHorizontalLook(user);
        Vec3 spawnPos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(horizontalLook.scale(0.3));
        double halfAngle = tuning.totalFanAngle() * 0.5;
        for (int index = 0; index < bladeCount; ++index) {
            double yawOffset = bladeCount == 1 ? 0.0 : Mth.lerp((double)((double)index / (double)(bladeCount - 1)), (double)(-halfAngle), (double)halfAngle);
            Vec3 direction = horizontalLook.yRot((float)Math.toRadians(yawOffset)).normalize();
            SectorSlashDriveFinalArt.spawnBlade(user, spawnPos, direction, tuning);
        }
    }

    private static void spawnBlade(LivingEntity user, Vec3 spawnPos, Vec3 direction, AddonConfig.SectorSlashDriveFinalDriveTuning tuning) {
        float scale = (float)tuning.sizeScale();
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), user.level());
        drive.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        drive.setOwner((Entity)user);
        drive.setBladeVariant(CrossDriveEntity.BladeVariant.VANILLA_DRIVE);
        drive.setColor(SectorSlashDriveFinalArt.readColor(user.getMainHandItem()));
        drive.setVisualScale(scale);
        drive.starFantasy$setLibraryVisual(true);
        drive.setHitboxScale(scale);
        drive.setBaseSize(scale);
        drive.setLifetime(tuning.lifetime());
        drive.setRotationRoll(90.0f);
        drive.setSpeed((float)tuning.speed());
        drive.setDamage(tuning.bladeDamageMultiplier());
        drive.setIsCritical(false);
        drive.setKnockBack(KnockBacks.cancel);
        drive.shoot(direction.x, direction.y, direction.z, drive.getSpeed(), 0.0f);
        user.level().addFreshEntity((Entity)drive);
    }

    private static Vec3 resolveHorizontalLook(LivingEntity user) {
        Vec3 lookAngle = user.getLookAngle();
        Vec3 horizontalLook = new Vec3(lookAngle.x, 0.0, lookAngle.z);
        if (horizontalLook.lengthSqr() < 1.0E-6) {
            horizontalLook = Vec3.directionFromRotation((float)0.0f, (float)user.getYRot());
        }
        return horizontalLook.normalize();
    }

    private static int readColor(ItemStack stack) {
        return stack.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(65520);
    }

    private static void transitionToStage(LivingEntity user, int nextStage, ResourceLocation nextCombo) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            state.setOnClick(false);
            state.setComboSeq(ComboStateRegistry.NONE.getId());
            state.setLastActionTime(user.level().getGameTime());
        });
        SectorSlashDriveFinalArt.queuePendingTransition(user, nextStage, nextCombo);
    }

    private static void markActivated(LivingEntity user) {
        SlashArtScreenEffects.clearSectorSlashDriveFinalChromatic(user);
        user.getPersistentData().putBoolean(ACTIVE_PATH, true);
        user.getPersistentData().putInt(STAGE_PATH, 1);
        user.getPersistentData().putBoolean(TRIGGERED_PATH, false);
        user.getPersistentData().putBoolean(CONTROL_TRIGGERED_PATH, false);
        user.getPersistentData().putBoolean(BURST_TRIGGERED_PATH, false);
        SectorSlashDriveFinalArt.clearPendingTransition(user);
        SectorSlashDriveFinalArt.clearStoredTargets(user);
    }

    public static void clearActivation(LivingEntity user, boolean clearControlledEffects) {
        if (user.getPersistentData().getInt(STAGE_PATH) == STAGE_VOID_SLASH) CinematicArtMotion.stop(user);
        SlashArtScreenEffects.clearSectorSlashDriveFinalChromatic(user);
        if (clearControlledEffects) {
            ExplosionSwordHelper.discardOwnedSwords(user, "sector_slash_drive_final");
            SectorSlashDriveFinalArt.clearStoredSlow(user);
        }
        user.getPersistentData().remove(ACTIVE_PATH);
        user.getPersistentData().remove(STAGE_PATH);
        user.getPersistentData().remove(VOID_STARTED_PATH);
        user.getPersistentData().remove(TRIGGERED_PATH);
        user.getPersistentData().remove(CONTROL_TRIGGERED_PATH);
        user.getPersistentData().remove(BURST_TRIGGERED_PATH);
        SectorSlashDriveFinalArt.clearPendingTransition(user);
        SectorSlashDriveFinalArt.clearStoredTargets(user);
    }

    private static void queuePendingTransition(LivingEntity user, int nextStage, ResourceLocation nextCombo) {
        user.getPersistentData().putInt(PENDING_STAGE_PATH, nextStage);
        user.getPersistentData().putString(PENDING_COMBO_PATH, nextCombo.toString());
        user.getPersistentData().putLong(PENDING_TICK_PATH, user.level().getGameTime() + 1L);
    }

    private static boolean hasPendingTransition(LivingEntity user) {
        return user.getPersistentData().contains(PENDING_COMBO_PATH) && user.getPersistentData().contains(PENDING_TICK_PATH);
    }

    private static boolean processPendingTransitionIfReady(LivingEntity user, ISlashBladeState state) {
        long now = user.level().getGameTime();
        if (now < user.getPersistentData().getLong(PENDING_TICK_PATH)) {
            return false;
        }
        ResourceLocation nextCombo = ResourceLocation.tryParse((String)user.getPersistentData().getString(PENDING_COMBO_PATH));
        int nextStage = user.getPersistentData().getInt(PENDING_STAGE_PATH);
        SectorSlashDriveFinalArt.clearPendingTransition(user);
        if (nextCombo == null) {
            SectorSlashDriveFinalArt.clearActivation(user, true);
            return false;
        }
        state.setOnClick(false);
        if (nextStage == STAGE_VOID_SLASH) {
            CinematicArtMotion.play(user, CinematicArtMotion.VOID);
            user.getPersistentData().putLong(VOID_STARTED_PATH, now);
        } else {
            state.setComboSeq(nextCombo);
            state.setLastActionTime(now);
        }
        user.getPersistentData().putInt(STAGE_PATH, nextStage);
        user.getPersistentData().putBoolean(TRIGGERED_PATH, false);
        return true;
    }

    private static void clearPendingTransition(LivingEntity user) {
        user.getPersistentData().remove(PENDING_STAGE_PATH);
        user.getPersistentData().remove(PENDING_COMBO_PATH);
        user.getPersistentData().remove(PENDING_TICK_PATH);
    }

    private static void storeTargets(LivingEntity user, List<LivingEntity> targets) {
        ListTag listTag = new ListTag();
        for (LivingEntity target : targets) {
            listTag.add(StringTag.valueOf(target.getUUID().toString()));
        }
        user.getPersistentData().put(TARGETS_PATH, (Tag)listTag);
    }

    private static void clearStoredSlow(LivingEntity user) {
        Level level = user.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ListTag listTag = user.getPersistentData().getList(TARGETS_PATH, 8);
        for (int i = 0; i < listTag.size(); ++i) {
            UUID uuid;
            try {
                uuid = UUID.fromString(listTag.getString(i));
            }
            catch (IllegalArgumentException ignored) {
                continue;
            }
            Entity entity = serverLevel.getEntity(uuid);
            if (!(entity instanceof LivingEntity)) continue;
            LivingEntity target = (LivingEntity)entity;
            target.removeEffect(CSAMobEffectRegistry.IMMOBILIZE.get());
        }
    }

    private static void clearStoredTargets(LivingEntity user) {
        user.getPersistentData().remove(TARGETS_PATH);
    }
}
