package com.starfantasy.slashart.mechanic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class SlashArtCooldownHelper {
    private static final String ROOT_TAG = "StarFantasySlashArtCooldown";
    private static final String READY_AT_TAG = "ReadyAt";
    private static final String DURATION_TAG = "Duration";

    private SlashArtCooldownHelper() {
    }

    public static boolean hasActiveCooldown(ItemStack blade, long gameTime) {
        return SlashArtCooldownHelper.getCooldown(blade, gameTime) != null;
    }

    public static SlashArtCooldownState getCooldown(ItemStack blade, long gameTime) {
        if (blade.isEmpty()) {
            return null;
        }
        CompoundTag tag = blade.getTag();
        if (tag == null || !tag.contains(ROOT_TAG)) {
            return null;
        }
        CompoundTag cooldownTag = tag.getCompound(ROOT_TAG);
        long readyAt = cooldownTag.getLong(READY_AT_TAG);
        int durationTicks = cooldownTag.getInt(DURATION_TAG);
        if (readyAt <= gameTime || durationTicks <= 0) {
            SlashArtCooldownHelper.clearCooldown(blade);
            return null;
        }
        return new SlashArtCooldownState(readyAt, durationTicks);
    }

    public static int getRemainingTicks(ItemStack blade, long gameTime) {
        SlashArtCooldownState cooldownState = SlashArtCooldownHelper.getCooldown(blade, gameTime);
        return cooldownState == null ? 0 : cooldownState.remainingTicks(gameTime);
    }

    public static float getRemainingRatio(ItemStack blade, long gameTime) {
        SlashArtCooldownState cooldownState = SlashArtCooldownHelper.getCooldown(blade, gameTime);
        return cooldownState == null ? 0.0f : cooldownState.remainingRatio(gameTime);
    }

    public static void setCooldown(ItemStack blade, long readyAt, int durationTicks) {
        if (blade.isEmpty() || durationTicks <= 0) {
            SlashArtCooldownHelper.clearCooldown(blade);
            return;
        }
        CompoundTag cooldownTag = blade.getOrCreateTagElement(ROOT_TAG);
        cooldownTag.putLong(READY_AT_TAG, readyAt);
        cooldownTag.putInt(DURATION_TAG, durationTicks);
    }

    public static void clearCooldown(ItemStack blade) {
        CompoundTag tag = blade.getTag();
        if (tag == null) {
            return;
        }
        tag.remove(ROOT_TAG);
        if (tag.isEmpty()) {
            blade.setTag(null);
        }
    }

    public record SlashArtCooldownState(long readyAt, int durationTicks) {
        public int remainingTicks(long gameTime) {
            return (int)Math.max(0L, this.readyAt - gameTime);
        }

        public float remainingRatio(long gameTime) {
            if (this.durationTicks <= 0) {
                return 0.0f;
            }
            return Math.min(1.0f, (float)this.remainingTicks(gameTime) / (float)this.durationTicks);
        }
    }
}
