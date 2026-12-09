package com.starfantasy.slashart.config;

import com.starfantasy.slashart.config.AddonConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SwordAttackSettings {
    private final double backwardSpeed;
    private final double upwardSpeed;
    private final int untouchableTicks;
    private final boolean inheritBladeColor;
    private final int swordCount;

    private final ForgeConfigSpec.DoubleValue weaponAttackScale;
    private final ForgeConfigSpec.IntValue cooldownTicks;
    private final ForgeConfigSpec.DoubleValue superWeaponAttackScale;

    public SwordAttackSettings(
            ForgeConfigSpec.Builder builder,
            String artName,
            double defaultBackwardSpeed,
            double defaultUpwardSpeed,
            int defaultUntouchableTicks,
            int defaultSwordCount,
            double defaultWeaponAttackScale,
            double defaultSuperWeaponAttackScale,
            boolean defaultInheritBladeColor,
            int defaultCooldownTicks) {
        this.backwardSpeed = defaultBackwardSpeed;
        this.upwardSpeed = defaultUpwardSpeed;
        this.untouchableTicks = defaultUntouchableTicks;
        this.inheritBladeColor = defaultInheritBladeColor;
        this.swordCount = defaultSwordCount;
        this.weaponAttackScale = builder.comment("每个幻影剑的攻击力倍率").defineInRange("weapon_attack_scale", defaultWeaponAttackScale, 0.0, 999.0);
        this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
        builder.push("super");
        this.superWeaponAttackScale = builder.comment("超SA每个幻影剑的攻击力倍率").defineInRange("super_weapon_attack_scale", defaultSuperWeaponAttackScale, 0.0, 999.0);
        builder.pop();
    }

    public AddonConfig.SwordAttackTuning snapshot() {
        return new AddonConfig.SwordAttackTuning(this.backwardSpeed, this.upwardSpeed, this.untouchableTicks, this.swordCount, (Double)this.weaponAttackScale.get(), (Double)this.superWeaponAttackScale.get(), this.inheritBladeColor, (Integer)this.cooldownTicks.get());
    }
}
