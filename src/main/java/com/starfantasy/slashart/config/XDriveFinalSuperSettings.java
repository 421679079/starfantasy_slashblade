package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class XDriveFinalSuperSettings {
    public static final double SLASH_SIZE_SCALE = 2.0;
    public static final double STATIC_BLADE_SIZE_SCALE = 1.5;
    public static final double BLADE_Y_OFFSET = 3.0;
    public static final double BLADE_SPEED = 3.0;
    public static final int BLADE_DECEL_TICKS = 30;
    public static final double BLADE_LIFETIME = 100.0;
    public static final int BURST_DELAY_TICKS = 30;

    private final ForgeConfigSpec.DoubleValue superRequiredRank;
    private final ForgeConfigSpec.DoubleValue postBurstRank;
    private final ForgeConfigSpec.DoubleValue bladeDamage;
    private final ForgeConfigSpec.DoubleValue burstTotalDamageMultiplier;
    private final ForgeConfigSpec.IntValue burstHitCount;
    private final ForgeConfigSpec.IntValue superCooldownTicks;

    public XDriveFinalSuperSettings(ForgeConfigSpec.Builder builder) {
        this.superRequiredRank = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.5, 0.0, 999.0);
        this.postBurstRank = builder.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank", 0.0, 0.0, 999.0);
        this.bladeDamage = builder.comment("每段幻影刃造成的伤害。").defineInRange("blade_damage", 1.8, 0.0, 999.0);
        this.burstTotalDamageMultiplier = builder.comment("超SA的攻击力倍率").defineInRange("burst_total_damage_multiplier", 30.0, 0.0, 9999.0);
        this.burstHitCount = builder.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("burst_hit_count", 12, 1, 200);
        this.superCooldownTicks = builder.comment("超SA的冷却时间").defineInRange("super_cooldown_ticks", 160, 0, 24000);
    }

    public AddonConfig.XDriveFinalSuperTuning snapshot() {
        return new AddonConfig.XDriveFinalSuperTuning(
                this.superRequiredRank.get(),
                this.postBurstRank.get(),
                XDriveFinalSuperSettings.SLASH_SIZE_SCALE,
                XDriveFinalSuperSettings.STATIC_BLADE_SIZE_SCALE,
                XDriveFinalSuperSettings.BLADE_Y_OFFSET,
                XDriveFinalSuperSettings.BLADE_SPEED,
                XDriveFinalSuperSettings.BLADE_DECEL_TICKS,
                XDriveFinalSuperSettings.BLADE_LIFETIME,
                this.bladeDamage.get(),
                XDriveFinalSuperSettings.BURST_DELAY_TICKS,
                this.superCooldownTicks.get(),
                this.burstTotalDamageMultiplier.get(),
                this.burstHitCount.get()
        );
    }
}
