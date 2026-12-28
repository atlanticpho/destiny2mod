package com.atlanticpho.destiny2mod.ability;

import java.util.Objects;

/** C3BA84 32E5/32E4, static source translation. Unregistered.
 * 5071E0 attaches source method2 to the host3FFC list;5072E0 computes an
 * adjustment from the original event/actor tags;1844710 removes the binding. */
public final class NativeSolarChildAdjustmentSource {
    public static final int SOURCE_COMPONENT = 0x80C3BA84;
    public static final int SOURCE_INSTANCE_SCHEMA = 0x808032E4;
    public static final int SOURCE_METHOD = 2;
    public static final int HOST_INTERFACE_3FF7 = 0x80803FF7;
    private static final float ADMITTED_MULTIPLIER = Float.intBitsToFloat(0x3ECCCCCD);

    public record Adjustment(boolean secondaryChannel, boolean alternatePass,
                             float multiplier, float addition) {}

    public interface Scene {
        /** 5071E0 query643220(3FF7) then original interface+24 host component.
         * Null means query failure or an invalid host component. */
        Object queryHost3FF7();
        /** ED27C0 duplicate-aware list of at most16 bindings. Registration
         * can fail;5071E0 still stores the selected host's weak handle. */
        void registerED27C0(Object host, int sourceComponent, int schema, int method);
        Object weakHandle294BE0(Object host);
        Object resolveWeakHandle294C60(Object weakHandle);
        void removeED7CC0(Object host, int sourceComponent, int schema, int method);
        /** BA38E0 owneractor2C ->entity+4C ->D85E0 ->42CB/C50E70 ->0941E0.
         * Returns the actual977A component's three merged tag buffers.
         * Null means the original actor/component was absent. */
        int[] ownerPredicateTags(int originalOwnerActor2C);
    }

    private final Scene scene;
    private Object weakHost;
    public NativeSolarChildAdjustmentSource(Scene scene) { this.scene = Objects.requireNonNull(scene); }

    public void initialize() {
        Object host = scene.queryHost3FF7();
        if (host != null) {
            scene.registerED27C0(host,SOURCE_COMPONENT,SOURCE_INSTANCE_SCHEMA,SOURCE_METHOD);
            weakHost = scene.weakHandle294BE0(host);
        }
    }

    public void cleanup() {
        if (weakHost == null) return;
        Object host = scene.resolveWeakHandle294C60(weakHost);
        if (host != null) scene.removeED7CC0(host,SOURCE_COMPONENT,SOURCE_INSTANCE_SCHEMA,SOURCE_METHOD);
    }

    /** Actual event payload+48 is fourteen original tag words, not Minecraft
     * damage-category ordinals. Source4105 bytes18/19 both1 omit kind filters;
     * source F0/F1/F2 zero and E8 sentinel omit relationship/name filters. */
    public Adjustment evaluate(int[] originalEventTags, int originalOwnerActor2C) {
        requireTagWords(originalEventTags);
        float multiplier = 1.0f; // Source8630 constant1,5072E0 initial multiplier1.
        if ((originalEventTags[11] & 0x08000000) != 0 && originalOwnerActor2C != -1) {
            int[] ownerTags = scene.ownerPredicateTags(originalOwnerActor2C);
            if (ownerTags != null) {
                requireTagWords(ownerTags);
                if ((ownerTags[10] & 0x02000000) != 0 || (ownerTags[12] & 0x34000000) != 0)
                    multiplier *= ADMITTED_MULTIPLIER;
            }
        }
        // Source32E9+B0=1 multiplies, +B1=0 continues. Source F3/F4=0.
        return new Adjustment(false,false,multiplier,0.0f);
    }

    /** EDA110's selected primary pair. EDA450 ignores this source because
     * original output byte1 is zero. Caller retains original modifier order. */
    public static Adjustment aggregatePrimary(Adjustment accumulated, Adjustment next) {
        if (next.alternatePass || next.secondaryChannel) return accumulated;
        return new Adjustment(accumulated.secondaryChannel,accumulated.alternatePass,
                next.multiplier*accumulated.multiplier,next.addition+accumulated.addition);
    }

    private static void requireTagWords(int[] words) {
        Objects.requireNonNull(words);
        if (words.length != 14) throw new IllegalArgumentException("Original56-byte tag set required");
    }
}
