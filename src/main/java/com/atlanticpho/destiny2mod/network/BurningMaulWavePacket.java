package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual authority carrier, not an invented native property container. The fractional
 * sourceBornTick preserves C3B4AC's .2666000128 wait after the real source-hit callback.
 * DISTANCE positions belong to the separately declared child, not the moving carrier.
 * movingInput is the explicit MC transport of the selected 2D53 moving-state getter. */
public record BurningMaulWavePacket(int ownerId,long cast,long attack,int action,int stage,int ordinal,
        int definition,int sequence,long serverTick,long serverPublishedTick,double sourceBornTick,
        float sourceAgeSeconds,float travelledSource,float forwardOffsetSource,boolean moving,int stopReason,
        Vec3 position,Vec3 forward,Vec3 normal) implements CustomPacketPayload {
    public static final int BORN=0,MOVE=1,DISTANCE=2,STOP=3;
    public static final int NONE=0,DISTANCE_LIMIT=1,GROUND_UNAVAILABLE=2,STEP_TOO_HIGH=3,
        BLOCKED=4,CHUNK_UNAVAILABLE=5,OWNER_INVALID=6,PARENT_ENDED=7,ACTION_EXPIRED=8;
    public static final Type<BurningMaulWavePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:burning_maul_wave"));
    public float movingInput(){return moving?1000f:0f;}
    public BurningMaulWavePacket publishedAt(long tick){return new BurningMaulWavePacket(ownerId,cast,attack,action,stage,ordinal,
        definition,sequence,serverTick,tick,sourceBornTick,sourceAgeSeconds,travelledSource,forwardOffsetSource,moving,stopReason,position,forward,normal);}
    public static final StreamCodec<ByteBuf,BurningMaulWavePacket> STREAM_CODEC=new StreamCodec<>(){
        public BurningMaulWavePacket decode(ByteBuf b){return new BurningMaulWavePacket(b.readInt(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),
            b.readInt(),b.readInt(),b.readLong(),b.readLong(),b.readDouble(),b.readFloat(),b.readFloat(),b.readFloat(),b.readBoolean(),b.readInt(),point(b),point(b),point(b));}
        public void encode(ByteBuf b,BurningMaulWavePacket p){b.writeInt(p.ownerId);b.writeLong(p.cast);b.writeLong(p.attack);b.writeInt(p.action);b.writeInt(p.stage);b.writeInt(p.ordinal);
            b.writeInt(p.definition);b.writeInt(p.sequence);b.writeLong(p.serverTick);b.writeLong(p.serverPublishedTick);b.writeDouble(p.sourceBornTick);
            b.writeFloat(p.sourceAgeSeconds);b.writeFloat(p.travelledSource);b.writeFloat(p.forwardOffsetSource);b.writeBoolean(p.moving);b.writeInt(p.stopReason);
            point(b,p.position);point(b,p.forward);point(b,p.normal);}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public boolean valid(){
        if(ownerId<0||cast<=0||attack<=0||attack==cast||action!=185||stage<BORN||stage>STOP
                ||serverTick<0||serverPublishedTick<serverTick||!Double.isFinite(sourceBornTick)||sourceBornTick<0||sourceBornTick>serverTick+1e-6
                ||!Float.isFinite(sourceAgeSeconds)||sourceAgeSeconds<0||!Float.isFinite(travelledSource)||travelledSource<0||travelledSource>24.0001f
                ||!Float.isFinite(forwardOffsetSource)||!finite(position)||!finite(forward)||!finite(normal)
                ||forward.lengthSqr()<1e-12||normal.lengthSqr()<1e-12)return false;
        if(stage==DISTANCE)return ordinal>=0&&ordinal<6&&definition==(ordinal==5?0x80C30557:0x80D8749B)
            &&sequence==-1&&travelledSource==(ordinal+1)*4f&&forwardOffsetSource==(ordinal==5?0f:1f)&&moving&&stopReason==NONE;
        return ordinal==-1&&definition==0x80C2F31F&&sequence==0x80C3B41E&&forwardOffsetSource==0f
            &&(stage==STOP?!moving&&stopReason>=DISTANCE_LIMIT&&stopReason<=ACTION_EXPIRED:moving&&stopReason==NONE);
    }
    public static void handle(BurningMaulWavePacket p,IPayloadContext context){
        if(!p.valid())return;
        com.atlanticpho.destiny2mod.client.render.NativeBurningMaulPresentation.receiveWave(p);
    }
    private static boolean finite(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
}
