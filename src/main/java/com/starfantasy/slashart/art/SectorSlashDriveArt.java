package com.starfantasy.slashart.art;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.util.Map;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class SectorSlashDriveArt {
    private static final String ACTIVE_PATH = "star_fantasy.sector_slash_drive.active";
    private static final String STAGE_PATH = "star_fantasy.sector_slash_drive.stage";
    private static final String TRIGGERED_PATH = "star_fantasy.sector_slash_drive.triggered";
    private static final String SUPER_PATH = "star_fantasy.sector_slash_drive.super";
    private static final String MODE_PATH = "star_fantasy.sector_slash_drive.mode";
    private static final String VARIANT_PATH = "star_fantasy.sector_slash_drive.variant";
    private static final String PENDING_STAGE_PATH = "star_fantasy.sector_slash_drive.pending_stage";
    private static final String PENDING_COMBO_PATH = "star_fantasy.sector_slash_drive.pending_combo";
    private static final String PENDING_TICK_PATH = "star_fantasy.sector_slash_drive.pending_tick";
    private static final int STAGE_FIRST = 1;
    private static final int STAGE_SECOND = 2;
    private static final float VERTICAL_ROLL = 90.0f;
    private static final ResourceLocation BASE_ART_ID = StarFantasySlashArtMod.id("sector_slash_drive");
    private static final ResourceLocation EX_ART_ID = StarFantasySlashArtMod.id("sector_slash_drive_ex");

    private SectorSlashDriveArt() {
    }

    public static ResourceLocation activate(LivingEntity user) {
        AddonConfig.SectorSlashDriveTuning tuning = AddonConfig.sectorSlashDrive();
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.sectorSlashDriveSuperRequiredRank(), AddonConfig.sectorSlashDriveSuperRankCost());
        SectorSlashDriveArt.markActivated(user, tuning.animationMode(), SectorSlashDriveVariant.BASE, superMode);
        return tuning.animationMode() == 2 ? ComboStateRegistry.DRIVE_HORIZONTAL.getId() : ComboStateRegistry.DRIVE_VERTICAL.getId();
    }

    public static ResourceLocation activateEx(LivingEntity user) {
        AddonConfig.SectorSlashDriveTuning tuning = AddonConfig.sectorSlashDriveEx();
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.sectorSlashDriveExSuperRequiredRank(), AddonConfig.sectorSlashDriveExSuperRankCost());
        SectorSlashDriveArt.markActivated(user, tuning.animationMode(), SectorSlashDriveVariant.EX, superMode);
        return tuning.animationMode() == 2 ? ComboStateRegistry.DRIVE_HORIZONTAL.getId() : ComboStateRegistry.DRIVE_VERTICAL.getId();
    }

    public static void tickActiveSectorSlashDrive(LivingEntity user) {
        if (user.level().isClientSide() || !user.getPersistentData().getBoolean(ACTIVE_PATH)) {
            return;
        }
        ISlashBladeState state = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (state == null) {
            SectorSlashDriveArt.clearActivation(user);
            return;
        }
        if (SectorSlashDriveArt.hasPendingTransition(user) && !SectorSlashDriveArt.processPendingTransitionIfReady(user, state)) {
            return;
        }
        Map.Entry comboStateTicks = state.resolvCurrentComboStateTicks(user);
        ResourceLocation comboId = (ResourceLocation)comboStateTicks.getValue();
        int comboTicks = (Integer)comboStateTicks.getKey();
        int stage = user.getPersistentData().getInt(STAGE_PATH);
        int animationMode = SectorSlashDriveArt.resolveStageAnimationMode(user, stage);
        ResourceLocation activeCombo = SectorSlashDriveArt.resolveActiveCombo(animationMode);
        ResourceLocation endCombo = SectorSlashDriveArt.resolveEndCombo(animationMode);
        if (activeCombo.equals((Object)comboId)) {
            if (!user.getPersistentData().getBoolean(TRIGGERED_PATH) && comboTicks >= 2) {
                SectorSlashDriveArt.spawnSectorSlashDrive(user);
                user.getPersistentData().putBoolean(TRIGGERED_PATH, true);
            }
            if (user.getPersistentData().getBoolean(SUPER_PATH) && stage == 1 && user.getPersistentData().getBoolean(TRIGGERED_PATH) && comboTicks >= 2 + AddonConfig.sectorSlashDriveFinal().chainIntervalTicks()) {
                SectorSlashDriveArt.transitionToStage(user, 2, SectorSlashDriveArt.resolveActiveCombo(SectorSlashDriveArt.oppositeAnimationMode(animationMode)));
            }
            return;
        }
        if (endCombo.equals((Object)comboId)) {
            return;
        }
        SectorSlashDriveArt.clearActivation(user);
    }

    public static void spawnSectorSlashDrive(LivingEntity user) {
        if (user.level().isClientSide()) {
            return;
        }
        AddonConfig.SectorSlashDriveTuning tuning = SectorSlashDriveArt.resolveActiveTuning(user);
        int bladeCount = Math.max(1, tuning.bladeCount());
        Vec3 horizontalLook = SectorSlashDriveArt.resolveHorizontalLook(user);
        Vec3 spawnPos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(horizontalLook.scale(0.3));
        double halfAngle = tuning.totalFanAngle() * 0.5;
        double bladeDamage = tuning.bladeDamageMultiplier();
        for (int index = 0; index < bladeCount; ++index) {
            double yawOffset = bladeCount == 1 ? 0.0 : Mth.lerp((double)((double)index / (double)(bladeCount - 1)), (double)(-halfAngle), (double)halfAngle);
            Vec3 direction = horizontalLook.yRot((float)Math.toRadians(yawOffset)).normalize();
            SectorSlashDriveArt.spawnBlade(user, spawnPos, direction, tuning, bladeDamage);
        }
    }

    private static void spawnBlade(LivingEntity user, Vec3 spawnPos, Vec3 direction, AddonConfig.SectorSlashDriveTuning tuning, double bladeDamage) {
        float scale = (float)tuning.sizeScale();
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), user.level());
        drive.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        drive.setOwner((Entity)user);
        drive.setBladeVariant(CrossDriveEntity.BladeVariant.VANILLA_DRIVE);
        drive.setColor(SectorSlashDriveArt.readColor(user.getMainHandItem()));
        drive.setVisualScale(scale);
        drive.starFantasy$setLibraryVisual(true);
        drive.setHitboxScale(scale);
        drive.setBaseSize(scale);
        drive.setLifetime(tuning.lifetime());
        drive.setRotationRoll(90.0f);
        drive.setSpeed((float)tuning.speed());
        drive.setDamage(bladeDamage);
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
        return stack.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getColorCode()).orElse(65520);
    }

    public static boolean shouldCancelVanillaDriveBlade(LivingEntity user) {
        if (user == null || !user.getPersistentData().getBoolean(ACTIVE_PATH)) {
            return false;
        }
        ResourceLocation slashArtId = user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getSlashArtsKey).orElse(null);
        return BASE_ART_ID.equals((Object)slashArtId) || EX_ART_ID.equals((Object)slashArtId);
    }

    private static AddonConfig.SectorSlashDriveTuning resolveActiveTuning(LivingEntity user) {
        return SectorSlashDriveArt.resolveVariant(user) == SectorSlashDriveVariant.EX ? AddonConfig.sectorSlashDriveEx() : AddonConfig.sectorSlashDrive();
    }

    private static SectorSlashDriveVariant resolveVariant(LivingEntity user) {
        if (!user.getPersistentData().contains(VARIANT_PATH)) {
            return SectorSlashDriveVariant.BASE;
        }
        return SectorSlashDriveVariant.fromSerialized(user.getPersistentData().getString(VARIANT_PATH));
    }

    private static void markActivated(LivingEntity user, int animationMode, SectorSlashDriveVariant variant, boolean superMode) {
        user.getPersistentData().putBoolean(ACTIVE_PATH, true);
        user.getPersistentData().putInt(STAGE_PATH, 1);
        user.getPersistentData().putBoolean(TRIGGERED_PATH, false);
        user.getPersistentData().putBoolean(SUPER_PATH, superMode);
        user.getPersistentData().putInt(MODE_PATH, animationMode);
        user.getPersistentData().putString(VARIANT_PATH, variant.serializedName);
        SectorSlashDriveArt.clearPendingTransition(user);
    }

    private static void clearActivation(LivingEntity user) {
        user.getPersistentData().remove(ACTIVE_PATH);
        user.getPersistentData().remove(STAGE_PATH);
        user.getPersistentData().remove(TRIGGERED_PATH);
        user.getPersistentData().remove(SUPER_PATH);
        user.getPersistentData().remove(MODE_PATH);
        user.getPersistentData().remove(VARIANT_PATH);
        SectorSlashDriveArt.clearPendingTransition(user);
    }

    private static int resolveStageAnimationMode(LivingEntity user, int stage) {
        int firstMode = user.getPersistentData().getInt(MODE_PATH);
        return stage == 2 ? SectorSlashDriveArt.oppositeAnimationMode(firstMode) : firstMode;
    }

    private static int oppositeAnimationMode(int animationMode) {
        return animationMode == 2 ? 1 : 2;
    }

    private static ResourceLocation resolveActiveCombo(int animationMode) {
        return animationMode == 2 ? ComboStateRegistry.DRIVE_HORIZONTAL.getId() : ComboStateRegistry.DRIVE_VERTICAL.getId();
    }

    private static ResourceLocation resolveEndCombo(int animationMode) {
        return animationMode == 2 ? ComboStateRegistry.DRIVE_HORIZONTAL_END.getId() : ComboStateRegistry.DRIVE_VERTICALL_END.getId();
    }

    private static void transitionToStage(LivingEntity user, int nextStage, ResourceLocation nextCombo) {
        user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            state.setOnClick(false);
            state.setComboSeq(ComboStateRegistry.NONE.getId());
            state.setLastActionTime(user.level().getGameTime());
        });
        SectorSlashDriveArt.queuePendingTransition(user, nextStage, nextCombo);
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
        SectorSlashDriveArt.clearPendingTransition(user);
        if (nextCombo == null) {
            SectorSlashDriveArt.clearActivation(user);
            return false;
        }
        state.setOnClick(false);
        state.setComboSeq(nextCombo);
        state.setLastActionTime(now);
        user.getPersistentData().putInt(STAGE_PATH, nextStage);
        user.getPersistentData().putBoolean(TRIGGERED_PATH, false);
        return true;
    }

    private static void clearPendingTransition(LivingEntity user) {
        user.getPersistentData().remove(PENDING_STAGE_PATH);
        user.getPersistentData().remove(PENDING_COMBO_PATH);
        user.getPersistentData().remove(PENDING_TICK_PATH);
    }

    private static enum SectorSlashDriveVariant {
        BASE("base"),
        EX("ex");

        private final String serializedName;

        private SectorSlashDriveVariant(String serializedName) {
            this.serializedName = serializedName;
        }

        private static SectorSlashDriveVariant fromSerialized(String serializedName) {
            for (SectorSlashDriveVariant variant : SectorSlashDriveVariant.values()) {
                if (!variant.serializedName.equals(serializedName)) continue;
                return variant;
            }
            return BASE;
        }
    }
}
