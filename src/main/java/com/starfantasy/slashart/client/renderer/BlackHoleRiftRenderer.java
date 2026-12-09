package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starfantasy.library.StarFantasyLibraryMod;
import com.starfantasy.slashart.entity.BlackHoleRiftEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import java.util.Locale;
import org.joml.Matrix4f;

public final class BlackHoleRiftRenderer extends EntityRenderer<BlackHoleRiftEntity> {
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int FRAME_COUNT = 20;
    private static final int INTRO_FRAME_COUNT = 13;
    private static final int LOOP_FRAME_COUNT = 7;
    private static final float FRAME_HALF_SIZE_SCALE = 0.5F;
    private static final double VISUAL_Y_OFFSET = -3.0D;
    private static final ResourceLocation[] FRAME_TEXTURES = BlackHoleRiftRenderer.createFrameTextures();
    private static final float TAU = (float)(Math.PI * 2.0D);
    private static final int SPHERE_RINGS = 14;
    private static final int SPHERE_SEGMENTS = 36;
    private static final int BAND_SEGMENTS = 96;

    public BlackHoleRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(BlackHoleRiftEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        SequenceFrameRenderPass.render(poseStack, buffer,
                (pose, buffers) -> renderFrameAnimation(entity, partialTick, pose, buffers));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private void renderFrameAnimation(BlackHoleRiftEntity entity, float partialTick,
                                      PoseStack poseStack, MultiBufferSource buffer) {
        float alpha = entity.getFadeAlpha(partialTick);
        if (alpha <= 0.01F) {
            return;
        }

        float halfSize = Math.max(0.1F, entity.getRiftSize()) * FRAME_HALF_SIZE_SCALE;
        ResourceLocation texture = BlackHoleRiftRenderer.selectFrameTexture(entity, partialTick);
        VertexConsumer consumer = buffer.getBuffer(JudgementCutEffectRenderTypes.translucentTexture(texture));

        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getFrameCenterYOffset(), 0.0D);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        PoseStack.Pose pose = poseStack.last();
        BlackHoleRiftRenderer.frameVertex(pose, consumer, -halfSize, -halfSize, 0.0F, 0.0F, 1.0F, alpha);
        BlackHoleRiftRenderer.frameVertex(pose, consumer, halfSize, -halfSize, 0.0F, 1.0F, 1.0F, alpha);
        BlackHoleRiftRenderer.frameVertex(pose, consumer, halfSize, halfSize, 0.0F, 1.0F, 0.0F, alpha);
        BlackHoleRiftRenderer.frameVertex(pose, consumer, -halfSize, halfSize, 0.0F, 0.0F, 0.0F, alpha);
        poseStack.popPose();
    }

    public static void renderProceduralVisual(BlackHoleRiftEntity entity, float entityYaw, float partialTick,
                                              PoseStack poseStack, MultiBufferSource buffer) {
        float age = entity.tickCount + partialTick;
        float alpha = BlackHoleRiftRenderer.lifeAlpha(entity.getLifeProgress(partialTick), age);
        if (alpha <= 0.01F) {
            return;
        }

        float grow = BlackHoleRiftRenderer.growScale(age, entity.getGrowTicks());
        float pulse = 1.0F + 0.035F * Mth.sin(age * 0.12F + entity.getSeed());
        float scale = entity.getRiftSize() * grow * pulse;
        poseStack.pushPose();
        poseStack.translate(0.0D, VISUAL_Y_OFFSET, 0.0D);
        if (entity.getForm() == BlackHoleRiftEntity.FORM_GROUND) {
            poseStack.translate(0.0D, scale * 0.52D, 0.0D);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        BlackHoleRiftRenderer.renderProceduralCore(age, entity.getSeed(), scale, alpha, poseStack, buffer);
        poseStack.popPose();
    }

    public static void renderBurstVisual(float age, float seed, float scale, float alpha,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        if (scale <= 0.002F || alpha <= 0.002F) {
            return;
        }
        poseStack.pushPose();
        BlackHoleRiftRenderer.renderProceduralCore(age, seed, scale, alpha, poseStack, buffer);
        poseStack.popPose();
    }

    private static void renderProceduralCore(float age, float seed, float scale, float alpha,
                                             PoseStack poseStack, MultiBufferSource buffer) {
        poseStack.scale(scale, scale, scale);

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer core = buffer.getBuffer(BlackHoleRiftRenderTypes.blackHoleSurface());
        VertexConsumer overlay = buffer.getBuffer(BlackHoleRiftRenderTypes.blackHoleOverlay());

        BlackHoleRiftRenderer.renderCore(core, matrix, alpha);
        BlackHoleRiftRenderer.renderGlowSphere(overlay, matrix, 0.58F, 0.12F, 0.42F, 1.00F, alpha * 0.42F);
        BlackHoleRiftRenderer.renderGlowSphere(overlay, matrix, 0.74F, 0.05F, 0.24F, 0.82F, alpha * 0.24F);
        BlackHoleRiftRenderer.renderAccretionBands(overlay, matrix, age, seed, alpha);
    }

    @Override
    public ResourceLocation getTextureLocation(BlackHoleRiftEntity entity) {
        return FRAME_TEXTURES[0];
    }

    private static ResourceLocation selectFrameTexture(BlackHoleRiftEntity entity, float partialTick) {
        int ageTick = Math.max(0, (int)(entity.tickCount + partialTick));
        if (ageTick < INTRO_FRAME_COUNT) {
            return FRAME_TEXTURES[ageTick];
        }
        int loopFrame = (ageTick - INTRO_FRAME_COUNT) % LOOP_FRAME_COUNT;
        return FRAME_TEXTURES[INTRO_FRAME_COUNT + loopFrame];
    }

    private static ResourceLocation[] createFrameTextures() {
        ResourceLocation[] frames = new ResourceLocation[FRAME_COUNT];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = StarFantasyLibraryMod.id(String.format(Locale.ROOT,
                    "textures/effect/aleph1/aleph1_%02d.png", i + 1));
        }
        return frames;
    }

    private static void frameVertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z,
                                    float u, float v, float alpha) {
        Matrix4f matrix = pose.pose();
        consumer.vertex(matrix, x, y, z)
                .color(1.0F, 1.0F, 1.0F, Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(u, v)
                .uv2(FULL_BRIGHT)
                .endVertex();
    }

    private static void renderCore(VertexConsumer consumer, Matrix4f matrix, float alpha) {
        BlackHoleRiftRenderer.renderSphere(consumer, matrix, 0.46F, 0.0F, 0.0F, 0.0F, alpha, true);
    }

    private static void renderGlowSphere(VertexConsumer consumer, Matrix4f matrix, float radius,
                                         float red, float green, float blue, float alpha) {
        BlackHoleRiftRenderer.renderSphere(consumer, matrix, radius, red, green, blue, alpha, false);
    }

    private static void renderSphere(VertexConsumer consumer, Matrix4f matrix, float radius,
                                     float red, float green, float blue, float alpha, boolean core) {
        for (int ring = 0; ring < SPHERE_RINGS; ring++) {
            float theta0 = -Mth.HALF_PI + Mth.PI * ring / SPHERE_RINGS;
            float theta1 = -Mth.HALF_PI + Mth.PI * (ring + 1) / SPHERE_RINGS;
            for (int segment = 0; segment < SPHERE_SEGMENTS; segment++) {
                float phi0 = TAU * segment / SPHERE_SEGMENTS;
                float phi1 = TAU * (segment + 1) / SPHERE_SEGMENTS;
                Point3 p00 = BlackHoleRiftRenderer.spherePoint(theta0, phi0, radius);
                Point3 p01 = BlackHoleRiftRenderer.spherePoint(theta0, phi1, radius);
                Point3 p11 = BlackHoleRiftRenderer.spherePoint(theta1, phi1, radius);
                Point3 p10 = BlackHoleRiftRenderer.spherePoint(theta1, phi0, radius);

                BlackHoleRiftRenderer.sphereVertex(consumer, matrix, p00, radius, red, green, blue, alpha, core);
                BlackHoleRiftRenderer.sphereVertex(consumer, matrix, p01, radius, red, green, blue, alpha, core);
                BlackHoleRiftRenderer.sphereVertex(consumer, matrix, p11, radius, red, green, blue, alpha, core);
                BlackHoleRiftRenderer.sphereVertex(consumer, matrix, p10, radius, red, green, blue, alpha, core);
            }
        }
    }

    private static void renderAccretionBands(VertexConsumer consumer, Matrix4f matrix, float age, float seed, float alpha) {
        float phase = seed * 0.01F + Mth.sin(age * 0.06F + seed) * 0.06F;
        float bandPulse = 0.92F + 0.08F * Mth.sin(age * 0.14F + seed * 0.31F);
        float tilt = 0.0F;
        BlackHoleRiftRenderer.renderBand(consumer, matrix, 0.48F, 1.24F, 0.0F, tilt, phase,
                0.22F, 0.58F, 1.00F, alpha * 1.00F * bandPulse);
        BlackHoleRiftRenderer.renderBand(consumer, matrix, 0.50F, 0.94F, 0.0F, tilt, phase + 0.8F,
                0.90F, 1.00F, 1.00F, alpha * bandPulse);
        BlackHoleRiftRenderer.renderBand(consumer, matrix, 0.62F, 1.55F, 0.0F, tilt, -phase * 0.5F,
                0.12F, 0.32F, 0.82F, alpha * 0.88F * bandPulse);
    }

    private static void renderBand(VertexConsumer consumer, Matrix4f matrix,
                                   float innerRadius, float outerRadius, float halfHeight,
                                   float tilt, float phase,
                                   float red, float green, float blue, float alpha) {
        for (int i = 0; i < BAND_SEGMENTS; i++) {
            float a0 = TAU * i / BAND_SEGMENTS + phase;
            float a1 = TAU * (i + 1) / BAND_SEGMENTS + phase;
            float wave = 0.82F + 0.18F * Mth.sin(a0 * 3.0F - phase * 4.0F);
            float localAlpha = alpha * wave;

            float planeY0 = Mth.sin(a0 * 2.0F + phase) * halfHeight;
            float planeY1 = Mth.sin(a1 * 2.0F + phase) * halfHeight;
            Point3 p00 = BlackHoleRiftRenderer.bandPoint(a0, innerRadius, planeY0, tilt);
            Point3 p01 = BlackHoleRiftRenderer.bandPoint(a1, innerRadius, planeY1, tilt);
            Point3 p11 = BlackHoleRiftRenderer.bandPoint(a1, outerRadius, planeY1, tilt);
            Point3 p10 = BlackHoleRiftRenderer.bandPoint(a0, outerRadius, planeY0, tilt);
            BlackHoleRiftRenderer.vertex(consumer, matrix, p00, red, green, blue, localAlpha * 1.18F);
            BlackHoleRiftRenderer.vertex(consumer, matrix, p01, red, green, blue, localAlpha * 1.18F);
            BlackHoleRiftRenderer.vertex(consumer, matrix, p11, red * 0.62F, green * 0.78F, blue, localAlpha * 0.88F);
            BlackHoleRiftRenderer.vertex(consumer, matrix, p10, red * 0.62F, green * 0.78F, blue, localAlpha * 0.88F);
        }
    }

    private static Point3 spherePoint(float theta, float phi, float radius) {
        float cosTheta = Mth.cos(theta);
        return new Point3(
                Mth.cos(phi) * cosTheta * radius,
                Mth.sin(theta) * radius,
                Mth.sin(phi) * cosTheta * radius);
    }

    private static Point3 bandPoint(float angle, float radius, float y, float tilt) {
        float x = Mth.cos(angle) * radius;
        float z = Mth.sin(angle) * radius;
        float sinTilt = Mth.sin(tilt);
        float cosTilt = Mth.cos(tilt);
        return new Point3(x, y * cosTilt - z * sinTilt, z * cosTilt + y * sinTilt);
    }

    private static void sphereVertex(VertexConsumer consumer, Matrix4f matrix, Point3 point, float radius,
                                     float red, float green, float blue, float alpha, boolean core) {
        float rim = Mth.clamp((Mth.sqrt(point.x * point.x + point.z * point.z) / radius - 0.45F) / 0.55F, 0.0F, 1.0F);
        float top = Mth.clamp(point.y / radius * 0.5F + 0.5F, 0.0F, 1.0F);
        if (core) {
            float shade = 0.004F + rim * rim * 0.012F + top * 0.004F;
            BlackHoleRiftRenderer.vertex(consumer, matrix, point, shade * 0.14F, shade * 0.22F, shade, alpha);
            return;
        }

        float glowAlpha = alpha * (0.18F + rim * rim * 0.92F);
        BlackHoleRiftRenderer.vertex(consumer, matrix, point, red, green, blue, glowAlpha);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Point3 point,
                               float red, float green, float blue, float alpha) {
        consumer.vertex(matrix, point.x, point.y, point.z)
                .color(Mth.clamp(red, 0.0F, 1.0F), Mth.clamp(green, 0.0F, 1.0F),
                        Mth.clamp(blue, 0.0F, 1.0F), Mth.clamp(alpha, 0.0F, 1.0F))
                .endVertex();
    }

    private static float lifeAlpha(float progress, float age) {
        float fadeIn = Mth.clamp(age / 2.0F, 0.0F, 1.0F);
        float fadeOut = 1.0F - BlackHoleRiftRenderer.smoothstep(0.88F, 1.0F, progress);
        return fadeIn * fadeOut;
    }

    private static float growScale(float age, int growTicks) {
        float t = Mth.clamp(age / (float)Math.max(1, growTicks), 0.0F, 1.0F);
        return 0.08F + 0.92F * (t * t * (3.0F - 2.0F * t));
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float t = Mth.clamp((value - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private record Point3(float x, float y, float z) {
    }
}
