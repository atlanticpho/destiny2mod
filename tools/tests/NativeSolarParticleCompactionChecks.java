package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Exhaustively compare stable head selection with original, pre-repair ages. */
public final class NativeSolarParticleCompactionChecks {
    public static void main(String[] args) throws Exception {
        Path root=Path.of(args[0]);
        ResourceProvider provider=location->{
            Path path=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();
        };
        var cpu=NativeSolarSourceAssets.read(provider).cpu("80C3D7FB");
        int checks=0;
        for(int geometry=0;geometry<=6;geometry++)for(int stride:new int[]{1,2,4}){
            var source=new NativeSolarParticleRecordUpdate.Source(0,0,geometry,0,1);
            for(int size=0;size<=6;size++)for(int mask=0;mask<(1<<size);mask++){
                var records=new ArrayList<NativeSolarParticleCpu.State>();
                var expected=new ArrayList<NativeSolarParticleCpu.State>();
                var ages=new ArrayList<Float>();
                for(int i=0;i<size;i++){
                    var head=cpu.newState(i,Map.of(),Map.of());
                    boolean live=(mask&(1<<i))!=0;
                    head.originalDescriptorScalar(42,live?0.25f:1f);
                    records.add(head);
                    // Insert sentinels to catch any reads of non-head endpoint lanes.
                    for(int j=1;j<stride;j++)records.add(null);
                    if(live||(geometry>=2&&geometry<=4&&((mask>>1|mask<<1)&(1<<i))!=0)){
                        expected.add(head);
                        ages.add(live?0.25f:Math.nextDown(1f));
                    }
                }
                NativeSolarParticleRecordUpdate.compactOwned(records,r->r,source,stride);
                if(!records.equals(expected))throw new AssertionError("Order or membership "+geometry+"/"+stride+"/"+mask);
                for(int i=0;i<records.size();i++)if(records.get(i).originalUncheckedScalar(42)!=ages.get(i))
                    throw new AssertionError("Age repair "+geometry+"/"+stride+"/"+mask);
                checks++;
            }
        }
        System.out.println("Particle group compaction passed "+checks+" cases");
    }
}
