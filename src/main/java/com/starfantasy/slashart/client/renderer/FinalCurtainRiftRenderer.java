package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.finalcurtain.FinalCurtainRenderer;
import com.starfantasy.slashart.entity.FinalCurtainRiftEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class FinalCurtainRiftRenderer extends EntityRenderer<FinalCurtainRiftEntity> {
    private static final float EXPLOSION_SCALE_PER_RIFT_SCALE = 30.0F;
    private final FinalCurtainRenderer<FinalCurtainRiftEntity> curtainRenderer;

    public FinalCurtainRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.curtainRenderer = new FinalCurtainRenderer<>(context);
    }

    @Override
    public void render(FinalCurtainRiftEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.curtainRenderer.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        if (!entity.isExplosionVisualActive()) {
            return;
        }

        float progress = entity.getLifeProgress(partialTick);
        float expansion = 1.0F - (float) Math.pow(1.0F - progress, 3.0D);
        float scale = EXPLOSION_SCALE_PER_RIFT_SCALE * entity.getRiftScale() * expansion;
        float alpha = Mth.clamp(1.0F - progress, 0.0F, 1.0F);
        BlackHoleRiftRenderer.renderBurstVisual(
                entity.tickCount + partialTick,
                entity.getSeed(),
                scale,
                alpha,
                poseStack,
                buffer);
    }

    @Override
    public ResourceLocation getTextureLocation(FinalCurtainRiftEntity entity) {
        return this.curtainRenderer.getTextureLocation(entity);
    }
}
