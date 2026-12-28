package com.atlanticpho.destiny2mod.world.quarry;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;

/** One-shot work list for the transition from FEATURES to LIGHT. Neighbouring tree crowns
 * can be written up to one chunk beyond their trunk after this chunk's structures have run.
 * Persist it only if an unfinished protochunk is saved between those two stages. */
public final class QuarryFinish {
    private static final DeferredRegister<AttachmentType<?>> TYPES=DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES,"destiny2mod");
    private static final Supplier<AttachmentType<int[]>> CUTS=TYPES.register("quarry_cut_columns",
            ()->AttachmentType.builder(()->new int[768]).serialize(Codec.INT_STREAM.comapFlatMap(stream->net.minecraft.Util.fixedSize(stream,768),Arrays::stream)).build());
    static final Supplier<AttachmentType<int[]>> PATROL=TYPES.register("cabal_site_plan",CabalSitePiece.pending());
    static final Supplier<AttachmentType<int[]>> VENUE=TYPES.register("patrol_venue",()->AttachmentType.builder(()->new int[0])
            .serialize(com.mojang.serialization.Codec.INT_STREAM.xmap(java.util.stream.IntStream::toArray,Arrays::stream)).build());
    static final Supplier<AttachmentType<int[]>> SECTOR=TYPES.register("mine_defense",
            ()->AttachmentType.builder(()->new int[0]).serialize(Codec.INT_STREAM.xmap(IntStream::toArray,Arrays::stream)).build());
    static void register(IEventBus bus) { TYPES.register(bus); }
    public static boolean reservedTree(net.minecraft.server.level.WorldGenRegion region,BlockPos origin) {
        var cp=region.getCenter();
        if ((origin.getX()>>4)!=cp.x || (origin.getZ()>>4)!=cp.z) return false;
        var chunk=region.getChunk(cp.x,cp.z);
        if (!chunk.hasData(PATROL)) return false;
        int[] p=chunk.getData(PATROL);
        if (origin.getY()<p[2]-14) return false;
        int x=origin.getX()-p[1],z=origin.getZ()-p[3];
        var c=CabalSite.sites[p[0]].get(QuarryPlan.dx(x,z,-p[4]),QuarryPlan.dx(z,-x,-p[4]));
        return c!=null && c.fringe()<=10;
    }
    static void mark(ChunkAccess chunk,BlockPos pos,int from,int until) {
        chunk.getData(CUTS)[(pos.getX()&15)+16*(pos.getZ()&15)]=(from&65535)|(until<<16);
    }
    // The first two planes hold excavation and lining Y ranges. The third identifies
    // authored cells that an ore vein or geode in a neighbouring chunk could overwrite.
    static void hardware(ChunkAccess chunk,BlockPos pos,QuarryData.Column c,int base,int turn) {
        int index=(pos.getX()&15)+16*(pos.getZ()&15);
        chunk.getData(CUTS)[512+index]=((base+256)<<19)|(turn<<17)|((c.x()+160)<<8)|(c.z()+100);
    }
    // A rim column has no hardware, but it still has a reserved air volume.
    // A neighbouring tree can write its dirt substrate into that volume after FEATURES.
    private static final int EXPOSED_ROCK=Integer.MIN_VALUE;
    static void rim(ChunkAccess chunk,BlockPos pos) {
        int index=(pos.getX()&15)+16*(pos.getZ()&15);
        chunk.getData(CUTS)[512+index]=EXPOSED_ROCK;
    }
    static void mine(ChunkAccess chunk,BlockPos pos,MinePlan p,int u,int v) {
        int index=(pos.getX()&15)+16*(pos.getZ()&15);
        chunk.getData(CUTS)[512+index]=Integer.MIN_VALUE|(p.y()<<20)|(p.turn()<<18)|((u+128)<<9)|(v+128);
    }
    private static void restore(ChunkAccess chunk,BlockPos.MutableBlockPos cursor,int packed) {
        if(packed<0) {
            int base=(packed>>>20)&511,turn=(packed>>>18)&3,u=((packed>>>9)&511)-128,v=(packed&511)-128;
            MinePiece.restore(chunk,cursor,base,turn,u,v);
            MineSector.finish(chunk,cursor,base,turn,u,v);
            return;
        }
        var c=QuarryStructure.data.get(((packed>>>8)&511)-160,(packed&255)-100);
        var palette=QuarryStructure.palette[(packed>>>17)&3];
        int base=(packed>>>19)-256;
        // A neighbour's lush-cave pool replaces the uppermost rock itself with water,
        // one block below the air cut. Keep the whole authored cutting profile supported.
        if (c.kind()==1) {
            for (int depth=1;depth<=2;depth++) {
                cursor.setY(base+c.h()-depth);
                var floor=chunk.getBlockState(cursor);
                if (!floor.hasBlockEntity() && (!floor.isSolid() || !floor.getFluidState().isEmpty()))
                    chunk.setBlockState(cursor,(cursor.getY()<0?Blocks.DEEPSLATE:Blocks.STONE).defaultBlockState(),false);
            }
        }
        for(int j=0;j<c.levels().length;j++) {
            var target=palette[Byte.toUnsignedInt(c.blocks()[j])];
            var state=chunk.getBlockState(cursor.setY(base+c.levels()[j]));
            if (state!=target && !state.hasBlockEntity() && !target.hasBlockEntity() && state.getBlock().defaultDestroyTime()>=0)
                chunk.setBlockState(cursor,target,false);
        }
    }
    static void line(ChunkAccess chunk,BlockPos pos,int from,int until) {
        chunk.getData(CUTS)[256+(pos.getX()&15)+16*(pos.getZ()&15)]=(from&65535)|(until<<16);
    }
    /** A vanilla dungeon is a feature, not a structure start. Reserve the cut before it can
     * create a chest or spawner in a column that is about to become empty air. */
    public static boolean conflicts(net.minecraft.server.level.WorldGenRegion region,BlockPos origin) {
        var cp=new net.minecraft.world.level.ChunkPos(origin);
        var manager=region.getLevel().structureManager().forWorldGenRegion(region);
        for (var start:manager.startsForStructure(cp,s->s instanceof QuarryStructure || s instanceof CabalSiteStructure)) {
            for (var piece:start.getPieces())
                if (piece instanceof CabalSitePiece site && site.intersectsRoom(origin)
                        || piece instanceof QuarryPiece quarry && quarry.intersectsRoom(origin)
                        || piece instanceof MinePiece minePiece && minePiece.intersectsRoom(origin)) return true;
        }
        return false;
    }
    public static void finish(ChunkAccess chunk) {
        CabalSitePiece.finish(chunk);
        if (!chunk.hasData(CUTS)) return;
        int[] cuts=chunk.getData(CUTS);
        var cursor=new BlockPos.MutableBlockPos();
        for(int i=0;i<cuts.length;i++) {
            if (cuts[i]==0) continue;
            int x=chunk.getPos().getMinBlockX()+(i&15),z=chunk.getPos().getMinBlockZ()+((i>>4)&15);
            if(i>=512) {
                if(cuts[i]==EXPOSED_ROCK) continue;
                restore(chunk,cursor.set(x,0,z),cuts[i]);
                continue;
            }
            int top=Math.min((cuts[i]>>16)-1,chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z));
            // Late decorations from a neighbour can leave dirt, plants or dripstone
            // floating in the shaft. Only the reserved air between authored cells is void.
            int mine=i<256?cuts[512+i]:0;
            int base=(mine>>>20)&511;
            short[] levels=mine<0 && mine!=EXPOSED_ROCK?QuarryStructure.mine.at(((mine>>>9)&511)-128,(mine&511)-128).levels():null;
            int layer=levels==null?-1:levels.length-1;
            for(int y=top;y>=(short)cuts[i];y--) {
                var state=chunk.getBlockState(cursor.set(x,y,z));
                if (i>=256) {
                    if (!state.getFluidState().isEmpty() && !state.hasBlockEntity())
                        chunk.setBlockState(cursor,Blocks.STONE.defaultBlockState(),false);
                    continue;
                }
                if (state.isAir()) continue;
                if (state.is(Blocks.BEE_NEST) || mine<0 && MinePiece.naturalEntity(chunk,state)) {
                    chunk.removeBlockEntity(cursor);
                    chunk.setBlockState(cursor,Blocks.AIR.defaultBlockState(),false);
                    continue;
                }
                if(mine<0) {
                    while(layer>=0 && levels[layer]>y-base)layer--;
                    if((layer<0 || levels[layer]!=y-base) && !state.hasBlockEntity() && state.getBlock().defaultDestroyTime()>=0)
                        chunk.setBlockState(cursor,Blocks.AIR.defaultBlockState(),false);
                    continue;
                }
                if (state.is(Blocks.SMOOTH_BASALT) || state.is(Blocks.CALCITE) || state.is(Blocks.AMETHYST_BLOCK)
                        || state.is(Blocks.BUDDING_AMETHYST) || state.is(Blocks.AMETHYST_CLUSTER)
                        || state.is(Blocks.SMALL_AMETHYST_BUD) || state.is(Blocks.MEDIUM_AMETHYST_BUD)
                        || state.is(Blocks.LARGE_AMETHYST_BUD) || state.is(Blocks.WATER) || state.is(Blocks.LAVA) || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.FLOWERS)
                        || state.is(Blocks.RED_MUSHROOM_BLOCK) || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                        || state.is(Blocks.MUSHROOM_STEM) || state.is(Blocks.VINE) || state.is(Blocks.CAVE_VINES)
                        || state.is(Blocks.CAVE_VINES_PLANT) || state.is(Blocks.HANGING_ROOTS) || state.is(Blocks.GLOW_LICHEN)
                        || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                        || state.is(Blocks.SNOW) || state.is(Blocks.MOSS_CARPET))
                    chunk.setBlockState(cursor,Blocks.AIR.defaultBlockState(),false);
            }
        }
        chunk.removeData(CUTS);
    }
}
