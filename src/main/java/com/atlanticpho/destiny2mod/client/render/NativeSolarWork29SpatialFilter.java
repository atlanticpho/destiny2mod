package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.Objects;

/** Original914C selector3 (286090), including7FEB80's ray extension. Unregistered. */
final class NativeSolarWork29SpatialFilter {
    private static final float TINY=Float.intBitsToFloat(0x322bcc76);
    private static final float RAY_EXTENSION=Float.intBitsToFloat(0x3bb6d86f);
    record Ray(float[] from,float[] to,int mask24,int knownFlags28,int valueFlags28) {
        Ray { from=point(from);to=point(to); }
        int mode20() { return 1; }
    }
    record Hit(boolean hit,int originalEntity,float[] point,float[] normal,float fraction28) {
        Hit { if(point.length!=4||normal.length!=4)throw new IllegalArgumentException(); }
    }
    interface Scene {
        /** Actual278370/26EB50; null denotes its explicit miss/failure, not a made-up center. */
        float[] closestOriginal26eb50(int target,float[] origin);
        float[] originalEntityPosition50(int target);
        /** Actual2812A0: physics2660A0 position when present, otherwise entity50. */
        float[] originalTargetPosition2812a0(int target);
        /** Raw collision query145CC40.7FEB80 extension and correction are implemented here. */
        Hit castOriginal145cc40(Ray request);
    }
    private NativeSolarWork29SpatialFilter() {}

    static boolean blocked(int sequence,int work,NativeSolarWork16.Frame frame,int target,
                           boolean originalAf4710,int mask,NativeSolarFloatMath math,Scene scene) {
        Float radius=radius(sequence,work);
        if(radius==null)throw new IllegalArgumentException("The AD9E Work29 has no914C resource");
        float[] position=frame.positionAndScale(),origin=point(position);
        float[] closest=scene.closestOriginal26eb50(target,origin);
        closest=point(closest==null?scene.originalEntityPosition50(target):closest);
        Hit first=ray(origin,closest,mask,math,scene);
        if(!first.hit()||first.originalEntity()==target)return false;
        if(!originalAf4710)return true;
        float[] difference=subtract(origin,closest);float magnitude=length(difference,math);
        if(!(magnitude>TINY))return true;
        for(int lane=0;lane<4;lane++)difference[lane]/=magnitude;
        //22BBA0 source index vector[5,0,3,3] selects(-y,x,w,w), then masks W.
        float[] tangent={0.0f-difference[1],difference[0],difference[3],0};
        float square=dot(tangent,tangent),negative=0.0f-square;
        if(max(negative,negative*-1.0f)<=TINY)tangent=new float[]{1,0,0,0};
        float[] perpendicular=normalize(cross(difference,tangent),math);
        float[] second=cross(perpendicular,difference);
        float[][] directions={perpendicular,second,negate(second),negate(perpendicular)};
        float distance=position[3]*radius;
        float[] around=origin.clone();
        for(float[] direction:directions) {
            for(int lane=0;lane<3;lane++)around[lane]=origin[lane]+distance*direction[lane];
            Hit radial=ray(origin,around,mask,math,scene);
            Hit toward=ray(radial.hit()?radial.point():around,scene.originalTargetPosition2812a0(target),mask,math,scene);
            if(!toward.hit()||toward.originalEntity()==target)return false;
        }
        return true;
    }
    /** Original caller specifies low27 flags; the upper5 bits are not asserted as zero. */
    static Hit ray(float[] from,float[] to,int mask,NativeSolarFloatMath math,Scene scene) {
        Objects.requireNonNull(math);Objects.requireNonNull(scene);
        float[] origin=point(from),destination=point(to),delta=subtract(destination,origin);
        float magnitude=length(delta,math);
        if(!(magnitude>0.0f))return Objects.requireNonNull(scene.castOriginal145cc40(
                new Ray(origin,destination,mask,0x07ffffff,0x00ffffff)));
        float scale=(RAY_EXTENSION+magnitude)/magnitude;float[] extended=origin.clone();
        for(int lane=0;lane<3;lane++)extended[lane]+=scale*delta[lane];
        Hit raw=Objects.requireNonNull(scene.castOriginal145cc40(new Ray(origin,extended,mask,0x07ffffff,0x00ffffff)));
        float[] actualDelta=subtract(extended,origin);float extendedLength=length(actualDelta,math);
        float span=extendedLength-RAY_EXTENSION,fraction=raw.fraction28();boolean hit=raw.hit();
        if(hit) {
            float toward=-dot(raw.normal(),actualDelta);
            if(toward>0.0f) {
                float adjustment=RAY_EXTENSION/toward;
                if(adjustment-fraction>=0.0f)adjustment=fraction;
                fraction-=adjustment;
            }
        }
        if(span>0.0f) {
            fraction=(extendedLength/span)*fraction;
            if(fraction>1.0f) { hit=false;fraction=1.0f; }
        } else fraction=0.0f;
        float along=(fraction*span)/extendedLength;float[] actualPoint=origin.clone();
        for(int lane=0;lane<4;lane++)actualPoint[lane]+=along*actualDelta[lane];
        return new Hit(hit,raw.originalEntity(),actualPoint,raw.normal(),fraction);
    }
    static Float radius(int sequence,int work) {
        NativeSolarWork29Sources.find(sequence,work);
        return switch(sequence) {
            case 0x80c3576a -> Float.intBitsToFloat(0x3f99999a);
            case 0x80c359dc -> Float.intBitsToFloat(work==0?0x3f3851ec:0x3f75c28f);
            case 0x80c357d6 -> null;
            case 0x80c3115e -> work==21?2.0f:Float.intBitsToFloat(0x4019999a);
            default -> throw new IllegalArgumentException();
        };
    }
    static float length(float[] vector,NativeSolarFloatMath math) {
        return length(vector[0],vector[1],vector[2],math);
    }
    static float length(float x,float y,float z,NativeSolarFloatMath math) {
        float square=(y*y+x*x)+z*z,inverse=inverse(square,math);
        return inverse==Float.POSITIVE_INFINITY?0.0f:inverse*square;
    }
    private static float[] normalize(float[] vector,NativeSolarFloatMath math) {
        float inverse=inverse(dot(vector,vector),math);float[] result=new float[4];
        if(inverse!=Float.POSITIVE_INFINITY)for(int lane=0;lane<4;lane++)result[lane]=inverse*vector[lane];
        return result;
    }
    private static float inverse(float square,NativeSolarFloatMath math) {
        float estimate=math.reciprocalSqrtEstimate(square),half=0.5f*square;
        float correction=(estimate*estimate)*half;
        float result=(0.5f-correction)*estimate+estimate;
        return Float.isNaN(result)?estimate:result;
    }
    private static float[] cross(float[] a,float[] b) {
        return new float[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0],a[3]*b[3]-a[3]*b[3]};
    }
    private static float[] negate(float[] v) { return new float[]{0-v[0],0-v[1],0-v[2],0-v[3]}; }
    private static float[] subtract(float[] a,float[] b) { return new float[]{a[0]-b[0],a[1]-b[1],a[2]-b[2],a[3]-b[3]}; }
    private static float dot(float[] a,float[] b) { return (a[1]*b[1]+a[0]*b[0])+a[2]*b[2]; }
    private static float max(float a,float b) { return a>b?a:b; }
    private static float[] point(float[] p) {
        if(p==null||p.length!=4)throw new IllegalArgumentException("Actual source float4 required");
        return new float[]{p[0],p[1],p[2],1.0f};
    }
}
