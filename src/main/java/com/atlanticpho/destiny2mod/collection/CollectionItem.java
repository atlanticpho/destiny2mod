package com.atlanticpho.destiny2mod.collection;

import net.minecraft.world.item.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/** Each original collectible has a real inventory/use entry point. */
public final class CollectionItem extends Item {
    private final CollectionCatalogue.Entry entry;
    public CollectionItem(CollectionCatalogue.Entry entry){super(new Item.Properties().stacksTo(1));this.entry=entry;}
    public CollectionCatalogue.Entry entry(){return entry;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        if(player instanceof ServerPlayer server){
            if(entry.kind().equals("emote"))com.atlanticpho.destiny2mod.mobility.EmoteService.request(server,entry.action());
            else if(!server.isShiftKeyDown())CollectionEquipment.equip(server,entry);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,java.util.List<Component> text,TooltipFlag flag){
        text.add(Component.literal(entry.kind().equals("emote")?"右键播放动作":"右键装备 · 潜行右键预览"));
    }
}
