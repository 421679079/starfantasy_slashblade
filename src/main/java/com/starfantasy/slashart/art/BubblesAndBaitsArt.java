package com.starfantasy.slashart.art;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.ConfigurableJudgementCutEntity;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import com.starfantasy.slashart.util.ShimmeringText;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class BubblesAndBaitsArt extends SlashArts {
    public static final ResourceLocation ID = StarFantasySlashArtMod.id("bubbles_and_baits");
    private static final double TIDE_MIN_CAST_DISTANCE = 10.0;
    private static final double TIDE_MAX_LOCK_DISTANCE = 20.0;
    private static final double ENHANCED_DAMAGE_MULTIPLIER = 1.5;

    public BubblesAndBaitsArt() {
        super(DimensionalSlashArt::activate);
        setComboStateJust(DimensionalSlashArt::activateJust);
        setComboStateSuper(DimensionalSlashArt::activate);
    }

    @Override
    public Component getDescription() {
        return ShimmeringText.bubbles(super.getDescription());
    }

    static ConfigurableJudgementCutEntity spawn(LivingEntity user, boolean critical) {
        if (!(user.level() instanceof ServerLevel level)) {
            return null;
        }
        ItemStack blade = user.getMainHandItem();
        if (SlashArtCooldownHelper.hasActiveCooldown(blade, level.getGameTime())) return null;
        var tuning = AddonConfig.bubblesAndBaits();
        int castCount = DimensionalSlashArt.recordSuccessfulCast(user, blade, tuning, DimensionalSlashArt.BUBBLES_RECASTS);
        if (castCount <= 0) {
            return null;
        }

        DimensionalSlashArt.addRecastRankReward(user, tuning, castCount);
        Entity lockedTarget = DimensionalSlashArt.lockedTarget(user, blade);
        Vec3 targetPosition = DimensionalSlashArt.resolveTargetPosition(user, lockedTarget);
        int color = DimensionalSlashArt.readColor(blade);
        double rank = SlashArtRankHelper.getDisplayedRankLevel(user);
        double comboMultiplier = 1.0 + DimensionalSlashArt.resolveRecastDamageBonus(tuning, castCount);
        ConfigurableJudgementCutEntity cut = null;
        if (rank + 1.0E-6 >= tuning.superRequiredRank() && !DimensionalTideFinisher.isOnCooldown(blade, level.getGameTime())) {
            Vec3 floor = resolveTideFloor(level, user, targetPosition, lockedTarget != null);
            if (!DimensionalTideFinisher.start(level, user, blade, floor, tuning, comboMultiplier)) {
                return null;
            }
        } else {
            boolean enhanced = rank + 1.0E-6 >= 5.0;
            double range = enhanced ? 5.0 : 3.5;
            double totalDamage = DimensionalSlashArt.resolveScaledDamage(user, tuning.totalDamage() * (enhanced ? ENHANCED_DAMAGE_MULTIPLIER : 1.0) * comboMultiplier);
            cut = DimensionalSlashArt.spawnCut(user, targetPosition, color, rank, critical, enhanced, range, 5, totalDamage);
        }
        if (tuning.maxRecastCount() == 0 && user instanceof Player player) DimensionalSlashArt.applyConfiguredCooldown(player, blade);
        return cut;
    }

    private static Vec3 resolveTideFloor(ServerLevel level, LivingEntity user, Vec3 target, boolean locked) {
        Vec3 eye = user.getEyePosition();
        Vec3 offset = target.subtract(eye);
        double distance = offset.length();
        double max = locked ? TIDE_MAX_LOCK_DISTANCE : Double.POSITIVE_INFINITY;
        Vec3 direction = distance < 1.0E-6 ? user.getLookAngle() : offset.scale(1.0 / distance);
        Vec3 aim = eye.add(direction.scale(Mth.clamp(distance, TIDE_MIN_CAST_DISTANCE, max)));

        double probeY = Math.max(aim.y, Math.min(eye.y, target.y));
        Vec3 floor = DimensionalSlashArt.findGroundBelow(level, new Vec3(aim.x, probeY, aim.z));
        if (floor == null) return aim;
        double floorDistance = eye.distanceTo(floor);
        double bounded = Mth.clamp(floorDistance, TIDE_MIN_CAST_DISTANCE, max);
        if (bounded == floorDistance) return floor;

        double dy = floor.y - eye.y;
        if (Math.abs(dy) > bounded) return aim;
        Vec3 heading = new Vec3(direction.x, 0, direction.z);
        heading = heading.lengthSqr() < 1.0E-10 ? Vec3.directionFromRotation(0, user.getYRot()) : heading.normalize();
        Vec3 edge = eye.add(heading.scale(Math.sqrt(bounded * bounded - dy * dy)));
        Vec3 supported = DimensionalSlashArt.findGroundBelow(level, new Vec3(edge.x, floor.y, edge.z));
        return supported != null && Math.abs(supported.y - floor.y) < 1.0E-5 ? supported : aim;
    }
}
