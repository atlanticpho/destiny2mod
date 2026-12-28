package com.atlanticpho.destiny2mod.network;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record OrbCollectedPacket(UUID id) implements CustomPacketPayload {
 public static final Type<OrbCollectedPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:orb_collected"));
 public static final StreamCodec<ByteBuf,OrbCollectedPacket> STREAM_CODEC=UUIDUtil.STREAM_CODEC.map(OrbCollectedPacket::new,OrbCollectedPacket::id);
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(OrbCollectedPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.render.OrbRenderer.collected(p.id);}
}
