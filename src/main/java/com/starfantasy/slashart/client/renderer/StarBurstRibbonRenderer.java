package com.starfantasy.slashart.client.renderer;

import com.starfantasy.library.vfx.StarFantasyRibbonGeometry;

import com.mojang.blaze3d.vertex.*;
import com.starfantasy.slashart.entity.StarBurstRibbonEntity;
import com.starfantasy.library.vfx.client.StarFantasyDeferredWorldRenderer;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import com.starfantasy.library.vfx.client.StarFantasyVfxRenderTypes;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class StarBurstRibbonRenderer extends EntityRenderer<StarBurstRibbonEntity> {
    public StarBurstRibbonRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public ResourceLocation getTextureLocation(StarBurstRibbonEntity entity){return null;}
    @Override public boolean shouldRender(StarBurstRibbonEntity entity,Frustum frustum,double x,double y,double z) {
        return frustum.isVisible(entity.getBoundingBox().inflate(entity.visualRadius()*2.5F+2));
    }
    @Override public void render(StarBurstRibbonEntity entity,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light) {
        if(StarFantasyShaderCompat.isRenderingShaderShadowPass())return;
        if(StarFantasyDeferredWorldRenderer.shouldDefer()) {
            StarFantasyDeferredWorldRenderer.defer(poses,(restored,deferred)->render(entity,yaw,partial,restored,deferred,light));
            return;
        }
        float age=entity.visualAge(partial);
        float progress=age/entity.animationTicks();
        float fade=StarFantasyRibbonGeometry.opacity(age,entity.lifetime());if(fade<=0)return;
        float radius=entity.visualRadius();
        var camera=entityRenderDispatcher.cameraOrientation();
        var worldUp=new org.joml.Vector3f(0,1,0).rotate(new org.joml.Quaternionf(camera).conjugate());
        float lift=StarFantasyRibbonGeometry.groundLift(progress,radius,worldUp.x,worldUp.y,worldUp.z);
        poses.pushPose();poses.translate(0,lift,0);poses.mulPose(camera);poses.scale(radius,radius,radius);
        Matrix4f pose=poses.last().pose();VertexConsumer buffer=buffers.getBuffer(StarFantasyVfxRenderTypes.translucentPositionColor());
        float[] point=new float[3];
        for(int arm=0;arm<StarFantasyRibbonGeometry.RIBBONS;arm++)for(int layer=0;layer<3;layer++) {
            int color=StarFantasyRibbonGeometry.color(arm);
            float red=((color>>16)&255)/255F,green=((color>>8)&255)/255F,blue=(color&255)/255F;
            float width=layer==0?.11F:layer==1?.065F:.012F;
            float alpha=fade*(layer==0?.24F:layer==1?.58F:.9F);
            float white=layer==2?.5F:.12F;
            for(int i=0;i<StarFantasyRibbonGeometry.SEGMENTS;i++) {
                for(int corner=0;corner<4;corner++) {
                    float u=(i+(corner==1 || corner==2?1:0))/(float)StarFantasyRibbonGeometry.SEGMENTS;
                    StarFantasyRibbonGeometry.point(arm,u,progress,width,corner<2?-1:1,point);
                    buffer.vertex(pose,point[0],point[1],point[2]+StarFantasyRibbonGeometry.layerDepth(u,layer))
                        .color(red+(1-red)*white,green+(1-green)*white,blue+(1-blue)*white,alpha).endVertex();
                }
            }
        }
        for(int i=0;i<StarFantasyRibbonGeometry.RIBBONS*6;i++) {
            float u=.18F+(i%6)*.14F;
            StarFantasyRibbonGeometry.point(i/6,u,progress,0,0,point);
            float x=point[0]+(float)Math.sin(i*2.3)*.07F,y=point[1]+(float)Math.cos(i*3.1)*.07F;
            float a=fade*(.4F+.4F*(float)Math.sin(entity.visualAge(partial)*.6+i));
            star(buffer,pose,x,y,.009F,.0013F,.82F,.83F,1,a);
        }
        star(buffer,pose,0,0,StarFantasyRibbonGeometry.CENTER_GLOW_LENGTH,StarFantasyRibbonGeometry.CENTER_GLOW_WIDTH,.78F,.85F,1,fade*.22F);
        star(buffer,pose,0,0,StarFantasyRibbonGeometry.CENTER_STAR_LENGTH,StarFantasyRibbonGeometry.CENTER_STAR_WIDTH,1,.94F,1,fade);
        poses.popPose();
    }
    private static void star(VertexConsumer out,Matrix4f pose,float x,float y,float length,float width,float r,float g,float b,float alpha) {
        for(int axis=0;axis<2;axis++) {
            float dx=axis==0?length:width,dy=axis==0?width:length;
            out.vertex(pose,x-dx,y,0).color(r,g,b,alpha).endVertex();
            out.vertex(pose,x,y-dy,0).color(r,g,b,alpha).endVertex();
            out.vertex(pose,x+dx,y,0).color(r,g,b,alpha).endVertex();
            out.vertex(pose,x,y+dy,0).color(r,g,b,alpha).endVertex();
        }
    }
}
