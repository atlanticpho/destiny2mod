package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** A single damage transaction on a selected Guardian. Its carrier and clock belong to the enclosing event. */
public record GuardianDamageReceipt(int targetId, UUID targetUuid, int guardianClass,
        float healthBefore, float healthAfter, float maximumHealth, float shieldBefore, float shieldAfter,
        float overshieldBefore, float overshieldAfter) {
    public static final StreamCodec<ByteBuf, GuardianDamageReceipt> STREAM_CODEC = new StreamCodec<>() {
        @Override public GuardianDamageReceipt decode(ByteBuf b) {
            int target = ByteBufCodecs.VAR_INT.decode(b);
            UUID uuid = new UUID(b.readLong(), b.readLong());
            int guardian = ByteBufCodecs.VAR_INT.decode(b);
            return new GuardianDamageReceipt(target, uuid, guardian, b.readFloat(), b.readFloat(), b.readFloat(),
                    b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat());
        }

        @Override public void encode(ByteBuf b, GuardianDamageReceipt value) {
            ByteBufCodecs.VAR_INT.encode(b, value.targetId);
            b.writeLong(value.targetUuid.getMostSignificantBits());
            b.writeLong(value.targetUuid.getLeastSignificantBits());
            ByteBufCodecs.VAR_INT.encode(b, value.guardianClass);
            b.writeFloat(value.healthBefore);
            b.writeFloat(value.healthAfter);
            b.writeFloat(value.maximumHealth);
            b.writeFloat(value.shieldBefore);
            b.writeFloat(value.shieldAfter);
            b.writeFloat(value.overshieldBefore);
            b.writeFloat(value.overshieldAfter);
        }
    };
}
