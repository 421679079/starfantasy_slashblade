package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SakuraEndFinalSettings {
    private final ForgeConfigSpec.DoubleValue slashDamage;
    private final ForgeConfigSpec.IntValue cooldownTicks;

    public SakuraEndFinalSettings(ForgeConfigSpec.DoubleValue slashDamage, ForgeConfigSpec.IntValue cooldownTicks) {
        this.slashDamage = slashDamage;
        this.cooldownTicks = cooldownTicks;
    }

    public double slashDamage() {
        return (Double)this.slashDamage.get();
    }

    public int cooldownTicks() {
        return (Integer)this.cooldownTicks.get();
    }
}
