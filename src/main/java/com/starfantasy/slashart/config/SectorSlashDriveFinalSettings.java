package com.starfantasy.slashart.config;

import com.starfantasy.slashart.config.AddonConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SectorSlashDriveFinalSettings {
    private static final int CHAIN_INTERVAL_TICKS = 6;
    private static final int MAX_TARGETS = 20;
    private static final double CONTROL_RANGE = 30.0;
    private static final int CONTROL_DURATION_TICKS = 60;
    private static final int CONTROL_SWORD_COUNT = 3;
    private static final double CONTROL_SWORD_VISUAL_SCALE = 2.0;
    private static final double JUDGEMENT_CUT_VISUAL_SCALE = 2.0;
    private static final boolean VOID_SLASH_INVULNERABLE = true;
    private static final boolean SYNC_SCREEN_EFFECTS_TO_NEARBY_PLAYERS = true;
    private static final double SCREEN_EFFECT_SYNC_RANGE = 0.0;

    private final ForgeConfigSpec.DoubleValue superRequiredRank;
    private final ForgeConfigSpec.DoubleValue postBurstRank;
    private final ForgeConfigSpec.DoubleValue explosionDamageMultiplier;
    private final ForgeConfigSpec.IntValue explosionSplitHits;
    private final ForgeConfigSpec.IntValue cooldownTicks;

    public SectorSlashDriveFinalSettings(ForgeConfigSpec.Builder builder) {
        this.superRequiredRank = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.5, 0.0, 999.0);
        this.postBurstRank = builder.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank", 0.0, 0.0, 999.0);
        this.explosionDamageMultiplier = builder.comment("超SA的攻击力倍率").defineInRange("explosion_damage_multiplier", 30.0, 0.0, 999.0);
        this.explosionSplitHits = builder.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("explosion_split_hits", 12, 1, 64);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 160, 0, 24000);
    }

    public AddonConfig.SectorSlashDriveFinalTuning snapshot() {
        double controlRangeValue = CONTROL_RANGE;
        double effectiveScreenRange = SCREEN_EFFECT_SYNC_RANGE <= 0.0 ? controlRangeValue : SCREEN_EFFECT_SYNC_RANGE;
        AddonConfig.SectorSlashDriveTuning stageOne = AddonConfig.sectorSlashDrive();
        AddonConfig.SectorSlashDriveTuning stageTwo = AddonConfig.sectorSlashDriveEx();
        return new AddonConfig.SectorSlashDriveFinalTuning(
                new AddonConfig.SectorSlashDriveFinalDriveTuning(stageOne.totalFanAngle(), stageOne.bladeCount(), stageOne.bladeDamageMultiplier(), stageOne.speed(), stageOne.lifetime(), stageOne.sizeScale()),
                new AddonConfig.SectorSlashDriveFinalDriveTuning(stageTwo.totalFanAngle(), stageTwo.bladeCount(), stageTwo.bladeDamageMultiplier(), stageTwo.speed(), stageTwo.lifetime(), stageTwo.sizeScale()),
                CHAIN_INTERVAL_TICKS,
                (Double)this.superRequiredRank.get(),
                (Double)this.postBurstRank.get(),
                MAX_TARGETS,
                controlRangeValue,
                CONTROL_DURATION_TICKS,
                CONTROL_SWORD_COUNT,
                (Double)this.explosionDamageMultiplier.get(),
                (Integer)this.explosionSplitHits.get(),
                CONTROL_SWORD_VISUAL_SCALE,
                JUDGEMENT_CUT_VISUAL_SCALE,
                VOID_SLASH_INVULNERABLE,
                SYNC_SCREEN_EFFECTS_TO_NEARBY_PLAYERS,
                effectiveScreenRange,
                (Integer)this.cooldownTicks.get()
        );
    }
}
