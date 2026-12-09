package com.starfantasy.slashart.client.bear;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import java.io.IOException;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=StarFantasySlashArtMod.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class BearBladeClientEvents {
    @SubscribeEvent public static void shaders(RegisterShadersEvent e) throws IOException { BearBladeMaterials.register(e); }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(CSAEntityRegistry.BEAR_BLADE.get(),BearBladeRenderer::new); e.registerEntityRenderer(CSAEntityRegistry.CARVED_SWORD.get(),com.starfantasy.slashart.client.renderer.CarvedSwordRenderer::new); }
}
