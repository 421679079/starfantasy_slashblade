package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class DimensionalSlashExSettings {
    public enum Shape {
        STANDARD(200, 1.0F),
        FINAL_ART(380, 1.5F);

        public final int activeTicks;
        public final double pullRadius, explosionRadius, superPullRadius;
        public final double superBlackHoleForwardDistance, superBlackHoleYOffset;
        public final float riftScale;

        Shape(int activeTicks, float sizeMultiplier) {
            this.activeTicks = activeTicks;
            this.pullRadius = 14.0 * sizeMultiplier;
            this.explosionRadius = 12.0 * sizeMultiplier;
            this.superPullRadius = 20.0 * sizeMultiplier;
            this.superBlackHoleForwardDistance = 5.0 * sizeMultiplier;
            this.superBlackHoleYOffset = 6.0 * sizeMultiplier;
            this.riftScale = 0.5F * sizeMultiplier;
        }
    }

    private final Shape shape;
    private final double superBlackHolePullStrength;
    private final int superA5TransitionTicks;

    private final ForgeConfigSpec.DoubleValue pullDamageMultiplier;
    private final ForgeConfigSpec.DoubleValue explosionDamageMultiplier;
    private final ForgeConfigSpec.IntValue cooldownTicks;
    private final ForgeConfigSpec.DoubleValue superTotalDamage;
    private final ForgeConfigSpec.IntValue superHitCount;
    private final ForgeConfigSpec.DoubleValue superRequiredRank;
    private final ForgeConfigSpec.DoubleValue postBurstRank;
    private final ForgeConfigSpec.IntValue superCooldownTicks;

    public DimensionalSlashExSettings(ForgeConfigSpec.Builder builder, Shape shape) {
        this.shape = shape;
        this.superBlackHolePullStrength = 2.0;
        this.superA5TransitionTicks = 15;
        this.pullDamageMultiplier = builder.comment("每次牵引的攻击力倍率").defineInRange(
                "pull_damage_multiplier", 1.0, 0.0, 9999.0);
        this.explosionDamageMultiplier = builder.comment("爆炸的攻击力倍率").defineInRange(
                "explosion_damage_multiplier", 8.0, 0.0, 9999.0);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 400, 0, 24000);
        builder.push("super");
        this.superTotalDamage = builder.comment("超SA的攻击力倍率").defineInRange("super_total_damage", 30.0, 0.0, 9999.0);
        this.superHitCount = builder.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("super_hit_count", 12, 1, 200);
        this.superRequiredRank = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.5, 0.0, 999.0);
        this.postBurstRank = builder.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank", 0.0, 0.0, 999.0);
        this.superCooldownTicks = builder.comment("超SA的冷却时间").defineInRange(
                "super_cooldown_ticks", 160, 0, 24000);
        builder.pop();
    }

    public AddonConfig.DimensionalSlashExTuning snapshot() {
        return new AddonConfig.DimensionalSlashExTuning(
                (Double)this.pullDamageMultiplier.get(),
                (Double)this.explosionDamageMultiplier.get(),
                this.shape.explosionRadius,
                this.shape,
                this.superBlackHolePullStrength,
                this.superA5TransitionTicks,
                this.shape.superBlackHoleYOffset,
                (Double)this.superTotalDamage.get(),
                (Integer)this.superHitCount.get(),
                (Double)this.superRequiredRank.get(),
                (Double)this.postBurstRank.get(),
                (Integer)this.cooldownTicks.get(),
                (Integer)this.superCooldownTicks.get()
        );
    }
}
