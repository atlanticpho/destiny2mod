package com.atlanticpho.destiny2mod.building.door;

import net.minecraft.core.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

abstract class DoorCell extends Block {
    DoorCell() {
        super(Properties.of().strength(3,12).sound(SoundType.METAL).noOcclusion().dynamicShape()
                .pushReaction(PushReaction.BLOCK).noLootTable().isSuffocating((s,l,p)->false).isViewBlocking((s,l,p)->false));
    }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    // Chunk meshing only has a small neighbourhood. Never resolve a remote
    // controller from an ambient-occlusion sample on an adjacent chunk.
    @Override protected float getShadeBrightness(BlockState state,BlockGetter world,BlockPos pos) { return 1f; }
    BlockPos anchor(BlockState s,BlockPos p) { return p; }
    DoorController find(BlockState s,BlockGetter world,BlockPos p) {
        BlockPos pos=anchor(s,p);
        if (world instanceof Level level) {
            if (!level.hasChunkAt(pos)) return null;
        } else if (!(world instanceof PathNavigationRegion)) return null;
        return world.getBlockEntity(pos) instanceof DoorController door && !door.isRemoved() ? door : null;
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext ctx) {
        DoorController door=find(s,w,p);
        return door==null?Shapes.block():door.shape(p);
    }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext ctx) {
        return getShape(s,w,p,ctx);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit) {
        if (!l.isClientSide && player.mayBuild()) {
            DoorController door=find(s,l,p);
            if (door!=null) door.operate(player);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void neighborChanged(BlockState s,Level l,BlockPos p,Block block,BlockPos other,boolean moving) {
        if (!l.isClientSide) {
            DoorController door=find(s,l,p);
            if (door!=null) door.signalDirty=true;
        }
    }
    @Override public ItemStack getCloneItemStack(LevelReader l,BlockPos p,BlockState s) {
        DoorController door=find(s,l,p);
        return door==null?ItemStack.EMPTY:door.kit();
    }
    @Override public boolean onDestroyedByPlayer(BlockState s,Level l,BlockPos p,Player player,
                                                 boolean willHarvest,net.minecraft.world.level.material.FluidState fluid) {
        // The proxy's removal resolves this same root, even across a chunk boundary.
        ItemStack kit=ItemStack.EMPTY;
        if (!l.isClientSide && willHarvest && !player.isCreative()
                && l.getBlockEntity(anchor(s,p)) instanceof DoorController door && !door.isRemoved())
            kit=door.kit();
        boolean removed=super.onDestroyedByPlayer(s,l,p,player,willHarvest,fluid);
        if (removed && !kit.isEmpty()) popResource(l,p,kit);
        return removed;
    }
}

public final class DoorBlock extends DoorCell implements EntityBlock {
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FACING); }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s) { return new DoorController(p,s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState s,BlockEntityType<T> t) {
        return !level.isClientSide && t==DoorRegistry.TYPE.get()?(l,p,state,be)->((DoorController)be).tick():null;
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving) {
        if (!s.is(next.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof DoorController door)
            door.disassemble();
        super.onRemove(s,l,p,next,moving);
    }
}
