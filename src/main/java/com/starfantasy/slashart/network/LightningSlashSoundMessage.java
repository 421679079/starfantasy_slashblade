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

public record LightningSlashSoundMessage(double x, double y, double z, float pitch) {
    public static LightningSlashSoundMessage decode(FriendlyByteBuf buffer) {
        return new LightningSlashSoundMessage(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat());
    }

    public static void encode(LightningSlashSoundMessage message, FriendlyByteBuf buffer) {
        buffer.writeDouble(message.x());
        buffer.writeDouble(message.y());
        buffer.writeDouble(message.z());
        buffer.writeFloat(message.pitch());
    }

    public static void handle(LightningSlashSoundMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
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
        static void play(LightningSlashSoundMessage message) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.player != null) {
                minecraft.level.playSound(minecraft.player, message.x(), message.y(), message.z(),
                        CSASoundRegistry.LIGHTNING_SLASH.get(), SoundSource.PLAYERS, 1.0F, message.pitch());
            }
        }
    }
}
