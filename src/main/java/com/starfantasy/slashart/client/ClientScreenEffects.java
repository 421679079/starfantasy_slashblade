package com.starfantasy.slashart.client;

import com.starfantasy.library.network.ScreenEffectMessage;
import com.starfantasy.library.network.ScreenShakeMessage;
import com.starfantasy.library.network.TimeStopMessage;
import com.starfantasy.library.vfx.StarFantasyScreenEffects;
import com.starfantasy.library.vfx.client.ScreenEffectHandler;
import com.starfantasy.library.vfx.client.ScreenShakeHandler;
import com.starfantasy.slashart.config.ClientConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class ClientScreenEffects {
    private static final Map<UUID, Long> radialEndTicks = new HashMap<>();
    public static void receive(ScreenEffectMessage message) {
        if (message.kind() == StarFantasyScreenEffects.CLEAR) radialEndTicks.remove(message.id());
        if (ClientConfig.allowsScreenEffect(message.kind())) ScreenEffectHandler.receive(message);
    }
    public static void receiveShake(ScreenShakeMessage message) {
        if (ClientConfig.screenShake()) ScreenShakeHandler.trigger(message.fadeInTicks(), message.holdTicks(),
                message.fadeOutTicks(), message.intensity(), message.screenTranslation());
    }
    public static void receiveRadial(TimeStopMessage message) {
        if (!ClientConfig.allowsScreenEffect(StarFantasyScreenEffects.CHROMATIC)) return;
        ScreenEffectHandler.receiveTimeStop(message);
        radialEndTicks.put(message.id(), message.startTick() + message.options().durationTicks());
    }
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || radialEndTicks.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) { clearRadialTracking(); return; }
        long now = level.getGameTime();
        radialEndTicks.values().removeIf(end -> end <= now);
        if (!radialEndTicks.isEmpty() && !ClientConfig.allowsScreenEffect(StarFantasyScreenEffects.CHROMATIC)) {
            for (UUID id : radialEndTicks.keySet()) {
                ScreenEffectHandler.receive(new ScreenEffectMessage(level.dimension().location(), id,
                        StarFantasyScreenEffects.CLEAR, now, 0, 0, com.starfantasy.library.vfx.ImpactAlgorithm.HIGHLIGHT));
            }
            clearRadialTracking();
        }
    }

    static void clearRadialTracking() { radialEndTicks.clear(); }

    private ClientScreenEffects() {}
}
