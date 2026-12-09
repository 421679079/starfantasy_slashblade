package com.starfantasy.slashart.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class BearTheirNamesConfig {
    public static final String PATH="starfantasy_slashblade/slash_art/defier_thorn.toml";
    public static final double SQUARE_SIZE=6;
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue DAMAGE,SUPER_DAMAGE,SUPER_REQUIRED_RANK,POST_BURST_RANK;
    public static final ForgeConfigSpec.IntValue COOLDOWN,SUPER_COOLDOWN,SUPER_HITS,RECALLED_BUFF_DURATION;
    private static final SwordBuffSetting COMBO_C_EFFECTS,SA_EFFECTS,A4_A5EX_EFFECTS;
    public static final ForgeConfigSpec.BooleanValue DESTROY_TERRAIN;
    static {
        var b=new ForgeConfigSpec.Builder();
        b.comment("此剑以人之名").push("bear_their_names");
        DAMAGE=b.comment("SA的总伤害的攻击力倍率").defineInRange("damage_multiplier",3D,0,9999);
        COOLDOWN=b.comment("SA的冷却时间，单位 tick").defineInRange("cooldown_ticks",160,0,72000);
        b.push("super");
        SUPER_REQUIRED_RANK=b.comment("发动超SA所需的评分值，填0表示无门槛。").defineInRange("super_required_rank",5.5,0.0,999.0);
        POST_BURST_RANK=b.comment("超SA结算后剩余的评分值。").defineInRange("post_burst_rank",0.0,0.0,999.0);
        RECALLED_BUFF_DURATION=b.comment("回收剑影获得的增益效果的持续时间").defineInRange("recalled_buff_duration_ticks",600,0,Integer.MAX_VALUE);
        COMBO_C_EFFECTS=new SwordBuffSetting(b,"combo_c_effects","combo_c产生的剑影提供的效果","minecraft:strength",2);
        SA_EFFECTS=new SwordBuffSetting(b,"sa_effects","SA产生的剑影提供的效果","minecraft:speed",2);
        A4_A5EX_EFFECTS=new SwordBuffSetting(b,"a4_a5ex_effects","a4/a5ex产生的剑影提供的效果","minecraft:regeneration",2);
        SUPER_DAMAGE=b.comment("超 SA 总伤害的攻击力倍率").defineInRange("damage_multiplier",30D,0,9999);
        SUPER_HITS=b.comment("超SA的伤害段数，可用于应对单段限伤。").defineInRange("hit_count",12,1,200);
        SUPER_COOLDOWN=b.comment("超 SA 冷却，单位tick。").defineInRange("cooldown_ticks",200,0,72000);
        DESTROY_TERRAIN=b.comment("超 SA 是否破坏地形").define("destroy_terrain",false);
        b.pop();b.pop();SPEC=b.build();
    }
    public static java.util.List<SwordBuffSetting.Effect> effects(int kind){return (kind==0?A4_A5EX_EFFECTS:kind==1?SA_EFFECTS:COMBO_C_EFFECTS).effects();}
    private BearTheirNamesConfig(){}
}
