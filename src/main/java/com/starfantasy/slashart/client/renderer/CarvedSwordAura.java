package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.*;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.library.vfx.client.blade.SlashRibbonRenderPass;
import com.starfantasy.slashart.mechanic.CarvedSwordAnimation;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class CarvedSwordAura {
    public static final ResourceLocation ATLAS=new ResourceLocation("star_fantasy","textures/effect/defier_thorn/summon_atlas.png");
    public static final ResourceLocation OCEAN_BASE=new ResourceLocation("star_fantasy","textures/effect/defier_thorn/ocean_base.png");
    private static final float PAD=512F/450F, TAU=(float)(Math.PI*2);

    public static void render(PoseStack pose,MultiBufferSource buffers,int color,float age){
        age=Math.max(0,age);
        renderBase(pose,buffers,color,age,CarvedSwordAnimation.baseScale(age));
        renderSummon(pose,buffers,color,age,1.5F,CarvedSwordAnimation.CASCADE_COUNT,CarvedSwordAnimation.CASCADE_INTERVAL,false,1F,.90F);
    }
    public static void renderSummon(PoseStack pose,MultiBufferSource buffers,int color,float age,float size,int count,int interval,boolean matchBorder,float runeStrength,float frameStrength){
        renderRune(pose,buffers,color,size,matchBorder,runeStrength*CarvedSwordAnimation.runeAlpha(age));
        renderCascades(pose,buffers,color,age,size,count,interval,frameStrength);
    }
    public static void renderRune(PoseStack pose,MultiBufferSource buffers,int color,float size,boolean matchBorder,float alpha){
        if(alpha<=.001F)return;
        SlashRibbonRenderPass.render(pose,buffers,ATLAS,(out,matrix) ->
            quad(out,matrix,0,size*(matchBorder?1024F/768:1),.045F,0,whiten(color,.35F),alpha));
    }
    public static void renderCascades(PoseStack pose,MultiBufferSource buffers,int color,float age,float size,int count,int interval,float frameStrength){
        SlashRibbonRenderPass.render(pose,buffers,ATLAS,(out,matrix) -> {
        for(int i=0;i<count;i++){
            float elapsed=age-i*interval;
            float height=elapsed<0||elapsed>=CarvedSwordAnimation.CASCADE_FALL_TICKS?-1:2*(1-elapsed/CarvedSwordAnimation.CASCADE_FALL_TICKS);
            if(height>=0)quad(out,matrix,1,size*PAD,.045F+height,0,whiten(color,.35F),frameStrength);
        }
        });
    }
    static void renderBase(PoseStack pose,MultiBufferSource buffers,int color,float age,float scale){
        if(scale<=.001F)return;
        pose.pushPose();
        pose.scale(scale,1,scale);
        var matrix=pose.last().pose();
        quad(buffers.getBuffer(CarvedSwordBaseRenderType.BASE),matrix,-1,1,.018F,0,0xFFFFFF,.92F);
        SlashRibbonRenderPass.render(pose,buffers,ATLAS,(out,ribbonMatrix) -> {
        quad(out,ribbonMatrix,2,1.9F,.022F,0,color,.20F);
        for(int i=0;i<4;i++){
            float angle=i*(float)Math.PI/8+(i%2==0?1:-1)*TAU*age/80;
            quad(out,ribbonMatrix,1,(.60F-i*.105F)*PAD,.048F+i*.006F,angle,color,.70F-i*.055F);
        }
        for(int i=0;i<3;i++){
            float rippleAge=age-i*24;if(rippleAge<0)continue;
            float u=(rippleAge%72)/72;
            quad(out,ribbonMatrix,1,PAD*(1+u*.85F),.040F+i*.002F,0,color,.38F*(1-u)*(1-u));
        }
        });
        pose.popPose();
    }
    private static int whiten(int c,float w){
        int r=(int)((c>>16&255)*(1-w)+255*w),g=(int)((c>>8&255)*(1-w)+255*w),b=(int)((c&255)*(1-w)+255*w);
        return r<<16|g<<8|b;
    }
    private static void quad(VertexConsumer out,Matrix4f matrix,int tile,float size,float y,float angle,int color,float alpha){
        if(alpha<=.001F)return;
        float h=size*.5F,c=(float)Math.cos(angle),s=(float)Math.sin(angle);
        boolean base=tile<0;
        float inset=.5F/(base?128:512),span=(base?1F:.5F)-2*inset;
        float u=(base?0:(tile%2)*.5F)+inset,v=(base?0:(tile/2)*.5F)+inset;
        emit(out,matrix,-h,y,-h,c,s,u,v,color,alpha);
        emit(out,matrix,-h,y,h,c,s,u,v+span,color,alpha);
        emit(out,matrix,h,y,h,c,s,u+span,v+span,color,alpha);
        emit(out,matrix,h,y,-h,c,s,u+span,v,color,alpha);
    }
    private static void emit(VertexConsumer out,Matrix4f matrix,float x,float y,float z,float c,float s,float u,float v,int color,float alpha){
        out.vertex(matrix,x*c+z*s,y,-x*s+z*c).color((color>>16&255)/255F,(color>>8&255)/255F,(color&255)/255F,alpha)
            .uv(u,v).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }
    private CarvedSwordAura(){}
}
