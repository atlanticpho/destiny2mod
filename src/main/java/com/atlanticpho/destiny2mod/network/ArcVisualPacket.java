package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ArcVisualPacket(int kind,double x,double y,double z,int duration,int seed) implements CustomPacketPayload {
 public static final Type<ArcVisualPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:arc_visual"));
 public static final StreamCodec<ByteBuf,ArcVisualPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,ArcVisualPacket::kind,ByteBufCodecs.DOUBLE,ArcVisualPacket::x,ByteBufCodecs.DOUBLE,ArcVisualPacket::y,ByteBufCodecs.DOUBLE,ArcVisualPacket::z,ByteBufCodecs.VAR_INT,ArcVisualPacket::duration,ByteBufCodecs.VAR_INT,ArcVisualPacket::seed,ArcVisualPacket::new);
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(ArcVisualPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.ArcClassVisuals.receive(p);}
}
