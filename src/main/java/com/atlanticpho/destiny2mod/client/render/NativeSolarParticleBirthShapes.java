package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.util.Objects;

/** Original776880 prefix and owned778330/777830 shape branches. Unregistered. */
final class NativeSolarParticleBirthShapes {
    record Modes(int position11D,int velocity11E) {
        static Modes source(ByteBuffer actualCpuSource) {
            if(actualCpuSource==null||actualCpuSource.remaining()<0x11F)
                throw new IllegalArgumentException("Complete original6910 source required");
            ByteBuffer data=actualCpuSource.slice();
            return new Modes(Byte.toUnsignedInt(data.get(0x11D)),Byte.toUnsignedInt(data.get(0x11E)));
        }
        Modes {
            if(position11D>3||(velocity11E>4&&velocity11E!=6))
                throw new IllegalArgumentException("New owned birth shape needs its actual native branch");
        }
    }
    private NativeSolarParticleBirthShapes() {}

    /**776880: descriptors42/38/43, then stages6/2, source shape writes, stage3.
     * Actual per-record bank1/bank2 storage and shared emitter RNG must already
     * be attached. This method does not manufacture their allocation or invoke
     * the later776F70 birth-transform/778720 attribute consumers. */
    static int originalPrefix(NativeSolarParticleCpu.State state,Modes modes,
            int originalRetiredCount21C,NativeSolarParticleCpu.Inputs inputs,NativeSolarOriginalMath math) {
        Objects.requireNonNull(state);Objects.requireNonNull(modes);Objects.requireNonNull(inputs);Objects.requireNonNull(math);
        state.originalDescriptorComponents(42,new float[]{0},1);
        state.supplyOriginalDescriptor(38,state.originalUncheckedDescriptor(2,1)[0]);
        state.supplyOriginalDescriptor(43,(float)Integer.toUnsignedLong(originalRetiredCount21C));
        NativeSolarParticleCpu.stage(state,6,inputs);NativeSolarParticleCpu.stage(state,2,inputs);
        float[] position=position(state,modes.position11D(),math);
        float[] velocity=velocity(state,modes.velocity11E(),position,math);
        state.originalDescriptorComponents(8,position,3);state.originalDescriptorComponents(9,velocity,3);
        NativeSolarParticleCpu.stage(state,3,inputs);
        return originalRetiredCount21C+1;
    }
    private static float[] position(NativeSolarParticleCpu.State state,int mode,NativeSolarOriginalMath math) {
        float[] out;
        switch(mode) {
            case 0 -> out=new float[]{0,0,0,1}; //Immutable21DDF20, not an attachment fallback.
            case 1 -> {
                float radius=state.originalUncheckedDescriptor(13,1)[0];
                float angle=sample(state)*bits(0x40C90FDB);angle+=0.0f;
                float cosine=math.cosine(angle);cosine*=radius;
                float sine=math.sine(angle);sine*=radius;
                out=new float[]{0,sine,cosine,1};
            }
            case 2 -> {
                float radius=state.originalUncheckedDescriptor(13,1)[0];
                float minimum=bits(0x3A83126F);
                if(!(radius-minimum>=0.0f))radius=minimum;
                out=unit(randomCube(state),math);
                for(int i=0;i<3;i++)out[i]*=radius;out[3]=1;
            }
            case 3 -> {
                float span=state.originalUncheckedDescriptor(14,1)[0];
                float lower=Float.intBitsToFloat(Float.floatToRawIntBits(span)^0x80000000)*0.5f;
                float upper=span*0.5f;upper-=lower;
                float value=sample(state)*upper;value+=lower;
                out=new float[]{0,0,value,1};
            }
            default -> throw new IllegalArgumentException("Untranslated original position shape");
        }
        float[] scale=state.originalUncheckedDescriptor(11,3);
        for(int i=0;i<3;i++)out[i]*=scale[i];
        out[3]=1.0f;return out;
    }
    private static float[] velocity(NativeSolarParticleCpu.State state,int mode,float[] position,NativeSolarOriginalMath math) {
        float[] out;
        switch(mode) {
            case 0 -> {
                float maximum=state.originalUncheckedDescriptor(12,1)[0]*bits(0x3C8EFA35);maximum-=0.0f;
                float azimuth=sample(state)*bits(0x40C90FDB);azimuth+=0.0f;
                float polar=sample(state)*maximum;polar+=0.0f;
                float sinePolar=math.sine(polar);
                float z=math.cosine(azimuth)*sinePolar;
                float y=math.sine(azimuth)*sinePolar;
                float x=math.cosine(polar);out=new float[]{x,y,z,0};
            }
            case 1 -> {
                float angle=state.originalUncheckedDescriptor(12,1)[0]*bits(0x3C8EFA35);
                float sine=math.sine(angle),y=position[1],z=position[2];
                float length=math.squareRoot(z*z+y*y),minimum=bits(0x38D1B717);
                if(!(length>minimum))length=minimum;
                z/=length;y/=length;z*=sine;y*=sine;
                float x=math.cosine(angle);out=new float[]{x,y,z,0};
            }
            case 2 -> out=unit(randomCube(state),math);
            //777C44[4] ->777B73 uses the same position.xyz mask, RSQRT
            //Newton refinement, NaN fallback and +infinity mask as777B32.
            //776A16 passes the actual position generated by778330 in r8.
            case 3,4 -> out=unit(new float[]{position[0],position[1],position[2],0},math);
            // 777C44[6] ->777BE5 clears XYZ before the common descriptor15
            // multiply. It consumes no RNG and does not select a direction.
            case 6 -> out=new float[4];
            default -> throw new IllegalArgumentException("Untranslated original velocity shape");
        }
        float speed=state.originalUncheckedDescriptor(15,1)[0];
        for(int i=0;i<3;i++)out[i]*=speed;out[3]=0.0f;return out;
    }
    private static float[] randomCube(NativeSolarParticleCpu.State state) {
        float first=sample(state);first+=first;first-=1.0f;
        float second=sample(state);second+=second;second-=1.0f;
        float third=sample(state);third+=third;third-=1.0f;
        return new float[]{third,second,first,0};
    }
    private static float[] unit(float[] vector,NativeSolarOriginalMath math) {
        float sum=vector[1]*vector[1]+vector[0]*vector[0];sum+=vector[2]*vector[2];
        float estimate=math.reciprocalSqrtEstimate(sum);
        float square=estimate*estimate;float halfSum=0.5f*sum;square*=halfSum;
        float inverse=0.5f-square;inverse*=estimate;inverse+=estimate;
        if(Float.isNaN(inverse))inverse=estimate;
        float[] out=new float[4];
        //777730..7790 uses bitwise ANDNOT after multiplication. Preserve its
        //zero result for positive infinity, without a guessed unit direction.
        for(int i=0;i<4;i++)out[i]=inverse==Float.POSITIVE_INFINITY?0.0f:vector[i]*inverse;
        return out;
    }
    private static float sample(NativeSolarParticleCpu.State state) {
        return (float)state.originalNextUpper16()*bits(0x37800080);
    }
    private static float bits(int bits) { return Float.intBitsToFloat(bits); }
}
