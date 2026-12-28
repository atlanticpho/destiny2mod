package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 与 TACZ com.tacz.guns.network.message.ClientMessagePlayerDrawGun 逐字一致（NeoForge Payload 适配）。 */
public record ClientMessagePlayerDrawGun(String reloadEquipment,int slot) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerDrawGun> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_draw_gun"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerDrawGun> STREAM_CODEC =
            StreamCodec.of((b,v)->b.writeUtf(v.reloadEquipment,16).writeByte(v.slot),b->new ClientMessagePlayerDrawGun(b.readUtf(16),b.readUnsignedByte()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void apply(ServerPlayer entity){
        Inventory inventory=entity.getInventory();
        if(slot!=inventory.selected||!com.atlanticpho.destiny2mod.combat.ReloadIntent.validEquipment(reloadEquipment))return;
        com.atlanticpho.destiny2mod.combat.ReloadIntent.equip(entity,reloadEquipment);
        IGunOperator.fromLivingEntity(entity).draw(()->inventory.getItem(inventory.selected));
    }

    public static void handle(ClientMessagePlayerDrawGun message, IPayloadContext context) {
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {

            message.apply(entity);
        }
    }
}
