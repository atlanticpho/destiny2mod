package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cancel input is bound to the weapon the player was operating when it was sent. */
public record ClientMessagePlayerCancelReload(com.atlanticpho.destiny2mod.combat.WeaponActionIdentity weapon,String intent) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerCancelReload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_cancel_reload"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerCancelReload> STREAM_CODEC =
        StreamCodec.of((b,v)->{com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.STREAM_CODEC.encode(b,v.weapon);b.writeUtf(v.intent,64);},
            b->new ClientMessagePlayerCancelReload(com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.STREAM_CODEC.decode(b),b.readUtf(64)));

    public void apply(ServerPlayer entity) {
        if (weapon.matches(entity)&&com.atlanticpho.destiny2mod.combat.ReloadIntent.matchesEquipment(entity,intent)
                &&intent.equals(com.atlanticpho.destiny2mod.combat.ReloadIntent.active(entity)))
            IGunOperator.fromLivingEntity(entity).cancelReload();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessagePlayerCancelReload message, IPayloadContext context) {
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {
            message.apply(entity);
        }
    }
}
