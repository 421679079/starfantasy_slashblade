package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.event.SlashArtEvents;
import com.starfantasy.slashart.art.XDriveExArt;
import net.minecraft.world.InteractionHand;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemSlashBlade.class})
public abstract class ItemSlashBladeMixin {
    @Inject(method="use",at=@At("HEAD"),cancellable=true)
    private void starFantasy$flightUse(Level level, Player player, InteractionHand hand,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.InteractionResultHolder<ItemStack>> ci) {
        if (com.starfantasy.slashart.mechanic.LightWingsFlight.active(player))
            ci.setReturnValue(net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand)));
    }

    @Inject(method={"releaseUsing(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void starFantasy$blockSlashArtReleaseOnCooldown(ItemStack stack, Level level, LivingEntity entity, int timeLeft, CallbackInfo ci) {
        if (entity instanceof Player p && com.starfantasy.slashart.mechanic.LightWingsFlight.active(p)) { ci.cancel(); return; }
        if (level.isClientSide() || !(entity instanceof Player)) {
            return;
        }
        Player player = (Player)entity;
        int elapsed = stack.getUseDuration() - timeLeft;
        if (XDriveExArt.isActive(player) || SlashArtEvents.tryBlockSlashArtRelease(player, stack, elapsed)) {
            ci.cancel();
        }
    }
}
