package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class XDriveExSettings {
    private final ForgeConfigSpec.IntValue minimumRounds;
    private final ForgeConfigSpec.DoubleValue slashDamageMultiplier;
    private final ForgeConfigSpec.DoubleValue finisherDamageMultiplier;
    private final ForgeConfigSpec.DoubleValue roundRankGain;
    private final ForgeConfigSpec.DoubleValue movementSpeedLimit;
    private final ForgeConfigSpec.IntValue cooldownTicks;

    public XDriveExSettings(ForgeConfigSpec.Builder builder) {
        minimumRounds = builder.comment("最少连斩轮数。").defineInRange("minimum_rounds", 3, 1, 7);
        slashDamageMultiplier = builder.comment("每轮连斩的攻击力倍率。").defineInRange("slash_damage_multiplier", 0.7, 0.0, 999.0);
        finisherDamageMultiplier = builder.comment("终结一击的攻击力倍率。").defineInRange("finisher_damage_multiplier", 2.0, 0.0, 999.0);
        roundRankGain = builder.comment("每轮首刀命中敌人时获得的评分；可配置为负数作为评分消耗。").defineInRange("round_rank_gain", 0.4, -999.0, 999.0);
        movementSpeedLimit = builder.comment("连斩期间限制移动速度").defineInRange("movement_speed_limit", 0.1, 0.0, Double.MAX_VALUE);
        cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 160, 0, 24000);
    }

    public AddonConfig.XDriveExTuning snapshot() {
        return new AddonConfig.XDriveExTuning(minimumRounds.get(), slashDamageMultiplier.get(),
                finisherDamageMultiplier.get(), roundRankGain.get(), movementSpeedLimit.get(), cooldownTicks.get());
    }
}
