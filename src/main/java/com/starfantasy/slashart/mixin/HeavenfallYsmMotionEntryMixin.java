package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.client.HeavenfallYsmAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.oo0oOOO00OOo00o0ooo00o00", remap = false)
public abstract class HeavenfallYsmMotionEntryMixin {
    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void starFantasy$replacePreviousMotion(@Coerce Object context, CallbackInfoReturnable<String> result) {
        String motion = HeavenfallYsmAnimation.replaceMotion(context);
        if (motion != null) result.setReturnValue(motion);
    }
}
