package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One actual paid Maul. Attack phases describe MC input acceptance, never a
 * guessed original predicate, animation request, explosion, or damage event. */
public record BurningMaulLifecyclePacket(int ownerId,long castIdentity,int phase,int ordinal,long serverTick,long deadline,
        Vec3 position,Vec3 direction,int remainingBudget,int maximumBudget,long serverPublishedTick)implements CustomPacketPayload {
    public static final long INVENTORY_HASH=2747500760L;
    public static final int CAST=0,HELD=1,PRIMARY=2,SECONDARY=3,END=4,STOP=5,CAST_END=6;
    public static final Type<BurningMaulLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:burning_maul_lifecycle"));
    public BurningMaulLifecyclePacket publishedAt(long tick){return new BurningMaulLifecyclePacket(ownerId,castIdentity,phase,ordinal,serverTick,deadline,position,direction,remainingBudget,maximumBudget,tick);}
    public static final StreamCodec<ByteBuf,BurningMaulLifecyclePacket> STREAM_CODEC=new StreamCodec<>(){
        public BurningMaulLifecyclePacket decode(ByteBuf b){return new BurningMaulLifecyclePacket(b.readInt(),b.readLong(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),b.readInt(),b.readInt(),b.readLong());}
        public void encode(ByteBuf b,BurningMaulLifecyclePacket p){b.writeInt(p.ownerId);b.writeLong(p.castIdentity);b.writeInt(p.phase);b.writeInt(p.ordinal);b.writeLong(p.serverTick);b.writeLong(p.deadline);point(b,p.position);point(b,p.direction);b.writeInt(p.remainingBudget);b.writeInt(p.maximumBudget);b.writeLong(p.serverPublishedTick);}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(BurningMaulLifecyclePacket p,IPayloadContext context){
        if(p.ownerId<0||p.castIdentity<=0||p.phase<CAST||p.phase>CAST_END||p.serverTick<0||p.deadline<p.serverTick
                ||p.serverPublishedTick<p.serverTick||p.maximumBudget<1||p.maximumBudget>1200
                ||p.remainingBudget<0||p.remainingBudget>p.maximumBudget||!finite(p.position)||!finite(p.direction)
                ||((p.phase==PRIMARY||p.phase==SECONDARY)?p.ordinal<0:p.ordinal!=-1))return;
        int sourcePhase=switch(p.phase){case CAST->0;case CAST_END->1;case END->2;case STOP->3;case HELD->4;default->-1;};
        if(sourcePhase>=0)com.atlanticpho.destiny2mod.client.render.NativeBurningMaulPresentation.receive(sourcePhase,p.ownerId,p.castIdentity,p.serverTick,p.serverPublishedTick,p.position,p.direction);
    }
    private static boolean finite(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
}
