package com.starfantasy.slashart.mixin;

import com.starfantasy.slashart.mechanic.CinematicArtMotion;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CinematicMovementPacketMixin {
    @Shadow public ServerPlayer player;

    @ModifyVariable(method = "handleMovePlayer", at = @At("HEAD"), argsOnly = true)
    private ServerboundMovePlayerPacket starFantasy$keepMotionAnchor(ServerboundMovePlayerPacket packet) {
        if (!player.getServer().isSameThread() || !(CinematicArtMotion.isMovementLocked(player)
                || com.starfantasy.slashart.art.HeavenfallSuperArt.isMovementLocked(player))) return packet;
        return new ServerboundMovePlayerPacket.PosRot(player.getX(), player.getY(), player.getZ(),
                packet.getYRot(player.getYRot()), packet.getXRot(player.getXRot()), player.onGround());
    }
}
