package com.starfantasy.slashart.art;

import com.starfantasy.slashart.entity.SharedBladeVisual;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.concentrationrank.ConcentrationRankCapabilityProvider;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class CircleSlashArt {
    private static final ResourceLocation CIRCLE_SLASH_ART_ID = StarFantasySlashArtMod.id("circle_slash");
    private static final ResourceLocation CIRCLE_SLASH_EX_ART_ID = StarFantasySlashArtMod.id("circle_slash_ex");
    private static final ResourceLocation CIRCLE_SLASH_FINAL_ART_ID = StarFantasySlashArtMod.id("circle_slash_final");
    private static final ResourceLocation VANILLA_CIRCLE_SLASH_ID = SlashBlade.prefix((String)"circle_slash");
    private static final String ACTIVE_START_TICK_PATH = "star_fantasy.circle_slash.start_tick";
    private static final String ACTIVE_UNTIL_TICK_PATH = "star_fantasy.circle_slash.until_tick";
    private static final String ACTIVE_TRIGGERED_COUNT_PATH = "star_fantasy.circle_slash.triggered_count";
    private static final String ACTIVE_VARIANT_PATH = "star_fantasy.circle_slash.variant";
    private static final String ACTIVE_DIRECTION_PATH = "star_fantasy.circle_slash.direction";
    private static final String REPEAT_PENDING_PATH = "star_fantasy.circle_slash.repeat_pending";
    private static final String REPEAT_READY_TICK_PATH = "star_fantasy.circle_slash.repeat_ready_tick";
    private static final String REPEAT_BLADE_ENABLED_PATH = "star_fantasy.circle_slash.repeat_blade_enabled";
    private static final float BASE_YAW_OFFSET = 180.0f;
    private static final float BASE_ROTATION_SHIFT = 22.5f;
    private static final float HORIZONTAL_BLADE_ROLL = 0.0f;
    private static final int FORWARD_DIRECTION = -1;
    private static final int REVERSE_DIRECTION = 1;
    private static final int FINAL_SUPER_EXTRA_DELAY_TICKS = 10;
    private static final double SPAWN_FORWARD_OFFSET = 0.3;
    private static final double BLADE_SPAWN_FORWARD_OFFSET = 0.45;

    private CircleSlashArt() {
    }

    public static ResourceLocation activate(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.circleSlashSuperRequiredRank(), AddonConfig.circleSlashSuperRankCost());
        CircleSlashArt.markActivated(user, CircleSlashVariant.BASE, superMode, false);
        return VANILLA_CIRCLE_SLASH_ID;
    }

    public static ResourceLocation activateEx(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.circleSlashExSuperRequiredRank(), AddonConfig.circleSlashExSuperRankCost());
        CircleSlashArt.markActivated(user, CircleSlashVariant.EX, superMode, false);
        return VANILLA_CIRCLE_SLASH_ID;
    }

    public static ResourceLocation activateFinal(LivingEntity user) {
        boolean superMode = SlashArtRankHelper.tryConsumeDisplayedRankUnits(user, AddonConfig.circleSlashFinalSuperRequiredRank(), AddonConfig.circleSlashFinalSuperRankCost());
        CircleSlashArt.markActivated(user, CircleSlashVariant.FINAL, superMode, true);
        return VANILLA_CIRCLE_SLASH_ID;
    }

    public static void tickActiveCircleSlash(LivingEntity user) {
        if (user.level().isClientSide()) {
            return;
        }
        long now = user.level().getGameTime();
        if (CircleSlashArt.isWaveActive(user, now)) {
            CircleSlashArt.tickCurrentWave(user, now);
            return;
        }
        if (CircleSlashArt.hasPendingRepeat(user) && now >= user.getPersistentData().getLong(REPEAT_READY_TICK_PATH)) {
            CircleSlashArt.startRepeatWave(user, now);
            CircleSlashArt.tickCurrentWave(user, now);
            return;
        }
        if (!CircleSlashArt.hasPendingRepeat(user)) {
            CircleSlashArt.clearActivation(user);
        }
    }

    public static boolean shouldReplaceVanillaCircleSlash(LivingEntity user) {
        if (user == null || !CircleSlashArt.isWaveActive(user, user.level().getGameTime())) {
            return false;
        }
        return user.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).map(state -> CircleSlashArt.isCircleSlashArtId(state.getSlashArtsKey())).orElse(false);
    }

    private static void tickCurrentWave(LivingEntity user, long now) {
        int triggeredCount;
        AddonConfig.CircleSlashTuning tuning = CircleSlashArt.resolveActiveTuning(user);
        long startTick = user.getPersistentData().getLong(ACTIVE_START_TICK_PATH);
        int elapsedTicks = (int)Math.max(0L, now - startTick + 1L);
        int targetTriggeredCount = CircleSlashArt.computeTriggeredCount(elapsedTicks, tuning.attackDurationTicks(), tuning.slashCount());
        for (triggeredCount = user.getPersistentData().getInt(ACTIVE_TRIGGERED_COUNT_PATH); triggeredCount < targetTriggeredCount; ++triggeredCount) {
            int direction = CircleSlashArt.resolveDirection(user);
            boolean includeBlades = direction == -1 || user.getPersistentData().getBoolean(REPEAT_BLADE_ENABLED_PATH);
            CircleSlashArt.spawnCircleSlashSequence(user, tuning, triggeredCount, direction, includeBlades);
        }
        user.getPersistentData().putInt(ACTIVE_TRIGGERED_COUNT_PATH, triggeredCount);
        if (now >= user.getPersistentData().getLong(ACTIVE_UNTIL_TICK_PATH) && triggeredCount >= tuning.slashCount() && !CircleSlashArt.hasPendingRepeat(user)) {
            CircleSlashArt.clearActivation(user);
        }
    }

    private static void spawnCircleSlashSequence(LivingEntity user, AddonConfig.CircleSlashTuning tuning, int index, int direction, boolean includeBlades) {
        float yawOffset = CircleSlashArt.resolveYawOffset(index, tuning.slashCount(), direction);
        if (tuning.slashDamage() > 0.0) {
            CircleSlashArt.spawnScaledCircleSlash(user, yawOffset, tuning.slashDamage(), (float)tuning.slashSizeScale());
        }
        if (includeBlades && tuning.bladeDamage() > 0.0) {
            CircleSlashArt.spawnCircleBlade(user, yawOffset, tuning);
        }
    }

    private static void spawnScaledCircleSlash(LivingEntity user, float yawOffset, double damage, float sizeScale) {
        ItemStack blade = user.getMainHandItem();
        if (!blade.getCapability(ItemSlashBlade.BLADESTATE).isPresent()) {
            return;
        }
        Vec3 spawnPos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(user.getLookAngle().scale(0.3));
        EntitySlashEffect slashEffect = new EntitySlashEffect(SlashBlade.RegistryEvents.SlashEffect, user.level());
        SharedBladeVisual.enable(slashEffect);
        slashEffect.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        slashEffect.setOwner((Entity)user);
        slashEffect.setRotationRoll(0.0f);
        slashEffect.setYRot(user.getYRot() - 22.5f + yawOffset);
        slashEffect.setXRot(0.0f);
        slashEffect.setColor(CircleSlashArt.readBladeColor(blade));
        slashEffect.setMute(false);
        slashEffect.setIsCritical(true);
        slashEffect.setDamage(damage);
        slashEffect.setKnockBack(KnockBacks.cancel);
        slashEffect.setBaseSize(Math.max(0.1f, sizeScale));
        user.getCapability(ConcentrationRankCapabilityProvider.RANK_POINT).ifPresent(rank -> slashEffect.setRank(rank.getRankLevel(user.level().getGameTime())));
        user.level().addFreshEntity((Entity)slashEffect);
    }

    private static void spawnCircleBlade(LivingEntity user, float yawOffset, AddonConfig.CircleSlashTuning tuning) {
        Vec3 direction = Vec3.directionFromRotation((float)0.0f, (float)(user.getYRot() + yawOffset)).normalize();
        Vec3 spawnPos = user.position().add(0.0, (double)user.getBbHeight() * 0.75, 0.0).add(direction.scale(0.45));
        CrossDriveEntity drive = new CrossDriveEntity((EntityType<? extends Projectile>)((EntityType)CSAEntityRegistry.CROSS_DRIVE.get()), user.level());
        drive.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        drive.setOwner((Entity)user);
        drive.setBladeVariant(CrossDriveEntity.BladeVariant.VANILLA_DRIVE);
        drive.setDamageKind(CrossDriveEntity.DamageKind.NORMAL);
        drive.setColor(CircleSlashArt.readBladeColor(user.getMainHandItem()));
        drive.setVisualScale((float)tuning.bladeSizeScale());
        drive.starFantasy$setLibraryVisual(true);
        drive.setHitboxScale((float)tuning.bladeSizeScale());
        drive.setBaseSize((float)tuning.bladeSizeScale());
        drive.setLifetime(tuning.bladeLifetime());
        drive.setRotationRoll(0.0f);
        drive.setSpeed((float)tuning.bladeSpeed());
        drive.setDamage(tuning.bladeDamage());
        drive.setIsCritical(true);
        drive.setKnockBack(KnockBacks.cancel);
        drive.shoot(direction.x, direction.y, direction.z, drive.getSpeed(), 0.0f);
        user.level().addFreshEntity((Entity)drive);
    }

    private static int computeTriggeredCount(int elapsedTicks, int attackDurationTicks, int slashCount) {
        int safeDuration = Math.max(1, attackDurationTicks);
        int safeCount = Math.max(1, slashCount);
        int progressed = Math.min(safeDuration, Math.max(0, elapsedTicks));
        int triggered = (int)Math.floor((double)progressed * (double)safeCount / (double)safeDuration);
        return Math.min(safeCount, triggered);
    }

    private static float resolveYawOffset(int index, int slashCount, int direction) {
        int safeCount = Math.max(1, slashCount);
        float step = 360.0f / (float)safeCount;
        return 180.0f + (float)direction * step * (float)index;
    }

    private static void markActivated(LivingEntity user, CircleSlashVariant variant, boolean scheduleRepeat, boolean repeatBladeEnabled) {
        AddonConfig.CircleSlashTuning tuning = CircleSlashArt.resolveTuning(variant);
        long now = user.level().getGameTime();
        user.getPersistentData().putLong(ACTIVE_START_TICK_PATH, now);
        user.getPersistentData().putLong(ACTIVE_UNTIL_TICK_PATH, now + (long)Math.max(1, tuning.attackDurationTicks()));
        user.getPersistentData().putInt(ACTIVE_TRIGGERED_COUNT_PATH, 0);
        user.getPersistentData().putString(ACTIVE_VARIANT_PATH, variant.serializedName);
        user.getPersistentData().putInt(ACTIVE_DIRECTION_PATH, -1);
        if (scheduleRepeat) {
            user.getPersistentData().putBoolean(REPEAT_PENDING_PATH, true);
            user.getPersistentData().putBoolean(REPEAT_BLADE_ENABLED_PATH, repeatBladeEnabled);
            user.getPersistentData().putLong(REPEAT_READY_TICK_PATH, now + (long)Math.max(1, tuning.attackDurationTicks()) + 10L);
        } else {
            user.getPersistentData().remove(REPEAT_PENDING_PATH);
            user.getPersistentData().remove(REPEAT_READY_TICK_PATH);
            user.getPersistentData().remove(REPEAT_BLADE_ENABLED_PATH);
        }
    }

    private static boolean isWaveActive(LivingEntity user, long now) {
        if (!user.getPersistentData().contains(ACTIVE_UNTIL_TICK_PATH)) {
            return false;
        }
        return now <= user.getPersistentData().getLong(ACTIVE_UNTIL_TICK_PATH);
    }

    private static boolean hasPendingRepeat(LivingEntity user) {
        return user.getPersistentData().getBoolean(REPEAT_PENDING_PATH);
    }

    private static void startRepeatWave(LivingEntity user, long now) {
        AddonConfig.CircleSlashTuning tuning = CircleSlashArt.resolveActiveTuning(user);
        user.getPersistentData().putLong(ACTIVE_START_TICK_PATH, now);
        user.getPersistentData().putLong(ACTIVE_UNTIL_TICK_PATH, now + (long)Math.max(1, tuning.attackDurationTicks()));
        user.getPersistentData().putInt(ACTIVE_TRIGGERED_COUNT_PATH, 0);
        user.getPersistentData().putInt(ACTIVE_DIRECTION_PATH, 1);
        user.getPersistentData().remove(REPEAT_PENDING_PATH);
        user.getPersistentData().remove(REPEAT_READY_TICK_PATH);
    }

    private static int resolveDirection(LivingEntity user) {
        if (!user.getPersistentData().contains(ACTIVE_DIRECTION_PATH)) {
            return -1;
        }
        return user.getPersistentData().getInt(ACTIVE_DIRECTION_PATH);
    }

    private static void clearActivation(LivingEntity user) {
        user.getPersistentData().remove(ACTIVE_START_TICK_PATH);
        user.getPersistentData().remove(ACTIVE_UNTIL_TICK_PATH);
        user.getPersistentData().remove(ACTIVE_TRIGGERED_COUNT_PATH);
        user.getPersistentData().remove(ACTIVE_VARIANT_PATH);
        user.getPersistentData().remove(ACTIVE_DIRECTION_PATH);
        user.getPersistentData().remove(REPEAT_PENDING_PATH);
        user.getPersistentData().remove(REPEAT_READY_TICK_PATH);
    }

    private static int readBladeColor(ItemStack stack) {
        return stack.getCapability(ItemSlashBlade.BLADESTATE).map(ISlashBladeState::getColorCode).orElse(65520);
    }

    private static AddonConfig.CircleSlashTuning resolveActiveTuning(LivingEntity user) {
        return CircleSlashArt.resolveTuning(CircleSlashArt.resolveVariant(user));
    }

    private static AddonConfig.CircleSlashTuning resolveTuning(CircleSlashVariant variant) {
        return switch (variant) {
            case EX -> AddonConfig.circleSlashEx();
            case FINAL -> AddonConfig.circleSlashFinal();
            default -> AddonConfig.circleSlash();
        };
    }

    private static CircleSlashVariant resolveVariant(LivingEntity user) {
        if (!user.getPersistentData().contains(ACTIVE_VARIANT_PATH)) {
            return CircleSlashVariant.BASE;
        }
        return CircleSlashVariant.fromSerialized(user.getPersistentData().getString(ACTIVE_VARIANT_PATH));
    }

    private static boolean isCircleSlashArtId(ResourceLocation slashArtId) {
        return CIRCLE_SLASH_ART_ID.equals((Object)slashArtId) || CIRCLE_SLASH_EX_ART_ID.equals((Object)slashArtId) || CIRCLE_SLASH_FINAL_ART_ID.equals((Object)slashArtId);
    }

    private static enum CircleSlashVariant {
        BASE("circle_slash"),
        EX("circle_slash_ex"),
        FINAL("circle_slash_final");

        private final String serializedName;

        private CircleSlashVariant(String serializedName) {
            this.serializedName = serializedName;
        }

        private static CircleSlashVariant fromSerialized(String serializedName) {
            for (CircleSlashVariant variant : CircleSlashVariant.values()) {
                if (!variant.serializedName.equals(serializedName)) continue;
                return variant;
            }
            return BASE;
        }
    }
}
