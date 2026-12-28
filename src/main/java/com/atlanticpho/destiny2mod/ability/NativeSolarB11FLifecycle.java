package com.atlanticpho.destiny2mod.ability;

import java.util.Arrays;
import java.util.Objects;

/** Original3564 callbacks and its nested2EA3 clock for the five Solar B11F
 * definitions. No registration or runtime execution is performed by this file. */
public final class NativeSolarB11FLifecycle {
    public record Source(int componentTag, int playerCounterFlags, int durationBits,
                         boolean disableOnNonpositive, int effectKey, int effectFlags,
                         int maximumCount) {
        public float duration() { return Float.intBitsToFloat(durationBits); }
    }

    public static Source source(int tag) {
        return switch (tag) {
            case 0x80C31065 -> new Source(tag,8,0x3F800000,false,0x868CB1F5,0,10);
            case 0x80A5B712 -> new Source(tag,2,0x3FA00000,false,0xF552C17A,0x10000,1);
            case 0x80C3106A -> new Source(tag,2,0x41A00000,true,0xF4501C23,0x10004,1);
            case 0x80C310A6 -> new Source(tag,8,0x3F800000,false,0x7C8F92B8,0,1);
            case 0x80C31166 -> new Source(tag,0,0x40A00000,false,0xC8304667,0x10001,1);
            default -> throw new IllegalArgumentException("Unbound original B11F component");
        };
    }

    public interface Scene {
        /**7D8D40 changes the actual A3C270 player record, never a guessed MC health value. */
        void adjustPlayerCounter(int playerActor, int originalOffset, int amount);
        /** Actual original799720 decision for this allocation. */
        boolean authority();
        /** Actual runtime2EA3+88 sequence query; true means it was started. */
        boolean startDestructionSequence();
        boolean destructionSequenceRunning();
        /** B80780/E01B0 original property publications. */
        void lifetimeChanged();
        void initializedLifetimePublication();
        void dirtyActor();
        /** B80D30: choose637680 vs63C100 using the actual actor/component ownership. */
        void removeOriginalActor();
    }

    private final Source source;
    private final Scene scene;
    private final int[] attachedTargets = {-1,-1,-1,-1};
    private long remainingA0;
    private int generationB0;
    private int count174;
    private boolean activeB1 = true, destroyingB3;

    public NativeSolarB11FLifecycle(int componentTag, Scene scene) {
        source = source(componentTag); this.scene = Objects.requireNonNull(scene);
    }
    public Source source() { return source; }
    public long remainingSourceTicks() { return remainingA0; }
    public boolean active() { return activeB1; }
    public int[] attachedTargets() { return attachedTargets.clone(); }
    public int originalCount174() { return count174; }
    public void applyOriginalAdmission(NativeSolarB11FAdmission.Result result) {
        if(!result.admitted())throw new IllegalArgumentException("Original2DBC preinitialization rejected this component");
        count174=result.count174();
        if(result.pauseLifetime())setLifetimeActive(false);
    }

    /**7D9130 clears four optional runtime pointers. They and318/320 are null
     * in each original source. No replacement spawned object is fabricated. */
    public void initializeOriginalFields() {
        Arrays.fill(attachedTargets,-1);
    }

    /**7D8EF0 after the original1612350/6F2BB0 actor lookups. The5E8 name is
     * empty in all five sources, so the optional typed message is skipped. */
    public void activate(int actualPlayerActor, int[] actualAttachedActors) {
        playerCounter(actualPlayerActor,true);
        for (int actor : actualAttachedActors) attachTarget(actor);
    }

    /**7D9190. Original610 reference is invalid; no weak spawned child exists. */
    public void deactivate(int actualPlayerActor) {
        playerCounter(actualPlayerActor,false);
        Arrays.fill(attachedTargets,-1);
    }
    /**7D8B20/7D8DE0 receive an actual typed-message player ID at payload+4. */
    public void playerCounter(int actualPlayerActor, boolean added) {
        if (actualPlayerActor == -1) return;
        int delta = added ? 1 : -1;
        if ((source.playerCounterFlags & 4) != 0) scene.adjustPlayerCounter(actualPlayerActor,0x20,delta);
        if ((source.playerCounterFlags & 8) != 0) scene.adjustPlayerCounter(actualPlayerActor,0x24,delta);
    }

    /**180B670: first free slot, at most4;91B3 is empty and admits the actor.
     * CD2DC0 rejects the original610 directFFFFFFFF/hash0 resource, but the
     * original code still stores the target ID after that failed child spawn. */
    public void attachTarget(int actualTargetActor) {
        if (actualTargetActor == -1) throw new IllegalArgumentException("Original target must be live");
        for (int i=0;i<attachedTargets.length;i++) if (attachedTargets[i] == -1) {
            attachedTargets[i] = actualTargetActor; return;
        }
    }

    /**7D8E10: old-parent match removes the firstmatching slot; new-parent
     * match appends only when the original target ID is not already present. */
    public void targetRelationChanged(int targetActor, boolean oldParentIsSelf, boolean newParentIsSelf) {
        int slot=-1;
        for (int i=0;i<attachedTargets.length;i++) if (attachedTargets[i] == targetActor) { slot=i;break; }
        if (oldParentIsSelf && slot != -1) attachedTargets[slot]=-1;
        else if (newParentIsSelf && slot == -1) attachTarget(targetActor);
    }

    /**7D8B50 exits before evaluating anything because originalruntime318=null. */
    public boolean tickMain3564() { return false; }

    /**B80E30 after original component activation. The15 resource expressions
     * are constants, but the1/1.25/20/1/5 lifetimes remain source-specific. */
    public void initializeLifetime() {
        generationB0=0;
        if (!destroyingB3) {
            float seconds=source.duration();
            if (seconds > 0.0f) remainingA0=NativeSolarGrenadePhaseClock.toSourceTicks(seconds);
            else {
                if (source.disableOnNonpositive) activeB1=false;
                else if (activeB1) beginDestruction();
                remainingA0=0;
            }
            scene.lifetimeChanged();
        }
        scene.initializedLifetimePublication();
    }

    /**B80A80 uses the whole-skill original clock; no MC tick-duration rounding. */
    public boolean tickLifetime(long actualDeltaTicks) {
        if (destroyingB3) {
            if (!scene.destructionSequenceRunning() && scene.authority()) remove();
            return true;
        }
        if (!activeB1) return false;
        remainingA0-=Long.compareUnsigned(actualDeltaTicks,remainingA0)>0 ? remainingA0 : actualDeltaTicks;
        if (remainingA0==0) beginDestruction();
        return true;
    }

    /**Original B80A50/B80740 activation writes. 2DBC may pause this nested
     * clock, notably its source flag4 admission branch; actor assembly retains it. */
    public void setLifetimeActive(boolean value) { activeB1=value; scene.lifetimeChanged(); }
    public void beginDestruction() {
        if (!scene.authority()) return;
        destroyingB3=true; incrementGeneration(); scene.dirtyActor();
        if (scene.startDestructionSequence()) scene.lifetimeChanged(); else remove();
    }
    private void remove() {
        incrementGeneration(); scene.dirtyActor(); scene.removeOriginalActor();
    }
    private void incrementGeneration() { generationB0=(generationB0+1)&255;if(generationB0==0)generationB0=1; }
}
