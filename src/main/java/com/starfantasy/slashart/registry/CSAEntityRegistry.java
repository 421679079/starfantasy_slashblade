package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.entity.BlackHoleRiftEntity;
import com.starfantasy.slashart.entity.CurtainBlackHoleEntity;
import com.starfantasy.slashart.entity.ConfigurableJudgementCutEntity;
import com.starfantasy.slashart.entity.CrossDriveEntity;
import com.starfantasy.slashart.entity.SlashDriveEntity;
import com.starfantasy.slashart.entity.ExplosionSwordEntity;
import com.starfantasy.slashart.entity.LightningSlashEntity;
import com.starfantasy.slashart.entity.FireBladeMarkEntity;
import com.starfantasy.slashart.entity.FinalCurtainRiftEntity;
import com.starfantasy.slashart.entity.SomanySwordEntity;
import com.starfantasy.slashart.entity.StarArrowEntity;
import com.starfantasy.slashart.entity.DayBreakArrowEntity;
import com.starfantasy.slashart.entity.DayBreakWaveEntity;
import com.starfantasy.slashart.entity.HeavenfallEffectEntity;
import com.starfantasy.slashart.entity.HeavenfallExostriderEntity;
import com.starfantasy.slashart.entity.StarBurstRibbonEntity;
import com.starfantasy.slashart.entity.SakuraCageEntity;
import com.starfantasy.slashart.entity.CinematicSlashEntity;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = StarFantasySlashArtMod.MODID)
public final class CSAEntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"star_fantasy");
    public static final RegistryObject<EntityType<com.starfantasy.slashart.entity.CarvePlungeEffectEntity>> CARVE_PLUNGE = ENTITIES.register("carve_plunge_effect",()->
            EntityType.Builder.<com.starfantasy.slashart.entity.CarvePlungeEffectEntity>of(com.starfantasy.slashart.entity.CarvePlungeEffectEntity::new,MobCategory.MISC)
                    .noSave().sized(.4F,.4F).clientTrackingRange(128).updateInterval(20).build("star_fantasy:carve_plunge_effect"));
    public static final RegistryObject<EntityType<com.starfantasy.slashart.entity.BearSpinEffectEntity>> BEAR_SPIN = ENTITIES.register("bear_spin_effect",()->
            EntityType.Builder.<com.starfantasy.slashart.entity.BearSpinEffectEntity>of(com.starfantasy.slashart.entity.BearSpinEffectEntity::new,MobCategory.MISC)
                    .noSave().sized(.4F,.4F).clientTrackingRange(128).updateInterval(20).build("star_fantasy:bear_spin_effect"));
    public static final RegistryObject<EntityType<com.starfantasy.slashart.entity.XDriveExSuperEntity>> X_DRIVE_EX_SUPER_EFFECT = ENTITIES.register("x_drive_ex_super",
            () -> EntityType.Builder.<com.starfantasy.slashart.entity.XDriveExSuperEntity>of(com.starfantasy.slashart.entity.XDriveExSuperEntity::new, MobCategory.MISC)
                    .noSave().sized(1,1).clientTrackingRange(128).updateInterval(20).build("star_fantasy:x_drive_ex_super"));
    public static final RegistryObject<EntityType<CinematicSlashEntity>> CINEMATIC_SLASH = ENTITIES.register("cinematic_slash",
            () -> EntityType.Builder.<CinematicSlashEntity>of(CinematicSlashEntity::new, MobCategory.MISC).noSave().sized(1, 1)
                    .clientTrackingRange(128).updateInterval(20).build("star_fantasy:cinematic_slash"));
    public static final RegistryObject<EntityType<HeavenfallExostriderEntity>> HEAVENFALL_EXOSTRIDER = ENTITIES.register("heavenfall_exostrider",
            () -> EntityType.Builder.<HeavenfallExostriderEntity>of(HeavenfallExostriderEntity::new, MobCategory.MISC).noSave().sized(.4F, .4F)
                    .clientTrackingRange(128).updateInterval(20).build("star_fantasy:heavenfall_exostrider"));
    public static final RegistryObject<EntityType<DayBreakWaveEntity>> DAY_BREAK_WAVE = ENTITIES.register("day_break_wave",
            () -> EntityType.Builder.<DayBreakWaveEntity>of(DayBreakWaveEntity::new, MobCategory.MISC).noSave().sized(.4F, .4F)
                    .clientTrackingRange(128).updateInterval(20).build(StarFantasySlashArtMod.id("day_break_wave").toString()));
    public static final RegistryObject<EntityType<HeavenfallEffectEntity>> HEAVENFALL_EFFECT = ENTITIES.register("heavenfall_effect",
            () -> EntityType.Builder.<HeavenfallEffectEntity>of(HeavenfallEffectEntity::new, MobCategory.MISC).noSave().sized(.4F, .4F)
                    .clientTrackingRange(128).updateInterval(20).build(StarFantasySlashArtMod.id("heavenfall_effect").toString()));
    public static final RegistryObject<EntityType<DayBreakArrowEntity>> DAY_BREAK_ARROW = ENTITIES.register("day_break_arrow",
            () -> EntityType.Builder.<DayBreakArrowEntity>of(DayBreakArrowEntity::new, MobCategory.MISC).noSave().sized(.4F, .4F)
                    .clientTrackingRange(128).updateInterval(20).setCustomClientFactory(DayBreakArrowEntity::new)
                    .build(StarFantasySlashArtMod.id("day_break_arrow").toString()));
    public static final RegistryObject<EntityType<SakuraCageEntity>> SAKURA_CAGE = ENTITIES.register("sakura_cage",
            () -> EntityType.Builder.<SakuraCageEntity>of(SakuraCageEntity::new, MobCategory.MISC).noSave().sized(1, 1)
                    .clientTrackingRange(128).updateInterval(20).setCustomClientFactory(SakuraCageEntity::new)
                    .build(StarFantasySlashArtMod.id("sakura_cage").toString()));
    public static final RegistryObject<EntityType<SlashDriveEntity>> SLASH_DRIVE = ENTITIES.register("slash_drive", () ->
            EntityType.Builder.<SlashDriveEntity>of(SlashDriveEntity::new, MobCategory.MISC).sized(3.0f, 3.0f)
                    .setTrackingRange(4).setUpdateInterval(20).setCustomClientFactory(SlashDriveEntity::new)
                    .build(StarFantasySlashArtMod.id("slash_drive").toString()));
    public static final RegistryObject<EntityType<CrossDriveEntity>> CROSS_DRIVE = ENTITIES.register("cross_drive", () -> EntityType.Builder.<CrossDriveEntity>of(CrossDriveEntity::new, MobCategory.MISC).sized(3.0f, 3.0f).setTrackingRange(64).setUpdateInterval(1).setCustomClientFactory(CrossDriveEntity::new).build(StarFantasySlashArtMod.id("cross_drive").toString()));
    public static final RegistryObject<EntityType<LightningSlashEntity>> LIGHTNING_SLASH = ENTITIES.register("lightning_slash", () -> EntityType.Builder.<LightningSlashEntity>of(LightningSlashEntity::new, MobCategory.MISC).sized(2.0f, 2.0f).setTrackingRange(32).setUpdateInterval(1).setCustomClientFactory(LightningSlashEntity::createInstance).build(StarFantasySlashArtMod.id("lightning_slash").toString()));
    public static final RegistryObject<EntityType<SomanySwordEntity>> SOMANY_SWORD = ENTITIES.register("somany_sword", () -> EntityType.Builder.<SomanySwordEntity>of(SomanySwordEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).setTrackingRange(4).setUpdateInterval(20).setCustomClientFactory(SomanySwordEntity::createInstance).build(StarFantasySlashArtMod.id("somany_sword").toString()));
    public static final RegistryObject<EntityType<ExplosionSwordEntity>> EXPLOSION_SWORD = ENTITIES.register("explosion_sword", () -> EntityType.Builder.<ExplosionSwordEntity>of(ExplosionSwordEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).setTrackingRange(32).setUpdateInterval(1).setCustomClientFactory(ExplosionSwordEntity::createInstance).build(StarFantasySlashArtMod.id("explosion_sword").toString()));
    public static final RegistryObject<EntityType<FireBladeMarkEntity>> FIRE_BLADE_MARK = ENTITIES.register("fire_blade_mark", () -> EntityType.Builder.<FireBladeMarkEntity>of(FireBladeMarkEntity::new, MobCategory.MISC).sized(0.1f, 0.1f).setTrackingRange(64).setUpdateInterval(5).setCustomClientFactory(FireBladeMarkEntity::createInstance).build(StarFantasySlashArtMod.id("fire_blade_mark").toString()));
    public static final RegistryObject<EntityType<StarBurstRibbonEntity>> STAR_BURST_RIBBON = ENTITIES.register("star_burst_ribbon", () -> EntityType.Builder.<StarBurstRibbonEntity>of(StarBurstRibbonEntity::new, MobCategory.MISC).noSave().sized(1,1).clientTrackingRange(96).updateInterval(20).setCustomClientFactory(StarBurstRibbonEntity::new).build(StarFantasySlashArtMod.id("star_burst_ribbon").toString()));
    public static final RegistryObject<EntityType<StarArrowEntity>> STAR_ARROW = ENTITIES.register("star_arrow", () -> EntityType.Builder.<StarArrowEntity>of(StarArrowEntity::new, MobCategory.MISC).noSave().sized(0.4f, 0.4f).setTrackingRange(128).setUpdateInterval(20).setCustomClientFactory(StarArrowEntity::createInstance).build(StarFantasySlashArtMod.id("star_arrow").toString()));
    public static final RegistryObject<EntityType<ConfigurableJudgementCutEntity>> CONFIGURABLE_JUDGEMENT_CUT = ENTITIES.register("configurable_judgement_cut", () -> EntityType.Builder.<ConfigurableJudgementCutEntity>of(ConfigurableJudgementCutEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).setTrackingRange(64).setUpdateInterval(1).setCustomClientFactory(ConfigurableJudgementCutEntity::createInstance).build(StarFantasySlashArtMod.id("configurable_judgement_cut").toString()));
    public static final RegistryObject<EntityType<BlackHoleRiftEntity>> BLACK_HOLE_RIFT = ENTITIES.register("black_hole_rift", () -> EntityType.Builder.<BlackHoleRiftEntity>of(BlackHoleRiftEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).setTrackingRange(128).setUpdateInterval(1).setCustomClientFactory(BlackHoleRiftEntity::createInstance).build(StarFantasySlashArtMod.id("black_hole_rift").toString()));
    public static final RegistryObject<EntityType<CurtainBlackHoleEntity>> CURTAIN_BLACK_HOLE = ENTITIES.register(
            "curtain_black_hole", () -> EntityType.Builder.of(CurtainBlackHoleEntity::new, MobCategory.MISC)
                    .noSave().sized(1, 1).clientTrackingRange(12).updateInterval(20)
                    .build(StarFantasySlashArtMod.id("curtain_black_hole").toString()));
    public static final RegistryObject<EntityType<FinalCurtainRiftEntity>> FINAL_CURTAIN_RIFT = ENTITIES.register(
            "final_curtain_rift",
            () -> EntityType.Builder.<FinalCurtainRiftEntity>of(FinalCurtainRiftEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .setTrackingRange(128)
                    .setUpdateInterval(1)
                    .setCustomClientFactory(FinalCurtainRiftEntity::createInstance)
                    .build(StarFantasySlashArtMod.id("final_curtain_rift").toString()));

    public static final RegistryObject<EntityType<com.starfantasy.slashart.entity.CarvedSwordEntity>> CARVED_SWORD = ENTITIES.register("carved_sword", () -> EntityType.Builder.<com.starfantasy.slashart.entity.CarvedSwordEntity>of(com.starfantasy.slashart.entity.CarvedSwordEntity::new,MobCategory.MISC).noSave().sized(.4F,.4F).clientTrackingRange(128).updateInterval(5).build("star_fantasy:carved_sword"));

    public static final RegistryObject<EntityType<com.starfantasy.slashart.entity.bear.BearBladeEntity>> BEAR_BLADE = ENTITIES.register("bear_blade", () -> EntityType.Builder.<com.starfantasy.slashart.entity.bear.BearBladeEntity>of(com.starfantasy.slashart.entity.bear.BearBladeEntity::new,MobCategory.MISC).noSave().sized(.4F,.4F).clientTrackingRange(128).updateInterval(5).build("star_fantasy:bear_blade"));

    public static final RegistryObject<EntityType<com.starfantasy.slashart.entity.BanquetHandEntity>> BANQUET_HAND = ENTITIES.register("banquet_hand",
            () -> EntityType.Builder.<com.starfantasy.slashart.entity.BanquetHandEntity>of(com.starfantasy.slashart.entity.BanquetHandEntity::new, MobCategory.MISC)
                    .noSave().sized(.5F,.5F).clientTrackingRange(128).updateInterval(1).build("star_fantasy:banquet_hand"));

    @SubscribeEvent
    public static void ignoreRetiredVisual(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, StarFantasySlashArtMod.CONTENT_NAMESPACE)) {
            if (mapping.getKey().getPath().equals("judgement_cut_visual")) mapping.ignore();
        }
    }

    private CSAEntityRegistry() {
    }
}
