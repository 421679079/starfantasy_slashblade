package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.api.LongHandAttack;
import com.starfantasy.library.vfx.client.longhand.LongHandClawRenderer;
import com.starfantasy.slashart.entity.BanquetHandEntity;
import com.starfantasy.slashart.mechanic.BanquetPattern;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class BanquetHandRenderer extends GeoEntityRenderer<BanquetHandEntity> {
    public BanquetHandRenderer(EntityRendererProvider.Context context) {
        super(context,new GeoModel<>() {
            @Override public ResourceLocation getModelResource(BanquetHandEntity entity){return LongHandAttack.MODEL;}
            @Override public ResourceLocation getTextureResource(BanquetHandEntity entity){return LongHandAttack.TEXTURE;}
            @Override public ResourceLocation getAnimationResource(BanquetHandEntity entity){return LongHandAttack.ANIMATIONS;}
        });
        withScale(.65F);shadowRadius=0;
    }
    @Override public RenderType getRenderType(BanquetHandEntity entity,ResourceLocation texture,MultiBufferSource buffers,float partialTick){
        return RenderType.entityTranslucent(texture);
    }
    @Override protected void applyRotations(BanquetHandEntity entity,PoseStack pose,float age,float bodyYaw,float partialTick){
        super.applyRotations(entity,pose,age,entity.facing(),partialTick);
    }
    @Override public void render(BanquetHandEntity entity,float yaw,float partialTick,PoseStack pose,MultiBufferSource buffers,int light){
        super.render(entity,yaw,partialTick,pose,buffers,light);
        float clawAge=entity.clawAge(partialTick);
        if(clawAge<0)return;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-entity.facing()));
        pose.translate(0,BanquetPattern.CLAW_HEIGHT,BanquetPattern.CLAW_FORWARD);
        LongHandClawRenderer.render(pose, buffers, entity.attack(), clawAge, BanquetPattern.CLAW_SCALE);
        pose.popPose();
    }
}
