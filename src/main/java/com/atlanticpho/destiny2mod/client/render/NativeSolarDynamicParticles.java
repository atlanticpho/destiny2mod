package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Original6D92/6D93 compiled particle selection18F69F0→18F6E60. Unregistered. */
final class NativeSolarDynamicParticles {
    record Candidate(int[] requiredBits,int[] excludedBits,int particle) {
        Candidate { requiredBits=requiredBits.clone();excludedBits=excludedBits.clone(); }
    }
    record Entry(int sourceOffset,List<Candidate> candidates) {
        Entry { candidates=List.copyOf(candidates); }
    }
    record Source(int sequence,int runtimeNested160,int definitionNested,List<Entry> entries) {
        Source { entries=List.copyOf(entries); }
    }
    /** Actual top component root+20 relative bitset returned by DFED0; no inherited MC tag guess. */
    interface OriginalTags { boolean originalBit(int index); }
    private final Source source;
    private final int[] selected;
    private boolean initialized;

    NativeSolarDynamicParticles(Source actualSource) {
        source=Objects.requireNonNull(actualSource);selected=new int[source.entries().size()];
        java.util.Arrays.fill(selected,-1); //All original6D92 runtime+38 slots carry FFFF/FFFF.
    }
    /** Original6D92 method0 initializes each slot in source order, independently of Work start. */
    void initializeOriginal18F69F0(OriginalTags actualTopRootTags) {
        Objects.requireNonNull(actualTopRootTags);
        for(int index=0;index<selected.length;index++) {
            int particle=-1;
            for(Candidate candidate:source.entries().get(index).candidates()) {
                boolean pass=true;
                for(int bit:candidate.requiredBits)if(!actualTopRootTags.originalBit(bit)){pass=false;break;}
                if(pass&&candidate.particle()!=-1)
                    for(int bit:candidate.excludedBits)if(actualTopRootTags.originalBit(bit)){pass=false;break;}
                if(pass)particle=candidate.particle();
                if(particle!=-1)break;
            }
            selected[index]=particle;
        }
        initialized=true;
    }
    /** Source38C1F0 resolves the same live sequence198/1AC table before any particle allocation. */
    int originalParticle198(int index) {
        if(!initialized)throw new IllegalStateException("Actual6D92 initializer has not published its particle table");
        return selected[index];
    }
    Source source() { return source; }
}
