package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record AbilityStatePacket(int cooldown,int casting,boolean available,boolean rally,boolean thruster) implements CustomPacketPayload {
    public AbilityStatePacket(int cooldown,int casting,boolean available,boolean rally){this(cooldown,casting,available,rally,false);}
    public static final Type<AbilityStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:ability_state"));
    public static final StreamCodec<ByteBuf,AbilityStatePacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,AbilityStatePacket::cooldown,
        ByteBufCodecs.VAR_INT,AbilityStatePacket::casting,ByteBufCodecs.BOOL,AbilityStatePacket::available,ByteBufCodecs.BOOL,AbilityStatePacket::rally,ByteBufCodecs.BOOL,AbilityStatePacket::thruster,AbilityStatePacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(AbilityStatePacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.AbilityClient.receive(p);}
}
