package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;

/** Work16 transform arithmetic translated from142E830,459350,22F4C0,
 * 10438F0 and22DFA0. Source only, unregistered; no engine code is executed. */
final class NativeSolarSpawnTransform {
    private static final float EPSILON = Float.intBitsToFloat(0x38D1B717);
    // CRT39680 loads the original 21DE320 literal (one ULP below Java 1e-8f).
    private static final float AXIS_EPSILON = Float.intBitsToFloat(0x322BCC76);
    record Axes(float[] forward, float[] perpendicular) {}
    private NativeSolarSpawnTransform() {}

    /**142E88C..E90C, retaining the original sum and multiply grouping. */
    static float[] rotate(float[] q, float[] v) {
        float[] result=new float[4];
        rotateInto(q,v[0],v[1],v[2],result,0);
        return result;
    }

    static void rotateInto(float[] q,float x,float y,float z,float[] result,int at) {
        float dot=(q[1]*y+q[0]*x)+q[2]*z;
        float factor=q[3]*q[3]-0.5f;
        float rx=dot*q[0]+factor*x+(q[1]*z-q[2]*y)*q[3];
        float ry=dot*q[1]+factor*y+(q[2]*x-q[0]*z)*q[3];
        float rz=dot*q[2]+factor*z+(q[0]*y-q[1]*x)*q[3];
        result[at]=rx+rx; result[at+1]=ry+ry; result[at+2]=rz+rz; result[at+3]=0;
    }

    /**142E925..E9D6. Local quaternion is identity in all30 frozen works, but
     * the original vector multiply/add/XOR ordering is retained. */
    static float[] compose(float[] frame, float[] local, NativeSolarFloatMath math) {
        float[] first=composeUnnormalized(frame,local);
        float x=first[0]*first[0],y=first[1]*first[1],z=first[2]*first[2],w=first[3]*first[3];
        float a=z+x,b=w+y,c=x+z,d=y+w;
        for(int i=0;i<4;i++){
            float inverse=refinedInverse(switch(i){case 0->d+a;case 1->a+b;case 2->b+c;default->c+d;},math);
            first[i]=inverse==Float.POSITIVE_INFINITY?0.0f:inverse*first[i];
        }
        return first;
    }

    /** Original shuffle/XOR order also used by79C230 without normalization. */
    static float[] composeUnnormalized(float[] frame,float[] local) {
        float[] out=new float[4];
        for(int i=0;i<4;i++){
            int shift=2*i;
            float first=local[(0x3F>>>shift)&3]*frame[(0x24>>>shift)&3];
            float third=local[(0x52>>>shift)&3]*frame[(0x49>>>shift)&3];
            if(i==3){first=flipSign(first);third=flipSign(third);}
            first+=frame[3]*local[i];first+=third;
            out[i]=first-local[(0x89>>>shift)&3]*frame[(0x92>>>shift)&3];
        }
        return out;
    }

    /**459350 and1435C19..D03; CRT39820 proves302F9C0=.5. */
    static Axes axes(float[] q) {
        float common = q[3]*q[3]-0.5f;
        float[] forward = new float[4], perpendicular = new float[4];
        float[] fBase = {common,0,0,0}, fSigned = {0,q[2],0.0f-q[1],0};
        float[] zBase = {0,0,common,0}, zSigned = {q[1],0.0f-q[0],0,0};
        for (int i=0;i<3;i++) {
            float f = fBase[i]+q[0]*q[i]; f += fSigned[i]*q[3]; forward[i]=f+f;
            float z = zBase[i]+q[2]*q[i]; z += zSigned[i]*q[3]; perpendicular[i]=z+z;
        }
        return new Axes(forward,perpendicular);
    }

    /**10438F0 divides by reciprocal*sum. Its zero/short fallback is explicit. */
    static float[] normalizedOr(float[] vector,float[] fallback,NativeSolarFloatMath math) {
        float sum = dotXYZ(vector,vector);
        float inverse = refinedInverse(sum,math);
        float length = inverse==Float.POSITIVE_INFINITY ? 0.0f : inverse*sum;
        float negative = 0.0f-length;
        float absolute = max(negative,negative*-1.0f);
        if (absolute<=EPSILON) return fallback.clone();
        return new float[]{vector[0]/length,vector[1]/length,vector[2]/length,vector[3]/length};
    }

    /**22F4C0's two basis vectors, followed by142F15B..F1E8's side vector. */
    static float[] fromDirection(float[] direction,float[] perpendicular,NativeSolarFloatMath math) {
        float[] forward=normalizedOr(direction,new float[]{1,0,0,0},math);
        float[] up=normalizedOr(perpendicular,new float[]{0,0,1,0},math);
        float dot=dotXYZ(forward,up);
        float alignment=1.0f-max(dot,dot*-1.0f);
        alignment=max(alignment,alignment*-1.0f);
        float xy=(forward[1]*forward[1]+forward[0]*forward[0])+0.0f;
        float negative=0.0f-xy;
        if (alignment<=EPSILON)
            up=max(negative,negative*-1.0f)<=AXIS_EPSILON ? new float[]{1,0,0,0} : new float[]{0,0,1,0};
        float[] side=normalized(cross(up,forward),math);
        up=normalized(cross(forward,side),math);
        side=normalized(cross(up,forward),math);
        return matrixToQuaternion(new float[][]{forward,side,up},math);
    }

    /**22C490: first axis is retained; cross(first,second) and the resulting
     * second axis are normalized. This differs from22F4C0's input fallbacks. */
    static float[] fromOriginalFirstTwoAxes(float[] first,float[] second,NativeSolarFloatMath math) {
        float[] third=normalized(cross(first,second),math);
        float[] correctedSecond=normalized(cross(third,first),math);
        return matrixToQuaternion(new float[][]{first,correctedSecond,third},math);
    }

    /**953050 reconstructs the actor's forward/up and a normalized up×forward
     * side before22DFA0. Its event+8 is a scalar up offset, not a quaternion. */
    static float[] spatialEventRotation(float[] actorQuaternion,NativeSolarFloatMath math) {
        var basis=axes(actorQuaternion);
        return matrixToQuaternion(new float[][]{basis.forward(),normalized(cross(basis.perpendicular(),basis.forward()),math),basis.perpendicular()},math);
    }

    /** 22BBA0 builds the implicit up vector for an accepted direction. Daybreak's
     * two 364D local axes select forward and up before 14302A0 builds the frame. */
    static float[] fromProjectileDirection(float[] forward,NativeSolarFloatMath math) {
        float[] up=normalized(cross(forward,implicitSide(forward)),math);
        return fromOriginalForwardUp(forward,up,math);
    }

    /** 33D3's 1128740 publishes the endpoint with the normalized ray as its
     * first axis and the normalized 22BBA0 side as the second input to 22C490. */
    static float[] fromBeamTargetDelta(float[] delta,NativeSolarFloatMath math) {
        float[] forward=normalized(delta,math);
        return fromOriginalFirstTwoAxes(forward,normalized(implicitSide(forward),math),math);
    }

    private static float[] implicitSide(float[] forward) {
        float x=forward[0],y=forward[1];
        return y*y+x*x<=AXIS_EPSILON ? new float[]{1,0,0,0} : new float[]{-y,x,0,0};
    }

    // Rift and Well share the original type21 box layout and orientation.
    static final class ProjectionBox {
        final int pose;
        final float[] extent;
        final float duration;
        private static final float[] FORWARD={0,-1,0,0},UP={1,0,0,0};
        ProjectionBox(com.google.gson.JsonObject data){
            String raw=data.get("original_resource112").getAsString();
            pose=word(data.get("original_work_prefix40").getAsString(),0x24);
            float scale=Float.intBitsToFloat(word(raw,0x28));
            extent=new float[]{scale*Float.intBitsToFloat(word(raw,0x30)),scale*Float.intBitsToFloat(word(raw,0x34)),
                    scale*Float.intBitsToFloat(word(raw,0x38))};
            duration=Float.intBitsToFloat(word(raw,0x50));
        }
        private static int word(String data,int offset){
            return Integer.reverseBytes(java.util.HexFormat.fromHexDigits(data,offset*2,offset*2+8));
        }
        static float[] orientation(NativeSolarFloatMath math){
            return fromOriginalForwardUp(FORWARD,UP,math);
        }
    }

    /**165B100 retains the supplied first/up axes; its middle row is the
     * original normalized up-cross-forward before the same22DFA0 kernel. */
    static float[] fromOriginalForwardUp(float[] forward,float[] up,NativeSolarFloatMath math) {
        return matrixToQuaternion(new float[][]{forward,normalized(cross(up,forward),math),up},math);
    }

    /**22DFA0; CRT39830 proves302F9B0=.25. Original final sign chooses w>=0. */
    private static float[] matrixToQuaternion(float[][] rows,NativeSolarFloatMath math) {
        float trace=(rows[1][1]+rows[0][0])+rows[2][2];
        float[] q=new float[4];
        if (trace>0.0f) {
            q[3]=math.squareRoot(1.0f+trace)*0.5f;
            float factor=(1.0f/q[3])*0.25f;
            q[0]=(rows[1][2]-rows[2][1])*factor;
            q[1]=(rows[2][0]-rows[0][2])*factor;
            q[2]=(rows[0][1]-rows[1][0])*factor;
        } else {
            int first=rows[1][1]>rows[0][0] ? 1 : 0;
            if (rows[2][2]>rows[first][first]) first=2;
            int second=(first+1)%3,third=(first+2)%3;
            float value=rows[first][first]-rows[second][second];
            value-=rows[third][third]; value+=1.0f;
            q[first]=math.squareRoot(value)*0.5f;
            float factor=0.25f/q[first];
            q[3]=(rows[second][third]-rows[third][second])*factor;
            q[second]=(rows[first][second]+rows[second][first])*factor;
            q[third]=(rows[first][third]+rows[third][first])*factor;
        }
        if (q[3]<0.0f) for (int i=0;i<4;i++) q[i]=0.0f-q[i];
        return q;
    }

    private static float[] normalized(float[] v,NativeSolarFloatMath math) {
        float inverse=refinedInverse(dotXYZ(v,v),math), result[]=new float[4];
        for(int i=0;i<4;i++) result[i]=inverse==Float.POSITIVE_INFINITY ? 0.0f : inverse*v[i];
        return result;
    }
    private static float refinedInverse(float sum,NativeSolarFloatMath math) {
        float estimate=math.reciprocalSqrtEstimate(sum),halfSum=0.5f*sum;
        float product=estimate*estimate; product*=halfSum;
        float refined=(0.5f-product)*estimate+estimate;
        return Float.isNaN(refined) ? estimate : refined;
    }
    private static float dotXYZ(float[] a,float[] b) { return (a[1]*b[1]+a[0]*b[0])+a[2]*b[2]; }
    private static float max(float a,float b) { return a>b ? a : b; }
    private static float flipSign(float a) { return Float.intBitsToFloat(Float.floatToRawIntBits(a)^0x80000000); }
    private static float[] cross(float[] a,float[] b) {
        return new float[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0],0};
    }
}
