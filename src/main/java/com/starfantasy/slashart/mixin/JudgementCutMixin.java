package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.art.DimensionalSlashArt;
import com.starfantasy.slashart.art.JudgementCutArt;
import mods.flammpfeil.slashblade.entity.EntityJudgementCut;
import mods.flammpfeil.slashblade.slasharts.JudgementCut;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {JudgementCut.class})
public abstract class JudgementCutMixin {
    @Inject(method = {"doJudgementCut"}, at = {@At(value = "HEAD")}, cancellable = true, remap = false)
    private static void starFantasy$replaceJudgementCut(LivingEntity user, CallbackInfoReturnable<EntityJudgementCut> cir) {
        if (DimensionalSlashArt.isConfiguredDimensionalSlash(user)) {
            DimensionalSlashArt.spawnNormalDimensionalSlash(user, false);
            cir.setReturnValue(null);
            return;
        }
        if (JudgementCutArt.isConfiguredJudgementCut(user)) {
            JudgementCutArt.spawnConfiguredJudgementCut(user, false);
            cir.setReturnValue(null);
        }
    }

    @Inject(method = {"doJudgementCutJust"}, at = {@At(value = "HEAD")}, cancellable = true, remap = false)
    private static void starFantasy$replaceJudgementCutJust(LivingEntity user, CallbackInfoReturnable<EntityJudgementCut> cir) {
        if (DimensionalSlashArt.isConfiguredDimensionalSlash(user)) {
            DimensionalSlashArt.spawnNormalDimensionalSlash(user, true);
            cir.setReturnValue(null);
            return;
        }
        if (JudgementCutArt.isConfiguredJudgementCut(user)) {
            JudgementCutArt.spawnConfiguredJudgementCut(user, true);
            cir.setReturnValue(null);
        }
    }
}
