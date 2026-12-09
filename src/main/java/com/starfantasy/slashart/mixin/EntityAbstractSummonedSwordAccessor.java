package com.starfantasy.slashart.mixin;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={EntityAbstractSummonedSword.class})
public interface EntityAbstractSummonedSwordAccessor {
    @Accessor(value = "alreadyHits", remap = false)
    IntOpenHashSet starFantasy$getAlreadyHits();
}
