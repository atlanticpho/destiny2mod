package com.atlanticpho.destiny2mod.network;

import java.util.UUID;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record VoidPriorityPacket(UUID owner,UUID target) implements CustomPacketPayload {
    public static final UUID CLEAR=new UUID(0,0);
    public static final Type<VoidPriorityPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:void_priority"));
    public static final StreamCodec<ByteBuf,VoidPriorityPacket> STREAM_CODEC=StreamCodec.composite(
        UUIDUtil.STREAM_CODEC,VoidPriorityPacket::owner,UUIDUtil.STREAM_CODEC,VoidPriorityPacket::target,VoidPriorityPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(VoidPriorityPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.VoidPriority.receive(packet);
    }
}
