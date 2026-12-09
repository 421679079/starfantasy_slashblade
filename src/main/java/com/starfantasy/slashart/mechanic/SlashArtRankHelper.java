package com.starfantasy.slashart.mechanic;
import mods.flammpfeil.slashblade.capability.concentrationrank.CapabilityConcentrationRank;
import net.minecraft.world.entity.LivingEntity;
public final class SlashArtRankHelper {
    private SlashArtRankHelper() {}
    public static double getDisplayedRankLevel(LivingEntity entity) {
        if (entity == null) {
            return 0.0;
        }
        return entity.getCapability(CapabilityConcentrationRank.RANK_POINT).map(rank -> rank.getRankLevel(entity.level().getGameTime())).orElse(0.0f);
    }

    public static boolean tryConsumeDisplayedRankUnits(LivingEntity entity, double requiredUnits, double consumedUnits) {
        double safeRequiredUnits = Math.max(0.0, requiredUnits);
        double safeConsumedUnits = Math.max(0.0, consumedUnits);
        if (safeRequiredUnits <= 0.0 && safeConsumedUnits <= 0.0) {
            return true;
        }
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        return entity.getCapability(CapabilityConcentrationRank.RANK_POINT).map(rank -> {
            double displayedRankLevel = rank.getRankLevel(entity.level().getGameTime());
            if (displayedRankLevel + 1.0E-6 < safeRequiredUnits) {
                return false;
            }
            long rawCost = SlashArtRankHelper.convertDisplayedRankUnitsToRawPoints(safeConsumedUnits, rank.getUnitCapacity());
            if (rawCost > 0L && rank.getRankPoint(entity.level().getGameTime()) < rawCost) {
                return false;
            }
            if (rawCost > 0L) {
                rank.addRankPoint(entity, -rawCost);
            }
            return true;
        }).orElse(false);
    }

    public static void setDisplayedRankLevel(LivingEntity entity, double targetUnits) {
        double safeTargetUnits = Math.max(0.0, targetUnits);
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        entity.getCapability(CapabilityConcentrationRank.RANK_POINT).ifPresent(rank -> {
            long currentRaw;
            long targetRaw = SlashArtRankHelper.convertDisplayedRankUnitsToRawPoints(safeTargetUnits, rank.getUnitCapacity());
            long delta = targetRaw - (currentRaw = rank.getRankPoint(entity.level().getGameTime()));
            if (delta != 0L) {
                rank.addRankPoint(entity, delta);
            }
        });
    }

    public static void addDisplayedRankUnits(LivingEntity entity, double addedUnits) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        entity.getCapability(CapabilityConcentrationRank.RANK_POINT).ifPresent(rank -> {
            long delta = SlashArtRankHelper.convertDisplayedRankUnitsToRawPoints(addedUnits, rank.getUnitCapacity());
            if (delta != 0L) {
                rank.addRankPoint(entity, delta);
            }
        });
    }

    private static long convertDisplayedRankUnitsToRawPoints(double displayedUnits, long unitCapacity) {
        return Math.round(displayedUnits * (double)unitCapacity);
    }
}
