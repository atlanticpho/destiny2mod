package com.atlanticpho.destiny2mod.range;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Combined stair and inclined handrail; refresh the landing one cell above. */
public final class RangeStairRailBlock extends RangeModelBlock {
    RangeStairRailBlock(Properties properties){super("rail_stairs",properties);}
    @Override protected void onPlace(BlockState state,Level level,BlockPos pos,BlockState old,boolean moving){
        super.onPlace(state,level,pos,old,moving);level.updateNeighborsAt(pos.above(),this);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        super.onRemove(state,level,pos,next,moving);level.updateNeighborsAt(pos.above(),this);
    }
}
