package com.atlanticpho.destiny2mod.building;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class PartItem extends BlockItem {
    PartItem(Block block) { super(block, new Properties()); }

    private int cost(BlockPlaceContext ctx, BlockState next) {
        if (!(getBlock() instanceof WoolLayerBlock wool)) return 1;
        return wool.count(next) - wool.count(ctx.getLevel().getBlockState(ctx.getClickedPos()));
    }

    @Override public BlockState getPlacementState(BlockPlaceContext ctx) {
        BlockState next = super.getPlacementState(ctx);
        if (next==null) return null;
        int cost = cost(ctx,next);
        return cost>0 && (ctx.getItemInHand().getCount()>=cost ||
                ctx.getPlayer()!=null && ctx.getPlayer().getAbilities().instabuild) ? next : null;
    }

    @Override protected boolean placeBlock(BlockPlaceContext ctx, BlockState next) {
        int extra = cost(ctx,next)-1;
        if (!super.placeBlock(ctx,next)) return false;
        // BlockItem consumes one in the normal successful placement path.
        if (extra>0) ctx.getItemInHand().consume(extra,ctx.getPlayer());
        return true;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flags) {
        super.appendHoverText(stack,ctx,lines,flags);
        lines.add(Component.translatable("building.destiny2mod.hint").withColor(0x86d5cd));
    }
}
