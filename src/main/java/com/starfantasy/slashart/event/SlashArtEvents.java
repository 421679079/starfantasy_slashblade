package com.starfantasy.slashart.event;

import com.starfantasy.slashart.art.CircleSlashArt;
import com.starfantasy.slashart.art.DimensionalSlashArt;
import com.starfantasy.slashart.art.JudgementCutArt;
import com.starfantasy.slashart.art.SectorSlashDriveArt;
import com.starfantasy.slashart.art.SectorSlashDriveFinalArt;
import com.starfantasy.slashart.art.SwordAttackArt;
import com.starfantasy.slashart.art.XDriveFinalSuperArt;
import com.starfantasy.slashart.art.XDriveExArt;
import com.starfantasy.slashart.art.HeavenfallArt;
import com.starfantasy.slashart.art.SakuraEndArt;
import com.starfantasy.slashart.bladeswitch.BladeSwitchHelper;
import com.starfantasy.slashart.config.AddonConfig;
import com.starfantasy.slashart.mechanic.SlashArtCooldownHelper;
import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.SlashArtsRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="starfantasy_slashblade")
public final class SlashArtEvents {
    private SlashArtEvents() {
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        com.starfantasy.slashart.mechanic.SlashArtActionLock.clear(event.getEntity());
        JudgementCutArt.clearRecastState((LivingEntity)event.getEntity());
        DimensionalSlashArt.clearRecastState((LivingEntity)event.getEntity());
        DimensionalSlashArt.clearActivation((LivingEntity)event.getEntity(), true);
        XDriveFinalSuperArt.finish(event.getEntity(), false);
        SectorSlashDriveFinalArt.clearActivation(event.getEntity(), true);
        CinematicArtMotion.stop(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        com.starfantasy.slashart.mechanic.SlashArtActionLock.clear(event.getEntity());
        JudgementCutArt.clearRecastState((LivingEntity)event.getEntity());
        DimensionalSlashArt.clearRecastState((LivingEntity)event.getEntity());
        DimensionalSlashArt.clearActivation((LivingEntity)event.getEntity(), true);
        XDriveFinalSuperArt.finish(event.getEntity(), false);
        SectorSlashDriveFinalArt.clearActivation(event.getEntity(), true);
        CinematicArtMotion.stop(event.getEntity());
        BladeSwitchHelper.clearCooldown(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onTravelToDimension(net.minecraftforge.event.entity.EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof LivingEntity user && !user.level().isClientSide()) {
            DimensionalSlashArt.clearActivation(user, true);
            XDriveFinalSuperArt.finish(user, false);
            SectorSlashDriveFinalArt.clearActivation(user, true);
            CinematicArtMotion.stop(user);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onChargeActionCooldownCheck(SlashBladeEvent.ChargeActionEvent event) {
        LivingEntity livingEntity = event.getEntityLiving();
        if (DimensionalSlashArt.shouldBlockAirborneCast(livingEntity, event.getSlashBladeState().getSlashArtsKey())
                || SakuraEndArt.shouldBlockAirborneCast(livingEntity, event.getSlashBladeState().getSlashArtsKey())) {
            event.setCanceled(true);
            return;
        }
        if (XDriveExArt.ART_ID.equals(event.getSlashBladeState().getSlashArtsKey())
                && (!livingEntity.onGround() || XDriveExArt.isActive(livingEntity))) {
            event.setCanceled(true);
            return;
        }
        if (!(livingEntity instanceof Player)) {
            return;
        }
        Player player = (Player)livingEntity;
        ItemStack blade = SlashArtEvents.resolveSlashArtBlade(player);
        if (!isManagedBlade(blade) || !SlashArtCooldownHelper.hasActiveCooldown(blade, player.level().getGameTime())) {
            return;
        }
        event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onPerformSlashArtApplyCooldown(SlashBladeEvent.PerformSlashArtEvent event) {
        LivingEntity livingEntity;
        if (event.isCanceled() || ComboStateRegistry.NONE.getId().equals((Object)event.getComboState()) || !((livingEntity = event.getEntityLiving()) instanceof Player)) {
            return;
        }
        Player player = (Player)livingEntity;
        ItemStack blade = SlashArtEvents.resolveSlashArtBlade(player);
        if (!isManagedBlade(blade)) {
            return;
        }
        if (HeavenfallArt.ART_ID.equals(event.getSlashBladeState().getSlashArtsKey()) || com.starfantasy.slashart.art.BearTheirNames.ID.equals(event.getSlashBladeState().getSlashArtsKey())) return;
        if (com.starfantasy.slashart.art.XDriveExSuperArt.ID.equals(event.getSlashBladeState().getSlashArtsKey())
                && com.starfantasy.slashart.mechanic.CinematicArtMotion.X_DRIVE_WINDUP.id().equals(event.getComboState())) return;
        if (new ResourceLocation("star_fantasy","x_drive_final").equals(event.getSlashBladeState().getSlashArtsKey())
                && com.starfantasy.slashart.registry.CSAComboRegistry.X_DRIVE_FINAL_SUPER_ENTRY.getId().equals(event.getComboState())) return;
        if (com.starfantasy.slashart.registry.CSAComboRegistry.CURTAIN_COLLAPSE.getId().equals(event.getComboState())) return;
        if (JudgementCutArt.shouldDeferCooldown(player, blade) || DimensionalSlashArt.shouldDeferCooldown(player, blade)) {
            return;
        }
        SlashArtEvents.applySlashArtCooldown(player, blade);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.isRemoved() || !event.player.isAlive()) {
            return;
        }
        CircleSlashArt.tickActiveCircleSlash((LivingEntity)event.player);
        DimensionalSlashArt.tickActiveDimensionalSlash((LivingEntity)event.player);
        XDriveFinalSuperArt.tickActiveSuper((LivingEntity)event.player);
        SectorSlashDriveArt.tickActiveSectorSlashDrive((LivingEntity)event.player);
        SectorSlashDriveFinalArt.tickActiveSectorSlashDriveFinal((LivingEntity)event.player);
        SwordAttackArt.tickActiveSwordAttack((LivingEntity)event.player);
        JudgementCutArt.tickRecastWindow(event.player);
        DimensionalSlashArt.tickRecastWindow(event.player);
    }

    private static int resolveSlashArtCooldownTicks(ResourceLocation slashArtId) {
        return AddonConfig.findSlashArtCooldownTicks(slashArtId).orElse(0);
    }

    public static boolean tryBlockSlashArtRelease(Player player, ItemStack blade, int elapsed) {
        if (elapsed <= 2) {
            return false;
        }
        ResourceLocation slashArtId = blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getSlashArtsKey()).orElse(null);
        if (slashArtId == null || SlashArtsRegistry.NONE.getId().equals((Object)slashArtId)) {
            return false;
        }
        if (XDriveExArt.ART_ID.equals(slashArtId) && !player.onGround()) return true;
        if (DimensionalSlashArt.shouldBlockAirborneCast(player, slashArtId)) return true;
        if (SakuraEndArt.shouldBlockAirborneCast(player, slashArtId)) return true;
        return isManagedBlade(blade) && SlashArtCooldownHelper.hasActiveCooldown(blade, player.level().getGameTime());
    }

    public static void applySlashArtCooldown(Player player, ItemStack blade) {
        if (!isManagedBlade(blade)) return;
        int cooldownTicks;
        if (XDriveFinalSuperArt.isSuperActive(player)) {
            cooldownTicks = AddonConfig.xDriveFinalSuper().superCooldownTicks();
        } else if (DimensionalSlashArt.isSuperActive(player)) {
            cooldownTicks = DimensionalSlashArt.curtainTuning(blade).superCooldownTicks();
        } else {
            ResourceLocation slashArtId = blade.getCapability(ItemSlashBlade.BLADESTATE).map(state -> state.getSlashArtsKey()).orElse(null);
            cooldownTicks = SlashArtEvents.resolveSlashArtCooldownTicks(slashArtId);
        }
        if (cooldownTicks <= 0) {
            return;
        }
        SlashArtCooldownHelper.setCooldown(blade, player.level().getGameTime() + (long)cooldownTicks, cooldownTicks);
    }

    public static boolean isManagedBlade(ItemStack blade) {
        return blade.getCapability(ItemSlashBlade.BLADESTATE)
                .map(state -> AddonConfig.findSlashArtCooldownTicks(state.getSlashArtsKey()).isPresent()).orElse(false);
    }

    private static ItemStack resolveSlashArtBlade(Player player) {
        ItemStack usingItem = player.getUseItem();
        if (usingItem.getItem() instanceof ItemSlashBlade) {
            return usingItem;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.getItem() instanceof ItemSlashBlade) {
            return mainHand;
        }
        ItemStack offHand = player.getOffhandItem();
        return offHand.getItem() instanceof ItemSlashBlade ? offHand : ItemStack.EMPTY;
    }
}
