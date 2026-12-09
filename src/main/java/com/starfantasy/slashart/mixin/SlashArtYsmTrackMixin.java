package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.client.HeavenfallYsmAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.OOOO0o0oo0o000oOOooOoOo0", remap = false)
public abstract class SlashArtYsmTrackMixin {
    @ModifyVariable(method = "Oo0Oo0o00O00Oo0OOoOOoooo(FLcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V",
            at = @At(value = "INVOKE", target = "Lcom/elfmcys/yesstevemodel/OOOO0o0oo0o000oOOooOoOo0;o0OOooo0o0OO00OoOOOo0o0O()V", shift = At.Shift.AFTER),
            index = 4, require = 0)
    private float starFantasy$mappedBodyFrame(float original) {
        return HeavenfallYsmAnimation.mappedTrackFrame(this, original);
    }
}
