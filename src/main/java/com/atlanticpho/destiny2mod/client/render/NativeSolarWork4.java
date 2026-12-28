package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Original Work4 lifecycle and linked effect state. Unregistered, never a Work tick emitter. */
final class NativeSolarWork4 extends NativeSolarSequenceOwner.Callbacks {
    static final boolean RUNTIME_ADMITTED=false;
    record Weak(int generation,int poolHandle) {
        static Weak read(long source) { return new Weak((int)source,(int)(source>>>32)); }
        static final Weak INVALID = new Weak(-1,-1);
        static Weak invalid() { return INVALID; }
        long packed() { return Integer.toUnsignedLong(generation)|(Integer.toUnsignedLong(poolHandle)<<32); }
    }
    record ParticleRow(int ordinal,int sourceOffset,int sourceLocationCount,int poseDefinitionOffset,
                       int directParticle,int dynamicIndex,int[] selectors,String particleTag) {
        ParticleRow(int ordinal,int sourceOffset,int sourceLocationCount,int poseDefinitionOffset,
                    int directParticle,int dynamicIndex){
            this(ordinal,sourceOffset,sourceLocationCount,poseDefinitionOffset,directParticle,dynamicIndex,null,null);
        }
    }
    record Definition(int sequence,int workIndex,int sourceOffset,List<ParticleRow> particles) {}
    /** Exact fields consumed by the lifecycle. Resolved construction must supply their original writers. */
    static final class Effect {
        final Weak identity;
        final int particle;
        final NativeSolarOwnedParticleRuntime CPU;
        Weak next20;
        int attachment48,spatial38,spatialView34,flagsAC;
        final int definitionFlags44;
        long restartClock80,remainingClock78;
        boolean childStopDeadline;
        final float effectDuration88;
        Effect(Weak actualIdentity,int actualParticle,NativeSolarOwnedParticleRuntime actualCPU,
               Weak originalNext,int originalAttachment,int originalSpatial,int originalSpatialView,
               int originalFlagsAC,int originalDefinitionFlags44,long originalRestartClock80,
               long originalRemainingClock78,float originalEffectDuration88) {
            identity=Objects.requireNonNull(actualIdentity);particle=actualParticle;CPU=Objects.requireNonNull(actualCPU);
            next20=Objects.requireNonNull(originalNext);attachment48=originalAttachment;
            spatial38=originalSpatial;spatialView34=originalSpatialView;flagsAC=originalFlagsAC;
            definitionFlags44=originalDefinitionFlags44;restartClock80=originalRestartClock80;
            remainingClock78=originalRemainingClock78;effectDuration88=originalEffectDuration88;
            if(identity.generation()==-1||identity.poolHandle()==-1||particle==-1)
                throw new IllegalArgumentException("Actual allocated source effect required");
        }
    }
    /** AF4E50 generation comparison, retaining native pool handles rather than MC entity IDs. */
    static final class Effects {
        private final Map<Integer,Effect> entries=new HashMap<>();
        Effect resolve(Weak weak) {
            if(weak.poolHandle()==-1||weak.generation()==-1)return null;
            Effect effect=entries.get(weak.poolHandle());
            return effect!=null&&effect.identity.generation()==weak.generation()?effect:null;
        }
        void publishAllocated(Effect effect) {
            Objects.requireNonNull(effect);
            if(entries.putIfAbsent(effect.identity.poolHandle(),effect)!=null)
                throw new IllegalStateException("Actual source allocation is still live");
        }
        void removeReleased(Effect effect) {
            if(!entries.remove(effect.identity.poolHandle(),effect))
                throw new IllegalStateException("Source release crossed effect allocation generations");
        }

    }
    record SpawnRequest(Definition definition,ParticleRow row,int resolvedParticle,int sourceActor,
                        int workIndex,float effectDuration,long originalParent13F5AF0) {}
    record SpawnResult(boolean originalSuccess,Weak originalOutput,Effect allocated) {
        static final SpawnResult NOT_CREATED = new SpawnResult(false, Weak.INVALID, null);
    }
    /** These calls are actual scene boundaries of18FC410/38B360, not empty lifecycle fallbacks. */
    interface Scene {
        /** Indexed owner198 table, invoked only when the source row index is not-1. */
        int originalDynamicParticle(int actualIndex);
        int originalSequenceActor24();
        long originalClock10D1D20();
        long originalStopClock141B2A0();
        /** Full18FC410 creation, including18FCF50/77C5F0/77BA80 and actual CPU initialization. */
        SpawnResult originalSpawn18Fc410(SpawnRequest request);
        long originalParent13F5Af0(Effect first);
        /** Original renderer publication; carries the actual source generation/handle. */
        void originalPublish38E470(Effect effect);
        void originalRelease18Fda00(Effect effect);
        /**77BC10 route/model selection and source flags3 update. */
        void originalPlacement77Bc10(Effect effect);
        void originalSpatialViewD68020(int handle,int view);
        int originalOwner340();
        int originalOwner341();
        void originalSpatialFlagsD680F0(int handle,int owner340,int owner341);
        boolean originalViewPolicyD680C0(int owner340,int owner341);
    }

    private final Definition definition;
    private final NativeSolarWorkClock.State clock;
    private final Effects effects;
    private final Scene scene;
    private Weak head;
    private float startDuration20;

    record InitialState(Weak head,float startDuration) {
        static InitialState read(byte[] originalRuntime40){
            if(originalRuntime40.length!=40)throw new IllegalArgumentException("Original67BB runtime required");
            var raw=ByteBuffer.wrap(originalRuntime40).order(ByteOrder.LITTLE_ENDIAN);
            return new InitialState(Weak.read(raw.getLong(0x18)),raw.getFloat(0x20));
        }
    }
    NativeSolarWork4(Definition source,byte[] originalRuntime40,NativeSolarWorkClock.State actualClock,
                     Effects actualEffects,Scene actualScene) {
        this(source,InitialState.read(originalRuntime40),actualClock,actualEffects,actualScene);
    }
    NativeSolarWork4(Definition source,InitialState initial,NativeSolarWorkClock.State actualClock,
                     Effects actualEffects,Scene actualScene) {
        definition=Objects.requireNonNull(source);clock=Objects.requireNonNull(actualClock);
        effects=Objects.requireNonNull(actualEffects);scene=Objects.requireNonNull(actualScene);
        head=initial.head();startDuration20=initial.startDuration();
    }
    @Override int slots(){return START|END|STOP|VISIBILITY;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float v){startOriginal774200();}
    @Override void end10(int i,NativeSolarWorkClock.State s){endOriginal772920();}
    @Override void stop18(int i,NativeSolarWorkClock.State s){stopOriginal7713c0();}
    @Override void visibility48(int i,NativeSolarWorkClock.State s,boolean v){visibilityOriginal772f30(v);}

    /**774200 checks the changed low32 generation only after38C1F0 succeeds. */
    private void startOriginal774200() {
        float duration=clock.remainingTicks==-1L?1.0f:
                NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
        startOriginal38C1f0(duration);
        startDuration20=clock.remainingTicks==-1L?1.0f:NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
    }

    /**38C1F0 preserves the entire resolved-row gate and existing-chain restart branch. */
    private boolean startOriginal38C1f0(float duration) {
        if(definition.particles().isEmpty())return false;
        // Resolve every dynamic row once, before touching the existing chain.
        var rows=definition.particles();
        int[] selected=new int[rows.size()];
        for(int i=0;i<selected.length;i++) {
            ParticleRow row=rows.get(i);
            int particle=row.dynamicIndex()==-1?row.directParticle():scene.originalDynamicParticle(row.dynamicIndex());
            if(particle==-1)return false;
            selected[i]=particle;
        }
        Effect current=effects.resolve(head);
        Effect candidate=current;
        int matched=0;
        while(candidate!=null && matched<selected.length && candidate.particle==selected[matched] && (candidate.flagsAC&0x40)==0) {
            candidate=effects.resolve(candidate.next20);
            matched++;
        }
        if(candidate==null && matched==selected.length) {
            for(Effect effect=current;effect!=null;effect=effects.resolve(effect.next20)) {
                effect.restartClock80=scene.originalClock10D1D20();effect.flagsAC|=1;
                effect.childStopDeadline=false;
                scene.originalPublish38E470(effect);
            }
            return true;
        }
        if(current!=null)detachOriginal38B5f0();
        var first=spawn(rows.getFirst(),selected[0],duration,-1L);
        head=Objects.requireNonNull(first.originalOutput());
        if(!first.originalSuccess())return false;
        Effect firstEffect=Objects.requireNonNull(first.allocated());
        if(selected.length==1)return true;
        firstEffect.flagsAC|=0x400;
        long originalParent=scene.originalParent13F5Af0(firstEffect);
        float combinedDuration=NativeSolarWorkClock.ticksToSeconds(firstEffect.remainingClock78)+duration;
        Effect previous=firstEffect;
        for(int i=1;i<selected.length;i++) {
            var child=spawn(rows.get(i),selected[i],combinedDuration,originalParent);
            previous.next20=Objects.requireNonNull(child.originalOutput());
            //The original failed allocation does not remove the already-created prefix.
            if(!child.originalSuccess())return false;
            previous=Objects.requireNonNull(child.allocated());
        }
        return true;
    }
    private SpawnResult spawn(ParticleRow row,int particle,float duration,long parent) {
        SpawnResult result=Objects.requireNonNull(scene.originalSpawn18Fc410(new SpawnRequest(definition,row,particle,
                scene.originalSequenceActor24(),definition.workIndex(),duration,parent)));
        Objects.requireNonNull(result.originalOutput());
        if(result.allocated()!=null) {
            if(result.allocated().particle!=particle)throw new IllegalStateException("Created source particle differs from resolved owned row");
            if(!result.allocated().identity.equals(result.originalOutput()))
                throw new IllegalStateException("Creation output differs from its actual source weak allocation");
            effects.publishAllocated(result.allocated());
        }
        if(result.originalSuccess()&&result.allocated()==null)
            throw new IllegalStateException("Successful native creation requires its actual published effect");
        return result;
    }

    /**772920 normal end requests an original stop; it is not a particle-pool clear. */
    private void endOriginal772920() {
        Effect current=effects.resolve(head);if(current!=null)endOriginal38B990(current);
    }
    private void endOriginal38B990(Effect current) {
        if((current.flagsAC&1)!=0) {
            //77CA80 clears emission and stores now+source78.10D1D50 is uint64 wrapping ADD.
            current.flagsAC&=~1;current.restartClock80=scene.originalStopClock141B2A0()+current.remainingClock78;
            long clock78=current.remainingClock78;
            for(Effect child=effects.resolve(current.next20);child!=null;child=effects.resolve(child.next20)) {
                child.restartClock80=(scene.originalStopClock141B2A0()+clock78)+child.remainingClock78;
                child.childStopDeadline=true;
            }
        }
        if((current.definitionFlags44&0x1000)!=0)release(current);
    }
    /**7713C0 sets bit6 after38B990, even if the latter released this pool entry. */
    private void stopOriginal7713c0() {
        Effect current=effects.resolve(head);if(current==null)return;
        endOriginal38B990(current);current.flagsAC|=0x40;
    }
    /** Registry+28 has additional attachment detachment; it is not ordinary stop18. */
    void stopOriginalSlot28() {
        Effect current=effects.resolve(head);if(current==null)return;
        endOriginal38B990(current);detachOriginal38B5f0();
    }
    private void detachOriginal38B5f0() {
        for(Effect effect=effects.resolve(head),next;effect!=null;effect=next) {
            next=effects.resolve(effect.next20);
            effect.attachment48=-1;
            if((effect.definitionFlags44&1)!=0)release(effect);
        }
    }
    private void release(Effect effect) {
        scene.originalRelease18Fda00(effect);effects.removeReleased(effect);
    }
    private void visibilityOriginal772f30(boolean enabled) {
        for(Effect effect=effects.resolve(head);effect!=null;effect=effects.resolve(effect.next20))if((effect.definitionFlags44&2)!=0&&effect.spatial38!=-1)
            scene.originalSpatialViewD68020(effect.spatial38,enabled?effect.spatialView34:-1);
    }
    /** Registry+50 performs real placement/model refresh separately from clock advancement. */
    void placementOriginalSlot50() {
        for(Effect effect=effects.resolve(head);effect!=null;effect=effects.resolve(effect.next20))scene.originalPlacement77Bc10(effect);
    }
    void flagsOriginalSlot58() {
        for(Effect effect=effects.resolve(head);effect!=null;effect=effects.resolve(effect.next20))if(effect.spatial38!=-1) {
            int a=scene.originalOwner340(),b=scene.originalOwner341();
            scene.originalSpatialFlagsD680F0(effect.spatial38,a,b);
            effect.flagsAC=scene.originalViewPolicyD680C0(a,b)?effect.flagsAC|0x100000:effect.flagsAC&~0x100000;
            effect.flagsAC&=~8;
        }
    }
    Weak originalHead() { return head; }
    float originalStartDuration20() { return startDuration20; }
    int originalEffectCount() {
        int count=0;
        for(Effect effect=effects.resolve(head);effect!=null;effect=effects.resolve(effect.next20)) count++;
        return count;
    }
    List<Effect> originalEffects() {
        var result = new ArrayList<Effect>();
        for(Effect effect=effects.resolve(head);effect!=null;effect=effects.resolve(effect.next20)) result.add(effect);
        return result;
    }
}
