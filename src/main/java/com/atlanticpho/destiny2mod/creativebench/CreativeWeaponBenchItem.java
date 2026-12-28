package com.atlanticpho.destiny2mod.creativebench;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public final class CreativeWeaponBenchItem extends BlockItem {
    public CreativeWeaponBenchItem(Block block){super(block,new Properties());}
    @Override public InteractionResult place(BlockPlaceContext context){
        if(context.getPlayer()==null||!context.getPlayer().isCreative()||context.getPlayer().isSpectator())return InteractionResult.FAIL;
        return super.place(context);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
        lines.add(Component.translatable("creative_bench.destiny2mod.description"));
    }
}
