package com.atlanticpho.destiny2mod.building;

import java.util.List;
import net.minecraft.core.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

public final class PlateBlock extends Block {
    public enum Join implements StringRepresentable {
        STRAIGHT, OUTER, INNER;
        public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final List<Direction> SIDES = List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
    public static final DirectionProperty FACE = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty INWARD = BooleanProperty.create("inward");
    public static final IntegerProperty PHASE = IntegerProperty.create("phase", 0, 3);
    public static final EnumProperty<Join> JOIN = EnumProperty.create("join", Join.class);
    private static final VoxelShape[][][][] SHAPES = new VoxelShape[4][3][4][2];

    static {
        for (Direction side : SIDES) for (Join join : Join.values()) for (int phase=0; phase<4; phase++) {
            for (int rev=0; rev<2; rev++) {
                VoxelShape shape = Shapes.empty();
                for (int i=0; i<4; i++) {
                    double width = phase*4+i+0.5;
                    if (rev==1) width = 16-width;
                    VoxelShape row = strip(side, width, i*4);
                    if (join != Join.STRAIGHT)
                        row = Shapes.joinUnoptimized(row, strip(side.getClockWise(), width, i*4),
                                join == Join.INNER ? BooleanOp.OR : BooleanOp.AND);
                    shape = Shapes.joinUnoptimized(shape, row, BooleanOp.OR);
                }
                SHAPES[side.get2DDataValue()][join.ordinal()][phase][rev] = shape.optimize();
            }
        }
    }

    private static VoxelShape strip(Direction dir, double t, int y) {
        return switch(dir) {
            case NORTH -> box(0,y,16-t,16,y+4,16);
            case EAST -> box(0,y,0,t,y+4,16);
            case SOUTH -> box(0,y,0,16,y+4,t);
            case WEST -> box(16-t,y,0,16,y+4,16);
            default -> throw new IllegalArgumentException();
        };
    }

    PlateBlock() {
        super(Properties.ofFullCopy(Blocks.RED_TERRACOTTA).noOcclusion().requiresCorrectToolForDrops());
        registerDefaultState(defaultBlockState().setValue(FACE,Direction.NORTH).setValue(JOIN,Join.STRAIGHT));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(FACE, JOIN, PHASE, INWARD);
    }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPES[s.getValue(FACE).get2DDataValue()][s.getValue(JOIN).ordinal()][s.getValue(PHASE)][s.getValue(INWARD)?1:0];
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        var mode = BuildMode.of(ctx.getPlayer());
        var pos = ctx.getClickedPos();
        var level = ctx.getLevel();
        var clicked = ctx.getClickedFace();
        var source = level.getBlockState(pos.relative(clicked.getOpposite()));
        var below = level.getBlockState(pos.below());
        Direction face = clicked.getAxis().isHorizontal() ? clicked : ctx.getHorizontalDirection().getOpposite();
        Join join = Join.STRAIGHT;
        boolean inward = mode.inward();
        int phase = 0;
        // A lateral click copies the run. A click on the backing can also continue a vertical run.
        if (source.is(this) && clicked.getAxis().isHorizontal() && source.getValue(JOIN)==Join.STRAIGHT
                && source.getValue(FACE).getAxis()!=clicked.getAxis()) {
            face = source.getValue(FACE);
            phase = source.getValue(PHASE);
            if (mode.phase()<0) inward = source.getValue(INWARD);
        } else if (below.is(this) && below.getValue(PHASE)<3 &&
                (clicked==Direction.UP || below.getValue(FACE)==face || below.getValue(JOIN)!=Join.STRAIGHT)) {
            phase = below.getValue(PHASE)+1;
            face = below.getValue(FACE);
            join = below.getValue(JOIN);
            if (mode.phase()<0) inward = below.getValue(INWARD);
        }
        if (mode.phase()>=0) phase = mode.phase();
        if (mode.facing()>=0) face = SIDES.get(mode.facing());
        if (mode.join()>=0) join = Join.values()[mode.join()];
        if (mode.join()<0 && mode.facing()<0) {
            // A NE outer corner meets the N-facing strip to its west and the E-facing strip to its south.
            boolean found = false;
            for (Direction first : SIDES) {
                Direction second = first.getClockWise();
                for (int side=0;side<2;side++) {
                    boolean inner=side==1;
                    var left = level.getBlockState(pos.relative(inner ? second : second.getOpposite()));
                    var right = level.getBlockState(pos.relative(inner ? first : first.getOpposite()));
                    if (!straight(left, first) || !straight(right, second)) continue;
                    if (found || !left.getValue(PHASE).equals(right.getValue(PHASE))
                            || !left.getValue(INWARD).equals(right.getValue(INWARD))) return null;
                    if (mode.phase()>=0 && (phase!=left.getValue(PHASE) || inward!=left.getValue(INWARD))) return null;
                    found = true;
                    phase = left.getValue(PHASE);
                    inward = left.getValue(INWARD);
                    face = first;
                    join = inner ? Join.INNER : Join.OUTER;
                }
            }
        }
        return defaultBlockState().setValue(FACE,face).setValue(PHASE,phase).setValue(INWARD,inward).setValue(JOIN,join);
    }

    private boolean straight(BlockState state, Direction side) {
        return state.is(this) && state.getValue(FACE)==side && state.getValue(JOIN)==Join.STRAIGHT;
    }

    @Override protected BlockState rotate(BlockState s, Rotation r) {
        return s.setValue(FACE, r.rotate(s.getValue(FACE)));
    }

    @Override protected BlockState mirror(BlockState s, Mirror mirror) {
        Direction face = mirror.mirror(s.getValue(FACE));
        if (mirror!=Mirror.NONE && s.getValue(JOIN)!=Join.STRAIGHT) face = face.getCounterClockWise();
        return s.setValue(FACE, face);
    }
}
