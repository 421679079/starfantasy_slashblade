package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.mechanic.SlashArtActionLock;
import java.util.EnumSet;
import mods.flammpfeil.slashblade.ability.SlayerStyleArts;
import mods.flammpfeil.slashblade.util.InputCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlayerStyleArts.class)
public abstract class SlashArtActionLockMixin {
    @Inject(method="processInputCommands", at=@At("HEAD"), cancellable=true, remap=false)
    private void starFantasyContent$checkRecovery(ServerPlayer player, Level level,
                                                 EnumSet<InputCommand> commands, CallbackInfo ci) {
        if (commands.contains(InputCommand.SPRINT) && (com.starfantasy.slashart.mechanic.LightWingsFlight.active(player)
                || (!player.onGround() && !commands.contains(InputCommand.SNEAK) && com.starfantasy.slashart.mechanic.LightWingsFlight.eligible(player)))) { ci.cancel(); return; }
        if (SlashArtActionLock.isActionLocked(player)&&!com.starfantasy.slashart.art.BearTheirNames.isNormalActive(player)) ci.cancel();
    }
    @Inject(method="applyBasicTrickEffects", at=@At("HEAD"), remap=false)
    private void starFantasy$cancelRecoveryForDodge(ServerPlayer player, CallbackInfo ci) {
        com.starfantasy.slashart.mechanic.CinematicArtMotion.cancelForDodge(player);
        com.starfantasy.slashart.art.HeavenfallSuperArt.cancelMotion(player);
    }
}
