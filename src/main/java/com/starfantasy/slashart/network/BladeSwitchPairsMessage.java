package com.starfantasy.slashart.network;

import com.starfantasy.slashart.bladeswitch.BladeSwitchPairs.Pair;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record BladeSwitchPairsMessage(List<Pair> pairs) {
    public BladeSwitchPairsMessage {pairs=List.copyOf(pairs);}
    public static void encode(BladeSwitchPairsMessage message,FriendlyByteBuf buffer){
        buffer.writeCollection(message.pairs,(buf,pair)->{
            buf.writeResourceLocation(pair.bladeA());buf.writeResourceLocation(pair.bladeB());
        });
    }
    public static BladeSwitchPairsMessage decode(FriendlyByteBuf buffer){
        return new BladeSwitchPairsMessage(buffer.readList(buf->new Pair(buf.readResourceLocation(),buf.readResourceLocation())));
    }
    public static void handle(BladeSwitchPairsMessage message,Supplier<NetworkEvent.Context> supplier){
        var context=supplier.get();
        context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->
                com.starfantasy.slashart.client.BladeSwitchTooltipHandler.acceptPairs(message.pairs)));
        context.setPacketHandled(true);
    }
}
