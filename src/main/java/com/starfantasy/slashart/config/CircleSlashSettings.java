package com.starfantasy.slashart.config;

import com.starfantasy.slashart.config.AddonConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CircleSlashSettings {
    private final int slashCount;
    private final int attackDurationTicks;
    private final double slashSizeScale;
    private final double bladeSpeed;
    private final double bladeSizeScale;
    private final int bladeLifetime;

    private final ForgeConfigSpec.DoubleValue slashDamage;
    private final ForgeConfigSpec.DoubleValue bladeDamage;
    private final ForgeConfigSpec.IntValue cooldownTicks;

    public CircleSlashSettings(
            ForgeConfigSpec.Builder builder,
            String artName,
            double defaultSlashDamage,
            int defaultSlashCount,
            int defaultAttackDurationTicks,
            double defaultSlashSizeScale,
            double defaultBladeDamage,
            double defaultBladeSpeed,
            double defaultBladeSizeScale,
            int defaultBladeLifetime,
            int defaultCooldownTicks) {
        this.slashCount = defaultSlashCount;
        this.attackDurationTicks = defaultAttackDurationTicks;
        this.slashSizeScale = defaultSlashSizeScale;
        this.bladeSpeed = defaultBladeSpeed;
        this.bladeSizeScale = defaultBladeSizeScale;
        this.bladeLifetime = defaultBladeLifetime;
        this.slashDamage = builder.comment("每段斩击造成的伤害。").defineInRange("slash_damage", defaultSlashDamage, 0.0, 999.0);
        this.bladeDamage = builder.comment("每段幻影刃造成的伤害。").defineInRange("blade_damage", defaultBladeDamage, 0.0, 999.0);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
    }

    public AddonConfig.CircleSlashTuning snapshot() {
        return new AddonConfig.CircleSlashTuning(
                (Double)this.slashDamage.get(),
                this.slashCount,
                this.attackDurationTicks,
                this.slashSizeScale,
                (Double)this.bladeDamage.get(),
                this.bladeSpeed,
                this.bladeSizeScale,
                this.bladeLifetime,
                (Integer)this.cooldownTicks.get()
        );
    }
}
