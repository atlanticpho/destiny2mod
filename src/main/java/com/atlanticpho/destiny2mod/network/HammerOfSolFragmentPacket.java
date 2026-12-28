package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
/** Actual independent C310C8 MC carrier. No packet causes damage or births a preview. */
public record HammerOfSolFragmentPacket(int ownerId,long castIdentity,int parentOrdinal,int parentProjectile,int selectedWork,float parentElapsedSeconds,int fragmentOrdinal,int entityId,int phase,long serverTick,long serverPublishedTick,Vec3 position,Vec3 velocitySource,Vec3 perpendicularMc,String reason)implements CustomPacketPayload{
 public static final int BORN=0,CONTACT=1,REMOVED=2;
 public static final Type<HammerOfSolFragmentPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:hammer_of_sol_fragment"));
 public HammerOfSolFragmentPacket publishedAt(long tick){return new HammerOfSolFragmentPacket(ownerId,castIdentity,parentOrdinal,parentProjectile,selectedWork,parentElapsedSeconds,fragmentOrdinal,entityId,phase,serverTick,tick,position,velocitySource,perpendicularMc,reason);}
 public static final StreamCodec<ByteBuf,HammerOfSolFragmentPacket> STREAM_CODEC=new StreamCodec<>(){
  public HammerOfSolFragmentPacket decode(ByteBuf b){return new HammerOfSolFragmentPacket(b.readInt(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readFloat(),b.readInt(),b.readInt(),b.readInt(),b.readLong(),b.readLong(),point(b),point(b),point(b),net.minecraft.network.Utf8String.read(b,128));}
  public void encode(ByteBuf b,HammerOfSolFragmentPacket p){b.writeInt(p.ownerId);b.writeLong(p.castIdentity);b.writeInt(p.parentOrdinal);b.writeInt(p.parentProjectile);b.writeInt(p.selectedWork);b.writeFloat(p.parentElapsedSeconds);b.writeInt(p.fragmentOrdinal);b.writeInt(p.entityId);b.writeInt(p.phase);b.writeLong(p.serverTick);b.writeLong(p.serverPublishedTick);point(b,p.position);point(b,p.velocitySource);point(b,p.perpendicularMc);net.minecraft.network.Utf8String.write(b,p.reason,128);}
  private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}private void point(ByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
 };
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(HammerOfSolFragmentPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.render.NativeHammerOfSolFragmentsClient.receive(p);}
}
