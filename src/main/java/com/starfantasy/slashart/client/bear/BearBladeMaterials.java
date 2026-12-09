package com.starfantasy.slashart.client.bear;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;

public final class BearBladeMaterials extends RenderType {
    static ShaderInstance ribbon, sweep, effect, solid;
    private static final Map<String,RenderType> TYPES = new HashMap<>();
    private static final TransparencyStateShard ADD = new TransparencyStateShard("blade_add", () -> {
        RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,GlStateManager.DestFactor.ONE);
    }, () -> {RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private static final TransparencyStateShard PREMULT_ADD = new TransparencyStateShard("blade_premult_add", () -> {
        RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE);
    }, () -> {RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private static final TransparencyStateShard FLAME = new TransparencyStateShard("blade_flame", () -> {
        RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private BearBladeMaterials(String n, VertexFormat f, VertexFormat.Mode m,int s,boolean c,boolean sort,Runnable setup,Runnable clear) { super(n,f,m,s,c,sort,setup,clear); }
    static void register(RegisterShadersEvent event) throws IOException {
        BearBladePetals.close();
        event.registerShader(new ShaderInstance(event.getResourceProvider(), StarFantasySlashArtMod.id("bear_their_names/ribbon"), DefaultVertexFormat.POSITION_TEX_COLOR), s -> ribbon=s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), StarFantasySlashArtMod.id("bear_their_names/sweep"), DefaultVertexFormat.POSITION_TEX_COLOR), s -> sweep=s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), StarFantasySlashArtMod.id("bear_their_names/effect"), DefaultVertexFormat.POSITION_TEX_COLOR), s -> effect=s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), StarFantasySlashArtMod.id("bear_their_names/solid"), DefaultVertexFormat.POSITION_TEX_COLOR), s -> solid=s);
    }
    static ResourceLocation texture(String name) {
        if(name.equals("thunder_shockwave_ring")) return new ResourceLocation("star_fantasy_library","textures/particle/slam/thunder_shockwave_ring.png");
        if(name.equals("dive_shockwave")) return StarFantasySlashArtMod.id("textures/entity/void_worm/dive_shockwave.png");
        if(name.equals("star")) return new ResourceLocation("star_fantasy_library", "textures/cil_particle/star.png");
        if(name.equals("light_blade_connected_flow_v1")) return StarFantasySlashArtMod.id("textures/effect/bear_their_names/connected_flow.png");
        return StarFantasySlashArtMod.id("textures/effect/"+name+".png");
    }
    static RenderType type(String shader, String tex) {
        return TYPES.computeIfAbsent(shader+"/"+tex, key -> create(StarFantasySlashArtMod.MODID+":"+key,DefaultVertexFormat.POSITION_TEX_COLOR,VertexFormat.Mode.QUADS,65536,false,false,
            CompositeState.builder().setShaderState(new ShaderStateShard(() -> shader(shader)))
                .setTextureState(new TextureStateShard(texture(tex),true,false))
                .setTransparencyState((shader.equals("ribbon")||shader.equals("solid"))?FLAME:shader.equals("sweep")?PREMULT_ADD:ADD)
                .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).setDepthTestState(LEQUAL_DEPTH_TEST).createCompositeState(false)));
    }
    static ShaderInstance shader(String name) { return switch(name) { case "ribbon" -> ribbon; case "sweep" -> sweep; case "solid" -> solid; default -> effect; }; }
}
