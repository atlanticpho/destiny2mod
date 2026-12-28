package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/** Original6A52 light lifecycle190FEF0/1910000/1910060, not registered. */
final class NativeSolarWork33 extends NativeSolarSequenceOwner.Callbacks {
    record Definition(int sequence, int workIndex, int sourceOffset, int lightTag,
                      byte[] originalWork, byte[] originalLight) {
        Definition {
            if (originalWork.length != 304 || originalLight.length < 0xB0)
                throw new IllegalArgumentException("Complete owned light work and resource required");
            originalWork = originalWork.clone(); originalLight = originalLight.clone();
        }
    }
    // Poses cross actor and emitter lifetimes. Keep the eight values, never the caller's arrays.
    static final class Pose {
        static final Pose IDENTITY=new Pose(0,0,0,1,0,0,0,1);
        final float qx,qy,qz,qw;
        final float x,y,z,scale;

        Pose(float[] rotation,float[] positionScale) {
            this(rotation[0],rotation[1],rotation[2],rotation[3],
                    positionScale[0],positionScale[1],positionScale[2],positionScale[3]);
        }
        Pose(float qx,float qy,float qz,float qw,float x,float y,float z,float scale) {
            this.qx=qx;this.qy=qy;this.qz=qz;this.qw=qw;
            this.x=x;this.y=y;this.z=z;this.scale=scale;
        }
        static Pose fromBits(int qx,int qy,int qz,int qw,int x,int y,int z,int scale){
            return new Pose(Float.intBitsToFloat(qx),Float.intBitsToFloat(qy),
                    Float.intBitsToFloat(qz),Float.intBitsToFloat(qw),
                    Float.intBitsToFloat(x),Float.intBitsToFloat(y),
                    Float.intBitsToFloat(z),Float.intBitsToFloat(scale));
        }
        public float[] rotation() { return new float[]{qx,qy,qz,qw}; }
        public float[] positionScale() { return new float[]{x,y,z,scale}; }
        void packInto(float[] target) {
            target[0]=qx;target[1]=qy;target[2]=qz;target[3]=qw;
            target[4]=x;target[5]=y;target[6]=z;target[7]=scale;
        }
    }
    interface Scene {
        /**10F0060 count1, using the work's original uint32 routing index. */
        Pose route(int originalRoute);
        /**1652E30 selects update-existing-resource during an actual source reload. */
        boolean resourceReload();
        boolean selectedActorPresent();
        boolean actor644930();
        /** F6D340/F6C290, resource type17 and original subtype3. */
        int createLightResource(Definition definition, NativeSolarWork33 backingState);
        void reloadLightResource(int handle, Definition definition, NativeSolarWork33 backingState);
        /**D68A50/D67FA0, rendering category17. MC consumes the visibility handle only. */
        int createVisibility(int lightHandle);
        void reloadVisibility(int visibilityHandle, int lightHandle);
        /**10F0F40 binds a live light to the actual sequence owner. */
        void bindToSequence(int visibilityHandle);
        void removeVisibility(int visibilityHandle);
        /**F6C920 releases both handles on retirement. */
        void release(int lightHandle, int visibilityHandle);
        void setOwnerViewFlags(int visibilityHandle, int source340, int source341);
    }

    private final Definition source;
    private final Scene scene;
    private final NativeSolarFloatMath math;
    private final int originalRoute,viewFlags;
    int viewFlags(){return viewFlags;}
    int routeSelector(){return originalRoute;}
    private final float[] localPosition;
    private final float[] localRotation;
    private int resource = -1, visibility = -1;
    private Pose pose;
    private float normalizedAge;
    private float originalStartClock;

    NativeSolarWork33(Definition source, Scene scene, NativeSolarFloatMath math) {
        this.source = Objects.requireNonNull(source); this.scene = Objects.requireNonNull(scene);
        this.math = Objects.requireNonNull(math);
        ByteBuffer work = ByteBuffer.wrap(source.originalWork()).order(ByteOrder.LITTLE_ENDIAN);
        originalRoute = work.getInt(0x28);viewFlags=Byte.toUnsignedInt(work.get(0x50));
        localPosition = vector(work,0x30); localRotation = vector(work,0x40);
    }

    @Override int slots(){return START|END|STOP|TICK|VISIBILITY;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float v){start(s);}
    @Override void end10(int i,NativeSolarWorkClock.State s){stop();}
    @Override void stop18(int i,NativeSolarWorkClock.State s){stop();}
    @Override void tick30(int i,NativeSolarWorkClock.State s,float v){tick(s);}
    @Override void visibility48(int i,NativeSolarWorkClock.State s,boolean v){visibility(v);}

    private void start(NativeSolarWorkClock.State clock) {
        if (source.lightTag() == -1) return;
        updatePose();
        normalizedAge = 0.0f;
        originalStartClock = clock.remainingTicks == NativeSolarWorkClock.INDEFINITE ? -1.0f
                : NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
        createOrReload();
    }

    /**190FA90, original registry slot40. */
    void resourceChanged() { if (resource != -1) createOrReload(); }

    private boolean createOrReload() {
        if (!scene.resourceReload()) {
            if(resource!=-1)return true;
            resource = scene.createLightResource(source,this);
        }
        else if (resource != -1) scene.reloadLightResource(resource,source,this);
        if (resource == -1) return false;
        try {
        boolean hidden = scene.selectedActorPresent() && !scene.actor644930();
        if (hidden && !createOrReloadVisibility()) { stopResource(); return false; }
        return true;
        }catch(RuntimeException|Error failure){stopResource();throw failure;}
    }

    private boolean createOrReloadVisibility() {
        boolean reload = scene.resourceReload();
        //190FCC0 performs allocation only with no handle; reload only with one.
        if (reload ? visibility == -1 : visibility != -1) return true;
        if (reload) scene.reloadVisibility(visibility,resource);
        else visibility = scene.createVisibility(resource);
        if (visibility == -1) return false;
        scene.bindToSequence(visibility);
        return true;
    }

    /**19106C0: the owner forwards inverse644930 as its visibility argument. */
    private void visibility(boolean enabled) {
        if (resource == -1) return;
        if (visibility != -1) {
            if (!enabled) { scene.removeVisibility(visibility); visibility = -1; }
        } else if (enabled) createOrReloadVisibility();
    }

    private void tick(NativeSolarWorkClock.State clock) {
        if (resource == -1) return;
        updatePose();
        normalizedAge = NativeSolarGrenadeSourceLighting.originalRemainingRatio(clock.selectedDuration,
                NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks));
    }

    private void stopResource() {
        if (resource == -1) return;
        int old=resource,proxy=visibility;
        resource = -1; visibility = -1;
        scene.release(old,proxy);
    }
    private void stop() { stopResource(); normalizedAge = 0.0f; }

    /**1910760, source registry slot58. */
    void ownerViewFlags(int flag340, int flag341) {
        if ((flag340 & ~255) != 0 || (flag341 & ~255) != 0)
            throw new IllegalArgumentException("Original owner bytes required");
        if (visibility != -1) scene.setOwnerViewFlags(visibility,flag340,flag341);
    }

    /**75B830 uses the same shuffle ordering as142E830, including scale in w. */
    private void updatePose() {
        pose=place(scene.route(originalRoute),false,math);
    }
    Pose place(Pose routed,boolean unitScale,NativeSolarFloatMath math) {
        float[] rotation=routed.rotation();
        float[] rotated=new float[4];
        NativeSolarSpawnTransform.rotateInto(rotation,localPosition[0]*routed.scale,
                localPosition[1]*routed.scale,localPosition[2]*routed.scale,rotated,0);
        float[] q=NativeSolarSpawnTransform.compose(rotation,localRotation,math);
        return new Pose(q[0],q[1],q[2],q[3],rotated[0]+routed.x,rotated[1]+routed.y,
                rotated[2]+routed.z,unitScale?1:routed.scale);
    }

    Pose currentPose() { return pose; }
    float originalNormalizedAge() { return normalizedAge; }
    float originalStartClock() { return originalStartClock; }
    Definition definition() { return source; }

    private static float[] vector(ByteBuffer data,int at) {
        return new float[]{data.getFloat(at),data.getFloat(at+4),data.getFloat(at+8),data.getFloat(at+12)};
    }
}
