package com.starfantasy.slashart.network;

import com.starfantasy.library.network.TimeStopMessage;
import com.starfantasy.slashart.client.ClientScreenEffects;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public record SlashArtRadialMessage(TimeStopMessage radial) {
    public static void encode(SlashArtRadialMessage message, FriendlyByteBuf buffer) {
        TimeStopMessage.encode(message.radial(), buffer);
    }
    public static SlashArtRadialMessage decode(FriendlyByteBuf buffer) {
        return new SlashArtRadialMessage(TimeStopMessage.decode(buffer));
    }
    public static void handle(SlashArtRadialMessage message, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT)
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientScreenEffects.receiveRadial(message.radial())));
        context.setPacketHandled(true);
    }
}
