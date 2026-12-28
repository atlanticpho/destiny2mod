package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One paid MC Throwing Hammer. These are world events, never native pool handles. */
public record ThrowingHammerLifecyclePacket(int ownerId,long castIdentity,int phase,long serverTick,long deadline,
        int projectileId,Vec3 position,Vec3 direction,Vec3 normal,boolean released,boolean entityContact)
        implements CustomPacketPayload {
    public static final long INVENTORY_HASH=852252789L;
    public static final int CAST=0,RELEASE=1,CONTACT=2,CAST_END=3,STOP=4,RECOVERED=5,
        MARKER=6,TERMINAL_BURST=7,TERMINAL_DAMAGE=8,NATURAL_END=9;
    public static final Type<ThrowingHammerLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:throwing_hammer_lifecycle"));
    public static final StreamCodec<ByteBuf,ThrowingHammerLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public ThrowingHammerLifecyclePacket decode(ByteBuf b){return new ThrowingHammerLifecyclePacket(
            b.readInt(),b.readLong(),b.readInt(),b.readLong(),b.readLong(),b.readInt(),point(b),point(b),point(b),b.readBoolean(),b.readBoolean());}
        @Override public void encode(ByteBuf b,ThrowingHammerLifecyclePacket p){b.writeInt(p.ownerId());b.writeLong(p.castIdentity());b.writeInt(p.phase());
            b.writeLong(p.serverTick());b.writeLong(p.deadline());b.writeInt(p.projectileId());point(b,p.position());point(b,p.direction());point(b,p.normal());b.writeBoolean(p.released());b.writeBoolean(p.entityContact());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ThrowingHammerLifecyclePacket p,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeThrowingHammerPresentation.receive(p);
    }
}
