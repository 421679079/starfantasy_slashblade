package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import com.starfantasy.library.vfx.client.StarFantasyTranslucentWorldRenderer;
import net.minecraft.client.renderer.MultiBufferSource;

final class PolestarEffectPass {
    private PolestarEffectPass() {}

    static void render(PoseStack pose, MultiBufferSource buffers, Draw draw) {
        if (StarFantasyShaderCompat.usingShaderPack()
                && Math.abs(RenderSystem.getProjectionMatrix().m33()) < .5F
                && StarFantasyTranslucentWorldRenderer.shouldDefer()) {
            StarFantasyTranslucentWorldRenderer.defer(pose, (p, b) -> draw.render(p, b));
        } else {
            draw.render(pose, buffers);
        }
    }

    @FunctionalInterface interface Draw { void render(PoseStack pose, MultiBufferSource buffers); }
}
