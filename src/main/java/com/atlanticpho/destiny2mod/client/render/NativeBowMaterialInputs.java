package com.atlanticpho.destiny2mod.client.render;

import java.util.Map;

/** Current 245048 native scalar getter math. MC events supply the lifecycle;
 * these presentation values never authorize a shot or advance player input. */
public final class NativeBowMaterialInputs {
    public static final class Profile {
        public boolean cancel_enabled;
        public float charge_default_seconds,hold_seconds,overdraw_seconds;
        public float cancel_charge_penalty,cancel_decay_rate,cancel_recovery_seconds;
    }
    public record Sample(int nativeState,float elapsedSeconds,float chargeSeconds) {}
    /** State3/4/5/6 boundaries follow BD03B0. The host charge duration is the
     * accepted weapon attribute/perk value; native hold/overdraw are source data. */
    public static Sample held(Profile p,float elapsed,float chargeSeconds) {
        int state=elapsed<chargeSeconds?3:elapsed<=chargeSeconds+p.hold_seconds?4:
            elapsed<=chargeSeconds+p.hold_seconds+p.overdraw_seconds?5:6;
        return new Sample(state,elapsed,chargeSeconds);
    }
    // Native getters use this exact f32 threshold, recovered from the current
    // image's RIP-relative constants, not an epsilon introduced for arrow TFX.
    private static float ratio(float numerator,float denominator) {
        return Math.abs(denominator)<Float.intBitsToFloat(0x38D1B717)?0:Math.clamp(numerator/denominator,0,1);
    }
    public static void put(Profile p,Sample sample,Map<String,float[]> values) {
        int state=sample==null?0:sample.nativeState();
        float elapsed=sample==null?0:sample.elapsedSeconds();
        float charge=sample==null?p.charge_default_seconds:sample.chargeSeconds();
        values.put("7AA347DD",NativeObjectChannels.splat(ratio(elapsed,charge)));
        values.put("8C2B3422",NativeObjectChannels.splat(state==4?ratio(elapsed-charge,p.hold_seconds):0));
        values.put("F7B1BF03",NativeObjectChannels.splat(state==6?1:state==5?ratio(elapsed-(charge+p.hold_seconds),p.overdraw_seconds):0));
        values.put("E0DE5647",NativeObjectChannels.splat(state==8?1:0));
    }
    public record CancelledSample(float remainingSeconds,float recoveredSeconds) {}
    /** MC presentation clock: preserve the source decay/recovery coefficients,
     * and carry only the portion of this frame after decay crossed zero. */
    public static CancelledSample advanceCancellation(Profile p,float remaining,float recovered,float duration,float dt) {
        if(remaining<=0)return new CancelledSample(0,recovered+dt);
        float decay=duration*p.cancel_decay_rate*dt;
        float next=Math.max(0,remaining-decay);
        if(next==0&&decay>0)recovered+=Math.max(0,dt*(1-remaining/decay));
        return new CancelledSample(next,recovered);
    }
    private NativeBowMaterialInputs() {}
}
