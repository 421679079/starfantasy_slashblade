package com.starfantasy.slashart.network;

import com.starfantasy.slashart.registry.CSASoundRegistry;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public record ExostriderSoundMessage(boolean casting, double x, double y, double z) {
    public static ExostriderSoundMessage decode(FriendlyByteBuf buffer) {
        return new ExostriderSoundMessage(buffer.readBoolean(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }
    public static void encode(ExostriderSoundMessage message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.casting());
        buffer.writeDouble(message.x()); buffer.writeDouble(message.y()); buffer.writeDouble(message.z());
    }
    public static void handle(ExostriderSoundMessage message, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.play(message)));
        }
        context.setPacketHandled(true);
    }
    private static final class ClientHandler {
        static void play(ExostriderSoundMessage message) {
            var minecraft = Minecraft.getInstance();
            if (minecraft.level == null || minecraft.player == null) return;
            var sound = message.casting() ? CSASoundRegistry.EXOSTRIDER_CAST.get() : CSASoundRegistry.EXOSTRIDER_SUMMON.get();
            minecraft.getSoundManager().play(new SimpleSoundInstance(sound.getLocation(), SoundSource.PLAYERS,
                    1F, 1F, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE,
                    message.x(), message.y(), message.z(), false));
        }
    }
}
