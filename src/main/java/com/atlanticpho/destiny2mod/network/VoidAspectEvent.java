package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A presentation is identified by server-issued id. End is an exclusive server tick.
 * Only a persistent companion or a held guard may have an open end. */
public record VoidAspectEvent(long id,int owner,UUID uuid,Kind kind,long start,long end,Vec3 point,Vec3 axis,int target,float amount)
        implements CustomPacketPayload {
    public enum Kind { STOP,GUARD,BLOCK,WAVE,SOUL,FLIGHT,DRAIN,TETHER,SIPHON,AXE,CARRY,SLASH,THROW,BLINK,SMOKE,FINISH,AIR_SLASH,AIR_THROW,RELEASE,CLASH }
    public static final Type<VoidAspectEvent> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:void_aspect"));
    public Type<VoidAspectEvent> type(){return TYPE;}
    public static final StreamCodec<ByteBuf,VoidAspectEvent> CODEC=new StreamCodec<>(){
        private Vec3 read(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void write(ByteBuf b,Vec3 v){b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);}
        public VoidAspectEvent decode(ByteBuf b){
            long id=b.readLong();int owner=b.readInt();var uuid=new UUID(b.readLong(),b.readLong());
            int type=b.readUnsignedByte();
            var kinds=Kind.values();
            if(type>=kinds.length)throw new io.netty.handler.codec.DecoderException("Void presentation");
            return new VoidAspectEvent(id,owner,uuid,kinds[type],b.readLong(),b.readLong(),read(b),read(b),b.readInt(),b.readFloat());
        }
        public void encode(ByteBuf b,VoidAspectEvent e){
            b.writeLong(e.id).writeInt(e.owner).writeLong(e.uuid.getMostSignificantBits()).writeLong(e.uuid.getLeastSignificantBits())
             .writeByte(e.kind.ordinal()).writeLong(e.start).writeLong(e.end);
            write(b,e.point);write(b,e.axis);b.writeInt(e.target).writeFloat(e.amount);
        }
    };
    public static void handle(VoidAspectEvent e,IPayloadContext ctx){
        com.atlanticpho.destiny2mod.client.render.VoidAspectView.receive(e);
    }
}
