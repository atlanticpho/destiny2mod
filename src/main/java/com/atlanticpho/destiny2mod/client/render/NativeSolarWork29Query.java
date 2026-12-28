package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarWork29Curves;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Actual1726180 sphere admission, source ordering,914C filter and falloff. Unregistered. */
final class NativeSolarWork29Query {
    interface Runtime extends NativeSolarWork29PresentationConditions.Queries {
        float originalTime446fe0();
        int originalPolicy304();
        boolean originalPriority854870();
        long originalNow181b60();
    }
    private final NativeSolarActorScene.Sequence routes;
    private final NativeSolarSequenceGraphBindings.Bound inputs;
    private final NativeSolarMcSpatialScene collision;
    private final NativeSolarFloatMath math;
    private final Runtime runtime;
    private final Map<Integer,NativeSolarWork16.Frame> frames=new HashMap<>();
    NativeSolarWork29Query(NativeSolarActorScene.Sequence originalRoutes,
            NativeSolarSequenceGraphBindings.Bound originalInputs,NativeSolarMcSpatialScene actualCollision,
            NativeSolarFloatMath actualMath,Runtime actualRuntime) {
        routes=Objects.requireNonNull(originalRoutes);inputs=Objects.requireNonNull(originalInputs);
        collision=Objects.requireNonNull(actualCollision);math=Objects.requireNonNull(actualMath);
        runtime=Objects.requireNonNull(actualRuntime);
        if(routes.originalSequence()!=inputs.originalSequence())throw new IllegalArgumentException("Different original sequence input owner");
    }
    NativeSolarWork16.Frame originalQueryFrame(NativeSolarWork29 work) {
        requireOwner(work);return Objects.requireNonNull(frames.get(work.source.workIndex()),"Original query has not published its frame");
    }
    float[] originalTargetPoint28ad20(NativeSolarWork29 work,NativeSolarWork16.Frame frame,int target) {
        requireOwner(work);
        float[] point=collision.closestOriginal26eb50(target,frame.positionAndScale());
        return point==null?collision.originalEntityPosition50(target):point;
    }
    NativeSolarWork29.Query queryOriginal1726180(NativeSolarWork29 work) {
        requireOwner(work);int sequence=work.source.sequence(),index=work.source.workIndex();
        int selector=sequence==0x80c3115e?3:0;
        var originals=routes.originalCreationFrames(selector,1);
        if(originals.isEmpty())throw new IllegalStateException("Actual10F0060 route produced no frame");
        var base=originals.getFirst();float[] position=base.positionAndScale().clone();
        float[] offset=NativeSolarSpawnTransform.rotate(base.quaternion(),new float[]{0,0,sequence==0x80c3115e?0.5f:0,0});
        for(int lane=0;lane<3;lane++)position[lane]+=offset[lane];
        //10ED660 supplies time first;10EF890 appends bound0 as input1 only for3576A:C8.
        float time=runtime.originalTime446fe0();float queryScale=1.0f;
        if(sequence==0x80c3576a) {
            float[] value=inputs.readOriginalFloat4(0);
            boolean finite=true;for(float lane:value)finite&=Float.isFinite(lane);
            queryScale=finite?value[0]:0.0f; //10EF9BE..EFA21 clears the whole invalid float4.
        } else NativeSolarWork29Curves.sample(sequence,index,0xc8,time,0.0f);
        float originalScale=position[3];position[3]*=queryScale;
        var queryFrame=new NativeSolarWork16.Frame(base.quaternion(),position);frames.put(index,queryFrame);
        runtime.originalTime446fe0(); //The separate108 evaluation makes its own clock query.
        if(work.source.children().isEmpty()) {
            //The original1C8=0/160=0 skips policy/priority/time and only reaches presentation.
            return new NativeSolarWork29.Query(List.of(),0,0,0,false);
        }
        var queryPosition=queryFrame.positionAndScale();
        position[3]=originalScale;
        var filterFrame=new NativeSolarWork16.Frame(base.quaternion(),position);
        List<Integer> candidates=new ArrayList<>();
        if(queryPosition[3]>=Float.intBitsToFloat(0x38d1b717))
            candidates.addAll(collision.queryOriginalSphere(queryPosition,radius(sequence,index)*queryPosition[3],0x00bffcc1,256));
        //145D410 emits distinct IDs, then BCBC10 sorts unsigned DESCENDING before source predicates.
        candidates.sort((a,b)->Integer.compareUnsigned(b,a));
        var predicate=NativeSolarWork29PresentationConditionSources.require(sequence,index);
        for(int at=0;at<candidates.size();) {
            if(NativeSolarWork29PresentationConditions.admits(predicate,candidates.get(at),runtime))at++;
            else { int last=candidates.size()-1;candidates.set(at,candidates.get(last));candidates.remove(last); }
        }
        Ordered ordered=reorderOriginal17b49b0(candidates);
        List<NativeSolarWork29.Candidate> targets=new ArrayList<>(ordered.entities().length);float total=0.0f;int filterCalls=0;
        float[] origin={queryPosition[0],queryPosition[1],queryPosition[2],1.0f};
        for(int at=0;at<ordered.entities().length;at++) {
            int target=ordered.entities()[at];boolean special=at<ordered.specialCount();boolean blocked=true;
            if(special||filterCalls<10) {
                //44110 copies19000 and sets bit18: AF4710 mask59000 differs from the sorting mask.
                boolean alternate=((0x00059000>>>collision.originalType8(target))&1)!=0
                        &&!collision.excludedOriginal1743860(target);
                blocked=NativeSolarWork29SpatialFilter.blocked(sequence,index,filterFrame,target,alternate,0x10000080,math,collision);
                if(!special)filterCalls++;
            }
            float[] point=origin;float weight=0,proximity=0,distance=1.0f;
            if(!blocked) {
                point=originalTargetPoint28ad20(work,queryFrame,target);
                distance=NativeSolarWork29SpatialFilter.length(point[0]-origin[0],point[1]-origin[1],point[2]-origin[2],math);
                float effectiveRadius=radius(sequence,index)*queryPosition[3];
                float negative=0.0f-effectiveRadius,absolute=max(negative,negative*-1.0f);
                float normalized=absolute<=Float.intBitsToFloat(0x38d1b717)?1.0f:distance/effectiveRadius;
                proximity=min(max(1.0f-normalized,0.0f),1.0f);
                weight=NativeSolarWork29Curves.sample(sequence,index,0x98,1.0f-proximity,0.0f).x();total+=weight;
            }
            targets.add(new NativeSolarWork29.Candidate(target,point,origin,weight,distance,proximity,special,blocked));
        }
        int policy=runtime.originalPolicy304();boolean priority=runtime.originalPriority854870();long now=runtime.originalNow181b60();
        return new NativeSolarWork29.Query(targets,total,policy,now,priority);
    }
    private record Ordered(int[] entities,int specialCount) {}
    private Ordered reorderOriginal17b49b0(List<Integer> candidates) {
        int count=Math.min(candidates.size(),64),drop=candidates.size()-count;
        int[] result=new int[count];int front=0,back=count-1,skipped=0;
        for(int target:candidates) {
            boolean special=((0x00019000>>>collision.originalType8(target))&1)!=0
                    &&!collision.excludedOriginal1743860(target);
            if(!special&&skipped<drop) { skipped++;continue; }
            if(front>=count)break;
            result[special?front++:back--]=target;
        }
        return new Ordered(result,front);
    }
    private void requireOwner(NativeSolarWork29 work) {
        if(work.source.sequence()!=routes.originalSequence())throw new IllegalArgumentException("Different original sequence");
    }
    private static float radius(int sequence,int work) {
        return switch(sequence) {
            case 0x80c3576a -> 5.0f;
            case 0x80c359dc -> work==0?3.0f:4.0f;
            case 0x80c357d6 -> 4.0f;
            case 0x80c3115e -> work==21?8.0f:10.0f;
            default -> throw new IllegalArgumentException();
        };
    }
    private static float min(float a,float b) { return a<b?a:b; }
    private static float max(float a,float b) { return a>b?a:b; }
}
