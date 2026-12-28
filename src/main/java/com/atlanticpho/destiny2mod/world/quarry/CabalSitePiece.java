package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.building.door.DoorKit;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.UUID;
import com.atlanticpho.destiny2mod.world.vex.VexNodeBlockEntity;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.List;
import net.neoforged.neoforge.attachment.AttachmentType;

import static com.atlanticpho.destiny2mod.world.quarry.CabalSite.*;
import static com.atlanticpho.destiny2mod.world.quarry.QuarryPlan.dx;

final class CabalSitePiece extends StructurePiece {
    static final ResourceKey<LootTable> FIELD=loot("cabal_field"), BASE=loot("cabal_station"), OUTPOST=loot("cabal_outpost");
    private static final ResourceKey<LootTable> PATROL_FIELD=loot("patrol_field"), PATROL_BASE=loot("patrol_station");
    private static final List<ResourceKey<LootTable>> FALLEN=List.of(
            loot("patrol_fallen_small"),loot("patrol_fallen_medium"),loot("patrol_fallen_large"));
    private static ResourceKey<LootTable> loot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("destiny2mod","chests/"+path));
    }
    record Plan(int index,int x,int y,int z,int turn,long salt) {
        Plan(int[] a) { this(indexOf(a),a[1],a[2],a[3],a[4],((long)a[5]<<32)|Integer.toUnsignedLong(a[6])); }
        static int indexOf(int[] a) {
            if(a.length!=7||a[0]<0||a[0]>=sites.length||a[4]<0||a[4]>3)
                throw new IllegalArgumentException("Invalid saved patrol plan");
            return a[0];
        }
        int[] pack() { return new int[]{index,x,y,z,turn,(int)(salt>>32),(int)salt}; }
        CabalSite site() { return sites[index]; }
        BlockPos at(int u,int h,int v) {
            return new BlockPos(x+dx(u,v,turn),y+h,z+dx(v,-u,turn));
        }
        Column column(int wx,int wz) {
            return site().get(dx(wx-x,wz-z,-turn),dx(wz-z,x-wx,-turn));
        }
        BoundingBox bounds() {
            int r=site().radius;
            return new BoundingBox(x-r,y+site().minY,z-r,x+r,y+site().maxY,z+r);
        }
    }
    final Plan plan;
    CabalSitePiece(Plan p) {
        super(QuarryStructure.SITE_PIECE.get(),0,p.bounds());
        plan=p;
    }
    CabalSitePiece(StructurePieceSerializationContext context,CompoundTag tag) {
        super(QuarryStructure.SITE_PIECE.get(),tag);
        plan=new Plan(tag.getIntArray("Site"));
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag) {
        tag.putIntArray("Site",plan.pack());
    }
    boolean intersectsRoom(BlockPos center) {
        if(center.getY()+6<plan.y+plan.site().minY+1 || center.getY()>plan.y+plan.site().maxY) return false;
        for(int i=-4;i<=4;i++) for(int j=-4;j<=4;j++)
            if(plan.column(center.getX()+i,center.getZ()+j)!=null) return true;
        return false;
    }

    // Neighbour decorations can still add trees and geodes in FEATURES. Hand off only
    // the resolved placement to the owning protochunk, including across partial saves.
    static Supplier<AttachmentType<int[]>> pending() {
        return ()->AttachmentType.builder(()->new int[7])
                .serialize(Codec.INT_STREAM.comapFlatMap(stream->net.minecraft.Util.fixedSize(stream,7)
                        .flatMap(values->values[0]>=0&&values[0]<sites.length&&values[4]>=0&&values[4]<=3
                                ?com.mojang.serialization.DataResult.success(values)
                                :com.mojang.serialization.DataResult.error(()->"Invalid patrol site or turn")),Arrays::stream)).build();
    }
    @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator gen,RandomSource random,
                                      BoundingBox clip,ChunkPos cp,BlockPos origin) {
        var chunk=level.getChunk(cp.x,cp.z);
        if(chunk instanceof ProtoChunk) chunk.setData(QuarryFinish.PATROL,plan.pack());
        else generate(chunk,plan);
    }
    static void finish(ChunkAccess chunk) {
        if(chunk.hasData(QuarryFinish.PATROL)){
            generate(chunk,new Plan(chunk.getData(QuarryFinish.PATROL)));
            chunk.removeData(QuarryFinish.PATROL);
        }
    }

    private static void generate(ChunkAccess chunk,Plan p) {
        var cp=chunk.getPos();
        var pos=new BlockPos.MutableBlockPos();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++) {
            for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
                var c=p.column(x,z);
                if(c!=null) build(chunk,p,pos.set(x,0,z),c);
            }
        }
        PatrolVenues.bind(chunk,p.index,p.x,p.y,p.z,p.turn);
        for(var d:p.site().doors) {
            var facing=Rotation.values()[p.turn].rotate(d.facing());
            var root=p.at(d.x(),d.y(),d.z());
            for(int i=-d.type().width/2;i<=d.type().width/2;i++) {
                var cell=root.relative(facing.getCounterClockWise(),i);
                if(cp.x==(cell.getX()>>4)&&cp.z==(cell.getZ()>>4)) DoorKit.generateColumn(chunk,root,facing,d.type(),i);
            }
        }
    }

    private static boolean soil(BlockState s) {
        return s.isSolid() && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS) && !s.is(Blocks.MUSHROOM_STEM)
                && !s.is(Blocks.BROWN_MUSHROOM_BLOCK) && !s.is(Blocks.RED_MUSHROOM_BLOCK)
                && !s.is(Blocks.BEE_NEST) && s.getFluidState().isEmpty();
    }
    private static void put(ChunkAccess chunk,BlockPos at,BlockState state) {
        var old=chunk.getBlockState(at);
        if(old==state || old.getBlock().defaultDestroyTime()<0) return;
        if(old.hasBlockEntity()) {
            if(!MinePiece.naturalEntity(chunk,old)) return;
            chunk.removeBlockEntity(at);
        }
        chunk.setBlockState(at,state,false);
    }

    private static void build(ChunkAccess chunk,Plan p,BlockPos.MutableBlockPos pos,Column c) {
        int top=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,pos.getX(),pos.getZ())+1;
        int ground=top;
        while(ground>chunk.getMinBuildHeight()+1 && !soil(chunk.getBlockState(pos.setY(ground-1)))) ground--;
        int h=p.y+c.h();
        if(c.fringe()!=0) {
            // Blend the local edge back to this world's real surface, preserving existing
            // trees and ground cover wherever no excavation or fill is necessary.
            h+=Math.round((ground-h)*c.fringe()/15f);
            if(h==ground) return;
        }
        if(c.is(PIER)) {
            // Keep the void under a span, but do not lower the earth past the toe of
            // a bearing column. The forked apron has both shallow and deep bearings.
            int low=c.levels().length>0 && c.levels()[0]<=c.h()?p.y+c.levels()[0]:h-7;
            h=Math.clamp(ground,low,h);
        }
        if(c.is(BURIED)) h=Math.max(h,ground);
        int floor=h;
        if(c.levels().length!=0) floor=Math.min(floor,p.y+c.levels()[0]);
        int roof=c.is(BURIED)&&c.levels().length>0?p.y+c.levels()[c.levels().length-1]+1:h;
        for(int y=top-1;y>=floor;y--) {
            if(c.is(BURIED) && y>=roof && h==ground) continue;
            if(!chunk.getBlockState(pos.setY(y)).isAir()) put(chunk,pos,Blocks.AIR.defaultBlockState());
        }
        // Bind each footing to competent ground. Never build a uniform skirt under
        // the overhangs. Keep weathered surface material away from the tunnel interior.
        int depth=0;
        for(int y=floor-1;y>chunk.getMinBuildHeight();y--) {
            var old=chunk.getBlockState(pos.setY(y));
            if(soil(old) && !old.is(BlockTags.SAND) && !old.is(Blocks.GRAVEL)) {
                if(++depth>=3) break;
            } else {
                depth=0;
                put(chunk,pos,Blocks.STONE.defaultBlockState());
            }
        }
        // Surface finish is local. Never transfer the surrounding preview terrain.
        if(c.is(BURIED)) {
            for(int y=roof;y<h;y++) {
                var old=chunk.getBlockState(pos.setY(y));
                if(!soil(old)) put(chunk,pos,(y==h-1?Blocks.GRASS_BLOCK:Blocks.STONE).defaultBlockState());
            }
        } else if(floor==h) {
            // An access envelope does not imply a paved road through the surrounding biome.
            boolean paved=c.is(ROAD) && (p.index>=12 || p.site().id.equals("D3"));
            var material=paved?Blocks.TUFF:c.is(PIT)?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK;
            if(paved || c.is(PIT) || ground!=h) put(chunk,pos.setY(h-1),material.defaultBlockState());
        }
        var states=p.site().palette[p.turn];
        for(int j=0;j<c.levels().length;j++) {
            pos.setY(p.y+c.levels()[j]);
            var state=states[c.states()[j]];
            if(state.hasBlockEntity() && chunk.getBlockState(pos)==state && chunk.getBlockEntity(pos)!=null) continue;
            put(chunk,pos,state);
            if(state.getBlock() instanceof EntityBlock block && chunk.getBlockState(pos)==state) {
                var be=chunk.getBlockEntity(pos);
                if(be==null) be=block.newBlockEntity(pos.immutable(),state);
                if(be instanceof ChestBlockEntity chest) {
                    var loot=p.index<FIRST_PATROL?(p.index<12?FIELD:p.index==12?BASE:OUTPOST):
                            p.index<START[13]?FALLEN.get(scale(p.index)):scale(p.index)==0?PATROL_FIELD:PATROL_BASE;
                    chest.setLootTable(loot,p.salt^pos.asLong());
                }
                if(be instanceof VexNodeBlockEntity node && p.site().nodes.size()==3) {
                    // Same encounter across chunks, independent of placement order and rotation.
                    for(int i=0;i<3;i++) {
                        var n=p.site().nodes.get(i);
                        if(p.at(n.getX(),n.getY(),n.getZ()).equals(pos))
                            node.assignTrio(new UUID(p.salt,BlockPos.asLong(p.x,p.y,p.z)),i);
                    }
                }
                if(be!=null) chunk.setBlockEntity(be);
            }
        }
    }
}
