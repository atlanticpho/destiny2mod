package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 与 TACZ com.tacz.guns.network.message.ClientMessagePlayerBoltGun 逐字一致（NeoForge Payload 适配）。 */
public record ClientMessagePlayerBoltGun() implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerBoltGun> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_bolt_gun"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerBoltGun> STREAM_CODEC = StreamCodec.unit(new ClientMessagePlayerBoltGun());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessagePlayerBoltGun message, IPayloadContext context) {
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {
            IGunOperator.fromLivingEntity(entity).bolt();
        }
    }
}
