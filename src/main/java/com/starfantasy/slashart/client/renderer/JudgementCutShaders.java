package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.starfantasy.slashart.StarFantasySlashArtMod;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = StarFantasySlashArtMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class JudgementCutShaders {
    private static ShaderInstance lightBeaconBeam;

    private JudgementCutShaders() {
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(
                        event.getResourceProvider(),
                        StarFantasySlashArtMod.id("rendertype_light_beacon_beam"),
                        DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP
                ),
                shader -> lightBeaconBeam = shader);
    }

    public static ShaderInstance getLightBeaconBeam() {
        return lightBeaconBeam != null ? lightBeaconBeam : GameRenderer.getRendertypeBeaconBeamShader();
    }
}
