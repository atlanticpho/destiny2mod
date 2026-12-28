package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Current D844 original6D92 slot0. All four candidates name the same resource,
 * with an unconditional final candidate. No native tag bit is invented/read. */
final class NativeFistsActionDynamicParticleSources {
    private static final NativeSolarDynamicParticles.Source D844 = new NativeSolarDynamicParticles.Source(
        0x80C3D844,560,14728,List.of(new NativeSolarDynamicParticles.Entry(65728,List.of(
            new NativeSolarDynamicParticles.Candidate(new int[]{0},new int[]{1},0x80C3D7FA),
            new NativeSolarDynamicParticles.Candidate(new int[]{2},new int[]{1},0x80C3D7FA),
            new NativeSolarDynamicParticles.Candidate(new int[]{3},new int[]{1},0x80C3D7FA),
            new NativeSolarDynamicParticles.Candidate(new int[]{},new int[]{},0x80C3D7FA)))));
    static NativeSolarDynamicParticles.Source source(){return D844;}
    static int contextIndependentParticle(int sequence,int index) {
        if(sequence!=D844.sequence()||index!=0)throw new IllegalArgumentException("Unowned original Fists dynamic selector");
        return D844.entries().get(0).candidates().getFirst().particle();
    }
    private NativeFistsActionDynamicParticleSources(){}
}
