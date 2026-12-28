package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFeedbackClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarWork29Curves;
import java.util.Arrays;
import java.util.Objects;

/** Actual1727134 recipient loop,1810810 parameters and172C960 dispatch. Unregistered. */
final class NativeSolarWork29Presentation {
    record PlayerRecord(int originalOccupiedIndex,int owner938) {}
    record Parameters(int resourceTag,float[] original4Through34,boolean original38) {
        Parameters {
            if(original4Through34.length!=13)throw new IllegalArgumentException();
        }
        float scalarAt(int offset) {
            if(offset<4||offset>0x34||(offset&3)!=0)throw new IllegalArgumentException();
            return original4Through34[offset/4-1];
        }
    }
    record Request(int receiverContext60,int originalSecondActor,Parameters parameters,long actual847700Context,
                   float[] originalDirection,float[] originalOrigin,boolean originalFlag30,
                   boolean source4ca,int actualOwner24,int workIndex) {
    }
    interface Scene extends NativeSolarWork29PresentationConditions.Queries {
        /** Same frame already computed by this original1726180 invocation, before178 scaling. */
        NativeSolarWork16.Frame originalQueryFrame(NativeSolarWork29 work);
        /** Actual13FCD70 occupied-index iteration order, not Minecraft entity iteration. */
        Iterable<PlayerRecord> originalPlayerRecords13fcd70();
        int originalFallbackOwner583820(PlayerRecord player);
        int originalOwnerEntity2c(int componentOwner);
        /** Actual sphere145E020 selection (collision closest point, or its source fallback). */
        float[] originalTargetPoint28ad20(NativeSolarWork29 work,NativeSolarWork16.Frame scaledFrame,int recipient);
        /** Actual6F2BB0 query miss or its component+60==-1 both return-1. */
        int originalReceiverContext60(int recipient);
        float[] originalReceiverPositionA36b50(int receiverContext60);
        long originalNow181b60();
        long actual847700Context(NativeSolarWork29 work);
        int actualOwnerActor24(NativeSolarWork29 work);
        void enqueueOriginalE88e70(Request request);
    }
    private NativeSolarWork29Presentation() {}
    static void finish(NativeSolarWork29 work,NativeSolarFloatMath math,Scene scene) {
        int sequence=work.source.sequence(),index=work.source.workIndex();
        var condition=NativeSolarWork29PresentationConditionSources.require(sequence,index);
        var base=Objects.requireNonNull(scene.originalQueryFrame(work));
        float[] position=base.positionAndScale().clone();position[3]*=3.0f; // all six source178=3
        var frame=new NativeSolarWork16.Frame(base.quaternion(),position);
        float radius=sourceRadius(sequence,index)*position[3];
        float[] origin={position[0],position[1],position[2],1.0f};
        int previous=-1;
        for(PlayerRecord player:scene.originalPlayerRecords13fcd70()) {
            if(player.originalOccupiedIndex()<=previous)throw new IllegalArgumentException("Original player occupied-index order required");
            previous=player.originalOccupiedIndex();
            int owner=player.owner938();if(owner==-1)owner=scene.originalFallbackOwner583820(player);
            if(owner==-1)continue;
            int recipient=scene.originalOwnerEntity2c(owner);
            if(!NativeSolarWork29PresentationConditions.admits(condition,recipient,scene))continue;
            float[] point=scene.originalTargetPoint28ad20(work,frame,recipient);
            if(point.length!=4)throw new IllegalArgumentException("Original target float4 required");
            float distance=NativeSolarWork29SpatialFilter.length(point[0]-position[0],point[1]-position[1],point[2]-position[2],math);
            float normalized=Math.abs(radius)<=Float.intBitsToFloat(0x38D1B717)?1.0f:distance/radius;
            float proximity=clamp(1.0f-normalized);
            if(!(proximity>0.0f))continue;
            float weight=NativeSolarWork29Curves.sample(sequence,index,0x180,1.0f-proximity,0.0f).x();
            // 172C960 first queries the actual recipient component and its context60.
            int receiver=scene.originalReceiverContext60(recipient);if(receiver==-1)continue;
            float[] actualPosition=scene.originalReceiverPositionA36b50(receiver);
            if(actualPosition.length!=4)throw new IllegalArgumentException();
            Parameters parameters=parameters(sequence,index,NativeSolarFeedbackClock.sourceSeconds(scene.originalNow181b60()),proximity,weight);
            float[] direction=new float[4];
            for(int lane=0;lane<4;lane++)direction[lane]=actualPosition[lane]-origin[lane];
            float magnitude=NativeSolarWork29SpatialFilter.length(direction[0],direction[1],direction[2],math);
            if(Math.abs(magnitude)<=Float.intBitsToFloat(0x38D1B717)){direction[0]=direction[1]=direction[3]=0;direction[2]=1;}
            else for(int lane=0;lane<4;lane++)direction[lane]/=magnitude; //10438F0 divides by refined length
            scene.enqueueOriginalE88e70(new Request(receiver,-1,parameters,scene.actual847700Context(work),
                    direction,origin,false,true,scene.actualOwnerActor24(work),index));
        }
        // The independent17276B6 publication reaches16555D0, whose first7FEC0 call
        // is the immutable xor al,al;ret leaf in build245048. It produces no publication.
    }
    static Parameters parameters(int sequence,int work,float absoluteTime,float proximity,float weight) {
        int resource=switch(sequence) {
            case 0x80C3576A,0x80C3115E -> 0x80C3A64A;
            case 0x80C359DC -> 0x80C3BAE4;
            case 0x80C357D6 -> 0x80C3C553;
            default -> throw new IllegalArgumentException("Unowned feedback definition");
        };
        NativeSolarWork29Sources.find(sequence,work);
        float[] fields=new float[13];Arrays.fill(fields,1.0f);float radial=1.0f-proximity;
        int[] curve={0x70,0xB0,0xF0,0x130,0x170,0x1B0,0x270,0x2B0,0x1F0,0x230};
        int[] target={8,0xC,0x10,0x14,0x18,0x1C,0x30,0x34,0x20,0x24};
        for(int i=0;i<curve.length;i++)fields[target[i]/4-1]=clamp(NativeSolarWork29Curves.sample(sequence,work,0x1D8+curve[i],absoluteTime,radial).x());
        // 172C960 stack50 parameters:54,5C,6C andrbp-75(=rsp84).
        for(int offset:new int[]{4,0xC,0x1C,0x34})fields[offset/4-1]*=weight;
        return new Parameters(resource,fields,false);
    }
    private static float sourceRadius(int sequence,int index) {
        return switch(sequence) {
            case 0x80C3576A -> 5.0f;
            case 0x80C359DC -> index==0?3.0f:4.0f;
            case 0x80C357D6 -> 4.0f;
            case 0x80C3115E -> index==21?8.0f:10.0f;
            default -> throw new IllegalArgumentException();
        };
    }
    private static float clamp(float value) {
        value=value>=0.0f?value:0.0f;return value-1.0f<0.0f?value:1.0f;
    }
}
