package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.StarFantasyStarArrowVisual;
import com.starfantasy.library.vfx.client.StarFantasyStarArrowVisualRenderer;
import com.starfantasy.slashart.entity.StarArrowEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class StarArrowRenderer extends EntityRenderer<StarArrowEntity> {
    public StarArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public ResourceLocation getTextureLocation(@NotNull StarArrowEntity entity) {
        return StarFantasyStarArrowVisualRenderer.starTexture();
    }

    public void render(StarArrowEntity entity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isExploded()) com.starfantasy.library.vfx.client.StarFantasyStarArrowTrailRenderer.render(entity, entity,
                entity.getExplosionTrailAge(), StarArrowEntity.EXPLOSION_TRAIL_TICKS, partialTicks, poseStack, buffer);
        else StarFantasyStarArrowVisualRenderer.renderAtEntityOrigin(entity, (StarFantasyStarArrowVisual)entity, partialTicks, poseStack, buffer, MinecraftInstanceProvider.camera());
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static final class MinecraftInstanceProvider {
        static Camera camera() {
            return net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera();
        }
    }
}
