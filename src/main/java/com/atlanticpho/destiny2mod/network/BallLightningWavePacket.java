package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Emitted by the discharge itself, including when a single-wave carrier is removed that tick. */
public record BallLightningWavePacket(int owner, UUID ownerUuid, long cast, UUID projectile,
                                      Vec3 point, Vec3 direction, int wave, boolean last) implements CustomPacketPayload {
    public static final Type<BallLightningWavePacket> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:ball_lightning_wave"));
    public static final StreamCodec<FriendlyByteBuf,BallLightningWavePacket> STREAM_CODEC =
            StreamCodec.ofMember(BallLightningWavePacket::write, BallLightningWavePacket::read);

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(owner);
        buf.writeUUID(ownerUuid);
        buf.writeVarLong(cast);
        buf.writeUUID(projectile);
        buf.writeVec3(point);
        buf.writeVec3(direction);
        buf.writeByte(wave);
        buf.writeBoolean(last);
    }

    private static BallLightningWavePacket read(FriendlyByteBuf buf) {
        return new BallLightningWavePacket(buf.readVarInt(),buf.readUUID(),buf.readVarLong(),buf.readUUID(),
                buf.readVec3(),buf.readVec3(),buf.readUnsignedByte(),buf.readBoolean());
    }

    public static final int FIELD_CANCELLED = 0;

    public static void publish(ServerPlayer owner, GuardianSkillProjectileEntity carrier, int wave,
                               boolean last, java.util.Set<UUID> fieldViewers) {
        var point = carrier.position();
        BallLightningWavePacket cancelled=null,discharge=null;
        for(var player:owner.serverLevel().players()){
            if (player.level() != carrier.level() || !player.connection.hasChannel(TYPE)) continue;
            var viewer = player.getUUID();
            if (wave != FIELD_CANCELLED && (player == owner || player.distanceToSqr(point) < 96 * 96)) {
                if(discharge==null)discharge=new BallLightningWavePacket(owner.getId(),owner.getUUID(),carrier.castIdentity(),carrier.getUUID(),point,carrier.launchDirection(),wave,last);
                NetworkHandler.sendToClientPlayer(discharge,player);
                if (!last) fieldViewers.add(viewer);
            } else if (fieldViewers.remove(viewer)) {
                if(cancelled==null)cancelled=new BallLightningWavePacket(owner.getId(),owner.getUUID(),carrier.castIdentity(),carrier.getUUID(),point,carrier.launchDirection(),FIELD_CANCELLED,true);
                NetworkHandler.sendToClientPlayer(cancelled,player);
            }
        }
        if (last) fieldViewers.clear();
    }

    public Type<BallLightningWavePacket> type() { return TYPE; }

    public static void handle(BallLightningWavePacket fact, IPayloadContext ctx) {
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.discharge(fact);
    }
}
