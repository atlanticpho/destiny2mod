package com.atlanticpho.destiny2mod.ability;

import java.util.Objects;

/** Original1724420 modes0/1/2 for C31069/C31163, using the live40E0 storage.
 * The source4004+38 index is0; neighboring+34 is1. Unregistered. */
public final class NativeSolarChildGroupProperties {
    private static final float EPSILON=Float.intBitsToFloat(0x38D1B717);
    private static final float WINDOW_SCALE=Float.intBitsToFloat(0x3C23D70A);
    public record Sample(NativeSolarNamedGraph.Vec4 value,boolean keepPolling) {}

    public static final class Root {
        private final NativeSolarChildEntityLifecycle.State component;
        private final NativeSolarChildRecovery.State group;
        private Root originalParent10;
        public Root(NativeSolarChildEntityLifecycle.State actual4020,NativeSolarChildRecovery.State actual40e0) {
            NativeSolarChildEntityLifecycle.sourceDefaultRule(actual4020.componentTag);
            component=actual4020;group=Objects.requireNonNull(actual40e0);
        }
        /** Actual component-root+10 relation. It is independent of the entity's3C parent. */
        public void storeOriginalParent10(Root actualParent) {
            for(Root p=actualParent;p!=null;p=p.originalParent10)
                if(p==this)throw new IllegalArgumentException("Cyclic original3FFC root relation");
            originalParent10=actualParent;
        }
        public NativeSolarChildRecovery.State group40e0() { return group; }
        public NativeSolarChildEntityLifecycle.State component4020() { return component; }
    }
    private NativeSolarChildGroupProperties() {}

    /** Actual literal runtime40E0 and decoded430-array initial value, before later source callbacks. */
    public static NativeSolarChildRecovery.State sourceRuntime(int componentTag) {
        NativeSolarChildEntityLifecycle.sourceDefaultRule(componentTag);
        var windows=new NativeSolarChildDamageWindows.Window[4];
        for(int index=0;index<4;index++)windows[index]=new NativeSolarChildDamageWindows.Window(0,0,0,0);
        return new NativeSolarChildRecovery.State(1,1,1,-1L,-1L,0,false,false,false,windows);
    }

    public static Sample readOriginal1724420(Root actualRoot,int mode) {
        if(mode<0||mode>2)throw new IllegalArgumentException("Only the three frozen4004 modes are owned");
        Root root=Objects.requireNonNull(actualRoot);
        while(root.originalParent10!=null)root=root.originalParent10;
        var state=root.group;
        float numerator,denominator;
        boolean polling;
        if(mode==0) {
            // Both sources have no rule678 rows: ED10A0 selects the literal688 fallback.
            if(root.component.selectedRule928!=-1)
                throw new IllegalStateException("No frozen3FEB rule exists for this selected index");
            var rule=NativeSolarChildEntityLifecycle.sourceDefaultRule(root.component.componentTag);
            float threshold=rule.value44()/100.0f;
            boolean clamp=rule.byte42()||EPSILON>=state.current; //855AA0(false)->855AE0
            //855EC0: default2136 flags1, sourcegroupkind4, multiplier40E1+14=1.
            //These two frozen sources own no2136 override rows, so no settings multiplier is selected.
            if(clamp&&threshold+EPSILON>state.replicaValue98) {
                float cap=(root.component.strength470*1.0f)*threshold;
                float authoritative=state.current*(root.component.strength470*1.0f);
                numerator=authoritative-cap>=0.0f?cap:authoritative;
            } else numerator=state.replicaValue98*(root.component.strength470*1.0f);
            denominator=root.component.strength470*1.0f;
            polling=false;
        } else {
            var window=state.windows[mode==1?1:0];
            numerator=window.value();
            denominator=WINDOW_SCALE; //855A00 reads original40E1+38, not strength470.
            polling=window.decayTicks!=0; //the -1 sentinel also requests polling.
        }
        // All six source4004 rows have flags3D=1: normalized, no inversion.
        float value=Math.abs(denominator)-EPSILON>=0.0f?numerator/denominator:0.0f;
        return new Sample(NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value)),polling);
    }
}
