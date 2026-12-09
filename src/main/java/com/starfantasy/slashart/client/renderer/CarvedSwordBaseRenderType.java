package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

final class CarvedSwordBaseRenderType extends RenderType {
    static final RenderType BASE=create("starfantasy_slashblade:carved_sword_base",
        DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,VertexFormat.Mode.QUADS,256,false,true,
        CompositeState.builder().setShaderState(RENDERTYPE_BEACON_BEAM_SHADER)
            .setTextureState(new TextureStateShard(CarvedSwordAura.OCEAN_BASE,true,false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
            .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    static final RenderType PARTICLES=create("starfantasy_slashblade:carved_sword_recall_particles",
        DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,VertexFormat.Mode.QUADS,256,false,true,
        CompositeState.builder().setShaderState(RENDERTYPE_BEACON_BEAM_SHADER)
            .setTextureState(new TextureStateShard(new net.minecraft.resources.ResourceLocation("star_fantasy","textures/effect/orbital_soft_glow.png"),true,false))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
            .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private CarvedSwordBaseRenderType(String name,VertexFormat format,VertexFormat.Mode mode,int size,
            boolean crumbling,boolean sort,Runnable setup,Runnable clear){
        super(name,format,mode,size,crumbling,sort,setup,clear);
    }
}
