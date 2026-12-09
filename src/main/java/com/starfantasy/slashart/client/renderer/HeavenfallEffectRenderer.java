package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starfantasy.library.vfx.client.blade.SlashRibbonMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.library.vfx.client.finalcurtain.FinalCurtainRenderTypes;
import com.starfantasy.library.vfx.client.StarFantasyStarArrowVisualRenderer;
import com.starfantasy.slashart.entity.HeavenfallEffectEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class HeavenfallEffectRenderer extends EntityRenderer<HeavenfallEffectEntity> {
    private final SlashRibbonMeshRenderer mesh = new SlashRibbonMeshRenderer();
    public HeavenfallEffectRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(HeavenfallEffectEntity entity, float yaw, float partial,
                                 PoseStack poses, MultiBufferSource buffers, int light) {
        boolean near = entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) <= 1024;
        if (entity.centerStar()) {
            float scale = entity.centerStarScale(partial) * HeavenfallEffectEntity.CENTER_STAR_BASE_SIZE;
            if (scale > 0) {
                double age = entity.age(partial);
                int tick = (int)Math.floor(age), color = entity.color();
                StarFantasyStarArrowVisualRenderer.renderCenterStar(entity.getId(), tick, Vec3.ZERO, (float)(age - tick),
                        entityRenderDispatcher.camera, poses, buffers, ((color >> 16) & 255) / 255F,
                        ((color >> 8) & 255) / 255F, (color & 255) / 255F, scale, HeavenfallEffectEntity.CENTER_STAR_ROTATION);
            }
            return;
        }
        if (entity.age(partial) >= 0 && entity.age(partial) < HeavenfallEffectEntity.PULL_TICKS)
            ring(entity, partial, poses, buffers);
        double age = entity.burstAge(partial);
        if (age < 0) return;
        poses.pushPose(); poses.translate(0, 2, 0);
        for (var cut : HeavenfallEffectEntity.CUTS) {
            float progress = (float)((age * HeavenfallEffectEntity.BURST_SPEED - cut.birth()) / 10);
            if (progress >= 0 && progress < 1)
                slash(entity, cut.yaw(), cut.pitch(), cut.roll(), progress,
                        (float)HeavenfallEffectEntity.BURST_SCALE, near, poses, buffers);
        }
        poses.popPose();
    }
    private void slash(HeavenfallEffectEntity entity, float yaw, float pitch, float roll,
                       float progress, float scale, boolean near, PoseStack poses, MultiBufferSource buffers) {
        poses.pushPose(); poses.scale(scale, scale, scale);
        BladeVisualTransforms.slash(poses.last().pose(), yaw, pitch, roll, 0, progress, 1);
        mesh.render(buffers.getBuffer(SwordEffectRenderTypes.slashRibbon(SlashRibbonMeshRenderer.TEXTURE)),
                poses.last().pose(), entity.color(), near, progress);
        poses.popPose();
    }
    private static void ring(HeavenfallEffectEntity entity, float partial, PoseStack poses, MultiBufferSource buffers) {
        float progress = (float)entity.age(partial) / HeavenfallEffectEntity.PULL_TICKS;
        float fade = 1 - progress, radius = entity.ringRadius(partial);
        var consumer = buffers.getBuffer(FinalCurtainRenderTypes.shockwaveRing());
        var matrix = poses.last().pose();
        band(consumer, matrix, .09F, radius, .45F * 3.2F, .48F, .16F, 1, fade * .24F);
        band(consumer, matrix, .102F, radius, .45F,
                Mth.lerp(.62F, .48F, 1), Mth.lerp(.62F, .16F, 1), 1, fade * .92F);
    }
    private static void band(VertexConsumer consumer, Matrix4f matrix, float y, float radius, float thickness,
                             float red, float green, float blue, float alpha) {
        float inner = Math.max(0, radius - thickness * .5F), outer = radius + thickness * .5F;
        for (int segment = 0; segment < 64; segment++) {
            float a = Mth.TWO_PI * segment / 64, b = Mth.TWO_PI * (segment + 1) / 64;
            vertex(consumer, matrix, Mth.cos(a) * outer, y, Mth.sin(a) * outer, red, green, blue, alpha);
            vertex(consumer, matrix, Mth.cos(a) * inner, y, Mth.sin(a) * inner, red, green, blue, alpha);
            vertex(consumer, matrix, Mth.cos(b) * inner, y, Mth.sin(b) * inner, red, green, blue, alpha);
            vertex(consumer, matrix, Mth.cos(b) * outer, y, Mth.sin(b) * outer, red, green, blue, alpha);
        }
    }
    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float red, float green, float blue, float alpha) {
        consumer.vertex(matrix, x, y, z).color(red, green, blue, alpha).endVertex();
    }
    @Override public ResourceLocation getTextureLocation(HeavenfallEffectEntity entity) { return SlashRibbonMeshRenderer.TEXTURE; }
}
