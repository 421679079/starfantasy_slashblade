package com.starfantasy.slashart.network;

import com.starfantasy.slashart.mechanic.LightWingsFlight;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record LightWingsInputMessage(int action) {
    public static final int TOGGLE=0,PRESS=1,RELEASE=2,STOP=3;
    public static void encode(LightWingsInputMessage m,FriendlyByteBuf b){b.writeByte(m.action);}
    public static LightWingsInputMessage decode(FriendlyByteBuf b){return new LightWingsInputMessage(b.readUnsignedByte());}
    public static void handle(LightWingsInputMessage m,Supplier<NetworkEvent.Context> supplier){
        var c=supplier.get();c.enqueueWork(()->{var p=c.getSender();if(p==null)return;
            switch(m.action){case TOGGLE->LightWingsFlight.toggle(p);case PRESS->LightWingsFlight.use(p,true);
                case RELEASE->LightWingsFlight.use(p,false);case STOP->LightWingsFlight.stop(p);default->{}}
        });c.setPacketHandled(true);
    }
}
