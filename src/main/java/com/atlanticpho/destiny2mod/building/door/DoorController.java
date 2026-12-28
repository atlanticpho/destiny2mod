package com.atlanticpho.destiny2mod.building.door;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

public final class DoorController extends BlockEntity {
    private enum Mode { AUTO, MANUAL, REDSTONE }
    private static final VoxelShape[][] SHAPES=new VoxelShape[4][16];
    static {
        for (int i=0;i<4;i++) {
            Direction right=Direction.from2DDataValue(i).getCounterClockWise();
            for (int mask=0;mask<16;mask++) {
                VoxelShape shape=Shapes.empty();
                for (int j=0;j<4;j++) if ((mask&(1<<j))!=0) {
                    double u=(j%2-.5)*.5, v=(j/2)*.5;
                    double x=right.getStepX()*u,z=right.getStepZ()*u;
                    double dx=right.getStepX()==0?.5:.25, dz=right.getStepZ()==0?.5:.25;
                    shape=Shapes.or(shape,Shapes.box(.5+x-dx,v,.5+z-dz,.5+x+dx,v+.5,.5+z+dz));
                }
                SHAPES[i][mask]=shape;
            }
        }
    }
    private DoorType kind=DoorType.S;
    private Mode mode=Mode.AUTO;
    private boolean targetOpen,manualOpen,powered;
    private long start=-200;
    private long holdUntil;
    private AABB sensor,threshold;
    boolean signalDirty=true,disassembling;

    public DoorController(BlockPos pos,BlockState state) {
        super(DoorRegistry.TYPE.get(),pos,state);
        init(kind);
    }
    void init(DoorType type) {
        kind=type;
        double depth=switch(kind){case R->4.2; case G,HA,HB->1.5; default->1;};
        sensor=kind.area(worldPosition,facing(),depth+3.5);
        threshold=kind.area(worldPosition,facing(),depth);
        signalDirty=true;
    }
    public DoorType kind(){return kind;}
    public Direction facing(){return getBlockState().getValue(DoorBlock.FACING);}
    public boolean targetOpen(){return targetOpen;}
    public int age(){return (int)Math.clamp(level.getGameTime()-start,0L,(long)kind.ticks(targetOpen));}
    public float seconds(float partial){return Math.min(targetOpen?kind.opening:kind.closing,(age()+partial)/20f);}
    ItemStack kit(){return new ItemStack(DoorRegistry.KITS.get(kind).get());}

    VoxelShape shape(BlockPos pos) {
        Direction face=facing(),right=face.getCounterClockWise();
        int x=(pos.getX()-worldPosition.getX())*right.getStepX()+(pos.getZ()-worldPosition.getZ())*right.getStepZ();
        int mask=kind.mask(x,pos.getY()-worldPosition.getY(),targetOpen,age());
        return SHAPES[face.get2DDataValue()][mask];
    }
    void operate(Player player) {
        if (player.isShiftKeyDown()) {
            mode=switch(mode){case AUTO->Mode.MANUAL;case MANUAL->Mode.REDSTONE;case REDSTONE->Mode.AUTO;};
            manualOpen=targetOpen;
            signalDirty=true;
        } else {
            if (mode!=Mode.MANUAL) mode=Mode.MANUAL;
            manualOpen=!targetOpen;
        }
        player.displayClientMessage(Component.translatable("door.destiny2mod."+mode.name().toLowerCase(java.util.Locale.ROOT)),true);
        setChanged();
        tick();
    }
    private boolean occupied(AABB area) {
        return !level.getEntitiesOfClass(LivingEntity.class,area,e->e.isAlive()&&!e.isSpectator()).isEmpty();
    }
    private boolean signal() {
        if (!signalDirty) return powered;
        signalDirty=false;
        Direction right=facing().getCounterClockWise();
        for (int x=-kind.width/2;x<=kind.width/2;x++) for (int y=0;y<kind.height;y++) {
            if (!kind.cell(x,y)) continue;
            BlockPos pos=worldPosition.relative(right,x).above(y);
            if (!level.hasChunkAt(pos)) { signalDirty=true; continue; }
            if (level.hasNeighborSignal(pos)) { signalDirty=false; return powered=true; }
        }
        if (!signalDirty) powered=false;
        return powered;
    }
    void tick() {
        long now=level.getGameTime();
        boolean moving=age()<kind.ticks(targetOpen);
        if (mode==Mode.AUTO && !moving && (now+worldPosition.asLong())%4!=0) return;
        if (mode==Mode.AUTO && occupied(sensor)) holdUntil=now+20;
        boolean desired=switch(mode){
            case AUTO -> now<holdUntil;
            case MANUAL -> manualOpen;
            case REDSTONE -> signal();
        };
        if (!desired && (targetOpen || moving) && occupied(threshold)) desired=true;
        if (desired==targetOpen) return;
        // A passing creature can interrupt closing. Restart the opposite clip at the corresponding phase.
        double elapsed=(double)age()/kind.ticks(targetOpen);
        targetOpen=desired;
        start=now-Math.round((1-elapsed)*kind.ticks(targetOpen));
        sync();
    }
    void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),Block.UPDATE_CLIENTS);
    }
    void disassemble() {
        disassembling=true;
        Direction right=facing().getCounterClockWise();
        for (int x=-kind.width/2;x<=kind.width/2;x++) for (int y=0;y<kind.height;y++) {
            if (!kind.cell(x,y)||(x==0&&y==0)) continue;
            BlockPos p=worldPosition.relative(right,x).above(y);
            BlockState state=level.getBlockState(p);
            if (state.getBlock() instanceof DoorPart part && part.anchor(state,p).equals(worldPosition))
                level.removeBlock(p,false);
        }
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup) {
        super.saveAdditional(tag,lookup);
        tag.putString("Kind",kind.name());
        tag.putString("Control",mode.name());
        tag.putBoolean("Manual",manualOpen);
        tag.putBoolean("Open",targetOpen);
        tag.putLong("Start",start);
        tag.putLong("Hold",holdUntil);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup) {
        super.loadAdditional(tag,lookup);
        if (!tag.contains("Kind")) return;
        init(DoorType.valueOf(tag.getString("Kind")));
        mode=Mode.valueOf(tag.getString("Control"));
        manualOpen=tag.getBoolean("Manual");
        targetOpen=tag.getBoolean("Open");
        start=tag.getLong("Start");
        holdUntil=tag.getLong("Hold");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){return saveWithoutMetadata(lookup);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
