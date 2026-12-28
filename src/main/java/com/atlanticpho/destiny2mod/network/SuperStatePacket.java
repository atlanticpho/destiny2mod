package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record SuperStatePacket(int entityId,int charge,int remaining,int selection) implements CustomPacketPayload {
    public static final Type<SuperStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:super_state"));
    public static final StreamCodec<ByteBuf,SuperStatePacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,SuperStatePacket::entityId,ByteBufCodecs.VAR_INT,SuperStatePacket::charge,ByteBufCodecs.VAR_INT,SuperStatePacket::remaining,ByteBufCodecs.VAR_INT,SuperStatePacket::selection,SuperStatePacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(SuperStatePacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.SuperClient.receive(p);}
}
