package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.placement.*;

/** Run the real structure-start stage on detached chunks. Never request a ticket from the world. */
public final class QuarryDensity {
    public record Site(BlockPos center,int turn){}
    private final ServerLevel level;
    private final ChunkGeneratorStructureState state;
    private final StructurePieceSerializationContext ctx;
    private final ChunkGenerator gen;
    private final long seed;
    private final LevelHeightAccessor height=LevelHeightAccessor.create(-64,384);
    private final List<ChunkPos> strongholds;
    private QuarryDensity(ServerLevel l){
        level=l; seed=l.getSeed(); gen=l.getChunkSource().getGenerator();
        state=l.getChunkSource().getGeneratorState();
        ctx=StructurePieceSerializationContext.fromLevel(l);
        strongholds=new ArrayList<>();
        for(var h:state.possibleStructureSets())if(h.value().placement() instanceof ConcentricRingsStructurePlacement rings){
            var list=state.getRingPositionsFor(rings);
            if(list!=null)strongholds.addAll(list);
        }
    }
    public static CompletableFuture<List<Site>> run(ServerLevel l){
        var survey=new QuarryDensity(l);
        var pool=new ForkJoinPool(4);
        return CompletableFuture.supplyAsync(()->java.util.stream.IntStream.range(0,16).parallel()
                .mapToObj(i->survey.region(i%4-2,i/4-2)).filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(s->s.center().distSqr(BlockPos.ZERO))).toList(),pool)
                .whenComplete((a,b)->pool.shutdown());
    }
    private Collection<StructureStart> starts(ChunkPos cp){
        var reg=level.registryAccess();
        var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,height,reg.registryOrThrow(Registries.BIOME),null);
        gen.createStructures(reg,state,level.structureManager(),chunk,level.getServer().getStructureManager());
        return chunk.getAllStarts().values();
    }
    private Site region(int rx,int rz){
        int[] centers=QuarryPlan.candidates(seed,rx,rz);
        MinePlan p=null;
        Set<ChunkPos> parts=new HashSet<>();
        for(int j=0;j<8;j+=2)for(int u:new int[]{-5,5})for(int v:new int[]{-5,5}){
            var cp=new ChunkPos(centers[j]+u,centers[j+1]+v);
            for(var s:starts(cp))if(s.isValid()&&s.getStructure() instanceof QuarryStructure){
                var t=s.getPieces().getFirst().createTag(ctx);
                var q=new MinePlan(t.getInt("X"),t.getInt("Y"),t.getInt("Z"),t.getInt("Turn"),t.getInt("End"),t.getInt("Portal"),t.getByteArray("Cuts"));
                if(p!=null&&(p.x()!=q.x()||p.z()!=q.z()||p.y()!=q.y()||p.turn()!=q.turn()||!Arrays.equals(p.cuts(),q.cuts())))
                    throw new AssertionError("inconsistent quadrants");
                p=q;parts.add(cp);
            }
        }
        String prefix="[StreamQA] region "+seed+" "+rx+" "+rz+" parts="+parts.size();
        if(p==null){Destiny2Mod.LOGGER.info(prefix);return null;}
        if(parts.size()!=4)throw new AssertionError(prefix);
        int x=p.x()>>4,z=p.z()>>4,d=20;
        var candidates=new HashSet<ChunkPos>();
        for(var h:state.possibleStructureSets()){
            if(!(h.value().placement() instanceof RandomSpreadStructurePlacement grid))continue;
            int step=grid.spacing();
            for(int i=Math.floorDiv(x-d,step);i*step<=x+d;i++)for(int j=Math.floorDiv(z-d,step);j*step<=z+d;j++)
                candidates.add(grid.getPotentialStructureChunk(seed,i*step,j*step));
        }
        candidates.addAll(strongholds);
        Map<String,Integer> adjacent=new TreeMap<>(),overlap=new TreeMap<>(),contact=new TreeMap<>();
        for(var cp:candidates){
            if(Math.abs(cp.x-x)>d||Math.abs(cp.z-z)>d)continue;
            for(var s:starts(cp)){
                if(!s.isValid()||s.getStructure() instanceof QuarryStructure)continue;
                String id=level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(s.getStructure()).toString();
                adjacent.merge(id,1,Integer::sum);
                if(!s.getBoundingBox().intersects(p.x()-168,p.z()-168,p.x()+168,p.z()+168))continue;
                overlap.merge(id,1,Integer::sum);
                for(var piece:s.getPieces())if(touches(p,piece.getBoundingBox())){
                    contact.merge(id,1,Integer::sum);
                    Destiny2Mod.LOGGER.info("[StreamQA] contact {} {} {} {} {}",seed,p.x(),p.z(),id,piece.getBoundingBox());
                    break;
                }
            }
        }
        Destiny2Mod.LOGGER.info(prefix+" mine="+p.x()+","+p.y()+","+p.z()+","+p.turn()+" near="+adjacent+" square="+overlap+" contact="+contact);
        return new Site(new BlockPos(p.x(),p.y(),p.z()),p.turn());
    }
    // Conservative piece-box intersection with the excavation bands. Underground crossings are reported separately.
    private static boolean touches(MinePlan p,BoundingBox box){
        for(int x=Math.max(box.minX(),p.x()-168);x<=Math.min(box.maxX(),p.x()+168);x++)
            for(int z=Math.max(box.minZ(),p.z()-168);z<=Math.min(box.maxZ(),p.z()+168);z++){
                int u=p.u(x,z),v=p.v(x,z),h=p.floor(u,v);
                if(h==MinePlan.NONE||box.maxY()<h-3)continue;
                var col=QuarryStructure.mine.at(u,v);
                if(col!=null&&col.kind()==3&&box.minY()>p.y()+20)continue;
                if(col==null&&MineData.along(u,v)>=120&&MineData.along(u,v)<p.portal()&&box.minY()>h+13)continue;
                return true;
            }
        return false;
    }
}
