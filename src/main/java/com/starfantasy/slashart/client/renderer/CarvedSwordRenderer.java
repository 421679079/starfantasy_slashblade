package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.blade.PhantomSwordMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.entity.CarvedSwordEntity;
import com.starfantasy.slashart.mechanic.CarvedSwordAnimation;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public final class CarvedSwordRenderer extends EntityRenderer<CarvedSwordEntity> {
    private final PhantomSwordMeshRenderer mesh=new PhantomSwordMeshRenderer();
    public CarvedSwordRenderer(EntityRendererProvider.Context ctx){super(ctx);}
    @Override public ResourceLocation getTextureLocation(CarvedSwordEntity e){return PhantomSwordMeshRenderer.TEXTURE;}
    @Override public Vec3 getRenderOffset(CarvedSwordEntity e,float partial) {
        if(!e.carried())return Vec3.ZERO;
        var owner=e.ownerId().map(id->e.level().getPlayerByUUID(id)).orElse(null);
        if(owner==null)return Vec3.ZERO;
        float yaw=net.minecraft.util.Mth.rotLerp(partial,owner.yBodyRotO,owner.yBodyRot);
        return owner.getPosition(partial).subtract(e.getPosition(partial)).add(CarvedSwordEntity.carriedOffset(yaw,e.kind()));
    }
    @Override public void render(CarvedSwordEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        int color=CarvedSwordRecallVisuals.color(e.kind());float age=e.age(partial);
        if(!e.carried()){
            CarvedSwordBaseExit.track(e,color);
            CarvedSwordAura.render(pose,buffers,color,age);
        }
        pose.pushPose();
        if(e.carried()) {
            var owner=e.ownerId().map(id->e.level().getPlayerByUUID(id)).orElse(null);
            float body=owner==null?yaw:net.minecraft.util.Mth.rotLerp(partial,owner.yBodyRotO,owner.yBodyRot);
            pose.mulPose(Axis.YP.rotationDegrees(-body+90));
            pose.mulPose(Axis.XP.rotationDegrees(-25+e.kind()*25));
            pose.mulPose(Axis.ZP.rotationDegrees(90));
            float growth=CarvedSwordRecallVisuals.carriedScale(e,partial);pose.scale(.3F*growth,.3F*growth,.3F*growth);
        } else {
            pose.translate(0,1.25+CarvedSwordAnimation.swordHeight(age),0);
            pose.mulPose(Axis.YP.rotationDegrees(e.groundYaw()));
            pose.mulPose(Axis.XP.rotationDegrees(90));
        }
        mesh.render(pose,buffers,color,1,true,0,age);
        if(!e.carried())CarvedSwordOrbit.render(pose,buffers,e.kind(),color,age,1);
        pose.popPose();
    }
}
