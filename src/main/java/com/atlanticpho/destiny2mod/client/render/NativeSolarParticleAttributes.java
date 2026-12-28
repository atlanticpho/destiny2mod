package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;

/** Owned778720 visible per-record attributes, with explicit real MC view.
 * Allocation/history references are MC-owned; their actual previous particle
 * values remain distinct. No absent view or orientation is replaced by zero.
 */
final class NativeSolarParticleAttributes {
    record View(float x,float y,float z,float fx,float fy,float fz) {
        View(float[] eye,float[] forward) {
            this(eye[0],eye[1],eye[2],forward[0],forward[1],forward[2]);
        }
        void writeDistances(NativeSolarParticleCpu.State state,NativeSolarWork33.Pose pose,
                            float[] local,NativeSolarOriginalMath math) {
            float a=local[0],b=local[1],c=local[2];
            float dot=(pose.qy*b+pose.qx*a)+pose.qz*c, factor=pose.qw*pose.qw-0.5f;
            float rx=dot*pose.qx+factor*a+(pose.qy*c-pose.qz*b)*pose.qw;
            float ry=dot*pose.qy+factor*b+(pose.qz*a-pose.qx*c)*pose.qw;
            float rz=dot*pose.qz+factor*c+(pose.qx*b-pose.qy*a)*pose.qw;
            float dx=((rx+rx)+pose.x)-x,dy=((ry+ry)+pose.y)-y,dz=((rz+rz)+pose.z)-z;
            state.supplyOriginalDescriptor(52,length(dx,dy,dz,math));
            state.supplyOriginalDescriptor(53,(fy*dy+fx*dx)+fz*dz);
        }
    }

    static void original778720(NativeSolarParticleCpu.State state,NativeSolarParticleCpu.State previousRecord,
            boolean sourceFirstRecord,float[] actualBirthQuaternion,NativeSolarWork33.Pose reference,
            View view,NativeSolarOriginalMath math,NativeSolarGrenadeSourceGeometry.OriginalMath anglesMath) {
        Objects.requireNonNull(state);Objects.requireNonNull(reference);Objects.requireNonNull(view);
        Objects.requireNonNull(math);Objects.requireNonNull(anglesMath);
        float[] local=state.originalUncheckedDescriptor(6,3);
        view.writeDistances(state,reference,local,math);
        if(state.originalDescriptorPresent(0x1D)) {
            float accumulated;
            if(sourceFirstRecord)accumulated=0.0f;
            else {
                var previous=Objects.requireNonNull(previousRecord,"Original previous record required for path distance");
                float[] delta=previous.originalUncheckedDescriptor(6,3);
                for(int i=0;i<3;i++)delta[i]-=local[i];
                accumulated=length(delta[0],delta[1],delta[2],math)+previous.originalUncheckedScalar(0x1D);
            }
            state.originalDescriptorScalar(0x1D,accumulated);
        }
        if(state.originalDescriptorPresent(0x25))
            state.originalDescriptorComponents(0x25,NativeSolarGrenadeSourceGeometry.birthAngles(actualBirthQuaternion,anglesMath),2);
        //778C17..C48 andC4F..C7E are raw scalar stores/copy, not RNG.
        state.originalDescriptorScalar(0x1B,0.0f);
        if(state.originalDescriptorPresent(0x18))
            state.originalDescriptorScalar(0x17,state.originalUncheckedScalar(0x18));
        //778C82 checks bank==0 (notFF). Preserve this exceptional source gate.
        if(state.originalDescriptorBank(0x2E)==0)
            state.originalDescriptorScalar(0x2E,0.0f);
    }
    private static float length(float x,float y,float z,NativeSolarOriginalMath math) {
        float square=(y*y+x*x)+z*z;
        float estimate=math.reciprocalSqrtEstimate(square),half=0.5f*square;
        float correction=half*(estimate*estimate);float inverse=(0.5f-correction)*estimate+estimate;
        if(Float.isNaN(inverse))inverse=estimate;
        return inverse==Float.POSITIVE_INFINITY?0.0f:inverse*square;
    }
}
