package com.atlanticpho.destiny2mod.building.door;

import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;

public final class DoorKit extends Item {
    public final DoorType kind;
    DoorKit(DoorType kind) { super(new Properties().stacksTo(16)); this.kind=kind; }

    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag) {
        lines.add(Component.translatable("door.destiny2mod.size",kind.width,kind.height).withColor(0xeabe80));
        lines.add(Component.translatable("door.destiny2mod.control").withColor(0x86d5cd));
    }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        Player player=ctx.getPlayer();
        Level level=ctx.getLevel();
        if (player==null || ctx.getClickedFace()!=Direction.UP) return InteractionResult.FAIL;
        BlockPos root=ctx.getClickedPos().above();
        Direction facing=ctx.getHorizontalDirection().getOpposite();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!install(level,root,facing,kind,player,ctx.getItemInHand())) {
            player.displayClientMessage(Component.translatable("door.destiny2mod.invalid",kind.width,kind.height),true);
            return InteractionResult.FAIL;
        }
        ctx.getItemInHand().consume(1,player);
        level.gameEvent(player,GameEvent.BLOCK_PLACE,root);
        return InteractionResult.CONSUME;
    }

    /** Worldgen owns only the current column. A generated door can straddle two pieces. */
    public static void generateColumn(net.minecraft.world.level.chunk.ChunkAccess chunk, BlockPos root,
                                      Direction facing, DoorType kind, int offset) {
        BlockPos base=root.relative(facing.getCounterClockWise(),offset);
        var column=chunk.getPos();
        for (int y=0;y<kind.height;y++) {
            if (!kind.cell(offset,y)) continue;
            BlockPos p=base.above(y);
            if ((p.getX()>>4)!=column.x||(p.getZ()>>4)!=column.z) throw new IllegalArgumentException("Foreign door column");
            if (chunk.getBlockState(p).hasBlockEntity()) continue;
            if (p.equals(root)) {
                var state=DoorRegistry.ROOT.get().defaultBlockState().setValue(DoorBlock.FACING,facing);
                if (chunk.setBlockState(p,state,false)==null) continue;
                var door=new DoorController(p,state);
                door.init(kind);
                chunk.setBlockEntity(door);
            } else chunk.setBlockState(p,DoorPart.at(root,p,facing),false);
        }
    }

    /** Server-side structure placement. Just like a kit, never carve out an occupied aperture. */
    public static boolean installInStructure(net.minecraft.server.level.ServerLevel level,BlockPos root,Direction facing,DoorType kind) {
        return install(level,root,facing,kind,null,ItemStack.EMPTY);
    }

    private static boolean install(Level level,BlockPos root,Direction facing,DoorType kind,Player player,ItemStack stack) {
        Direction right=facing.getCounterClockWise();
        if (!level.getBlockState(root.below()).isFaceSturdy(level,root.below(),Direction.UP)
                || !level.getEntitiesOfClass(LivingEntity.class,kind.area(root,facing,.5),e->e.isAlive()&&!e.isSpectator()).isEmpty())
            return false;
        for (int x=-kind.width/2;x<=kind.width/2;x++) for (int y=0;y<kind.height;y++) {
            if (!kind.cell(x,y)) continue;
            BlockPos p=root.relative(right,x).above(y);
            if (!level.isInWorldBounds(p) || !level.getWorldBorder().isWithinBounds(p) || !level.hasChunkAt(p)
                    || !level.getBlockState(p).isAir() || (player!=null && (!level.mayInteract(player,p)
                    || !player.mayUseItemAt(p,Direction.UP,stack)))) return false;
        }
        if (!level.setBlock(root,DoorRegistry.ROOT.get().defaultBlockState().setValue(DoorBlock.FACING,facing),Block.UPDATE_CLIENTS))
            return false;
        if (!(level.getBlockEntity(root) instanceof DoorController door)) {
            level.removeBlock(root,false);
            return false;
        }
        door.init(kind);
        for (int x=-kind.width/2;x<=kind.width/2;x++) for (int y=0;y<kind.height;y++) {
            if (!kind.cell(x,y) || (x==0 && y==0)) continue;
            BlockPos p=root.relative(right,x).above(y);
            if (!level.setBlock(p,DoorPart.at(root,p,facing),Block.UPDATE_CLIENTS)) {
                level.setBlockAndUpdate(root,Blocks.AIR.defaultBlockState());
                return false;
            }
        }
        door.sync();
        return true;
    }
}
