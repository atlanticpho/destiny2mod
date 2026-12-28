package com.atlanticpho.destiny2mod.client.render;

/** Actual17 owned sequence literal lifecycle fields; source-only. */
final class NativeSolarSequenceLifecycleSources {
    static NativeSolarSequenceLifecycle.Source source(int originalSequence) {
        return switch (originalSequence) {
            case 0x80C3474F -> new NativeSolarSequenceLifecycle.Source(0x80C3474F,0,0,0,-1,5,8);
            case 0x80C35721 -> new NativeSolarSequenceLifecycle.Source(0x80C35721,0,0,0,-1,4,8);
            case 0x80C3576A -> new NativeSolarSequenceLifecycle.Source(0x80C3576A,0,0,0,-1,6,15);
            case 0x80C333C1 -> new NativeSolarSequenceLifecycle.Source(0x80C333C1,0,0,0,-1,4,9);
            case 0x80C3474C -> new NativeSolarSequenceLifecycle.Source(0x80C3474C,0,0,0,-1,1,8);
            case 0x80C359DC -> new NativeSolarSequenceLifecycle.Source(0x80C359DC,0,0,0,-1,6,11);
            case 0x80C31066 -> new NativeSolarSequenceLifecycle.Source(0x80C31066,0,0,0,-1,1,9);
            case 0x80C357D6 -> new NativeSolarSequenceLifecycle.Source(0x80C357D6,0,0,0,-1,4,9);
            case 0x80A5B717 -> new NativeSolarSequenceLifecycle.Source(0x80A5B717,0,0,0,-1,4,11);
            case 0x80A5B715 -> new NativeSolarSequenceLifecycle.Source(0x80A5B715,0,0,0,-1,1,9);
            case 0x80C3106B -> new NativeSolarSequenceLifecycle.Source(0x80C3106B,0,0,0,-1,4,9);
            case 0x80C3109E -> new NativeSolarSequenceLifecycle.Source(0x80C3109E,0,0,0,-1,4,9);
            case 0x80C33EC1 -> new NativeSolarSequenceLifecycle.Source(0x80C33EC1,0,0,0,-1,2,9);
            case 0x80C33EC2 -> new NativeSolarSequenceLifecycle.Source(0x80C33EC2,0,0,0,-1,1,9);
            case 0x80C310A7 -> new NativeSolarSequenceLifecycle.Source(0x80C310A7,0,0,0,-1,4,9);
            case 0x80C3115E -> new NativeSolarSequenceLifecycle.Source(0x80C3115E,0,0,0,-1,7,9);
            case 0x80D8D8FC -> new NativeSolarSequenceLifecycle.Source(0x80D8D8FC,0,0,0,-1,5,11);
            default -> throw new IllegalArgumentException("Unowned original sequence");
        };
    }
    private NativeSolarSequenceLifecycleSources() {}
}
