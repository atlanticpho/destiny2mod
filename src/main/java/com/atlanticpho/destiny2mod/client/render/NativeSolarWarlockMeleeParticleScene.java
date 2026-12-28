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
final class NativeSolarWarlockMeleeParticleScene implements NativeSolarWork4.Scene {
    /** The existing allocator/record transport is shared without changing its
     * source arithmetic. A skill supplies only its actual owner and inputs. */
    interface Host {
        Object identity();
        int scope();
        int sequence();
        int actorId();
        long sourceNow();
        NativeSolarMcParticleScene.Inputs inputs();
        NativeSolarObjectChannels.Snapshot channels();
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle);
        default int originalDynamicParticle(int index) {
            throw new IllegalArgumentException("No owned original dynamic particle source");
        }
        float[] motion();
    }
    static final class Batch implements NativeSkillParticleBatch {
        private static final class Entry {
            final NativeSolarWarlockMeleeParticleScene owner;
            final NativeSolarWork4.SpawnRequest request;
            final int[] selectors;
            final String particle;
            final NativeSolarWork4.Effect effect;
            final NativeSolarSourceAssets.Particle source;
            final NativeSolarSourceAssets.Cpu cpuSource;
            List<NativeSolarWork33.Pose> poses;
            NativeSolarParticleLocations.Bound locations;
            final NativeSolarParticleSampledBounds sampledBounds;
            boolean published,visible=true,initialBirthPending=true;
            long emissionStart,finishedEmission,consumedEmission;
            boolean emissionOpen;
            int viewClass,viewMask;
            Entry(NativeSolarWarlockMeleeParticleScene owner,NativeSolarWork4.SpawnRequest request,int[] selectors,String particle,NativeSolarWork4.Effect effect,
                  NativeSolarSourceAssets.Particle source,NativeSolarSourceAssets.Cpu cpuSource,NativeSolarParticleLocations.Bound locations,
                  NativeSolarSourceInputs.Bounds initialBounds) {
                this.owner=owner;this.request=request;this.selectors=selectors;this.particle=particle;this.effect=effect;this.source=source;this.cpuSource=cpuSource;this.locations=locations;this.poses=locations.birthInputs();
                sampledBounds=new NativeSolarParticleSampledBounds(initialBounds);
            }
            void beginEmission(long now){if(!emissionOpen){emissionStart=now;emissionOpen=true;}}
            void endEmission(long now){if(emissionOpen){finishedEmission+=now-emissionStart;emissionOpen=false;}}
            void observeStop(){if(emissionOpen&&(effect.flagsAC&1)==0)endEmission(effect.restartClock80-effect.remainingClock78);}
            long emissionTime(long now){return finishedEmission+(emissionOpen?now-emissionStart:0);}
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
        int diagnosticScope(NativeSolarWork4.Effect effect){var entry=entries.get(effect.identity.poolHandle());return entry==null?-1:entry.owner.phase.scope();}
        Map<Integer, Integer> publishedWorkCounts(Object phase) {
            var counts = new LinkedHashMap<Integer, Integer>();
            for (var entry : entries.values()) {
                if (entry.published && entry.owner.phase.identity() == phase) {
                    counts.merge(entry.request.workIndex(), 1, Integer::sum);
                }
            }
            return counts;
        }
        @Override public boolean initialBirthPending(NativeSolarWork4.Effect effect){return require(effect).initialBirthPending;}
        @Override public void consumeInitialBirth(NativeSolarWork4.Effect effect){require(effect).initialBirthPending=false;}
        @Override public float consumeEmissionSeconds(NativeSolarWork4.Effect effect,float frameSeconds){
            var entry=require(effect);entry.observeStop();long total=entry.emissionTime(entry.owner.phase.sourceNow());
            long elapsed=total-entry.consumedEmission;entry.consumedEmission=total;
            return NativeSolarWorkClock.ticksToSeconds(elapsed);
        }
        void discardExpiredBirths(long now){
            for(var e:entries.values())if(e.published&&e.initialBirthPending&&(e.effect.flagsAC&1)==0
                    &&Long.compareUnsigned(now,e.effect.restartClock80)>=0)e.initialBirthPending=false;
        }
        void refreshPlacements(){for(var e:entries.values())e.owner.originalPlacement77Bc10(e.effect);}
        /** Original Work4 stops the head and publishes child tail deadlines.
         * This MC batch renders each child independently, so its emission gate
         * must also follow that Work's end. Keep the original child deadlines;
         * do not repeat a child's initial birth until its next real Work start. */
        void stopMcWork(Object phase,int work) {
            for(var e:entries.values())if(e.owner.phase.identity()==phase&&e.request.workIndex()==work){
                e.endEmission(e.owner.phase.sourceNow());e.effect.flagsAC&=~1;
            }
        }
        /**MC retirement policy uses the stop deadline already written by
         * Work4.end (stop clock + original CPU128 tail). Invisible source
         * records must not keep a cast alive until its whole-scope watchdog.
         * This is not a transplant of the original global pool collector. */
        void expireStoppedTails(long now) {
            for(var entry:entries.values())entry.observeStop();
            for(var iterator=entries.values().iterator();iterator.hasNext();){
                var e=iterator.next();
                if((e.effect.flagsAC&1)==0&&(noMcTailConsumer(e)||(!e.initialBirthPending&&e.finishedEmission==e.consumedEmission&&Long.compareUnsigned(now,e.effect.restartClock80)>=0))){
                    iterator.remove();
                    effects.removeReleased(e.effect);
                }
            }
        }
        private static boolean noMcTailConsumer(Entry entry) {
            int category=Byte.toUnsignedInt(entry.cpuSource.sourceByte(0x14E));
            // Category15/17 feed the MC world field and water receivers and
            // retain their original CPU128 tails, including their first birth.
            // Category12's native DSV caster has no MC downstream recipient.
            return category==12;
        }
        private NativeSolarWork4.SpawnResult allocate(NativeSolarWarlockMeleeParticleScene owner,NativeSolarWork4.SpawnRequest request) {
            try {
                String tag=java.util.HexFormat.of().withUpperCase().toHexDigits(request.resolvedParticle());
                var source=assets.particle(tag);var cpu=assets.cpu(source.requireSlot(0));
            int[] selectors=request.row().selectors();
            String particle=request.row().particleTag();
            var locations=owner.locations(selectors,particle,cpu);
            List<NativeSolarWork33.Pose> poses=locations.birthInputs();
                if(poses.isEmpty()||!locations.hasEndpointInputs())return NativeSolarWork4.SpawnResult.NOT_CREATED;
                //18FD340@18FD4D3..4E5 memset(runtime,0,2C0), before source
                //descriptor writers and stage7/0. Bank5 is runtime[0..200).
                var state=cpu.newState(seeds.getAsInt(),Map.of(),locations.initialTransforms());
            state.initializeClearedEmitter();
            int flags=owner.phase.inputs().creationFlags(cpu,null)|1;
                //775BA0@775DC9..775DF3, propagated through18FCF50 output+C.
                //These are original CPU/GPU and auxiliary selectors, not MC
                //guesses based on whether a decoded CPU stage is empty.
                flags=(flags&~((1<<19)|(1<<21)))|((cpu.flags()&0x10)<<15)|((cpu.flags()&0x20000)<<4);
                int geometry=Byte.toUnsignedInt(cpu.sourceByte(0x154));
                //775D6E→1912740: owned modes2/4 are true in immutable
                //22ABEB4; this is the real adjacency/history selector.
                flags=(flags&~(1<<18))|((geometry==2||geometry==3||geometry==4)?1<<18:0);
                var bounds=owner.phase.inputs().initialBounds(cpu,locations);
                var distance=NativeSolarSourceInputs.distance(cpu.distanceProgram(),bounds,owner.phase.inputs().camera(),flags,owner.phase.inputs().originalLength());
                state.supplyOriginalDescriptor(0x20,distance.sourceFade());
                state.supplyOriginalDescriptor(0x33,distance.scaledSurfaceDistance());
                state.supplyOriginalDescriptor(0x28,owner.phase.inputs().initialSceneScalar(bounds));
                //3906D0 original7/0 and original burst descriptor; no births
                //are seeded here and no fixed64 particle count is selected.
                var runtime=new NativeSolarOwnedParticleRuntime(tag,cpu,state,0.0f);
                runtime.initialize(owner.phase.inputs().cpuInputs(cpu,owner.phase.channels(),0.0f,bounds,flags));
                if(owner.phase instanceof NativeArcGrenadeParticles arc)
                    NativeSolarSparkIntegration.allocated(arc.identity(),source,cpu,runtime,arc.currentSeconds());
                if(nextHandle==Integer.MAX_VALUE)throw new IllegalStateException("MC Solar particle identity space exhausted");
                int handle=nextHandle++;
                var identity=new NativeSolarWork4.Weak(1,handle); //MC monotonic identity, never recycled within this batch.
                long tail=NativeSolarGrenadePhaseClock.toSourceTicks(cpu.tailSeconds()); //77C837..847.
                var effect=new NativeSolarWork4.Effect(identity,request.resolvedParticle(),runtime,NativeSolarWork4.Weak.invalid(),
                    request.sourceActor(),handle,handle,flags,cpu.flags(),owner.phase.sourceNow(),tail,request.effectDuration());
                var entry=new Entry(owner,request,selectors,particle,effect,source,cpu,locations,bounds);entry.beginEmission(owner.phase.sourceNow());entry.published=true;
                entry.viewClass=owner.phase.inputs().ownerViewClass();entry.viewMask=owner.phase.inputs().ownerViewMask();entries.put(handle,entry);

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
        @Override public List<NativeSolarMcParticleScene.Collected> collect(float deltaSeconds) {
            if(!Float.isFinite(deltaSeconds)||deltaSeconds<0)throw new IllegalArgumentException("Actual MC frame delta required");
            List<NativeSolarMcParticleScene.Collected> result=new ArrayList<>(entries.size());
            for(Entry entry:entries.values())if(entry.published) {
                var channels=entry.owner.phase.channels();
                result.add(new NativeSolarMcParticleScene.Collected(entry.effect,entry.source,entry.cpuSource,entry.poses,channels,
                    entry.owner.phase.inputs().cpuInputs(entry.cpuSource,channels,deltaSeconds,entry.sampledBounds.current(),entry.effect.flagsAC),
                    entry.sampledBounds.current(),entry.visible,entry.viewClass,entry.viewMask,entry.locations,entry.owner.motion()));
            }
            return result;
        }
        @Override public void retireRendered(NativeSolarWork4.Effect effect) {
            //The render collector calls this after source live records drain,
            //rather than clearing particles at normal Work completion.
            require(effect);entries.remove(effect.identity.poolHandle());effects.removeReleased(effect);
        }
        boolean empty(){return entries.isEmpty();}
        int publishedEntries(){
            int count=0;
            for(var entry:entries.values())if(entry.published)count++;
            return count;
        }
        boolean emptyScope(int actualAllocation){return entries.values().stream().noneMatch(e->e.owner.phase.scope()==actualAllocation);}
        void clearMcWorld() {
            for(Entry entry:entries.values())effects.removeReleased(entry.effect);
            entries.clear();
        }
    }

    private final Host phase;
    private final Batch batch;
    NativeSolarWarlockMeleeParticleScene(NativeSolarWarlockMeleePresentation.Phase phase,Batch batch) {
        this(new Host(){
            @Override public Object identity(){return phase;}
            @Override public int scope(){return phase.scope;}
            @Override public int sequence(){return phase.sequence;}
            @Override public int actorId(){return phase.actorId;}
            @Override public long sourceNow(){return phase.cast.sourceNow();}
            @Override public NativeSolarMcParticleScene.Inputs inputs(){return phase.cast.inputs;}
            @Override public NativeSolarObjectChannels.Snapshot channels(){return phase.channels();}
            @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return phase.particlePoses(selector,particle);}
            @Override public float[] motion(){return phase.motion();}
        },batch);
    }
    NativeSolarWarlockMeleeParticleScene(Host phase,Batch batch) {
        this.phase=Objects.requireNonNull(phase);this.batch=Objects.requireNonNull(batch);
    }
    private NativeSolarParticleLocations.Bound locations(int[] selectors,String particle,NativeSolarSourceAssets.Cpu cpu) {
        List<List<NativeSolarWork33.Pose>> arrays=new ArrayList<>(selectors.length);
        for(int selector:selectors)arrays.add(phase.particlePoses(selector,particle));
        return new NativeSolarParticleLocations.Bound(cpu.locations(),arrays);
    }
    private float[] motion(){return phase.motion();}
    @Override public int originalDynamicParticle(int index){return phase.originalDynamicParticle(index);}
    @Override public int originalSequenceActor24(){return phase.actorId();}
    @Override public long originalClock10D1D20(){return phase.sourceNow();}
    @Override public long originalStopClock141B2A0(){return phase.sourceNow();}
    @Override public NativeSolarWork4.SpawnResult originalSpawn18Fc410(NativeSolarWork4.SpawnRequest request){return batch.allocate(this,request);}
    @Override public long originalParent13F5Af0(NativeSolarWork4.Effect first){batch.require(first);return first.identity.packed();}
    @Override public void originalPublish38E470(NativeSolarWork4.Effect effect){var entry=batch.require(effect);entry.beginEmission(phase.sourceNow());entry.published=true;entry.initialBirthPending=true;}
    @Override public void originalRelease18Fda00(NativeSolarWork4.Effect effect){batch.require(effect);batch.entries.remove(effect.identity.poolHandle());}
    @Override public void originalPlacement77Bc10(NativeSolarWork4.Effect effect){
        var e=batch.require(effect);
        var sample=locations(e.selectors,e.particle,e.cpuSource);
        if(!sample.hasEndpointInputs()){
            // No births from a half-attached strip. Its emitted tail retains
            // the last complete pair and matching bounds until it drains.
            e.poses=List.of();
            return;
        }
        e.locations=sample;
        e.poses=sample.birthInputs();
        e.sampledBounds.sample(e.cpuSource,e.locations,e.effect.CPU.sourceState(),e.owner.phase.inputs());}
    @Override public void originalSpatialViewD68020(int handle,int view){batch.entries.get(handle).visible=view!=-1;}
    @Override public int originalOwner340(){return phase.inputs().ownerViewClass();}
    @Override public int originalOwner341(){return phase.inputs().ownerViewMask();}
    @Override public void originalSpatialFlagsD680F0(int handle,int a,int b){var e=Objects.requireNonNull(batch.entries.get(handle));e.viewClass=a;e.viewMask=b;}
    @Override public boolean originalViewPolicyD680C0(int a,int b){return phase.inputs().forceVisible(a,b);}
}
