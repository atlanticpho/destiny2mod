package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** MC component jobs and lifetime adapter shared by9479 and Work38.
 * The server cast grants authority; MC has no native prediction-clock interface
 * or external941870 B0 providers. Those are explicit local query misses. */
final class NativeSolarMcSequenceScene implements NativeSolarSequenceExecution.Scene,
        NativeSolarOwnedWorkCallbacks.Bridge38 {
    private final NativeSolarGrenadeOwner.Identity cast;
    private final NativeSolarChildActors.Node node;
    private final NativeSolarActorScene actors;
    private final NativeSolarMcChildScene children;
    private final IntConsumer retireOwner;
    NativeSolarMcSequenceScene(NativeSolarGrenadeOwner.Identity cast,NativeSolarChildActors.Node node,
            NativeSolarActorScene actors,NativeSolarMcChildScene children,IntConsumer retireOwner) {
        this.cast=Objects.requireNonNull(cast);this.node=Objects.requireNonNull(node);
        this.actors=Objects.requireNonNull(actors);this.children=Objects.requireNonNull(children);
        this.retireOwner=Objects.requireNonNull(retireOwner);
    }
    @Override public int originalD6A30(int componentOwner24) { actors.actors().require(componentOwner24);return componentOwner24; }
    @Override public int originalEntityMainOwner4C(int entity2C) { return actors.originalEntityMainOwner4C(entity2C); }
    @Override public boolean original799720(int owner) { return !actors.actors().require(owner).retired(); }
    @Override public boolean originalActorBitset10ED239(int entity2C) { actors.actors().require(entity2C);return true; }
    @Override public void original256F30(int entity2C) { retireOwner.accept(actors.originalEntityMainOwner4C(entity2C)); }
    @Override public void original63C100(int entity2C,int componentOwner) {
        if(actors.actors().require(componentOwner).originalEntity2C()!=entity2C)
            throw new IllegalArgumentException("Component completion crossed MC entity ownership");
        retireOwner.accept(componentOwner);
    }
    @Override public int originalSequenceEntity4c(int entity2C) { return originalEntityMainOwner4C(entity2C); }
    @Override public void original10E9290() {
        //All17 owned compiled definition3AB counts are0; the original refresh
        //returns without sampling or publishing any actor-reference row.
    }
    @Override public void enableOriginalComponentJobs(int sequence,int definitionOffset68,boolean enabled) {
        if(NativeSolarSequenceActivationSources.source(sequence).originalJobDefinitionOffset68()!=definitionOffset68)
            throw new IllegalArgumentException("MC job registration differs from this original sequence");
        NativeSolarGrenadeOwner.enableOriginalSequence(cast,node.actor().allocation(),sequence,enabled);
    }
    @Override public NativeSolarSequenceTime.Binding originalTimeBinding348() { return null; }
    @Override public List<Supplier<NativeSolarChildActors.Weak>> original941870Providers(int entity) {
        actors.actors().require(entity);return List.of();
    }
    @Override public NativeSolarSockets.PoseProvider originalPoseQuery644a00(int entity,int mainOwner) {
        if(actors.originalEntityMainOwner4C(entity)!=mainOwner)throw new IllegalArgumentException("Pose main owner differs");
        return children.originalEntityPoseProvider(entity);
    }
    @Override public void original63e350(int entity,int mode) {
        actors.actors().require(entity);
        if(mode!=0)throw new IllegalArgumentException("New original scene-root request mode");
        //63E799..63E7AF mode0 sets the root's scene64120 registration bit.
        //The MC child scene already published this entity. This is not a
        //visibility toggle;9479 retains its separate original entity bit16.
    }
    @Override public boolean original7978a0(int owner) {
        actors.actors().require(owner);
        //7978A0 checks the original owner-indexed controller table for a
        //registered object. MC virtual actors have no such native provider.
        return false;
    }
    @Override public void original7977c0(int owner) {
        actors.actors().require(owner);
        throw new IllegalStateException("Original owner controller request requires a registered provider");
    }
    @Override public int originalControllerViewQuality9(int entity) {
        actors.actors().require(entity);return 255; //MC supplies its complete world view, not a native controller byte.
    }
    @Override public void original642bc0(int entity,int request) {
        actors.actors().require(entity);
        //642BC0 lowers controller+0A to min(current,unsigned request).
        //MC supplies a complete world view (quality255 above), so9479 never
        //enters the authored lower-quality branch. No scene visibility changes.
        throw new IllegalStateException("MC full-view policy cannot request a native lower-quality controller");
    }
    @Override public boolean originalActorBitset32a3680(int entity) {
        actors.actors().require(entity);return false; //MC cast clocks do not opt into native network prediction priority.
    }
}
