package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
/** Server-confirmed gun impact including High-Caliber Rounds' approved 10% bonus. */
public record PerkFlinchPacket(float scale) implements CustomPacketPayload {
    public static final Type<PerkFlinchPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","perk_flinch"));
    public static final StreamCodec<ByteBuf,PerkFlinchPacket> CODEC=StreamCodec.composite(ByteBufCodecs.FLOAT,PerkFlinchPacket::scale,PerkFlinchPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(PerkFlinchPacket packet,IPayloadContext context){com.atlanticpho.destiny2mod.client.renderer.other.GunHurtBobTweak.markTimestamp(packet.scale());}
}
