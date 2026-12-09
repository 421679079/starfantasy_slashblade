package com.starfantasy.slashart.util;

import javax.annotation.Nullable;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.world.entity.LivingEntity;

public final class HeldBladeState {
    @Nullable
    public static ISlashBladeState resolve(LivingEntity user) {
        var stack = user.getMainHandItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemSlashBlade)) return null;
        return stack.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
    }

    private HeldBladeState() {}
}
