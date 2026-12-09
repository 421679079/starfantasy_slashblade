package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.library.vfx.client.blade.PhantomSwordMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.ExplosionSwordEntity;
import mods.flammpfeil.slashblade.client.renderer.entity.SummonedSwordRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ScaledSummonedSwordRenderer
extends SummonedSwordRenderer<ExplosionSwordEntity> {
    private final PhantomSwordMeshRenderer mesh = new PhantomSwordMeshRenderer();
    public ScaledSummonedSwordRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(ExplosionSwordEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.isModelHidden()) return;
        if (entity.starFantasy$usesLibraryVisual()) {
            poseStack.pushPose();
            BladeVisualTransforms.sword(poseStack.last().pose(), Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot()),
                    Mth.rotLerp(partialTicks, entity.xRotO, entity.getXRot()), entity.getRoll(), entity.getVisualScale(), false, 0, 0);
            mesh.render(poseStack, buffer, entity.getColor(), 1,
                    entity.distanceToSqr(entityRenderDispatcher.camera.getPosition()) < 1024,
                    entity.isStuck() ? 0 : 1, entity.tickCount + partialTicks);
            poseStack.popPose();
            return;
        }
        poseStack.pushPose();
        float scale = entity.getVisualScale();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    @Override public Vec3 getRenderOffset(ExplosionSwordEntity entity, float partialTick) {
        return entity.getAttachmentRenderOffset(partialTick);
    }

    @Override public ResourceLocation getTextureLocation(ExplosionSwordEntity entity) {
        return entity.starFantasy$usesLibraryVisual() ? PhantomSwordMeshRenderer.TEXTURE : super.getTextureLocation(entity);
    }
}
