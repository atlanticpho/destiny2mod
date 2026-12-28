package com.atlanticpho.destiny2mod.world.quarry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import static com.atlanticpho.destiny2mod.world.quarry.QuarryPlan.dx;

/** Each scale has its own spread set. Resolve the footprint, grade and rotation
 * once in STRUCTURE_STARTS, independently of the order in which the pieces are populated. */
final class CabalSiteStructure extends Structure {
    static final MapCodec<CabalSiteStructure> CODEC=codec(0,5);
    static final MapCodec<CabalSiteStructure> PATROL_CODEC=codec(6,CabalSite.START.length-2);
    private static MapCodec<CabalSiteStructure> codec(int min,int max) {
        return RecordCodecBuilder.mapCodec(i->i.group(
            settingsCodec(i),Codec.intRange(min,max).fieldOf("family").forGetter(s->s.family)
        ).apply(i,CabalSiteStructure::new));
    }
    private final int family;
    private static final int BUFFER=32;
    private static final ResourceLocation HANGAR_SET=ResourceLocation.fromNamespaceAndPath("destiny2mod","cabal_hangars");
    private static final ResourceLocation RIDGE_SET=ResourceLocation.fromNamespaceAndPath("destiny2mod","cabal_outposts");
    private static final ResourceLocation CABAL_SET=ResourceLocation.fromNamespaceAndPath("destiny2mod","cabal_sites");
    private static final ResourceLocation MEDIUM_SET=ResourceLocation.fromNamespaceAndPath("destiny2mod","patrol_medium");
    private static final ResourceLocation LARGE_SET=ResourceLocation.fromNamespaceAndPath("destiny2mod","patrol_large");
    private CabalSiteStructure(StructureSettings settings,int family) {
        super(settings);
        this.family=family;
    }
    @Override public StructureType<?> type() { return family<6?QuarryStructure.SITE.get():QuarryStructure.PATROL.get(); }

    // Relative positions in the review manifests, including both ends of every bridge.
    private static final int[][] SMALL={{-6,-6},{0,-6},{6,-6},{-6,0},{0,0},{6,0},{-6,6},{0,6},{6,6}};
    private static final int[][] HANGAR={{0,-5},{20,-5},{40,-5},{0,18},{20,18},{40,18},
            {0,35},{20,41},{40,35},{57,4,-2},{65,4,5},{65,14,0}};
    private static final int[][] RIDGE={{-51,-24},{-32,-43},{-32,-24},{-32,-6},{-12,-24},
            {18,-24},{40,-42},{40,-24},{61,-24},{46,-7},{-32,10},{0,-24},
            {-32,28},{-50,44},{-32,47},{-12,44},{-32,65},{-32,86},
            {9,44,-5},{25,44,-4},{46,9,3},{46,30,3},{46,44,3}};
    record Fit(int index,int turn,int y,int score) {}

    private static Fit fit(int index, int turn, int x,int z, QuarryHeights.Samples heights, int sea) {
        var site=CabalSite.sites[index];
        boolean patrol=index>=CabalSite.FIRST_PATROL;
        int size=patrol?CabalSite.scale(index):index==13?2:index==12?1:0;
        int relief=size==2?(patrol?26:22):size==1?(patrol?18:16):11;
        var probes=patrol?site.probes:index==12?HANGAR:index==13?RIDGE:SMALL;
        int[] grades=new int[probes.length];
        int min=999,max=-999;
        for(int i=0;i<probes.length;i++) {
            var p=probes[i];
            int u=p[0]-site.cx,v=p[1]-site.cz;
            int a=x+dx(u,v,turn), b=z+dx(v,-u,turn);
            int y=heights.ground(a,b);
            if(y<sea || heights.flooded(a,b)) return null;
            min=Math.min(min,y);
            max=Math.max(max,y);
            if(max-min>relief) return null;
            // Ignore the device, crater and deck themselves when estimating original grade.
            int target=p.length==3?p[2]:switch(site.id) {
                case "A2","B2" -> u<0?3:0;
                case "C2" -> u<0 || v<0?2:0;
                case "B3" -> v<0?-4:v==0?-3:0;
                case "D1" -> v<0?-5:0;
                case "D2" -> v<0 || u>0?-5:0;
                case "D3" -> v<0 || u>0?-5:-2;
                default -> 0;
            };
            grades[i]=y-target;
        }
        if(index==12 && grades[10]+5<grades[7]+2) return null; // uphill landing
        if(index==13 && max-min<4) return null;
        if((index==5 || index>=9 && index<=11) && max-min<2) return null;
        if(index<9 && index%3==1 && max-min<1) return null;
        Arrays.sort(grades);
        int base=grades[grades.length/2], score=0;
        if(base<sea+(index>=9 && !patrol?2:0)) return null;
        for(int y:grades) {
            int delta=Math.abs(y-base);
            if(delta>(size==2?11:size==1?8:5)) return null;
            score+=delta*delta;
        }
        return new Fit(index,turn,base,score);
    }

    // Read the spread from the current world's registry. A smaller site yields to a
    // larger candidate even if terrain later vetoes it. No neighbour chunk requests,
    // recursive structure starts or dependence on which player gets there first.
    private static boolean reserved(GenerationContext c,ResourceLocation setId,int radius,int otherRadius,int gap) {
        var set=c.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(setId);
        if(set==null || !(set.placement() instanceof RandomSpreadStructurePlacement placement)) return false;
        int range=(radius+otherRadius+gap)/16;
        int step=placement.spacing();
        var cp=c.chunkPos();
        for(int i=Math.floorDiv(cp.x-range,step);i<=Math.floorDiv(cp.x+range,step);i++)
            for(int j=Math.floorDiv(cp.z-range,step);j<=Math.floorDiv(cp.z+range,step);j++) {
                ChunkPos other=placement.getPotentialStructureChunk(c.seed(),i*step,j*step);
                if(Math.abs(cp.x-other.x)<=range && Math.abs(cp.z-other.z)<=range) return true;
            }
        return false;
    }

    private boolean reserved(GenerationContext c) {
        int index=CabalSite.START[family];
        int radius=family<4?CabalSite.smallRadius():CabalSite.sites[index].radius;
        if(family>=6) {
            // Keep existing Cabal candidate streams stable. Fit the new sites around them.
            int size=CabalSite.scale(index);
            // Reserve the same envelope for a whole spread set. Otherwise the smallest
            // entry wins almost every retry along the boundary of a neighbouring set.
            radius=CabalSite.scaleRadius[size];
            if(reserved(c,CABAL_SET,radius,CabalSite.smallRadius(),16)
                    || reserved(c,HANGAR_SET,radius,CabalSite.sites[12].radius,16)
                    || reserved(c,RIDGE_SET,radius,CabalSite.sites[13].radius,16)
                    || size<2 && reserved(c,LARGE_SET,radius,CabalSite.scaleRadius[2],16)
                    || size<1 && reserved(c,MEDIUM_SET,radius,CabalSite.scaleRadius[1],16)) return true;
        } else {
            if(family<5 && reserved(c,RIDGE_SET,radius,CabalSite.sites[13].radius,BUFFER)) return true;
            if(family<4 && reserved(c,HANGAR_SET,radius,CabalSite.sites[12].radius,BUFFER)) return true;
        }
        var cp=c.chunkPos();
        // Mine centres lie at least 32 chunks inside the 128-chunk region, beyond
        // the maximum combined reservation across its boundary.
        int[] mine=QuarryPlan.candidates(c.seed(),Math.floorDiv(cp.x,QuarryPlan.REGION),Math.floorDiv(cp.z,QuarryPlan.REGION));
        int margin=MinePlan.LIMIT+radius+BUFFER;
        for(int i=0;i<mine.length;i+=2)
            if(Math.abs(cp.x-mine[i])*16<=margin && Math.abs(cp.z-mine[i+1])*16<=margin) return true;
        return false;
    }

    // A village exclusion alone misses temples, shipwrecks, portals and the outer
    // pieces of villages whose centres are further away. Inspect vanilla starts,
    // never loaded chunks. This deliberately also protects a potential surface
    // structure that its own frequency or exclusion settings might later skip.
    private static boolean intersectsSurface(GenerationContext c,int x,int z,int radius) {
        int pad=radius+8;
        for(var entry:c.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).entrySet()) {
            if(!entry.getKey().location().getNamespace().equals("minecraft")) continue;
            var set=entry.getValue();
            if(!(set.placement() instanceof RandomSpreadStructurePlacement grid)) continue;
            int step=grid.spacing();
            for(var member:set.structures()) {
                var holder=member.structure();
                var s=holder.value();
                if(s instanceof CabalSiteStructure || s.step()!=GenerationStep.Decoration.SURFACE_STRUCTURES
                        || holder.unwrapKey().filter(k->k.location().getNamespace().equals("minecraft")).isEmpty()) continue;
                // The vanilla reference search covers eight chunks. Non-jigsaw
                // surface pieces (including monuments and mansions) fit in four.
                int d=(s instanceof JigsawStructure?8:4)+(pad+15)/16;
                var cp=c.chunkPos();
                for(int i=Math.floorDiv(cp.x-d,step);i<=Math.floorDiv(cp.x+d,step);i++)
                    for(int j=Math.floorDiv(cp.z-d,step);j<=Math.floorDiv(cp.z+d,step);j++) {
                        var other=grid.getPotentialStructureChunk(c.seed(),i*step,j*step);
                        if(Math.abs(cp.x-other.x)>d || Math.abs(cp.z-other.z)>d) continue;
                        var start=s.generate(c.registryAccess(),c.chunkGenerator(),c.biomeSource(),c.randomState(),
                                c.structureTemplateManager(),c.seed(),other,0,c.heightAccessor(),s.biomes()::contains);
                        if(start.isValid() && start.getBoundingBox().intersects(x-pad,z-pad,x+pad,z+pad)) return true;
                    }
            }
        }
        return false;
    }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        if(!(c.chunkGenerator() instanceof NoiseBasedChunkGenerator gen) || !gen.stable(NoiseGeneratorSettings.OVERWORLD))
            return Optional.empty();
        var cp=c.chunkPos();
        int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
        if(reserved(c)) return Optional.empty();
        var heights=new QuarryHeights.Samples(gen.generatorSettings().value(),c.randomState());
        if(heights.flooded(x,z) || heights.ground(x,z)<gen.getSeaLevel()) return Optional.empty();
        int start=CabalSite.START[family], count=CabalSite.START[family+1]-start;
        int first=c.random().nextInt(family<6?3:count),rotation=c.random().nextInt(4);
        Fit best=null;
        for(int j=0;j<count;j++) {
            int idx=start+(first+j)%count;
            for(int k=0;k<4;k++) {
                Fit f=fit(idx,(rotation+k)&3,x,z,heights,gen.getSeaLevel());
                if(f!=null && (best==null || f.score<best.score)) best=f;
            }
            if(best!=null) break;
        }
        if(best==null || best.y+CabalSite.sites[best.index].maxY>=c.heightAccessor().getMaxBuildHeight()
                || best.y+CabalSite.sites[best.index].minY<c.heightAccessor().getMinBuildHeight()
                || intersectsSurface(c,x,z,CabalSite.sites[best.index].radius)) return Optional.empty();
        var plan=new CabalSitePiece.Plan(best.index,x,best.y,z,best.turn,c.random().nextLong());
        return Optional.of(new GenerationStub(new BlockPos(x,best.y,z),b->b.addPiece(new CabalSitePiece(plan))));
    }
}
