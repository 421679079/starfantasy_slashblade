package com.starfantasy.slashart.compat.resharped.v1967.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import mods.flammpfeil.slashblade.client.renderer.layers.LayerMainBlade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = LayerMainBlade.class, remap = false)
public abstract class BladeLightingMixin {
    @Redirect(method = "applyHardpoint",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", remap = true),
            require = 2, allow = 2)
    private void starfantasy$reflectHardpoint(PoseStack stack, float x, float y, float z) {
        PoseStack.Pose pose = stack.last();
        pose.pose().scale(x, y, z);
        pose.normal().scale(1.0f / x, 1.0f / y, 1.0f / z);
    }
}
