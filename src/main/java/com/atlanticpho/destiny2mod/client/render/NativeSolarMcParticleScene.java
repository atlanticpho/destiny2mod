package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** MC allocation/placement adapter for the original Work4 lifecycle.
 * Source formulas and clocks are reused, while allocation identities, culling
 * membership and retirement belong to MC. No original global pool is required.
 * The class has no event registration and cannot enable MaterialGl admission.
 */
final class NativeSolarMcParticleScene implements NativeSolarWork4.Scene {
    /** Actual world/camera/host snapshot used both at creation and each frame.
     * InitialSceneScalar explicitly adapts MC's environment: MC has no Destiny
     * scene-cell provider, so that host chooses the original absent-provider
     * branch, rather than creating a fake scene map or an invented light value.
     */
    interface Inputs {
        NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,
                NativeSolarObjectChannels.Snapshot channels,float deltaSeconds);
        /** Allocation-local bounds/flags. Existing Solar consumers retain their
         * exact three-argument behaviour; Fists named355 requires this context. */
        default NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,
                NativeSolarObjectChannels.Snapshot channels,float deltaSeconds,
                NativeSolarSourceInputs.Bounds actualBounds,int actualEffectFlags){
            return cpuInputs(source,channels,deltaSeconds);
        }
        NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses);
        /** Source bounds may select different physical arrays from emitted birth poses. */
        default NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,NativeSolarParticleLocations.Bound actual){return bounds(source,actual.birthInputs());}
        default NativeSolarSourceInputs.Bounds initialBounds(NativeSolarSourceAssets.Cpu source,NativeSolarParticleLocations.Bound actual){return bounds(source,actual);}
        default NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,NativeSolarParticleLocations.Bound actual,NativeSolarParticleCpu.State state){return bounds(source,actual);}
        /** CPU named imports use the current allocation's physical location arrays and the active view. */
        default Map<String,Float> particleChannels(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot object,
                NativeSolarSourceInputs.Bounds bounds,int flags){
            boolean distance=source.channelKeys().contains(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE);
            var rows=object.rows();
            if(!distance&&rows.isEmpty())return Map.of();
            var named=new LinkedHashMap<String,Float>();
            for(var row:rows)named.put(java.util.HexFormat.of().withUpperCase().toHexDigits(row.name()),Float.intBitsToFloat(row.value().xBits()));
            if(distance)
                named.put(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE,
                        NativeSolarSourceInputs.distance(source.distanceProgram(),bounds,camera(),flags,originalLength()).scaledSurfaceDistance());
            return named;
        }
        NativeSolarSourceInputs.View camera();
        NativeSolarSourceInputs.OriginalLength originalLength();
        float initialSceneScalar(NativeSolarSourceInputs.Bounds actualBounds);
        /** MC view/attachment classification; formula-affecting source bits
         * must be derived from that classification, not native offline globals.
         */
        int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node owner);
        int ownerViewClass();
        int ownerViewMask();
        boolean forceVisible(int viewClass,int viewMask);
    }
    record Collected(NativeSolarWork4.Effect effect,NativeSolarSourceAssets.Particle source,
                     NativeSolarSourceAssets.Cpu cpuSource,List<NativeSolarWork33.Pose> poses,
                     NativeSolarObjectChannels.Snapshot channels,NativeSolarParticleCpu.Inputs cpuInputs,
                     NativeSolarSourceInputs.Bounds bounds,boolean visible,int viewClass,int viewMask,
                     NativeSolarParticleLocations.Bound locations,float[] initialMotion) {
        // Entry poses are immutable birth inputs. Each producer supplies a fresh motion vector;
        // advance only reads it into a new group's own history.
    }
    static final class Batch implements NativeSkillParticleBatch {
        private static final class Entry {
            final NativeSolarMcParticleScene owner;
            final NativeSolarWork4.SpawnRequest request;
            final NativeSolarWork4.Effect effect;
            final NativeSolarSourceAssets.Particle source;
            final NativeSolarSourceAssets.Cpu cpuSource;
            List<NativeSolarWork33.Pose> poses;
            NativeSolarParticleLocations.Bound locations;
            boolean published,visible=true;
            int viewClass,viewMask;
            Entry(NativeSolarMcParticleScene owner,NativeSolarWork4.SpawnRequest request,NativeSolarWork4.Effect effect,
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
        private NativeSolarWork4.SpawnResult allocate(NativeSolarMcParticleScene owner,NativeSolarWork4.SpawnRequest request) {
            try {
                String tag=String.format("%08X",request.resolvedParticle());
                var source=assets.particle(tag);var cpu=assets.cpu(source.requireSlot(0));
                ByteBuffer raw=cpu.sourceView();
                var locations=owner.locations(request,cpu);
                List<NativeSolarWork33.Pose> poses=locations.birthInputs();
                if(poses.isEmpty())return NativeSolarWork4.SpawnResult.NOT_CREATED;
                //18FD340@18FD4D3..4E5 memset(runtime,0,2C0), before source
                //descriptor writers and stage7/0. Bank5 is runtime[0..200).
                var state=cpu.newState(seeds.getAsInt(),Map.of(),locations.initialTransforms());
                state.initializeClearedEmitter();
                int flags=owner.inputs.creationFlags(cpu,owner.owner)|1;
                //775BA0@775DC9..775DF3, propagated through18FCF50 output+C.
                //These are original CPU/GPU and auxiliary selectors, not MC
                //guesses based on whether a decoded CPU stage is empty.
                flags=(flags&~((1<<19)|(1<<21)))|((raw.getInt(0x44)&0x10)<<15)|((raw.getInt(0x44)&0x20000)<<4);
                int geometry=Byte.toUnsignedInt(raw.get(0x154));
                //775D6E→1912740: owned modes2/4 are true in immutable
                //22ABEB4; this is the real adjacency/history selector.
                flags=(flags&~(1<<18))|((geometry==2||geometry==4)?1<<18:0);
                var bounds=owner.inputs.bounds(cpu,poses);
                var distance=NativeSolarSourceInputs.distance(cpu.distanceProgram(),bounds,owner.inputs.camera(),flags,owner.inputs.originalLength());
                state.supplyOriginalDescriptor(0x20,distance.sourceFade());
                state.supplyOriginalDescriptor(0x33,distance.scaledSurfaceDistance());
                state.supplyOriginalDescriptor(0x28,owner.inputs.initialSceneScalar(bounds));
                //3906D0 original7/0 and original burst descriptor; no births
                //are seeded here and no fixed64 particle count is selected.
                var runtime=new NativeSolarOwnedParticleRuntime(tag,cpu,state,0.0f);
                runtime.initialize(owner.inputs.cpuInputs(cpu,owner.sequence.originalObjectChannels19107B0(),0.0f));
                if(nextHandle==Integer.MAX_VALUE)throw new IllegalStateException("MC Solar particle identity space exhausted");
                int handle=nextHandle++;
                var identity=new NativeSolarWork4.Weak(1,handle); //MC monotonic identity, never recycled within this batch.
                long tail=NativeSolarGrenadePhaseClock.toSourceTicks(raw.getFloat(0x128)); //77C837..847.
                var effect=new NativeSolarWork4.Effect(identity,request.resolvedParticle(),runtime,NativeSolarWork4.Weak.invalid(),
                    request.sourceActor(),handle,handle,flags,raw.getInt(0x44),owner.nowTicks.getAsLong(),tail,request.effectDuration());
                var entry=new Entry(owner,request,effect,source,cpu,locations);entry.published=true;entries.put(handle,entry);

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
        @Override public List<Collected> collect(float deltaSeconds) {
            if(!Float.isFinite(deltaSeconds)||deltaSeconds<0)throw new IllegalArgumentException("Actual MC frame delta required");
            List<Collected> result=new ArrayList<>(entries.size());
            for(Entry entry:entries.values())if(entry.published) {
                var channels=entry.owner.sequence.originalObjectChannels19107B0();
                result.add(new Collected(entry.effect,entry.source,entry.cpuSource,entry.poses,channels,
                    entry.owner.inputs.cpuInputs(entry.cpuSource,channels,deltaSeconds),
                    entry.owner.inputs.bounds(entry.cpuSource,entry.poses),entry.visible,entry.viewClass,entry.viewMask,entry.locations,entry.owner.motion()));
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
    private final NativeSolarChildActors.Node owner;
    private final NativeSolarActorScene.Sequence sequence;
    private final Supplier<NativeSolarSequenceActivation> activation;
    private final NativeSolarDynamicParticles dynamic;
    private final Batch batch;
    private final LongSupplier nowTicks;
    private final Inputs inputs;
    NativeSolarMcParticleScene(NativeSolarChildActors.Node owner,NativeSolarActorScene.Sequence sequence,
            Supplier<NativeSolarSequenceActivation> activation,NativeSolarDynamicParticles dynamic,
            Batch batch,LongSupplier sourceClock,Inputs inputs) {
        this.owner=Objects.requireNonNull(owner);this.sequence=Objects.requireNonNull(sequence);
        this.activation=Objects.requireNonNull(activation);this.dynamic=Objects.requireNonNull(dynamic);
        this.batch=Objects.requireNonNull(batch);nowTicks=Objects.requireNonNull(sourceClock);this.inputs=Objects.requireNonNull(inputs);
    }
    private NativeSolarParticleLocations.Bound locations(NativeSolarWork4.SpawnRequest request,NativeSolarSourceAssets.Cpu cpu) {
        int packed=NativeSolarWork4LocationSources.require(request.definition().sequence(),request.workIndex(),request.row().ordinal());
        int count=packed&15;
        if(count!=request.row().sourceLocationCount())throw new IllegalArgumentException("Original Work4 selector count differs");
        List<List<NativeSolarWork33.Pose>> arrays=new ArrayList<>(count);
        for(int i=0;i<count;i++){
            packed>>>=4;
            int selector=packed&15;
            List<NativeSolarWork33.Pose> result=new ArrayList<>();
            for(var routed:sequence.originalRoutes().refreshed(selector,0,Integer.MAX_VALUE))
                if((routed.flags0()&1)!=0)result.add(Objects.requireNonNull(routed.pose()));
            arrays.add(result);
        }
        return new NativeSolarParticleLocations.Bound(cpu.locations(),arrays);
    }
    private float[]motion(){var velocity=owner.pose().velocityPerSecond();return new float[]{(float)velocity.x,(float)velocity.y,(float)velocity.z,0};}
    @Override public int originalDynamicParticle(int index){return dynamic.originalParticle198(index);}
    @Override public int originalSequenceActor24(){return owner.actor().sourceId();}
    @Override public long originalClock10D1D20(){return nowTicks.getAsLong();}
    @Override public long originalStopClock141B2A0(){return nowTicks.getAsLong();}
    @Override public NativeSolarWork4.SpawnResult originalSpawn18Fc410(NativeSolarWork4.SpawnRequest request){return batch.allocate(this,request);}
    @Override public long originalParent13F5Af0(NativeSolarWork4.Effect first){batch.require(first);return first.identity.packed();}
    @Override public void originalPublish38E470(NativeSolarWork4.Effect effect){batch.require(effect).published=true;}
    @Override public void originalRelease18Fda00(NativeSolarWork4.Effect effect){batch.require(effect);batch.entries.remove(effect.identity.poolHandle());}
    @Override public void originalPlacement77Bc10(NativeSolarWork4.Effect effect){var entry=batch.require(effect);entry.locations=locations(entry.request,entry.cpuSource);entry.poses=entry.locations.birthInputs();}
    @Override public void originalSpatialViewD68020(int handle,int view){batch.entries.get(handle).visible=view!=-1;}
    @Override public int originalOwner340(){return inputs.ownerViewClass();}
    @Override public int originalOwner341(){return inputs.ownerViewMask();}
    @Override public void originalSpatialFlagsD680F0(int handle,int a,int b){var entry=Objects.requireNonNull(batch.entries.get(handle));entry.viewClass=a;entry.viewMask=b;}
    @Override public boolean originalViewPolicyD680C0(int a,int b){return inputs.forceVisible(a,b);}
}
