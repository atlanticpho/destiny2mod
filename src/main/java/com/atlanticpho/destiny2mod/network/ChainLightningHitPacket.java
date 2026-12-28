package com.atlanticpho.destiny2mod.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Primary presentation follows the server sweep. Damage edges additionally carry the actual recipient. */
public record ChainLightningHitPacket(int owner, UUID ownerUuid, long cast, int target, UUID targetUuid,
                                     Vec3 start, Vec3 end, boolean primary) implements CustomPacketPayload {
    public static final Type<ChainLightningHitPacket> TYPE =
            new Type<>(ResourceLocation.parse("destiny2mod:chain_lightning_hit"));
    public static final StreamCodec<FriendlyByteBuf,ChainLightningHitPacket> STREAM_CODEC =
            StreamCodec.ofMember(ChainLightningHitPacket::write,ChainLightningHitPacket::read);

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(owner);
        buf.writeUUID(ownerUuid);
        buf.writeVarLong(cast);
        buf.writeVarInt(target);
        buf.writeUUID(targetUuid);
        buf.writeVec3(start);
        buf.writeVec3(end);
        buf.writeBoolean(primary);
    }

    private static ChainLightningHitPacket read(FriendlyByteBuf buf) {
        return new ChainLightningHitPacket(buf.readVarInt(),buf.readUUID(),buf.readVarLong(),
                buf.readVarInt(),buf.readUUID(),buf.readVec3(),buf.readVec3(),buf.readBoolean());
    }

    public static void publish(ServerPlayer caster,long cast,LivingEntity target,Vec3 start,Vec3 end,boolean primary) {
        send(caster,new ChainLightningHitPacket(caster.getId(),caster.getUUID(),cast,target.getId(),target.getUUID(),start,end,primary));
    }

    public static void flightOnly(ServerPlayer caster,long cast,Vec3 start,Vec3 stop) {
        send(caster,new ChainLightningHitPacket(caster.getId(),caster.getUUID(),cast,-1,net.minecraft.Util.NIL_UUID,start,stop,true));
    }

    private static void send(ServerPlayer caster,ChainLightningHitPacket packet) {
        for(var viewer:caster.serverLevel().players()) {
            if((viewer==caster || viewer.distanceToSqr(packet.end())<96*96)
                    && viewer.connection.hasChannel(TYPE))
                NetworkHandler.sendToClientPlayer(packet,viewer);
        }
    }

    public Type<ChainLightningHitPacket> type(){return TYPE;}

    public static void handle(ChainLightningHitPacket hit,IPayloadContext ctx) {
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.chainHit(hit);
    }
}
