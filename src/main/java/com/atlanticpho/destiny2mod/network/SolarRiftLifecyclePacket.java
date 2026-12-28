package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual deployed MC Rift identity and field clock, separate from action159/24.
 * A tracking refresh retains start/deadline and publishes at the current tick. */
public record SolarRiftLifecyclePacket(int phase,int ownerId,UUID owner,long inventoryHash,
        long castIdentity,long fieldEvent,long startedTick,long publishedTick,long untilTick,Vec3 anchor)
        implements CustomPacketPayload {
    public static final long HEALING=2979486803L,EMPOWERING=2979486802L;
    public static final int DEPLOY=0,STOP=1;
    // Current Arc items independently select these same original field actors.
    // See native_skills/arc_rift/shared_field_source_contract.json; retain Arc identity.
    public static final long ARC_HEALING=25156515L,ARC_EMPOWERING=25156514L;
    // The Void items carry the same 40-byte selector records on 80C36DD1.
    // Keep each original item identity for networking, ownership and audio.
    public static final long VOID_HEALING=2209081649L,VOID_EMPOWERING=2209081648L;
    public static boolean voidRift(long hash){return hash==VOID_HEALING||hash==VOID_EMPOWERING;}
    public static boolean arc(long hash){return hash==ARC_HEALING||hash==ARC_EMPOWERING;}
    public static boolean healing(long hash){return hash==HEALING||hash==ARC_HEALING||hash==VOID_HEALING;}
    public static boolean empowering(long hash){return hash==EMPOWERING||hash==ARC_EMPOWERING||hash==VOID_EMPOWERING;}
    public static boolean owns(long hash){return healing(hash)||empowering(hash);}
    public static final Type<SolarRiftLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:solar_rift_lifecycle"));
    public SolarRiftLifecyclePacket {
        if((phase!=DEPLOY&&phase!=STOP)||ownerId<0||owner==null||!owns(inventoryHash)
                ||!GuardianActionIdentity.valid(castIdentity)||fieldEvent<=0||startedTick<0
                ||publishedTick<startedTick||untilTick<=startedTick||anchor==null
                ||!Double.isFinite(anchor.lengthSqr()))throw new IllegalArgumentException("Actual Rift field lifecycle required");
    }
    public SolarRiftLifecyclePacket publishedAt(long tick){return new SolarRiftLifecyclePacket(phase,ownerId,owner,
        inventoryHash,castIdentity,fieldEvent,startedTick,tick,untilTick,anchor);}
    public static final StreamCodec<ByteBuf,SolarRiftLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public SolarRiftLifecyclePacket decode(ByteBuf b){
            try{return new SolarRiftLifecyclePacket(b.readInt(),b.readInt(),new UUID(b.readLong(),b.readLong()),
                b.readLong(),b.readLong(),b.readLong(),b.readLong(),b.readLong(),b.readLong(),
                new Vec3(b.readDouble(),b.readDouble(),b.readDouble()));}
            catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new DecoderException("Invalid Rift lifecycle",e);}
        }
        @Override public void encode(ByteBuf b,SolarRiftLifecyclePacket p){
            b.writeInt(p.phase);b.writeInt(p.ownerId);b.writeLong(p.owner.getMostSignificantBits());b.writeLong(p.owner.getLeastSignificantBits());
            b.writeLong(p.inventoryHash);b.writeLong(p.castIdentity);b.writeLong(p.fieldEvent);b.writeLong(p.startedTick);
            b.writeLong(p.publishedTick);b.writeLong(p.untilTick);b.writeDouble(p.anchor.x);b.writeDouble(p.anchor.y);b.writeDouble(p.anchor.z);
        }
    };
    public static void publish(ServerPlayer owner,net.minecraft.server.level.ServerLevel level,SolarRiftLifecyclePacket field,java.util.Set<UUID> audience){
        if(field.ownerId!=owner.getId()||!field.owner.equals(owner.getUUID()))throw new IllegalArgumentException("Rift belongs to another owner");
        if(field.phase==STOP){
            for(var id:audience){
                var viewer=level.getServer().getPlayerList().getPlayer(id);
                if(viewer!=null&&viewer.serverLevel()==level)NetworkHandler.sendToClientPlayer(field,viewer);
            }
            return;
        }
        var recipients=level.getChunkSource().chunkMap.getPlayers(
                new net.minecraft.world.level.ChunkPos(net.minecraft.core.BlockPos.containing(field.anchor)),false);
        for(var viewer:recipients){
            audience.add(viewer.getUUID());
            NetworkHandler.sendToClientPlayer(field,viewer);
        }
        if(field.phase==DEPLOY&&owner.level()==level&&audience.add(owner.getUUID()))NetworkHandler.sendToClientPlayer(field,owner);
    }
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(SolarRiftLifecyclePacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeSolarRiftPresentation.receive(packet);
    }
}
