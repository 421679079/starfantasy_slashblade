package com.starfantasy.slashart.util;

import com.starfantasy.slashart.integration.SlashArtScreenEffects;
import com.starfantasy.slashart.config.AddonConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class StarFantasyScreenShake {
    private static final int IMPACT_HOLD_TICKS = 8;
    private static final int IMPACT_FADE_TICKS = 16;
    private static final float IMPACT_INTENSITY = 0.45F;

    private StarFantasyScreenShake() {
    }

    public static void playImpactShake(LivingEntity source, Vec3 center) {
        if (source == null || center == null || !(source.level() instanceof ServerLevel level)) {
            return;
        }
        AddonConfig.SectorSlashDriveFinalTuning tuning = AddonConfig.sectorSlashDriveFinal();
        for (ServerPlayer player : collectRecipients(source, level, center,
                tuning.syncScreenEffectsToNearbyPlayers(), tuning.screenEffectSyncRange())) {
            SlashArtScreenEffects.impactShake(player, 0, IMPACT_HOLD_TICKS, IMPACT_FADE_TICKS,
                    IMPACT_INTENSITY);
        }
    }

    public static Vec3 effectPosition(LivingEntity source) {
        return source.position().add(0.0D, Math.max(1.0D, source.getBbHeight() * 0.5D), 0.0D);
    }

    public static Iterable<ServerPlayer> collectRecipients(LivingEntity source, ServerLevel level, Vec3 center,
                                                             boolean syncNearbyPlayers, double range) {
        Map<UUID, ServerPlayer> recipients = new LinkedHashMap<>();
        UUID sourceId = source.getUUID();
        if (source instanceof ServerPlayer sourcePlayer) {
            recipients.put(sourceId, sourcePlayer);
        }
        if (syncNearbyPlayers && range > 0.0D) {
            double rangeSqr = range * range;
            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(center) > rangeSqr) {
                    continue;
                }
                recipients.put(player.getUUID(), player);
            }
        }
        return recipients.values();
    }
}
