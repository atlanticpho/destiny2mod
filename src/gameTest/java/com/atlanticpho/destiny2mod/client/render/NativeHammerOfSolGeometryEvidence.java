package com.atlanticpho.destiny2mod.client.render;

import java.util.*;

/** Development-only observation of the two actual original history strips.
 * 1912470/493240 emits 2*N vertices only when N>1; a single real record has
 * no strip primitives. This never changes records or substitutes a draw. */
final class NativeHammerOfSolGeometryEvidence {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final Set<String> PARTICLES=Set.of("80C3D64B","80C3D64D");
    private static final class Observed {int frames,maxRecords,draws;}
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<String,Observed>> CASTS=new LinkedHashMap<>();
    static void observe(NativeSolarMcParticleCollector.Source source,NativeSolarMcParticleRecords.Updated actual,
                        NativeSolarMcParticleGeometry.Packed packed){
        if(!ENABLED||!(source instanceof NativeHammerOfSolPresentation.Cast cast)||!PARTICLES.contains(actual.collected().source().tag()))return;
        if(Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x154))!=2||actual.gpuBirth())
            throw new IllegalStateException("Original own CPU strip consumer changed");
        int max=actual.groups().stream().mapToInt(g->g.records.size()).max().orElse(0);
        if((max>1)!=!packed.draws().isEmpty())throw new IllegalStateException("Actual original strip count/draw condition differs");
        var rows=CASTS.computeIfAbsent(cast.id,k->new LinkedHashMap<>());var r=rows.computeIfAbsent(actual.collected().source().tag(),k->new Observed());
        r.frames++;r.maxRecords=Math.max(r.maxRecords,max);r.draws+=packed.draws().size();
        while(CASTS.size()>64)CASTS.remove(CASTS.keySet().iterator().next());
    }
    static boolean onlySingleRecord(NativeSolarGrenadeOwner.Identity cast,String particle){
        var r=CASTS.getOrDefault(cast,Map.of()).get(particle);return r!=null&&r.frames>0&&r.maxRecords==1&&r.draws==0;
    }
    static Map<String,Object> diagnostic(NativeSolarGrenadeOwner.Identity cast){
        var out=new LinkedHashMap<String,Object>();
        for(var e:CASTS.getOrDefault(cast,Map.of()).entrySet())out.put(e.getKey(),Map.of("actual_collected_frames",e.getValue().frames,
            "maximum_actual_records_in_one_group",e.getValue().maxRecords,"actual_original_strip_draws",e.getValue().draws,
            "original_minimum_records_for_strip",2));return out;
    }
    private NativeHammerOfSolGeometryEvidence(){}
}
