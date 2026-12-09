package com.starfantasy.slashart.network;

import com.starfantasy.slashart.mechanic.LightWingsFlight.Snapshot;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record LightWingsStateMessage(int entityId,UUID owner,Snapshot state) {
    public static void encode(LightWingsStateMessage m,FriendlyByteBuf b){
        b.writeVarInt(m.entityId);b.writeUUID(m.owner);b.writeBoolean(m.state.active());b.writeLong(m.state.started());
        b.writeLong(m.state.dash());b.writeBoolean(m.state.held());b.writeInt(m.state.color());
    }
    public static LightWingsStateMessage decode(FriendlyByteBuf b){return new LightWingsStateMessage(b.readVarInt(),b.readUUID(),new Snapshot(b.readBoolean(),b.readLong(),b.readLong(),b.readBoolean(),b.readInt()));}
    public static void handle(LightWingsStateMessage m,Supplier<NetworkEvent.Context> supplier){
        var c=supplier.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->
                com.starfantasy.slashart.client.LightWingsClient.accept(m)));c.setPacketHandled(true);
    }
}
