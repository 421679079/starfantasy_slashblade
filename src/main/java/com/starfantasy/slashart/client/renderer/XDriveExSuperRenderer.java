package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starfantasy.library.vfx.client.blade.SlashRibbonMeshRenderer;
import com.starfantasy.library.vfx.client.blade.SwordEffectRenderTypes;
import com.starfantasy.slashart.art.XDriveExSuperArt;
import com.starfantasy.slashart.entity.HeavenfallEffectEntity;
import com.starfantasy.slashart.entity.XDriveExSuperEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class XDriveExSuperRenderer extends EntityRenderer<XDriveExSuperEntity> {
    private final SlashRibbonMeshRenderer slash=new SlashRibbonMeshRenderer();
    public XDriveExSuperRenderer(EntityRendererProvider.Context context){super(context);}
    private static float clamp(double p){return Mth.clamp((float)p,0,1);}
    private static float smooth(double p){float v=clamp(p);return v*v*(3-2*v);}
    private static float out(double p){return 1-(float)Math.pow(1-clamp(p),3);}
    @Override public void render(XDriveExSuperEntity entity,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light){
        if(com.starfantasy.library.vfx.client.StarFantasyShaderCompat.isRenderingShaderShadowPass())return;
        if(com.starfantasy.library.vfx.client.StarFantasyDeferredWorldRenderer.shouldDefer()){
            com.starfantasy.library.vfx.client.StarFantasyDeferredWorldRenderer.defer(poses,(restored,deferred)->render(entity,yaw,partial,restored,deferred,light));return;
        }
        double age=entity.age(partial),cuts=(age-XDriveExSuperArt.WINDUP)/20;
        int color=entity.color();
        if(age>=0&&age<XDriveExSuperArt.WINDUP){
            poses.pushPose();poses.mulPose(Axis.YP.rotationDegrees(-entity.castYaw()));poses.translate(0,-.5,0);
            float t=(float)(age/20*1.15),alpha=smooth(t/.13)*(1-smooth((t-.76)/.39));
            XDriveExSuperMesh.draw(0,poses.last().pose(),t,alpha,color);poses.popPose();
        }
        Vec3 delta=entity.endpoint().subtract(entity.position());
        poses.pushPose();poses.translate(delta.x,delta.y,delta.z);
        if(cuts>=0&&cuts<XDriveExSuperArt.CUT_DURATION/20.0){
            poses.pushPose();poses.translate(0,XDriveExSuperArt.CUT_HEIGHT,0);
            for(int i=0;i<XDriveExSuperArt.CUT_COUNT;i++){
                var cut=HeavenfallEffectEntity.CUTS.get(i%12);
                float progress=(float)((cuts*20-XDriveExSuperArt.cutBirth(i))/5);
                if(progress<0||progress>=1)continue;
                poses.pushPose();poses.scale((float)XDriveExSuperArt.CUT_SCALE,(float)XDriveExSuperArt.CUT_SCALE,(float)XDriveExSuperArt.CUT_SCALE);
                BladeVisualTransforms.slash(poses.last().pose(),cut.yaw(),cut.pitch(),cut.roll(),0,progress,1);
                slash.render(buffers.getBuffer(SwordEffectRenderTypes.slashRibbon(SlashRibbonMeshRenderer.TEXTURE)),poses.last().pose(),color,
                        entity.distanceToSqr(entityRenderDispatcher.camera.getPosition())<1024,progress);poses.popPose();
            }
            float starAge=(float)cuts*20,scale=3*clamp(Math.min(starAge,XDriveExSuperArt.CUT_DURATION-starAge)/5)*2.7F*.65F*1.5F*1.5F;
            poses.pushPose();poses.mulPose(entityRenderDispatcher.cameraOrientation());poses.mulPose(Axis.ZP.rotationDegrees(starAge*9-1));poses.scale(scale,scale,scale);
            XDriveExSuperMesh.draw(6,poses.last().pose(),(float)cuts,1,color);poses.popPose();poses.popPose();
        }
        double b=entity.burstAge(partial)/20;
        if(entity.burstAge(partial)>=0){
            float scale=entity.radius()/10.5F;poses.scale(scale,scale,scale);
            float flash=b<.32? (float)Math.exp(-b*13):0;
            if(flash>.001){float size=(.22F+out(b/.11)*2.25F)*(1-smooth((b-.08)/.34));
                poses.pushPose();poses.translate(0,1.3,0);poses.scale(size,size,size);XDriveExSuperMesh.draw(4,poses.last().pose(),(float)b,flash,color);poses.popPose();}
            float shellAlpha=(1-smooth((b-.1)/.52))*.7F;
            if(shellAlpha>.001){float p=out(b/.42);poses.pushPose();poses.translate(0,1.2,0);poses.scale(6.5F*p,4.9F*p,6.5F*p);XDriveExSuperMesh.draw(3,poses.last().pose(),(float)b,shellAlpha,color);poses.popPose();}
            if(b<.91)XDriveExSuperMesh.draw(5,poses.last().pose(),(float)b,1,color);
            float growth=out((b-.035)/.32),fade=1-smooth((b-.65)/1.05);
            float flameAlpha=b>.035?growth*fade*(.38F+.18F*(float)Math.exp(-Math.max(0,b)*7)):0;
            XDriveExSuperMesh.draw(1,poses.last().pose(),(float)b,flameAlpha,color);
            float flowerAlpha=b>.01?out((b-.01)/.16)*(1-smooth((b-.55)/1.15))*.8F:0;
            XDriveExSuperMesh.draw(2,poses.last().pose(),(float)b,flowerAlpha,color);
        }
        poses.popPose();
    }
    @Override public ResourceLocation getTextureLocation(XDriveExSuperEntity entity){return SlashRibbonMeshRenderer.TEXTURE;}
}
