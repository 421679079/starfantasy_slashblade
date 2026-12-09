package com.starfantasy.slashart.network;

import com.starfantasy.slashart.registry.CSASoundRegistry;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;

public record SectorSlashDriveSoundMessage(double x, double y, double z) {
    public static SectorSlashDriveSoundMessage decode(FriendlyByteBuf buffer) {
        return new SectorSlashDriveSoundMessage(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public static void encode(SectorSlashDriveSoundMessage message, FriendlyByteBuf buffer) {
        buffer.writeDouble(message.x());
        buffer.writeDouble(message.y());
        buffer.writeDouble(message.z());
    }

    public static void handle(SectorSlashDriveSoundMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHandler.play(message)));
        context.setPacketHandled(true);
    }
    private static final class ClientHandler {
        static void play(SectorSlashDriveSoundMessage message) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.player != null) {
                minecraft.level.playSound(minecraft.player, message.x(), message.y(), message.z(),
                        CSASoundRegistry.SECTOR_SLASH_DRIVE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }
}
