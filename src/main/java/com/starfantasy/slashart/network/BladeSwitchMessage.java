package com.starfantasy.slashart.network;

import com.starfantasy.slashart.bladeswitch.BladeSwitchHelper;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;

public final class BladeSwitchMessage {
    public static BladeSwitchMessage decode(FriendlyByteBuf buffer) {
        return new BladeSwitchMessage();
    }

    public static void encode(BladeSwitchMessage message, FriendlyByteBuf buffer) {
    }

    public static void handle(BladeSwitchMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_SERVER || context.getSender() == null) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            if (context.getSender() != null) {
                BladeSwitchHelper.trySwitch(context.getSender());
            }
        });
        context.setPacketHandled(true);
    }
}
