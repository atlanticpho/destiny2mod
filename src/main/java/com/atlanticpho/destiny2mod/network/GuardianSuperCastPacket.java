package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The actual accepted super inventory owns its cast presentation. This is
 * metadata for an existing action, never an action or a budget grant. */
public record GuardianSuperCastPacket(int entityId,long inventoryHash,int action,long identity,long start,int duration)
        implements CustomPacketPayload {
    public static final Type<GuardianSuperCastPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_super_cast"));
    public static final StreamCodec<ByteBuf,GuardianSuperCastPacket> STREAM_CODEC=new StreamCodec<>() {
        public GuardianSuperCastPacket decode(ByteBuf buffer){return new GuardianSuperCastPacket(buffer.readInt(),buffer.readLong(),buffer.readInt(),buffer.readLong(),buffer.readLong(),buffer.readInt());}
        public void encode(ByteBuf buffer,GuardianSuperCastPacket value){buffer.writeInt(value.entityId());buffer.writeLong(value.inventoryHash());buffer.writeInt(value.action());buffer.writeLong(value.identity());buffer.writeLong(value.start());buffer.writeInt(value.duration());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianSuperCastPacket packet,IPayloadContext context){
        if(packet.entityId()<0||packet.inventoryHash()<=0||packet.inventoryHash()>0xffffffffL||packet.action()<=0
                ||!GuardianActionIdentity.valid(packet.identity())||packet.start()<0||packet.duration()<=0||packet.duration()>1200)return;
        com.atlanticpho.destiny2mod.client.NativeSuperCastContext.receive(packet);
    }
}
