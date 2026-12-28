package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Independent Icarus MC core lifecycle, not a playable native Guardian action ID. */
public record IcarusDashStatePacket(int phase,int entityId,UUID owner,long instance,long start,int duration,
        long readyTick,long publishedTick,float vx,float vz) implements CustomPacketPayload {
    public static final int START=1,STOP=2;
    public static final Type<IcarusDashStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:icarus_dash_state"));
    public static final StreamCodec<ByteBuf,IcarusDashStatePacket> STREAM_CODEC=new StreamCodec<>() {
        public IcarusDashStatePacket decode(ByteBuf b){return new IcarusDashStatePacket(
            ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),new UUID(b.readLong(),b.readLong()),
            ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_INT.decode(b),
            ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),b.readFloat(),b.readFloat());}
        public void encode(ByteBuf b,IcarusDashStatePacket p){
            ByteBufCodecs.VAR_INT.encode(b,p.phase());ByteBufCodecs.VAR_INT.encode(b,p.entityId());
            b.writeLong(p.owner().getMostSignificantBits());b.writeLong(p.owner().getLeastSignificantBits());
            ByteBufCodecs.VAR_LONG.encode(b,p.instance());ByteBufCodecs.VAR_LONG.encode(b,p.start());ByteBufCodecs.VAR_INT.encode(b,p.duration());
            ByteBufCodecs.VAR_LONG.encode(b,p.readyTick());ByteBufCodecs.VAR_LONG.encode(b,p.publishedTick());b.writeFloat(p.vx());b.writeFloat(p.vz());
        }
    };
    public IcarusDashStatePacket publishedAt(long tick){return new IcarusDashStatePacket(phase,entityId,owner,instance,start,duration,readyTick,tick,vx,vz);}
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(IcarusDashStatePacket packet,IPayloadContext context){com.atlanticpho.destiny2mod.client.NativeIcarusDashClient.receive(packet);}
}
