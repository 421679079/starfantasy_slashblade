package com.starfantasy.slashart.network;

import com.starfantasy.library.network.ScreenShakeMessage;
import com.starfantasy.slashart.client.ClientScreenEffects;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public record SlashArtImpactShakeMessage(ScreenShakeMessage shake) {
    public static void encode(SlashArtImpactShakeMessage message, FriendlyByteBuf buffer) {
        ScreenShakeMessage.encode(message.shake(), buffer);
    }
    public static SlashArtImpactShakeMessage decode(FriendlyByteBuf buffer) {
        return new SlashArtImpactShakeMessage(ScreenShakeMessage.decode(buffer));
    }
    public static void handle(SlashArtImpactShakeMessage message, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT)
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientScreenEffects.receiveShake(message.shake())));
        context.setPacketHandled(true);
    }
}
