package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.StarFantasyDeferredWorldRenderer;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

final class SequenceFrameRenderPass {
    private SequenceFrameRenderPass() {}

    static void render(PoseStack pose, MultiBufferSource buffers, BiConsumer<PoseStack, MultiBufferSource> draw) {
        if (StarFantasyShaderCompat.isRenderingShaderShadowPass()) return;
        if (StarFantasyDeferredWorldRenderer.shouldDefer()) {
            StarFantasyDeferredWorldRenderer.defer(pose, draw::accept);
        } else {
            draw.accept(pose, buffers);
        }
    }
}
