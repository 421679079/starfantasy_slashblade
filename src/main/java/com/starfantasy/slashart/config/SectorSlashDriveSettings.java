package com.starfantasy.slashart.config;

import com.starfantasy.slashart.config.AddonConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SectorSlashDriveSettings {
    private final double totalFanAngle;
    private final int bladeCount;
    private final double speed;
    private final int lifetime;
    private final double sizeScale;
    private final int animationMode;

    private final ForgeConfigSpec.DoubleValue bladeDamageMultiplier;
    private final ForgeConfigSpec.IntValue cooldownTicks;

    public SectorSlashDriveSettings(ForgeConfigSpec.Builder builder, double defaultTotalFanAngle, int defaultBladeCount, double defaultBladeDamageMultiplier, double defaultSpeed, int defaultLifetime, double defaultSizeScale, int defaultAnimationMode, int defaultCooldownTicks) {
        this.totalFanAngle = defaultTotalFanAngle;
        this.bladeCount = defaultBladeCount;
        this.speed = defaultSpeed;
        this.lifetime = defaultLifetime;
        this.sizeScale = defaultSizeScale;
        this.animationMode = defaultAnimationMode;
        this.bladeDamageMultiplier = builder.comment("每道幻影刃的攻击力倍率").defineInRange("blade_damage_multiplier", defaultBladeDamageMultiplier, 0.0, 999.0);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
    }

    public AddonConfig.SectorSlashDriveTuning snapshot() {
        return new AddonConfig.SectorSlashDriveTuning(
                this.totalFanAngle,
                this.bladeCount,
                (Double)this.bladeDamageMultiplier.get(),
                this.speed,
                this.lifetime,
                this.sizeScale,
                this.animationMode,
                (Integer)this.cooldownTicks.get()
        );
    }
}
