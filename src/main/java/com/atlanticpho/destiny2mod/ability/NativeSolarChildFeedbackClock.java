package com.atlanticpho.destiny2mod.ability;

/** A71D/A6CF authored feedback clocks and A722 direction. Unregistered. */
public final class NativeSolarChildFeedbackClock {
    private NativeSolarChildFeedbackClock() {}

    public interface SourceMath extends NativeSolarChildFeedbackCurves.SourceMath {
        float squareRoot(float value);
        float arcCosine(float value);
        float sine(float value);
        float cosine(float value);
    }
    public record Vector(float x, float y, float z) {}
    public record Direction(float x, float y, float angle, int randomState) {}
    public record BankRandom(float seed, float sign, int randomState) {}
    public record Row(int bank31D8, int vector31C2, int channels31D3, int direction31C7) {}

    /** Both source31DE lists use two mutually exclusive modes0/1 and flags2. */
    public static Row row(int feedback, float actual1743780Output1C) {
        boolean first = NativeSolarTerminalFeedback.originalRowState(actual1743780Output1C);
        return switch (feedback) {
            case 0x80c3a71d -> new Row(0x80c3a818, first ? 0x80c3a81a : 0x80c3a81b,
                    0x80c3a819, 0x80c3a722);
            case 0x80c3a6cf -> new Row(0x80c3a6d1, first ? 0x80c3a6d2 : 0x80c3a6d3,
                    0x80c3a6d0, -1);
            default -> throw new IllegalArgumentException("Unknown original child31DE");
        };
    }

    public static long bankDurationTicks(int tag, int bank, float callerScale) {
        return NativeSolarGrenadePhaseClock.toSourceTicks(bankDuration(tag, bank)*callerScale);
    }
    private static float bankDuration(int tag, int bank) {
        if (bank < 0 || bank > 1) throw new IllegalArgumentException("Original bank");
        return switch (tag) {
            case 0x80c3a818 -> bank == 0 ? 0.5f : 1.0f;
            case 0x80c3a6d1 -> bank == 0 ? 0.0f : 0.2f;
            default -> throw new IllegalArgumentException("Unknown original child31D8");
        };
    }

    /** Call only when A03060 constructs an eligible bank/channel candidate.
     * Seed draw precedes replacement admission; sign draw follows admission. */
    public static BankRandom bankRandom(int tag, int bank, int originalRandomState,
                                         boolean actualReplacementAdmitted) {
        bankDuration(tag, bank);
        int state = originalRandomState*1664525+1013904223;
        float seed = (float)(state >>> 16)*Float.intBitsToFloat(0x37800080);
        float sign = 1.0f;
        if (actualReplacementAdmitted && tag == 0x80c3a818 && bank == 1) {
            state = state*1664525+1013904223;
            if (state < 0) sign = -1.0f;
        }
        return new BankRandom(seed, sign, state);
    }

    /** A059E0/A05530 scalar stage after BankClock admission. The explicit
     * directionChannel is used only by source A818 bank0 mode2. Mode0 bank1
     * in both resources bypasses the axis-angle projection branch. */
    public static float bankValue(int tag, int bank, int channel, float normalizedTime,
                                  float seed, float callerStrength, float sign,
                                  float actualContextScale, float actualCategoryGain,
                                  float actualSettingGain0, float directionChannel, SourceMath math) {
        bankDuration(tag, bank);
        if (channel < 0 || channel > 2) throw new IllegalArgumentException("Original channel");
        int base = (bank == 0 ? 0x18 : 0x200)+channel*0xa0;
        float frequency = NativeSolarChildFeedbackCurves.sample(tag,base+0x68,normalizedTime,seed,math).x();
        float phase = frequency*0.5f*normalizedTime;
        phase -= (float)Math.floor(phase+0.5f);
        phase = Math.abs(phase+phase);
        float wave = NativeSolarChildFeedbackCurves.sample(tag,base,phase,seed,math).x();
        float envelope = NativeSolarChildFeedbackCurves.sample(tag,base+0x30,normalizedTime,seed,math).x();
        float amplitude = tag == 0x80c3a818 ? (bank == 0 ? 0.5f : 0.6f)
                : bank == 0 ? 0.0f : channel == 0 ? 0.3f : 0.5f;
        float value = envelope*amplitude;
        value *= wave; value *= callerStrength; value *= sign; value *= actualContextScale;
        if (bank == 1) value *= Float.intBitsToFloat(0x3c8efa35);
        value *= actualCategoryGain; value *= actualSettingGain0;
        if (tag == 0x80c3a818 && bank == 0) value *= directionChannel;
        return value;
    }

    public static float fourChannelValue(int tag, int channel, float elapsed,
                                         float actualDurationScale, float actualStrengthScale,
                                         float actualCategoryGain, float actualSettingGain1) {
        float duration = channelDuration(tag,channel)*actualDurationScale;
        var time = NativeSolarFeedbackClock.fourChannelTime(elapsed,duration,false);
        if (!time.admitted()) return 0.0f;
        float gain = actualSettingGain1*actualCategoryGain;
        gain *= actualStrengthScale;
        return NativeSolarChildFeedbackCurves.sample(tag,0x10+channel*0x38,time.normalized(),0).x()*gain;
    }
    public static float fourChannelLifetime(int tag, float actualState8) {
        return channelDuration(tag,0)*actualState8; // source max of all four
    }
    private static float channelDuration(int tag, int channel) {
        if (channel < 0 || channel > 3) throw new IllegalArgumentException("Original channel");
        return switch (tag) {
            case 0x80c3a819 -> channel < 2 ? 1.0f : 0.0f;
            case 0x80c3a6d0 -> channel == 0 ? 0.18f : channel == 1 ? 0.12f : 0.0f;
            default -> throw new IllegalArgumentException("Unknown original child31D3");
        };
    }

    public static long vectorDurationTicks(int tag, int curve, float scale) {
        if (curve < 0 || curve > 1) throw new IllegalArgumentException("Original31C2 curve");
        float duration = switch (tag) {
            case 0x80c3a81a -> curve == 0 ? 1.1f : 2.0f;
            case 0x80c3a81b -> curve == 0 ? 1.2f : 2.0f;
            case 0x80c3a6d2, 0x80c3a6d3 -> curve == 0 ? 0.5f : 0.0001f;
            default -> throw new IllegalArgumentException("Unknown original child31C2");
        };
        return NativeSolarGrenadePhaseClock.toSourceTicks(duration*scale);
    }

    /** A722+50=0 selects reserved slot0, without the optional slots1..7 scan. */
    public static int directionalSlot() { return 0; }

    /** A722 modeC3: recipient0DE8E0 position minus actual origin45E3E0 position.
     * Missing origin uses the original canonical vector through an explicit
     * bridge. modeD1 uses normal59E780 and orientation0DED80, not world axes. */
    public static Direction directionalEnqueue(Vector recipientPosition, Vector originPosition,
                                               Vector canonicalWhenOriginAbsent,
                                               boolean originalLocalActorValid,
                                               Vector planeNormal59E780, Vector forward0DED80,
                                               int originalRandomState, SourceMath math) {
        return directionalEnqueue(Float.intBitsToFloat(0xbdb2b8c2),Float.intBitsToFloat(0x3db2b8c2),
                recipientPosition,originPosition,canonicalWhenOriginAbsent,originalLocalActorValid,
                planeNormal59E780,forward0DED80,originalRandomState,math);
    }
    /** Shared actual E89C10 mode3/1 consumer, preserving each definition's angle range. */
    public static Direction directionalEnqueue(float originalMinimumAngle,float originalMaximumAngle,
                                               Vector recipientPosition,Vector originPosition,
                                               Vector canonicalWhenOriginAbsent,boolean originalLocalActorValid,
                                               Vector planeNormal59E780,Vector forward0DED80,
                                               int originalRandomState,SourceMath math) {
        if (recipientPosition == null || originPosition == null && canonicalWhenOriginAbsent == null || math == null)
            throw new IllegalArgumentException("Original direction source required");
        Vector direction = originPosition == null ? canonicalWhenOriginAbsent
                : subtract(recipientPosition,originPosition);
        int state = originalRandomState*1664525+1013904223;
        float minimum = originalMinimumAngle;
        float maximum = originalMaximumAngle;
        float randomAngle = (float)(state >>> 16)*Float.intBitsToFloat(0x37800080);
        randomAngle *= maximum-minimum;
        randomAngle += minimum;
        float orientation = 0.0f;
        if (originalLocalActorValid) {
            if (planeNormal59E780 == null || forward0DED80 == null)
                throw new IllegalArgumentException("Original local actor plane/orientation required");
            Vector projected = cross(planeNormal59E780,cross(direction,planeNormal59E780));
            float square = (projected.x*projected.x+projected.y*projected.y)+projected.z*projected.z;
            float length = math.squareRoot(square);
            if (!(Float.intBitsToFloat(0x38d1b717) > Math.abs(length))) {
                projected = multiply(projected,1.0f/length);
            } else length = 0.0f;
            if (length != 0.0f) {
                projected = negate(projected);
                orientation = angle13EAEB0(projected,forward0DED80,math);
                Vector side = cross(planeNormal59E780,forward0DED80);
                float signDot = (side.y*projected.y+side.x*projected.x)+side.z*projected.z;
                if (signDot < 0.0f) orientation = -orientation;
            }
        }
        float angle = randomAngle+orientation;
        // E89EB5->C52580 is sin; E89EC9->C52570 is cos then sign XOR.
        return new Direction(-math.cosine(angle),math.sine(angle),angle,state);
    }

    /** 13EAEB0's stable half-angle expression; preserve its f32 sequence. */
    private static float angle13EAEB0(Vector a, Vector b, SourceMath math) {
        float aa = (a.x*a.x+a.y*a.y)+a.z*a.z;
        float bb = (b.x*b.x+b.y*b.y)+b.z*b.z;
        float product = bb*aa;
        if (product == 0.0f) return 0.0f;
        float dot = (a.x*b.x+a.y*b.y)+a.z*b.z;
        float value = ((dot+dot)*dot)/product-1.0f;
        value = value+1.0f >= 0.0f ? value : -1.0f;
        value = value-1.0f < 0.0f ? value : 1.0f;
        value = value+1.0f >= 0.0f ? value : -1.0f;
        value = value-1.0f < 0.0f ? value : 1.0f;
        float halfAngle = math.arcCosine(value)*0.5f;
        return dot < 0.0f ? Float.intBitsToFloat(0x40490fdb)-halfAngle : halfAngle;
    }
    public static float directionalValue(float elapsed, float state18, float state14,
                                         float actualCallerScale, float actualSetting2,
                                         float originalChunkWeight) {
        var time = NativeSolarFeedbackClock.directionalCurveTime(elapsed,0.5f*state18,false);
        if (!time.admitted()) return 0.0f;
        float value = state14*NativeSolarChildFeedbackCurves.sample(0x80c3a722,0x18,time.normalized(),0).x();
        value *= actualCallerScale;
        value *= actualSetting2;
        return value*originalChunkWeight;
    }
    private static Vector subtract(Vector a, Vector b) { return new Vector(a.x-b.x,a.y-b.y,a.z-b.z); }
    private static Vector multiply(Vector a, float f) { return new Vector(a.x*f,a.y*f,a.z*f); }
    private static Vector negate(Vector a) { return new Vector(-a.x,-a.y,-a.z); }
    private static Vector cross(Vector a, Vector b) {
        return new Vector(a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x);
    }
}
