package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;

/** Original91CF screen-work callbacks769C50/76E860; not registered. */
final class NativeSolarWork23 extends NativeSolarSequenceOwner.Callbacks {
    record Definition(int sequence,int workIndex,int sourceOffset,int sourceScreen,int originalRoute,
                      int priority,byte category,byte flags,float inner,float falloff,
                      float cylinderInner,float cylinderOuter,float cylinderHeight,float cylinderCap,
                      int firstLut,int secondLut,int firstMaterial,int secondMaterial,
                      int weightProgram,int effectProgram,float radius) {
        Definition(int sequence,int workIndex,int sourceOffset,int sourceScreen,int route,String screen) {
            this(sequence,workIndex,sourceOffset,sourceScreen,route,
                    word(screen,8),(byte)java.util.HexFormat.fromHexDigits(screen,24,26),
                    (byte)java.util.HexFormat.fromHexDigits(screen,26,28),scalar(screen,0x10),scalar(screen,0x14),
                    scalar(screen,0x18),scalar(screen,0x1c),scalar(screen,0x20),scalar(screen,0x24),
                    word(screen,0x2c),word(screen,0x30),word(screen,0x34),word(screen,0x38),
                    word(screen,0x40),word(screen,0x44),scalar(screen,0x48));
        }
        static Definition read(int sequence,int work,int offset,int tag,com.google.gson.JsonObject row) {
            return new Definition(sequence,work,offset,tag,word(row.get("original_work").getAsString(),0x24),
                    row.get("original_resource").getAsString());
        }
        private static int word(String hex,int offset) {
            return Integer.reverseBytes(java.util.HexFormat.fromHexDigits(hex,offset*2,offset*2+8));
        }
        private static float scalar(String hex,int offset) {
            return Float.intBitsToFloat(word(hex,offset));
        }
    }

    /** One shared byte counter for this original sequence owner, including wrap. */
    static final class OwnerReferences {
        private int count;
        private final Runnable becameUnreferenced10EAB70;
        private final Runnable becameReferenced10E9940;
        private final java.util.function.BooleanSupplier ownerFlag382Bit7;
        OwnerReferences(int originalCount, java.util.function.BooleanSupplier flag,
                        Runnable unreferenced, Runnable referenced) {
            if ((originalCount & ~255) != 0) throw new IllegalArgumentException("Original owner byte required");
            count = originalCount; ownerFlag382Bit7 = Objects.requireNonNull(flag);
            becameUnreferenced10EAB70 = Objects.requireNonNull(unreferenced);
            becameReferenced10E9940 = Objects.requireNonNull(referenced);
        }
        void add(int delta) {
            int previous = count; count = (count + delta) & 255;
            if (previous != 0 && count == 0) becameUnreferenced10EAB70.run();
            else if (previous == 0 && count != 0 && !ownerFlag382Bit7.getAsBoolean())
                becameReferenced10E9940.run();
        }
        int originalCount() { return count; }
    }

    interface Scene {
        /** Actual96B3C0 type identity, not a filename-based admission. */
        boolean originalScreenType(int sourceScreen);
        /**141B050 scene camera point in the same source space as the route. */
        float[] cameraPoint();
        /**10EC450(selector, count1) resolved original route position. */
        float[] routePoint(int sourceRoute);
        /**76DD80, source pool0. -1 means the actual pool allocation failed. */
        int allocate(Definition source, float selectedDuration, int owner, int workIndex);
        /**294000 on the pool at297C2B0. */
        void release(int originalHandle);
        int sequenceOwner();
        /** Actual owning scene clock, required only by an indefinite screen. */
        default double currentSeconds(){throw new IllegalStateException("Indefinite screen has no owning scene clock");}
    }

    private final Definition source;
    private final Scene scene;
    private final OwnerReferences references;
    private final NativeSolarOriginalMath math;
    private int handle = -1;
    private float originalStartClock;
    private double originalStartSeconds;

    NativeSolarWork23(Definition source, Scene scene, OwnerReferences references,
                      NativeSolarOriginalMath math) {
        this.source = Objects.requireNonNull(source); this.scene = Objects.requireNonNull(scene);
        this.references = Objects.requireNonNull(references); this.math = Objects.requireNonNull(math);
    }

    @Override int slots(){return START|END|STOP;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float v){start(s);}
    @Override void end10(int i,NativeSolarWorkClock.State s){stop();}
    @Override void stop18(int i,NativeSolarWorkClock.State s){stop();}

    private void start(NativeSolarWorkClock.State clock) {
        if(clock.remainingTicks==NativeSolarWorkClock.INDEFINITE)originalStartSeconds=scene.currentSeconds();
        if (handle == -1 && source.sourceScreen() != -1 && scene.originalScreenType(source.sourceScreen())
                && withinOriginalRadius()) {
            handle = scene.allocate(source, clock.selectedDuration, scene.sequenceOwner(), source.workIndex());
            if(handle!=-1)try{references.add(1);}
            catch(RuntimeException|Error failure){stop();throw failure;}
        }
        //769D7D runs even when no screen instance could be allocated.
        originalStartClock = clock.remainingTicks == NativeSolarWorkClock.INDEFINITE ? -1.0f
                : NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
        
    }

    private boolean withinOriginalRadius() {
        float[] camera = scene.cameraPoint(), position = scene.routePoint(source.originalRoute());
        if (camera.length != 4 || position.length != 4)
            throw new IllegalArgumentException("Original camera and routing float4 required");
        float x = position[0] - camera[0], y = position[1] - camera[1], z = position[2] - camera[2];
        float squared = (y * y + x * x) + z * z;
        float seed = math.reciprocalSqrtEstimate(squared);
        float product = seed * seed;
        product *= 0.5f * squared;
        float refined = 0.5f - product;
        refined *= seed;
        refined += seed;
        float reciprocal = Float.isNaN(refined) ? seed : refined;
        float distance = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * squared;
        return source.radius() > distance; //772EF3 COMISS/SETA is strictly greater.
    }

    private void stop() {
        if (handle == -1) return;
        int allocated=handle;handle=-1;
        try{references.add(-1);}
        finally{scene.release(allocated);}
    }

    int originalHandle() { return handle; }
    float originalStartClock() { return originalStartClock; }
    /** 76D920: pool+1C advances even when the expiry timestamp is -1;
     * 76C894/897 exports it as age and76A999..9CA normalizes only duration>0. */
    float originalElapsed(NativeSolarWorkClock.State clock) {
        return clock.remainingTicks==NativeSolarWorkClock.INDEFINITE
                ?(float)Math.max(0,scene.currentSeconds()-originalStartSeconds)
                :Math.max(0,originalStartClock-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks));
    }
}
