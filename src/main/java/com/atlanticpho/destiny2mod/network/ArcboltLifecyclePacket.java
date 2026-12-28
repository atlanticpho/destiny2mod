package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
/** One actually accepted paid primary carrier. This does not encode invented chain endpoints. */
public record ArcboltLifecyclePacket(int ownerId,UUID ownerUuid,long castIdentity,long birthTick,long publicationTick,
        int projectileId,UUID projectileUuid,Vec3 position,Vec3 velocity,int phase) implements CustomPacketPayload {
    public static final long INVENTORY_HASH=1582574009L;
    public static final int RELEASE=0,END=1,STOP=2;
    public static final Type<ArcboltLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:arcbolt_primary_lifecycle"));
    public static final StreamCodec<ByteBuf,ArcboltLifecyclePacket> STREAM_CODEC=new StreamCodec<>(){
        public ArcboltLifecyclePacket decode(ByteBuf b){return new ArcboltLifecyclePacket(b.readInt(),uuid(b),b.readLong(),b.readLong(),b.readLong(),b.readInt(),uuid(b),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readUnsignedByte());}
        public void encode(ByteBuf b,ArcboltLifecyclePacket p){b.writeInt(p.ownerId());put(b,p.ownerUuid());b.writeLong(p.castIdentity());b.writeLong(p.birthTick());b.writeLong(p.publicationTick());b.writeInt(p.projectileId());put(b,p.projectileUuid());b.writeDouble(p.position().x);b.writeDouble(p.position().y);b.writeDouble(p.position().z);b.writeDouble(p.velocity().x);b.writeDouble(p.velocity().y);b.writeDouble(p.velocity().z);b.writeByte(p.phase());}
        private UUID uuid(ByteBuf b){return new UUID(b.readLong(),b.readLong());}
        private void put(ByteBuf b,UUID v){b.writeLong(v.getMostSignificantBits());b.writeLong(v.getLeastSignificantBits());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ArcboltLifecyclePacket p,IPayloadContext context){
        if(p.ownerId()<0||p.castIdentity()<=0||p.birthTick()<0||p.publicationTick()<p.birthTick()||p.projectileId()<0||p.phase()<RELEASE||p.phase()>STOP
                ||!Double.isFinite(p.position().lengthSqr())||!Double.isFinite(p.velocity().lengthSqr()))return;
        com.atlanticpho.destiny2mod.client.render.NativeArcboltPresentation.receive(p);
    }
}
