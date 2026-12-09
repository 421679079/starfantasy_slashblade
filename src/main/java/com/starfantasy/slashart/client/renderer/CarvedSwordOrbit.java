package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.*;
import com.starfantasy.library.vfx.client.StarFantasyDeferredWorldRenderer;
import net.minecraft.client.renderer.*;
import net.minecraft.world.phys.Vec3;

public final class CarvedSwordOrbit {
    private static final double TAU=Math.PI*2,GROUND_LIFT=1.25,BASE_HEIGHT=.045;
    public static void render(PoseStack pose,MultiBufferSource buffers,int kind,int color,float age,float alpha){
        if(alpha<=.001F||age<3||com.starfantasy.library.vfx.client.StarFantasyShaderCompat.isRenderingShaderShadowPass())return;
        if(StarFantasyDeferredWorldRenderer.shouldDefer()){
            StarFantasyDeferredWorldRenderer.defer(pose,(restored,deferred)->render(restored,deferred,kind,color,age,alpha));return;
        }
        var out=buffers.getBuffer(RenderType.lightning());
        if(kind==0)water(out,pose,color,age,alpha);
        else if(kind==1)sound(out,pose,color,age,alpha);
        else wind(out,pose,color,age,alpha);
    }
    private static void water(VertexConsumer out,PoseStack pose,int color,float age,float alpha){
        for(int strand=0;strand<2;strand++)for(int i=0;i<64;i++){
            double u=i/64D,v=(i+1)/64D;
            Vec3 a=waterPoint(u,age,strand),b=waterPoint(v,age,strand);
            float flow=(float)(.78+.22*Math.sin(u*TAU*3-age*.14+strand*Math.PI));
            ribbon(out,pose,a,b,.028,color,alpha*flow*(float)(1-.65*smooth(.80,1,u)),new Vec3(0,0,1));
        }
    }
    private static Vec3 waterPoint(double u,float age,int strand){
        double angle=TAU*(u*2.25-age/80D)+strand*Math.PI,radius=.18+.07*Math.sin(u*Math.PI);
        return new Vec3(Math.cos(angle)*radius,Math.sin(angle)*radius,GROUND_LIFT-BASE_HEIGHT-u*2.6);
    }
    private static void wind(VertexConsumer out,PoseStack pose,int color,float age,float alpha){
        for(int ring=0;ring<5;ring++){
            double u=fract(age/80D+ring/5D),radius=.10+.70*u,z=GROUND_LIFT-BASE_HEIGHT-u;
            float opacity=alpha*(float)(smooth(0,.10,u)*(1-smooth(.72,1,u)));
            for(int i=0;i<32;i++){
                double a=TAU*i/32,b=TAU*(i+1)/32;
                ribbon(out,pose,new Vec3(Math.cos(a)*radius,Math.sin(a)*radius,z),
                        new Vec3(Math.cos(b)*radius,Math.sin(b)*radius,z),.019+.009*u,color,opacity,new Vec3(0,0,1));
            }
        }
    }
    private static void sound(VertexConsumer out,PoseStack pose,int color,float age,float alpha){
        var matrix=pose.last().pose();Vec3 right=new Vec3(matrix.m00(),matrix.m10(),0).normalize();
        if(right.lengthSqr()<1e-8)right=new Vec3(1,0,0);
        Vec3 normal=right.cross(new Vec3(0,0,1));
        for(int wave=0;wave<4;wave++){
            double u=fract(age/60D+wave/4D),radius=.30+u*.95;
            float opacity=alpha*(float)(smooth(0,.09,u)*(1-smooth(.74,1,u)));
            for(int side:new int[]{-1,1})for(int i=0;i<24;i++){
                double a=Math.toRadians(-65+130*i/24D),b=Math.toRadians(-65+130*(i+1)/24D);
                Vec3 from=right.scale(side*(.16+radius*Math.cos(a))).add(0,0,GROUND_LIFT-1.78-radius*Math.sin(a));
                Vec3 to=right.scale(side*(.16+radius*Math.cos(b))).add(0,0,GROUND_LIFT-1.78-radius*Math.sin(b));
                ribbon(out,pose,from,to,.022,color,opacity,normal);
            }
        }
    }
    private static void ribbon(VertexConsumer out,PoseStack pose,Vec3 a,Vec3 b,double width,int color,float alpha,Vec3 normal){
        if(alpha<.002F)return;Vec3 side=b.subtract(a).cross(normal).normalize().scale(width);
        if(side.lengthSqr()<1e-12)return;
        band(out,pose,a,b,side.scale(2.4),color,.12F*alpha);
        band(out,pose,a,b,side,color,.66F*alpha);
    }
    private static void band(VertexConsumer out,PoseStack pose,Vec3 a,Vec3 b,Vec3 side,int color,float alpha){
        emit(out,pose,a.add(side),color,alpha);emit(out,pose,a.subtract(side),color,alpha);
        emit(out,pose,b.subtract(side),color,alpha);emit(out,pose,b.add(side),color,alpha);
    }
    private static double fract(double x){return x-Math.floor(x);}
    private static double smooth(double a,double b,double value){double t=Math.max(0,Math.min(1,(value-a)/(b-a)));return t*t*(3-2*t);}
    private static void emit(VertexConsumer out,PoseStack pose,Vec3 p,int color,float alpha){out.vertex(pose.last().pose(),(float)p.x,(float)p.y,(float)p.z).color((color>>16&255)/255F,(color>>8&255)/255F,(color&255)/255F,alpha).endVertex();}
    private CarvedSwordOrbit(){}
}
