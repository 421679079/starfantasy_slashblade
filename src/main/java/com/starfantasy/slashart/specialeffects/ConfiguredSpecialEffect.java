package com.starfantasy.slashart.specialeffects;

import java.util.function.IntSupplier;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;

public final class ConfiguredSpecialEffect
extends SpecialEffect {
    private final IntSupplier requiredLevelSupplier;

    private final UnaryOperator<Component> formatName;

    public ConfiguredSpecialEffect(IntSupplier requiredLevelSupplier) {
        this(requiredLevelSupplier, UnaryOperator.identity());
    }

    public ConfiguredSpecialEffect(IntSupplier requiredLevelSupplier, UnaryOperator<Component> formatName) {
        super(0);
        this.requiredLevelSupplier = requiredLevelSupplier;
        this.formatName = formatName;
    }

    @Override
    public Component getDescription() {
        return formatName.apply(super.getDescription());
    }

    public int getRequestLevel() {
        return this.requiredLevelSupplier.getAsInt();
    }
}
