package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Consumed group inputs from775200/770E80 and390180. MC supplies its actual
 * gravity and attachment motion; source matrices use10D33E0 and the original
 * quaternion/scale arithmetic, rather than a general matrix inverse. */
final class NativeSolarMcParticleScopes {
    private NativeSolarMcParticleScopes() {}

    /** One frame, one group. The rigid block and the 8:0 provider share
     * the same pose evaluation. Motion inputs are independent of substep dt. */
    record GroupInputs(NativeSolarWork33.Pose pose,Map<String,float[]> render,Map<String,float[]> motion) {}
    static GroupInputs groupInputs(NativeSolarMcParticleRecords.Updated actual,int groupIndex,
            NativeSolarWork33.Pose gpuReference,Map<String,float[]> common,float mcGravitySourceUnits){
        var matrix=matrix(gpuReference);
        var render=NativeRenderBindings.overlay(common,Map.of("8:0:mat4",matrix));
        var group=actual.groups().get(groupIndex);
        if(!actual.gpuBirth()||group.records.isEmpty())return new GroupInputs(gpuReference,render,null);
        if(!Float.isFinite(mcGravitySourceUnits))throw new IllegalArgumentException("Actual world gravity required");
        Map<String,float[]> values=new HashMap<>();
        float[] inverseQuaternion=gpuReference.rotation();
        //7753DC..7753FC negates only W by subtraction under302F8B0.
        //This is rotation-equivalent to conjugation, but retains source signs.
        inverseQuaternion[3]=0.0f-inverseQuaternion[3];
        float[] position=gpuReference.positionScale();
        float reciprocalScale=1.0f/position[3];
        float[] translated=NativeSolarSpawnTransform.rotate(inverseQuaternion,new float[]{position[0],position[1],position[2],0});
        for(int lane=0;lane<3;lane++)translated[lane]*=0.0f-reciprocalScale;
        translated[3]=reciprocalScale;
        values.put("27:1:mat4",matrix(new NativeSolarWork33.Pose(inverseQuaternion,translated)));
        //775504..775575 rotates owner280 without dividing by reference scale.
        //MC's corresponding provider is measured motion of this attachment.
        values.put("27:16:vec4",NativeSolarSpawnTransform.rotate(inverseQuaternion,group.mcMotion));
        //775589..775614 writes gravity for old-record kind1. The MC scope is
        //fresh per submission: initialize that same actual world-gravity input
        //for kind0 as well, whose later update material still binds the slot.
        //The source birth/update selector remains unchanged.
        values.put("27:15:vec4",NativeSolarSpawnTransform.rotate(inverseQuaternion,new float[]{0,0,-1,0}));
        float[] gravity=values.get("27:15:vec4");
        for(int lane=0;lane<3;lane++)gravity[lane]*=mcGravitySourceUnits;
        scalar(values,80,group.records.size());
        scalar(values,81,group.newBirths);
        scalar(values,83,groupIndex);
        scalar(values,84,actual.collected().locations().renderCount());
        scalar(values,85,actual.active()?1f:0f);
        return new GroupInputs(gpuReference,render,NativeRenderBindings.overlay(render,values));
    }

    static Map<String,float[]> dispatchInputs(NativeSolarMcParticleRecords.Updated actual,int groupIndex,
            GroupInputs groupInputs,float deltaSeconds,int recordKind,float base,float seed){
        var group=actual.groups().get(groupIndex);
        Map<String,float[]> values=new HashMap<>();
        scalar(values,78,deltaSeconds);
        scalar(values,79,base);
        scalar(values,82,seed);
        scalar(values,86,recordKind==0?1f:0f);
        if(recordKind==0) {
            //770E80 copies these fields unconditionally, including a cold
            //history whose current stored rows may be all zero. Do not omit
            //rows based on previousPoses.size() or manufacture identity poses.
            ByteBuffer history=group.sourceHistory;
            values.put("27:9:vec4",row(history,0x20));
            values.put("27:10:vec4",row(history,0x30));
            values.put("27:11:vec4",row(history,0x50));
            values.put("27:12:vec4",row(history,0x70));
            scalar(values,87,Byte.toUnsignedInt(history.get(0xC9))-1);
        }
        return NativeRenderBindings.overlay(groupInputs.motion(),values);
    }

    /**390180 writes the first four Rigid8 rows. The remaining rows are
     * transport storage, filled by the original geometry/provider consumer;
     * in particular source model scale/translation/UV and row7.w are not
     * inferred from this pose. */
    static float[] rigid(NativeSolarWork33.Pose reference) {
        return rigid(matrix(reference));
    }
    static float[] rigid(float[] matrix){
        return java.util.Arrays.copyOf(matrix,32);
    }

    private static float[] matrix(NativeSolarWork33.Pose pose) {
        float[][] axes=NativeSolarRouteMath.axes(pose.rotation());
        float[] position=pose.positionScale(),matrix=new float[16];
        for(int row=0;row<3;row++)for(int lane=0;lane<4;lane++)matrix[row*4+lane]=axes[row][lane]*position[3];
        System.arraycopy(position,0,matrix,12,3);matrix[15]=1.0f;return matrix;
    }
    private static float[] row(ByteBuffer source,int offset) {
        return new float[]{source.getFloat(offset),source.getFloat(offset+4),source.getFloat(offset+8),source.getFloat(offset+12)};
    }
    private static void scalar(Map<String,float[]> values,int index,float value) {
        values.put("27:"+index+":float",new float[]{value,value,value,value});
    }
}
