package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Accepted MC Blade identities and real projectile events, never source handles. */
public record BladeBarrageFxPacket(int phase,int owner,long cast,long serverTick,long publishedTick,long deadline,
        int ordinal,int projectile,Vec3 point,Vec3 direction,Vec3 normal,List<GuardianDamageReceipt> recipients) implements CustomPacketPayload {
    private static final StreamCodec<ByteBuf,List<GuardianDamageReceipt>> RECIPIENTS=GuardianDamageReceipt.STREAM_CODEC.apply(ByteBufCodecs.list());
    public BladeBarrageFxPacket {recipients=List.copyOf(recipients);}
    public BladeBarrageFxPacket(int phase,int owner,long cast,long serverTick,long publishedTick,long deadline,
            int ordinal,int projectile,Vec3 point,Vec3 direction,Vec3 normal){
        this(phase,owner,cast,serverTick,publishedTick,deadline,ordinal,projectile,point,direction,normal,List.of());
    }
    public static final int CAST=0,RELEASE=1,CONTACT=2,REMOVED=3,END=4,STOP=5;
    public static final Type<BladeBarrageFxPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:blade_barrage_fx"));
    public BladeBarrageFxPacket publishedAt(long tick){return new BladeBarrageFxPacket(phase,owner,cast,serverTick,tick,deadline,ordinal,projectile,point,direction,normal,recipients);}
    public static final StreamCodec<ByteBuf,BladeBarrageFxPacket> STREAM_CODEC=new StreamCodec<>(){
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
        @Override public BladeBarrageFxPacket decode(ByteBuf b){int phase=b.readInt();
            return new BladeBarrageFxPacket(phase,b.readInt(),b.readLong(),b.readLong(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),point(b),point(b),point(b),
                    phase==REMOVED&&b.isReadable()?RECIPIENTS.decode(b):List.of());}
        @Override public void encode(ByteBuf b,BladeBarrageFxPacket p){b.writeInt(p.phase());b.writeInt(p.owner());b.writeLong(p.cast());b.writeLong(p.serverTick());b.writeLong(p.publishedTick());b.writeLong(p.deadline());b.writeInt(p.ordinal());b.writeInt(p.projectile());point(b,p.point());point(b,p.direction());point(b,p.normal());if(p.phase==REMOVED&&!p.recipients.isEmpty())RECIPIENTS.encode(b,p.recipients);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(BladeBarrageFxPacket p,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient.lifecycle(p);
        com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageFxPresentation.receive(p);
}
}
