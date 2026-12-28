package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarChildGroupProperties;

/** Exact4003 property-port assembly for the two actual3FFC source resources. */
final class NativeSolarChildGroupGetters {
    private NativeSolarChildGroupGetters() {}
    static void bindOriginal(NativeSolarGraphOwner owner,NativeSolarChildGroupProperties.Root actualRoot) {
        int component=actualRoot.component4020().componentTag;
        for(int mode=0;mode<3;mode++) {
            int actualMode=mode;
            owner.properties().bindOriginalComponentGetter(component,3024+mode*32,0x1724420,()->{
                var value=NativeSolarChildGroupProperties.readOriginal1724420(actualRoot,actualMode);
                return new NativeSolarMcActorGraphBridge.Sample(value.value(),value.keepPolling());
            });
        }
    }
}
