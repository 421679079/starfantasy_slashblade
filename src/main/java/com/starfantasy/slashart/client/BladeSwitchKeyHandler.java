package com.starfantasy.slashart.client;

import com.starfantasy.slashart.client.CSAKeyMappings;
import com.starfantasy.slashart.network.BladeSwitchMessage;
import com.starfantasy.slashart.network.CSANetwork;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade", value={Dist.CLIENT})
public final class BladeSwitchKeyHandler {
    private BladeSwitchKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null) {
            return;
        }
        while (CSAKeyMappings.KEY_SWITCH_BLADE.consumeClick()) {
            if (!(player.getMainHandItem().getItem() instanceof ItemSlashBlade)) continue;
            CSANetwork.INSTANCE.sendToServer((Object)new BladeSwitchMessage());
        }
    }
}
