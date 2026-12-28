package com.atlanticpho.destiny2mod.ghost;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GhostRequest(int action) implements CustomPacketPayload {
    public static final int TOGGLE = 0, INTERACT = 1, RECALL = 2;
    public static final Type<GhostRequest> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:ghost_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GhostRequest> CODEC = StreamCodec.of(
        (b, p) -> b.writeByte(p.action), b -> new GhostRequest(b.readUnsignedByte()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(GhostRequest request, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) GhostService.request(player, request.action);
    }
}
