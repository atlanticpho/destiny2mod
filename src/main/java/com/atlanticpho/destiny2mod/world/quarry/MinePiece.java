package com.atlanticpho.destiny2mod.world.quarry;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import static com.atlanticpho.destiny2mod.world.quarry.MineData.*;
import static com.atlanticpho.destiny2mod.world.quarry.MinePlan.*;

/** A quadrant is split on chunk boundaries, independently of the orientation of the mine. */
final class MinePiece extends StructurePiece {
    private final MinePlan p;

    MinePiece(MinePlan p,boolean west,boolean north) {
        super(QuarryStructure.MINE_PIECE.get(),0,new BoundingBox(
            p.x()+(west?-LIMIT:-8),-64,p.z()+(north?-LIMIT:-8),
            p.x()+(west?-9:LIMIT),319,p.z()+(north?-9:LIMIT)));
        this.p=p;
    }
    MinePiece(StructurePieceSerializationContext context,CompoundTag tag) {
        super(QuarryStructure.MINE_PIECE.get(),tag);
        p=new MinePlan(tag.getInt("X"),tag.getInt("Y"),tag.getInt("Z"),tag.getInt("Turn"),
                tag.getInt("End"),tag.getInt("Portal"),tag.getByteArray("Cuts"));
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag) {
        tag.putInt("X",p.x()); tag.putInt("Y",p.y()); tag.putInt("Z",p.z());
        tag.putInt("Turn",p.turn()); tag.putInt("End",p.end()); tag.putInt("Portal",p.portal());
        tag.putByteArray("Cuts",p.cuts());
    }
    boolean intersectsRoom(BlockPos center) {
        int u=p.u(center.getX(),center.getZ()),v=p.v(center.getX(),center.getZ());
        for(int i=u-4;i<=u+4;i++) for(int j=v-4;j<=v+4;j++) {
            int h=p.floor(i,j);
            if(h!=NONE && center.getY()+6>=h) return true;
        }
        return false;
    }
    private static boolean rock(BlockState state) {
        return state.isSolid() && state.getFluidState().isEmpty() && !(state.getBlock() instanceof FallingBlock);
    }
    // Only natural features in a fresh protochunk. Player containers are never replaced.
    static boolean naturalEntity(ChunkAccess chunk,BlockState old) {
        return chunk instanceof ProtoChunk && (old.is(Blocks.SCULK_CATALYST) || old.is(Blocks.SCULK_SENSOR)
                || old.is(Blocks.SCULK_SHRIEKER) || old.is(Blocks.BEE_NEST));
    }
    private static void put(ChunkAccess chunk,BlockPos pos,BlockState state) {
        var old=chunk.getBlockState(pos);
        if(naturalEntity(chunk,old)) {
            chunk.removeBlockEntity(pos);
            chunk.setBlockState(pos,state,false);
            return;
        }
        if (old!=state && !old.hasBlockEntity() && old.getBlock().defaultDestroyTime()>=0)
            chunk.setBlockState(pos,state,false);
    }
    private static BlockState stone(int y) {
        return (y<0?Blocks.DEEPSLATE:Blocks.STONE).defaultBlockState();
    }
    private static void solid(ChunkAccess chunk,BlockPos.MutableBlockPos pos,int bottom,int top) {
        for(int y=Math.max(chunk.getMinBuildHeight()+5,bottom);y<top;y++)
            if(!rock(chunk.getBlockState(pos.setY(y)))) put(chunk,pos,stone(y));
    }
    static void restore(ChunkAccess chunk,BlockPos.MutableBlockPos pos,int base,int turn,int u,int v) {
        var col=QuarryStructure.mine.at(u,v);
        int h=base+col.floor();
        solid(chunk,pos,h-3,h);
        var palette=QuarryStructure.mine.states[turn];
        for(int i=0;i<col.levels().length;i++)
            put(chunk,pos.setY(base+col.levels()[i]),palette[col.states()[i]&255]);
    }
    private void road(ChunkAccess chunk,BlockPos.MutableBlockPos pos,int u,int v,int h,boolean tunnel) {
        double s=along(u,v);
        boolean edge=width(u,v)>=4;
        var deck=Blocks.POLISHED_ANDESITE.defaultBlockState();
        if(edge) deck=(Math.floorMod((int)s,8)==0?Blocks.OCHRE_FROGLIGHT:Blocks.POLISHED_DEEPSLATE).defaultBlockState();
        put(chunk,pos.setY(h-1),deck);
        int sign=p.end()>=p.y()-1?1:-1;
        if(!edge && p.ramp(s+sign*C)>h) {
            var dir=Rotation.values()[p.turn()].rotate(sign==1?Direction.EAST:Direction.WEST);
            put(chunk,pos.setY(h),Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,dir));
        }
        if(tunnel) {
            solid(chunk,pos,h+10,h+13);
            put(chunk,pos.setY(h+9),(edge || s>=p.portal()-1.5?Blocks.POLISHED_DEEPSLATE:Blocks.TUFF).defaultBlockState());
        }
    }
    private static int lower(int h,int other) { return other==NONE?h:Math.min(h,other); }
    private static int terrainSurface(ChunkAccess chunk,BlockPos.MutableBlockPos pos,int top) {
        while(top>chunk.getMinBuildHeight()) {
            var state=chunk.getBlockState(pos.setY(top-1));
            if(!state.is(net.minecraft.tags.BlockTags.LOGS) && !state.is(net.minecraft.tags.BlockTags.LEAVES)
                    && !state.is(Blocks.MUSHROOM_STEM) && !state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                    && !state.is(Blocks.RED_MUSHROOM_BLOCK) && (state.isSolid() || !state.getFluidState().isEmpty()))break;
            top--;
        }
        return top;
    }
    private boolean earth(ChunkAccess chunk,BlockPos.MutableBlockPos pos,int u,int v) {
        int h=p.floor(u,v);
        int low=lower(lower(lower(lower(Integer.MAX_VALUE,p.floor(u-1,v)),p.floor(u+1,v)),p.floor(u,v-1)),p.floor(u,v+1));
        if(h==NONE && low==Integer.MAX_VALUE) return false;
        int top=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,pos.getX(),pos.getZ())+1;
        var col=QuarryStructure.mine.at(u,v);
        boolean road=col==null && along(u,v)>=120 && h!=NONE;
        boolean tunnel=col!=null && col.kind()==3;
        boolean covered=road && along(u,v)<p.portal();
        int soil=col==null && !road?terrainSurface(chunk,pos,top):top;
        if(col==null && !road && h!=NONE && soil<=h) h=NONE;
        if(h==NONE) {
            // The outside skin of a cut, including the two walls of the entrance.
            if(soil<=low) return false;
            solid(chunk,pos,low-2,Math.min(soil-1,Math.max(p.y()+17,low+12)));
            // Seal even an exposed surface spring one block above the retaining skin.
            // Only the first uncut column against the excavation receives this test.
            QuarryFinish.line(chunk,pos,low-2,soil);
            return true;
        }
        // Bridge small caves. Stop once below the exposed step, leaving deep caves alone.
        int bottom=Math.max(chunk.getMinBuildHeight()+5,Math.min(h-3,low-2));
        if(road || col!=null && (col.kind()!=1 || u*u+v*v<25*25 || col.levels().length>0)) {
            while(bottom>chunk.getMinBuildHeight()+5 && !rock(chunk.getBlockState(pos.setY(bottom-1))))bottom--;
        }
        solid(chunk,pos,bottom,h);
        QuarryFinish.line(chunk,pos,bottom,h);
        int until=tunnel?p.y()+16:covered?h+9:chunk.getMaxBuildHeight();
        if(tunnel) {
            int beam=col.levels()[col.levels().length-1];
            if(beam>=10) until=p.y()+beam+1;
            solid(chunk,pos,until,p.y()+20);
        }
        for(int y=Math.min(top,until)-1;y>=h;y--) {
            if(!chunk.getBlockState(pos.setY(y)).isAir()) put(chunk,pos,Blocks.AIR.defaultBlockState());
        }
        QuarryFinish.mark(chunk,pos,h,until);
        if(road) road(chunk,pos,u,v,h,covered);
        else if(col==null) QuarryFinish.rim(chunk,pos);
        if(col!=null) {
            restore(chunk,pos,p.y(),p.turn(),u,v);
            QuarryFinish.mine(chunk,pos,p,u,v);
        }
        return true;
    }
    @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator gen,RandomSource random,
                                      BoundingBox clip,ChunkPos cp,BlockPos origin) {
        var chunk=level.getChunk(cp.x,cp.z);
        var pos=new BlockPos.MutableBlockPos();
        for(int x=Math.max(boundingBox.minX(),clip.minX());x<=Math.min(boundingBox.maxX(),clip.maxX());x++)
            for(int z=Math.max(boundingBox.minZ(),clip.minZ());z<=Math.min(boundingBox.maxZ(),clip.maxZ());z++)
                earth(chunk,pos.set(x,0,z),p.u(x,z),p.v(x,z));
        MineSector.bind(chunk,p);
        PatrolVenues.bind(chunk,CabalSite.IDS.length,p.x(),p.y(),p.z(),p.turn());
    }
}
