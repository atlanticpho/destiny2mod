package com.atlanticpho.destiny2mod.world.quarry;


import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;

/** A temporary, uncarved noise sample per horizontal chunk, owned only by one region search.
 * Reuse interpolation cells across adjacent probes instead of rebuilding all noise caches per foot. */
final class QuarryHeights extends NoiseChunk {
    private final int[] heights=new int[512];
    
    private static Aquifer.FluidPicker fluids(NoiseGeneratorSettings g) {
        var lava=new Aquifer.FluidStatus(-54,Blocks.LAVA.defaultBlockState());
        var sea=new Aquifer.FluidStatus(g.seaLevel(),g.defaultFluid());
        return (x,y,z)->y<Math.min(-54,g.seaLevel())?lava:sea;
    }
    private QuarryHeights(int ox,int oz,RandomState random,NoiseGeneratorSettings g,NoiseSettings n) {
        super(16/n.getCellWidth(),random,ox,oz,n,new Beardifier(ObjectList.<Beardifier.Rigid>of().listIterator(),
                ObjectList.<net.minecraft.world.level.levelgen.structure.pools.JigsawJunction>of().listIterator()),g,fluids(g),Blender.empty());
        int w=n.getCellWidth(),h=n.getCellHeight();
        initializeForFirstCellX();
        java.util.Arrays.fill(heights,0,256,n.minY());
        for(int i=0;i<16/w;i++) {
            advanceCellX(i);
            for(int j=0;j<16/w;j++) {
                int left=w*w;
                for(int k=n.height()/h-1;k>=0 && left>0;k--) {
                    selectCellYZ(k,j);
                    for(int dy=h-1;dy>=0 && left>0;dy--) {
                        int y=n.minY()+k*h+dy;
                        updateForY(y,dy/(double)h);
                        for(int a=0;a<w;a++) {
                            int x=i*w+a;
                            updateForX(ox+x,a/(double)w);
                            for(int b=0;b<w;b++) {
                                int z=j*w+b, idx=x+16*z;
                                if (heights[idx]!=n.minY()) continue;
                                updateForZ(oz+z,b/(double)w);
                                var block=getInterpolatedState();
                                if (block!=null && !block.getFluidState().isEmpty()) heights[idx+256]=1;
                                if (block==null || block.blocksMotion()) {
                                    heights[idx]=y+1;
                                    left--;
                                }
                            }
                        }
                    }
                }
            }
            swapSlices();
        }
        stopInterpolation();
    }
    static final class Samples {
        private final Map<Long,int[]> tiles=new HashMap<>();
        private final NoiseGeneratorSettings settings;
        private final RandomState state;
        Samples(NoiseGeneratorSettings settings,RandomState state){this.settings=settings;this.state=state;}
        private int[] tile(int x,int z) {
            return tiles.computeIfAbsent(ChunkPos.asLong(x>>4,z>>4),key->
                new QuarryHeights(x&~15,z&~15,state,settings,settings.noiseSettings()).heights);
        }
        boolean flooded(int x,int z){return tile(x,z)[256+(x&15)+16*(z&15)]!=0;}
        int ground(int x,int z){return tile(x,z)[(x&15)+16*(z&15)];}

    }
}
