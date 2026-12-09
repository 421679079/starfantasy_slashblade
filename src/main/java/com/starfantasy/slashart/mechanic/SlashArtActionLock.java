package com.starfantasy.slashart.mechanic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class SlashArtActionLock {
    private static final int SWORD_ATTACK_LOCK_TICKS = 6;
    private static final String UNTIL = "star_fantasy.slash_art.action_lock_until";
    private SlashArtActionLock() {}

    public static void startActionLock(ServerPlayer player) {
        startActionLock(player, SWORD_ATTACK_LOCK_TICKS);
    }

    public static void startActionLock(ServerPlayer player, int ticks) {
        player.getPersistentData().putLong(UNTIL, player.serverLevel().getGameTime() + ticks);
    }

    public static boolean isActionLocked(ServerPlayer player) {
        if (player.getPersistentData().getLong(UNTIL) > player.serverLevel().getGameTime()) return true;
        clear(player);
        return false;
    }

    public static void clear(LivingEntity entity) { entity.getPersistentData().remove(UNTIL); }
}
