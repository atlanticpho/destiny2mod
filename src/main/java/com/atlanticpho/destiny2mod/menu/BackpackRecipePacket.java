package com.atlanticpho.destiny2mod.menu;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client supplies only recipe identity; server independently computes all sources, slots and amounts. */
public record BackpackRecipePacket(int container,ResourceLocation recipe,boolean maximum) implements CustomPacketPayload {
    public static final Type<BackpackRecipePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:backpack_recipe"));
    public static final StreamCodec<ByteBuf,BackpackRecipePacket> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,BackpackRecipePacket::container,ResourceLocation.STREAM_CODEC,BackpackRecipePacket::recipe,ByteBufCodecs.BOOL,BackpackRecipePacket::maximum,BackpackRecipePacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(BackpackRecipePacket packet,IPayloadContext context){
        if(!(context.player() instanceof ServerPlayer player))return;
        var menu=player.containerMenu;if(menu.containerId!=packet.container||!menu.stillValid(player)||player.isSpectator())return;
        var recipe=player.serverLevel().getRecipeManager().byKey(packet.recipe);
        if(recipe.isEmpty()||!(recipe.get().value() instanceof CraftingRecipe crafting))return;
        if(player.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_LIMITED_CRAFTING)&&!player.getRecipeBook().contains(recipe.get()))return;
        var plan=BackpackRecipeTransfer.plan(menu,player,crafting,packet.maximum);
        if(plan.error()==BackpackRecipeTransfer.Error.NONE){plan.apply();menu.broadcastChanges();}
}
}
