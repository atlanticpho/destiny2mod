package com.atlanticpho.destiny2mod.client.render;

/** Actual owned6A48 declaration; no runtime or formula is evaluated by the generator. */
final class NativeSolarWork39LifecycleSources {
    private NativeSolarWork39LifecycleSources() {}
    private static final NativeSolarWork39Lifecycle.Definition SOURCE =
            new NativeSolarWork39Lifecycle.Definition(0x80C357D6,2,19776,0x80A5AD20,1,new float[4]);
    static NativeSolarWork39Lifecycle.Definition require(int sequence,int index) {
        if(sequence!=SOURCE.sequence()||index!=SOURCE.workIndex())throw new IllegalArgumentException("Unknown original Work39");
        return SOURCE;
    }
}
