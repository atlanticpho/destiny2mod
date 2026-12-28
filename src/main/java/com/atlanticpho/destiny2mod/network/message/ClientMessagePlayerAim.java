package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 与 TACZ com.tacz.guns.network.message.ClientMessagePlayerAim 逐字一致（NeoForge Payload 适配）。 */
public record ClientMessagePlayerAim(boolean isAim) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerAim> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_aim"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerAim> STREAM_CODEC = StreamCodec.ofMember(ClientMessagePlayerAim::encode, ClientMessagePlayerAim::decode);

    public static void encode(ClientMessagePlayerAim message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.isAim);
    }

    public static ClientMessagePlayerAim decode(FriendlyByteBuf buf) {
        return new ClientMessagePlayerAim(buf.readBoolean());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessagePlayerAim message, IPayloadContext context) {
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {
            IGunOperator.fromLivingEntity(entity).aim(message.isAim);
        }
    }
}
