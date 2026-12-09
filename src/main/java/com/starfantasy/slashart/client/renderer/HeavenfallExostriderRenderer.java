package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.entity.HeavenfallExostriderEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.core.object.Color;

public final class HeavenfallExostriderRenderer extends GeoEntityRenderer<HeavenfallExostriderEntity> {
    public HeavenfallExostriderRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<>() {
            @Override public ResourceLocation getModelResource(HeavenfallExostriderEntity entity) { return StarFantasySlashArtMod.id("geo/entity/exostrider_upperbody.geo.json"); }
            @Override public ResourceLocation getTextureResource(HeavenfallExostriderEntity entity) { return StarFantasySlashArtMod.id("textures/entity/exostrider_upperbody.png"); }
            @Override public ResourceLocation getAnimationResource(HeavenfallExostriderEntity entity) { return StarFantasySlashArtMod.id("animations/entity/exostrider_upperbody.animation.json"); }
        });
        withScale(HeavenfallExostriderEntity.SCALE); shadowRadius = 0;
    }
    @Override public Vec3 getRenderOffset(HeavenfallExostriderEntity entity, float partialTick) {
        return new Vec3(0, HeavenfallExostriderEntity.RENDER_Y_OFFSET, 0);
    }
    @Override public RenderType getRenderType(HeavenfallExostriderEntity entity, ResourceLocation texture,
                                              MultiBufferSource buffers, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }
    @Override public Color getRenderColor(HeavenfallExostriderEntity entity, float partialTick, int packedLight) {
        return Color.ofRGBA(1F, 1F, 1F, entity.opacity(partialTick));
    }
    @Override
    protected void applyRotations(HeavenfallExostriderEntity entity, PoseStack poseStack, float age, float bodyYaw, float partialTick) {
        super.applyRotations(entity, poseStack, age, Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()), partialTick);
    }
}
