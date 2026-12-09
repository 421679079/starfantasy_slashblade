package com.starfantasy.slashart.client;

import com.starfantasy.slashart.client.CSAKeyMappings;
import com.starfantasy.slashart.bladeswitch.BladeSwitchPairs;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade", value={Dist.CLIENT})
public final class BladeSwitchTooltipHandler {
    private static java.util.List<BladeSwitchPairs.Pair> serverPairs=java.util.List.of();
    public static void acceptPairs(java.util.List<BladeSwitchPairs.Pair> pairs){serverPairs=java.util.List.copyOf(pairs);}
    public static void clearPairs(){serverPairs=java.util.List.of();}
    private BladeSwitchTooltipHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        if (!(item instanceof ItemSlashBlade)) {
            return;
        }
        ItemSlashBlade bladeItem = (ItemSlashBlade)item;
        ResourceLocation currentBladeId = bladeItem.getBladeId(stack);
        ResourceLocation targetBladeId = BladeSwitchPairs.resolveTargetBlade(currentBladeId,serverPairs).orElse(null);
        if (targetBladeId == null) {
            return;
        }
        MutableComponent keyName = CSAKeyMappings.KEY_SWITCH_BLADE.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW);
        MutableComponent tooltip = BladeSwitchTooltipHandler.resolveTooltip(targetBladeId, (Component)keyName);
        event.getToolTip().add(tooltip.withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent resolveTooltip(ResourceLocation targetBladeId, Component keyName) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return Component.translatable((String)"tooltip.star_fantasy.switch_blade", (Object[])new Object[]{keyName});
        }
        SlashBladeDefinition definition = (SlashBladeDefinition)SlashBlade.getSlashBladeDefinitionRegistry((Level)level).get(targetBladeId);
        if (definition == null) {
            return Component.translatable((String)"tooltip.star_fantasy.switch_blade", (Object[])new Object[]{keyName});
        }
        MutableComponent targetName = Component.translatable((String)definition.getTranslationKey()).withStyle(ChatFormatting.AQUA);
        return Component.translatable((String)"tooltip.star_fantasy.switch_blade_to", (Object[])new Object[]{keyName, targetName});
    }
}
