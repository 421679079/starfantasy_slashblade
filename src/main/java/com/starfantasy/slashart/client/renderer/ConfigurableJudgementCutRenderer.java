package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starfantasy.slashart.entity.ConfigurableJudgementCutEntity;
import com.starfantasy.slashart.util.JudgementCutVisualHelper;
import java.awt.Color;
import java.util.Locale;
import java.util.Random;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class ConfigurableJudgementCutRenderer extends EntityRenderer<ConfigurableJudgementCutEntity> {
    private static final ResourceLocation VANILLA_MODEL = new ResourceLocation("slashblade", "model/util/slashdim.obj");
    private static final ResourceLocation VANILLA_TEXTURE = new ResourceLocation("slashblade", "model/util/slashdim.png");
    private static final int SUPER_FRAME_COUNT = 12;
    private static final ResourceLocation[] SUPER_FRAMES = createSuperFrames();
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float SUPER_MAIN_HALF_SIZE = 0.5F;
    private static final float CHROMATIC_RGB_ALPHA = 0.25F;
    private static final float CHROMATIC_RGB_HALF_SIZE = 0.75F;
    private static final float CHROMATIC_RGB_OFFSET = 0.36F;

    public ConfigurableJudgementCutRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ConfigurableJudgementCutEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.isSuperMode()) {
            SequenceFrameRenderPass.render(poseStack, buffer,
                    (pose, buffers) -> renderSuperJudgementCut(entity, partialTicks, pose, buffers));
            return;
        }
        this.renderVanillaJudgementCut(entity, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ConfigurableJudgementCutEntity entity) {
        if (entity.isSuperMode()) {
            int lifetime = Math.max(1, entity.getLifetime());
            int frame = Mth.clamp((int)((entity.tickCount / (float)lifetime) * SUPER_FRAME_COUNT), 0, SUPER_FRAME_COUNT - 1);
            return SUPER_FRAMES[frame];
        }
        return VANILLA_TEXTURE;
    }

    private void renderVanillaJudgementCut(ConfigurableJudgementCutEntity entity, float partialTicks,
                                           PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(poseStack)) {
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
            poseStack.scale(entity.getVisualSize(), entity.getVisualSize(), entity.getVisualSize());

            WavefrontObject model = BladeModelManager.getInstance().getModel(VANILLA_MODEL);
            int lifetime = Math.max(1, entity.getLifetime());
            double progress = Math.min((double)lifetime,
                    Math.max(0.0F, (float)(lifetime - entity.tickCount) - partialTicks)) / (double)lifetime;
            progress = -Math.pow(progress - 1.0, 4.0) + 1.0;
            int seed = entity.getSeed();
            poseStack.mulPose(Axis.YP.rotationDegrees(seed));
            poseStack.scale(0.01F, 0.01F, 0.01F);

            int color = entity.getColor() & 0xFFFFFF;
            Color baseColor = new Color(color);
            float[] hsb = Color.RGBtoHSB(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), null);
            int shiftedColor = Color.HSBtoRGB(0.5F + hsb[0], hsb[1], 0.2F) & 0xFFFFFF;

            try (MSAutoCloser base = MSAutoCloser.pushMatrix(poseStack)) {
                for (int i = 0; i < 5; i++) {
                    poseStack.scale(0.95F, 0.95F, 0.95F);
                    BladeRenderState.setCol(shiftedColor | ((0xFF & (int)(102.0 * progress)) << 24));
                    BladeRenderState.renderOverridedReverseLuminous(ItemStack.EMPTY, model, "base",
                            VANILLA_TEXTURE, poseStack, buffer, packedLight);
                }
            }

            int orbitCount = 3;
            for (int i = 0; i < orbitCount; i++) {
                try (MSAutoCloser orbit = MSAutoCloser.pushMatrix(poseStack)) {
                    float period = 15.0F;
                    float phase = (entity.tickCount + period / (float)orbitCount * (float)i + partialTicks) % period;
                    float scale = 1.0F + 0.03F * phase;
                    poseStack.scale(scale, scale, scale);
                    BladeRenderState.setCol(shiftedColor | ((int)(136.0F * ((period - phase) / period) * progress) << 24));
                    BladeRenderState.renderOverridedReverseLuminous(ItemStack.EMPTY, model, "base",
                            VANILLA_TEXTURE, poseStack, buffer, packedLight);
                }
            }

            int windCount = 5;
            for (int i = 0; i < windCount; i++) {
                try (MSAutoCloser wind = MSAutoCloser.pushMatrix(poseStack)) {
                    poseStack.mulPose(Axis.XP.rotationDegrees(360.0F / (float)windCount * (float)i));
                    poseStack.mulPose(Axis.YP.rotationDegrees(30.0F));
                    double rotationSpeed = 18.0;
                    double windOffset = 7.0;
                    double startOffset = (double)i * windOffset;
                    double endOffset = windOffset * (double)(windCount - 1);
                    double age = entity.tickCount + partialTicks + seed;
                    double frameAge = age + startOffset;
                    double windProgress = frameAge % endOffset / endOffset;
                    double radians = Math.PI * 2.0 * windProgress;
                    float scale = (float)(0.4 + windProgress);
                    poseStack.scale(scale, scale, scale);
                    poseStack.mulPose(Axis.ZP.rotationDegrees((float)(rotationSpeed * frameAge)));
                    Color windColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                            0xFF & (int)Math.min(255.0, Math.sin(radians) * 255.0 * progress));
                    BladeRenderState.setCol(windColor);
                    BladeRenderState.renderOverridedColorWrite(ItemStack.EMPTY, model, "wind",
                            VANILLA_TEXTURE, poseStack, buffer, FULL_BRIGHT);
                }
            }
        }
    }

    private void renderSuperJudgementCut(ConfigurableJudgementCutEntity entity, float partialTick,
                                         PoseStack poseStack, MultiBufferSource buffer) {
        renderSequence(entity.tickCount + partialTick, Math.max(1, entity.getLifetime()),
                entity.getVisualSize(), entity.getSeed(), JudgementCutVisualHelper.superVisualYOffset(entity.getRange()),
                entity.isChromaticEnabled(), poseStack, buffer);
    }

    public static ResourceLocation sequenceTexture(float age, int lifetime) {
        return SUPER_FRAMES[Mth.clamp((int)(age / Math.max(1, lifetime) * SUPER_FRAME_COUNT), 0, SUPER_FRAME_COUNT - 1)];
    }

    public static void renderSequence(float age, int lifetime, float size, int seed, double yOffset,
                                      boolean chromatic, PoseStack poseStack, MultiBufferSource buffer) {
        float progress = Mth.clamp(age / (float)lifetime, 0.0F, 1.0F);
        int frame = Mth.clamp((int)(progress * SUPER_FRAME_COUNT), 0, SUPER_FRAME_COUNT - 1);
        float alpha = 1.0F;

        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        ResourceLocation texture = SUPER_FRAMES[frame];
        size = Math.max(0.1F, size);
        float seedRotation = seed;
        float hue = (seedRotation / 360.0F + progress * 0.1F) % 1.0F;
        float[] hueRgb = hueToRgb(hue);
        Random random = new Random(seed);
        float randomScale = size <= 0.0F ? 1.0F : 1.0F / size;

        poseStack.pushPose();
        poseStack.translate(0.0D, yOffset, 0.0D);
        poseStack.mulPose(camera.rotation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(seedRotation));
        poseStack.scale(size, size, size);
        if (chromatic) {
            VertexConsumer lightConsumer = buffer.getBuffer(JudgementCutEffectRenderTypes.lightParticle(texture));
            drawColorBillboards(poseStack, lightConsumer, random, hueRgb,
                    alpha * CHROMATIC_RGB_ALPHA,
                    CHROMATIC_RGB_HALF_SIZE,
                    CHROMATIC_RGB_OFFSET * randomScale);
        }
        VertexConsumer mainConsumer = buffer.getBuffer(JudgementCutEffectRenderTypes.particle(texture));
        drawBillboard(poseStack, mainConsumer, 1.0F, 1.0F, 1.0F, alpha, SUPER_MAIN_HALF_SIZE,
                0.0F, 0.0F, 0.0F);
        poseStack.popPose();
    }

    private static ResourceLocation[] createSuperFrames() {
        ResourceLocation[] frames = new ResourceLocation[SUPER_FRAME_COUNT];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = new ResourceLocation("star_fantasy_library", String.format(Locale.ROOT,
                    "textures/effect/judgement_cut/dimslash_sword_glow_%02d.png", i));
        }
        return frames;
    }

    private static void drawColorBillboards(PoseStack poseStack, VertexConsumer consumer, Random random,
                                            float[] hueRgb, float alpha, float halfSize, float offset) {
        drawBillboard(poseStack, consumer, hueRgb[0], 0.0F, 0.0F, alpha, halfSize,
                randomOffset(random, offset), randomOffset(random, offset), randomOffset(random, offset));
        drawBillboard(poseStack, consumer, 0.0F, hueRgb[1], 0.0F, alpha, halfSize,
                randomOffset(random, offset), randomOffset(random, offset), randomOffset(random, offset));
        drawBillboard(poseStack, consumer, 0.0F, 0.0F, hueRgb[2], alpha, halfSize,
                randomOffset(random, offset), randomOffset(random, offset), randomOffset(random, offset));
    }

    private static float randomOffset(Random random, float offset) {
        return (random.nextFloat() * 2.0F - 1.0F) * offset;
    }

    private static float[] hueToRgb(float hue) {
        int rgb = Color.HSBtoRGB(hue, 1.0F, 1.0F);
        return new float[]{
                ((rgb >> 16) & 0xFF) / 255.0F,
                ((rgb >> 8) & 0xFF) / 255.0F,
                (rgb & 0xFF) / 255.0F
        };
    }

    private static void drawBillboard(PoseStack poseStack, VertexConsumer consumer,
                                      float red, float green, float blue, float alpha,
                                      float halfSize, float offsetX, float offsetY, float offsetZ) {
        Matrix4f matrix = poseStack.last().pose();
        vertex(consumer, matrix, -halfSize, -halfSize, 0.0F, 0.0F, 1.0F,
                red, green, blue, alpha, offsetX, offsetY, offsetZ);
        vertex(consumer, matrix, halfSize, -halfSize, 0.0F, 1.0F, 1.0F,
                red, green, blue, alpha, offsetX, offsetY, offsetZ);
        vertex(consumer, matrix, halfSize, halfSize, 0.0F, 1.0F, 0.0F,
                red, green, blue, alpha, offsetX, offsetY, offsetZ);
        vertex(consumer, matrix, -halfSize, halfSize, 0.0F, 0.0F, 0.0F,
                red, green, blue, alpha, offsetX, offsetY, offsetZ);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float u, float v, float red, float green, float blue, float alpha,
                               float offsetX, float offsetY, float offsetZ) {
        consumer.vertex(matrix, x + offsetX, y + offsetY, z + offsetZ)
                .color(red, green, blue, alpha)
                .uv(u, v)
                .uv2(FULL_BRIGHT)
                .endVertex();
    }

}
