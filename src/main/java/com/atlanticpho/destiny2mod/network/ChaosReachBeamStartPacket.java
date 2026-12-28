package com.atlanticpho.destiny2mod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Paid beam start time and the current authoritative target frame.
 * Direction carries the sampled endpoint minus the sampled firing origin, in MC axes and blocks. */
public record ChaosReachBeamStartPacket(int actorId, long castIdentity, long rayTick, long sampledTick,
                                        Vec3 endpoint, Vec3 direction, boolean spawnEndpointChild,
                                        float energyFraction,java.util.List<Long> damageTicks) implements CustomPacketPayload {
    public ChaosReachBeamStartPacket {
        damageTicks=java.util.List.copyOf(damageTicks);
    }
    public ChaosReachBeamStartPacket(int actorId,long castIdentity,long rayTick,long sampledTick,Vec3 endpoint,Vec3 direction,boolean spawnEndpointChild){
        this(actorId,castIdentity,rayTick,sampledTick,endpoint,direction,spawnEndpointChild,1,java.util.List.of());
    }
    public ChaosReachBeamStartPacket(int actorId,long castIdentity,long rayTick,long sampledTick,Vec3 endpoint,Vec3 direction){
        this(actorId,castIdentity,rayTick,sampledTick,endpoint,direction,true);
    }
    public static final Type<ChaosReachBeamStartPacket> TYPE =
            new Type<>(ResourceLocation.parse("destiny2mod:chaos_reach_beam_start"));
    public static final StreamCodec<FriendlyByteBuf,ChaosReachBeamStartPacket> STREAM_CODEC =
            StreamCodec.ofMember(ChaosReachBeamStartPacket::write, ChaosReachBeamStartPacket::read);

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(actorId);
        buffer.writeVarLong(castIdentity);
        buffer.writeVarLong(rayTick);
        buffer.writeVarLong(sampledTick);
        buffer.writeVec3(endpoint);
        buffer.writeVec3(direction);
        buffer.writeBoolean(spawnEndpointChild);
        buffer.writeFloat(energyFraction);
        buffer.writeCollection(damageTicks,FriendlyByteBuf::writeVarLong);
    }

    private static ChaosReachBeamStartPacket read(FriendlyByteBuf buffer) {
        return new ChaosReachBeamStartPacket(buffer.readVarInt(), buffer.readVarLong(), buffer.readVarLong(), buffer.readVarLong(),
                buffer.readVec3(), buffer.readVec3(),buffer.readBoolean(),buffer.readFloat(),buffer.readList(FriendlyByteBuf::readVarLong));
    }

    public Type<ChaosReachBeamStartPacket> type() { return TYPE; }

    public static void handle(ChaosReachBeamStartPacket packet, IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.chaosBeamFrame(packet);
    }
}
