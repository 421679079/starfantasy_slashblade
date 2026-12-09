package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class DayBreakConfig {
    public static final String PATH = "starfantasy_slashblade/special_effect/everbright_polestar.toml";
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_MULTIPLIER;
    public static final double RADIUS = 3.0;
    public static final ForgeConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue REQUIRED_LEVEL;
    public static final ForgeConfigSpec.IntValue LIGHT_WINGS_REQUIRED_LEVEL;
    public static final ForgeConfigSpec.DoubleValue COLLISION_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue DURABILITY_PER_SECOND;
    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.comment("飞至启明之时").push("day_break");
        REQUIRED_LEVEL = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", 52, 0, 1000);
        DAMAGE_MULTIPLIER = builder.comment("爆炸的攻击力倍率")
                .defineInRange("damage_multiplier", 3.0, 0.0, 999.0);
        COOLDOWN_TICKS = builder.comment("触发间隔（tick）")
                .defineInRange("cooldown_ticks", 40, 20, Integer.MAX_VALUE);
        builder.comment("光翼展开").push("light_wings");
        LIGHT_WINGS_REQUIRED_LEVEL = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", 52, 0, 1000);
        COLLISION_DAMAGE_MULTIPLIER = builder.comment("撞击伤害的攻击力倍率").defineInRange("collision_damage_multiplier", 3.0, 0.0, 9999.0);
        DURABILITY_PER_SECOND = builder.comment("每秒消耗的耐久度").defineInRange("durability_per_second", 10.0, 0.0, 9999.0);
        builder.pop();
        builder.pop();
        SPEC = builder.build();
    }
    public static Tuning snapshot() {
        return new Tuning(DAMAGE_MULTIPLIER.get(), RADIUS, COOLDOWN_TICKS.get());
    }
    public record Tuning(double damageMultiplier, double radius, int cooldownTicks) {
        public Tuning {
            cooldownTicks = Math.max(20, cooldownTicks);
        }
        public double explosionSize() { return radius * 2; }
    }
    private DayBreakConfig() {}
}
