package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.menu.InfusionMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端 -> 服务端：请求执行灌注（由灌注界面按钮触发）。
 * 服务端找到对应容器后二次校验并执行。
 */
public record InfuseRequestPacket(int containerId) implements CustomPacketPayload {
    public static final Type<InfuseRequestPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "infuse_request"));

    public static final StreamCodec<ByteBuf, InfuseRequestPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, InfuseRequestPacket::containerId,
        InfuseRequestPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(InfuseRequestPacket packet, IPayloadContext context) {
        if (!context.flow().isServerbound()) return;
        if (context.player() instanceof ServerPlayer sp
            && sp.containerMenu instanceof InfusionMenu menu
            && menu.containerId == packet.containerId()) {
            menu.infuse(sp);
        }
    }
}
