package com.starfantasy.slashart.client;

import com.starfantasy.slashart.config.ClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", value = Dist.CLIENT)
public final class DimensionalSlashScreenShakeHandler {
    private static final int MAX_PROFILE_TICKS = 1200;
    private static final int MAX_ACTIVE_SHAKES = 8;
    private static final float MAX_COMBINED_INTENSITY = 2.5F;
    private static final List<ActiveShake> ACTIVE_SHAKES = new ArrayList<>();

    private DimensionalSlashScreenShakeHandler() {
    }

    public static void clear() {
        ACTIVE_SHAKES.clear();
    }

    public static void trigger(int durationTicks) {
        trigger(0, 0, durationTicks, Math.max(0.0F, durationTicks / 20.0F));
    }

    public static void trigger(int fadeInTicks, int holdTicks, int fadeOutTicks, float intensity) {
        if (!ClientConfig.screenShake()) return;
        int safeFadeIn = Math.max(0, fadeInTicks);
        int safeHold = Math.max(0, holdTicks);
        int safeFadeOut = Math.max(0, fadeOutTicks);
        int totalTicks = safeFadeIn + safeHold + safeFadeOut;
        if (totalTicks <= 0 || intensity <= 0.0F) {
            return;
        }
        if (totalTicks > MAX_PROFILE_TICKS) {
            int overflow = totalTicks - MAX_PROFILE_TICKS;
            int trimmed = Math.min(overflow, safeFadeOut);
            safeFadeOut -= trimmed;
            overflow -= trimmed;
            trimmed = Math.min(overflow, safeHold);
            safeHold -= trimmed;
            overflow -= trimmed;
            safeFadeIn = Math.max(0, safeFadeIn - overflow);
        }
        if (ACTIVE_SHAKES.size() >= MAX_ACTIVE_SHAKES) {
            ACTIVE_SHAKES.remove(0);
        }
        ACTIVE_SHAKES.add(new ActiveShake(safeFadeIn, safeHold, safeFadeOut, intensity));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE_SHAKES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isPaused() || minecraft.player == null) {
            return;
        }
        Iterator<ActiveShake> iterator = ACTIVE_SHAKES.iterator();
        while (iterator.hasNext()) {
            ActiveShake shake = iterator.next();
            shake.ageTicks++;
            if (shake.ageTicks >= shake.totalTicks()) {
                iterator.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (ACTIVE_SHAKES.isEmpty()) {
            return;
        }

        float combinedIntensity = 0.0F;
        for (ActiveShake shake : ACTIVE_SHAKES) {
            combinedIntensity += shake.intensity * shake.envelope(event.getPartialTick());
        }
        float strength = 5.0F * Math.min(combinedIntensity, MAX_COMBINED_INTENSITY);
        long gameTime = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0L;
        float tickOffset = (float)((double)(gameTime % 20L) + event.getPartialTick());
        float yawOffset = (float)Math.sin(tickOffset * 2.8F) * strength;
        float pitchOffset = (float)Math.cos(tickOffset * 3.6F) * strength * 0.65F;
        float rollOffset = (float)Math.sin(tickOffset * 4.2F) * strength * 0.45F;
        event.setYaw(event.getYaw() + yawOffset);
        event.setPitch(event.getPitch() + pitchOffset);
        event.setRoll(event.getRoll() + rollOffset);
    }

    private static final class ActiveShake {
        private final int fadeInTicks;
        private final int holdTicks;
        private final int fadeOutTicks;
        private final float intensity;
        private int ageTicks;

        private ActiveShake(int fadeInTicks, int holdTicks, int fadeOutTicks, float intensity) {
            this.fadeInTicks = fadeInTicks;
            this.holdTicks = holdTicks;
            this.fadeOutTicks = fadeOutTicks;
            this.intensity = intensity;
        }

        private int totalTicks() {
            return this.fadeInTicks + this.holdTicks + this.fadeOutTicks;
        }

        private float envelope(double partialTick) {
            double age = this.ageTicks + partialTick;
            if (this.fadeInTicks > 0 && age < this.fadeInTicks) {
                return (float) Math.max(0.0D, Math.min(1.0D, age / this.fadeInTicks));
            }
            age -= this.fadeInTicks;
            if (age < this.holdTicks) {
                return 1.0F;
            }
            age -= this.holdTicks;
            if (this.fadeOutTicks <= 0) {
                return 0.0F;
            }
            return (float) Math.max(0.0D, Math.min(1.0D, 1.0D - age / this.fadeOutTicks));
        }
    }
}
