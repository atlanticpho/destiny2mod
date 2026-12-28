package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual paid action/MC projectile events. Source scene identity is separate. */
public record SolarWarlockMeleeLifecyclePacket(int ownerId,long inventoryHash,long castIdentity,int phase,
        int ordinal,int projectileId,long serverTick,long deadline,Vec3 position,Vec3 direction,boolean released,long serverPublishedTick)
        implements CustomPacketPayload {
    public SolarWarlockMeleeLifecyclePacket(int ownerId,long inventoryHash,long castIdentity,int phase,int ordinal,int projectileId,long serverTick,long deadline,Vec3 position,Vec3 direction,boolean released){this(ownerId,inventoryHash,castIdentity,phase,ordinal,projectileId,serverTick,deadline,position,direction,released,serverTick);}
    public SolarWarlockMeleeLifecyclePacket publishedAt(long tick){return new SolarWarlockMeleeLifecyclePacket(ownerId,inventoryHash,castIdentity,phase,ordinal,projectileId,serverTick,deadline,position,direction,released,tick);}
    public static final long CELESTIAL=1470370539L,SNAP=1470370538L;
    public static final int CAST=0,RELEASE=1,CAST_END=2,CONTACT=3,REMOVED=4,STOP=5;
    public static boolean owns(long hash){return hash==CELESTIAL||hash==SNAP;}
    public static final Type<SolarWarlockMeleeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:solar_warlock_melee_lifecycle"));
    public static final StreamCodec<ByteBuf,SolarWarlockMeleeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public SolarWarlockMeleeLifecyclePacket decode(ByteBuf b){return new SolarWarlockMeleeLifecyclePacket(b.readInt(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),b.readBoolean(),b.readLong());}
        @Override public void encode(ByteBuf b,SolarWarlockMeleeLifecyclePacket p){b.writeInt(p.ownerId());b.writeLong(p.inventoryHash());b.writeLong(p.castIdentity());b.writeInt(p.phase());b.writeInt(p.ordinal());b.writeInt(p.projectileId());b.writeLong(p.serverTick());b.writeLong(p.deadline());point(b,p.position());point(b,p.direction());b.writeBoolean(p.released());b.writeLong(p.serverPublishedTick());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(SolarWarlockMeleeLifecyclePacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeSolarWarlockMeleePresentation.receive(p);}
}
