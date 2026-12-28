package com.atlanticpho.destiny2mod.sanctuary;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A server-owned view; client actions carry identifiers, never reward or progress values. */
public record SanctuaryVendorPacket(int entityId, boolean open, CompoundTag data) implements CustomPacketPayload {
    public static final Type<SanctuaryVendorPacket> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:sanctuary_vendor"));
    public static final StreamCodec<ByteBuf, SanctuaryVendorPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SanctuaryVendorPacket::entityId,
            ByteBufCodecs.BOOL, SanctuaryVendorPacket::open,
            ByteBufCodecs.COMPOUND_TAG, SanctuaryVendorPacket::data, SanctuaryVendorPacket::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(SanctuaryVendorPacket packet, IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorClient.receive(packet);
    }

    public record Action(int entityId, String vendor, String entry, String operation) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:sanctuary_vendor_action"));
        public static final StreamCodec<ByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Action::entityId,
                ByteBufCodecs.stringUtf8(48), Action::vendor,
                ByteBufCodecs.stringUtf8(256), Action::entry,
                ByteBufCodecs.stringUtf8(24), Action::operation, Action::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Action packet, IPayloadContext context) {
            if (context.player() instanceof ServerPlayer player) SanctuaryVendorService.action(player, packet);
        }
    }
}
