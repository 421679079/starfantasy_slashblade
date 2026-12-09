package com.starfantasy.slashart.art;

import com.starfantasy.slashart.StarFantasySlashArtMod;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.entity.CurtainBlackHoleEntity;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.SlashArtRankHelper;
import com.starfantasy.slashart.registry.CSAComboRegistry;
import com.starfantasy.slashart.util.ShimmeringText;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.item.SwordType;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class FinalArt extends SlashArts {
    public static final ResourceLocation ID = StarFantasySlashArtMod.id("final_art");
    private static final int LONG_CHARGE_TICKS = 40;

    public FinalArt() {
        super(user -> selectCombo(user, false));
        setComboStateJust(user -> selectCombo(user, true));
        setComboStateSuper(user -> selectCombo(user, false));
    }

    private static ResourceLocation selectCombo(LivingEntity user, boolean just) {
        if (user instanceof ServerPlayer player && player.isUsingItem()
                && player.getTicksUsingItem() >= LONG_CHARGE_TICKS && canCast(player, player.getUseItem())) {
            return CSAComboRegistry.CURTAIN_COLLAPSE.getId();
        }
        return just ? DimensionalSlashArt.activateExJust(user) : DimensionalSlashArt.activateEx(user);
    }

    private static boolean canCast(ServerPlayer player, ItemStack blade) {
        return player.isAlive() && !player.isSpectator() && blade == player.getMainHandItem()
                && blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> ID.equals(state.getSlashArtsKey())
                        && !state.isSealed() && !state.isBroken()).orElse(false)
                && SwordType.from(blade).contains(SwordType.ENCHANTED)
                && !DimensionalSlashArt.shouldBlockAirborneCast(player, ID)
                && !SlashArtCooldownHelper.hasActiveCooldown(blade, player.level().getGameTime())
                && SlashArtRankHelper.getDisplayedRankLevel(player) + 1.0E-6 >= AddonConfig.finalArt().superRequiredRank();
    }

    public static void releaseBlackHole(LivingEntity user) {
        if (!(user instanceof ServerPlayer player)) return;
        ItemStack blade = player.getMainHandItem();
        if (!canCast(player, blade)) return;
        var tuning = AddonConfig.finalArt();
        double damage = DimensionalSlashArt.resolveScaledDamage(player, tuning.superTotalDamage());
        if (!CurtainBlackHoleEntity.open(player, damage, tuning.superHitCount())) return;
        blade.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state ->
                state.synchronizeComboSeq(player, DimensionalSlashArt.normalJudgementCutCombo(player, false)));
        SlashArtRankHelper.setDisplayedRankLevel(player, 0);
        int cooldown = tuning.superCooldownTicks() * 2;
        SlashArtCooldownHelper.setCooldown(blade, player.level().getGameTime() + cooldown, cooldown);
    }

    @Override
    public Component getDescription() {
        return ShimmeringText.banquet(super.getDescription());
    }
}
