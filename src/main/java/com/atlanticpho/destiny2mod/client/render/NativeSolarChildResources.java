package com.atlanticpho.destiny2mod.client.render;

/** Frozen Work16/29 CD2DC0 inputs all resolve directly to9AD8; no DEA100 random branch. */
final class NativeSolarChildResources {
    private NativeSolarChildResources() {}
    static int originalWrapper(NativeSolarWork16.Reference reference) {
        if(reference.directTag()!=-1) {
            int tag=reference.directTag();
            return tag;
        }
        if((reference.flags()&255)!=0||reference.hash64()==0L)return -1;
        if(reference.hash64()==0x3496B1E69EDE0000L)return 0x80C3A65F;
        if(reference.hash64()==0x5F7793CC5AC00000L)return 0x80C3BA86;
        if(reference.hash64()==0x6A9555DB8AC00000L)return 0x80C3BA83;
        if(reference.hash64()==0x75ECB26B49A70000L)return 0x80D93275;
        if(reference.hash64()==0x7F4AE012C2380000L)return 0x80C304C9;
        if(reference.hash64()==0x87A0AB403C6A0000L)return 0x80C3BA57;
        if(reference.hash64()==0xADBE39385EF50000L)return 0x80A5AD9E;
        if(reference.hash64()==0xD10F5C40A60D0000L)return 0x80C3BA42;
        if(reference.hash64()==0xEBA0F0BB66D20000L)return 0x80C3BA81;
        throw new IllegalArgumentException("Child reference is outside the frozen Solar resource closure");
    }
}
