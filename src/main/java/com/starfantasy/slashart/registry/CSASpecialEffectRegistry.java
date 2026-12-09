package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.config.SpecialEffectConfig;
import com.starfantasy.slashart.config.DayBreakConfig;
import com.starfantasy.slashart.config.CarveMyFormsConfig;
import com.starfantasy.slashart.specialeffects.ConfiguredSpecialEffect;
import com.starfantasy.slashart.util.ShimmeringText;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CSASpecialEffectRegistry {
    public static final DeferredRegister<SpecialEffect> SPECIAL_EFFECTS = DeferredRegister.create((ResourceKey)SpecialEffect.REGISTRY_KEY, (String)"star_fantasy");
    public static final RegistryObject<SpecialEffect> DAY_BREAK = SPECIAL_EFFECTS.register("day_break", () -> new ConfiguredSpecialEffect(() -> DayBreakConfig.REQUIRED_LEVEL.get()));
    public static final RegistryObject<SpecialEffect> DOUBLE_SLASH = SPECIAL_EFFECTS.register("double_slash", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.doubleSlash().requiredLevel()));
    public static final RegistryObject<SpecialEffect> DOUBLE_SLASH_EX = SPECIAL_EFFECTS.register("double_slash_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.doubleSlashEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> SLASH_DRIVE_EX = SPECIAL_EFFECTS.register("slash_drive_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.slashDriveEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> WITHER_DRIVE = SPECIAL_EFFECTS.register("wither_drive", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.witherDrive().requiredLevel()));
    public static final RegistryObject<SpecialEffect> WITHER_DRIVE_EX = SPECIAL_EFFECTS.register("wither_drive_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.witherDriveEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> BLADE_DRIVE = SPECIAL_EFFECTS.register("blade_drive", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.bladeDrive().requiredLevel()));
    public static final RegistryObject<SpecialEffect> BLADE_DRIVE_EX = SPECIAL_EFFECTS.register("blade_drive_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.bladeDriveEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> PERCENT_HP_DAMAGE = SPECIAL_EFFECTS.register("percent_hp_damage", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.percentHpDamage().requiredLevel()));
    public static final RegistryObject<SpecialEffect> PERCENT_HP_DAMAGE_EX = SPECIAL_EFFECTS.register("percent_hp_damage_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.percentHpDamageEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> EXPLOSION_SWORD = SPECIAL_EFFECTS.register("explosion_sword", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.explosionSword().requiredLevel()));
    public static final RegistryObject<SpecialEffect> EXPLOSION_SWORD_EX = SPECIAL_EFFECTS.register("explosion_sword_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.explosionSwordEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> FIRE_BLADE = SPECIAL_EFFECTS.register("fire_blade", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.fireBlade().requiredLevel()));
    public static final RegistryObject<SpecialEffect> FIRE_BLADE_EX = SPECIAL_EFFECTS.register("fire_blade_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.fireBladeEx().requiredLevel()));
    public static final RegistryObject<SpecialEffect> BANQUET = SPECIAL_EFFECTS.register("banquet", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.BANQUET_REQUIRED_LEVEL.get()));
    public static final RegistryObject<SpecialEffect> WE_WHO_QUESTION = SPECIAL_EFFECTS.register("we_who_question",
            () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.weWhoQuestion().requiredLevel(),
                    name -> ShimmeringText.gradient(name, 0xFFFF91CC, 0xFF78A8FF, 0xFFFFFFFF)));
    public static final RegistryObject<SpecialEffect> BANQUET_EX = SPECIAL_EFFECTS.register("banquet_ex",
            () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.BANQUET_EX_REQUIRED_LEVEL.get(),
                    ShimmeringText::banquet));
    public static final RegistryObject<SpecialEffect> SOMANY_SWORD = SPECIAL_EFFECTS.register("somany_sword", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.somanySword().requiredLevel()));
    public static final RegistryObject<SpecialEffect> SOMANY_SWORD_EX = SPECIAL_EFFECTS.register("somany_sword_ex", () -> new ConfiguredSpecialEffect(() -> SpecialEffectConfig.somanySwordEx().requiredLevel()));

    public static final RegistryObject<SpecialEffect> CARVE_MY_FORMS = SPECIAL_EFFECTS.register("carve_my_forms", () -> new ConfiguredSpecialEffect(() -> CarveMyFormsConfig.REQUIRED_LEVEL.get()));

    public static final RegistryObject<SpecialEffect> LIGHT_WINGS = SPECIAL_EFFECTS.register("light_wings", () -> new ConfiguredSpecialEffect(() -> DayBreakConfig.LIGHT_WINGS_REQUIRED_LEVEL.get()));

    private CSASpecialEffectRegistry() {
    }
}
