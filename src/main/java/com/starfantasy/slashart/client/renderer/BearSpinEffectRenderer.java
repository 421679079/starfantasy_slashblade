package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.blade.PhantomSwordMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.BearSpinEffectEntity;
import com.starfantasy.slashart.mechanic.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

public final class BearSpinEffectRenderer extends EntityRenderer<BearSpinEffectEntity> {
    private final PhantomSwordMeshRenderer mesh=new PhantomSwordMeshRenderer();
    public BearSpinEffectRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public ResourceLocation getTextureLocation(BearSpinEffectEntity entity){return CarvedSwordAura.ATLAS;}
    @Override public void render(BearSpinEffectEntity entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        float now=entity.age(partial);
        for(int i=0;i<Math.min(2,entity.hits());i++){
            float alpha=.65F*BearSpinPattern.runeAlpha(now,i,entity.hits());
            if(alpha<=.001F)continue;
            pose.pushPose();pose.translate(0,i*.0012,0);pose.mulPose(Axis.YP.rotationDegrees(-BearSpinPattern.yaw(entity.yaw(),i)));
            CarvedSwordAura.renderRune(pose,buffers,entity.color(),entity.size(),true,alpha);
            pose.popPose();
        }
        for(int i=0;i<entity.hits();i++){
            float age=now-BearSpinPattern.FIRST_HIT-i;if(age<0||age>=CarvedSwordAnimation.SWORD_FALL_TICKS+BearSpinPattern.SWORD_FADE)continue;
            float angle=BearSpinPattern.yaw(entity.yaw(),i);
            pose.pushPose();pose.translate(0,i*.0012,0);pose.mulPose(Axis.YP.rotationDegrees(-angle));
            CarvedSwordAura.renderCascades(pose,buffers,entity.color(),age,entity.size(),BearSpinPattern.CASCADES,BearSpinPattern.CASCADE_INTERVAL,.66F);
            pose.popPose();
            var corner=BearSpinPattern.corner(entity.size(),angle);
            pose.pushPose();pose.translate(corner.x,3.5+CarvedSwordAnimation.swordHeight(age),corner.z);
            pose.mulPose(Axis.YP.rotationDegrees(-angle+45));pose.mulPose(Axis.XP.rotationDegrees(90));pose.scale(2,2,2);
            mesh.render(pose,buffers,entity.color(),BearSpinPattern.swordAlpha(age),true,0,age);
            pose.popPose();
        }
    }
}
