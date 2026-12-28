package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ArmorBuffPacket(int ticks) implements CustomPacketPayload {
 public static final Type<ArmorBuffPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armor_buff"));
 public static final StreamCodec<ByteBuf,ArmorBuffPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,ArmorBuffPacket::ticks,ArmorBuffPacket::new);
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(ArmorBuffPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.render.armor.ArmorBuffState.receive(p.ticks);}
}
