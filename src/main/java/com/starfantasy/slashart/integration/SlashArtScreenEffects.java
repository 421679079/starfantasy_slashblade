package com.starfantasy.slashart.integration;

import com.starfantasy.library.vfx.StarFantasyScreenEffects;
import com.starfantasy.library.vfx.ImpactAlgorithm;
import com.starfantasy.library.network.ScreenEffectMessage;
import com.starfantasy.slashart.network.CSANetwork;
import com.starfantasy.slashart.network.SlashArtScreenEffectMessage;
import com.starfantasy.slashart.network.SlashArtImpactShakeMessage;
import com.starfantasy.slashart.network.SlashArtRadialMessage;
import com.starfantasy.library.network.TimeStopMessage;
import com.starfantasy.library.vfx.TimeStopOptions;
import net.minecraftforge.network.PacketDistributor;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.util.StarFantasyScreenShake;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade")
public final class SlashArtScreenEffects {
    private static final int SECTOR_SHATTER_RECOVERY_TICKS = 40;
    private static final int SECTOR_CHROMATIC_TICKS = 60;
    private record ChromaticDelivery(ServerPlayer recipient, UUID effectId) {}
    private static final Map<UUID, List<ChromaticDelivery>> SECTOR_CHROMATIC = new HashMap<>();
    private SlashArtScreenEffects() {}

    public static void send(ServerPlayer player, ScreenEffectMessage effect) {
        CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new SlashArtScreenEffectMessage(effect));
    }

    private static void send(ServerPlayer player, UUID id, int kind, int ticks, float strength) {
        if (player == null || id == null || !Float.isFinite(strength)
                || kind != StarFantasyScreenEffects.CLEAR && (ticks <= 0 || strength <= 0)) return;
        send(player, new ScreenEffectMessage(player.level().dimension().location(), id, kind,
                player.level().getGameTime(), Math.min(StarFantasyScreenEffects.MAX_DURATION, Math.max(0, ticks)),
                Math.min(1, Math.max(0, strength)), ImpactAlgorithm.HIGHLIGHT));
    }

    public static void chromatic(ServerPlayer player, UUID id, float strength, int ticks) {
        send(player, id, StarFantasyScreenEffects.CHROMATIC, ticks, strength);
    }
    public static void impact(ServerPlayer player, UUID id) {
        send(player, id, StarFantasyScreenEffects.IMPACT, 7, 1);
    }
    public static void shatter(ServerPlayer player, UUID id, float strength, int ticks) {
        send(player, id, StarFantasyScreenEffects.SHATTER, ticks, strength);
    }
    public static void clear(ServerPlayer player, UUID id) {
        send(player, id, StarFantasyScreenEffects.CLEAR, 0, 0);
    }
    public static void impactShake(ServerPlayer player, int fadeIn, int hold, int fadeOut, float intensity) {
        CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new SlashArtImpactShakeMessage(
                new com.starfantasy.library.network.ScreenShakeMessage(fadeIn, hold, fadeOut, intensity, true)));
    }
    public static void radial(ServerPlayer player, UUID id, Vec3 center, long startTick, TimeStopOptions options) {
        CSANetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new SlashArtRadialMessage(
                new TimeStopMessage(player.level().dimension().location(), id, center, startTick, options)));
    }

    public static void playSectorSlashDriveFinalControlCombo(LivingEntity user) {
        clearSectorSlashDriveFinalChromatic(user);
        for (ServerPlayer player : recipients(user, StarFantasyScreenShake.effectPosition(user))) {
            shatter(player, UUID.randomUUID(), 1.0F, SECTOR_SHATTER_RECOVERY_TICKS);
            sendSectorChromatic(user, player, 0.06F, SECTOR_CHROMATIC_TICKS);
            impact(player, UUID.randomUUID());
        }
    }

    private static void sendSectorChromatic(LivingEntity user, ServerPlayer player, float strength, int ticks) {
        UUID id = UUID.randomUUID();
        SECTOR_CHROMATIC.computeIfAbsent(user.getUUID(), ignored -> new ArrayList<>()).add(new ChromaticDelivery(player, id));
        chromatic(player, id, strength, ticks);
    }

    public static void clearSectorSlashDriveFinalChromatic(LivingEntity user) {
        List<ChromaticDelivery> deliveries = SECTOR_CHROMATIC.remove(user.getUUID());
        if (deliveries == null) return;
        for (ChromaticDelivery delivery : deliveries) {
            clear(delivery.recipient(), delivery.effectId());
        }
    }

    @SubscribeEvent public static void onDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide()) clearSectorSlashDriveFinalChromatic(event.getEntity());
    }
    @SubscribeEvent public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        clearSectorSlashDriveFinalChromatic(event.getEntity());
    }
    @SubscribeEvent public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        clearSectorSlashDriveFinalChromatic(event.getEntity());
    }
    @SubscribeEvent public static void onServerStopped(ServerStoppedEvent event) { SECTOR_CHROMATIC.clear(); }

    public static void playSectorSlashDriveFinalBurstImpact(LivingEntity user) {
        for (ServerPlayer player : recipients(user, StarFantasyScreenShake.effectPosition(user))) {
            impact(player, UUID.randomUUID());
        }
    }

    public static void playDimensionalSlashExBlackHoleChromatic(LivingEntity user, Vec3 pos, int lifetimeTicks, double strength) {
        if (!Double.isFinite(strength) || strength <= 0) return;
        for (ServerPlayer player : recipients(user, pos)) {
            chromatic(player, UUID.randomUUID(), (float)Math.min(1, strength), Math.max(1, lifetimeTicks) + 8);
        }
    }

    private static Iterable<ServerPlayer> recipients(LivingEntity source, Vec3 center) {
        if (!(source.level() instanceof ServerLevel level)) return java.util.List.of();
        var tuning = AddonConfig.sectorSlashDriveFinal();
        return StarFantasyScreenShake.collectRecipients(source, level, center,
                tuning.syncScreenEffectsToNearbyPlayers(), tuning.screenEffectSyncRange());
    }
}
