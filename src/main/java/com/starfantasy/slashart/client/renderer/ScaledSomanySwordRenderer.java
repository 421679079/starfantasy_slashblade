package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.blade.PhantomSwordMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import com.starfantasy.slashart.entity.SomanySwordEntity;
import mods.flammpfeil.slashblade.client.renderer.entity.SummonedSwordRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public final class ScaledSomanySwordRenderer
extends SummonedSwordRenderer<SomanySwordEntity> {
    private final PhantomSwordMeshRenderer libraryMesh = new PhantomSwordMeshRenderer();

    public ScaledSomanySwordRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(SomanySwordEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.starFantasy$usesLibraryVisual()) {
            Entity target = entity.getHitEntity();
            poseStack.pushPose();
            BladeVisualTransforms.sword(poseStack.last().pose(), Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot()),
                    Mth.rotLerp(partialTicks, entity.xRotO, entity.getXRot()), entity.getRoll(), entity.getVisualScale(),
                    target != null, target == null ? 0 : Mth.rotLerp(partialTicks, target.yRotO, target.getYRot()), entity.getOffsetYaw());
            boolean moving = entity.hasFired() && target == null && entity.getDeltaMovement().lengthSqr() > 0.0004D;
            libraryMesh.render(poseStack, buffer, entity.getColor(), 1,
                    entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) < 1024, moving ? 1 : 0, entity.tickCount + partialTicks);
            poseStack.popPose();
            return;
        }
        poseStack.pushPose();
        float scale = entity.getVisualScale();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
    @Override public ResourceLocation getTextureLocation(SomanySwordEntity entity) {
        return entity.starFantasy$usesLibraryVisual() ? PhantomSwordMeshRenderer.TEXTURE : super.getTextureLocation(entity);
    }
}
