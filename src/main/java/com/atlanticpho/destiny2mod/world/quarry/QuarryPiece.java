package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.building.door.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

final class QuarryPiece extends StructurePiece {
    private final QuarryPlan p;
    private final boolean west;
    private final Rotation rot;

    QuarryPiece(QuarryPlan plan,boolean west) {
        super(QuarryStructure.PIECE.get(),0,BoundingBox.fromCorners(
            new BlockPos(plan.wx(west?-133:0,-91),plan.y()-64,plan.wz(west?-133:0,-91)),
            new BlockPos(plan.wx(west?-1:155,91),plan.y()+174,plan.wz(west?-1:155,91))));
        this.p=plan;
        this.west=west;
        rot=Rotation.values()[p.turn()];
    }
    QuarryPiece(StructurePieceSerializationContext context,CompoundTag tag) {
        super(QuarryStructure.PIECE.get(),tag);
        p=new QuarryPlan(tag.getInt("X"),tag.getInt("Y"),tag.getInt("Z"),tag.getInt("Turn"),tag.getInt("A"),tag.getInt("B"));
        west=tag.getBoolean("West");
        if(p.turn()<0||p.turn()>3||Math.abs((long)p.rearA()-p.y()-54)>25
                ||Math.abs((long)p.rearB()-p.y()-54)>25)
            throw new IllegalArgumentException("Invalid saved quarry plan");
        rot=Rotation.values()[p.turn()];
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag) {
        tag.putInt("X",p.x()); tag.putInt("Y",p.y()); tag.putInt("Z",p.z());
        tag.putInt("Turn",p.turn()); tag.putInt("A",p.rearA()); tag.putInt("B",p.rearB());
        tag.putBoolean("West",west);
    }
    private BlockPos world(int x,int h,int z) {return new BlockPos(p.wx(x,z),p.y()+h,p.wz(x,z));}
    private static final Direction[] SIDES={Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST};
    private static boolean rock(BlockState state) {
        return state.isSolid() && state.getFluidState().isEmpty() && !(state.getBlock() instanceof FallingBlock);
    }
    private static boolean put(ChunkAccess chunk,BlockPos pos,BlockState state) {
        var old=chunk.getBlockState(pos);
        if (old==state || old.hasBlockEntity() || old.getBlock().defaultDestroyTime()<0) {
            return false;
        }
        return chunk.setBlockState(pos,state,false)!=null;
    }
    private static BlockState stone(int y) {
        return (y<0?Blocks.DEEPSLATE:Blocks.STONE).defaultBlockState();
    }
    private void earth(ChunkAccess chunk,BlockPos.MutableBlockPos pos,int u,int v,QuarryData.Column c) {
        int top=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,pos.getX(),pos.getZ())+1;
        int kind=c==null?0:c.kind();
        int soil=top;
        while (soil>p.y()-64) {
            var block=chunk.getBlockState(pos.setY(soil-1));
            if (!block.is(net.minecraft.tags.BlockTags.LOGS) && !block.is(net.minecraft.tags.BlockTags.LEAVES)
                    && !block.is(Blocks.RED_MUSHROOM_BLOCK) && !block.is(Blocks.BROWN_MUSHROOM_BLOCK)
                    && !block.is(Blocks.MUSHROOM_STEM) && (block.isSolid() || !block.getFluidState().isEmpty())) break;
            soil--;
        }
        int h=c==null?soil:p.floor(c);
        boolean tunnel=c!=null && c.end()<200;
        int limit=tunnel?p.y()+c.end():top;
        boolean trim=kind==2 || kind==9;
        if (trim && soil<=h) {
            h=soil;
            if(kind==2) limit=h;
        }
        if (c!=null && (kind!=2 || soil>h)) QuarryFinish.mark(chunk,pos,h,tunnel?limit:chunk.getMaxBuildHeight());
        else if (QuarryStructure.data.flight[u+160][v+100]) QuarryFinish.mark(chunk,pos,soil,chunk.getMaxBuildHeight());
        int bottom=h-2,roof=0;
        // Line the high side of every exposed cut, including the two start boundaries.
        for(Direction side:SIDES) {
            var n=QuarryStructure.data.get(u+side.getStepX(),v+side.getStepZ());
            if(n==null) continue;
            bottom=Math.min(bottom,p.floor(n));
            if(n.end()<200) roof=Math.max(roof,p.y()+n.end());
            else if(tunnel && p.floor(n)<top) {
                // A spring behind the face directly above a portal can spill down onto the door.
                QuarryFinish.line(chunk,pos,limit,top);
            }
        }
        if (c==null && roof==0 && bottom>=soil-2) return;
        if (kind!=0) {
            for(int y=h;y<limit;y++) {
                pos.setY(y);
                if (!chunk.getBlockState(pos).isAir()) put(chunk,pos,Blocks.AIR.defaultBlockState());
            }
            if (tunnel) {
                for(int y=limit;y<Math.max(limit+2,roof);y++) {
                    pos.setY(y);
                    if (!rock(chunk.getBlockState(pos))) put(chunk,pos,stone(y));
                }
            }
        }
        if (c==null && roof>0) h=Math.max(h,roof);
        int stable=0;
        boolean bearing=kind==6 || kind==7 || kind==8;
        for(int y=h-1; y>=p.y()-64 && (y>=bottom || bearing && stable<3);y--) {
            pos.setY(y);
            var state=chunk.getBlockState(pos);
            stable=rock(state)?stable+1:0;
            if (stable==0 && (c!=null || roof!=0 || !state.getFluidState().isEmpty())) put(chunk,pos,stone(y));
        }
        if (kind==1 || kind==4 && !tunnel || kind==3 && !tunnel) {
            pos.setY(h-1);
            var state=chunk.getBlockState(pos);
            if (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL))
                put(chunk,pos,stone(h-1));
        }
        if (kind==7) put(chunk,pos.setY(h-1),Blocks.POLISHED_ANDESITE.defaultBlockState());
    }
    boolean intersectsRoom(BlockPos center) {
        for (int x=center.getX()-4;x<=center.getX()+4;x++) for (int z=center.getZ()-4;z<=center.getZ()+4;z++) {
            var c=QuarryStructure.data.get(p.u(x,z),p.v(x,z));
            if (c==null || center.getY()+5<p.floor(c)-2) continue;
            if (c.end()==200 || center.getY()-1<=p.y()+c.end()) return true;
        }
        return false;
    }
    @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator gen,RandomSource random,
                                       BoundingBox clip,ChunkPos cp,BlockPos origin) {
        var chunk=level.getChunk(cp.x,cp.z);
        var pos=new BlockPos.MutableBlockPos();
        var palette=QuarryStructure.palette[p.turn()];
        for (int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++) for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
            int u=p.u(x,z),v=p.v(x,z);
            if ((u<0)!=west || !getBoundingBox().isInside(pos.set(x,p.y(),z))) continue;
            var c=QuarryStructure.data.get(u,v);
            earth(chunk,pos,u,v,c);
            if (c==null) continue;
            int base=c.landing()!=null ? p.floor(c)-c.h() : p.y();
            if (c.kind()==1 || c.levels().length>0) QuarryFinish.hardware(chunk,pos,c,base,p.turn());
            for(int i=0;i<c.levels().length;i++) {
                var state=palette[Byte.toUnsignedInt(c.blocks()[i])];
                pos.setY(base+c.levels()[i]);
                if (!clip.isInside(pos) || !put(chunk,pos,state)) continue;
                if (state.is(Blocks.CHEST) || state.is(Blocks.BARREL)) {
                    BlockPos root=pos.immutable();
                    RandomizableContainerBlockEntity box=state.is(Blocks.CHEST)?new ChestBlockEntity(root,state):new BarrelBlockEntity(root,state);
                    if (state.is(Blocks.CHEST)) box.setLootTable(BuiltInLootTables.ABANDONED_MINESHAFT,level.getSeed()^root.asLong());
                    chunk.setBlockEntity(box);
                }
            }
            if (v==-73 && Math.abs(u)<=4)
                DoorKit.generateColumn(chunk,world(0,16,-73),rot.rotate(Direction.SOUTH),DoorType.W,u);
            if (u==15 && Math.abs(v)<=4)
                DoorKit.generateColumn(chunk,world(15,75,0),rot.rotate(Direction.EAST),DoorType.W,-v);
        }
        for (int i=0;i<QuarryRing.sites.length;i++) {
            var s=QuarryRing.sites[i];
            if ((s.x()<0)!=west) continue;
            var root=world(s.x(),s.y(),s.z());
            if (!clip.isInside(root)) continue;
            var state=QuarryRing.BLOCK.get().defaultBlockState().setValue(QuarryRing.SITE,i).setValue(QuarryRing.TURN,p.turn());
            if (put(chunk,root,state)) chunk.setBlockEntity(new QuarryRing.Anchor(root,state));
        }
    }
}