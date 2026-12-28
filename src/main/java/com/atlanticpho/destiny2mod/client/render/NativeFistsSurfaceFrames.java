package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.Map;

/** Current1439D80's actual four BE31D0 publications. The collision point and
 * normal are real MC quantities; basis normalization retains9AE9A0/480C50 and
 * the same original matrix/quaternion kernel used by the existing source port.
 * Selector1 is the raw actor frame, not an invented normal-facing pose. */
final class NativeFistsSurfaceFrames {
    private static final float EPSILON=Float.intBitsToFloat(0x38D1B717);
    private static final float AXIS_EPSILON=Float.intBitsToFloat(0x322BCC76);
    private record Basis(float[] forward,float[] side,float[] up) {}
    static Map<Integer,NativeSolarWork33.Pose> create(NativeSolarWork16.Frame actualRaw,
            float[] actualNormal,NativeSolarFloatMath math){
        var raw=NativeSolarSpawnTransform.axes(actualRaw.quaternion());
        var actor=basis(raw.forward(),raw.perpendicular(),math);
        float[] reverse=negative(actor.forward());
        float[] normal=NativeSolarSpawnTransform.normalizedOr(actualNormal,actor.up(),math);
        var surface=basis(normal,reverse,math);
        //1723EAD..F06: reflected source actor-forward, before normalized poses.
        float dot=dot(raw.forward(),actualNormal);float[] reflected=new float[4];
        for(int i=0;i<3;i++)reflected[i]=raw.forward()[i]-(dot*2f)*actualNormal[i];
        var reflection=basis(reflected,actor.up(),math);
        float[] position=actualRaw.positionAndScale();
        return Map.of(
            1,new NativeSolarWork33.Pose(actualRaw.quaternion(),position),
            2,new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalForwardUp(reverse,actor.up(),math),position),
            0,new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalForwardUp(surface.forward(),surface.up(),math),position),
            3,new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalForwardUp(reflection.forward(),reflection.up(),math),position));
    }
    /** Same operation grouping/fallback axes as the admitted source basis
     * kernel, before matrixToQuaternion. No quaternion round trip is inserted. */
    private static Basis basis(float[] first,float[] perpendicular,NativeSolarFloatMath math){
        float[] forward=NativeSolarSpawnTransform.normalizedOr(first,new float[]{1,0,0,0},math);
        float[] up=NativeSolarSpawnTransform.normalizedOr(perpendicular,new float[]{0,0,1,0},math);
        float value=dot(forward,up);float absolute=max(value,value*-1f);
        float alignment=1f-absolute;alignment=max(alignment,alignment*-1f);
        float xy=(forward[1]*forward[1]+forward[0]*forward[0])+0f;
        float negative=0f-xy;
        if(alignment<=EPSILON)up=max(negative,negative*-1f)<=AXIS_EPSILON?new float[]{1,0,0,0}:new float[]{0,0,1,0};
        float[] side=normalized(cross(up,forward),math);up=normalized(cross(forward,side),math);
        return new Basis(forward,side,up);
    }
    private static float[] normalized(float[] vector,NativeSolarFloatMath math){
        float squared=dot(vector,vector);float estimate=math.reciprocalSqrtEstimate(squared),half=squared*.5f;
        float product=estimate*estimate;product*=half;
        float refined=(.5f-product)*estimate+estimate;if(Float.isNaN(refined))refined=estimate;
        float[] result=new float[4];for(int i=0;i<4;i++)result[i]=refined==Float.POSITIVE_INFINITY?0f:vector[i]*refined;return result;
    }
    private static float dot(float[] a,float[] b){return(a[1]*b[1]+a[0]*b[0])+a[2]*b[2];}
    private static float max(float a,float b){return a>b?a:b;}
    private static float[] negative(float[] a){return new float[]{0f-a[0],0f-a[1],0f-a[2],0f-a[3]};}
    private static float[] cross(float[] a,float[] b){return new float[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0],0};}
    private NativeFistsSurfaceFrames(){}
}
