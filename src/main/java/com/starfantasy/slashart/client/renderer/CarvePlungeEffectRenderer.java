package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.blade.*;
import com.starfantasy.slashart.entity.CarvePlungeEffectEntity;
import com.starfantasy.slashart.mechanic.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

public final class CarvePlungeEffectRenderer extends EntityRenderer<CarvePlungeEffectEntity> {
    private final PhantomSwordMeshRenderer mesh=new PhantomSwordMeshRenderer();
    public CarvePlungeEffectRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public ResourceLocation getTextureLocation(CarvePlungeEffectEntity entity){return CarvedSwordAura.ATLAS;}
    @Override public void render(CarvePlungeEffectEntity entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        float age=entity.age(partial);if(age<0||age>=23)return;
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-CarvePlungePattern.squareYaw(entity.yaw())));
        CarvedSwordAura.renderSummon(pose,buffers,entity.color(),age,(float)CarvePlungePattern.squareSide(entity.size()),
            CarvedSwordAnimation.CASCADE_COUNT,CarvedSwordAnimation.CASCADE_INTERVAL,true,1F,.90F);
        pose.popPose();
        pose.pushPose();pose.translate(0,(PhantomSwordGeometry.TIP-2.0)*entity.size()+CarvedSwordAnimation.swordHeight(age),0);
        pose.mulPose(Axis.YP.rotationDegrees(-entity.yaw()));pose.mulPose(Axis.XP.rotationDegrees(90));pose.scale(entity.size(),entity.size(),entity.size());
        mesh.render(pose,buffers,entity.color(),BearSpinPattern.swordAlpha(age),true,0,age);
        pose.popPose();
    }
}
