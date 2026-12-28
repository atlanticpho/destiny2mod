package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;

/** Source385FD0 and18F81B0. Mode 5 distributes quads along velocity,
 * mode 6 samples a strip between two locations. One head lives across frames. */
final class NativeSolarParticleEndpointGeometry {
    static boolean selected(NativeSolarMcParticleScene.Collected frame){int mode=frame.locations().source().geometry();return mode==5||mode==6;}
    static int span(NativeSolarMcParticleScene.Collected frame,NativeSolarParticleCpu.State emitter,NativeSolarOriginalMath math){
        var layout=frame.locations().source();
        if(layout.geometry()==5){
            // 386188..245 counts samples using the static emission bound.
            float bound=frame.cpuSource().sourceView().getFloat(0x124);
            return Math.clamp((int)Math.ceil(bound*emitter.originalUncheckedScalar(34)),1,96);
        }
        var a=location(frame,emitter,layout.endpointA()).positionScale();
        var b=location(frame,emitter,layout.endpointB()).positionScale();
        float distance=length(new float[]{b[0]-a[0],b[1]-a[1],b[2]-a[2]},math);
        float rate=emitter.originalUncheckedScalar(34);
        // 3860EE..11A: ceilf(length * descriptor34), epsilon, clamp2..500.
        return Math.min(500,Math.max(2,(int)((float)Math.ceil(distance*rate)+Float.intBitsToFloat(0x3A83126F))));
    }
    static List<NativeSolarMcParticleRecords.Record> resize(List<NativeSolarMcParticleRecords.Record> previous,int oldSpan,int nextSpan,int rows0,int rows1){
        if(previous.size()%oldSpan!=0)throw new IllegalStateException("Original endpoint record blocks differ");
        var result=new ArrayList<NativeSolarMcParticleRecords.Record>(previous.size()/oldSpan*nextSpan);
        for(int index=0;index<previous.size();index+=oldSpan){
            var head=previous.get(index);result.add(head);
            for(int sample=1;sample<nextSpan;sample++)result.add(copy(head,rows0,rows1));
        }return result;
    }
    static NativeSolarMcParticleRecords.Record copy(NativeSolarMcParticleRecords.Record first,int rows0,int rows1){
        var state=first.state.allocateMcRecord(first.state.originalSeed());
        state.copyOriginalRecordFrom(first.state,rows0,rows1);return new NativeSolarMcParticleRecords.Record(state);
    }
    static void expand(NativeSolarMcParticleRecords.Updated actual,int groupIndex,NativeSolarOriginalMath math){
        var frame=actual.collected();var raw=frame.cpuSource().sourceView();var group=actual.groups().get(groupIndex);
        int span=group.geometrySpan,rows0=Byte.toUnsignedInt(raw.get(0x14B)),rows1=Byte.toUnsignedInt(raw.get(0x14C));
        float[] position=new float[3],delta=new float[3];
        for(int base=0;base<group.records.size();base+=span){
            var first=group.records.get(base).state;
            if(frame.locations().source().geometry()==5){
                // 18F884B..8A0C executes the head first, then copies its two
                // arenas and replaces position and normalized span per sample.
                float[] start=first.originalUncheckedDescriptor(6,3),v=first.originalUncheckedDescriptor(7,3);
                first.supplyOriginalDescriptor(35,0f);
                NativeSolarParticleCpu.stage(first,5,frame.cpuInputs());
                float distance=first.originalUncheckedScalar(33);
                float square=(v[1]*v[1]+v[0]*v[0])+v[2]*v[2],estimate=math.reciprocalSqrtEstimate(square);
                float inverse=(.5f-(estimate*estimate)*(.5f*square))*estimate+estimate;
                if(Float.isNaN(inverse))inverse=estimate;
                if(inverse==Float.POSITIVE_INFINITY)inverse=0;
                for(int i=0;i<3;i++)v[i]*=inverse;

                for(int sample=1;sample<span;sample++){
                    var state=group.records.get(base+sample).state;
                    state.importMcEmitter(first);
                    state.copyOriginalRecordFrom(first,rows0,rows1);
                    float along=sample*distance/(span-1);
                    for(int i=0;i<3;i++)position[i]=start[i]+v[i]*along;
                    state.originalDescriptorComponents(6,position,3);
                    state.supplyOriginalDescriptor(35,along/distance);
                    NativeSolarParticleCpu.stage(state,5,frame.cpuInputs());
                }
                continue;
            }
            var reference=NativeSolarMcParticleRecords.actualTransform(actual,groupIndex,Byte.toUnsignedInt(raw.get(0x41)));
            float[] a=relative(reference,NativeSolarMcParticleRecords.actualTransform(actual,groupIndex,Byte.toUnsignedInt(raw.get(0x42))));
            float[] b=relative(reference,NativeSolarMcParticleRecords.actualTransform(actual,groupIndex,Byte.toUnsignedInt(raw.get(0x43))));
            for(int i=0;i<3;i++)delta[i]=b[i]-a[i];
            float distance=length(delta,math);
            float rate=first.originalUncheckedScalar(34);
            float step=Math.max(rate==0?0:1/rate,distance/(span-1));
            float traversed=0;

            for(int i=0;i<3;i++)delta[i]=distance==0?0:delta[i]/distance;
            for(int sample=0;sample<span;sample++){
                var state=group.records.get(base+sample).state;
                if(sample>0){state.importMcEmitter(first);state.copyOriginalRecordFrom(first,rows0,rows1);}
                float along=sample==span-1?distance:traversed;
                float fraction=sample==span-1?1:distance==0?0:along/distance;
                if(sample==span-1)state.originalDescriptorComponents(6,b,3);
                else{
                    for(int i=0;i<3;i++)position[i]=a[i]+delta[i]*along;
                    state.originalDescriptorComponents(6,position,3);
                }
                state.originalDescriptorScalar(29,along);
                state.supplyOriginalDescriptor(35,fraction);NativeSolarParticleCpu.stage(state,5,frame.cpuInputs());traversed+=step;
            }
            // The source first record is persistent, including stage5 output.
        }
    }
    private static NativeSolarWork33.Pose location(NativeSolarMcParticleScene.Collected frame,NativeSolarParticleCpu.State emitter,int slot){
        if(slot<frame.locations().inputLocations().size()&&!frame.locations().inputLocations().get(slot).isEmpty())
            return frame.locations().inputLocations().get(slot).getFirst();
        return NativeSolarMcParticleRecords.requireTransform(emitter,slot);
    }
    private static float[] relative(NativeSolarWork33.Pose reference,NativeSolarWork33.Pose point){
        float[] position6=new float[3];
        NativeSolarParticleBirthTransformMath.transform(reference,point,position6,null,0,0,0,0);
        return position6;
    }
    private static float length(float[] v,NativeSolarOriginalMath math){
        float square=(v[1]*v[1]+v[0]*v[0])+v[2]*v[2],estimate=math.reciprocalSqrtEstimate(square);
        float inverse=(.5f-(estimate*estimate)*(.5f*square))*estimate+estimate;
        if(Float.isNaN(inverse))inverse=estimate;return inverse==Float.POSITIVE_INFINITY?0:inverse*square;
    }
    private NativeSolarParticleEndpointGeometry(){}
}
