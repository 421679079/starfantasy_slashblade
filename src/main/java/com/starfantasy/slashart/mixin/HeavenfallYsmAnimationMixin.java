package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.client.HeavenfallYsmAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.oo000oooo0OOoo00O0o0OOOO", remap = false)
public abstract class HeavenfallYsmAnimationMixin {
    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;Lcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V",
            at = @At("HEAD"), require = 0)
    private void starFantasy$novaPose(@Coerce Object context, @Coerce Object variables, boolean firstPerson, CallbackInfo callback) {
        com.starfantasy.slashart.client.XDriveExSuperYsmPose.align(context);
    }

    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;Lcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V",
            at = @At(value = "INVOKE", target = "Lcom/elfmcys/yesstevemodel/OOOO0o0oo0o000oOOooOoOo0;Oo0Oo0o00O00Oo0OOoOOoooo(FLcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V"), require = 0)
    private void starFantasy$finisherTimeline(@Coerce Object context, @Coerce Object variables, boolean firstPerson, CallbackInfo callback) {
        HeavenfallYsmAnimation.align(this, context);
    }
}
