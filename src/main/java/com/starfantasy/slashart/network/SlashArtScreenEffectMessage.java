package com.starfantasy.slashart.network;

import com.starfantasy.library.network.ScreenEffectMessage;
import com.starfantasy.slashart.client.ClientScreenEffects;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public record SlashArtScreenEffectMessage(ScreenEffectMessage effect) {
    public static void encode(SlashArtScreenEffectMessage message, FriendlyByteBuf buffer) {
        ScreenEffectMessage.encode(message.effect(), buffer);
    }
    public static SlashArtScreenEffectMessage decode(FriendlyByteBuf buffer) {
        return new SlashArtScreenEffectMessage(ScreenEffectMessage.decode(buffer));
    }
    public static void handle(SlashArtScreenEffectMessage message, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT)
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientScreenEffects.receive(message.effect())));
        context.setPacketHandled(true);
    }
}
