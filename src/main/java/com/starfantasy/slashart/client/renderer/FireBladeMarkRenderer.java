package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import com.starfantasy.library.vfx.client.StarFantasyTranslucentWorldRenderer;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.entity.FireBladeMarkEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

public final class FireBladeMarkRenderer extends EntityRenderer<FireBladeMarkEntity> {
    private static final ResourceLocation BUBBLE_TEXTURE = StarFantasySlashArtMod.id("textures/particle/fire_blade_bubble.png");
    private static final ResourceLocation QUESTION_TEXTURE = StarFantasySlashArtMod.id("textures/particle/we_who_question.png");
    private static final int FULL_BRIGHT = 15728880;
    private static final float TAU = (float)(Math.PI * 2.0D);
    private static final float ORBIT_SPEED = 0.085F;
    private static final float ORBIT_RADIUS_SCALE = 1.5F;
    private static final float BUBBLE_SIZE_SCALE = 1.5F;

    public FireBladeMarkRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(FireBladeMarkEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (StarFantasyShaderCompat.isRenderingShaderShadowPass()) {
            return;
        }
        LivingEntity target = entity.getRenderTarget();
        int stacks = entity.getStacks();
        if (target == null || stacks <= 0) {
            return;
        }
        float orbitHeight = Math.max(0.8F, target.getBbHeight()) * 0.58F;
        if (StarFantasyShaderCompat.usingShaderPack() && StarFantasyTranslucentWorldRenderer.shouldDefer()) {
            StarFantasyTranslucentWorldRenderer.defer(poseStack, 0, orbitHeight, 0,
                    (pose, buffers) -> this.renderBubbles(entity, target, stacks, partialTick, orbitHeight, pose, buffers));
        } else {
            this.renderBubbles(entity, target, stacks, partialTick, orbitHeight, poseStack, buffer);
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(FireBladeMarkEntity entity) {
        return entity.isQuestionBubble() ? QUESTION_TEXTURE : BUBBLE_TEXTURE;
    }

    private void renderBubbles(FireBladeMarkEntity entity, LivingEntity target, int stacks, float partialTick,
                               float orbitHeight, PoseStack poseStack, MultiBufferSource buffer) {
        int visibleStacks = Mth.clamp(stacks, 1, entity.getMaxStacks());
        float age = (float)entity.tickCount + partialTick;
        double entityX = Mth.lerp(partialTick, entity.xo, entity.getX());
        double entityY = Mth.lerp(partialTick, entity.yo, entity.getY());
        double entityZ = Mth.lerp(partialTick, entity.zo, entity.getZ());
        double targetOffsetX = Mth.lerp(partialTick, target.xo, target.getX()) - entityX;
        double targetOffsetY = Mth.lerp(partialTick, target.yo, target.getY()) - entityY;
        double targetOffsetZ = Mth.lerp(partialTick, target.zo, target.getZ()) - entityZ;
        float targetWidth = Math.max(0.6F, target.getBbWidth());
        ResourceLocation texture = getTextureLocation(entity);
        boolean question = QUESTION_TEXTURE.equals(texture);
        float scale = question ? 1.25F : 1.0F;
        float radius = Math.max(0.42F, targetWidth * 0.82F) * ORBIT_RADIUS_SCALE * scale;
        float bubbleSize = Mth.clamp(targetWidth * 0.24F, 0.16F, 0.34F) * BUBBLE_SIZE_SCALE * scale;
        int color = question ? 0xFFFFFF : entity.getBubbleColor();
        float red = (float)(color >> 16 & 255) / 255.0F;
        float green = (float)(color >> 8 & 255) / 255.0F;
        float blue = (float)(color & 255) / 255.0F;
        VertexConsumer consumer = buffer.getBuffer(JudgementCutEffectRenderTypes.translucentTexture(texture));
        for (int i = 0; i < visibleStacks; ++i) {
            float angle = age * ORBIT_SPEED + (float)i * TAU / (float)visibleStacks;
            float x = Mth.cos(angle) * radius;
            float z = Mth.sin(angle) * radius;
            float bob = Mth.sin(age * 0.11F + (float)i * 1.73F) * 0.11F * scale;
            float pulse = 1.0F + Mth.sin(age * 0.16F + (float)i * 0.91F) * 0.08F;
            float alpha = Mth.clamp(0.68F + 0.045F * (float)visibleStacks, 0.68F, 0.92F);
            float u0 = question ? (i % 2) * 0.5F : 0.0F;
            float u1 = question ? u0 + 0.5F : 1.0F;
            this.renderBubble(poseStack, consumer, targetOffsetX + (double)x, targetOffsetY + (double)(orbitHeight + bob), targetOffsetZ + (double)z, bubbleSize * pulse, alpha, red, green, blue, u0, u1);
        }
    }

    private void renderBubble(PoseStack poseStack, VertexConsumer consumer, double x, double y, double z, float size, float alpha, float red, float green, float blue, float u0, float u1) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        PoseStack.Pose pose = poseStack.last();
        this.bubbleVertex(pose, consumer, -size, -size, 0.0F, u0, 1.0F, alpha, red, green, blue);
        this.bubbleVertex(pose, consumer, size, -size, 0.0F, u1, 1.0F, alpha, red, green, blue);
        this.bubbleVertex(pose, consumer, size, size, 0.0F, u1, 0.0F, alpha, red, green, blue);
        this.bubbleVertex(pose, consumer, -size, size, 0.0F, u0, 0.0F, alpha, red, green, blue);
        poseStack.popPose();
    }

    private void bubbleVertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, float alpha, float red, float green, float blue) {
        Matrix4f matrix = pose.pose();
        consumer.vertex(matrix, x, y, z)
                .color(red, green, blue, alpha)
                .uv(u, v)
                .uv2(FULL_BRIGHT)
                .endVertex();
    }
}
