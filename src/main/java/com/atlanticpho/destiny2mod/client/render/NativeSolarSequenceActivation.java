package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.Objects;

/** Actual10ECC40 start admission and owned initial10EAF00 branch. Unregistered. */
final class NativeSolarSequenceActivation {
    record Source(int sequence,int rootPacked39C,int definitionFlags3A8,int mode342,int flags345,
                  long originalElapsed90,int originalJobDefinitionOffset68,int actorReferenceCount3AB,
                  int mode344,int mode380,int mode381,int viewThreshold3A9,int request3AA,
                  int originalRate378Bits,int originalTarget37CBits,int stopPredicateOffset,byte[] stopPredicateBytes) {
        Source { stopPredicateBytes=stopPredicateBytes.clone(); }
        @Override public byte[] stopPredicateBytes() { return stopPredicateBytes.clone(); }
    }
    /** The actual optional10F1750 payload fields10..16; absence retains the source template. */
    record CreationOverrides(int mode342,int mode343,int mode344,int mode380,int mode381,int flags345,int publication340) {}
    interface Scene {
        /** Original10E9290: actual owner/reference refresh; all owned definition3AB counts arezero. */
        void original10E9290();
        /**14110C0/1440330/DF760 component-mask activation, not a FIFO or an invented event. */
        void enableOriginalComponentJobs(int sourceSequence,int originalDefinitionOffset68,boolean enabled);
    }
    private final Source source;
    private final NativeSolarActorState.Registry actors;
    private final NativeSolarActorState.Actor actor;
    private final NativeSolarSequenceOwner owner;
    private final NativeSolarSequenceLifecycle lifecycle;
    private final NativeSolarRoutes routes;
    private final Scene scene;
    private final NativeSolarSequenceTime time;
    private long elapsed90;
    private int mode342,mode344,mode380,mode381,flags345,publication340,publication341;

    NativeSolarSequenceActivation(Source actualSource,NativeSolarGraphOwner actualActor,
            NativeSolarActorState.Registry actualActors,NativeSolarSequenceOwner actualOwner,
            NativeSolarRoutes actualRoutes,NativeSolarFloatMath actualMath,Scene actualScene) {
        source=Objects.requireNonNull(actualSource);actor=actualActor.actor();
        actors=Objects.requireNonNull(actualActors);owner=Objects.requireNonNull(actualOwner);
        lifecycle=actualActor.originalSequenceLifecycle(source.sequence());routes=Objects.requireNonNull(actualRoutes);
        scene=Objects.requireNonNull(actualScene);elapsed90=source.originalElapsed90();
        mode342=source.mode342();flags345=source.flags345();
        mode344=source.mode344();mode380=source.mode380();mode381=source.mode381();
        time=new NativeSolarSequenceTime(Float.intBitsToFloat(source.originalRate378Bits()),
                Float.intBitsToFloat(source.originalTarget37CBits()),Objects.requireNonNull(actualMath));
    }

    long originalElapsed90() { return elapsed90; }
    Source source() { return source; }
    int originalFlags345() { return flags345; }
    int originalMode342() { return mode342; }
    void addOriginalElapsed90(long ticks) { elapsed90+=ticks; }
    NativeSolarSequenceTime originalTime() { return time; }
    int originalPublication340() { return publication340; }
    int originalPublication341() { return publication341; }
    int originalMode344() { return mode344; }
    void storeOriginalPublication340341(int value340,int mask341) {
        if(((value340|mask341)&~255)!=0)throw new IllegalArgumentException("Original publication bytes required");
        publication340=value340;publication341=mask341;
    }
    void storeOriginal342(int value) { mode342=value&255; }
    void storeOriginal345(int value) { flags345=value&255; }

    /**10E8470 source field writes after actual context/definition resolution; no bootstrap defaults. */
    void prepareOriginal10E8470(int originalGlobal340,int actualWrapperDefinition92,int actualCreationFlags6C,
                               boolean original79BD20,CreationOverrides actualOptionalOverrides) {
        if((originalGlobal340&~255)!=0)throw new IllegalArgumentException("Actual source global publication byte required");
        owner.clearOriginalDisabledGroups();elapsed90=0L; //340E10 is a proven zero-clock leaf.
        publication340=originalGlobal340;publication341=255;
        if(actualOptionalOverrides!=null) {
            var p=actualOptionalOverrides;mode342=p.mode342()&255;lifecycle.storeOriginal343(p.mode343());
            mode344=p.mode344()&255;mode380=p.mode380()&255;mode381=p.mode381()&255;
            flags345=p.flags345()&255;publication340=p.publication340()&255;
        }
        if(actualWrapperDefinition92==17&&(actualCreationFlags6C&4)==0)mode344=1;
        if((actualCreationFlags6C&64)!=0){mode344=1;mode381=1;}
        int flags=lifecycle.originalFlags382();
        flags=(flags&~1)|((actualCreationFlags6C&8)!=0?1:0)|0x10;
        flags=original79BD20?flags|0x100:flags&~0x100;
        lifecycle.storeOriginalFlags382(flags);
        //Reference38 reset and ownership300 publication are performed by the shared actor binding stage.
    }

    /** Original10EDDD0 stops only the authored root, resets disabled groups/time, then actor refs. */
    void originalStop10EDDD0() {
        int root=source.rootPacked39C();
        if((root&255)!=255)owner.forceStop(new NativeSolarSourceGroup.Child((root&255)!=0,root>>>16,true));
        owner.clearOriginalDisabledGroups();elapsed90=0L; //10EDE50 ->340E10.
        //All17 source definition1B8/compiled3AB counts are0:10ED6C0 returns before queries/publication.
    }

    /** The original once-only auto-start gate; controlled sequences retain their later actual admission. */
    void originalInitialAutoStart10EAF00() {
        int flags=lifecycle.originalFlags382();
        if((flags&2)==0&&(source.definitionFlags3A8()&1)!=0&&mode342!=1) {
            originalStart10ECC40(0.0f);
            lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()|2);
        } else if((flags&0x200)!=0) {
            scene.original10E9290();
            lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()&~0x200);
        }
    }

    /** Original start keeps every admission gate before time, route, callback or job changes. */
    boolean originalStart10ECC40(float alreadyElapsed) {
        if(!Float.isFinite(alreadyElapsed))throw new IllegalArgumentException("Actual source elapsed time required");
        int flags=lifecycle.originalFlags382();
        if(owner.activeGroupCount()>0||owner.activeWorkCount()>0)return false;
        if((flags&0x20)!=0)return false;
        int entityFlags=actors.require(actor.originalEntity2C()).flags4();
        if((entityFlags&8)!=0)return false;
        lifecycle.storeOriginalFlags382((flags&~8)|0x10);
        elapsed90=NativeSolarGrenadePhaseClock.toSourceTicks(alreadyElapsed);
        if((flags345&2)==0) {
            scene.original10E9290();
            lifecycle.storeOriginalFlags382(lifecycle.originalFlags382()&~0x200);
        }
        routes.rebindSockets();
        routes.refreshOriginalCache();
        int root=source.rootPacked39C();
        if((root&255)!=255)
            owner.start(new NativeSolarSourceGroup.Child((root&255)!=0,root>>>16,true),alreadyElapsed);
        //10ECD76 reloads the entity flags after the root start callback.
        if((actors.require(actor.originalEntity2C()).flags4()&2)==0)
            scene.enableOriginalComponentJobs(source.sequence(),source.originalJobDefinitionOffset68(),true);
        if(lifecycle.originalOwnerReferences().originalCount()>0&&(lifecycle.originalFlags382()&0x80)==0)
            lifecycle.original10E9940();
        return true;
    }
}
