package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class HeavenfallConfig {
    public static final String PATH = "starfantasy_slashblade/slash_art/everbright_polestar.toml";
    public static final ForgeConfigSpec SPEC;
    public static final double PULL_RADIUS = 10.0;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_MULTIPLIER, SLASH_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue SUPER_REQUIRED_RANK, POST_BURST_RANK, SUPER_BURST_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue SUPER_BURST_HIT_COUNT, SUPER_COOLDOWN_TICKS;
    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.comment("星辉破界而来").push("heavenfall");
        SLASH_DAMAGE_MULTIPLIER = builder.comment("斩击的攻击力倍率。")
                .defineInRange("slash_damage_multiplier", 1.0, 0.0, 999.0);
        DAMAGE_MULTIPLIER = builder.comment("次元斩的攻击力倍率。")
                .defineInRange("damage_multiplier", 4.8, 0.0, 999.0);
        COOLDOWN_TICKS = builder.comment("SA的冷却时间")
                .defineInRange("cooldown_ticks", 120, 0, Integer.MAX_VALUE);
        builder.push("super");
        SUPER_REQUIRED_RANK = builder.comment("发动超SA所需的评分值，填0表示无门槛。")
                .defineInRange("super_required_rank", 5.5, 0.0, 999.0);
        POST_BURST_RANK = builder.comment("超SA结算后剩余的评分值。")
                .defineInRange("post_burst_rank", 0.0, 0.0, 999.0);
        SUPER_BURST_DAMAGE_MULTIPLIER = builder.comment("超 SA 的攻击力倍率。")
                .defineInRange("super_burst_damage_multiplier", 30.0, 0.0, 9999.0);
        SUPER_BURST_HIT_COUNT = builder.comment("超SA的伤害段数，可用于应对单段限伤。")
                .defineInRange("super_burst_hit_count", 12, 1, 200);
        SUPER_COOLDOWN_TICKS = builder.comment("超SA的冷却时间")
                .defineInRange("super_cooldown_ticks", 200, 0, 24000);
        builder.pop(2); SPEC = builder.build();
    }
    public static Tuning snapshot() {
        return new Tuning(PULL_RADIUS, DAMAGE_MULTIPLIER.get(), SLASH_DAMAGE_MULTIPLIER.get(), COOLDOWN_TICKS.get());
    }
    public static SuperTuning superSnapshot() {
        return new SuperTuning(SUPER_REQUIRED_RANK.get(), POST_BURST_RANK.get(),
                SUPER_BURST_DAMAGE_MULTIPLIER.get(), SUPER_BURST_HIT_COUNT.get(), SUPER_COOLDOWN_TICKS.get());
    }
    public record SuperTuning(double superRequiredRank, double postBurstRank,
                              double superBurstDamageMultiplier, int superBurstHitCount, int superCooldownTicks) {}
    public record Tuning(double pullRadius, double damageMultiplier, double slashDamageMultiplier, int cooldownTicks) {
        public Tuning {
            pullRadius = Math.max(.1, Math.min(20, pullRadius));
            damageMultiplier = Math.max(0, damageMultiplier);
            slashDamageMultiplier = Math.max(0, slashDamageMultiplier);
            cooldownTicks = Math.max(0, cooldownTicks);
        }
    }
    private HeavenfallConfig() {}
}
