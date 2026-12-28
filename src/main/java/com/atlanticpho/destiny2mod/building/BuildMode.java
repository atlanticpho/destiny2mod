package com.atlanticpho.destiny2mod.building;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Transient per-player tool settings. A packet never supplies a target, block state or cost. */
public record BuildMode(int phase, int facing, int join, boolean inward, int wool) implements CustomPacketPayload {
    public static final BuildMode DEFAULT = new BuildMode(-1, -1, -1, false, 0);
    private static final Type<BuildMode> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:building_mode"));
    private static final StreamCodec<RegistryFriendlyByteBuf,BuildMode> CODEC = StreamCodec.of(
            (b,m) -> { b.writeByte(m.phase); b.writeByte(m.facing); b.writeByte(m.join); b.writeBoolean(m.inward); b.writeByte(m.wool); },
            b -> new BuildMode(b.readByte(), b.readByte(), b.readByte(), b.readBoolean(), b.readByte()));

    public static BuildMode of(Player player) {
        return player == null ? DEFAULT : player.getData(BuildParts.MODE);
    }

    public void apply(Player player) {
        if (phase >= -1 && phase < 4 && facing >= -1 && facing < 4 && join >= -1 && join < 3 && wool >= 0 && wool <= 10)
            player.setData(BuildParts.MODE, this);
    }

    @Override public Type<BuildMode> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (mode, ctx) -> mode.apply(ctx.player()));
    }
}
