package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Per-allocation spatial history. Loss of the current attachment stops pose
 * admission; it does not move already emitted records to a fabricated bound. */
final class NativeSolarParticleSampledBounds {
    private NativeSolarSourceInputs.Bounds last;
    NativeSolarParticleSampledBounds(NativeSolarSourceInputs.Bounds atAllocation){last=Objects.requireNonNull(atAllocation);}
    NativeSolarSourceInputs.Bounds current(){return last;}
    void sample(NativeSolarSourceAssets.Cpu source,NativeSolarParticleLocations.Bound actual,
                NativeSolarMcParticleScene.Inputs inputs){
        if(actual.hasBirthInputs())last=Objects.requireNonNull(inputs.bounds(source,actual));
    }
    void sample(NativeSolarSourceAssets.Cpu source,NativeSolarParticleLocations.Bound actual,
                NativeSolarParticleCpu.State state,NativeSolarMcParticleScene.Inputs inputs){
        // D84570 consumes the physical transform arena, including stage-1
        // derived rows. Before their first production retain D84B50's bound;
        // never alias a derived endpoint to the first route or execute stage 1 twice.
        if(actual.hasBirthInputs()&&NativeFistsSourceBounds.hasDerivedEndpoints(actual.source(),state))
            last=Objects.requireNonNull(inputs.bounds(source,actual,state));
    }
    void sample(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> actual,
                NativeSolarMcParticleScene.Inputs inputs){
        if(!actual.isEmpty())last=Objects.requireNonNull(inputs.bounds(source,actual));
    }
}
