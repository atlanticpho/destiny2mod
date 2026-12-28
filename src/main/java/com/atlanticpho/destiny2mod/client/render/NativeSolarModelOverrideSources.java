package com.atlanticpho.destiny2mod.client.render;

/** Original owned6CEF; every material/parameter field retains its source identity. */
final class NativeSolarModelOverrideSources {
    private static final NativeSolarModelOverrides.Definition SOURCE=new NativeSolarModelOverrides.Definition(0x80C3A6F6,0x00000080,0x00000000,new short[]{-1,-1,-1,-1,-1,-1,-1,0,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},new short[]{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1},new int[]{0x80C3A6F1,0x80C3A6F2,0x80C3A6F3,0x80C3A6F4,0x80C3A6F5},Float.intBitsToFloat(0x40000000),0x80C3A7A6);
    static NativeSolarModelOverrides.Definition source(int resource) {
        if(resource!=0x80C3A6F6)throw new IllegalArgumentException("Unowned original6CEF");
        return SOURCE;
    }
    private NativeSolarModelOverrideSources() {}
}
