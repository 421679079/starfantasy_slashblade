package com.starfantasy.slashart.potion;

import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ImmobilizeEffect extends MobEffect {
    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("7d2f9b3e-1c4a-4e5f-9a8b-2c3d4e5f6a7b");

    public ImmobilizeEffect() {
        super(MobEffectCategory.HARMFUL, 0x7B6B9E);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_UUID.toString(), -10.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
