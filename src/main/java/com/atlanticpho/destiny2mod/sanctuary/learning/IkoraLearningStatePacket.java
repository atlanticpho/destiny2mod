package com.atlanticpho.destiny2mod.sanctuary.learning;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Owner-only learning snapshot, sent on menu query or a completed learning transaction. */
public record IkoraLearningStatePacket(CompoundTag data) implements CustomPacketPayload {
    public static final Type<IkoraLearningStatePacket> TYPE =
        new Type<>(ResourceLocation.parse("destiny2mod:ikora_learning_state"));
    public static final StreamCodec<ByteBuf, IkoraLearningStatePacket> STREAM_CODEC =
        ByteBufCodecs.COMPOUND_TAG.map(IkoraLearningStatePacket::new, IkoraLearningStatePacket::data);
    @Override public Type<IkoraLearningStatePacket> type() { return TYPE; }
    public static void handle(IkoraLearningStatePacket packet, IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.sanctuary.IkoraLearningClient.receive(packet.data());
    }
}

