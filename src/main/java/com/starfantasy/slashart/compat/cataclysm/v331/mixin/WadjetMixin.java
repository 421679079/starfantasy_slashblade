package com.starfantasy.slashart.compat.cataclysm.v331.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Wadjet_Entity", remap = false)
public abstract class WadjetMixin {
    @Shadow public abstract boolean isAwaken();

    @Redirect(method = {"canBeSeenAsEnemy", "m_142066_"}, at = @At(value = "INVOKE",
            target = "Lcom/github/L_Ender/cataclysm/entity/InternalAnimationMonster/Wadjet_Entity;isAwaken()Z"),
            require = 1, allow = 1)
    private boolean starfantasy$targetFullyAwakeWadjet(@Coerce Object receiver) {
        return !isAwaken();
    }
}
