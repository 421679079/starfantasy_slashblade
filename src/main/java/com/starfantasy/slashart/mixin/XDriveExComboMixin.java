package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.art.XDriveExArt;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ComboState.class)
public abstract class XDriveExComboMixin {
    @Inject(method = "tickAction", at = @At("HEAD"), cancellable = true, remap = false)
    private void starFantasy$comboB(LivingEntity user, CallbackInfo ci) {
        if (XDriveExArt.tickCombo(user, (ComboState)(Object)this)) ci.cancel();
    }
}
