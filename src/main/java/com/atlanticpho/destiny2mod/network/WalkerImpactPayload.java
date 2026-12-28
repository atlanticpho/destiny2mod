package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileImpactEvent;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Exact server impact position, independent of projectile tracking/removal packet order. */
public record WalkerImpactPayload(double x, double y, double z, int kind) implements CustomPacketPayload {
    public static final Type<WalkerImpactPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("destiny2mod", "walker_impact"));
    // Wire order: X/Y/Z doubles followed by a fixed-width int (CANNON=0, MACHINE_GUN=1).
    public static final StreamCodec<ByteBuf, WalkerImpactPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, WalkerImpactPayload::x,
            ByteBufCodecs.DOUBLE, WalkerImpactPayload::y,
            ByteBufCodecs.DOUBLE, WalkerImpactPayload::z,
            ByteBufCodecs.INT, WalkerImpactPayload::kind,
            WalkerImpactPayload::new);

    public WalkerImpactPayload {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || kind < 0 || kind >= WalkerProjectileEntity.Kind.values().length)
            throw new IllegalArgumentException("Invalid Walker impact position or kind");
    }

    public Vec3 position() { return new Vec3(x, y, z); }

    @Override public Type<WalkerImpactPayload> type() { return TYPE; }

    public static void send(ServerLevel level, Vec3 position, WalkerProjectileEntity.Kind kind) {
        var payload = new WalkerImpactPayload(position.x, position.y, position.z, kind.ordinal());
        for (var player : level.players()) {
            if (!(player instanceof FakePlayer) && player.distanceToSqr(position) <= 64.0 * 64.0)
                NetworkHandler.sendToClientPlayer(payload, player);
        }
    }

    public static void handle(WalkerImpactPayload payload, IPayloadContext context) {
        NeoForge.EVENT_BUS.post(
                new WalkerProjectileImpactEvent(payload.position(), payload.kind()));
    }
}
