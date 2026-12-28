package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Owned776F70 birth-pose sampling. MC stores the actual previous emitter
 * poses; this helper retains the original interpolation and source48 tangent
 * control. No clock, history update, allocation or random value is fabricated. */
final class NativeSolarParticleBirthHistory {
    /** Native group+C9 is independent of the birth count. Native history+0,
     * +20 and+40 are newest first; only min(C9,3) old poses are read. */
    record History(int sourceCountC9,List<NativeSolarWork33.Pose> newestFirst) {
        History {
            newestFirst=List.copyOf(newestFirst);
            if(sourceCountC9<0||sourceCountC9>255||newestFirst.size()<Math.min(sourceCountC9,3))
                throw new IllegalArgumentException("Actual source emitter-pose history required");
        }
    }
    private record Normal(float[] xyz,float length) {}
    private NativeSolarParticleBirthHistory() {}

    static NativeSolarWork33.Pose sample(int flags44,int groupIndex,int originalGroupCount,History history,
            NativeSolarWork33.Pose current,int birthIndex,int birthCount,float descriptor48,
            NativeSolarOriginalMath math) {
        Objects.requireNonNull(current);Objects.requireNonNull(math);
        if(groupIndex<0||originalGroupCount<0)throw new IllegalArgumentException("Actual source transform group required");
        //776F8F..FD4 copies current before this admission, with no history read.
        if(groupIndex>=originalGroupCount||(flags44&0x600)==0)return current;
        Objects.requireNonNull(history);
        if(birthIndex<0||birthCount<=birthIndex)throw new IllegalArgumentException("Actual original birth interval required");
        float t=(float)(birthIndex+1)/(float)birthCount; //776FE4..777002, not an MC frame fraction.
        if(history.sourceCountC9()==0)return current;
        var first=history.newestFirst().get(0);
        if(history.sourceCountC9()<2||(flags44&0x400)==0)return linear(first,current,t,math);

        float[] from=first.positionScale(),to=current.positionScale();
        float[] older=history.newestFirst().get(1).positionScale();
        float[] delta=sub3(to,from),previousDelta=sub3(from,older);
        //777100..286 reflects the previous direction about the new segment,
        //retains the new segment's length, then averages the two directions.
        float[] reflected=reflectedWithAxisLength(delta,previousDelta,math);
        float[] end=new float[3],start=previousDelta.clone();
        for(int i=0;i<3;i++){float value=reflected[i]+to[i];value-=from[i];end[i]=value*0.5f;}
        if(history.sourceCountC9()>=3) {
            float[] oldest=history.newestFirst().get(2).positionScale();
            float[] previousPrevious=sub3(older,oldest);
            reflected=reflectedWithAxisLength(previousDelta,previousPrevious,math);
            for(int i=0;i<3;i++){float value=reflected[i]+from[i];value-=older[i];start[i]=value*0.5f;}
        }
        //777403..49C: source48 interpolates both tangents from their segment
        //deltas. It is read unchecked, and is neither clamped nor guessed.
        for(int i=0;i<3;i++) {
            start[i]=(start[i]-previousDelta[i])*descriptor48+previousDelta[i];
            end[i]=(end[i]-delta[i])*descriptor48+delta[i];
        }
        float[] position=hermite(from,to,start,end,t);
        position[3]=1.0f; //777543..58A uses the proven302F8B0 W mask and immutablefloat4(1).
        return new NativeSolarWork33.Pose(nlerp(first.rotation(),current.rotation(),t,math),position);
    }

    /**59EF10: translation and scale use the same unbounded fraction. */
    private static NativeSolarWork33.Pose linear(NativeSolarWork33.Pose from,NativeSolarWork33.Pose to,
                                               float t,NativeSolarOriginalMath math) {
        float[] a=from.positionScale(),b=to.positionScale(),position=new float[4];
        for(int i=0;i<4;i++)position[i]=(b[i]-a[i])*t+a[i];
        return new NativeSolarWork33.Pose(nlerp(from.rotation(),to.rotation(),t,math),position);
    }
    /**22B3A0 Hermite basis, retaining all source multiply/add groupings. */
    private static float[] hermite(float[] from,float[] to,float[] start,float[] end,float t) {
        float square=t*t,cube=square*t,threeSquare=3.0f*square;
        float targetWeight=-2.0f*cube+threeSquare;
        float fromWeight=2.0f*cube-threeSquare;fromWeight+=1.0f;
        float endWeight=cube-square;
        float startWeight=cube-2.0f*square;startWeight+=t;
        float[] result=new float[4];
        for(int i=0;i<3;i++) {
            float value=fromWeight*from[i]+targetWeight*to[i];
            value+=startWeight*start[i];value+=endWeight*end[i];result[i]=value;
        }
        return result;
    }
    private static float[] reflectedWithAxisLength(float[] axis,float[] incoming,NativeSolarOriginalMath math) {
        Normal direction=normal(axis,math);
        float twice=(direction.xyz()[1]*incoming[1]+direction.xyz()[0]*incoming[0]);
        twice+=direction.xyz()[2]*incoming[2];twice*=2.0f;
        float[] reflected=new float[3];for(int i=0;i<3;i++)reflected[i]=twice*direction.xyz()[i]-incoming[i];
        Normal reflectedDirection=normal(reflected,math);
        for(int i=0;i<3;i++)reflected[i]=reflectedDirection.xyz()[i]*direction.length();
        return reflected;
    }
    private static Normal normal(float[] value,NativeSolarOriginalMath math) {
        float square=value[1]*value[1]+value[0]*value[0];square+=value[2]*value[2];
        float inverse=inverseLength(square,math);float[] result=new float[3];
        if(inverse==Float.POSITIVE_INFINITY)return new Normal(result,0.0f);
        for(int i=0;i<3;i++)result[i]=value[i]*inverse;
        return new Normal(result,square*inverse);
    }
    /**The source four-lane reduction has a lane-dependent addition order.
     * Keep it as the original two shuffles rather than replacing it with an
     * arbitrary scalar quaternion dot/normalization or a library slerp. */
    private static float[] nlerp(float[] a,float[] b,float t,NativeSolarOriginalMath math) {
        float[] dot=dot4Lanes(a,b),mixed=new float[4];
        for(int i=0;i<4;i++) {
            float selected=dot[i]<0.0f?0.0f-b[i]:b[i];
            mixed[i]=(selected-a[i])*t+a[i];
        }
        float[] square=dot4Lanes(mixed,mixed),result=new float[4];
        for(int i=0;i<4;i++) {
            float inverse=inverseLength(square[i],math);
            result[i]=inverse==Float.POSITIVE_INFINITY?0.0f:mixed[i]*inverse;
        }
        return result;
    }
    private static float[] dot4Lanes(float[] a,float[] b) {
        float p0=a[0]*b[0],p1=a[1]*b[1],p2=a[2]*b[2],p3=a[3]*b[3];
        float x=p2+p0,y=p3+p1,z=p0+p2,w=p1+p3;
        return new float[]{w+x,x+y,y+z,z+w};
    }
    private static float inverseLength(float square,NativeSolarOriginalMath math) {
        float estimate=math.reciprocalSqrtEstimate(square),half=0.5f*square;
        float product=estimate*estimate;product*=half;
        float refined=(0.5f-product)*estimate+estimate;
        return Float.isNaN(refined)?estimate:refined;
    }
    private static float[] sub3(float[] a,float[] b){return new float[]{a[0]-b[0],a[1]-b[1],a[2]-b[2]};}
}
