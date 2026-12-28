package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.ClientLightData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 服务端 -> 客户端：同步玩家当前光等与光等上限，供 HUD 显示。 */
public record SyncLightDataPacket(int currentLight, int lightCap) implements CustomPacketPayload {
    public static final Type<SyncLightDataPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "sync_light"));

    public static final StreamCodec<ByteBuf, SyncLightDataPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, SyncLightDataPacket::currentLight,
        ByteBufCodecs.INT, SyncLightDataPacket::lightCap,
        SyncLightDataPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncLightDataPacket packet, IPayloadContext context) {
        ClientLightData.currentLight = packet.currentLight();
        ClientLightData.lightCap = packet.lightCap();
    }
}
