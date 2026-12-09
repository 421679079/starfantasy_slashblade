package com.starfantasy.slashart.config;

import com.starfantasy.slashart.bladeswitch.BladeSwitchPairs;
import com.starfantasy.slashart.bladeswitch.BladeSwitchSync;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BladeSwitchConfig {
    public static final String PATH="starfantasy_slashblade/blade_switch.toml";
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> SWITCH_PAIRS;
    private static volatile List<BladeSwitchPairs.Pair> customPairs=List.of();
    static {
        var builder=new ForgeConfigSpec.Builder();
        builder.push("blade_switch");
        SWITCH_PAIRS=builder.comment(
                "自定义双向切刀配对，格式：\"命名刀ID|命名刀ID\"，配置后允许按快捷键切刀",
                "示例：[\"slashblade:fox_white|slashblade:fox_black\", \"slashblade:yamato|slashblade:muramasa\"]",
                "填写完整命名刀ID，不是物品ID；涉及本模组内置切刀的配对无效")
                .defineListAllowEmpty("switch_pairs",List.of(),value->value instanceof String);
        builder.pop();SPEC=builder.build();
    }
    public static List<BladeSwitchPairs.Pair> customPairs(){return customPairs;}
    public static void refresh(){
        customPairs=BladeSwitchPairs.parseCustomPairs(SWITCH_PAIRS.get());
        var server=ServerLifecycleHooks.getCurrentServer();
        if(server!=null)server.execute(BladeSwitchSync::sendToAll);
    }
    @SubscribeEvent public static void onLoading(ModConfigEvent.Loading event){
        if(event.getConfig().getSpec()==SPEC)refresh();
    }
    @SubscribeEvent public static void onReloading(ModConfigEvent.Reloading event){
        if(event.getConfig().getSpec()==SPEC)refresh();
    }
    private BladeSwitchConfig(){}
}
