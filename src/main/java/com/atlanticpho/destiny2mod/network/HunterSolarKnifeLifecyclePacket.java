package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual paid action/MC projectile events. Source scene identity is separate. */
public record HunterSolarKnifeLifecyclePacket(int ownerId,long inventoryHash,long castIdentity,int phase,
        int ordinal,int projectileId,long serverTick,long deadline,Vec3 position,Vec3 direction,boolean released,long serverPublishedTick)
        implements CustomPacketPayload {
    public HunterSolarKnifeLifecyclePacket(int ownerId,long inventoryHash,long castIdentity,int phase,
        int ordinal,int projectileId,long serverTick,long deadline,Vec3 position,Vec3 direction,boolean released){this(ownerId,inventoryHash,castIdentity,phase,ordinal,projectileId,serverTick,deadline,position,direction,released,serverTick);}
    public HunterSolarKnifeLifecyclePacket publishedAt(long tick){return new HunterSolarKnifeLifecyclePacket(ownerId,inventoryHash,castIdentity,phase,ordinal,projectileId,serverTick,deadline,position,direction,released,tick);}
    public static final long LIGHTWEIGHT=4016776974L,WEIGHTED=4016776975L,TRICK=4016776972L;
    public static final int CAST=0,RELEASE=1,CAST_END=2,CONTACT=3,REMOVED=4,STOP=5;
    public static boolean owns(long hash){return hash==LIGHTWEIGHT||hash==WEIGHTED||hash==TRICK;}
    public static final Type<HunterSolarKnifeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:hunter_solar_knife_lifecycle"));
    public static final StreamCodec<ByteBuf,HunterSolarKnifeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public HunterSolarKnifeLifecyclePacket decode(ByteBuf b){return new HunterSolarKnifeLifecyclePacket(b.readInt(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),b.readBoolean(),b.readLong());}
        @Override public void encode(ByteBuf b,HunterSolarKnifeLifecyclePacket p){b.writeInt(p.ownerId());b.writeLong(p.inventoryHash());b.writeLong(p.castIdentity());b.writeInt(p.phase());b.writeInt(p.ordinal());b.writeInt(p.projectileId());b.writeLong(p.serverTick());b.writeLong(p.deadline());point(b,p.position());point(b,p.direction());b.writeBoolean(p.released());b.writeLong(p.serverPublishedTick());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(HunterSolarKnifeLifecyclePacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeHunterSolarKnifePresentation.receive(p);}
}
