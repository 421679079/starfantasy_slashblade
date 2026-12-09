package com.starfantasy.slashart.config;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CarveMyFormsConfig {
    public static final String PATH="starfantasy_slashblade/special_effect/defier_thorn.toml";
    public static final List<Double> DEFAULT_DAMAGE=List.of(1D,2D,8D);
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Number>> RECALL_DAMAGE;
    public static final ForgeConfigSpec.IntValue SWORD_DURATION,REQUIRED_LEVEL;
    private static final SwordBuffSetting COMBO_C_EFFECTS,SA_EFFECTS,A4_A5EX_EFFECTS;
    static {
        var b=new ForgeConfigSpec.Builder();
        b.comment("以剑奉读此生").push("carve_my_forms");
        REQUIRED_LEVEL=b.comment("发动效果所需的玩家等级").defineInRange("required_level",52,0,1000);
        SWORD_DURATION=b.comment("剑影的持续时间").defineInRange("sword_duration_ticks",400,1,Integer.MAX_VALUE);
        COMBO_C_EFFECTS=new SwordBuffSetting(b,"combo_c_effects","combo_c产生的剑影提供的效果","minecraft:strength",1);
        SA_EFFECTS=new SwordBuffSetting(b,"sa_effects","SA产生的剑影提供的效果","minecraft:speed",1);
        A4_A5EX_EFFECTS=new SwordBuffSetting(b,"a4_a5ex_effects","a4/a5ex产生的剑影提供的效果","minecraft:regeneration",1);
        RECALL_DAMAGE=b.comment("回收1/2/3把剑时强化下落斩的攻击力倍率")
            .defineList("recall_damage_multipliers",DEFAULT_DAMAGE,CarveMyFormsConfig::validDamage);
        b.pop();SPEC=b.build();
    }
    private static boolean validDamage(Object value){return value instanceof Number n&&Double.isFinite(n.doubleValue())&&n.doubleValue()>=0&&n.doubleValue()<=9999;}
    public static double recallSize(int count){return switch(count){case 1->2;case 2->3;default->6;};}
    public static double recallDamage(int count){return damageAt(RECALL_DAMAGE.get(),count);}
    public static List<SwordBuffSetting.Effect> effects(int kind){return (kind==0?A4_A5EX_EFFECTS:kind==1?SA_EFFECTS:COMBO_C_EFFECTS).effects();}
    public static double damageAt(List<? extends Number> values,int count){
        int i=Math.max(0,Math.min(2,count-1));
        return values!=null&&i<values.size()&&validDamage(values.get(i))?values.get(i).doubleValue():DEFAULT_DAMAGE.get(i);
    }
    private CarveMyFormsConfig(){}
}
