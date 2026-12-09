package com.starfantasy.slashart.mechanic;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class PullTargetRules {
    private PullTargetRules() {}
    public static boolean canPull(LivingEntity target) {
        if (!target.isAlive() || target.isRemoved() || !target.isPushable()
                || target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1) return false;
        var speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed == null || speed.getBaseValue() > 1.0E-6;
    }
}
