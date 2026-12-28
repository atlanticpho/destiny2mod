package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Distinguish a Void cloak from ordinary potion invisibility on tracking clients. */
public record VoidCloakPacket(int entityId,boolean active) implements CustomPacketPayload {
    public static final Type<VoidCloakPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:void_cloak"));
    public static final StreamCodec<ByteBuf,VoidCloakPacket> STREAM_CODEC=StreamCodec.composite(
            ByteBufCodecs.VAR_INT,VoidCloakPacket::entityId,ByteBufCodecs.BOOL,VoidCloakPacket::active,VoidCloakPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(VoidCloakPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.VoidCloakClient.receive(packet);
    }
}
