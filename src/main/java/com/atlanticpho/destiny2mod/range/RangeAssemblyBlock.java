package com.atlanticpho.destiny2mod.range;

import net.minecraft.core.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Reusable cells of the source-sized 6x4x3 and 4x2x2 industrial cases. */
public final class RangeAssemblyBlock extends RangeModelBlock {
    public static final IntegerProperty PART=IntegerProperty.create("part",0,87);
    public static final IntegerProperty STYLE=IntegerProperty.create("style",0,3);
    RangeAssemblyBlock(Properties props){super("equipment_0",props);registerDefaultState(defaultBlockState().setValue(PART,0).setValue(STYLE,0));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(PART,STYLE);}
    @Override VoxelShape wholeShape(BlockState state){return RangeShapes.get("equipment_"+state.getValue(PART),state.getValue(FACING));}
}
