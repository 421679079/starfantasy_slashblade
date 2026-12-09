package com.starfantasy.slashart.event;

import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import java.util.Locale;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade", value={Dist.CLIENT})
public final class CSAClientEvents {
    private CSAClientEvents() {
    }

    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
        if (!VanillaGuiOverlay.HOTBAR.type().equals((Object)event.getOverlay())) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        long gameTime = minecraft.player.level().getGameTime();
        GuiGraphics guiGraphics = event.getGuiGraphics();
        int left = event.getWindow().getGuiScaledWidth() / 2 - 91;
        int top = event.getWindow().getGuiScaledHeight() - 22;
        for (int slot = 0; slot < 9; ++slot) {
            CSAClientEvents.renderCooldownOverlay(guiGraphics, (ItemStack)minecraft.player.getInventory().items.get(slot), left + 3 + slot * 20, top + 3, gameTime);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!SlashArtEvents.isManagedBlade(stack)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        int remainingTicks = SlashArtCooldownHelper.getRemainingTicks(stack, minecraft.level.getGameTime());
        if (remainingTicks <= 0) {
            return;
        }
        event.getToolTip().add(Component.translatable((String)"tooltip.star_fantasy.slash_art_cooldown", (Object[])new Object[]{CSAClientEvents.formatCooldownSeconds(remainingTicks)}).withStyle(ChatFormatting.RED));
    }

    private static void renderCooldownOverlay(GuiGraphics guiGraphics, ItemStack stack, int x, int y, long gameTime) {
        if (!SlashArtEvents.isManagedBlade(stack)) {
            return;
        }
        float ratio = SlashArtCooldownHelper.getRemainingRatio(stack, gameTime);
        if (ratio <= 0.0f) {
            return;
        }
        int fillHeight = Mth.ceil((float)(16.0f * ratio));
        if (fillHeight <= 0) {
            return;
        }
        int fillTop = y + 16 - fillHeight;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0f, 0.0f, 200.0f);
        guiGraphics.fill(x, fillTop, x + 16, y + 16, -1442840576);
        guiGraphics.pose().popPose();
    }

    private static String formatCooldownSeconds(int remainingTicks) {
        return String.format(Locale.ROOT, "%.1f", (double)remainingTicks / 20.0);
    }
}
