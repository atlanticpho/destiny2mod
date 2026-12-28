package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.function.IntSupplier;

/** Original Work4/particle allocator with an explicit MC terrain/phase adapter.
 * Source u8 route selectors remain selectors; they are never interpreted as bone IDs.
 * Allocation IDs are local to one actual cast, with no native pool emulation. */
final class NativeThermiteParticleScene implements NativeSolarWork4.Scene {
    static final class Batch implements NativeSkillParticleBatch {
        private static final class Entry {
            final NativeThermiteParticleScene owner;
            final EmitterRow emitter;
            final NativeSolarWork4.Effect effect;
            final NativeSolarSourceAssets.Particle source;
            final NativeSolarSourceAssets.Cpu cpuSource;
            List<NativeSolarWork33.Pose> poses;
            NativeSolarParticleLocations.Bound locations;
            boolean published,visible=true,initialBirthPending=true;
            int viewClass,viewMask;
            Entry(NativeThermiteParticleScene owner,EmitterRow emitter,NativeSolarWork4.Effect effect,
                  NativeSolarSourceAssets.Particle source,NativeSolarSourceAssets.Cpu cpuSource,NativeSolarParticleLocations.Bound locations) {
                this.owner=owner;this.emitter=emitter;this.effect=effect;this.source=source;this.cpuSource=cpuSource;this.locations=locations;this.poses=locations.birthInputs();
            }
        }
        private final NativeSolarWork4.Effects effects=new NativeSolarWork4.Effects();
        private final NativeSolarSourceAssets assets;
        private final IntSupplier seeds;
        private final NativeSolarGrenadeOwner.Identity mcCast;
        private final Map<Integer,Entry> entries=new LinkedHashMap<>();
        private int nextHandle=1;
        Batch(NativeSolarSourceAssets assets,IntSupplier mcCastRandomSeed,NativeSolarGrenadeOwner.Identity mcCast) {
            this.assets=Objects.requireNonNull(assets);seeds=Objects.requireNonNull(mcCastRandomSeed);this.mcCast=Objects.requireNonNull(mcCast);
        }
        @Override public NativeSolarSourceAssets sourceAssets(){return assets;}
        @Override public NativeSolarWork4.Effects effects(){return effects;}
        NativeThermiteGrenadePresentation.Phase modelPhase(NativeSolarWork4.Effect effect) {
            var entry=require(effect);if(!entry.source.tag().equals("80C338FA"))return null;
            return entry.owner.phase;
        }
        @Override public boolean initialBirthPending(NativeSolarWork4.Effect effect){return require(effect).initialBirthPending;}
        @Override public void consumeInitialBirth(NativeSolarWork4.Effect effect){require(effect).initialBirthPending=false;}
        void refreshPlacements(){for(var e:entries.values())e.owner.originalPlacement77Bc10(e.effect);}
        /**MC retirement policy uses the stop deadline already written by
         * Work4.end (stop clock + original CPU128 tail). Invisible source
         * records must not keep a cast alive until its whole-scope watchdog.
         * This is not a transplant of the original global pool collector. */
        void expireStoppedTails(long now) {
            for(var iterator=entries.values().iterator();iterator.hasNext();){
                var e=iterator.next();
                if((e.effect.flagsAC&1)==0&&(noMcTailConsumer(e)||!e.initialBirthPending&&Long.compareUnsigned(now,e.effect.restartClock80)>=0)){
                    iterator.remove();
                    effects.removeReleased(e.effect);
                }
            }
        }
        private static boolean noMcTailConsumer(Entry entry) {
            int category=Byte.toUnsignedInt(entry.cpuSource.sourceByte(0x14E));
            //MC does not consume the original world impulse/water interfaces;
            //category12's isolated white mask likewise has no MC downstream
            //binding. Retain these only while their actual Work is active.
            //In particular C3053C's50.05s source tail must not hold invisible
            //world-interface records after the visible cast has finished.
            return category==12||category==15||category==17;
        }
        private NativeSolarWork4.SpawnResult allocate(NativeThermiteParticleScene owner,NativeSolarWork4.SpawnRequest request) {
            var row=owner.emitterRow(request);
            var source=row.source();var cpu=row.cpu();
            String tag=source.tag();
            var locations=owner.locations(row,cpu);
            List<NativeSolarWork33.Pose> poses=locations.birthInputs();
            if(poses.isEmpty())return NativeSolarWork4.SpawnResult.NOT_CREATED;
            //18FD340@18FD4D3..4E5 memset(runtime,0,2C0), before source
            //descriptor writers and stage7/0. Bank5 is runtime[0..200).
            var state=cpu.newState(seeds.getAsInt(),Map.of(),locations.initialTransforms());
            state.initializeClearedEmitter();
            int flags=owner.phase.cast.inputs.creationFlags(cpu,null)|1;
            flags=(flags&~((1<<19)|(1<<21)|(1<<18)))|row.flags();
            var bounds=NativeSolarSparkSourceBounds.apply(tag,cpu,owner.phase.cast.inputs.bounds(cpu,poses),poses,flags);
            var distance=NativeSolarSourceInputs.distance(cpu.distanceProgram(),bounds,owner.phase.cast.inputs.camera(),flags,owner.phase.cast.inputs.originalLength());
            state.supplyOriginalDescriptor(0x20,distance.sourceFade());
            state.supplyOriginalDescriptor(0x33,distance.scaledSurfaceDistance());
            state.supplyOriginalDescriptor(0x28,owner.phase.cast.inputs.initialSceneScalar(bounds));
            //3906D0 original7/0 and original burst descriptor; no births
            //are seeded here and no fixed64 particle count is selected.
            var runtime=new NativeSolarOwnedParticleRuntime(tag,cpu,state,0.0f);
            runtime.initialize(owner.phase.cast.inputs.cpuInputs(cpu,owner.phase.channels(),0.0f));
            if(nextHandle==Integer.MAX_VALUE)throw new IllegalStateException("MC Solar particle identity space exhausted");
            int handle=nextHandle++;
            var identity=new NativeSolarWork4.Weak(1,handle); //MC monotonic identity, never recycled within this batch.
            var effect=new NativeSolarWork4.Effect(identity,request.resolvedParticle(),runtime,NativeSolarWork4.Weak.invalid(),
                request.sourceActor(),handle,handle,flags,cpu.flags(),owner.phase.cast.sourceNow(),row.tail(),request.effectDuration());
            var entry=new Entry(owner,row,effect,source,cpu,locations);entry.published=true;
            entry.viewClass=owner.phase.cast.inputs.ownerViewClass();entry.viewMask=owner.phase.cast.inputs.ownerViewMask();entries.put(handle,entry);

            return new NativeSolarWork4.SpawnResult(true,identity,effect);
        }
        private Entry require(NativeSolarWork4.Effect effect) {
            Entry entry=Objects.requireNonNull(entries.get(effect.identity.poolHandle()),"Retired MC particle effect");
            if(entry.effect!=effect)throw new IllegalArgumentException("MC particle allocation identity differs");return entry;
        }
        /** Stable full frame collection: every live emitted definition remains
         * distinct. Source bounds/materials perform rejection downstream.
         */
        boolean hasPublished(){
            for(var entry:entries.values())if(entry.published)return true;
            return false;
        }
        @Override public List<NativeSolarMcParticleScene.Collected> collect(float deltaSeconds) {
            if(!Float.isFinite(deltaSeconds)||deltaSeconds<0)throw new IllegalArgumentException("Actual MC frame delta required");
            List<NativeSolarMcParticleScene.Collected> result=new ArrayList<>(entries.size());
            for(Entry entry:entries.values())if(entry.published) {
                var channels=entry.owner.phase.channels();
                result.add(new NativeSolarMcParticleScene.Collected(entry.effect,entry.source,entry.cpuSource,entry.poses,channels,
                    entry.owner.phase.cast.inputs.cpuInputs(entry.cpuSource,channels,deltaSeconds),
                    NativeSolarSparkSourceBounds.apply(entry.source.tag(),entry.cpuSource,entry.owner.phase.cast.inputs.bounds(entry.cpuSource,entry.poses),entry.poses,entry.effect.flagsAC),entry.visible,entry.viewClass,entry.viewMask,entry.locations,entry.owner.motion()));
            }
            return result;
        }
        @Override public void retireRendered(NativeSolarWork4.Effect effect) {
            //The render collector calls this after source live records drain,
            //rather than clearing particles at normal Work completion.
            require(effect);entries.remove(effect.identity.poolHandle());effects.removeReleased(effect);
        }
        void clearMcWorld() {
            for(Entry entry:entries.values())effects.removeReleased(entry.effect);
            entries.clear();
        }
    }

    private final NativeThermiteGrenadePresentation.Phase phase;
    private final Batch batch;
    NativeThermiteParticleScene(NativeThermiteGrenadePresentation.Phase phase,Batch batch) {
        this.phase=Objects.requireNonNull(phase);this.batch=Objects.requireNonNull(batch);
    }
    /** Immutable source bindings, scoped to one installed resource generation. */
    record EmitterRow(int tag,int[] selectors,NativeSolarSourceAssets.Particle source,
                      NativeSolarSourceAssets.Cpu cpu,int flags,long tail) {}
    static EmitterRow prepareEmitter(NativeSolarSourceAssets assets,int tag,int[] selectors)throws IOException {
        var source=assets.particle(String.format(java.util.Locale.ROOT,"%08X",tag));
        var cpu=assets.cpu(source.requireSlot(0));
        ByteBuffer raw=cpu.sourceView();
        if(raw.remaining()<=0x154)throw new IOException("Original CPU source header is incomplete");
        // 775BA0 and 775D6E: authored GPU/auxiliary and adjacency/history bits.
        int geometry=Byte.toUnsignedInt(raw.get(0x154));
        int flags=((cpu.flags()&0x10)<<15)|((cpu.flags()&0x20000)<<4)
                |((geometry==2||geometry==4)?1<<18:0);
        long tail=NativeSolarGrenadePhaseClock.toSourceTicks(raw.getFloat(0x128));
        return new EmitterRow(tag,selectors,source,cpu,flags,tail);
    }
    private EmitterRow emitterRow(NativeSolarWork4.SpawnRequest request) {
        var row=phase.cast.emitter(request.definition().sequence(),request.workIndex())[request.row().ordinal()];
        return row;
    }
    private NativeSolarParticleLocations.Bound locations(EmitterRow row,NativeSolarSourceAssets.Cpu cpu) {
        List<List<NativeSolarWork33.Pose>> arrays=new ArrayList<>(row.selectors().length);
        for(int selector:row.selectors())arrays.add(phase.particlePoses(selector,row.source().tag()));
        return new NativeSolarParticleLocations.Bound(cpu.locations(),arrays);
    }
    private float[] motion(){return phase.motion();}
    @Override public int originalDynamicParticle(int index){throw new IllegalArgumentException("No dynamic particle rows declared in this skill");}
    @Override public int originalSequenceActor24(){return phase.actorId;}
    @Override public long originalClock10D1D20(){return phase.cast.sourceNow();}
    @Override public long originalStopClock141B2A0(){return phase.cast.sourceNow();}
    @Override public NativeSolarWork4.SpawnResult originalSpawn18Fc410(NativeSolarWork4.SpawnRequest request){return batch.allocate(this,request);}
    @Override public long originalParent13F5Af0(NativeSolarWork4.Effect first){batch.require(first);return first.identity.packed();}
    @Override public void originalPublish38E470(NativeSolarWork4.Effect effect){var entry=batch.require(effect);entry.published=true;entry.initialBirthPending=true;}
    @Override public void originalRelease18Fda00(NativeSolarWork4.Effect effect){batch.require(effect);batch.entries.remove(effect.identity.poolHandle());}
    @Override public void originalPlacement77Bc10(NativeSolarWork4.Effect effect){var e=batch.require(effect);e.locations=locations(e.emitter,e.cpuSource);e.poses=e.locations.birthInputs();}
    @Override public void originalSpatialViewD68020(int handle,int view){batch.entries.get(handle).visible=view!=-1;}
    @Override public int originalOwner340(){return phase.cast.inputs.ownerViewClass();}
    @Override public int originalOwner341(){return phase.cast.inputs.ownerViewMask();}
    @Override public void originalSpatialFlagsD680F0(int handle,int a,int b){var e=Objects.requireNonNull(batch.entries.get(handle));e.viewClass=a;e.viewMask=b;}
    @Override public boolean originalViewPolicyD680C0(int a,int b){return phase.cast.inputs.forceVisible(a,b);}
}
