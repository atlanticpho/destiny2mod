package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Owner-only anchor captured on payment. Animation previews never publish it. */
public record CastLiftPacket(int owner,long instance,long start,double y) implements CustomPacketPayload {
    public static final Type<CastLiftPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","cast_lift"));
    public static final StreamCodec<ByteBuf,CastLiftPacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,CastLiftPacket::owner,ByteBufCodecs.VAR_LONG,CastLiftPacket::instance,
        ByteBufCodecs.VAR_LONG,CastLiftPacket::start,ByteBufCodecs.DOUBLE,CastLiftPacket::y,CastLiftPacket::new);
    @Override public Type<CastLiftPacket> type(){return TYPE;}
    public static void handle(CastLiftPacket p,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient.lift(p);
    }
}
