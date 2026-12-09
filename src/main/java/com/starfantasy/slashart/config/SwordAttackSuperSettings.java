package com.starfantasy.slashart.config;

import com.starfantasy.slashart.config.AddonConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SwordAttackSuperSettings {
    private static final double SUPER_BURST_RADIUS = 30.0;

    private final ForgeConfigSpec.DoubleValue weaponAttackScale;
    private final ForgeConfigSpec.IntValue cooldownTicks;
    private final ForgeConfigSpec.DoubleValue superRequiredRank;
    private final ForgeConfigSpec.DoubleValue postBurstRank;
    private final ForgeConfigSpec.DoubleValue superBurstDamageMultiplier;
    private final ForgeConfigSpec.IntValue superBurstHitCount;

    public SwordAttackSuperSettings(ForgeConfigSpec.Builder builder) {
        this.weaponAttackScale = builder.comment("每个幻影剑以及超SA前六次星矢小爆炸的攻击力倍率").defineInRange("weapon_attack_scale", 0.5, 0.0, 999.0);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 160, 0, 24000);
        builder.push("super");
        this.superRequiredRank = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.5, 0.0, 999.0);
        this.postBurstRank = builder.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank", 0.0, 0.0, 999.0);
        this.superBurstDamageMultiplier = builder.comment("超SA的攻击力倍率").defineInRange("super_burst_damage_multiplier", 30.0, 0.0, 9999.0);
        this.superBurstHitCount = builder.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("super_burst_hit_count", 12, 1, 200);
        builder.pop();
    }

    public AddonConfig.SwordAttackSuperTuning snapshot() {
        return new AddonConfig.SwordAttackSuperTuning(
                (Double)this.weaponAttackScale.get(),
                (Integer)this.cooldownTicks.get(),
                (Double)this.superRequiredRank.get(),
                (Double)this.postBurstRank.get(),
                (Double)this.superBurstDamageMultiplier.get(),
                (Integer)this.superBurstHitCount.get(),
                SUPER_BURST_RADIUS
        );
    }
}
