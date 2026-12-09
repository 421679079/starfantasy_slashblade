package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.blade.SlashRibbonMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.CinematicSlashEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class CinematicSlashRenderer extends EntityRenderer<CinematicSlashEntity> {
    private final SlashRibbonMeshRenderer mesh = new SlashRibbonMeshRenderer();
    public CinematicSlashRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(CinematicSlashEntity entity, float yaw, float partialTick,
                                 PoseStack poses, MultiBufferSource buffers, int light) {
        float progress = Mth.clamp((entity.tickCount + partialTick) / CinematicSlashEntity.LIFETIME, 0, 1);
        poses.pushPose();
        BladeVisualTransforms.slash(poses.last().pose(), entity.getYRot(), entity.getXRot(),
                entity.roll(), 0, progress, entity.scale());
        mesh.render(buffers.getBuffer(SwordEffectRenderTypes.slashRibbon(SlashRibbonMeshRenderer.TEXTURE)),
                poses.last().pose(), entity.color(), entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) <= 1024, progress);
        poses.popPose();
    }

    @Override public ResourceLocation getTextureLocation(CinematicSlashEntity entity) { return SlashRibbonMeshRenderer.TEXTURE; }
}
