package com.atlanticpho.destiny2mod.range;

import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/** Neighbour-driven geometry, including closed ends, corners, tees and crossings. */
public final class RangeRailBlock extends Block {
    private static final Direction[] DIR={Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST};
    private static final BooleanProperty[] LINK={BlockStateProperties.NORTH,BlockStateProperties.EAST,BlockStateProperties.SOUTH,BlockStateProperties.WEST};
    private static final String[] MODEL={"rail_single","rail_end_right","rail_end","rail_corner","rail_end","rail_middle","rail_corner","rail_t","rail_end_right","rail_corner","rail_middle","rail_t","rail_corner","rail_t","rail_t","rail_cross"};
    private static final int[] TURN={0,1,0,1,1,1,2,1,0,0,0,0,3,3,2,0};
    RangeRailBlock(Properties props){super(props);var s=stateDefinition.any();for(var p:LINK)s=s.setValue(p,false);registerDefaultState(s);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(LINK);}
    private boolean connects(BlockState state){return state.getBlock() instanceof RangeRailBlock||state.is(RangeBlocks.GATE.get());}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return connections(defaultBlockState(),c.getLevel(),c.getClickedPos());}
    public BlockState connections(BlockState state,BlockGetter level,BlockPos pos){
        for(int i=0;i<4;i++){
            var q=pos.relative(DIR[i]);
            state=link(state,i,level.getBlockState(q),level,q);
        }
        return state;
    }
    private BlockState link(BlockState state,int i,BlockState next,BlockGetter level,BlockPos pos){
        boolean connected=connects(next)||next.is(RangeBlocks.RAIL_STAIRS.get())&&rise(next)==DIR[i];
        if(!connected){
            var below=level.getBlockState(pos.below());
            connected=below.is(RangeBlocks.RAIL_STAIRS.get())&&rise(below)==DIR[i].getOpposite();
        }
        return state.setValue(LINK[i],connected);
    }
    public static Direction rise(BlockState state){return state.getValue(RangeModelBlock.FACING).getClockWise();}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos q){return d.getAxis().isHorizontal()?link(s,RangeShapes.turn(d),n,l,q):s;}
    @Override protected void neighborChanged(BlockState s,Level l,BlockPos p,Block block,BlockPos from,boolean moving){if(!l.isClientSide){var next=connections(s,l,p);if(next!=s)l.setBlock(p,next,3);}}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){int mask=0;for(int i=0;i<4;i++)if(s.getValue(LINK[i]))mask|=1<<i;return RangeShapes.get(MODEL[mask],TURN[mask]);}
    @Override protected BlockState rotate(BlockState s,Rotation rotation){var out=s;for(int i=0;i<4;i++)out=out.setValue(LINK[RangeShapes.turn(rotation.rotate(DIR[i]))],s.getValue(LINK[i]));return out;}
    @Override protected BlockState mirror(BlockState s,Mirror mirror){var out=s;for(int i=0;i<4;i++)out=out.setValue(LINK[RangeShapes.turn(mirror.mirror(DIR[i]))],s.getValue(LINK[i]));return out;}
}
