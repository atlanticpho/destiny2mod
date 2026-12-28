package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** MC identities for the original live record groups. Source arithmetic owns
 * emission, birth/history and per-record update; MC owns list/storage transport.
 * Geometry stage5 and GPU/raster submission consume the returned groups. */
final class NativeSolarMcParticleRecords implements NativeSolarSourceInputs.OriginalLength {
    private static final java.util.function.Function<Record,NativeSolarParticleCpu.State> RECORD_STATE = r -> r.state;
    static final class Record {
        final NativeSolarParticleCpu.State state;
        int previousGpuByteOffset=-1;
        Record(NativeSolarParticleCpu.State state){this.state=Objects.requireNonNull(state);}
    }
    static final class Group {
        List<Record> records=new ArrayList<>();
        final ByteBuffer sourceHistory=ByteBuffer.allocate(0xD0).order(ByteOrder.LITTLE_ENDIAN);
        final List<NativeSolarWork33.Pose> previousPoses=new ArrayList<>();
        final Map<Integer,NativeSolarWork33.Pose> lastTransforms=new java.util.LinkedHashMap<>();
        NativeSolarWork33.Pose current;
        NativeSolarWork33.Pose previousMcPose;
        final float[] mcMotion=new float[4],previousPosition=new float[3],packedPose=new float[8];
        int previousCount,newBirths,originalBirthBase21C,geometrySpan=1;
        Group(NativeSolarWork33.Pose pose){current=pose;}
    }
    static final class Effect {
        final NativeSolarWork4.Effect identity;
        final NativeSolarParticleRecordUpdate.Source source;
        final ByteBuffer bytes;
        final List<Group> groups=new ArrayList<>();
        final List<List<NativeSolarWork33.Pose>> lastLocations=new ArrayList<>();
        final List<List<NativeSolarWork33.Pose>> previousLocations=new ArrayList<>();
        Map<Integer,NativeSolarParticleCpu.Transform> previousDerived=Map.of();
        int retiredCount21C;
        boolean publicationConsumed;
        long lastVisit;
        Effect(NativeSolarMcParticleScene.Collected collected){
            identity=collected.effect();bytes=collected.cpuSource().sourceView();
            source=collected.cpuSource().recordSource();
        }
    }
    record Updated(NativeSolarMcParticleScene.Collected collected,Effect state,List<Group> groups,
                   boolean active,boolean gpuBirth) {
        Updated {groups=List.copyOf(groups);}
    }
    private final NativeSolarOriginalMath math;
    private final Map<NativeSolarWork4.Effect,Effect> effects=new IdentityHashMap<>();
    private long visit;
    NativeSolarMcParticleRecords(NativeSolarOriginalMath math){this.math=Objects.requireNonNull(math);}

    List<Updated> advance(NativeSkillParticleBatch batch,NativeSolarMcFrame camera,float deltaSeconds,
                          float mcGravitySourceUnits) {
        var collected=batch.collect(deltaSeconds);
        List<Updated> result=new ArrayList<>(collected.size());
        long currentVisit=++visit;
        for(var frame:collected) {
            var state=effects.get(frame.effect());
            if(state==null){state=new Effect(frame);effects.put(frame.effect(),state);}
            state.lastVisit=currentVisit;
            Updated updated;
            try{boolean publication=batch.initialBirthPending(frame.effect());
                // The initial allocation already ran3906D0(0). A later real
                // Work4 publish is3906D0(1), not another allocation or a mere
                // initialBirthPending hint. END's changed deadline is not a
                // publication and an inactive head cannot rearm its emitter.
                if(publication&&state.publicationConsumed&&(frame.effect().flagsAC&1)!=0)
                    frame.effect().CPU.republishOriginal3906D0(frame.cpuInputs());
                updated=advance(frame,state,camera,deltaSeconds,mcGravitySourceUnits,publication,batch.consumeEmissionSeconds(frame.effect(),deltaSeconds));
                state.publicationConsumed=true;
                batch.consumeInitialBirth(frame.effect());}
            catch(RuntimeException error){throw new IllegalStateException("Particle transport failed: particle="+frame.source().tag()+" CPU="+frame.source().requireSlot(0),error);}
            boolean empty=true;for(var group:state.groups)if(!group.records.isEmpty()){empty=false;break;}
            if(!updated.active()&&empty) {
                batch.retireRendered(frame.effect());effects.remove(frame.effect());
            } else result.add(updated);
        }
        for(var it=effects.values().iterator();it.hasNext();)if(it.next().lastVisit!=currentVisit)it.remove();
        return result;
    }

    @NativeRenderLayout.FrameEntry
    private Updated advance(NativeSolarMcParticleScene.Collected frame,Effect effect,NativeSolarMcFrame camera,
                            float dt,float gravity,boolean initialBirthPending,float emissionSeconds) {
        var emitter=frame.effect().CPU.sourceState();
        //MC source clocks can start and stop a 0.0001s Work between render
        //frames. Consume its initial event exactly once instead of silently
        //losing the authored one-shot. This is an MC event handoff policy.
        boolean sourceHeadActive=(frame.effect().flagsAC&1)!=0;
        boolean mcSparkEventOnly=!sourceHeadActive&&initialBirthPending&&NativeSolarSparkIntegration.selected(frame);
        boolean active=sourceHeadActive||emissionSeconds>0||initialBirthPending&&!mcSparkEventOnly,gpu=(frame.effect().flagsAC&(1<<19))!=0;
        for(int i=0;i<frame.poses().size();i++) {
            if(i==effect.groups.size())effect.groups.add(new Group(frame.poses().get(i)));
            else effect.groups.get(i).current=frame.poses().get(i);
        }
        //Loss of an attachment stops births for that actual group. Its existing
        //particles continue through the source lifetime; no identity pose appears.
        boolean endpoint=NativeSolarParticleEndpointGeometry.selected(frame);
        for(Group group:effect.groups) {
            NativeSolarParticleRecordUpdate.compactOwned(group.records,RECORD_STATE,effect.source,
                    endpoint?group.geometrySpan:1);
            if(endpoint)group.geometrySpan=1;
            group.previousCount=group.records.size();group.newBirths=0;
        }
        var inputs=frame.locations().inputLocations();
        for(int i=0;i<inputs.size();i++)if(!inputs.get(i).isEmpty()){
            var pose=inputs.get(i).getFirst();
            emitter.supplyOriginalTransform(i,new NativeSolarParticleCpu.Transform(pose.positionScale(),pose.rotation()));
        }
        var eye=camera.cameraSource();var view=new NativeSolarSourceInputs.View(eye[0],eye[1],eye[2],1.0f);
        frame.effect().CPU.prepareEmitterFrame(new NativeSolarOwnedParticleRuntime.CpuFrame(active,false,dt,
                frame.effect().effectDuration88,frame.bounds(),view,frame.effect().flagsAC,this,
                0.0f,false,frame.visible(),effect.groups.size(),List.of(),frame.cpuInputs()));
        if(endpoint){
            int span=NativeSolarParticleEndpointGeometry.span(frame,emitter,math);
            for(var group:effect.groups){group.records=NativeSolarParticleEndpointGeometry.resize(group.records,1,span,
                Byte.toUnsignedInt(effect.bytes.get(0x14B)),Byte.toUnsignedInt(effect.bytes.get(0x14C)));group.geometrySpan=span;}
        }
        for(int slot=0;slot<frame.locations().inputLocations().size();slot++) {
            var poses=frame.locations().inputLocations().get(slot);
            if(slot==effect.lastLocations.size())effect.lastLocations.add(poses);
            else if(!poses.isEmpty()) {
                // Bound already owns immutable lists. Copy only when detached
                // elements need their last sample appended to the new prefix.
                var old=effect.lastLocations.get(slot);
                if(old.size()<=poses.size())effect.lastLocations.set(slot,poses);
                else {
                    var retained=new ArrayList<NativeSolarWork33.Pose>(old.size());
                    retained.addAll(poses);
                    retained.addAll(old.subList(poses.size(),old.size()));
                    effect.lastLocations.set(slot,java.util.Collections.unmodifiableList(retained));
                }
            }
            for(int group=0;group<effect.groups.size();group++) {
                int element=group<frame.locations().renderCount()?group:0;
                if(element<poses.size())effect.groups.get(group).lastTransforms.put(slot,poses.get(element));
            }
        }
        var emitterTransforms=emitter.originalTransforms();
        for(var entry:emitterTransforms.entrySet())if(entry.getKey()>=frame.locations().source().initialCount()) {
            var pose=entry.getValue();
            var snapshot=new NativeSolarWork33.Pose(pose.quaternion(),pose.position());
            for(Group group:effect.groups)group.lastTransforms.put(entry.getKey(),snapshot);
        }
        int birthSlot=Byte.toUnsignedInt(effect.bytes.get(0x40));
        for(int group=0;group<frame.poses().size();group++) {
            //An authored derived birth pose (33EA4, for example) is written
            //by stage1. Distance/history/motion sample that physical output,
            //not merely the Work route used to establish its group count.
            if(birthSlot<frame.locations().source().initialCount()||emitterTransforms.containsKey(birthSlot))
                effect.groups.get(group).current=actualTransform(frame,emitter,birthSlot,group,effect.groups.get(group));
        }
        List<NativeSolarSourceEmitter.RecordState> sourceGroups=new ArrayList<>(effect.groups.size());
        for(int i=0;i<effect.groups.size();i++) {
            Group group=effect.groups.get(i);boolean attached=i<frame.poses().size();
            if(dt>0&&group.previousMcPose!=null){
                group.mcMotion[0]=(group.current.x-group.previousMcPose.x)/dt;
                group.mcMotion[1]=(group.current.y-group.previousMcPose.y)/dt;
                group.mcMotion[2]=(group.current.z-group.previousMcPose.z)/dt;
            }
            else if(group.previousMcPose==null)System.arraycopy(frame.initialMotion(),0,group.mcMotion,0,4);
            int distance=attached?NativeSolarDistanceEmission.births(effect.bytes,
                    emitter,dt,
                    group.current.positionScale(),group.sourceHistory,math):0;
            sourceGroups.add(new NativeSolarSourceEmitter.RecordState(attached,group.records.size()/group.geometrySpan,distance));
        }
        //MC deliberately retains authored highest-detail births. It supplies
        //actual visibility and attachment membership, not a native scene pool.
        var birthFrame=new NativeSolarOwnedParticleRuntime.CpuFrame(active,false,emissionSeconds,
                frame.effect().effectDuration88,frame.bounds(),view,frame.effect().flagsAC,this,
                0.0f,false,frame.visible(),sourceGroups.size(),sourceGroups,frame.cpuInputs());
        var births=mcSparkEventOnly?frame.effect().CPU.emitPreparedMcPendingBurstOnly(birthFrame):frame.effect().CPU.emitPreparedFrame(birthFrame);
        if(births.preserveRecordBirthCounts())throw new IllegalStateException("MC never requests the source-blocked frame branch");
        var direction=gpu?null:forward(camera);
        var recordView=gpu?null:new NativeSolarParticleAttributes.View(eye,direction);
        for(int groupIndex=0;groupIndex<effect.groups.size();groupIndex++) {
            Group group=effect.groups.get(groupIndex);int count=births.count(groupIndex);group.newBirths=count;group.originalBirthBase21C=effect.retiredCount21C;
            for(int birth=0;birth<count;birth++) {
                var particle=gpu?emitter.allocateMcRecord(emitter.originalSeed(),Map.of()):emitter.allocateMcRecord(emitter.originalSeed());
                if(gpu){particle.originalDescriptorScalar(42,0.0f);effect.retiredCount21C++;}
                else {
                    birth(effect,group,groupIndex,particle,frame,birth,count,recordView);
                }
                emitter.originalSeed(particle.originalSeed());
                group.records.add(new Record(particle));
                if(endpoint)for(int sample=1;sample<group.geometrySpan;sample++)group.records.add(NativeSolarParticleEndpointGeometry.copy(group.records.getLast(),Byte.toUnsignedInt(effect.bytes.get(0x14B)),Byte.toUnsignedInt(effect.bytes.get(0x14C))));
            }
            int total=group.records.size();
            boolean groupActive=active&&groupIndex<frame.poses().size();
            if(gpu){
                // GPU lifetimes are emitter constants. The final active trail
                // record still freezes at the authored boundary.
                float step=NativeSolarParticleRecordUpdate.ageStep(dt,effect.source.fallbackDuration128());
                int frozen=groupActive&&effect.source.sourceTailGeometry()?total-1:-1;
                for(int index=0;index<total;index+=group.geometrySpan)
                    NativeSolarParticleRecordUpdate.advanceBy(group.records.get(index).state,index==frozen?0.0f:step);
                continue;
            }
            java.util.Arrays.fill(group.previousPosition,0f);
            for(int index=0;index<total;index+=group.geometrySpan) {
                var particle=group.records.get(index).state;particle.importMcEmitter(emitter);
                particle.importOriginalTransforms(emitter);
                int referenceElement=groupIndex<frame.locations().renderCount()?groupIndex:0;
                var reference=actualTransform(frame,particle,Byte.toUnsignedInt(effect.bytes.get(0x41)),referenceElement,group);
                var attachment=actualTransform(frame,particle,Byte.toUnsignedInt(effect.bytes.get(0x40)),groupIndex,group);
                NativeSolarParticleRecordUpdate.advance(particle,effect.source,
                        new NativeSolarParticleRecordUpdate.Context(dt,reference,attachment,recordView,gravity,
                                groupActive,index,total,false),frame.cpuInputs(),math,
                        group.previousPosition,index+1<total?group.records.get(index+1).state:null);
            }
        }
        return new Updated(frame,effect,effect.groups,active,gpu);
    }

    @NativeRenderLayout.FrameEntry
    private void birth(Effect effect,Group group,int groupIndex,NativeSolarParticleCpu.State particle,
                       NativeSolarMcParticleScene.Collected frame,int birthIndex,int birthCount,NativeSolarParticleAttributes.View birthView) {
        //These selected strip programs read their incoming XY phase in
        //stage2. MC starts a fresh strip at phase0; the original allocator's
        //initial phase is unconfirmed. Do not initialize unrelated lanes.
        String cpu=frame.source().requireSlot(0);
        //Descriptor30 is the host elapsed-seconds export written after each
        //render record. A new MC record starts at elapsed0, so a stage4 read
        //on its first frame has a real initial age rather than unwritten data.
        if(particle.originalDescriptorPresent(30))particle.originalDescriptorComponents(30,new float[]{0},1);
        // C35D85 stage2 is exactly bank1[5].xy -> bank2[6].xy,
        // with an empty stage6; the original allocator's initial phase is
        // still unknown. This extends only the explicit MC fresh-strip policy.
        if(cpu.equals("80C35705")||cpu.equals("80C35711")||cpu.equals("80C35D85"))
            particle.initializeMcRecordLanes(1,5,new float[4],3);
        // Pure copies into globally unread scratch are proven once by the
        // source CPU interpreter. They do not initialize unknown record lanes.
        // C35D95 has the same explicit fresh-strip phase policy, at row3:
        // stage2 copies bank1[3].xy -> bank2[6].xy; stage6 is empty.
        if(cpu.equals("80C35D95"))particle.initializeMcRecordLanes(1,3,new float[4],3);
        effect.retiredCount21C=NativeSolarParticleBirthShapes.originalPrefix(particle,
                frame.cpuSource().birthModes(),effect.retiredCount21C,frame.cpuInputs(),math);
        var current=actualTransform(frame,particle,Byte.toUnsignedInt(effect.bytes.get(0x40)),groupIndex,group);
        var birth=current;
        if(groupIndex<frame.poses().size()&&(effect.source.flags44()&0x600)!=0){
            float tangent=group.previousPoses.size()>=2&&(effect.source.flags44()&0x400)!=0
                ?particle.originalUncheckedDescriptor(48,1)[0]:0.0f;
            birth=NativeSolarParticleBirthHistory.sample(effect.source.flags44(),groupIndex,frame.poses().size(),
                new NativeSolarParticleBirthHistory.History(Byte.toUnsignedInt(group.sourceHistory.get(0xC9)),group.previousPoses),
                current,birthIndex,birthCount,tangent,math);
        }
        var reference=actualTransform(frame,particle,Byte.toUnsignedInt(effect.bytes.get(0x41)),groupIndex<frame.locations().renderCount()?groupIndex:0,group);
        //The MC attachment's linear motion is measured from actual consecutive
        //poses; native engine allocation handles do not enter the formula.
        float[] motion=group.mcMotion;
        float[] position6=particle.originalUncheckedDescriptor(6,3);
        float[] velocity7=particle.originalUncheckedDescriptor(7,3);
        NativeSolarParticleBirthTransformMath.transform(reference,birth,position6,velocity7,
                motion[0],motion[1],motion[2],particle.originalUncheckedScalar(36));
        particle.originalDescriptorComponents(6,position6,3);
        particle.originalDescriptorComponents(7,velocity7,3);
        NativeSolarParticleCpu.State previous=group.records.isEmpty()?null:group.records.getLast().state;
        NativeSolarParticleAttributes.original778720(particle,previous,previous==null,birth.rotation(),reference,
                birthView,math,attributeMath);
    }
    private final NativeSolarGrenadeSourceGeometry.OriginalMath attributeMath=new NativeSolarGrenadeSourceGeometry.OriginalMath(){
        @Override public float atan2f(float y,float x){return math.arcTangent2(y,x);}
        @Override public float lengthXYZ(float x,float y,float z){return length(x,y,z);}
    };

    /**Called after original stage5, prepare and GPU collection. This ordering
     * is important: distance births above must see the previous frame's pose. */
    void finishFrame(Updated frame,float delta,int actualGpuOutputByteOffset) {
        int cursor=actualGpuOutputByteOffset;
        float[] q=new float[4],p=new float[4];
        for(int i=0;i<frame.groups().size();i++) {
            Group group=frame.groups().get(i);var pose=group.current;
            group.previousMcPose=pose;
            pose.packInto(group.packedPose);
            NativeSolarDistanceEmission.finishSourceFrame(group.sourceHistory,group.packedPose,frame.state().source.flags44(),
                    frame.collected().effect().flagsAC,delta,frame.active()&&i<frame.collected().poses().size(),frame.gpuBirth()?cursor:0);
            cursor+=group.records.size()*Byte.toUnsignedInt(frame.state().bytes.get(0x14C))*16;
            group.previousPoses.clear();
            int count=Math.min(Byte.toUnsignedInt(group.sourceHistory.get(0xC9)),3);
            for(int previous=0;previous<count;previous++) {
                for(int lane=0;lane<4;lane++){q[lane]=group.sourceHistory.getFloat(previous*32+lane*4);p[lane]=group.sourceHistory.getFloat(previous*32+16+lane*4);}
                group.previousPoses.add(new NativeSolarWork33.Pose(q,p));
            }
        }
        frame.state().previousLocations.clear();frame.state().previousLocations.addAll(frame.state().lastLocations);
        frame.state().previousDerived=frame.collected().effect().CPU.sourceState().originalTransforms();
    }
    @Override public float length(float x,float y,float z) {
        float square=(y*y+x*x)+z*z,estimate=math.reciprocalSqrtEstimate(square);
        float correction=(estimate*estimate)*(0.5f*square),inverse=(0.5f-correction)*estimate+estimate;
        if(Float.isNaN(inverse))inverse=estimate;return inverse==Float.POSITIVE_INFINITY?0.0f:inverse*square;
    }
    static NativeSolarWork33.Pose requireTransform(NativeSolarParticleCpu.State state,int index) {
        var transform=state.originalTransform(index);
        if(transform==null)throw new NullPointerException("Consumed original CPU transform slot missing: "+index);
        return new NativeSolarWork33.Pose(transform.quaternion(),transform.position());
    }
    /**76F58E selects the real reference array element, falling back to element
     * zero only when the group lies outside runtime2AC. Physical metadata rows
     * remain separate from the CPU selector array and the Work route array. */
    static NativeSolarWork33.Pose actualTransform(Updated updated,int group,int physicalSlot) {
        int element=group<updated.collected().locations().renderCount()?group:0;
        return actualTransform(updated.collected(),updated.collected().effect().CPU.sourceState(),physicalSlot,element,updated.groups().get(group));
    }
    private static NativeSolarWork33.Pose actualTransform(NativeSolarMcParticleScene.Collected frame,
            NativeSolarParticleCpu.State state,int slot,int element,Group group) {
        if(slot<frame.locations().inputLocations().size()) {
            var input=frame.locations().inputLocations().get(slot);
            if(element<0||element>=input.size())return Objects.requireNonNull(group.lastTransforms.get(slot),
                    "Detached particle has no previously sampled source pose");
            var pose=input.get(element);group.lastTransforms.put(slot,pose);return pose;
        }
        if(element!=0)throw new IllegalArgumentException("Derived transform array requires actual per-element source output");
        return requireTransform(state,slot);
    }
    private static NativeSolarParticleCpu.Transform transform(NativeSolarWork33.Pose pose){return new NativeSolarParticleCpu.Transform(pose.positionScale(),pose.rotation());}
    private static float[] forward(NativeSolarMcFrame camera) {
        float[] inverse=camera.sourceInverseView();return new float[]{-inverse[8],-inverse[9],-inverse[10],0};
    }
    void clear(){effects.clear();}
}
