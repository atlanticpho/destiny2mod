package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.util.Objects;

/** Original9479 time-rate state and10E7FC0/10D39A0 consumers. Unregistered. */
final class NativeSolarSequenceTime {
    static final class Record {
        float baseline0,endpoint10;
        long stamp8;
        Record(float actualBaseline0,long actualStamp8,float actualEndpoint10) {
            baseline0=actualBaseline0;stamp8=actualStamp8;endpoint10=actualEndpoint10;
        }
    }
    record Branch(float ratioSeconds,float minimum,float maximum,float smoothing) {}
    record Parameters(float errorThreshold0,Branch beforeEndpoint4,Branch afterEndpoint14) {}
    /** Actual348 interface and360 weak identity, resolved by DECF0/2339C0. */
    interface Binding {
        boolean originalWeak360Live();
        Record original233D80();
        Parameters original233B40();
        boolean original2339C0();
        void original6D1AD0();
        void originalEBAD10();
    }
    private final NativeSolarFloatMath math;
    private Binding binding;
    private float rate378,target37C;
    private boolean initialized;
    NativeSolarSequenceTime(float originalRate378,float originalTarget37C,NativeSolarFloatMath actualMath) {
        rate378=originalRate378;target37C=originalTarget37C;math=Objects.requireNonNull(actualMath);
    }
    /**10EE680 writes1.0 after the actual optional DECF0 query, independently of the BIN template. */
    void initializeOriginal10EE680(Binding actualBindingOrNull) {
        if(initialized)throw new IllegalStateException("Original sequence time initialized twice");
        binding=actualBindingOrNull;rate378=1.0f;target37C=1.0f;initialized=true;
    }
    void storeOriginalBinding348(Binding actualBindingOrNull) { binding=actualBindingOrNull; }
    float originalRate378() { return rate378; }
    float originalTarget37C() { return target37C; }

    long original10E7FC0(long actualDeltaTicks,long actualElapsed90,long actualNow141B2A0,
                        boolean actualActorBitset32A3680,int actualActiveGroups,int actualActiveWorks,
                        boolean originalFlag382Bit5) {
        if(!initialized)throw new IllegalStateException("Original time postinitializer has not run");
        if(binding!=null&&binding.originalWeak360Live()) {
            Record state=Objects.requireNonNull(binding.original233D80());
            if(actualActorBitset32A3680) {
                state.baseline0=seconds(actualElapsed90);binding.original6D1AD0();
            } else {
                Parameters source=Objects.requireNonNull(binding.original233B40());
                //The original queries360 again before2339C0; retain its live weak admission.
                if(binding.originalWeak360Live()&&binding.original2339C0()) {
                    float value=state.baseline0;
                    if(!(value>0.0f)||((actualActiveGroups>0||actualActiveWorks>0)&&!originalFlag382Bit5))value=0.0f;
                    state.endpoint10=value;binding.originalEBAD10();
                }
                target37C=1.0f;
                Branch branch=state.endpoint10>seconds(actualElapsed90)?source.beforeEndpoint4():source.afterEndpoint14();
                if(state.stamp8!=-1L) {
                    float difference=seconds(actualNow141B2A0-state.stamp8)*rate378;
                    difference=difference+state.baseline0;difference=difference-seconds(actualElapsed90);
                    float magnitude=Float.intBitsToFloat(Float.floatToRawIntBits(difference)&0x7fffffff);
                    float ratio=1.0f;
                    if(magnitude>source.errorThreshold0()) {
                        //Immutable219FC04 is0.0001; this is not a bootstrap global value.
                        if(Float.intBitsToFloat(0x38D1B717)>branch.ratioSeconds())
                            ratio=0.0f<=difference?branch.maximum():branch.minimum();
                        else {
                            ratio=magnitude/branch.ratioSeconds();ratio=ratio+1.0f;
                            if(0.0f>difference)ratio=1.0f/ratio;
                        }
                    }
                    float lowerDifference=ratio-branch.minimum();
                    if(!(lowerDifference>=0.0f))ratio=branch.minimum();
                    float upperDifference=ratio-branch.maximum();
                    target37C=upperDifference>=0.0f?branch.maximum():ratio;
                }
                float exponent=seconds(actualDeltaTicks)*-1.0f;
                exponent=exponent*branch.smoothing();
                float weight=math.exponential(exponent);
                float difference=rate378-target37C;
                rate378=weight*difference;rate378=rate378+target37C;
            }
        }
        return NativeSolarGrenadePhaseClock.toSourceTicks(seconds(actualDeltaTicks)*rate378);
    }
    private static float seconds(long originalTicks) { return NativeSolarWorkClock.ticksToSeconds(originalTicks); }
}
