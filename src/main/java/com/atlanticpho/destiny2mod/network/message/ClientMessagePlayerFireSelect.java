package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The requested mode change belongs to the weapon held at input time. */
public record ClientMessagePlayerFireSelect(String weaponId) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerFireSelect> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_fire_select"));
    public static final StreamCodec<FriendlyByteBuf,ClientMessagePlayerFireSelect> STREAM_CODEC=StreamCodec.composite(
        net.minecraft.network.codec.ByteBufCodecs.stringUtf8(64),ClientMessagePlayerFireSelect::weaponId,ClientMessagePlayerFireSelect::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessagePlayerFireSelect message, IPayloadContext context) {
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {
            var operator=IGunOperator.fromLivingEntity(entity);
            var stack=entity.getMainHandItem();
            if(!message.weaponId.isEmpty()&&message.weaponId.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack)))
                operator.fireSelect();
        }
    }
}
