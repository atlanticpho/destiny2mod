package com.atlanticpho.destiny2mod.combat;

/** Current native barrel +1318 writer and +D60 rate curve. This is separate
 * from the independent additive rotor animation's half-life clock. */
public final class SourceSpinUpMath {
    public static class Profile {
        public int schema;
        public String kind,source_channel;
        public boolean native_producer_recovered,native_max_rate_recovered;
        public float rise_seconds,fall_scale,rate_threshold,base_rate_per_second,max_rate_per_second;
        public float[][] rpm_spline_constants;
    }
    public static float advance(Profile profile,float fraction,float seconds,boolean firingPhase){
        if(!Float.isFinite(fraction)||!Float.isFinite(seconds)||seconds<0)throw new IllegalArgumentException("Native spin clock");
        // 006EE150: the rise and fall branches perform these divisions in
        // this order, then clamp the persistent scalar to [0,1].
        return Math.clamp(firingPhase?fraction+seconds/profile.rise_seconds:
            fraction-seconds/(profile.rise_seconds/profile.fall_scale),0f,1f);
    }
    public static float rateFraction(Profile profile,float fraction){
        if(!Float.isFinite(fraction))throw new IllegalArgumentException("Nonfinite source spin fraction");
        float x=Math.clamp(fraction,0f,1f);int bits=0;var c=profile.rpm_spline_constants;
        // The native Spline4 masks polynomial lanes and XOR-reduces their
        // float bits. A reassociated sum is not equivalent at boundaries.
        for(int i=0;i<4;i++)if((x>=c[4][i])!=(i<3&&x>=c[4][i+1])){
            float polynomial=(c[0][i]*x+c[1][i])*(x*x)+(c[2][i]*x+c[3][i]);
            bits^=Float.floatToRawIntBits(polynomial);
        }
        float result=Math.clamp(Float.intBitsToFloat(bits),0f,1f);
        if(!Float.isFinite(result))throw new IllegalArgumentException("Nonfinite source spin curve");
        return profile.rate_threshold>result?0:result;
    }
    public static float ratePerSecond(Profile profile,float fraction){
        float amount=rateFraction(profile,fraction);
        return (profile.max_rate_per_second-profile.base_rate_per_second)*amount+profile.base_rate_per_second;
    }
    private SourceSpinUpMath(){}
}
