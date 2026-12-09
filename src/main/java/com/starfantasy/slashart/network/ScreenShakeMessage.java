package com.starfantasy.slashart.network;

import com.starfantasy.slashart.client.DimensionalSlashScreenShakeHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;

public record ScreenShakeMessage(int fadeInTicks, int holdTicks, int fadeOutTicks, float intensity) {
    public ScreenShakeMessage(int durationTicks) {
        this(0, 0, durationTicks, Math.max(0.0F, durationTicks / 20.0F));
    }

    public static ScreenShakeMessage decode(FriendlyByteBuf buffer) {
        return new ScreenShakeMessage(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readFloat());
    }

    public static void encode(ScreenShakeMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.fadeInTicks());
        buffer.writeVarInt(message.holdTicks());
        buffer.writeVarInt(message.fadeOutTicks());
        buffer.writeFloat(message.intensity());
    }

    public static void handle(ScreenShakeMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> DimensionalSlashScreenShakeHandler.trigger(message.fadeInTicks(),
                        message.holdTicks(), message.fadeOutTicks(), message.intensity())));
        context.setPacketHandled(true);
    }
}
