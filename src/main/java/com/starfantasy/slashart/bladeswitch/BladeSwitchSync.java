package com.starfantasy.slashart.bladeswitch;

import com.starfantasy.slashart.config.BladeSwitchConfig;
import com.starfantasy.slashart.network.BladeSwitchPairsMessage;
import com.starfantasy.slashart.network.CSANetwork;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class BladeSwitchSync {
    @SubscribeEvent public static void onSync(OnDatapackSyncEvent event){
        if(event.getPlayer()==null)sendToAll();
        else CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(event::getPlayer),snapshot());
    }
    public static BladeSwitchPairsMessage snapshot(){return new BladeSwitchPairsMessage(BladeSwitchConfig.customPairs());}
    public static void sendToAll(){CSANetwork.INSTANCE.send(PacketDistributor.ALL.noArg(),snapshot());}
    private BladeSwitchSync(){}
}
