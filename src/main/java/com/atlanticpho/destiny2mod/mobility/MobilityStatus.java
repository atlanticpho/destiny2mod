package com.atlanticpho.destiny2mod.mobility;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The navigation hint is authoritative; a summon request is still revalidated. */
public record MobilityStatus(int ghostId, String reason) implements CustomPacketPayload {
    public static final Type<MobilityStatus> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:mobility_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MobilityStatus> CODEC = StreamCodec.of(
        (buffer, value) -> { buffer.writeVarInt(value.ghostId); buffer.writeUtf(value.reason, 128); },
        buffer -> new MobilityStatus(buffer.readVarInt(), buffer.readUtf(128)));

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(MobilityStatus packet, IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.mobility.MobilityClient.receiveStatus(packet);
    }
}
