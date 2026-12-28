package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual Daybreak carriers. CONTACT and returned MC damage are distinct events. */
public record DaybreakFxPacket(int phase,int owner,long cast,int projectile,long serverTick,long publishedTick,long deadline,
        Vec3 point,Vec3 direction,Vec3 normal,float parentTargetDistance) implements CustomPacketPayload {
    public static final long INVENTORY=2274196886L;
    public static final int RELEASE=0,CONTACT=1,REGION_COMPLETED=2,REMOVED=3,END=4,STOP=5,ACTIVATION=6;
    public static final Type<DaybreakFxPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:daybreak_fx"));
    public DaybreakFxPacket publishedAt(long tick){return new DaybreakFxPacket(phase,owner,cast,projectile,serverTick,tick,deadline,point,direction,normal,parentTargetDistance);}
    public static final StreamCodec<ByteBuf,DaybreakFxPacket> STREAM_CODEC=new StreamCodec<>(){
        private Vec3 vec(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void vec(ByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
        @Override public DaybreakFxPacket decode(ByteBuf b){return new DaybreakFxPacket(b.readInt(),b.readInt(),b.readLong(),b.readInt(),b.readLong(),b.readLong(),b.readLong(),vec(b),vec(b),vec(b),b.readFloat());}
        @Override public void encode(ByteBuf b,DaybreakFxPacket p){b.writeInt(p.phase);b.writeInt(p.owner);b.writeLong(p.cast);b.writeInt(p.projectile);b.writeLong(p.serverTick);b.writeLong(p.publishedTick);b.writeLong(p.deadline);vec(b,p.point);vec(b,p.direction);vec(b,p.normal);b.writeFloat(p.parentTargetDistance);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(DaybreakFxPacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeDaybreakFxPresentation.receive(p);}
}
