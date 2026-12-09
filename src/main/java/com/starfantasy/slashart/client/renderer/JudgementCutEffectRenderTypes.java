package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public final class JudgementCutEffectRenderTypes extends RenderType {
    private static final Function<ResourceLocation, RenderType> PARTICLE = Util.memoize(location -> {
        TextureStateShard texture = new TextureStateShard(location, false, false);
        CompositeState state = CompositeState.builder()
                .setTextureState(texture)
                .setShaderState(RENDERTYPE_BEACON_BEAM_SHADER)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setOverlayState(OVERLAY)
                .setWriteMaskState(COLOR_WRITE)
                .setDepthTestState(LEQUAL_DEPTH_TEST)
                .createCompositeState(false);
        return create(StarFantasySlashArtMod.CONTENT_NAMESPACE + ":effect_particle",
                DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS,
                256, true, true, state);
    });

    private static final Function<ResourceLocation, RenderType> LIGHT_PARTICLE = Util.memoize(location -> {
        TextureStateShard texture = new TextureStateShard(location, false, false);
        CompositeState state = CompositeState.builder()
                .setTextureState(texture)
                .setShaderState(new ShaderStateShard(JudgementCutShaders::getLightBeaconBeam))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setOverlayState(OVERLAY)
                .setOutputState(PARTICLES_TARGET)
                .setWriteMaskState(COLOR_WRITE)
                .setDepthTestState(LEQUAL_DEPTH_TEST)
                .createCompositeState(false);
        return create(StarFantasySlashArtMod.CONTENT_NAMESPACE + ":effect_light_particle",
                DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS,
                256, true, true, state);
    });

    private static final Function<ResourceLocation, RenderType> TRANSLUCENT_TEXTURE = Util.memoize(location -> {
        TextureStateShard texture = new TextureStateShard(location, false, false);
        CompositeState state = CompositeState.builder()
                .setTextureState(texture)
                .setShaderState(POSITION_COLOR_TEX_LIGHTMAP_SHADER)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE)
                .setDepthTestState(LEQUAL_DEPTH_TEST)
                .createCompositeState(false);
        return create(StarFantasySlashArtMod.CONTENT_NAMESPACE + ":translucent_texture",
                DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS,
                256, true, true, state);
    });

    private JudgementCutEffectRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                                          boolean affectsCrumbling, boolean sortOnUpload,
                                          Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    public static RenderType particle(ResourceLocation location) {
        return PARTICLE.apply(location);
    }

    public static RenderType lightParticle(ResourceLocation location) {
        return LIGHT_PARTICLE.apply(location);
    }

    public static RenderType translucentTexture(ResourceLocation location) {
        return TRANSLUCENT_TEXTURE.apply(location);
    }
}
