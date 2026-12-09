package com.starfantasy.slashart.client;

import com.starfantasy.library.vfx.client.blackhole.BlackHoleRenderer;
import com.starfantasy.slashart.client.CSAKeyMappings;
import com.starfantasy.slashart.client.renderer.SharedSlashEffectRenderer;
import com.starfantasy.slashart.client.renderer.SlashDriveRenderer;
import mods.flammpfeil.slashblade.SlashBlade;
import com.starfantasy.slashart.client.particle.SwordExplosionParticle;
import com.starfantasy.slashart.client.particle.QuestionBurstParticle;
import com.starfantasy.slashart.client.particle.YellowRingParticle;
import com.starfantasy.slashart.client.renderer.BlackHoleRiftRenderer;
import com.starfantasy.slashart.client.renderer.ConfigurableJudgementCutRenderer;
import com.starfantasy.slashart.client.renderer.CrossDriveRenderer;
import com.starfantasy.slashart.client.renderer.FireBladeMarkRenderer;
import com.starfantasy.slashart.client.renderer.FinalCurtainRiftRenderer;
import com.starfantasy.slashart.client.renderer.LightningSlashRenderer;
import com.starfantasy.slashart.client.renderer.ScaledSomanySwordRenderer;
import com.starfantasy.slashart.client.renderer.StarArrowRenderer;
import com.starfantasy.slashart.client.renderer.DayBreakArrowRenderer;
import com.starfantasy.slashart.client.renderer.HeavenfallEffectRenderer;
import com.starfantasy.slashart.client.renderer.HeavenfallExostriderRenderer;
import com.starfantasy.slashart.client.renderer.StarBurstRibbonRenderer;
import com.starfantasy.slashart.client.renderer.SakuraCageRenderer;
import com.starfantasy.slashart.client.renderer.ScaledSummonedSwordRenderer;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAParticleRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public final class ClientInit {
    private ClientInit() {
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CSAEntityRegistry.BANQUET_HAND.get(), com.starfantasy.slashart.client.renderer.BanquetHandRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.BEAR_SPIN.get(),com.starfantasy.slashart.client.renderer.BearSpinEffectRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.CARVE_PLUNGE.get(),com.starfantasy.slashart.client.renderer.CarvePlungeEffectRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.X_DRIVE_EX_SUPER_EFFECT.get(), com.starfantasy.slashart.client.renderer.XDriveExSuperRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.CINEMATIC_SLASH.get(), com.starfantasy.slashart.client.renderer.CinematicSlashRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.HEAVENFALL_EXOSTRIDER.get(), HeavenfallExostriderRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.HEAVENFALL_EFFECT.get(), HeavenfallEffectRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.DAY_BREAK_ARROW.get(), DayBreakArrowRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.DAY_BREAK_WAVE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.SAKURA_CAGE.get(), SakuraCageRenderer::new);
        event.registerEntityRenderer(SlashBlade.RegistryEvents.SlashEffect, SharedSlashEffectRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.SLASH_DRIVE.get(), SlashDriveRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.CROSS_DRIVE.get(), CrossDriveRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.LIGHTNING_SLASH.get(), LightningSlashRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.STAR_BURST_RIBBON.get(), StarBurstRibbonRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.STAR_ARROW.get(), StarArrowRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.SOMANY_SWORD.get(), ScaledSomanySwordRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.EXPLOSION_SWORD.get(), ScaledSummonedSwordRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.FIRE_BLADE_MARK.get(), FireBladeMarkRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.CONFIGURABLE_JUDGEMENT_CUT.get(), ConfigurableJudgementCutRenderer::new);
        event.registerEntityRenderer((EntityType)CSAEntityRegistry.BLACK_HOLE_RIFT.get(), BlackHoleRiftRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.CURTAIN_BLACK_HOLE.get(), BlackHoleRenderer::new);
        event.registerEntityRenderer(CSAEntityRegistry.FINAL_CURTAIN_RIFT.get(), FinalCurtainRiftRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(CSAKeyMappings.KEY_SWITCH_BLADE);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(CSAParticleRegistry.SWORD_EXPLOSION.get(), SwordExplosionParticle.Provider::new);
        event.registerSpriteSet(CSAParticleRegistry.YELLOW_RING.get(), YellowRingParticle.Provider::new);
        event.registerSpriteSet(CSAParticleRegistry.QUESTION_BURST.get(), QuestionBurstParticle.Provider::new);
    }
}
