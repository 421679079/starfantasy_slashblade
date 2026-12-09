package com.starfantasy.slashart;

import com.mojang.logging.LogUtils;
import com.starfantasy.slashart.config.ClientConfig;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.registry.CSACreativeTabRegistry;
import com.starfantasy.slashart.registry.CSAAttributeRegistry;
import com.starfantasy.slashart.registry.CSAEntityRegistry;
import com.starfantasy.slashart.registry.CSAMobEffectRegistry;
import com.starfantasy.slashart.registry.CSAParticleRegistry;
import com.starfantasy.slashart.registry.CSASlashArtRegistry;
import com.starfantasy.slashart.registry.CSASoundRegistry;
import com.starfantasy.slashart.registry.CSASpecialEffectRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(value="starfantasy_slashblade")
public final class StarFantasySlashArtMod {
    public static final String MODID = "starfantasy_slashblade";
    public static final String CONTENT_NAMESPACE = "star_fantasy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public StarFantasySlashArtMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CSANetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, com.starfantasy.slashart.config.BladeSwitchConfig.SPEC, com.starfantasy.slashart.config.BladeSwitchConfig.PATH);
        com.starfantasy.slashart.config.BladeConfigMigration.migrate(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get());
        com.starfantasy.slashart.config.BladeConfigLayout.register();
        CSACreativeTabRegistry.TABS.register(modBus);
        CSAAttributeRegistry.ATTRIBUTES.register(modBus);
        CSAEntityRegistry.ENTITIES.register(modBus);
        CSAParticleRegistry.PARTICLES.register(modBus);
        CSAComboRegistry.COMBO_STATES.register(modBus);
        CSAMobEffectRegistry.MOB_EFFECTS.register(modBus);
        CSASlashArtRegistry.SLASH_ARTS.register(modBus);
        CSASpecialEffectRegistry.SPECIAL_EFFECTS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, ClientConfig.PATH);
        CSASoundRegistry.SOUNDS.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(CONTENT_NAMESPACE, path);
    }
}
