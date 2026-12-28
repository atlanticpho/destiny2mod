package com.atlanticpho.destiny2mod.building.door;

import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;

/** Offset to the sole controller, even across chunk boundaries. */
final class DoorPart extends DoorCell {
    private static final IntegerProperty DX=IntegerProperty.create("column",0,32);
    private static final IntegerProperty DY=IntegerProperty.create("row",0,20);
    private static final BooleanProperty Z=BooleanProperty.create("along_z");
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(DX,DY,Z); }
    static BlockState at(BlockPos root,BlockPos p,Direction face) {
        boolean alongZ=face.getAxis()==Direction.Axis.X;
        int dx=alongZ?p.getZ()-root.getZ():p.getX()-root.getX();
        return DoorRegistry.PART.get().defaultBlockState().setValue(DX,dx+16)
                .setValue(DY,p.getY()-root.getY()).setValue(Z,alongZ);
    }
    @Override BlockPos anchor(BlockState s,BlockPos p) {
        int offset=16-s.getValue(DX);
        return s.getValue(Z)?p.offset(0,-s.getValue(DY),offset):p.offset(offset,-s.getValue(DY),0);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving) {
        if (!l.isClientSide && !s.is(next.getBlock())) {
            BlockPos origin=anchor(s,p);
            if (l.getBlockState(origin).is(DoorRegistry.ROOT.get()) &&
                    l.getBlockEntity(origin) instanceof DoorController d && !d.disassembling)
                l.removeBlock(origin,false);
        }
        super.onRemove(s,l,p,next,moving);
    }
}
