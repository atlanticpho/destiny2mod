package com.atlanticpho.destiny2mod.building;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.*;

public final class WoolLayerBlock extends Block {
    // Only contiguous intervals are representable. The tenth interval is the vanilla full block.
    public static final IntegerProperty CUT = IntegerProperty.create("cut", 1, 9);
    public static final int[] START = {0,0,1,2,3,0,1,2,0,1,0};
    public static final int[] SIZE  = {0,1,1,1,1,2,2,2,3,3,4};
    private static final VoxelShape[] SHAPES = new VoxelShape[10];
    static {
        for (int i=1;i<=9;i++) SHAPES[i]=box(0,4*START[i],0,16,4*(START[i]+SIZE[i]),16);
    }

    private final Block full;

    WoolLayerBlock(DyeColor color) {
        super(Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(color).noOcclusion());
        full = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(color.getName()+"_wool"));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(CUT);
    }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPES[s.getValue(CUT)];
    }

    @Override protected boolean canBeReplaced(BlockState s, BlockPlaceContext ctx) {
        if (!ctx.replacingClickedOnBlock() || !ctx.getItemInHand().is(asItem()) || BuildMode.of(ctx.getPlayer()).wool()!=0)
            return false;
        int i = s.getValue(CUT);
        return switch (ctx.getClickedFace()) {
            case UP -> START[i]+SIZE[i]<4;
            case DOWN -> START[i]>0;
            default -> false;
        };
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        var pos = ctx.getClickedPos();
        var face = ctx.getClickedFace();
        var old = ctx.getLevel().getBlockState(pos);
        int cut = BuildMode.of(ctx.getPlayer()).wool();
        if (old.is(this)) {
            if (!canBeReplaced(old,ctx)) return null;
            int i = old.getValue(CUT);
            cut = interval(START[i]-(face==Direction.DOWN?1:0), SIZE[i]+1);
        } else if (cut==0) {
            var other = ctx.getLevel().getBlockState(pos.relative(face.getOpposite()));
            if (face==Direction.UP) cut=1;
            else if (face==Direction.DOWN) cut=4;
            else if (other.is(this)) cut=other.getValue(CUT);
            else cut=1+Math.clamp((int)Math.floor((ctx.getClickLocation().y-pos.getY())*4),0,3);
        }
        return cut==10 ? full.defaultBlockState() : defaultBlockState().setValue(CUT,cut);
    }

    public static int interval(int start, int size) {
        for (int i=1;i<=10;i++) if (START[i]==start && SIZE[i]==size) return i;
        throw new IllegalArgumentException("Noncontiguous wool interval");
    }

    int count(BlockState state) {
        if (state.is(full)) return 4;
        return state.is(this) ? SIZE[state.getValue(CUT)] : 0;
    }

    @Override protected boolean skipRendering(BlockState s, BlockState other, Direction dir) {
        return (dir.getAxis().isHorizontal() && other==s) || super.skipRendering(s,other,dir);
    }
}
