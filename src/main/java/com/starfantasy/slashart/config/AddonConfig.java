package com.starfantasy.slashart.config;

import com.starfantasy.slashart.config.CircleSlashSettings;
import com.starfantasy.slashart.config.DimensionalSlashExSettings;
import com.starfantasy.slashart.config.DimensionalSlashSettings;
import com.starfantasy.slashart.config.SakuraEndExSettings;
import com.starfantasy.slashart.config.SakuraEndFinalSettings;
import com.starfantasy.slashart.config.SakuraEndSettings;
import com.starfantasy.slashart.config.SectorSlashDriveFinalSettings;
import com.starfantasy.slashart.config.SectorSlashDriveSettings;
import com.starfantasy.slashart.config.SwordAttackSettings;
import java.util.OptionalInt;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

public final class AddonConfig {
    private static final XDriveExSuperSettings X_DRIVE_EX_SUPER_SETTINGS;
    public static XDriveExSuperSettings.Tuning xDriveExSuper() { return X_DRIVE_EX_SUPER_SETTINGS.snapshot(); }
    private static final double X_DRIVE_BASE_SIZE_SCALE = 0.8;
    private static final double DRIVE_HITBOX_SCALE_RATIO = 10.0;
    public static final ForgeConfigSpec X_DRIVE_SPEC;
    public static final ForgeConfigSpec JUDGEMENT_CUT_SPEC;
    public static final ForgeConfigSpec SECTOR_SLASH_DRIVE_SPEC;
    public static final ForgeConfigSpec CIRCLE_SLASH_SPEC;
    public static final ForgeConfigSpec SAKURA_END_SPEC;
    public static final ForgeConfigSpec SWORD_ATTACK_SPEC;
    private static final DriveSettings X_DRIVE_SETTINGS;
    private static final DriveSettings ONE_DRIVE_SETTINGS;
    private static final DriveSettings X_DRIVE_FINAL_SETTINGS;
    private static final XDriveExSettings X_DRIVE_EX_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue X_DRIVE_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue X_DRIVE_SUPER_RANK_COST;
    private static final XDriveFinalSuperSettings X_DRIVE_FINAL_SUPER_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue X_DRIVE_FINAL_ENHANCED_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue X_DRIVE_FINAL_ENHANCED_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue ONE_DRIVE_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue ONE_DRIVE_SUPER_RANK_COST;
    private static final SectorSlashDriveSettings SECTOR_SLASH_DRIVE_SETTINGS;
    private static final SectorSlashDriveSettings SECTOR_SLASH_DRIVE_EX_SETTINGS;
    private static final SectorSlashDriveFinalSettings SECTOR_SLASH_DRIVE_FINAL_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue SECTOR_SLASH_DRIVE_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SECTOR_SLASH_DRIVE_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue SECTOR_SLASH_DRIVE_EX_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SECTOR_SLASH_DRIVE_EX_SUPER_RANK_COST;
    private static final JudgementCutSettings JUDGEMENT_CUT_SETTINGS;
    private static final JudgementCutSettings JUDGEMENT_CUT_EX_SETTINGS;
    private static final JudgementCutSettings JUDGEMENT_CUT_FINAL_SETTINGS;
    private static final BubblesAndBaitsSettings BUBBLES_AND_BAITS_SETTINGS;
    private static final DimensionalSlashSettings DIMENSIONAL_SLASH_SETTINGS;
    private static final DimensionalSlashExSettings DIMENSIONAL_SLASH_EX_SETTINGS;
    private static final DimensionalSlashExSettings FINAL_ART_SETTINGS;
    private static final CircleSlashSettings CIRCLE_SLASH_SETTINGS;
    private static final CircleSlashSettings CIRCLE_SLASH_EX_SETTINGS;
    private static final CircleSlashSettings CIRCLE_SLASH_FINAL_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue CIRCLE_SLASH_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue CIRCLE_SLASH_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue CIRCLE_SLASH_EX_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue CIRCLE_SLASH_EX_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue CIRCLE_SLASH_FINAL_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue CIRCLE_SLASH_FINAL_SUPER_RANK_COST;
    private static final SakuraStartSettings SAKURA_START_SETTINGS;
    private static final SakuraEndSettings SAKURA_END_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue SAKURA_START_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SAKURA_START_SUPER_RANK_COST;
    private static final SakuraEndExSettings SAKURA_END_EX_SETTINGS;
    private static final SakuraEndFinalSettings SAKURA_END_FINAL_SETTINGS;
    private static final SakuraEndSuperSettings SAKURA_END_SUPER_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue SAKURA_END_FINAL_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SAKURA_END_FINAL_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue SAKURA_END_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SAKURA_END_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue SAKURA_END_EX_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SAKURA_END_EX_SUPER_RANK_COST;
    private static final SwordAttackSettings SWORD_ATTACK_SETTINGS;
    private static final SwordAttackSettings SWORD_ATTACK_EX_SETTINGS;
    private static final SwordAttackSettings SWORD_ATTACK_FINAL_SETTINGS;
    private static final SwordAttackSuperSettings SWORD_ATTACK_SUPER_SETTINGS;
    private static final ForgeConfigSpec.DoubleValue SWORD_ATTACK_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SWORD_ATTACK_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue SWORD_ATTACK_EX_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SWORD_ATTACK_EX_SUPER_RANK_COST;
    private static final ForgeConfigSpec.DoubleValue SWORD_ATTACK_FINAL_SUPER_REQUIRED_RANK;
    private static final ForgeConfigSpec.DoubleValue SWORD_ATTACK_FINAL_SUPER_RANK_COST;

    private AddonConfig() {
    }

    public static DriveTuning xDrive() {
        return X_DRIVE_SETTINGS.snapshot();
    }

    public static double xDriveSuperRequiredRank() {
        return (Double)X_DRIVE_SUPER_REQUIRED_RANK.get();
    }

    public static double xDriveSuperRankCost() {
        return (Double)X_DRIVE_SUPER_RANK_COST.get();
    }

    public static XDriveFinalSuperTuning xDriveFinalSuper() {
        return X_DRIVE_FINAL_SUPER_SETTINGS.snapshot();
    }

    public static DriveTuning xDriveFinal() {
        return X_DRIVE_FINAL_SETTINGS.snapshot();
    }

    public static double xDriveFinalEnhancedRequiredRank() {
        return (Double)X_DRIVE_FINAL_ENHANCED_REQUIRED_RANK.get();
    }

    public static double xDriveFinalEnhancedRankCost() {
        return (Double)X_DRIVE_FINAL_ENHANCED_RANK_COST.get();
    }

    public static DriveTuning oneDrive() {
        return ONE_DRIVE_SETTINGS.snapshot();
    }

    public static double oneDriveSuperRequiredRank() {
        return (Double)ONE_DRIVE_SUPER_REQUIRED_RANK.get();
    }

    public static double oneDriveSuperRankCost() {
        return (Double)ONE_DRIVE_SUPER_RANK_COST.get();
    }

    public static XDriveExTuning xDriveEx() {
        return X_DRIVE_EX_SETTINGS.snapshot();
    }

    public static SectorSlashDriveTuning sectorSlashDrive() {
        return SECTOR_SLASH_DRIVE_SETTINGS.snapshot();
    }

    public static double sectorSlashDriveSuperRequiredRank() {
        return (Double)SECTOR_SLASH_DRIVE_SUPER_REQUIRED_RANK.get();
    }

    public static double sectorSlashDriveSuperRankCost() {
        return (Double)SECTOR_SLASH_DRIVE_SUPER_RANK_COST.get();
    }

    public static SectorSlashDriveTuning sectorSlashDriveEx() {
        return SECTOR_SLASH_DRIVE_EX_SETTINGS.snapshot();
    }

    public static double sectorSlashDriveExSuperRequiredRank() {
        return (Double)SECTOR_SLASH_DRIVE_EX_SUPER_REQUIRED_RANK.get();
    }

    public static double sectorSlashDriveExSuperRankCost() {
        return (Double)SECTOR_SLASH_DRIVE_EX_SUPER_RANK_COST.get();
    }

    public static SectorSlashDriveFinalTuning sectorSlashDriveFinal() {
        return SECTOR_SLASH_DRIVE_FINAL_SETTINGS.snapshot();
    }

    public static JudgementCutTuning judgementCut() {
        return JUDGEMENT_CUT_SETTINGS.snapshot();
    }

    public static JudgementCutTuning judgementCutEx() {
        return JUDGEMENT_CUT_EX_SETTINGS.snapshot();
    }

    public static JudgementCutTuning judgementCutFinal() {
        return JUDGEMENT_CUT_FINAL_SETTINGS.snapshot();
    }

    public static DimensionalSlashTuning dimensionalSlash() {
        return DIMENSIONAL_SLASH_SETTINGS.snapshot();
    }

    public static BubblesAndBaitsTuning bubblesAndBaits() {
        return BUBBLES_AND_BAITS_SETTINGS.snapshot();
    }

    public static DimensionalSlashExTuning dimensionalSlashEx() {
        return DIMENSIONAL_SLASH_EX_SETTINGS.snapshot();
    }

    public static DimensionalSlashExTuning finalArt() {
        return FINAL_ART_SETTINGS.snapshot();
    }

    public static CircleSlashTuning circleSlash() {
        return CIRCLE_SLASH_SETTINGS.snapshot();
    }

    public static double circleSlashSuperRequiredRank() {
        return (Double)CIRCLE_SLASH_SUPER_REQUIRED_RANK.get();
    }

    public static double circleSlashSuperRankCost() {
        return (Double)CIRCLE_SLASH_SUPER_RANK_COST.get();
    }

    public static CircleSlashTuning circleSlashEx() {
        return CIRCLE_SLASH_EX_SETTINGS.snapshot();
    }

    public static double circleSlashExSuperRequiredRank() {
        return (Double)CIRCLE_SLASH_EX_SUPER_REQUIRED_RANK.get();
    }

    public static double circleSlashExSuperRankCost() {
        return (Double)CIRCLE_SLASH_EX_SUPER_RANK_COST.get();
    }

    public static CircleSlashTuning circleSlashFinal() {
        return CIRCLE_SLASH_FINAL_SETTINGS.snapshot();
    }

    public static double circleSlashFinalSuperRequiredRank() {
        return (Double)CIRCLE_SLASH_FINAL_SUPER_REQUIRED_RANK.get();
    }

    public static double circleSlashFinalSuperRankCost() {
        return (Double)CIRCLE_SLASH_FINAL_SUPER_RANK_COST.get();
    }

    public static double sakuraStartSuperRequiredRank() {
        return (Double)SAKURA_START_SUPER_REQUIRED_RANK.get();
    }

    public static double sakuraStartSuperRankCost() {
        return (Double)SAKURA_START_SUPER_RANK_COST.get();
    }

    public static double sakuraStartSlashDamage() {
        return SAKURA_START_SETTINGS.slashDamage();
    }

    public static double sakuraEndSlashDamage() {
        return SAKURA_END_SETTINGS.slashDamage();
    }

    public static double sakuraEndSuperRequiredRank() {
        return (Double)SAKURA_END_SUPER_REQUIRED_RANK.get();
    }

    public static double sakuraEndSuperRankCost() {
        return (Double)SAKURA_END_SUPER_RANK_COST.get();
    }

    public static double sakuraEndExSlashDamage() {
        return SAKURA_END_EX_SETTINGS.slashDamage();
    }

    public static double sakuraEndExSuperRequiredRank() {
        return (Double)SAKURA_END_EX_SUPER_REQUIRED_RANK.get();
    }

    public static double sakuraEndExSuperRankCost() {
        return (Double)SAKURA_END_EX_SUPER_RANK_COST.get();
    }

    public static double sakuraEndSuperSlashDamage() { return SAKURA_END_SUPER_SETTINGS.slashDamage(); }
    public static double sakuraEndFinalSuperRequiredRank() { return SAKURA_END_FINAL_SUPER_REQUIRED_RANK.get(); }
    public static double sakuraEndFinalSuperRankCost() { return SAKURA_END_FINAL_SUPER_RANK_COST.get(); }

    public static double sakuraEndFinalSlashDamage() {
        return SAKURA_END_FINAL_SETTINGS.slashDamage();
    }

    public static SakuraEndSuperSettings.SuperTuning sakuraEndSuper() {
        return SAKURA_END_SUPER_SETTINGS.superTuning();
    }

    public static SwordAttackTuning swordAttack() {
        return SWORD_ATTACK_SETTINGS.snapshot();
    }

    public static double swordAttackSuperRequiredRank() {
        return (Double)SWORD_ATTACK_SUPER_REQUIRED_RANK.get();
    }

    public static double swordAttackSuperRankCost() {
        return (Double)SWORD_ATTACK_SUPER_RANK_COST.get();
    }

    public static SwordAttackTuning swordAttackEx() {
        return SWORD_ATTACK_EX_SETTINGS.snapshot();
    }

    public static double swordAttackExSuperRequiredRank() {
        return (Double)SWORD_ATTACK_EX_SUPER_REQUIRED_RANK.get();
    }

    public static double swordAttackExSuperRankCost() {
        return (Double)SWORD_ATTACK_EX_SUPER_RANK_COST.get();
    }

    public static SwordAttackTuning swordAttackFinal() {
        return SWORD_ATTACK_FINAL_SETTINGS.snapshot();
    }

    public static SwordAttackSuperTuning swordAttackSuper() {
        return SWORD_ATTACK_SUPER_SETTINGS.snapshot();
    }

    public static double swordAttackFinalSuperRequiredRank() {
        return (Double)SWORD_ATTACK_FINAL_SUPER_REQUIRED_RANK.get();
    }

    public static double swordAttackFinalSuperRankCost() {
        return (Double)SWORD_ATTACK_FINAL_SUPER_RANK_COST.get();
    }

    public static double swordAttackFinalSuperExplosionRadius() {
        return 5.0;
    }

    public static OptionalInt findSlashArtCooldownTicks(ResourceLocation slashArtId) {
        if (slashArtId == null || !"star_fantasy".equals(slashArtId.getNamespace())) {
            return OptionalInt.empty();
        }
        return switch (slashArtId.getPath()) {
            case "bear_their_names" -> OptionalInt.of(20);
            case "heavenfall" -> OptionalInt.of(HeavenfallConfig.COOLDOWN_TICKS.get());
            case "x_drive" -> OptionalInt.of(AddonConfig.xDrive().cooldownTicks());
            case "x_drive_final" -> OptionalInt.of(AddonConfig.xDriveFinal().cooldownTicks());
            case "one_drive" -> OptionalInt.of(AddonConfig.oneDrive().cooldownTicks());
            case "x_drive_ex" -> OptionalInt.of(AddonConfig.xDriveEx().cooldownTicks());
            case "sector_slash_drive" -> OptionalInt.of(AddonConfig.sectorSlashDrive().cooldownTicks());
            case "sector_slash_drive_ex" -> OptionalInt.of(AddonConfig.sectorSlashDriveEx().cooldownTicks());
            case "sector_slash_drive_final" -> OptionalInt.of(AddonConfig.sectorSlashDriveFinal().cooldownTicks());
            case "judgement_cut" -> OptionalInt.of(AddonConfig.judgementCut().cooldownTicks());
            case "judgement_cut_ex" -> OptionalInt.of(AddonConfig.judgementCutEx().cooldownTicks());
            case "judgement_cut_final" -> OptionalInt.of(AddonConfig.judgementCutFinal().cooldownTicks());
            case "dimensional_slash" -> OptionalInt.of(AddonConfig.dimensionalSlash().cooldownTicks());
            case "bubbles_and_baits" -> OptionalInt.of(bubblesAndBaits().cooldownTicks());
            case "dimensional_slash_ex" -> OptionalInt.of(AddonConfig.dimensionalSlashEx().cooldownTicks());
            case "final_art" -> OptionalInt.of(finalArt().cooldownTicks());
            case "circle_slash" -> OptionalInt.of(AddonConfig.circleSlash().cooldownTicks());
            case "circle_slash_ex" -> OptionalInt.of(AddonConfig.circleSlashEx().cooldownTicks());
            case "circle_slash_final" -> OptionalInt.of(AddonConfig.circleSlashFinal().cooldownTicks());
            case "sakura_start" -> OptionalInt.of(SAKURA_START_SETTINGS.cooldownTicks());
            case "sword_attack_super" -> OptionalInt.of(AddonConfig.swordAttackSuper().cooldownTicks());
            case "sakura_end" -> OptionalInt.of(SAKURA_END_SETTINGS.cooldownTicks());
            case "sakura_end_ex" -> OptionalInt.of(SAKURA_END_EX_SETTINGS.cooldownTicks());
            case "sakura_end_super" -> OptionalInt.of(SAKURA_END_SUPER_SETTINGS.cooldownTicks());
            case "sakura_end_final" -> OptionalInt.of(SAKURA_END_FINAL_SETTINGS.cooldownTicks());
            case "sword_attack" -> OptionalInt.of(AddonConfig.swordAttack().cooldownTicks());
            case "sword_attack_ex" -> OptionalInt.of(AddonConfig.swordAttackEx().cooldownTicks());
            case "sword_attack_final" -> OptionalInt.of(AddonConfig.swordAttackFinal().cooldownTicks());
            default -> OptionalInt.empty();
        };
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("圆舞曲").push("circle_slash");
        CIRCLE_SLASH_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        CIRCLE_SLASH_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.5, 0.0, 999.0);
        CIRCLE_SLASH_SETTINGS = new CircleSlashSettings(builder, "\u5927\u56de\u65cb", 0.45, 4, 8, 1.0, 0.45, 1.0, 1.1, 8, 120);
        builder.pop();
        builder.comment("星璇天转").push("circle_slash_ex");
        CIRCLE_SLASH_EX_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        CIRCLE_SLASH_EX_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.5, 0.0, 999.0);
        CIRCLE_SLASH_EX_SETTINGS = new CircleSlashSettings(builder, "\u8d85\u7ea7\u5927\u56de\u65cb", 0.45, 6, 8, 1.25, 0.45, 0.5, 1.2, 8, 120);
        builder.pop();
        builder.comment("终焉旋舞曲").push("circle_slash_final");
        CIRCLE_SLASH_FINAL_SETTINGS = new CircleSlashSettings(builder, "\u8f6c\u5708\u5708\u54af", 0.45, 8, 8, 1.5, 0.45, 0.75, 1.3, 8, 120);
        CIRCLE_SLASH_FINAL_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        CIRCLE_SLASH_FINAL_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.75, 0.0, 999.0);
        builder.pop();
        CIRCLE_SLASH_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("终焉樱·始").push("sakura_start");
        SAKURA_START_SETTINGS = new SakuraStartSettings(builder.comment("每段斩击造成的伤害。").defineInRange("slash_damage", 0.6, 0.0, 999.0), builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 100, 0, 24000));
        SAKURA_START_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SAKURA_START_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("终焉樱·散").push("sakura_end");
        SAKURA_END_SETTINGS = new SakuraEndSettings(builder.comment("每段斩击造成的伤害。").defineInRange("slash_damage", 0.6, 0.0, 999.0), builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 100, 0, 24000));
        SAKURA_END_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SAKURA_END_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("终焉樱·落").push("sakura_end_ex");
        SAKURA_END_EX_SETTINGS = new SakuraEndExSettings(builder.comment("每段斩击造成的伤害。").defineInRange("slash_damage", 0.5, 0.0, 999.0), builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 100, 0, 24000));
        SAKURA_END_EX_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SAKURA_END_EX_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("樱落散华").push("sakura_end_final");
        SAKURA_END_FINAL_SETTINGS = new SakuraEndFinalSettings(builder.comment("每段斩击造成的伤害。").defineInRange("slash_damage", 0.4, 0.0, 999.0), builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", 100, 0, 24000));
        SAKURA_END_FINAL_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SAKURA_END_FINAL_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.5, 0.0, 999.0);
        builder.pop();
        builder.comment("追忆蹁跹如雨").push("sakura_end_super");
        SAKURA_END_SUPER_SETTINGS = new SakuraEndSuperSettings(builder);
        builder.pop();
        SAKURA_END_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("星璇步伐").push("sword_attack");
        SWORD_ATTACK_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SWORD_ATTACK_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.5, 0.0, 999.0);
        SWORD_ATTACK_SETTINGS = new SwordAttackSettings(builder, "\u661f\u7487\u6b65\u4f10", 0.8, 0.0, 10, 1, 0.5, 1.0, false, 200);
        builder.pop();
        builder.comment("花剑舞步").push("sword_attack_ex");
        SWORD_ATTACK_EX_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SWORD_ATTACK_EX_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.5, 0.0, 999.0);
        SWORD_ATTACK_EX_SETTINGS = new SwordAttackSettings(builder, "\u8d85\u7ea7\u661f\u7487\u6b65\u4f10", 0.8, 0.0, 10, 3, 0.5, 1.0, false, 180);
        builder.pop();
        builder.comment("花与剑的舞曲").push("sword_attack_final");
        SWORD_ATTACK_FINAL_SETTINGS = new SwordAttackSettings(builder, "\u82b1\u4e0e\u5251\u7684\u821e\u66f2", 0.8, 0.0, 10, 5, 0.5, 1.0, false, 160);
        SWORD_ATTACK_FINAL_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SWORD_ATTACK_FINAL_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("花与剑的终章").push("sword_attack_super");
        SWORD_ATTACK_SUPER_SETTINGS = new SwordAttackSuperSettings(builder);
        builder.pop();
        SWORD_ATTACK_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("星光连斩").push("x_drive");
        X_DRIVE_SETTINGS = new DriveSettings(builder, 0.4, 1.2, true, 0.2, 2.0, 30, 15.0, "每次斩击造成的伤害。", "每段幻影刃造成的伤害。");
        X_DRIVE_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        X_DRIVE_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("辉光一闪").push("one_drive");
        ONE_DRIVE_SETTINGS = new DriveSettings(builder, 0.5, 1.5, false, 0.2, 2.0, 30, 15.0, "每次斩击造成的伤害。", "每段幻影刃造成的伤害。");
        ONE_DRIVE_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        ONE_DRIVE_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("星轨寂灭斩").push("x_drive_ex");
        X_DRIVE_EX_SETTINGS = new XDriveExSettings(builder);
        builder.push("super");
        X_DRIVE_EX_SUPER_SETTINGS = new XDriveExSuperSettings(builder);
        builder.pop();
        builder.pop();
        builder.comment("星轨裂空斩").push("x_drive_final");
        X_DRIVE_FINAL_SETTINGS = new DriveSettings(builder, 0.8, 1.5, true, 1.0, 2.0, 30, 15.0, "每次斩击造成的伤害。", "每段幻影刃造成的伤害。");
        X_DRIVE_FINAL_ENHANCED_REQUIRED_RANK = builder.comment("发动强化SA所需的评分值；地面满足超SA门槛时优先释放超SA。").defineInRange("enhanced_required_rank", 5.0, 0.0, 999.0);
        X_DRIVE_FINAL_ENHANCED_RANK_COST = builder.comment("发动强化SA消耗的评分值。").defineInRange("enhanced_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("星轨裂空斩").push("x_drive_final").push("super");
        X_DRIVE_FINAL_SUPER_SETTINGS = new XDriveFinalSuperSettings(builder);
        builder.pop(2);
        X_DRIVE_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("次元斩").push("judgement_cut");
        JUDGEMENT_CUT_SETTINGS = new JudgementCutSettings(builder);
        builder.pop();
        builder.comment("超次元斩").push("judgement_cut_ex");
        JUDGEMENT_CUT_EX_SETTINGS = new JudgementCutSettings(builder, 2.0, 1.0, 5, 2.5, 2.0, 5, 5.0, 1.0, 100, 999, 15, 1, 11, 0.05, 0.5, 0.2, 0.1, 1.1);
        builder.pop();
        builder.comment("裂空审判").push("judgement_cut_final");
        JUDGEMENT_CUT_FINAL_SETTINGS = new JudgementCutSettings(builder, 2.5, 1.25, 5, 3.0, 2.5, 5, 5.0, 1.0, 100, 999, 15, 1, 11, 0.1, 0.5, 0.2, 0.1, 1.6);
        builder.pop();
        builder.comment("泡沫蜜饵").push("dimensional_slash");
        DIMENSIONAL_SLASH_SETTINGS = new DimensionalSlashSettings(builder);
        builder.pop();
        builder.comment("泡沫蜜饵EX").push("bubbles_and_baits");
        BUBBLES_AND_BAITS_SETTINGS = new BubblesAndBaitsSettings(builder);
        builder.pop();
        builder.comment("帷幕终景").push("dimensional_slash_ex");
        DIMENSIONAL_SLASH_EX_SETTINGS = new DimensionalSlashExSettings(builder, DimensionalSlashExSettings.Shape.STANDARD);
        builder.pop();
        builder.comment("帷幕终景EX").push("final_art");
        FINAL_ART_SETTINGS = new DimensionalSlashExSettings(builder, DimensionalSlashExSettings.Shape.FINAL_ART);
        builder.pop();
        JUDGEMENT_CUT_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("彼岸花").push("sector_slash_drive");
        SECTOR_SLASH_DRIVE_SETTINGS = new SectorSlashDriveSettings(builder, 45.0, 3, 1.5, 5.0, 8, 2.0, 1, 160);
        SECTOR_SLASH_DRIVE_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SECTOR_SLASH_DRIVE_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("天下五剑").push("sector_slash_drive_ex");
        SECTOR_SLASH_DRIVE_EX_SETTINGS = new SectorSlashDriveSettings(builder, 75.0, 5, 1.5, 5.0, 8, 2.0, 2, 160);
        SECTOR_SLASH_DRIVE_EX_SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.0, 0.0, 999.0);
        SECTOR_SLASH_DRIVE_EX_SUPER_RANK_COST = builder.comment("发动超SA消耗的评分值。").defineInRange("super_rank_cost", 0.25, 0.0, 999.0);
        builder.pop();
        builder.comment("纷乱雪月花").push("sector_slash_drive_final");
        SECTOR_SLASH_DRIVE_FINAL_SETTINGS = new SectorSlashDriveFinalSettings(builder);
        builder.pop();
        SECTOR_SLASH_DRIVE_SPEC = builder.build();
    }

    private static class DriveSettings {
        private final ForgeConfigSpec.DoubleValue contactSlashDamage;
        private final ForgeConfigSpec.DoubleValue bladeDamage;
        private final ForgeConfigSpec.IntValue cooldownTicks;
        private final boolean xShape;
        private final double sizeScale;
        private final double speed;
        private final double lifetime;

        private DriveSettings(ForgeConfigSpec.Builder builder, double defaultContactSlashDamage, double defaultBladeDamage, boolean defaultXShape, double defaultSizeScale, double defaultSpeed, int defaultCooldownTicks, double defaultLifetime, String contactSlashComment, String bladeDamageComment) {
            this.contactSlashDamage = builder.comment(contactSlashComment).defineInRange("contact_slash_damage", defaultContactSlashDamage, 0.0, 999.0);
            this.bladeDamage = builder.comment(bladeDamageComment).defineInRange("blade_damage", defaultBladeDamage, 0.0, 999.0);
            this.cooldownTicks = builder.comment("SA的冷却时间").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
            this.xShape = defaultXShape;
            this.sizeScale = defaultSizeScale;
            this.speed = defaultSpeed;
            this.lifetime = defaultLifetime;
        }

        protected DriveTuning snapshot() {
            double visualScale = AddonConfig.toDriveVisualScale(this.sizeScale);
            double hitboxScale = AddonConfig.toDriveHitboxScale(this.sizeScale);
            return new DriveTuning((Double)this.contactSlashDamage.get(), (Double)this.bladeDamage.get(), false, this.xShape, this.speed, (Integer)this.cooldownTicks.get(), this.lifetime, this.sizeScale, visualScale, hitboxScale);
        }
    }

    private static double toDriveVisualScale(double sizeScale) {
        return sizeScale * X_DRIVE_BASE_SIZE_SCALE;
    }

    private static double toDriveHitboxScale(double sizeScale) {
        return AddonConfig.toDriveVisualScale(sizeScale) * DRIVE_HITBOX_SCALE_RATIO;
    }

    public record DriveTuning(double contactSlashDamage, double bladeDamage, boolean physicalBladeDamage, boolean xShape, double speed, int cooldownTicks, double lifetime, double sizeScale, double visualScale, double hitboxScale) {
    }

    public record XDriveFinalSuperTuning(double superRequiredRank, double postBurstRank, double slashSizeScale, double staticBladeSizeScale, double bladeYOffset, double bladeSpeed, int bladeDecelTicks, double bladeLifetime, double bladeDamage, int burstDelayTicks, int superCooldownTicks, double burstTotalDamageMultiplier, int burstHitCount) {
    }

    public record XDriveExTuning(int minimumRounds, double slashDamageMultiplier, double finisherDamageMultiplier, double roundRankGain, double movementSpeedLimit, int cooldownTicks) {
    }

    public record SectorSlashDriveTuning(double totalFanAngle, int bladeCount, double bladeDamageMultiplier, double speed, int lifetime, double sizeScale, int animationMode, int cooldownTicks) {
    }

    public record SectorSlashDriveFinalTuning(SectorSlashDriveFinalDriveTuning stageOne, SectorSlashDriveFinalDriveTuning stageTwo, int chainIntervalTicks, double superRequiredRank, double postBurstRank, int maxTargets, double controlRange, int controlDurationTicks, int controlSwordCount, double explosionDamageMultiplier, int explosionSplitHits, double controlSwordVisualScale, double judgementCutVisualScale, boolean voidSlashInvulnerable, boolean syncScreenEffectsToNearbyPlayers, double screenEffectSyncRange, int cooldownTicks) {
    }

    public record JudgementCutTuning(double range, double totalDamage, int hitCount, double superRange, double superTotalDamage, int superHitCount, double superRequiredRank, double superRankCost, int cooldownTicks, int maxRecastCount, int recastGraceTicks, int recastGraceDecayTicks, int minimumRecastGraceTicks, double recastDamageBonusPerCast, double recastDamageBonusCap, double recastRankRewardBase, double recastRankRewardStep, double recastRankRewardCap) {
    }

    public interface RecastTuning {
        int maxRecastCount();
        int recastGraceTicks();
        int recastGraceDecayTicks();
        int minimumRecastGraceTicks();
        double recastDamageBonusPerCast();
        double recastDamageBonusCap();
        double recastRankRewardBase();
        double recastRankRewardStep();
        double recastRankRewardCap();
    }

    public record DimensionalSlashTuning(double range, double totalDamage, int hitCount, double superRange, double superTotalDamage, int superHitCount, double superRequiredRank, double superRankCost, double superPullRange, int cooldownTicks, int maxRecastCount, int recastGraceTicks, int recastGraceDecayTicks, int minimumRecastGraceTicks, double recastDamageBonusPerCast, double recastDamageBonusCap, double recastRankRewardBase, double recastRankRewardStep, double recastRankRewardCap) implements RecastTuning {
    }

    public record BubblesAndBaitsTuning(double totalDamage, double superTotalDamage, int superHitCount, double superRequiredRank, double postBurstRank, int pullTicks, int cooldownTicks, int maxRecastCount, int recastGraceTicks, int recastGraceDecayTicks, int minimumRecastGraceTicks, double recastDamageBonusPerCast, double recastDamageBonusCap, double recastRankRewardBase, double recastRankRewardStep, double recastRankRewardCap) implements RecastTuning {
    }

    public record DimensionalSlashExTuning(double pullDamageMultiplier, double explosionDamageMultiplier,
                                            double superRange, DimensionalSlashExSettings.Shape shape,
                                            double superBlackHolePullStrength, int superA5TransitionTicks,
                                            double superBlackHoleYOffset,
                                            double superTotalDamage, int superHitCount,
                                            double superRequiredRank, double postBurstRank,
                                            int cooldownTicks, int superCooldownTicks) {
    }

    public record CircleSlashTuning(double slashDamage, int slashCount, int attackDurationTicks, double slashSizeScale, double bladeDamage, double bladeSpeed, double bladeSizeScale, int bladeLifetime, int cooldownTicks) {
    }

    public record SwordAttackTuning(double backwardSpeed, double upwardSpeed, int untouchableTicks, int swordCount, double weaponAttackScale, double superWeaponAttackScale, boolean inheritBladeColor, int cooldownTicks) {
    }

    public record SwordAttackSuperTuning(double weaponAttackScale, int cooldownTicks, double superRequiredRank, double postBurstRank, double superBurstDamageMultiplier, int superBurstHitCount, double superBurstRadius) {
    }

    public record SectorSlashDriveFinalDriveTuning(double totalFanAngle, int bladeCount, double bladeDamageMultiplier, double speed, int lifetime, double sizeScale) {
    }
}
