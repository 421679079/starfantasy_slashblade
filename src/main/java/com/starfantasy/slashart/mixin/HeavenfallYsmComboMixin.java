package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.art.HeavenfallArt;
import com.starfantasy.slashart.art.HeavenfallSuperArt;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.OO0Oo0oo0oO00Oo0O0o00o0O", remap = false)
public abstract class HeavenfallYsmComboMixin {
    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lmods/flammpfeil/slashblade/capability/slashblade/ISlashBladeState;JLnet/minecraft/world/entity/LivingEntity;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void starFantasy$comboB(ISlashBladeState state, long elapsed, LivingEntity user, CallbackInfoReturnable<String> result) {
        var clip = com.starfantasy.slashart.mechanic.CinematicArtMotion.clip(state.getComboSeq());
        if (clip != null) { result.setReturnValue(clip.ysmName()); return; }
        var mapped = com.starfantasy.slashart.client.SlashArtAnimationMappings.clip(state.getComboSeq());
        if (mapped != null) { result.setReturnValue(mapped.ysmName()); return; }
        if (mods.flammpfeil.slashblade.registry.ComboStateRegistry.JUDGEMENT_CUT_SLASH_JUST.getId().equals(state.getComboSeq())) {
            result.setReturnValue(user.onGround() ? "slashblade:judgement_cut_slash_just2" : "slashblade:judgement_cut_slash_air_just2");
            return;
        }
        if (HeavenfallArt.isCombo(state.getComboSeq())) result.setReturnValue("slashblade:circle_slash");
        else if (HeavenfallSuperArt.isVoidCombo(state.getComboSeq())) result.setReturnValue("slashblade:void_slash");
    }
}
