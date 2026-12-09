package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class XDriveExSuperMesh extends RenderType {
    private static ShaderInstance shader;
    private static VertexBuffer wings,flames,petals,rings,sphere,star;
    private static final ResourceLocation STAR=new ResourceLocation("star_fantasy_library","textures/cil_particle/star.png");
    private static final RenderType TYPE=create("x_drive_ex_super",DefaultVertexFormat.POSITION_COLOR_TEX,VertexFormat.Mode.QUADS,256,false,false,
            CompositeState.builder().setShaderState(new ShaderStateShard(()->shader))
                    .setTextureState(new TextureStateShard(STAR,false,false)).setCullState(NO_CULL)
                    .setTransparencyState(new TransparencyStateShard("nova_additive",()->{RenderSystem.enableBlend();RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,GlStateManager.DestFactor.ONE);},()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();}))
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private XDriveExSuperMesh(String n,VertexFormat f,VertexFormat.Mode m,int size,boolean c,boolean s,Runnable setup,Runnable clear){super(n,f,m,size,c,s,setup,clear);}
    @SubscribeEvent public static void shaders(RegisterShadersEvent event)throws IOException{
        close();event.registerShader(new ShaderInstance(event.getResourceProvider(),new ResourceLocation("star_fantasy","x_drive_ex_super"),DefaultVertexFormat.POSITION_COLOR_TEX),s->shader=s);
    }
    private static void close(){for(var b:new VertexBuffer[]{wings,flames,petals,rings,sphere,star})if(b!=null)b.close();wings=flames=petals=rings=sphere=star=null;}
    public static void drawFlightWings(Matrix4f pose,float age,int color){
        draw(0,pose,.70F+.025F*(float)Math.sin(age*.12F),1F,color,true);
    }
    public static void draw(int mode,Matrix4f pose,float age,float alpha,int color){draw(mode,pose,age,alpha,color,false);}
    private static void draw(int mode,Matrix4f pose,float age,float alpha,int color,boolean monochrome){
        if(alpha<=.001F||shader==null)return;
        if(wings==null)build();
        var buffer=switch(mode){case 0->wings;case 1->flames;case 2->petals;case 3,4->sphere;case 5->rings;default->star;};
        TYPE.setupRenderState();
        shader.safeGetUniform("Monochrome").set(monochrome?1F:0F);
        shader.safeGetUniform("Time").set(age);shader.safeGetUniform("Mode").set((float)mode);shader.safeGetUniform("Opacity").set(alpha);
        shader.safeGetUniform("Tint").set((color>>16&255)/255F,(color>>8&255)/255F,(color&255)/255F);
        buffer.bind();buffer.drawWithShader(pose,RenderSystem.getProjectionMatrix(),shader);VertexBuffer.unbind();TYPE.clearRenderState();
    }
    private interface Point{float[] at(int row,int col);}
    private static void grid(BufferBuilder b,int rows,int cols,int seed,float palette,float layer,Point point){
        for(int r=0;r<rows;r++)for(int c=0;c<cols;c++)for(int k=0;k<4;k++){
            int rr=r+(k>=2?1:0),cc=c+(k==1||k==2?1:0);float[] p=point.at(rr,cc);
            b.vertex(p[0],p[1],p[2]).color(seed,Math.round(palette*255),Math.round(layer*255),255)
                    .uv((float)cc/cols,(float)rr/rows).endVertex();
        }
    }
    private interface Builder{void build(BufferBuilder b);}
    private static VertexBuffer mesh(Builder fn){
        var b=new BufferBuilder(1048576);b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR_TEX);fn.build(b);
        var out=new VertexBuffer(VertexBuffer.Usage.STATIC);out.bind();out.upload(b.end());VertexBuffer.unbind();return out;
    }
    private static float bez(float a,float b,float c,float d,float t){float q=1-t;return q*q*q*a+3*q*q*t*b+3*q*t*t*c+t*t*t*d;}
    private static float[] spine(int j,float x,float y,float s){return new float[]{bez(.12F,.65F,x*.62F,x,s),bez(1.28F,2+j*.07F,y+2-j*.19F,y+1.25F,s)};}
    private static void build(){
        wings=mesh(b->{
            float[][] tips={{5.8F,7.8F,1.02F},{8.1F,6,1.12F},{10.3F,4.4F,1.05F},{11.1F,2.65F,.96F},{10.2F,1,.87F},{8.7F,-.05F,.79F},{6.9F,-.6F,.63F}};
            for(int side:new int[]{-1,1})for(int j=0;j<7;j++)for(int layer=0;layer<2;layer++){
                int jj=j,ll=layer;float[] tip=tips[j];
                grid(b,4,28,j,0,layer,(r,c)->{
                    float s=c/28F,v=r/4F*2-1;var p=spine(jj,tip[0],tip[1],s);var a=spine(jj,tip[0],tip[1],Math.max(0,s-.002F));var n=spine(jj,tip[0],tip[1],Math.min(1,s+.002F));
                    float dx=n[0]-a[0],dy=n[1]-a[1],len=(float)Math.sqrt(dx*dx+dy*dy);if(len==0)len=1;
                    float width=(float)Math.pow(Math.max(0,Math.sin(s*Math.PI)),.78)*tip[2]*(ll==1?.13F:1.65F),offset=v*width;
                    return new float[]{side*(p[0]-dy/len*offset),p[1]+dx/len*offset,-.3F-(float)Math.sin(s*Math.PI)+s*s*.7F+ll*.025F};
                });
            }
        });
        flames=mesh(b->{
            for(int i=0;i<18;i++){
                double angle;float height,spread,width,palette;
                if(i<9){angle=i/9.0*Math.PI*2;height=(float)(9.3+Math.sin(i*2.1)*1.9);spread=(float)(2.5+Math.sin(i*1.8)*1.2);width=1.3F+(i%3)*.22F;palette=i%3==0?.95F:.12F;}
                else if(i<13){int j=i-9;angle=j/4.0*Math.PI*2+.35;height=(float)(10.2+Math.sin(j*2)*1.2);spread=.35F;width=.85F;palette=.9F;}
                else{int j=i-13;angle=j/5.0*Math.PI*2+.2;height=5.4F+j%3*.7F;spread=4+j%2*.7F;width=1.1F;palette=j%2==1?.9F:.08F;}
                sheet(b,i,angle,height,spread,width,palette,false);
            }
        });
        petals=mesh(b->{for(int i=0;i<24;i++){
            boolean inner=i>=14;int j=inner?i-14:i;
            sheet(b,i,j/(inner?10.0:14.0)*Math.PI*2+(inner?.18:0),0,
                    inner?5.3F+j%3*.4F:(float)(8.8+Math.sin(j*2.7)*1.3),inner?.82F:1.35F+j%3*.14F,
                    inner?(j%2==1?.75F:.1F):(j%3==0?.95F:.08F),true);
        }});
        rings=mesh(b->{for(int i=0;i<4;i++)grid(b,1,128,i,0,0,(r,c)->{
            double a=c/128.0*Math.PI*2;float radius=.92F+r*.08F;return new float[]{(float)Math.cos(a)*radius,0,(float)Math.sin(a)*radius};
        });});
        sphere=mesh(b->grid(b,24,40,0,0,0,(r,c)->{double phi=r/24.0*Math.PI,theta=c/40.0*Math.PI*2;return new float[]{(float)(Math.sin(phi)*Math.cos(theta)),(float)Math.cos(phi),(float)(Math.sin(phi)*Math.sin(theta))};}));
        star=mesh(b->grid(b,1,1,0,0,0,(r,c)->new float[]{c-.5F,.5F-r,0}));
    }
    private static void sheet(BufferBuilder b,int index,double angle,float height,float spread,float width,float palette,boolean petal){
        grid(b,40,8,index,palette,0,(r,c)->{
            float v=r/40F,x=c/8F*2-1,profile=(float)Math.pow(Math.max(0,Math.sin(Math.PI*v)),petal?.8:.63);
            float px,py,pz;
            if(petal){px=x*width*profile;py=.09F+(float)Math.sin(v*Math.PI)*(.22F+index%3*.07F)+(float)Math.pow(v,5)*(.45F+index%4*.12F)+x*x*profile*.18F;pz=v*spread;}
            else{px=x*(.08F+width*profile);py=v*height;pz=.16F+spread*(float)Math.pow(v,1.6)+x*x*profile*.13F;}
            return new float[]{(float)(px*Math.cos(angle)+pz*Math.sin(angle)),py,(float)(pz*Math.cos(angle)-px*Math.sin(angle))};
        });
    }
}
