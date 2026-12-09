package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.blade.SlashRibbonMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.SharedBladeVisual;
import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank;
import mods.flammpfeil.slashblade.client.renderer.entity.SlashEffectRenderer;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class SharedSlashEffectRenderer extends SlashEffectRenderer<EntitySlashEffect> {
    private final SlashRibbonMeshRenderer mesh = new SlashRibbonMeshRenderer();
    public SharedSlashEffectRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(EntitySlashEffect entity, float yaw, float partialTick,
                                 PoseStack poses, MultiBufferSource buffers, int light) {
        if (!((SharedBladeVisual)entity).starFantasy$usesLibraryVisual()) {
            super.render(entity, yaw, partialTick, poses, buffers, light);
            return;
        }
        float progress = Mth.clamp((entity.tickCount + partialTick) / Math.max(1, entity.getLifetime()), 0, 1);
        int color = entity.getRankCode().level < IConcentrationRank.ConcentrationRanks.C.level ? 0x555555 : entity.getColor();
        poses.pushPose();
        BladeVisualTransforms.slash(poses.last().pose(), Mth.lerp(partialTick, entity.yRotO, entity.getYRot()),
                Mth.lerp(partialTick, entity.xRotO, entity.getXRot()), entity.getRotationRoll(),
                entity.getRotationOffset(), progress, entity.getBaseSize());
        mesh.render(buffers.getBuffer(SwordEffectRenderTypes.slashRibbon(SlashRibbonMeshRenderer.TEXTURE)),
                poses.last().pose(), color, entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) <= 1024, progress);
        poses.popPose();
    }

    @Override public ResourceLocation getTextureLocation(EntitySlashEffect entity) {
        return ((SharedBladeVisual)entity).starFantasy$usesLibraryVisual()
                ? SlashRibbonMeshRenderer.TEXTURE : super.getTextureLocation(entity);
    }
}
