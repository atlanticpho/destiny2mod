package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual paid knife transport. Source group selection is resolved separately. */
public record ProximityKnifeLifecyclePacket(int ownerId,long castIdentity,int phase,int projectileId,
        int anchorId,int targetId,long serverTick,long deadline,Vec3 position,Vec3 direction,Vec3 normal,
        boolean released,long serverPublishedTick) implements CustomPacketPayload {
    public ProximityKnifeLifecyclePacket(int ownerId,long castIdentity,int phase,int projectileId,
        int anchorId,int targetId,long serverTick,long deadline,Vec3 position,Vec3 direction,Vec3 normal,
        boolean released){this(ownerId,castIdentity,phase,projectileId,anchorId,targetId,serverTick,deadline,position,direction,normal,released,serverTick);}
    public ProximityKnifeLifecyclePacket publishedAt(long tick){return new ProximityKnifeLifecyclePacket(ownerId,castIdentity,phase,projectileId,anchorId,targetId,serverTick,deadline,position,direction,normal,released,tick);}
    public static final long INVENTORY_HASH=4016776973L;
    public static final int CAST=0,RELEASE=1,CAST_END=2,ATTACHED=3,ARMED=4,TRIGGERED=5,
        DETONATED=6,STOP=7,REGION_TARGET=8,REGION_COMPLETED=9;
    public static final Type<ProximityKnifeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:proximity_knife_lifecycle"));
    public static final StreamCodec<ByteBuf,ProximityKnifeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public ProximityKnifeLifecyclePacket decode(ByteBuf b){return new ProximityKnifeLifecyclePacket(b.readInt(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),point(b),b.readBoolean(),b.readLong());}
        @Override public void encode(ByteBuf b,ProximityKnifeLifecyclePacket p){b.writeInt(p.ownerId());b.writeLong(p.castIdentity());b.writeInt(p.phase());b.writeInt(p.projectileId());b.writeInt(p.anchorId());b.writeInt(p.targetId());b.writeLong(p.serverTick());b.writeLong(p.deadline());point(b,p.position());point(b,p.direction());point(b,p.normal());b.writeBoolean(p.released());b.writeLong(p.serverPublishedTick());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ProximityKnifeLifecyclePacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeProximityKnifePresentation.receive(p);}
}
