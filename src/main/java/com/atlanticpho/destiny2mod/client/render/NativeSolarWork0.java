package com.atlanticpho.destiny2mod.client.render;

/** Original 91D7 work: source owner clocks and parent completion, no kind callbacks. */
final class NativeSolarWork0 {
    private NativeSolarWork0() {}

    static NativeSolarSequenceOwner.Callbacks callbacks(NativeSolarWorkClock.SourceDefinition source) {
        if (source == null || source.kind() != 0)
            throw new IllegalArgumentException("Original kind 0 work definition required");
        // 032AA5A0 is the PE zero-filled table row; none of the 80 original
        // 10F0340 registrations targets kind 0. It is not a snapshot fallback.
        return NativeSolarSequenceOwner.Callbacks.NONE;
    }
}
