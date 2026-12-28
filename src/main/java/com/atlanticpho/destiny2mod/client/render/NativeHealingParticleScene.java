package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.function.IntSupplier;

/** Original Work4/particle allocator with an explicit MC terrain/phase adapter.
 * Source u8 route selectors remain selectors; they are never interpreted as bone IDs.
 * Allocation IDs are local to one actual cast, with no native pool emulation. */
final class NativeHealingParticleScene implements NativeSolarWork4.Scene {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    static final class Batch implements NativeSkillParticleBatch {
        private static final class Entry {
            final NativeHealingParticleScene owner;
            final NativeSolarWork4.SpawnRequest request;
            final NativeSolarWork4.Effect effect;
            final NativeSolarSourceAssets.Particle source;
            final NativeSolarSourceAssets.Cpu cpuSource;
            List<NativeSolarWork33.Pose> poses;
            NativeSolarParticleLocations.Bound locations;
            boolean published,visible=true,initialBirthPending=true;
            int viewClass,viewMask;
            Entry(NativeHealingParticleScene owner,NativeSolarWork4.SpawnRequest request,NativeSolarWork4.Effect effect,
                  NativeSolarSourceAssets.Particle source,NativeSolarSourceAssets.Cpu cpuSource,NativeSolarParticleLocations.Bound locations) {
                this.owner=owner;this.request=request;this.effect=effect;this.source=source;this.cpuSource=cpuSource;this.locations=locations;this.poses=locations.birthInputs();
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
        @Override public boolean initialBirthPending(NativeSolarWork4.Effect effect){return require(effect).initialBirthPending;}
        @Override public void consumeInitialBirth(NativeSolarWork4.Effect effect){require(effect).initialBirthPending=false;}
        void refreshPlacements(){for(var e:List.copyOf(entries.values()))e.owner.originalPlacement77Bc10(e.effect);}
        /** Original Work4 stops the head and publishes child tail deadlines.
         * This MC batch renders each child independently, so its emission gate
         * must also follow that Work's end. Keep the original child deadlines;
         * do not repeat a child's initial birth until its next real Work start. */
        void stopMcWork(NativeHealingGrenadePresentation.Phase phase,int work) {
            for(var e:entries.values())if(e.owner.phase==phase&&e.request.workIndex()==work)e.effect.flagsAC&=~1;
        }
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
        private NativeSolarWork4.SpawnResult allocate(NativeHealingParticleScene owner,NativeSolarWork4.SpawnRequest request) {
            try {
                String tag=HEX.toHexDigits(request.resolvedParticle());
                var source=assets.particle(tag);var cpu=assets.cpu(source.requireSlot(0));
                ByteBuffer raw=cpu.sourceView();
                if(raw.remaining()<=0x154)throw new IllegalArgumentException("Original CPU source header is incomplete");
                var locations=owner.locations(request,cpu);
                List<NativeSolarWork33.Pose> poses=locations.birthInputs();
                if(poses.isEmpty())return NativeSolarWork4.SpawnResult.NOT_CREATED;
                //18FD340@18FD4D3..4E5 memset(runtime,0,2C0), before source
                //descriptor writers and stage7/0. Bank5 is runtime[0..200).
                Map<Integer,float[]> allocated=new LinkedHashMap<>();
                for(int row=0;row<32;row++)allocated.put(5*64+row,new float[4]);
                var state=cpu.newState(seeds.getAsInt(),allocated,locations.initialTransforms());
                int flags=owner.phase.cast.inputs.creationFlags(cpu,null)|1;
                //775BA0@775DC9..775DF3, propagated through18FCF50 output+C.
                //These are original CPU/GPU and auxiliary selectors, not MC
                //guesses based on whether a decoded CPU stage is empty.
                flags=(flags&~((1<<19)|(1<<21)))|((raw.getInt(0x44)&0x10)<<15)|((raw.getInt(0x44)&0x20000)<<4);
                int geometry=Byte.toUnsignedInt(raw.get(0x154));
                //775D6E→1912740: owned modes2/4 are true in immutable
                //22ABEB4; this is the real adjacency/history selector.
                flags=(flags&~(1<<18))|((geometry==2||geometry==4)?1<<18:0);
                var bounds=owner.phase.cast.inputs.bounds(cpu,poses);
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
                long tail=NativeSolarGrenadePhaseClock.toSourceTicks(raw.getFloat(0x128)); //77C837..847.
                var effect=new NativeSolarWork4.Effect(identity,request.resolvedParticle(),runtime,NativeSolarWork4.Weak.invalid(),
                    request.sourceActor(),handle,handle,flags,raw.getInt(0x44),owner.phase.cast.sourceNow(),tail,request.effectDuration());
                var entry=new Entry(owner,request,effect,source,cpu,locations);entry.published=true;
                entry.viewClass=owner.phase.cast.inputs.ownerViewClass();entry.viewMask=owner.phase.cast.inputs.ownerViewMask();entries.put(handle,entry);

                return new NativeSolarWork4.SpawnResult(true,identity,effect);
            } catch(IOException error){throw new UncheckedIOException("Complete grenade source assets are required",error);}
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
            // Healing CPU inputs depend only on the phase and the current frame.
            // Poses and bounds still belong to the individual emitter.
            record Frame(NativeSolarObjectChannels.Snapshot channels,NativeSolarParticleCpu.Inputs inputs) {}
            var frames=new java.util.IdentityHashMap<NativeHealingGrenadePresentation.Phase,Frame>();
            for(Entry entry:entries.values())if(entry.published) {
                var phase=entry.owner.phase;
                var frame=frames.get(phase);
                if(frame==null){
                    var channels=phase.channels();
                    frame=new Frame(channels,phase.cast.inputs.cpuInputs(entry.cpuSource,channels,deltaSeconds));
                    frames.put(phase,frame);
                }
                result.add(new NativeSolarMcParticleScene.Collected(entry.effect,entry.source,entry.cpuSource,entry.poses,frame.channels(),
                    frame.inputs(),
                    entry.owner.phase.cast.inputs.bounds(entry.cpuSource,entry.poses),entry.visible,entry.viewClass,entry.viewMask,entry.locations,entry.owner.motion()));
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

    private final NativeHealingGrenadePresentation.Phase phase;
    private final Batch batch;
    NativeHealingParticleScene(NativeHealingGrenadePresentation.Phase phase,Batch batch) {
        this.phase=Objects.requireNonNull(phase);this.batch=Objects.requireNonNull(batch);
    }
    private NativeSolarParticleLocations.Bound locations(NativeSolarWork4.SpawnRequest request,NativeSolarSourceAssets.Cpu cpu) {
        var selectors=request.row().selectors();
        List<List<NativeSolarWork33.Pose>> arrays=new ArrayList<>(selectors.length);
        for(int selector:selectors)arrays.add(phase.poses(selector));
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
    @Override public void originalPlacement77Bc10(NativeSolarWork4.Effect effect){var e=batch.require(effect);e.locations=locations(e.request,e.cpuSource);e.poses=e.locations.birthInputs();}
    @Override public void originalSpatialViewD68020(int handle,int view){batch.entries.get(handle).visible=view!=-1;}
    @Override public int originalOwner340(){return phase.cast.inputs.ownerViewClass();}
    @Override public int originalOwner341(){return phase.cast.inputs.ownerViewMask();}
    @Override public void originalSpatialFlagsD680F0(int handle,int a,int b){var e=Objects.requireNonNull(batch.entries.get(handle));e.viewClass=a;e.viewMask=b;}
    @Override public boolean originalViewPolicyD680C0(int a,int b){return phase.cast.inputs.forceVisible(a,b);}
}
