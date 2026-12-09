package com.starfantasy.slashart.event;

import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class ServerStateLifecycle {
    private ServerStateLifecycle() {
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        com.starfantasy.slashart.mechanic.LightWingsFlight.clearRuntimeState();
        com.starfantasy.slashart.mechanic.CinematicArtMotion.clearRuntimeState();
        com.starfantasy.slashart.art.HeavenfallArt.clearRuntimeState();
        com.starfantasy.slashart.art.SakuraEndSuperArt.clearRuntimeState();
        com.starfantasy.slashart.art.DimensionalSlashArt.clearRuntimeState();
        com.starfantasy.slashart.art.JudgementCutArt.clearRuntimeState();
        com.starfantasy.slashart.art.XDriveFinalSuperArt.clearRuntimeState();
        com.starfantasy.slashart.art.XDriveExArt.clearRuntimeState();
        com.starfantasy.slashart.bladeswitch.BladeSwitchHelper.clearRuntimeState();
        com.starfantasy.slashart.entity.StarArrowEntity.clearRuntimeState();
        com.starfantasy.slashart.event.CSASpecialEffectEvents.clearRuntimeState();
        com.starfantasy.slashart.specialeffects.DayBreakHelper.clearRuntimeState();
        com.starfantasy.slashart.specialeffects.BanquetHelper.clearRuntimeState();
        com.starfantasy.slashart.specialeffects.ExplosionSwordHelper.clearRuntimeState();
        com.starfantasy.slashart.specialeffects.FireBladeHelper.clearRuntimeState();
    }
}
