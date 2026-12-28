package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Authoritative paid super and real MC carrier stages; source selection is separate. */
public record HammerOfSolLifecyclePacket(int ownerId,long castIdentity,int phase,int ordinal,int projectileId,int targetId,
        long serverTick,long deadline,Vec3 position,Vec3 direction,Vec3 normal,int remainingBudget,int maximumBudget,long actionIdentity,long serverPublishedTick)
        implements CustomPacketPayload {
    public HammerOfSolLifecyclePacket {
        if(maximumBudget<=0||remainingBudget<0||remainingBudget>maximumBudget)
            throw new IllegalArgumentException("Invalid Hammer of Sol budget");
    }
    public static final long INVENTORY_HASH=2747500761L;
    public static final int CAST=0,HELD=1,ATTACK=2,RELEASE=3,CONTACT=4,REMOVED=5,END=6,STOP=7,CAST_END=8,REGION_COMPLETED=9;
    public static final Type<HammerOfSolLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:hammer_of_sol_lifecycle"));
    public HammerOfSolLifecyclePacket publishedAt(long tick){return new HammerOfSolLifecyclePacket(ownerId,castIdentity,phase,ordinal,projectileId,targetId,serverTick,deadline,position,direction,normal,remainingBudget,maximumBudget,actionIdentity,tick);}
    public static final StreamCodec<ByteBuf,HammerOfSolLifecyclePacket> STREAM_CODEC=new StreamCodec<>(){
        @Override public HammerOfSolLifecyclePacket decode(ByteBuf b){return new HammerOfSolLifecyclePacket(b.readInt(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),point(b),b.readInt(),b.readInt(),b.readLong(),b.readLong());}
        @Override public void encode(ByteBuf b,HammerOfSolLifecyclePacket p){b.writeInt(p.ownerId);b.writeLong(p.castIdentity);b.writeInt(p.phase);b.writeInt(p.ordinal);b.writeInt(p.projectileId);b.writeInt(p.targetId);b.writeLong(p.serverTick);b.writeLong(p.deadline);point(b,p.position);point(b,p.direction);point(b,p.normal);b.writeInt(p.remainingBudget);b.writeInt(p.maximumBudget);b.writeLong(p.actionIdentity);b.writeLong(p.serverPublishedTick);}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(HammerOfSolLifecyclePacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.render.NativeHammerOfSolPresentation.receive(p);}
}
