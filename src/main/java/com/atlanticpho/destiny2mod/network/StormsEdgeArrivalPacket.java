package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A real server arrival, separate from the owner's remaining recast budget. */
public record StormsEdgeArrivalPacket(int ownerId,long sessionId,long castIdentity,long serverTick,
        double x,double y,double z,float yaw,boolean queryHit,boolean stopped,boolean naturalEnd,long publishedTick,boolean tracking) implements CustomPacketPayload {
    public StormsEdgeArrivalPacket(int ownerId,long sessionId,long castIdentity,long serverTick,
            double x,double y,double z,float yaw,boolean queryHit,boolean stopped,boolean naturalEnd) {
        this(ownerId,sessionId,castIdentity,serverTick,x,y,z,yaw,queryHit,stopped,naturalEnd,serverTick,false);
    }
    public StormsEdgeArrivalPacket trackedAt(long tick) {
        return new StormsEdgeArrivalPacket(ownerId,sessionId,castIdentity,serverTick,x,y,z,yaw,queryHit,false,false,tick,true);
    }
    public static final Type<StormsEdgeArrivalPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:storms_edge_arrival"));
    public static final StreamCodec<ByteBuf,StormsEdgeArrivalPacket> STREAM_CODEC=new StreamCodec<>() {
        public StormsEdgeArrivalPacket decode(ByteBuf b){return new StormsEdgeArrivalPacket(b.readInt(),b.readLong(),b.readLong(),b.readLong(),
            b.readDouble(),b.readDouble(),b.readDouble(),b.readFloat(),b.readBoolean(),b.readBoolean(),b.readBoolean(),b.readLong(),b.readBoolean());}
        public void encode(ByteBuf b,StormsEdgeArrivalPacket p){b.writeInt(p.ownerId());b.writeLong(p.sessionId());b.writeLong(p.castIdentity());b.writeLong(p.serverTick());
            b.writeDouble(p.x());b.writeDouble(p.y());b.writeDouble(p.z());b.writeFloat(p.yaw());b.writeBoolean(p.queryHit());b.writeBoolean(p.stopped());b.writeBoolean(p.naturalEnd());b.writeLong(p.publishedTick());b.writeBoolean(p.tracking());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(StormsEdgeArrivalPacket p,IPayloadContext context){
        if(p.ownerId()<0||p.sessionId()<=0||p.castIdentity()<=0||p.serverTick()<0||p.publishedTick()<p.serverTick()||p.tracking()&&p.stopped()||p.naturalEnd()&&!p.stopped()
            ||!Double.isFinite(p.x())||!Double.isFinite(p.y())||!Double.isFinite(p.z())||!Float.isFinite(p.yaw()))return;
        com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.receive(p);
        com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeParticlePresentation.receive(p);
        if(!p.tracking())com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeArrivalAudio.receive(p);
    }
}
