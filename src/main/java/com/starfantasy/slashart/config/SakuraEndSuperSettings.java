package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SakuraEndSuperSettings {
    private final ForgeConfigSpec.DoubleValue slashDamage;
    private final ForgeConfigSpec.IntValue cooldownTicks;
    private final ForgeConfigSpec.DoubleValue superRequiredRank, postBurstRank, superBurstDamageMultiplier;
    private final ForgeConfigSpec.IntValue superBurstHitCount;

    public SakuraEndSuperSettings(ForgeConfigSpec.Builder builder) {
        slashDamage = builder.comment("每段斩击造成的伤害。").defineInRange("slash_damage", 0.4, 0.0, 999.0);
        cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 100, 0, 24000);
        builder.push("super");
        superRequiredRank = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        postBurstRank = builder.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank", 0.0, 0.0, 999.0);
        superBurstDamageMultiplier = builder.comment("超SA的攻击力倍率").defineInRange("super_burst_damage_multiplier", 20.0, 0.0, 9999.0);
        superBurstHitCount = builder.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("super_burst_hit_count", 12, 6, 200);
        builder.pop();
    }

    public record SuperTuning(double superRequiredRank, double postBurstRank,
                              double superBurstDamageMultiplier, int superBurstHitCount) {}

    public SuperTuning superTuning() {
        return new SuperTuning(superRequiredRank.get(), postBurstRank.get(),
                superBurstDamageMultiplier.get(), Math.max(6, superBurstHitCount.get()));
    }

    public double slashDamage() {
        return (Double)this.slashDamage.get();
    }

    public int cooldownTicks() {
        return (Integer)this.cooldownTicks.get();
    }
}
