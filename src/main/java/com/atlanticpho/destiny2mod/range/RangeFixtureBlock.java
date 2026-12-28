package com.atlanticpho.destiny2mod.range;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** One rendered fixture; invisible occupied cells provide upper/side interaction and collision. */
public final class RangeFixtureBlock extends RangeModelBlock implements EntityBlock {
    public static final BooleanProperty HANGING=BooleanProperty.create("hanging");
    final int kind;
    private final java.util.List<java.util.Map<BlockPos,VoxelShape>> standing,hanging;
    java.util.Map<BlockPos,VoxelShape> parts(BlockState s){return (s.getValue(HANGING)?hanging:standing).get(RangeShapes.turn(s.getValue(FACING)));}
    RangeFixtureBlock(String model,int kind,Properties props){super(model,props);this.kind=kind;standing=RangeShapes.parts(model);hanging=kind==1?RangeShapes.parts("damage_board_hanging"):standing;registerDefaultState(defaultBlockState().setValue(HANGING,false));}
    @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos,BlockState state){return kind==1||kind==5?new RangeBoardEntity(pos,state):null;}
    @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level,BlockState state,net.minecraft.world.level.block.entity.BlockEntityType<T> type){
        return !level.isClientSide&&type==RangeBlocks.BOARD_ENTITY.get()?(l,p,s,e)->{if(l.getGameTime()%10==0)((RangeBoardEntity)e).refresh();}:null;
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(HANGING);}
    @Override VoxelShape wholeShape(BlockState s){return RangeShapes.get(kind==1&&s.getValue(HANGING)?"damage_board_hanging":model,s.getValue(FACING));}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        var state=super.getStateForPlacement(c).setValue(HANGING,kind==1&&c.getClickedFace()==Direction.DOWN);
        for(var offset:parts(state).keySet()) {
            var pos=c.getClickedPos().offset(offset);
            if(pos.getY()>=c.getLevel().getMaxBuildHeight()||(!offset.equals(BlockPos.ZERO)&&!c.getLevel().getBlockState(pos).canBeReplaced(c)))return null;
        }
        return state;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){placeParts(level,pos,state);}
    public static boolean placeParts(Level level,BlockPos pos,BlockState state){
        if(!(state.getBlock() instanceof RangeFixtureBlock fixture))return false;
        for(var offset:fixture.parts(state).keySet())if(!offset.equals(BlockPos.ZERO)) {
            var target=pos.offset(offset);
            if(level.getBlockState(target).canBeReplaced()&&!level.setBlock(target,RangeBlocks.PART.get().defaultBlockState().setValue(Part.X,offset.getX()+1).setValue(Part.Y,offset.getY()).setValue(Part.Z,offset.getZ()+1),3))return false;
        }
        return true;
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return parts(s).getOrDefault(BlockPos.ZERO,Shapes.empty());}
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(state.getBlock()!=next.getBlock())for(var offset:parts(state).keySet())if(!offset.equals(BlockPos.ZERO)) {
            var p=pos.offset(offset);var s=level.getBlockState(p);
            if(s.is(RangeBlocks.PART.get())&&Part.anchor(s,p).equals(pos))level.removeBlock(p,false);
        }
        super.onRemove(state,level,pos,next,moving);
    }
    InteractionResult use(Level level,Player player){
        if(kind==5)return InteractionResult.PASS;
        if(player instanceof ServerPlayer p) {
            if(!RangeService.inRange(p))p.sendSystemMessage(net.minecraft.network.chat.Component.literal("请使用 /d2range enter 进入靶场。"));
            else if(kind==3)RangeService.rally(p);
            else if(kind==4)RangeService.leave(p);
            else RangeService.send(p,true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){return use(l,player);}
    public static final class Part extends Block {
        public static final IntegerProperty X=IntegerProperty.create("offset_x",0,2),Y=IntegerProperty.create("offset_y",0,2),Z=IntegerProperty.create("offset_z",0,2);
        Part(Properties props){super(props.noLootTable());registerDefaultState(stateDefinition.any().setValue(X,1).setValue(Y,1).setValue(Z,1));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(X,Y,Z);}
        static BlockPos anchor(BlockState s,BlockPos p){return p.offset(1-s.getValue(X),-s.getValue(Y),1-s.getValue(Z));}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
            var anchor=anchor(s,p);var root=l.getBlockState(anchor);
            return root.getBlock() instanceof RangeFixtureBlock f?f.parts(root).getOrDefault(p.subtract(anchor),Shapes.empty()):Shapes.empty();
        }
        @Override protected BlockState updateShape(BlockState s,Direction d,BlockState adjacent,LevelAccessor l,BlockPos p,BlockPos q){return l.getBlockState(anchor(s,p)).getBlock() instanceof RangeFixtureBlock?s:Blocks.AIR.defaultBlockState();}
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){var root=l.getBlockState(anchor(s,p));return root.getBlock() instanceof RangeFixtureBlock f?f.use(l,player):InteractionResult.PASS;}
        @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){
            if(!l.isClientSide){
                var pos=anchor(s,p);
                var root=l.getBlockState(pos);
                if(root.getBlock() instanceof RangeFixtureBlock fixture
                        && fixture.parts(root).containsKey(p.subtract(pos)))
                    l.destroyBlock(pos,!player.isCreative(),player);
            }
            return super.playerWillDestroy(l,p,s,player);
        }
    }
}
