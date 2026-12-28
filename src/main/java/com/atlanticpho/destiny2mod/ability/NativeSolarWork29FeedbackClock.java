package com.atlanticpho.destiny2mod.ability;

import java.util.List;

/** Original A64A/BAE4/C553 feedback rows and their independently authored clocks. Unregistered. */
public final class NativeSolarWork29FeedbackClock {
    public record Row(int originalOffset,int mode,int bank31D8,int vector31C2,int channels31D3,
                      int direction31C7,int receiver18,int receiver19) {}
    private NativeSolarWork29FeedbackClock() {}
    /** Mode2 is unconditional. BAE4/C553 can dispatch BOTH authored rows. */
    public static List<Row> rows(int tag,float actual1743780Output1C) {
        boolean state=NativeSolarTerminalFeedback.originalRowState(actual1743780Output1C);
        return switch(tag) {
            case 0x80C3A64A -> List.of(new Row(state?160:196,state?0:1,0x80C3A818,-1,0x80C3A819,-1,1,0));
            case 0x80C3BAE4 -> state
                    ?List.of(new Row(160,2,0x80C3A6D4,-1,0x80C3A6D6,-1,1,0))
                    :List.of(new Row(160,2,0x80C3A6D4,-1,0x80C3A6D6,-1,1,0),second());
            case 0x80C3C553 -> state
                    ?List.of(new Row(160,2,0x80C3A6D4,-1,0x80C3A6D0,-1,0,0))
                    :List.of(new Row(160,2,0x80C3A6D4,-1,0x80C3A6D0,-1,0,0),second());
            default -> throw new IllegalArgumentException("Unknown original Work29 feedback resource");
        };
    }
    private static Row second() { return new Row(196,1,0x80C3A6D4,0x80C3A5AE,0x80C3A6D6,0x80C3A6D5,1,0); }
    public static long bankDurationTicks(float durationScale) {
        return NativeSolarGrenadePhaseClock.toSourceTicks(0.5f*durationScale);
    }
    /** A6D4 has no optional sign draws; the mandatory candidate seed is drawn before replacement. */
    public static NativeSolarChildFeedbackClock.BankRandom bankRandom(int originalRandomState) {
        int state=originalRandomState*1664525+1013904223;
        return new NativeSolarChildFeedbackClock.BankRandom((float)(state>>>16)*Float.intBitsToFloat(0x37800080),1.0f,state);
    }
    public static float bankValue(int bank,int channel,float time,float seed,float callerStrength,
            float actualContextScale,float categoryGain,float settingGain,float[] actualDirection30,
            NativeSolarFloatMath math) {
        if(bank<0||bank>1||channel<0||channel>2||actualDirection30.length!=4)throw new IllegalArgumentException();
        int base=(bank==0?0x18:0x200)+channel*0xA0;
        float frequency=NativeSolarWork29FeedbackCurves.sample(0x80C3A6D4,base+0x68,time,seed,math).x();
        float phase=frequency*0.5f*time;phase-=(float)Math.floor(phase+0.5f);phase=Math.abs(phase+phase);
        float wave=NativeSolarWork29FeedbackCurves.sample(0x80C3A6D4,base,phase,seed,math).x();
        float envelope=NativeSolarWork29FeedbackCurves.sample(0x80C3A6D4,base+0x30,time,seed,math).x();
        float amplitude=bank==0?(channel==0?0.5f:channel==1?0.75f:0.0f):(channel==1?0.4f:0.75f);
        float value=envelope*amplitude;value*=wave;value*=callerStrength;value*=1.0f;value*=actualContextScale;
        if(bank==1)value*=Float.intBitsToFloat(0x3C8EFA35);
        value*=categoryGain;value*=settingGain;
        return projectBankChannel(2,bank,channel,value,actualDirection30,math);
    }
    /** The unsigned projection selector belongs to each bank of the 31D8 source.
     * B93B27 (translation) and B9360E/B936D1 (rotation) both bypass projection
     * for selectors 0 and 1. B936DE also bypasses the third rotation axis. */
    public static float projectBankChannel(int mode,int bank,int channel,float value,float[] direction,NativeSolarFloatMath math) {
        if(mode<=1)return value;
        return bank==0?value*direction[channel]:projectOriginalA05530(channel,value,direction,math);
    }
    /** A05530 mode2, including its untouched third channel and pitch/yaw output ordering. */
    public static float projectOriginalA05530(int channel,float angle,float[] direction,NativeSolarFloatMath math) {
        if(channel==2)return angle;
        float square=(direction[1]*direction[1]+direction[0]*direction[0])+direction[2]*direction[2];
        float reciprocal=reciprocal(square,math);
        float length=reciprocal==Float.POSITIVE_INFINITY?0.0f:reciprocal*square;
        if(channel==0)angle*=length;
        else {
            float clamped=length+1.0f>=0.0f?length:-1.0f;clamped=clamped-1.0f<0.0f?clamped:1.0f;
            float cosine=math.cosine(math.arcSine(clamped));
            float negative=cosine*-1.0f;
            float magnitude=cosine>negative?cosine:negative;
            angle*=1.0f-magnitude;
        }
        if(!(Float.intBitsToFloat(0x322BCC76)<square))return angle;
        float[] axis=new float[3];for(int i=0;i<3;i++)axis[i]=reciprocal==Float.POSITIVE_INFINITY?0.0f:direction[i]*reciprocal;
        float cosine=math.cosine(angle),sine=math.sine(angle);
        float[] value={1,0,0},rotated=new float[3];
        float dot=(axis[1]*value[1]+axis[0]*value[0])+axis[2]*value[2];
        for(int i=0;i<3;i++) {
            int next=(i+1)%3,last=(i+2)%3;
            float parallel=(1.0f-cosine)*axis[i];parallel=dot*parallel;
            float base=parallel+cosine*value[i];
            float reverseCross=axis[last]*value[next]-axis[next]*value[last];
            rotated[i]=base-reverseCross*sine;
        }
        if(channel==1)return math.arcTangent2(rotated[1],rotated[0]);
        float horizontal=rotated[1]*rotated[1]+rotated[0]*rotated[0];
        horizontal+=0.0f;
        float inverse=reciprocal(horizontal,math);
        float horizontalLength=inverse==Float.POSITIVE_INFINITY?0.0f:inverse*horizontal;
        return math.arcTangent2(-rotated[2],horizontalLength);
    }
    private static float reciprocal(float square,NativeSolarFloatMath math) {
        float estimate=math.reciprocalSqrtEstimate(square);
        float half=0.5f*square;float product=estimate*estimate;product*=half;
        float value=(0.5f-product)*estimate+estimate;
        return Float.isNaN(value)?estimate:value;
    }
    public static float fourChannelLifetime(float actualState8) { return 0.45f*actualState8; }
    public static float fourChannelValue(int channel,float elapsed,float durationScale,float strengthScale,
            float categoryGain,float settingGain1) {
        if(channel<0||channel>3)throw new IllegalArgumentException();
        float duration=(channel==0?0.4f:channel==1?0.45f:0.0f)*durationScale;
        var time=NativeSolarFeedbackClock.fourChannelTime(elapsed,duration,false);
        if(!time.admitted())return 0.0f;
        float gain=settingGain1*categoryGain;gain*=strengthScale;
        return NativeSolarWork29FeedbackCurves.sample(0x80C3A6D6,0x10+channel*0x38,time.normalized(),0).x()*gain;
    }
    public static long vectorDurationTicks(int curve,float scale) {
        if(curve<0||curve>1)throw new IllegalArgumentException();
        return NativeSolarGrenadePhaseClock.toSourceTicks((curve==0?1.0f:2.0f)*scale);
    }
    /** A6D5 source mode3/1 shares the exact consumer with A722, with its own ±1 degree range. */
    public static NativeSolarChildFeedbackClock.Direction directionalEnqueue(
            NativeSolarChildFeedbackClock.Vector recipient,NativeSolarChildFeedbackClock.Vector origin,
            NativeSolarChildFeedbackClock.Vector canonical,boolean actualLocalActorValid,
            NativeSolarChildFeedbackClock.Vector normal,NativeSolarChildFeedbackClock.Vector forward,
            int originalRandomState,NativeSolarFloatMath math) {
        return NativeSolarChildFeedbackClock.directionalEnqueue(Float.intBitsToFloat(0xBC8EFA35),Float.intBitsToFloat(0x3C8EFA35),
                recipient,origin,canonical,actualLocalActorValid,normal,forward,originalRandomState,math);
    }
    public static float directionalValue(float elapsed,float state18,float state14,float callerScale,float setting2,float chunkWeight) {
        var time=NativeSolarFeedbackClock.directionalCurveTime(elapsed,0.0f*state18,false);
        if(!time.admitted())return 0.0f;
        float value=state14*NativeSolarWork29FeedbackCurves.sample(0x80C3A6D5,0x18,time.normalized(),0).x();
        value*=callerScale;value*=setting2;return value*chunkWeight;
    }
}
