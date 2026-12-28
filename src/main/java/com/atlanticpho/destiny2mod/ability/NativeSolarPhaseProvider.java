package com.atlanticpho.destiny2mod.ability;

/**
 * Unregistered source selection for Solar Grenade 2216698406, build 245048.
 * Evidence: solar_attachment_modifiers_contract_20261013_run2.
 *
 * <p>668E60 binds nested364D+1B8 to the main component's 368B state at+D20.
 * Reset668B70 calls660130 to put the authored365B reference in state+180,
 * then applies the original configuration modifiers throughB040C0.
 * Runtime resource handles and the final modifier result are caller inputs;
 * source file IDs must never stand in for native runtime handles.</p>
 */
public final class NativeSolarPhaseProvider {
    public static final int DEFAULT_PROVIDER_SCHEMA = 0x8080365B;
    public static final int SELECTOR_PROVIDER_SCHEMA = 0x8080365E;
    public static final int RUNTIME_STATE_SCHEMA = 0x8080368B;

    /** Original16-byte resource reference; the offset is relative to its resolved resource. */
    public record Reference(int runtimeHandle, int schema, long relativeOffset) {
        public boolean present() {
            return runtimeHandle != -1;
        }
    }

    private NativeSolarPhaseProvider() {}

    /**
     * 65EEB0: a resolved368B state with a present+180 reference wins.
     * The caller resolves nested+1B8 before supplying its state+180 value.
     */
    public static Reference selectProvider(Reference resolvedState180, Reference authored200) {
        return resolvedState180 != null && resolvedState180.present()
                ? resolvedState180 : authored200;
    }

    /**
     * 664740: after the original365E type predicate and row resolution, use
     * its non-null expression pointer; otherwise preserve65EEB0's provider.
     * A missing selected expression is represented by null, not a fabricated
     * default row. The original signed row index remains external input.
     */
    public static Reference selectRateExpression(boolean admittedSelector365E,
            Reference selectedExpression, Reference provider) {
        return admittedSelector365E && selectedExpression != null ? selectedExpression : provider;
    }
}
