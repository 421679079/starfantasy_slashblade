package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starfantasy.slashart.entity.LightningSlashEntity;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class LightningSlashRenderer extends EntityRenderer<LightningSlashEntity> {
    private static final int FRAME_COUNT = 5;
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final ResourceLocation[] FRAMES = createFrames();
    private static final float HALF_SIZE = 0.5F;

    public LightningSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static ResourceLocation[] createFrames() {
        ResourceLocation[] frames = new ResourceLocation[FRAME_COUNT];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = new ResourceLocation("star_fantasy", String.format(Locale.ROOT,
                    "textures/effect/lightning_slash/lightning_slash_%02d.png", i));
        }
        return frames;
    }

    @Override
    public void render(LightningSlashEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        SequenceFrameRenderPass.render(poseStack, buffer,
                (pose, buffers) -> renderFrames(entity, partialTicks, pose, buffers));
    }

    private void renderFrames(LightningSlashEntity entity, float partialTicks,
                              PoseStack poseStack, MultiBufferSource buffer) {
        if (entity.isJudgementSequence()) {
            ConfigurableJudgementCutRenderer.renderSequence(entity.tickCount + partialTicks,
                    Math.max(1, entity.getLifetime()), entity.getVisualSize(), entity.getSeed(),
                    com.starfantasy.slashart.util.JudgementCutVisualHelper.superVisualYOffset(entity.getVisualSize() / 2.0D) - 1.0D,
                    false, poseStack, buffer);
            return;
        }
        int lifetime = Math.max(1, entity.getLifetime());
        float age = entity.tickCount + partialTicks;
        float progress = Mth.clamp(age / (float) lifetime, 0.0F, 1.0F);
        int frame = Mth.clamp((int) (progress * FRAME_COUNT), 0, FRAME_COUNT - 1);

        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        ResourceLocation texture = FRAMES[frame];
        VertexConsumer consumer = buffer.getBuffer(JudgementCutEffectRenderTypes.particle(texture));
        float size = Math.max(0.1F, entity.getVisualSize());
        float seedRotation = entity.getSeed();

        poseStack.pushPose();
        poseStack.mulPose(camera.rotation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(seedRotation));
        poseStack.scale(size, size, size);
        drawBillboard(poseStack, consumer, 1.0F, 1.0F, 1.0F, 1.0F, HALF_SIZE);
        poseStack.popPose();
    }

    private static void drawBillboard(PoseStack poseStack, VertexConsumer consumer,
                                      float red, float green, float blue, float alpha, float halfSize) {
        Matrix4f matrix = poseStack.last().pose();
        vertex(consumer, matrix, -halfSize, -halfSize, 0.0F, 0.0F, 1.0F, red, green, blue, alpha);
        vertex(consumer, matrix, halfSize, -halfSize, 0.0F, 1.0F, 1.0F, red, green, blue, alpha);
        vertex(consumer, matrix, halfSize, halfSize, 0.0F, 1.0F, 0.0F, red, green, blue, alpha);
        vertex(consumer, matrix, -halfSize, halfSize, 0.0F, 0.0F, 0.0F, red, green, blue, alpha);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix,
                               float x, float y, float z, float u, float v,
                               float red, float green, float blue, float alpha) {
        consumer.vertex(matrix, x, y, z).color(red, green, blue, alpha).uv(u, v).uv2(FULL_BRIGHT).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(LightningSlashEntity entity) {
        if (entity.isJudgementSequence()) return ConfigurableJudgementCutRenderer.sequenceTexture(entity.tickCount, entity.getLifetime());
        return FRAMES[0];
    }
}
