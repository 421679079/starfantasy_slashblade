package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.blade.DriveRibbonMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.SlashDriveEntity;
import mods.flammpfeil.slashblade.client.renderer.entity.DriveRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class SlashDriveRenderer extends DriveRenderer<SlashDriveEntity> {
    private final DriveRibbonMeshRenderer mesh = new DriveRibbonMeshRenderer();

    public SlashDriveRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(SlashDriveEntity entity, float yaw, float partialTick,
                                 PoseStack poses, MultiBufferSource buffers, int light) {
        float age = entity.tickCount + partialTick;
        poses.pushPose();
        BladeVisualTransforms.drive(poses.last().pose(), Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()),
                Mth.rotLerp(partialTick, entity.xRotO, entity.getXRot()), entity.getRotationRoll(), 1, false);
        mesh.render(buffers.getBuffer(SwordEffectRenderTypes.slashRibbon(DriveRibbonMeshRenderer.TEXTURE)),
                poses.last().pose(), entity.getColor(), entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) < 1024,
                age, entity.getLifetime(), (entity.getId() * 0.618034F) % 1, 1,
                entity.getDeltaMovement().lengthSqr() > 0.0004D ? 1 : 0, age);
        poses.popPose();
    }

    @Override public ResourceLocation getTextureLocation(SlashDriveEntity entity) {
        return DriveRibbonMeshRenderer.TEXTURE;
    }
}
