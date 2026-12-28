package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Own selected Maul actor witness. World frames are supplied by MC authority;
 * they are not zero-filled native property channels or a client camera pose. */
public record BurningMaulActorPacket(int ownerId,long cast,long attack,int action,int stage,int definition,int ordinal,
        long serverTick,long serverPublishedTick,Vec3 position,Vec3 forward,Vec3 normal) implements CustomPacketPayload {
    public static final int START=0,HIT=1,FEEDBACK=2,CHILD=3;
    public static final Type<BurningMaulActorPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:burning_maul_actor"));
    public BurningMaulActorPacket publishedAt(long tick){return new BurningMaulActorPacket(ownerId,cast,attack,action,stage,definition,ordinal,serverTick,tick,position,forward,normal);}
    public static final StreamCodec<ByteBuf,BurningMaulActorPacket> STREAM_CODEC=new StreamCodec<>(){
        public BurningMaulActorPacket decode(ByteBuf b){return new BurningMaulActorPacket(b.readInt(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),point(b));}
        public void encode(ByteBuf b,BurningMaulActorPacket p){b.writeInt(p.ownerId);b.writeLong(p.cast);b.writeLong(p.attack);b.writeInt(p.action);b.writeInt(p.stage);b.writeInt(p.definition);b.writeInt(p.ordinal);b.writeLong(p.serverTick);b.writeLong(p.serverPublishedTick);point(b,p.position);point(b,p.forward);point(b,p.normal);}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(BurningMaulActorPacket p,IPayloadContext context){
        if(p.ownerId<0||p.cast<=0||p.attack<=0||p.attack==p.cast||p.action<182||p.action>185
            ||p.stage<START||p.stage>CHILD||p.ordinal<0||p.ordinal>65535||p.serverTick<0||p.serverPublishedTick<p.serverTick
            ||!finite(p.position)||!finite(p.forward)||!finite(p.normal)||p.forward.lengthSqr()<1e-12||p.normal.lengthSqr()<1e-12)return;
        com.atlanticpho.destiny2mod.client.render.NativeBurningMaulPresentation.receiveActor(p);
    }
    private static boolean finite(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
}
