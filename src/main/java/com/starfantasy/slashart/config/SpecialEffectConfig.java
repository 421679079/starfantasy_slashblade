package com.starfantasy.slashart.config;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SpecialEffectConfig {
    public static final ForgeConfigSpec DOUBLE_SLASH_SPEC;
    public static final ForgeConfigSpec WITHER_DRIVE_SPEC;
    public static final ForgeConfigSpec BLADE_DRIVE_SPEC;
    public static final ForgeConfigSpec PERCENT_HP_DAMAGE_SPEC;
    public static final ForgeConfigSpec EXPLOSION_SWORD_SPEC;
    public static final ForgeConfigSpec FIRE_BLADE_SPEC;
    public static final ForgeConfigSpec SOMANY_SWORD_SPEC;
    public static final ForgeConfigSpec.IntValue BANQUET_REQUIRED_LEVEL, BANQUET_EX_REQUIRED_LEVEL, BANQUET_COOLDOWN_TICKS, BANQUET_EFFECT_DURATION_TICKS;
    public static final ForgeConfigSpec.DoubleValue BANQUET_DAMAGE_MULTIPLIER;
    private static final BanquetSettings BANQUET_SETTINGS, BANQUET_EX_SETTINGS;
    private static final FollowUpSlashSettings DOUBLE_SLASH_SETTINGS;
    private static final FollowUpSlashSettings DOUBLE_SLASH_EX_SETTINGS;
    private static final SlashDriveSettings SLASH_DRIVE_EX_SETTINGS;
    private static final WitherDriveSettings WITHER_DRIVE_SETTINGS;
    private static final WitherDriveSettings WITHER_DRIVE_EX_SETTINGS;
    private static final WitherDriveSettings BLADE_DRIVE_SETTINGS;
    private static final WitherDriveSettings BLADE_DRIVE_EX_SETTINGS;
    private static final PercentHpDamageSettings PERCENT_HP_DAMAGE_SETTINGS;
    private static final PercentHpDamageSettings PERCENT_HP_DAMAGE_EX_SETTINGS;
    private static final ExplosionSwordSettings EXPLOSION_SWORD_SETTINGS;
    private static final ExplosionSwordSettings EXPLOSION_SWORD_EX_SETTINGS;
    private static final FireBladeSettings FIRE_BLADE_SETTINGS;
    private static final FireBladeSettings FIRE_BLADE_EX_SETTINGS;
    private static final FireBladeSettings WE_WHO_QUESTION_SETTINGS;
    private static final ManySwordSettings SOMANY_SWORD_SETTINGS;
    private static final ManySwordSettings SOMANY_SWORD_EX_SETTINGS;

    private SpecialEffectConfig() {
    }

    public static FollowUpSlashTuning doubleSlash() {
        return DOUBLE_SLASH_SETTINGS.snapshot();
    }

    public static FollowUpSlashTuning doubleSlashEx() {
        return DOUBLE_SLASH_EX_SETTINGS.snapshot();
    }

    public static ManySwordTuning somanySword() {
        return SOMANY_SWORD_SETTINGS.snapshot();
    }

    public static ManySwordTuning somanySwordEx() {
        return SOMANY_SWORD_EX_SETTINGS.snapshot();
    }

    public static SlashDriveTuning slashDriveEx() {
        return SLASH_DRIVE_EX_SETTINGS.snapshot();
    }

    public static WitherDriveTuning witherDrive() {
        return WITHER_DRIVE_SETTINGS.snapshot();
    }

    public static WitherDriveTuning witherDriveEx() {
        return WITHER_DRIVE_EX_SETTINGS.snapshot();
    }

    public static WitherDriveTuning bladeDrive() {
        return BLADE_DRIVE_SETTINGS.snapshot();
    }

    public static WitherDriveTuning bladeDriveEx() {
        return BLADE_DRIVE_EX_SETTINGS.snapshot();
    }

    public static PercentHpDamageTuning percentHpDamage() {
        return PERCENT_HP_DAMAGE_SETTINGS.snapshot();
    }

    public static PercentHpDamageTuning percentHpDamageEx() {
        return PERCENT_HP_DAMAGE_EX_SETTINGS.snapshot();
    }

    public static ExplosionSwordTuning explosionSword() {
        return EXPLOSION_SWORD_SETTINGS.snapshot();
    }

    public static ExplosionSwordTuning explosionSwordEx() {
        return EXPLOSION_SWORD_EX_SETTINGS.snapshot();
    }

    public static FireBladeTuning fireBlade() {
        return FIRE_BLADE_SETTINGS.snapshot();
    }

    public static FireBladeTuning fireBladeEx() {
        return FIRE_BLADE_EX_SETTINGS.snapshot();
    }

    public static FireBladeTuning weWhoQuestion() {
        return WE_WHO_QUESTION_SETTINGS.snapshot();
    }

    public static BanquetTuning banquet() {
        return BANQUET_SETTINGS.snapshot();
    }

    public static BanquetTuning banquetEx() {
        return BANQUET_EX_SETTINGS.snapshot();
    }

    public record BanquetTuning(int requiredLevel, double damageMultiplier, int cooldownTicks,
                               List<SwordBuffSetting.Effect> hitEffects, int effectDurationTicks) {}

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("幻刃连斩").push("double_slash");
        DOUBLE_SLASH_SETTINGS = new FollowUpSlashSettings(builder, 30, 1, 4, 0.5, 0.5);
        builder.pop();
        builder.comment("超级幻刃连斩").push("double_slash_ex");
        DOUBLE_SLASH_EX_SETTINGS = new FollowUpSlashSettings(builder, 30, 1, 4, 0.5, 1.0);
        builder.pop();
        builder.comment("超级幻刃风暴").push("slash_drive_ex");
        SLASH_DRIVE_EX_SETTINGS = new SlashDriveSettings(builder, 40, 1.0, 0, 0.25, 0.0, 12, 2.0);
        builder.pop();
        DOUBLE_SLASH_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("星刃风暴").push("wither_drive");
        WITHER_DRIVE_SETTINGS = new WitherDriveSettings(builder, 37, 0.5, 0, 0.25, 0.0, 10, 1.5, 1.0, "幻影刃相对原始斩击伤害的倍率，造成凋零伤害。");
        builder.pop();
        builder.comment("超级星刃风暴").push("wither_drive_ex");
        WITHER_DRIVE_EX_SETTINGS = new WitherDriveSettings(builder, 37, 1.0, 0, 0.5, 0.2, 10, 2.0, 1.0, "幻影刃相对原始斩击伤害的倍率，造成凋零伤害。");
        builder.pop();
        builder.comment("裁决之刃").push("percent_hp_damage");
        PERCENT_HP_DAMAGE_SETTINGS = new PercentHpDamageSettings(builder, 37, 1.0, 0, 0.002, false, 2.0, true);
        builder.pop();
        builder.comment("审判之剑").push("percent_hp_damage_ex");
        PERCENT_HP_DAMAGE_EX_SETTINGS = new PercentHpDamageSettings(builder, 37, 1.0, 0, 0.001, false, 1.0, false);
        builder.pop();
        WITHER_DRIVE_SPEC = builder.build();
        PERCENT_HP_DAMAGE_SPEC = WITHER_DRIVE_SPEC;
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("利刃风暴").push("blade_drive");
        BLADE_DRIVE_SETTINGS = new WitherDriveSettings(builder, 30, 0.5, 4, 0.18, 0.0, 10, 0.5, 1.0, "幻影刃相对原始斩击伤害的倍率，造成物理伤害。");
        builder.pop();
        builder.comment("超级利刃风暴").push("blade_drive_ex");
        BLADE_DRIVE_EX_SETTINGS = new WitherDriveSettings(builder, 40, 1.0, 4, 0.18, 0.0, 10, 0.5, 1.5, "幻影刃相对原始斩击伤害的倍率，造成物理伤害。");
        builder.pop();
        BLADE_DRIVE_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("五月雨斩").push("explosion_sword");
        EXPLOSION_SWORD_SETTINGS = new ExplosionSwordSettings(builder, 40, 1.0, 40, 600, 1, 0.5, 3.0, 5, 0, 15.0);
        builder.pop();
        builder.comment("超级五月雨斩").push("explosion_sword_ex");
        EXPLOSION_SWORD_EX_SETTINGS = new ExplosionSwordSettings(builder, 40, 1.0, 30, 600, 1, 1.0, 4.0, 5, 0, 15.0);
        builder.pop();
        EXPLOSION_SWORD_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("聚爆之刃").push("fire_blade");
        FIRE_BLADE_SETTINGS = new FireBladeSettings(builder, 30, 1.0, 20, 4, 100, 0.5, 1.0, 1.0, 2.0, 3);
        builder.pop();
        builder.comment("超级聚爆之刃").push("fire_blade_ex");
        FIRE_BLADE_EX_SETTINGS = new FireBladeSettings(builder, 30, 1.0, 10, 6, 100, 0.5, 1.0, 1.5, 3.0, 3);
        builder.pop();
        builder.comment("织梦的飨宴").push("banquet");
        BANQUET_SETTINGS = new BanquetSettings(builder, 50, 2);
        BANQUET_REQUIRED_LEVEL = BANQUET_SETTINGS.requiredLevel;
        BANQUET_DAMAGE_MULTIPLIER = BANQUET_SETTINGS.damageMultiplier;
        BANQUET_COOLDOWN_TICKS = BANQUET_SETTINGS.cooldownTicks;
        BANQUET_EFFECT_DURATION_TICKS = BANQUET_SETTINGS.effectDurationTicks;
        builder.pop();
        builder.comment("质问的我们").push("we_who_question");
        WE_WHO_QUESTION_SETTINGS = new FireBladeSettings(builder, 30, 1.0, 10, 5, 100, 0.6, 1.0, 2.0, 4.0, 3);
        builder.pop();
        builder.comment("织梦的飨宴EX").push("banquet_ex");
        BANQUET_EX_SETTINGS = new BanquetSettings(builder, 40, 3);
        BANQUET_EX_REQUIRED_LEVEL = BANQUET_EX_SETTINGS.requiredLevel;
        builder.pop();
        FIRE_BLADE_SPEC = builder.build();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("幻影剑阵").push("somany_sword");
        SOMANY_SWORD_SETTINGS = new ManySwordSettings(builder, 30, 1.0, 10, 3, 2.0, 0.1, 0.05, 10, 9, true, 20.0, true, false);
        builder.pop();
        builder.comment("超级幻影剑阵").push("somany_sword_ex");
        SOMANY_SWORD_EX_SETTINGS = new ManySwordSettings(builder, 60, 1.0, 10, 4, 2.5, 0.1, 0.05, 10, 9, true, 20.0, true, true);
        builder.pop();
        SOMANY_SWORD_SPEC = builder.build();
    }

    private static final class FollowUpSlashSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.IntValue extraSlashCount;
        private final ForgeConfigSpec.IntValue intervalTicks;
        private final ForgeConfigSpec.DoubleValue damageScale;
        private final ForgeConfigSpec.DoubleValue triggerChance;

        private FollowUpSlashSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, int defaultExtraSlashCount, int defaultIntervalTicks, double defaultDamageScale, double defaultTriggerChance) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.extraSlashCount = builder.comment("\u4f1a\u989d\u5916\u8ffd\u52a0\u591a\u5c11\u6b21\u8ffd\u65a9\u3002").defineInRange("extra_slash_count", defaultExtraSlashCount, 0, 32);
            this.intervalTicks = builder.comment("\u6bcf\u6b21\u8ffd\u65a9\u4e4b\u95f4\u7684\u95f4\u9694\uff0c\u5355\u4f4d\u4e3a tick\u3002").defineInRange("interval_ticks", defaultIntervalTicks, 1, 200);
            this.damageScale = builder.comment("每次追斩相对原始斩击伤害的倍率。").defineInRange("damage_scale", defaultDamageScale, 0.0, 100.0);
            this.triggerChance = builder.comment("\u6bcf\u6b21\u65a9\u51fb\u89e6\u53d1\u8be5\u7279\u6b8a\u6548\u679c\u7684\u6982\u7387\uff0c1.0 \u4ee3\u8868\u5fc5\u5b9a\u89e6\u53d1\u3002").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
        }

        private FollowUpSlashTuning snapshot() {
            return new FollowUpSlashTuning((Integer)this.requiredLevel.get(), (Integer)this.extraSlashCount.get(), (Integer)this.intervalTicks.get(), (Double)this.damageScale.get(), (Double)this.triggerChance.get());
        }
    }

    public record FollowUpSlashTuning(int requiredLevel, int extraSlashCount, int intervalTicks, double damageScale, double triggerChance) {
    }

    private static final class ManySwordSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.DoubleValue triggerChance;
        private final ForgeConfigSpec.IntValue cooldownTicks;
        private final ForgeConfigSpec.IntValue swordCount;
        private final ForgeConfigSpec.DoubleValue baseDamage;
        private final ForgeConfigSpec.DoubleValue weaponAttackScale;
        private final ForgeConfigSpec.DoubleValue powerEnchantScale;
        private final int baseDelay;
        private final int randomDelay;
        private final boolean autoTarget;
        private final double targetRange;
        private final boolean inheritBladeColor;
        private final boolean followOwnerMovement;

        private ManySwordSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, double defaultTriggerChance, int defaultCooldownTicks, int defaultSwordCount, double defaultBaseDamage, double defaultWeaponAttackScale, double defaultPowerEnchantScale, int defaultBaseDelay, int defaultRandomDelay, boolean defaultAutoTarget, double defaultTargetRange, boolean defaultInheritBladeColor, boolean defaultFollowOwnerMovement) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.triggerChance = builder.comment("\u6bcf\u6b21\u65a9\u51fb\u89e6\u53d1\u8be5\u7279\u6b8a\u6548\u679c\u7684\u6982\u7387\uff0c1.0 \u4ee3\u8868\u5fc5\u5b9a\u89e6\u53d1\u3002").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
            this.cooldownTicks = builder.comment("特殊效果的最小触发间隔。").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
            this.swordCount = builder.comment("触发特殊效果时生成多少幻影剑。").defineInRange("sword_count", defaultSwordCount, 1, 5);
            this.baseDamage = builder.comment("幻影剑的基础伤害值。").defineInRange("base_damage", defaultBaseDamage, 0.0, 999.0);
            this.weaponAttackScale = builder.comment("幻影剑的附加攻击力倍率。").defineInRange("weapon_attack_scale", defaultWeaponAttackScale, 0.0, 999.0);
            this.powerEnchantScale = builder.comment("每级力量附魔提供的额外伤害加深。").defineInRange("power_enchant_scale", defaultPowerEnchantScale, 0.0, 999.0);
            this.baseDelay = defaultBaseDelay;
            this.randomDelay = defaultRandomDelay;
            this.autoTarget = defaultAutoTarget;
            this.targetRange = defaultTargetRange;
            this.inheritBladeColor = defaultInheritBladeColor;
            this.followOwnerMovement = defaultFollowOwnerMovement;
        }

        private ManySwordTuning snapshot() {
            return new ManySwordTuning((Integer)this.requiredLevel.get(), (Double)this.triggerChance.get(), (Integer)this.cooldownTicks.get(), (Integer)this.swordCount.get(), (Double)this.baseDamage.get(), (Double)this.weaponAttackScale.get(), (Double)this.powerEnchantScale.get(), this.baseDelay, this.randomDelay, this.autoTarget, this.targetRange, this.inheritBladeColor, this.followOwnerMovement);
        }
    }

    public record ManySwordTuning(int requiredLevel, double triggerChance, int cooldownTicks, int swordCount, double baseDamage, double weaponAttackScale, double powerEnchantScale, int baseDelay, int randomDelay, boolean autoTarget, double targetRange, boolean inheritBladeColor, boolean followOwnerMovement) {
    }

    private static final class SlashDriveSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.DoubleValue triggerChance;
        private final ForgeConfigSpec.IntValue cooldownTicks;
        private final ForgeConfigSpec.DoubleValue damageScale;
        private final double baseDamageOffset;
        private final int lifetime;
        private final double speed;

        private SlashDriveSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, double defaultTriggerChance, int defaultCooldownTicks, double defaultDamageScale, double defaultBaseDamageOffset, int defaultLifetime, double defaultSpeed) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.triggerChance = builder.comment("\u6bcf\u6b21\u65a9\u51fb\u89e6\u53d1\u8be5\u7279\u6b8a\u6548\u679c\u7684\u6982\u7387\uff0c1.0 \u4ee3\u8868\u5fc5\u5b9a\u89e6\u53d1\u3002").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
            this.cooldownTicks = builder.comment("特殊效果的最小触发间隔。").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
            this.damageScale = builder.comment("幻影刃相对原始斩击伤害的倍率，造成魔法伤害。").defineInRange("damage_scale", defaultDamageScale, 0.0, 999.0);
            this.baseDamageOffset = defaultBaseDamageOffset;
            this.lifetime = defaultLifetime;
            this.speed = defaultSpeed;
        }

        private SlashDriveTuning snapshot() {
            return new SlashDriveTuning((Integer)this.requiredLevel.get(), (Double)this.triggerChance.get(), (Integer)this.cooldownTicks.get(), (Double)this.damageScale.get(), this.baseDamageOffset, this.lifetime, this.speed);
        }
    }

    public record SlashDriveTuning(int requiredLevel, double triggerChance, int cooldownTicks, double damageScale, double baseDamageOffset, int lifetime, double speed) {
    }

    private static final class WitherDriveSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.DoubleValue triggerChance;
        private final ForgeConfigSpec.IntValue cooldownTicks;
        private final ForgeConfigSpec.DoubleValue damageScale;
        private final ForgeConfigSpec.DoubleValue hitboxScale;
        private final double baseDamageOffset;
        private final int lifetime;
        private final double speed;

        private WitherDriveSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, double defaultTriggerChance, int defaultCooldownTicks, double defaultDamageScale, double defaultBaseDamageOffset, int defaultLifetime, double defaultSpeed, double defaultHitboxScale, String damageScaleComment) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.triggerChance = builder.comment("\u6bcf\u6b21\u65a9\u51fb\u89e6\u53d1\u8be5\u7279\u6b8a\u6548\u679c\u7684\u6982\u7387\uff0c1.0 \u4ee3\u8868\u5fc5\u5b9a\u89e6\u53d1\u3002").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
            this.cooldownTicks = builder.comment("特殊效果的最小触发间隔。").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
            this.damageScale = builder.comment(damageScaleComment).defineInRange("damage_scale", defaultDamageScale, 0.0, 999.0);
            this.baseDamageOffset = defaultBaseDamageOffset;
            this.lifetime = defaultLifetime;
            this.speed = defaultSpeed;
            this.hitboxScale = builder.comment("幻影刃的尺寸大小").defineInRange("hitbox_scale", defaultHitboxScale, 0.1, 20.0);
        }

        private WitherDriveTuning snapshot() {
            double scale = (Double)this.hitboxScale.get();
            return new WitherDriveTuning((Integer)this.requiredLevel.get(), (Double)this.triggerChance.get(), (Integer)this.cooldownTicks.get(), (Double)this.damageScale.get(), this.baseDamageOffset, this.lifetime, this.speed, scale, scale);
        }
    }

    public record WitherDriveTuning(int requiredLevel, double triggerChance, int cooldownTicks, double damageScale, double baseDamageOffset, int lifetime, double speed, double visualScale, double hitboxScale) {
    }

    private static final class PercentHpDamageSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.DoubleValue triggerChance;
        private final ForgeConfigSpec.IntValue cooldownTicks;
        private final ForgeConfigSpec.DoubleValue healthRatioDamage;
        private final ForgeConfigSpec.BooleanValue useMaxHealth;
        private final ForgeConfigSpec.DoubleValue flatBonusDamage;
        private final ForgeConfigSpec.BooleanValue playerAttackOnly;

        private PercentHpDamageSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, double defaultTriggerChance, int defaultCooldownTicks, double defaultHealthRatioDamage, boolean defaultUseMaxHealth, double defaultFlatBonusDamage, boolean defaultPlayerAttackOnly) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.triggerChance = builder.comment("\u6bcf\u6b21\u547d\u4e2d\u89e6\u53d1\u8be5\u7279\u6b8a\u6548\u679c\u7684\u6982\u7387\uff0c1.0 \u4ee3\u8868\u5fc5\u5b9a\u89e6\u53d1\u3002").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
            this.cooldownTicks = builder.comment("特殊效果的最小触发间隔。").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
            this.healthRatioDamage = builder.comment("按目标生命值百分比追加的伤害比例。").defineInRange("health_ratio_damage", defaultHealthRatioDamage, 0.0, 999.0);
            this.useMaxHealth = builder.comment("\u5f00\u542f\u540e\u6309\u76ee\u6807\u6700\u5927\u751f\u547d\u503c\u8ba1\u7b97\u767e\u5206\u6bd4\u4f24\u5bb3\uff1b\u5173\u95ed\u540e\u6309\u76ee\u6807\u5f53\u524d\u751f\u547d\u503c\u8ba1\u7b97\u3002").define("use_max_health", defaultUseMaxHealth);
            this.flatBonusDamage = builder.comment("额外追加的固定伤害。").defineInRange("flat_bonus_damage", defaultFlatBonusDamage, -999.0, 999.0);
            this.playerAttackOnly = builder.comment("开启后只强化剑技伤害，关闭后只强化SA、幻影剑、幻影刃伤害。").define("player_attack_only", defaultPlayerAttackOnly);
        }

        private PercentHpDamageTuning snapshot() {
            return new PercentHpDamageTuning((Integer)this.requiredLevel.get(), (Double)this.triggerChance.get(), (Integer)this.cooldownTicks.get(), (Double)this.healthRatioDamage.get(), (Boolean)this.useMaxHealth.get(), (Double)this.flatBonusDamage.get(), (Boolean)this.playerAttackOnly.get());
        }
    }

    public record PercentHpDamageTuning(int requiredLevel, double triggerChance, int cooldownTicks, double healthRatioDamage, boolean useMaxHealth, double flatBonusDamage, boolean playerAttackOnly) {
    }

    private static final class ExplosionSwordSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.DoubleValue triggerChance;
        private final ForgeConfigSpec.IntValue cooldownTicks;
        private final ForgeConfigSpec.IntValue stickDurationTicks;
        private final ForgeConfigSpec.DoubleValue impactDamage;
        private final ForgeConfigSpec.DoubleValue explosionDamage;
        private final ForgeConfigSpec.IntValue maxAttachedSwordsPerTarget;
        private final int swordCount;
        private final int explosionSplitHits;
        private final double detonationRange;

        private ExplosionSwordSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, double defaultTriggerChance, int defaultCooldownTicks, int defaultStickDurationTicks, int defaultSwordCount, double defaultImpactDamage, double defaultExplosionDamage, int defaultMaxAttachedSwordsPerTarget, int defaultExplosionSplitHits, double defaultDetonationRange) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.triggerChance = builder.comment("\u6bcf\u6b21\u547d\u4e2d\u89e6\u53d1\u8be5\u7279\u6b8a\u6548\u679c\u7684\u6982\u7387\uff0c1.0 \u4ee3\u8868\u5fc5\u5b9a\u89e6\u53d1\u3002").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
            this.cooldownTicks = builder.comment("特殊效果的最小触发间隔。").defineInRange("cooldown_ticks", defaultCooldownTicks, 0, 24000);
            this.stickDurationTicks = builder.comment("幻影剑在目标身上最多保留多久，单位为 tick。").defineInRange("stick_duration_ticks", defaultStickDurationTicks, 1, 24000);
            this.impactDamage = builder.comment("幻影剑插造成的攻击力倍率伤害。").defineInRange("impact_damage", defaultImpactDamage, 0.0, 999.0);
            this.explosionDamage = builder.comment("收刀引爆幻影剑时，每把剑提供多少攻击力倍率伤害。").defineInRange("explosion_damage", defaultExplosionDamage, 0.0, 999.0);
            this.maxAttachedSwordsPerTarget = builder.comment("同一个目标身上最多允许附着多少把幻影剑， 0 代表不限制。").defineInRange("max_attached_swords_per_target", defaultMaxAttachedSwordsPerTarget, 0, 64);
            this.swordCount = defaultSwordCount;
            this.explosionSplitHits = defaultExplosionSplitHits;
            this.detonationRange = defaultDetonationRange;
        }

        private ExplosionSwordTuning snapshot() {
            return new ExplosionSwordTuning((Integer)this.requiredLevel.get(), (Double)this.triggerChance.get(), (Integer)this.cooldownTicks.get(), (Integer)this.stickDurationTicks.get(), this.swordCount, (Double)this.impactDamage.get(), (Double)this.explosionDamage.get(), (Integer)this.maxAttachedSwordsPerTarget.get(), this.explosionSplitHits, this.detonationRange);
        }
    }

    public record ExplosionSwordTuning(int requiredLevel, double triggerChance, int cooldownTicks, int stickDurationTicks, int swordCount, double impactDamage, double explosionDamage, int maxAttachedSwordsPerTarget, int explosionSplitHits, double detonationRange) {
    }

    private static final class FireBladeSettings {
        private final ForgeConfigSpec.IntValue requiredLevel;
        private final ForgeConfigSpec.DoubleValue triggerChance;
        private final ForgeConfigSpec.IntValue stackIntervalTicks;
        private final ForgeConfigSpec.IntValue maxStacks;
        private final ForgeConfigSpec.IntValue fuseTicks;
        private final ForgeConfigSpec.DoubleValue damagePerStack;
        private final ForgeConfigSpec.DoubleValue fullStackDamageBonus;
        private final double baseExplosionRange;
        private final double fullStackExplosionRange;
        private final int maxExplosionHitsPerTargetPerTick;

        private FireBladeSettings(ForgeConfigSpec.Builder builder, int defaultRequiredLevel, double defaultTriggerChance, int defaultStackIntervalTicks, int defaultMaxStacks, int defaultFuseTicks, double defaultDamagePerStack, double defaultFullStackDamageBonus, double defaultBaseExplosionRange, double defaultFullStackExplosionRange, int defaultMaxExplosionHitsPerTargetPerTick) {
            this.requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", defaultRequiredLevel, 0, 1000);
            this.triggerChance = builder.comment("每次命中触发该特殊效果的概率，1.0 代表必定触发。").defineInRange("trigger_chance", defaultTriggerChance, 0.0, 1.0);
            this.stackIntervalTicks = builder.comment("同一个玩家对同一个目标叠加聚爆层数的最短间隔，单位为 tick。").defineInRange("stack_interval_ticks", defaultStackIntervalTicks, 0, 24000);
            this.maxStacks = builder.comment("同一个目标身上最多可以叠加多少层聚爆之刃。达到上限时会立刻引爆。").defineInRange("max_stacks", defaultMaxStacks, 1, 64);
            this.fuseTicks = builder.comment("首次叠层后到自动引爆之间的倒计时，重复叠层不会刷新该倒计时。").defineInRange("fuse_ticks", defaultFuseTicks, 1, 24000);
            this.damagePerStack = builder.comment("每层聚爆在引爆时提供多少攻击力倍率伤害。").defineInRange("damage_per_stack", defaultDamagePerStack, 0.0, 999.0);
            this.fullStackDamageBonus = builder.comment("满层引爆时的额外伤害加深倍率。").defineInRange("full_stack_damage_bonus", defaultFullStackDamageBonus, 0.0, 999.0);
            this.baseExplosionRange = defaultBaseExplosionRange;
            this.fullStackExplosionRange = defaultFullStackExplosionRange;
            this.maxExplosionHitsPerTargetPerTick = defaultMaxExplosionHitsPerTargetPerTick;
        }

        private FireBladeTuning snapshot() {
            return new FireBladeTuning((Integer)this.requiredLevel.get(), (Double)this.triggerChance.get(), (Integer)this.stackIntervalTicks.get(), (Integer)this.maxStacks.get(), (Integer)this.fuseTicks.get(), (Double)this.damagePerStack.get(), (Double)this.fullStackDamageBonus.get(), this.baseExplosionRange, this.fullStackExplosionRange, this.maxExplosionHitsPerTargetPerTick);
        }
    }

    public record FireBladeTuning(int requiredLevel, double triggerChance, int stackIntervalTicks, int maxStacks, int fuseTicks, double damagePerStack, double fullStackDamageBonus, double baseExplosionRange, double fullStackExplosionRange, int maxExplosionHitsPerTargetPerTick) {
    }
}
