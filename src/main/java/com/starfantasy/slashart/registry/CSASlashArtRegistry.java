package com.starfantasy.slashart.registry;

import com.starfantasy.slashart.art.BubblesAndBaitsArt;
import com.starfantasy.slashart.art.FinalArt;
import com.starfantasy.slashart.art.CircleSlashArt;
import com.starfantasy.slashart.art.HeavenfallArt;
import com.starfantasy.slashart.art.CrossDriveArt;
import com.starfantasy.slashart.art.DimensionalSlashArt;
import com.starfantasy.slashart.art.JudgementCutArt;
import com.starfantasy.slashart.art.SakuraEndArt;
import com.starfantasy.slashart.art.SectorSlashDriveArt;
import com.starfantasy.slashart.art.SectorSlashDriveFinalArt;
import com.starfantasy.slashart.art.SwordAttackArt;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CSASlashArtRegistry {
    public static final DeferredRegister<SlashArts> SLASH_ARTS = DeferredRegister.create((ResourceKey)SlashArts.REGISTRY_KEY, (String)"star_fantasy");
    public static final RegistryObject<SlashArts> HEAVENFALL = SLASH_ARTS.register("heavenfall",
            () -> new SlashArts(HeavenfallArt::activate).setComboStateJust(HeavenfallArt::activate).setComboStateSuper(HeavenfallArt::activate));
    public static final RegistryObject<SlashArts> X_DRIVE = SLASH_ARTS.register("x_drive", () -> new SlashArts(entity -> CSAComboRegistry.X_DRIVE.getId()));
    public static final RegistryObject<SlashArts> X_DRIVE_FINAL = SLASH_ARTS.register("x_drive_final", () -> new SlashArts(CrossDriveArt::activateFinal).setComboStateJust(CrossDriveArt::activateFinal).setComboStateSuper(CrossDriveArt::activateFinal));
    public static final RegistryObject<SlashArts> X_DRIVE_EX = SLASH_ARTS.register("x_drive_ex", () -> new SlashArts(CrossDriveArt::activateEx)
            .setComboStateJust(CrossDriveArt::activateEx).setComboStateSuper(CrossDriveArt::activateEx));
    public static final RegistryObject<SlashArts> ONE_DRIVE = SLASH_ARTS.register("one_drive", () -> new SlashArts(entity -> CSAComboRegistry.ONE_DRIVE.getId()));
    public static final RegistryObject<SlashArts> SECTOR_SLASH_DRIVE = SLASH_ARTS.register("sector_slash_drive", () -> new SlashArts(SectorSlashDriveArt::activate));
    public static final RegistryObject<SlashArts> SECTOR_SLASH_DRIVE_EX = SLASH_ARTS.register("sector_slash_drive_ex", () -> new SlashArts(SectorSlashDriveArt::activateEx));
    public static final RegistryObject<SlashArts> SECTOR_SLASH_DRIVE_FINAL = SLASH_ARTS.register("sector_slash_drive_final", () -> new SlashArts(SectorSlashDriveFinalArt::activate));
    public static final RegistryObject<SlashArts> JUDGEMENT_CUT = SLASH_ARTS.register("judgement_cut", () -> new SlashArts(JudgementCutArt::activate).setComboStateJust(JudgementCutArt::activateJust).setComboStateSuper(JudgementCutArt::activate));
    public static final RegistryObject<SlashArts> JUDGEMENT_CUT_EX = SLASH_ARTS.register("judgement_cut_ex", () -> new SlashArts(JudgementCutArt::activate).setComboStateJust(JudgementCutArt::activateJust).setComboStateSuper(JudgementCutArt::activate));
    public static final RegistryObject<SlashArts> JUDGEMENT_CUT_FINAL = SLASH_ARTS.register("judgement_cut_final", () -> new SlashArts(JudgementCutArt::activate).setComboStateJust(JudgementCutArt::activateJust).setComboStateSuper(JudgementCutArt::activate));
    public static final RegistryObject<SlashArts> DIMENSIONAL_SLASH = SLASH_ARTS.register("dimensional_slash", () -> new SlashArts(DimensionalSlashArt::activate).setComboStateJust(DimensionalSlashArt::activateJust).setComboStateSuper(DimensionalSlashArt::activate));
    public static final RegistryObject<SlashArts> BUBBLES_AND_BAITS = SLASH_ARTS.register("bubbles_and_baits", BubblesAndBaitsArt::new);
    public static final RegistryObject<SlashArts> DIMENSIONAL_SLASH_EX = SLASH_ARTS.register("dimensional_slash_ex", () -> new SlashArts(DimensionalSlashArt::activateEx).setComboStateJust(DimensionalSlashArt::activateExJust).setComboStateSuper(DimensionalSlashArt::activateEx));
    public static final RegistryObject<SlashArts> FINAL_ART = SLASH_ARTS.register("final_art", FinalArt::new);
    public static final RegistryObject<SlashArts> CIRCLE_SLASH = SLASH_ARTS.register("circle_slash", () -> new SlashArts(CircleSlashArt::activate));
    public static final RegistryObject<SlashArts> CIRCLE_SLASH_EX = SLASH_ARTS.register("circle_slash_ex", () -> new SlashArts(CircleSlashArt::activateEx));
    public static final RegistryObject<SlashArts> CIRCLE_SLASH_FINAL = SLASH_ARTS.register("circle_slash_final", () -> new SlashArts(CircleSlashArt::activateFinal));
    public static final RegistryObject<SlashArts> SAKURA_START = SLASH_ARTS.register("sakura_start", () -> new SlashArts(SakuraEndArt::activateStart));
    public static final RegistryObject<SlashArts> SAKURA_END = SLASH_ARTS.register("sakura_end", () -> new SlashArts(SakuraEndArt::activate));
    public static final RegistryObject<SlashArts> SAKURA_END_EX = SLASH_ARTS.register("sakura_end_ex", () -> new SlashArts(SakuraEndArt::activateEx));
    public static final RegistryObject<SlashArts> SAKURA_END_FINAL = SLASH_ARTS.register("sakura_end_final", () -> new SlashArts(SakuraEndArt::activateFinal));
    public static final RegistryObject<SlashArts> SAKURA_END_SUPER = SLASH_ARTS.register("sakura_end_super", () -> new SlashArts(SakuraEndArt::activateSuper));
    public static final RegistryObject<SlashArts> SWORD_ATTACK = SLASH_ARTS.register("sword_attack", () -> new SlashArts(SwordAttackArt::activate));
    public static final RegistryObject<SlashArts> SWORD_ATTACK_EX = SLASH_ARTS.register("sword_attack_ex", () -> new SlashArts(SwordAttackArt::activateEx));
    public static final RegistryObject<SlashArts> SWORD_ATTACK_FINAL = SLASH_ARTS.register("sword_attack_final", () -> new SlashArts(SwordAttackArt::activateFinal));
    public static final RegistryObject<SlashArts> SWORD_ATTACK_SUPER = SLASH_ARTS.register("sword_attack_super", () -> new SlashArts(SwordAttackArt::activateSuper));

    public static final RegistryObject<SlashArts> BEAR_THEIR_NAMES = SLASH_ARTS.register("bear_their_names", () -> new SlashArts(com.starfantasy.slashart.art.BearTheirNames::activate).setComboStateJust(com.starfantasy.slashart.art.BearTheirNames::activate).setComboStateSuper(com.starfantasy.slashart.art.BearTheirNames::activate));

    private CSASlashArtRegistry() {
    }
}
