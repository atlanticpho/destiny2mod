package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual paid MC shoulder-charge events; these fields are not native handles. */
public record HammerStrikeLifecyclePacket(int ownerId,long castIdentity,int phase,long serverTick,long deadline,
        int targetId,Vec3 position,Vec3 direction,boolean released,boolean hitAccepted) implements CustomPacketPayload {
    public static final long INVENTORY_HASH=852252788L;
    public static final int CAST=0,RELEASE=1,CONTACT=2,CAST_END=3,STOP=4,DASH_END=5;
    public static final Type<HammerStrikeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:hammer_strike_lifecycle"));
    public static final StreamCodec<ByteBuf,HammerStrikeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public HammerStrikeLifecyclePacket decode(ByteBuf b){return new HammerStrikeLifecyclePacket(b.readInt(),b.readLong(),b.readInt(),b.readLong(),b.readLong(),b.readInt(),point(b),point(b),b.readBoolean(),b.readBoolean());}
        @Override public void encode(ByteBuf b,HammerStrikeLifecyclePacket p){b.writeInt(p.ownerId());b.writeLong(p.castIdentity());b.writeInt(p.phase());b.writeLong(p.serverTick());b.writeLong(p.deadline());b.writeInt(p.targetId());point(b,p.position());point(b,p.direction());b.writeBoolean(p.released());b.writeBoolean(p.hitAccepted());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(HammerStrikeLifecyclePacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeHammerStrikeClientEvents.receive(p);}
}
