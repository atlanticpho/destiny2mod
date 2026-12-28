package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server-owned aspect actors. Persistent presentations end on a matching STOP. */
public record ArcAspectEvent(long id,int owner,UUID uuid,Kind kind,long start,Vec3 point,int target,UUID targetUuid,Vec3 releaseOrigin)
        implements CustomPacketPayload {
    public enum Kind { STOP, SOUL, SENTRY, TRACE, SHIELD, ASCEND, TEMPEST, SURGE, JOLT, BLIND, SHOCK, SURGE_RELEASE, TEMPEST_RELEASE, SOUL_EXIT, SOUL_SHOT, SOUL_AMPLIFIED, SHIELD_BROKEN, SURGE_HIT, SURGE_ABSORBED }
    public static final Type<ArcAspectEvent> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:arc_aspect"));
    public Type<ArcAspectEvent> type(){return TYPE;}
    public static final StreamCodec<ByteBuf,ArcAspectEvent> CODEC=new StreamCodec<>(){
        public ArcAspectEvent decode(ByteBuf b){
            long id=b.readLong();int owner=b.readInt();var uuid=new UUID(b.readLong(),b.readLong());
            int type=b.readUnsignedByte();
            var kinds=Kind.values();
            if(type>=kinds.length)throw new io.netty.handler.codec.DecoderException("Arc aspect");
            var kind=kinds[type];long start=b.readLong();
            var point=new Vec3(b.readDouble(),b.readDouble(),b.readDouble());
            int target=b.readInt();var targetId=new UUID(b.readLong(),b.readLong());
            var origin=kind==Kind.TEMPEST_RELEASE?new Vec3(b.readDouble(),b.readDouble(),b.readDouble()):point;
            return new ArcAspectEvent(id,owner,uuid,kind,start,point,target,targetId,origin);
        }
        public void encode(ByteBuf b,ArcAspectEvent e){
            b.writeLong(e.id).writeInt(e.owner).writeLong(e.uuid.getMostSignificantBits()).writeLong(e.uuid.getLeastSignificantBits())
                .writeByte(e.kind.ordinal()).writeLong(e.start).writeDouble(e.point.x).writeDouble(e.point.y).writeDouble(e.point.z)
                .writeInt(e.target).writeLong(e.targetUuid.getMostSignificantBits()).writeLong(e.targetUuid.getLeastSignificantBits());
            if(e.kind==Kind.TEMPEST_RELEASE)b.writeDouble(e.releaseOrigin.x).writeDouble(e.releaseOrigin.y).writeDouble(e.releaseOrigin.z);
        }
    };
    public static void handle(ArcAspectEvent e,IPayloadContext ctx){
        com.atlanticpho.destiny2mod.client.render.ArcAspectView.receive(e);
    }
}
