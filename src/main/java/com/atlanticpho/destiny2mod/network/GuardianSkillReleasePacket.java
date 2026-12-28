package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Clientbound acknowledgement of an actual server gameplay release. The
 * identity is the packed GuardianActionPacket instance, not an animation tick. */
public record GuardianSkillReleasePacket(int entityId,long castIdentity,long inventoryHash,long serverTick) implements CustomPacketPayload {
    public static final Type<GuardianSkillReleasePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_skill_release"));
    public static final StreamCodec<ByteBuf,GuardianSkillReleasePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public GuardianSkillReleasePacket decode(ByteBuf buffer) {
            return new GuardianSkillReleasePacket(ByteBufCodecs.VAR_INT.decode(buffer),ByteBufCodecs.VAR_LONG.decode(buffer),
                ByteBufCodecs.VAR_LONG.decode(buffer),ByteBufCodecs.VAR_LONG.decode(buffer));
        }
        @Override public void encode(ByteBuf buffer,GuardianSkillReleasePacket packet) {
            ByteBufCodecs.VAR_INT.encode(buffer,packet.entityId());ByteBufCodecs.VAR_LONG.encode(buffer,packet.castIdentity());
            ByteBufCodecs.VAR_LONG.encode(buffer,packet.inventoryHash());ByteBufCodecs.VAR_LONG.encode(buffer,packet.serverTick());
        }
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianSkillReleasePacket packet,IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient.receive(packet);
    }
}
