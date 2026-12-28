package com.atlanticpho.destiny2mod.range;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Source panel UVs split into repeatable 32px cells; full-cube collision. */
public final class RangeSurfaceBlock extends Block {
    public static final IntegerProperty PHASE=IntegerProperty.create("phase",0,63);
    RangeSurfaceBlock(Properties properties){super(properties);registerDefaultState(defaultBlockState().setValue(PHASE,0));}
    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context){
        var pos=context.getClickedPos();boolean wall=this==RangeBlocks.WALL.get();
        int phase=wall?Math.floorMod(pos.getX()+pos.getZ(),4)+Math.floorMod(pos.getY(),16)*4:Math.floorMod(pos.getX(),4)+Math.floorMod(pos.getZ(),4)*4;
        return defaultBlockState().setValue(PHASE,phase);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(PHASE);}
}
