package com.starfantasy.slashart.bladeswitch;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public final class BladeSwitchHelper {
    private static final int SWITCH_COOLDOWN_TICKS = 20;
    private static final Map<UUID, Long> SWITCH_COOLDOWNS = new HashMap<UUID, Long>();

    public static void clearRuntimeState() {
        SWITCH_COOLDOWNS.clear();
    }

    private BladeSwitchHelper() {
    }

    public static void trySwitch(ServerPlayer player) {
        ItemStack currentBlade = player.getMainHandItem();
        Item item = currentBlade.getItem();
        if (!(item instanceof ItemSlashBlade)) {
            return;
        }
        ItemSlashBlade bladeItem = (ItemSlashBlade)item;
        long gameTime = player.serverLevel().getGameTime();
        UUID playerId = player.getUUID();
        long readyAt = SWITCH_COOLDOWNS.getOrDefault(playerId, 0L);
        if (readyAt > gameTime) {
            return;
        }
        SWITCH_COOLDOWNS.remove(playerId);
        ResourceLocation currentBladeId = bladeItem.getBladeId(currentBlade);
        ResourceLocation targetBladeId = BladeSwitchPairs.resolveTargetBlade(currentBladeId).orElse(null);
        if (targetBladeId == null) {
            return;
        }
        Registry bladeRegistry = SlashBlade.getSlashBladeDefinitionRegistry((Level)player.level());
        if (!bladeRegistry.containsKey(targetBladeId)) {
            StarFantasySlashArtMod.LOGGER.warn("Unknown blade_switch target: {}", targetBladeId);
            return;
        }
        SlashBladeDefinition targetDefinition = (SlashBladeDefinition)bladeRegistry.get(targetBladeId);
        if (targetDefinition == null) {
            StarFantasySlashArtMod.LOGGER.warn("\u672a\u627e\u5230\u5207\u5200\u76ee\u6807\u5b9a\u4e49\uff1a{}", (Object)targetBladeId);
            return;
        }
        ItemStack switchedBlade = targetDefinition.getBlade();
        if (switchedBlade.isEmpty()) {
            return;
        }
        BladeSwitchHelper.preserveRuntimeState(currentBlade, switchedBlade);
        player.setItemInHand(InteractionHand.MAIN_HAND, switchedBlade);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        SWITCH_COOLDOWNS.put(playerId, gameTime + 20L);
    }

    public static void clearCooldown(UUID playerId) {
        SWITCH_COOLDOWNS.remove(playerId);
    }

    private static void preserveRuntimeState(ItemStack sourceBlade, ItemStack targetBlade) {
        BladeSwitchHelper.copyNonBladeTags(sourceBlade, targetBlade);
        BladeSwitchHelper.copyEnchantments(sourceBlade, targetBlade);
        ISlashBladeState sourceState = sourceBlade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        ISlashBladeState targetState = targetBlade.getCapability(ItemSlashBlade.BLADESTATE).resolve().orElse(null);
        if (sourceState == null || targetState == null) {
            return;
        }
        targetState.setProudSoulCount(sourceState.getProudSoulCount());
        targetState.setKillCount(sourceState.getKillCount());
        targetState.setRefine(sourceState.getRefine());
        targetState.setBroken(sourceState.isBroken());
        targetState.setSealed(sourceState.isSealed());
        targetState.setAttackAmplifier(sourceState.getAttackAmplifier());
        int sourceMaxDamage = Math.max(1, sourceState.getMaxDamage());
        int targetMaxDamage = Math.max(1, targetState.getMaxDamage());
        int convertedDamage = Mth.clamp((int)Math.round((float)sourceState.getDamage() / (float)sourceMaxDamage * (float)targetMaxDamage), (int)0, (int)targetMaxDamage);
        targetState.setDamage(convertedDamage);
        targetBlade.getOrCreateTag().put("bladeState", (Tag)targetState.serializeNBT());
        targetBlade.setCount(sourceBlade.getCount());
    }

    private static void copyNonBladeTags(ItemStack sourceBlade, ItemStack targetBlade) {
        CompoundTag sourceTag = sourceBlade.getTag();
        if (sourceTag == null) {
            return;
        }
        CompoundTag targetTag = targetBlade.getOrCreateTag();
        for (String key : sourceTag.getAllKeys()) {
            Tag tag;
            if ("bladeState".equals(key) || "Enchantments".equals(key) || "StoredEnchantments".equals(key) || (tag = sourceTag.get(key)) == null) continue;
            targetTag.put(key, tag.copy());
        }
    }

    private static void copyEnchantments(ItemStack sourceBlade, ItemStack targetBlade) {
        Map enchantments = EnchantmentHelper.getEnchantments((ItemStack)sourceBlade);
        targetBlade.removeTagKey("Enchantments");
        targetBlade.removeTagKey("StoredEnchantments");
        EnchantmentHelper.setEnchantments((Map)enchantments, (ItemStack)targetBlade);
    }
}
