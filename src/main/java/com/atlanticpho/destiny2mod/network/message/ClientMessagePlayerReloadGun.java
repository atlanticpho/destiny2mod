package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Reload input is bound to its original selected weapon, including same-item copies. */
public record ClientMessagePlayerReloadGun(com.atlanticpho.destiny2mod.combat.WeaponActionIdentity weapon,String intent) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerReloadGun> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_reload_gun"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerReloadGun> STREAM_CODEC =
        StreamCodec.of((b,v)->{com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.STREAM_CODEC.encode(b,v.weapon);b.writeUtf(v.intent,64);},
            b->new ClientMessagePlayerReloadGun(com.atlanticpho.destiny2mod.combat.WeaponActionIdentity.STREAM_CODEC.decode(b),b.readUtf(64)));

    public void apply(ServerPlayer entity) {
        if (!weapon.matches(entity)||!com.atlanticpho.destiny2mod.combat.ReloadIntent.matchesEquipment(entity,intent)) return;
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(entity.getMainHandItem())){
            com.atlanticpho.destiny2mod.combat.HeatWeapons.reload(entity,entity.getMainHandItem());return;
        }
        com.atlanticpho.destiny2mod.combat.ReloadIntent.requested(entity,intent,()->IGunOperator.fromLivingEntity(entity).reload());
        var held=entity.getMainHandItem();
        // Every rejected prediction is released, rather than leaving whole
        // magazine/charged guns waiting forever for a nonexistent completion.
        if (entity.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get()) > entity.level().getGameTime()
                && !intent.equals(com.atlanticpho.destiny2mod.combat.ReloadIntent.active(entity))
                && com.atlanticpho.destiny2mod.item.GunItem.synchronizeReload(entity,held,intent))return;
        if (entity.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get()) <= entity.level().getGameTime()
                || !intent.equals(com.atlanticpho.destiny2mod.combat.ReloadIntent.active(entity)))
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                ServerMessageGunReload.notification(entity,held,0,true,0,0,intent),entity);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessagePlayerReloadGun message, IPayloadContext context) {
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[ReloadMsg] handle on {}", context.flow());
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {
            message.apply(entity);
        }
    }
}
