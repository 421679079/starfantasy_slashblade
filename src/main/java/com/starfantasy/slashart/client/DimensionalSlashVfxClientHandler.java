package com.starfantasy.slashart.client;

import com.starfantasy.slashart.client.particle.DimensionSlashEmitterParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class DimensionalSlashVfxClientHandler {
    private DimensionalSlashVfxClientHandler() {
    }

    public static void spawn(double x, double y, double z, float yawDegrees, int lifetimeTicks, int color) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        minecraft.particleEngine.add(new DimensionSlashEmitterParticle(level, x, y, z, yawDegrees, lifetimeTicks, color));
    }
}
