package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

final class BanquetSettings {
    final ForgeConfigSpec.IntValue requiredLevel, cooldownTicks, effectDurationTicks;
    final ForgeConfigSpec.DoubleValue damageMultiplier;
    private final SwordBuffSetting hitEffects;

    BanquetSettings(ForgeConfigSpec.Builder builder, int defaultCooldown, int slowLevel) {
        requiredLevel = builder.comment("发动效果所需的玩家等级").defineInRange("required_level", 30, 0, 1000);
        damageMultiplier = builder.comment("追击的攻击力倍率").defineInRange("damage_multiplier", 3.0, 0.0, 9999.0);
        cooldownTicks = builder.comment("触发间隔（tick）").defineInRange("cooldown_ticks", defaultCooldown, 0, 72000);
        hitEffects = new SwordBuffSetting(builder,"hit_effects","命中时为敌人施加的效果","minecraft:slowness", slowLevel,
                "列表格式参考：[\"minecraft:slow:1\", \"minecraft:weakness:2\"]，允许多效果，允许为空");
        effectDurationTicks = builder.comment("附加效果的持续时间(tick)").defineInRange("effect_duration_ticks",100,0,Integer.MAX_VALUE);
    }

    SpecialEffectConfig.BanquetTuning snapshot() {
        return new SpecialEffectConfig.BanquetTuning(requiredLevel.get(), damageMultiplier.get(), cooldownTicks.get(),
                hitEffects.effects(), effectDurationTicks.get());
    }
}
