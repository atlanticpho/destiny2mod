package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Current phase and its prerequisites, with the original event times and publication identity. */
public record NativeFistsTrackingPacket(GuardianActionPacket current, int energy, long watermark,
        List<NativeFistsHostFactPacket> facts) implements CustomPacketPayload {
    private static final int MAX_FACTS = 5;
    public static final Type<NativeFistsTrackingPacket> TYPE =
        new Type<>(ResourceLocation.parse("destiny2mod:fists_tracking"));
    public static final StreamCodec<ByteBuf, NativeFistsTrackingPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override public NativeFistsTrackingPacket decode(ByteBuf buffer) {
            var current = GuardianActionPacket.STREAM_CODEC.decode(buffer);
            int energy = buffer.readInt();
            long watermark = buffer.readLong();
            int count = buffer.readUnsignedByte();
            if (count == 0 || count > MAX_FACTS) throw new DecoderException("Invalid Fists tracking state size");
            var facts = new ArrayList<NativeFistsHostFactPacket>(count);
            for (int i = 0; i < count; i++) facts.add(NativeFistsHostFactPacket.STREAM_CODEC.decode(buffer));
            return new NativeFistsTrackingPacket(current, energy, watermark, facts);
        }

        @Override public void encode(ByteBuf buffer, NativeFistsTrackingPacket packet) {
            GuardianActionPacket.STREAM_CODEC.encode(buffer, packet.current());
            buffer.writeInt(packet.energy()).writeLong(packet.watermark()).writeByte(packet.facts().size());
            for (var fact : packet.facts()) NativeFistsHostFactPacket.STREAM_CODEC.encode(buffer, fact);
        }
    };

    public NativeFistsTrackingPacket {
        facts = List.copyOf(facts);
        if (facts.isEmpty() || facts.size() > MAX_FACTS || energy <= 0 || energy > FistsRules.DURATION
                || facts.getFirst().kind() != NativeFistsHostFactPacket.PAID_START
                || facts.getLast().actionIdentity() != current.instance()) {
            throw new IllegalArgumentException("Invalid Fists tracking state");
        }
        var start = facts.getFirst();
        long previous = 0;
        for (var fact : facts) {
            if (fact.paidIdentity() != start.paidIdentity() || fact.ownerId() != current.entityId()
                    || !fact.ownerUuid().equals(start.ownerUuid()) || fact.eventSequence() <= previous
                    || fact.eventSequence() > watermark || fact.serverTick() > current.serverPublishedTick()) {
                throw new IllegalArgumentException("Fists tracking state crosses an owner or timeline");
            }
            previous = fact.eventSequence();
        }
    }

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(NativeFistsTrackingPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> NativeFistsHostFacts.receiveTracking(packet));
    }
}
