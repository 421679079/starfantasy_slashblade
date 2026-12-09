package com.starfantasy.slashart.client;

import com.starfantasy.slashart.art.XDriveExArt;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class XDriveExMovement {
    private XDriveExMovement() {}

    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent event) {
        if (!XDriveExArt.isMovementLimited(event.getEntity())) return;
        event.getInput().jumping = false;
    }
}
