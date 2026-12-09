package com.starfantasy.slashart.network;

import com.starfantasy.slashart.client.DimensionalSlashVfxClientHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;

public record DimensionalSlashVfxMessage(double x, double y, double z, float yawDegrees, int lifetimeTicks, int color) {
    public static DimensionalSlashVfxMessage decode(FriendlyByteBuf buffer) {
        return new DimensionalSlashVfxMessage(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(), buffer.readVarInt(), buffer.readVarInt());
    }

    public static void encode(DimensionalSlashVfxMessage message, FriendlyByteBuf buffer) {
        buffer.writeDouble(message.x());
        buffer.writeDouble(message.y());
        buffer.writeDouble(message.z());
        buffer.writeFloat(message.yawDegrees());
        buffer.writeVarInt(message.lifetimeTicks());
        buffer.writeVarInt(message.color());
    }

    public static void handle(DimensionalSlashVfxMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection() != NetworkDirection.PLAY_TO_CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> DimensionalSlashVfxClientHandler.spawn(message.x(), message.y(), message.z(), message.yawDegrees(), message.lifetimeTicks(), message.color())));
        context.setPacketHandled(true);
    }
}
