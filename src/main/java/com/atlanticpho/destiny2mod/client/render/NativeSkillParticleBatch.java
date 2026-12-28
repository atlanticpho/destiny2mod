package com.atlanticpho.destiny2mod.client.render;

import java.util.List;

/** MC particle transport shared by complete skill presenters. Original CPU,
 * geometry and material execution remains in the existing collector. */
interface NativeSkillParticleBatch {
    NativeSolarSourceAssets sourceAssets();
    NativeSolarWork4.Effects effects();
    default NativeSolarWork4.Definition sourceDefinition(int sequence,int work){return sourceAssets().particleWorkDefinition(sequence,work);}
    default NativeSolarWork4 createWork(NativeSolarWork4.Definition source,NativeSolarWorkClock.State clock,NativeSolarWork4.Scene scene){
        return new NativeSolarWork4(source,sourceAssets().particleWorkInitialState(source.sequence(),source.workIndex()),clock,effects(),scene);
    }
    List<NativeSolarMcParticleScene.Collected> collect(float deltaSeconds);
    void retireRendered(NativeSolarWork4.Effect effect);
    default boolean initialBirthPending(NativeSolarWork4.Effect effect){return false;}
    default void consumeInitialBirth(NativeSolarWork4.Effect effect){}
    /** Actual active time since this effect last reached the particle collector.
     * Source-clock hosts also deliver a final interval after Work END. */
    default float consumeEmissionSeconds(NativeSolarWork4.Effect effect,float frameSeconds){
        return (effect.flagsAC&1)!=0||initialBirthPending(effect)?frameSeconds:0;
    }
}
