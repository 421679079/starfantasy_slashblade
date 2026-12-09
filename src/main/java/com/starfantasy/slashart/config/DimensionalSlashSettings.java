package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class DimensionalSlashSettings {
    private static final int VANILLA_CHARGE_TICKS = 9;

    private final double range;
    private final int hitCount;
    private final double superRange;
    private final int superHitCount;
    private final double superPullRange;

    private final ForgeConfigSpec.DoubleValue totalDamage;
    private final ForgeConfigSpec.DoubleValue superTotalDamage;
    private final ForgeConfigSpec.DoubleValue superRequiredRank;
    private final ForgeConfigSpec.DoubleValue superRankCost;
    private final ForgeConfigSpec.IntValue cooldownTicks;
    private final ForgeConfigSpec.IntValue maxRecastCount;
    private final ForgeConfigSpec.IntValue recastGraceTicks;
    private final ForgeConfigSpec.IntValue recastGraceDecayTicks;
    private final ForgeConfigSpec.IntValue minimumRecastGraceTicks;
    private final ForgeConfigSpec.DoubleValue recastDamageBonusPerCast;
    private final ForgeConfigSpec.DoubleValue recastDamageBonusCap;
    private final ForgeConfigSpec.DoubleValue recastRankRewardBase;
    private final ForgeConfigSpec.DoubleValue recastRankRewardStep;
    private final ForgeConfigSpec.DoubleValue recastRankRewardCap;

    public DimensionalSlashSettings(ForgeConfigSpec.Builder builder) {
        this.range = 2.5;
        this.hitCount = 5;
        this.superRange = 5.0;
        this.superHitCount = 5;
        this.superPullRange = 12.0;
        this.totalDamage = builder.comment("SA的攻击力倍率").defineInRange("total_damage", 1.5, 0.0, 9999.0);
        this.superRequiredRank = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        this.superRankCost = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 100, 0, 24000);
        this.maxRecastCount = builder.comment("次元斩的最大连发次数").defineInRange("max_recast_count", 999, 0, 9999);
        this.recastGraceTicks = builder.comment("次元斩连发的输入窗口时间").defineInRange("recast_grace_ticks", 15, 1, 200);
        this.recastGraceDecayTicks = builder.comment("每次连发减少的窗口时间").defineInRange("recast_grace_decay_ticks", 1, 0, 200);
        this.minimumRecastGraceTicks = builder.comment("连发窗口时间的下限").defineInRange("minimum_recast_grace_ticks", 11, 1, 200);
        this.recastDamageBonusPerCast = builder.comment("连发成功的伤害奖励").defineInRange("recast_damage_bonus_per_cast", 0.05, 0.0, 9999.0);
        this.recastDamageBonusCap = builder.comment("连发伤害奖励的上限").defineInRange("recast_damage_bonus_cap", 0.5, 0.0, 9999.0);
        this.recastRankRewardBase = builder.comment("连发成功的评分奖励").defineInRange("recast_rank_reward_base", 0.05, 0.0, 9999.0);
        this.recastRankRewardStep = builder.comment("连发成功的评分叠加奖励").defineInRange("recast_rank_reward_step", 0.025, 0.0, 9999.0);
        this.recastRankRewardCap = builder.comment("连发成功的评分奖励上限").defineInRange("recast_rank_reward_cap", 0.525, 0.0, 9999.0);
        builder.push("super");
        this.superTotalDamage = builder.comment("超SA的攻击力倍率").defineInRange("super_total_damage", 3.0, 0.0, 9999.0);
        builder.pop();
    }

    public AddonConfig.DimensionalSlashTuning snapshot() {
        return new AddonConfig.DimensionalSlashTuning(
                this.range,
                (Double)this.totalDamage.get(),
                this.hitCount,
                this.superRange,
                (Double)this.superTotalDamage.get(),
                this.superHitCount,
                (Double)this.superRequiredRank.get(),
                (Double)this.superRankCost.get(),
                this.superPullRange,
                (Integer)this.cooldownTicks.get(),
                (Integer)this.maxRecastCount.get(),
                (Integer)this.recastGraceTicks.get(),
                (Integer)this.recastGraceDecayTicks.get(),
                (Integer)this.minimumRecastGraceTicks.get(),
                (Double)this.recastDamageBonusPerCast.get(),
                (Double)this.recastDamageBonusCap.get(),
                (Double)this.recastRankRewardBase.get(),
                (Double)this.recastRankRewardStep.get(),
                (Double)this.recastRankRewardCap.get()
        );
    }
}
