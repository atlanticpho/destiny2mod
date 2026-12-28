package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.util.Objects;

/**
 * Original projectile builder orientation with an explicit MC direction input.
 * Source build 245048: A315C5..A31606 / A32025..A3206D call 22CA90 ->
 * 22BBA0, then A3D930 -> 22DFA0. The original direction-derived frame has no
 * independent muzzle roll input. 778720/22EFF0 encode its Z axis into the
 * particle birth angles; the owned mode12 VS reconstructs that axis by sincos.
 *
 * <p>This restores the initial builder basis only. Supplying the accepted MC
 * projectile direction and retaining this orientation on an MC trajectory are
 * host adapters. Protected 1A632B0 factory setup and later native steering,
 * contact and owner-pose updates are not restored by this class.</p>
 *
 * <p>Source image SHA256:
 * 215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064.
 * The tiny, quarter and minus-one constants are proved by CRT initializers
 * 39680/39830/397E0, rather than uninitialized snapshot BSS.</p>
 */
public final class NativeProjectileBirthFrame {
    private static final float AXIS_TINY = Float.intBitsToFloat(0x322BCC76);
    private static final float QUARTER = Float.intBitsToFloat(0x3E800000);
    private static final float MINUS_ONE = Float.intBitsToFloat(0xBF800000);
    private static NativeProjectileBirthFrame loaded;

    private final NativeSolarFloatMath math;
    private final NativeSolarGrenadeSourceGeometry.OriginalMath angleMath;

    private NativeProjectileBirthFrame(NativeSolarFloatMath originalMath) {
        math=originalMath;
        angleMath=new NativeSolarGrenadeSourceGeometry.OriginalMath() {
            @Override public float atan2f(float y,float x) { return math.arcTangent2(y,x); }
            @Override public float lengthXYZ(float x,float y,float z) {
                return originalAngleLength(x,y,z);
            }
        };
    }

    /** Uses the existing verified Windows/x64 source-math backend and gate. */
    public static synchronized NativeProjectileBirthFrame load() throws IOException {
        if (loaded==null) loaded=new NativeProjectileBirthFrame(NativeSolarMcNativeLibrary.load());
        return loaded;
    }

    /**
     * Call once for each accepted projectile path or independently born point,
     * then retain the returned frame. The input must be the actual unit MC
     * direction after spread/aim/obstruction, as in ServerMessageTracer.dir.
     * It is not normalized or replaced by a view/muzzle direction here.
     * All JNI math and allocations occur during this method, never in getters.
     */
    public Frame fromAcceptedMcDirection(Vec3 acceptedUnitDirection) {
        Objects.requireNonNull(acceptedUnitDirection,"Accepted MC projectile direction");
        // Same Solar source convention as NativeSolarMcSpace.directionFromMc:
        // source Z is up; this is not the weapon-mesh (-z,x,y) convention.
        float[] direction={checkedFloat(acceptedUnitDirection.x),
                checkedFloat(-acceptedUnitDirection.z),checkedFloat(acceptedUnitDirection.y),0.0f};
        if (direction[0]==0.0f && direction[1]==0.0f && direction[2]==0.0f)
            throw new IllegalArgumentException("Accepted MC projectile direction is zero");

        float[] up=originalPerpendicular(direction);
        float[] side=originalNormalized(originalCross(up,direction));
        float[] quaternion=originalQuaternion(new float[][]{direction,side,up});
        float[] angles=NativeSolarGrenadeSourceGeometry.birthAngles(quaternion,angleMath);

        // Retain the VS's angle encode/decode route, rather than replacing it
        // with the quaternion's Z vector. In mode12 this is an orientation axis,
        // not a camera-facing normal and not necessarily the flight direction.
        float cosineX=math.cosine(angles[0]),sineX=math.sine(angles[0]);
        float cosineY=math.cosine(angles[1]);
        float axisX=cosineY*cosineX;
        float axisY=cosineY*sineX;
        float axisZ=math.sine(-angles[1]);

        // 459350 / A2FBxx's quaternion X axis, with original float grouping.
        float common=quaternion[3]*quaternion[3]-0.5f;
        float forwardX=common+quaternion[0]*quaternion[0];
        forwardX+=0.0f*quaternion[3];forwardX+=forwardX;
        float forwardY=0.0f+quaternion[0]*quaternion[1];
        forwardY+=quaternion[2]*quaternion[3];forwardY+=forwardY;
        float forwardZ=0.0f+quaternion[0]*quaternion[2];
        forwardZ+=(0.0f-quaternion[1])*quaternion[3];forwardZ+=forwardZ;

        for (float value:quaternion) requireFinite(value);
        for (float value:angles) requireFinite(value);
        requireFinite(forwardX);requireFinite(forwardY);requireFinite(forwardZ);
        requireFinite(axisX);requireFinite(axisY);requireFinite(axisZ);
        return new Frame(quaternion,angles,direction,forwardX,forwardY,forwardZ,axisX,axisY,axisZ);
    }

    /** 22CA90's consumed 22BBA0 output; input W is +0 from 10D3B30. */
    private float[] originalPerpendicular(float[] direction) {
        // Original immutable indices (5,0,3,3) select from {d,0-d}.
        float[] temporary={0.0f-direction[1],direction[0],direction[3],0.0f};
        float square=(temporary[1]*temporary[1]+temporary[0]*temporary[0])
                +temporary[2]*temporary[2];
        float negative=0.0f-square;
        float absolute=originalMax(negative,negative*MINUS_ONE);
        if (absolute<=AXIS_TINY) temporary=new float[]{1.0f,0.0f,0.0f,0.0f};
        // 22BBA0 later also normalizes its scratch temporary; 22CA90 neither
        // returns nor reads that scratch. Its up output is written beforehand.
        return originalNormalized(originalCross(direction,temporary));
    }

    /** 22BBA0 / A3D930 RSQRTPS + original Newton step and +Inf mask. */
    private float[] originalNormalized(float[] vector) {
        float square=(vector[1]*vector[1]+vector[0]*vector[0])+vector[2]*vector[2];
        float estimate=math.reciprocalSqrtEstimate(square),halfSquare=0.5f*square;
        float product=estimate*estimate;product*=halfSquare;
        float inverse=(0.5f-product)*estimate+estimate;
        if (Float.isNaN(inverse)) inverse=estimate;
        if (inverse==Float.POSITIVE_INFINITY) return new float[4];
        return new float[]{inverse*vector[0],inverse*vector[1],inverse*vector[2],inverse*vector[3]};
    }

    /** 22EFF0 keeps half*sum as the left operand of the squared-estimate product. */
    private float originalAngleLength(float x,float y,float z) {
        float square=(y*y+x*x)+z*z,estimate=math.reciprocalSqrtEstimate(square);
        float product=(0.5f*square)*(estimate*estimate);
        float inverse=(0.5f-product)*estimate+estimate;
        if (Float.isNaN(inverse)) inverse=estimate;
        return inverse==Float.POSITIVE_INFINITY ? 0.0f : inverse*square;
    }

    /** 22DFA0: both original trace branches and final W sign selection. */
    private float[] originalQuaternion(float[][] rows) {
        float trace=(rows[1][1]+rows[0][0])+rows[2][2];
        float[] quaternion=new float[4];
        if (trace>0.0f) {
            quaternion[3]=math.squareRoot(1.0f+trace)*0.5f;
            float factor=(1.0f/quaternion[3])*QUARTER;
            quaternion[0]=(rows[1][2]-rows[2][1])*factor;
            quaternion[1]=(rows[2][0]-rows[0][2])*factor;
            quaternion[2]=(rows[0][1]-rows[1][0])*factor;
        } else {
            int first=rows[1][1]>rows[0][0] ? 1 : 0;
            if (rows[2][2]>rows[first][first]) first=2;
            int second=(first+1)%3,third=(first+2)%3;
            float value=rows[first][first]-rows[second][second];
            value-=rows[third][third];value+=1.0f;
            quaternion[first]=math.squareRoot(value)*0.5f;
            float factor=QUARTER/quaternion[first];
            quaternion[3]=(rows[second][third]-rows[third][second])*factor;
            quaternion[second]=(rows[first][second]+rows[second][first])*factor;
            quaternion[third]=(rows[first][third]+rows[third][first])*factor;
        }
        if (quaternion[3]<0.0f)
            for (int i=0;i<4;i++) quaternion[i]=0.0f-quaternion[i];
        return quaternion;
    }

    private static float[] originalCross(float[] first,float[] second) {
        return new float[]{first[1]*second[2]-first[2]*second[1],
                first[2]*second[0]-first[0]*second[2],
                first[0]*second[1]-first[1]*second[0],0.0f};
    }

    /** MAXPS selects its second operand on equality or unordered comparison. */
    private static float originalMax(float first,float second) { return first>second ? first : second; }
    private static float checkedFloat(double value) {
        float result=(float)value;requireFinite(result);return result;
    }
    private static void requireFinite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Non-finite projectile birth frame");
    }
    private static Vec3 sourceToMc(float x,float y,float z) { return new Vec3(x,z,-y); }

    /** Immutable, cached path/point data. All accessors avoid JNI and allocation. */
    public static final class Frame {
        private final float qx,qy,qz,qw,angleX,angleY;
        private final Vec3 acceptedSourceDirection,sourceForwardDirection,mcForwardDirection;
        private final Vec3 sourceBirthAxisDirection,mcBirthAxisDirection;

        private Frame(float[] quaternion,float[] angles,float[] acceptedDirection,
                      float forwardX,float forwardY,float forwardZ,float axisX,float axisY,float axisZ) {
            qx=quaternion[0];qy=quaternion[1];qz=quaternion[2];qw=quaternion[3];
            angleX=angles[0];angleY=angles[1];
            acceptedSourceDirection=new Vec3(acceptedDirection[0],acceptedDirection[1],acceptedDirection[2]);
            sourceForwardDirection=new Vec3(forwardX,forwardY,forwardZ);
            mcForwardDirection=sourceToMc(forwardX,forwardY,forwardZ);
            sourceBirthAxisDirection=new Vec3(axisX,axisY,axisZ);
            mcBirthAxisDirection=sourceToMc(axisX,axisY,axisZ);
        }

        public float sourceQuaternionX() { return qx; }
        public float sourceQuaternionY() { return qy; }
        public float sourceQuaternionZ() { return qz; }
        public float sourceQuaternionW() { return qw; }
        public float sourceBirthAngleX() { return angleX; }
        public float sourceBirthAngleY() { return angleY; }
        public Vec3 acceptedSourceDirection() { return acceptedSourceDirection; }
        /** Quaternion X axis; distinct from the particle's encoded Z axis. */
        public Vec3 sourceForwardDirection() { return sourceForwardDirection; }
        public Vec3 mcForwardDirection() { return mcForwardDirection; }
        /** Original 22EFF0 angles decoded by the owned mode12 VS sincos formula. */
        public Vec3 sourceBirthAxisDirection() { return sourceBirthAxisDirection; }
        public Vec3 mcBirthAxisDirection() { return mcBirthAxisDirection; }
        public void copySourceQuaternion(float[] target,int offset) {
            Objects.checkFromIndexSize(offset,4,target.length);
            target[offset]=qx;target[offset+1]=qy;target[offset+2]=qz;target[offset+3]=qw;
        }
        public void copySourceBirthAngles(float[] target,int offset) {
            Objects.checkFromIndexSize(offset,2,target.length);
            target[offset]=angleX;target[offset+1]=angleY;
        }
    }
}
