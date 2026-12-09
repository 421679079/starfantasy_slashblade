package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.client.bear.BearBladeRain;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class BearBladeRainMixin {
    @Inject(method="getRainLevel(F)F",at=@At("RETURN"),cancellable=true)
    private void lightBlade$localRain(float partial,CallbackInfoReturnable<Float> cir) {
        if(BearBladeRain.activeFor((Level)(Object)this,partial))cir.setReturnValue(1f);
    }
}
