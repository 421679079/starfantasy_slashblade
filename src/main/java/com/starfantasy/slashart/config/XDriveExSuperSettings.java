package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class XDriveExSuperSettings {
    private final ForgeConfigSpec.IntValue cooldown, hits;
    private final ForgeConfigSpec.DoubleValue rank, remaining, damage;
    public XDriveExSuperSettings(ForgeConfigSpec.Builder b) {
        cooldown = b.comment("超SA的冷却时间。").defineInRange("cooldown_ticks", 100, 0, 24000);
        rank = b.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank", 5.5, 0, 999);
        remaining = b.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank", 0.0, 0, 999);
        damage = b.comment("超SA的攻击力倍率").defineInRange("burst_total_damage_multiplier", 30.0, 0, 9999);
        hits = b.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("burst_hit_count", 12, 1, 200);
    }
    public Tuning snapshot() { return new Tuning(cooldown.get(), rank.get(), remaining.get(), damage.get(), hits.get(), 20); }
    public record Tuning(int cooldownTicks, double superRequiredRank, double postBurstRank,
                         double burstTotalDamageMultiplier, int burstHitCount, double burstRadius) {}
}
