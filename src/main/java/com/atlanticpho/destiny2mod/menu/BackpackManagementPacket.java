package com.atlanticpho.destiny2mod.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** An operation on the current bag; never accepts replacement inventories or settings blobs. */
public record BackpackManagementPacket(int container,int action,int slot,boolean match,ItemStack sample) implements CustomPacketPayload {
    public static final Type<BackpackManagementPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:backpack_management"));
    public static final StreamCodec<RegistryFriendlyByteBuf,BackpackManagementPacket> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,BackpackManagementPacket::container,ByteBufCodecs.VAR_INT,BackpackManagementPacket::action,ByteBufCodecs.VAR_INT,BackpackManagementPacket::slot,ByteBufCodecs.BOOL,BackpackManagementPacket::match,ByteBufCodecs.registry(net.minecraft.core.registries.Registries.ITEM).map(item->item.getDefaultInstance(),ItemStack::getItem),BackpackManagementPacket::sample,BackpackManagementPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(BackpackManagementPacket p,IPayloadContext context){
        if(!(context.player() instanceof ServerPlayer player)||player.isSpectator())return;
        var menu=player.containerMenu;
        if(menu.containerId!=p.container||!menu.stillValid(player)||!BackpackManagement.supported(menu)||p.action<0)return;
        var actions=BackpackManagement.Action.values();
        if(p.action>=actions.length)return;
        var action=actions[p.action];
        ItemStack filter=ItemStack.EMPTY;
        if(action==BackpackManagement.Action.MEMORY_SET&&!p.sample.isEmpty()){
            var carried=menu.getCarried();
            filter=carried.is(p.sample.getItem())?carried:p.sample.getItem().getDefaultInstance();
        }
        BackpackManagement.apply(menu,action,p.slot,p.match,filter);
}
}
