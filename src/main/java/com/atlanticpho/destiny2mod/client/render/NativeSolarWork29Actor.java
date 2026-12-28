package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Original172C0C0 actor branch, shared by typed3F31 and3F32. Unregistered. */
final class NativeSolarWork29Actor {
    enum Expression { BOUND, TEN_TIMES_BOUND_PLUS_TEN }
    record CreationInput(int key,int ownerInputIndex,int originalRowOffset,Expression expression) {
        CreationInput { Objects.requireNonNull(expression); }
    }
    record Inputs(List<CreationInput> creation150,int directionKey170,int scalarKey174) {
        Inputs { creation150=List.copyOf(creation150); }
    }
    record Source(int sequence,int workIndex,int childOffset,int childSchema,
                  NativeSolarWork16.Reference reference,Inputs inputs,
                  List<CreationInput> nestedCreation50) {
        Source {
            if(childSchema!=0x80803F31&&childSchema!=0x80803F32)throw new IllegalArgumentException();
            Objects.requireNonNull(reference);Objects.requireNonNull(inputs);
            nestedCreation50=List.copyOf(nestedCreation50);
        }
    }
    record Contact(int selectedTarget,int ownerActor24,float[] sourceOrigin,float[] sourceImpact,float scalar) {
        Contact { sourceOrigin=sourceOrigin.clone();sourceImpact=sourceImpact.clone(); }
    }
    interface Scene extends NativeSolarWork16.Scene {
        /** Actual79C5E0 and original per-actor bitfield read at172C237. */
        boolean actor79c5e0(int actualTarget);
        boolean originalCreationAuthorityBit(int actualTarget);
        NativeSolarNamedGraph.Vec4 actualBoundInput(int sequence,int boundIndex);
        /** DBB40-createdcomponentowner, then10EF4D0/10EDAA0 kind1B in original order. */
        List<NativeSolarOwnedWorkCallbacks.State27> originalCreatedWork27(int createdComponentOwner);
    }
    private NativeSolarWork29Actor() {}

    /** Called only after the actual3F31 selector or3F32 no-selector branch has admitted the child. */
    static int create(Source source,Contact actual,NativeSolarWorkClock.SharedRandom random,
                      NativeSolarFloatMath math,Scene scene) {
        Objects.requireNonNull(source);Objects.requireNonNull(actual);Objects.requireNonNull(scene);
        var reference=source.reference();
        if(reference.directTag()==-1&&((reference.flags()&255)!=0||reference.hash64()==0L))return -1;
        float[] p=scene.selectedActorFrame(actual.selectedTarget()).positionAndScale();
        float[] delta={p[0]-actual.sourceOrigin()[0],p[1]-actual.sourceOrigin()[1],
                p[2]-actual.sourceOrigin()[2],1.0f-actual.sourceOrigin()[3]};
        float[] direction=NativeSolarSpawnTransform.normalizedOr(delta,new float[]{0,0,1,0},math);
        var prepared=scene.prepare(source.reference(),random);
        if(prepared==null)return -1;
        boolean authorityBit=scene.originalCreationAuthorityBit(actual.selectedTarget());
        boolean hasAuthorityRecord=scene.actor79c5e0(actual.selectedTarget());
        if(scene.rejectsInactive79bd20(prepared)&&(!hasAuthorityRecord||!authorityBit))return -1;
        prepared.relationActor20(actual.selectedTarget());
        prepared.ownership(actual.ownerActor24()); //CD25F0 receives sequenceowner+24 here.
        var creation=prepared.creation95b99();
        if(creation!=null&&append(creation,source.sequence(),source.inputs().creation150(),scene)) {
            //164A340 has a separate32-row capacity check for each append, including empty-name keys.
            creation.appendAtCreationRequest(List.of(new NativeSolarNamedGraph.ExpressionRow(
                    source.inputs().directionKey170(),()->raw(direction))));
            creation.appendAtCreationRequest(List.of(new NativeSolarNamedGraph.ExpressionRow(
                    source.inputs().scalarKey174(),()->NativeSolarNamedGraph.Vec4.broadcastBits(
                    Float.floatToRawIntBits(actual.scalar())))));
        }
        if(creation!=null&&!source.nestedCreation50().isEmpty())
            append(creation,source.sequence(),source.nestedCreation50(),scene);
        int created=NativeSolarRelatedActorFactory.create(scene,prepared,actual.selectedTarget());
        if(created==-1)return -1;
        for(var work:scene.originalCreatedWork27(created)) {
            //172C420 samples the actual target frame anew for each original Work27 instance.
            var frame=scene.selectedActorFrame(actual.selectedTarget());
            if(!Float.isFinite(1.0f/frame.positionAndScale()[3]))continue;
            float[] local=localImpact(frame,actual.sourceImpact());
            work.storeOriginal172C532(raw(local));
        }
        return created;
    }

    private static boolean append(NativeSolarNamedGraph.CreationContext creation,int sequence,
                                  List<CreationInput> inputs,Scene scene) {
        List<NativeSolarNamedGraph.ExpressionRow> rows=new ArrayList<>();
        for(var row:inputs)rows.add(new NativeSolarNamedGraph.ExpressionRow(row.key(),
                ()->evaluate(row,scene.actualBoundInput(sequence,row.ownerInputIndex()))));
        return creation.appendAtCreationRequest(rows);
    }
    /** Original CPU expression15 is separate MULPS then ADDPS, never fused. */
    private static NativeSolarNamedGraph.Vec4 evaluate(CreationInput row,NativeSolarNamedGraph.Vec4 value) {
        if(row.expression()==Expression.BOUND)return value;
        int[] bits={value.xBits(),value.yBits(),value.zBits(),value.wBits()};
        for(int i=0;i<4;i++) {
            float product=10.0f*Float.intBitsToFloat(bits[i]);
            bits[i]=Float.floatToRawIntBits(product+10.0f);
        }
        return new NativeSolarNamedGraph.Vec4(bits[0],bits[1],bits[2],bits[3]);
    }
    /**172C458..172C5DA, retaining division/multiply before the second quaternion rotation. */
    static float[] localImpact(NativeSolarWork16.Frame actualTarget,float[] impact) {
        float[] q=actualTarget.quaternion().clone(),p=actualTarget.positionAndScale();
        q[3]=0.0f-q[3];
        float inverse=1.0f/p[3],negativeInverse=0.0f-inverse;
        float[] translation=NativeSolarSpawnTransform.rotate(q,new float[]{p[0],p[1],p[2],0});
        for(int i=0;i<3;i++)translation[i]*=negativeInverse;
        float[] scaled={impact[0]*inverse,impact[1]*inverse,impact[2]*inverse,0};
        float[] result=NativeSolarSpawnTransform.rotate(q,scaled);
        for(int i=0;i<3;i++)result[i]+=translation[i];
        result[3]=1.0f;return result;
    }
    private static NativeSolarNamedGraph.Vec4 raw(float[] value) {
        return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),
                Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3]));
    }
}
