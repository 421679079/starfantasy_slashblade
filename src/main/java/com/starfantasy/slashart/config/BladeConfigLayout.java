package com.starfantasy.slashart.config;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public final class BladeConfigLayout {
    public record Group(String path, ForgeConfigSpec spec, List<String> legacyPaths) {}

    private static Group sa(String blade, ForgeConfigSpec spec, String... oldNames) {
        return group("slash_art",blade,spec,oldNames);
    }
    private static Group se(String blade, ForgeConfigSpec spec, String... oldNames) {
        return group("special_effect",blade,spec,oldNames);
    }
    private static Group group(String directory,String blade,ForgeConfigSpec spec,String... oldNames) {
        String prefix="starfantasy_slashblade/"+directory+"/";
        return new Group(prefix+blade+".toml",spec,
                java.util.Arrays.stream(oldNames).map(name->prefix+name+".toml").toList());
    }
    public static List<Group> groups() {
        return List.of(
            sa("fire_fly",AddonConfig.X_DRIVE_SPEC,"x_drive"),
            sa("miyabi",AddonConfig.SECTOR_SLASH_DRIVE_SPEC,"sector_slash_drive"),
            sa("herta",AddonConfig.CIRCLE_SLASH_SPEC,"circle_slash"),
            sa("march7th",AddonConfig.SAKURA_END_SPEC,"sakura_end"),
            sa("cyrene",AddonConfig.SWORD_ATTACK_SPEC,"sword_attack"),
            sa("denia",AddonConfig.JUDGEMENT_CUT_SPEC,"judgement_cut"),
            sa("everbright_polestar",HeavenfallConfig.SPEC,"heavenfall"),
            sa("defier_thorn",BearTheirNamesConfig.SPEC,"bear_their_names"),
            se("fire_fly",SpecialEffectConfig.DOUBLE_SLASH_SPEC,"double_slash","wip","slash_drive"),
            se("miyabi",SpecialEffectConfig.EXPLOSION_SWORD_SPEC,"explosion_sword"),
            se("herta",SpecialEffectConfig.BLADE_DRIVE_SPEC,"blade_drive"),
            se("march7th",SpecialEffectConfig.WITHER_DRIVE_SPEC,"wither_drive","percent_hp_damage"),
            se("cyrene",SpecialEffectConfig.SOMANY_SWORD_SPEC,"somany_sword"),
            se("denia",SpecialEffectConfig.FIRE_BLADE_SPEC,"fire_blade"),
            se("everbright_polestar",DayBreakConfig.SPEC,"day_break"),
            se("defier_thorn",CarveMyFormsConfig.SPEC,"carve_my_forms")
        );
    }
    public static void register() {
        for (var group:groups())
            ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON,group.spec(),group.path());
    }
    private BladeConfigLayout() {}
}
