package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Owner-only captured MC physical command. No native handle or client payment. */
public record GuardianSolarSuperMotionPacket(int ownerId,UUID owner,String dimension,long inventoryHash,long castIdentity,
        boolean start,boolean powered,int actionDuration,long startedTick,long serverTick,Vec3 initialVelocity,Vec3 horizontalDirection,
        float horizontalTarget,float verticalTarget) implements CustomPacketPayload {
    public static final Type<GuardianSolarSuperMotionPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:solar_super_motion"));
    public GuardianSolarSuperMotionPacket {
        if(ownerId<0||owner==null||dimension==null||dimension.length()>128||ResourceLocation.tryParse(dimension)==null
            ||NativeSolarSuperMovement.action(inventoryHash)==0||!GuardianActionIdentity.valid(castIdentity)
            ||startedTick<0||serverTick<startedTick||!finite(initialVelocity)||!finite(horizontalDirection)
            ||(start?actionDuration<1||actionDuration>240:actionDuration!=0)
            ||!Float.isFinite(horizontalTarget)||!Float.isFinite(verticalTarget)||horizontalDirection.y!=0
            ||horizontalDirection.lengthSqr()>1.000001)throw new IllegalArgumentException("Invalid own Solar movement snapshot");
    }
    private static boolean finite(Vec3 v){return v!=null&&Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
    public static GuardianSolarSuperMotionPacket stop(int id,UUID owner,String dimension,long inventory,long identity,long tick){
        return new GuardianSolarSuperMotionPacket(id,owner,dimension,inventory,identity,false,false,0,tick,tick,Vec3.ZERO,Vec3.ZERO,0,0);
    }
    private static final StreamCodec<ByteBuf,String> DIMENSION=ByteBufCodecs.stringUtf8(128);
    public static final StreamCodec<ByteBuf,GuardianSolarSuperMotionPacket> STREAM_CODEC=new StreamCodec<>() {
        public GuardianSolarSuperMotionPacket decode(ByteBuf b){return new GuardianSolarSuperMotionPacket(b.readInt(),new UUID(b.readLong(),b.readLong()),
            DIMENSION.decode(b),b.readLong(),b.readLong(),b.readBoolean(),b.readBoolean(),b.readInt(),b.readLong(),b.readLong(),
            point(b),point(b),b.readFloat(),b.readFloat());}
        public void encode(ByteBuf b,GuardianSolarSuperMotionPacket p){b.writeInt(p.ownerId());b.writeLong(p.owner().getMostSignificantBits());b.writeLong(p.owner().getLeastSignificantBits());
            DIMENSION.encode(b,p.dimension());b.writeLong(p.inventoryHash());b.writeLong(p.castIdentity());b.writeBoolean(p.start());b.writeBoolean(p.powered());
            b.writeInt(p.actionDuration());
            b.writeLong(p.startedTick());b.writeLong(p.serverTick());point(b,p.initialVelocity());point(b,p.horizontalDirection());b.writeFloat(p.horizontalTarget());b.writeFloat(p.verticalTarget());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianSolarSuperMotionPacket p,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeSolarSuperMovementClient.receive(p);
    }
}
