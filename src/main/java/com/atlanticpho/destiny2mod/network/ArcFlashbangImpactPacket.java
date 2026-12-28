package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
/** Actual paid Flashbang fuse callback, with immutable birth and later tracking publication. */
public record ArcFlashbangImpactPacket(int ownerId,UUID ownerUuid,long castIdentity,long serverTick,long publicationTick,
        int projectileId,UUID projectileUuid,Vec3 position,boolean stopped) implements CustomPacketPayload {
    public static final long INVENTORY_HASH=2909720723L;
    public static final Type<ArcFlashbangImpactPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:arc_flashbang_impact"));
    public static final StreamCodec<ByteBuf,ArcFlashbangImpactPacket> STREAM_CODEC=new StreamCodec<>(){
        public ArcFlashbangImpactPacket decode(ByteBuf b){return new ArcFlashbangImpactPacket(b.readInt(),new UUID(b.readLong(),b.readLong()),b.readLong(),b.readLong(),b.readLong(),b.readInt(),new UUID(b.readLong(),b.readLong()),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readBoolean());}
        public void encode(ByteBuf b,ArcFlashbangImpactPacket p){b.writeInt(p.ownerId());b.writeLong(p.ownerUuid().getMostSignificantBits());b.writeLong(p.ownerUuid().getLeastSignificantBits());b.writeLong(p.castIdentity());b.writeLong(p.serverTick());b.writeLong(p.publicationTick());b.writeInt(p.projectileId());b.writeLong(p.projectileUuid().getMostSignificantBits());b.writeLong(p.projectileUuid().getLeastSignificantBits());b.writeDouble(p.position().x);b.writeDouble(p.position().y);b.writeDouble(p.position().z);b.writeBoolean(p.stopped());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ArcFlashbangImpactPacket p,IPayloadContext context){
        if(p.ownerId()<0||p.castIdentity()<=0||p.serverTick()<0||p.publicationTick()<p.serverTick()||p.projectileId()<0
                ||!Double.isFinite(p.position().x)||!Double.isFinite(p.position().y)||!Double.isFinite(p.position().z))return;
        com.atlanticpho.destiny2mod.client.render.NativeArcFlashbangPresentation.receive(p);
    }
}
