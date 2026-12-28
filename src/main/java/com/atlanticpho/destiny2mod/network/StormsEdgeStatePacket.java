package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Owner-only paid reactivation budget; it never authorizes a client release. */
public record StormsEdgeStatePacket(int ownerId,long sessionId,long serverTick,int remainingTicks,int throwsRemaining,boolean ready)
        implements CustomPacketPayload {
    public static final Type<StormsEdgeStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:storms_edge_state"));
    public static final StreamCodec<ByteBuf,StormsEdgeStatePacket> STREAM_CODEC=new StreamCodec<>() {
        public StormsEdgeStatePacket decode(ByteBuf b){return new StormsEdgeStatePacket(b.readInt(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readBoolean());}
        public void encode(ByteBuf b,StormsEdgeStatePacket p){b.writeInt(p.ownerId());b.writeLong(p.sessionId());b.writeLong(p.serverTick());b.writeInt(p.remainingTicks());b.writeInt(p.throwsRemaining());b.writeBoolean(p.ready());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(StormsEdgeStatePacket p,IPayloadContext context){
        if(p.ownerId()<0||p.sessionId()<=0||p.serverTick()<0||p.remainingTicks()<0||p.remainingTicks()>1200
                ||p.throwsRemaining()<0||p.throwsRemaining()>2||p.ready()&&(p.remainingTicks()==0||p.throwsRemaining()==0))return;
        com.atlanticpho.destiny2mod.client.NativeStormsEdgeClient.receive(p);
    }
}
