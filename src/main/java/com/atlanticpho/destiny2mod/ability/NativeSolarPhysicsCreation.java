package com.atlanticpho.destiny2mod.ability;

/** Original916A preinitialization264C90 and its optional8621 creation payload. */
public final class NativeSolarPhysicsCreation {
    private NativeSolarPhysicsCreation() {}

    public static final class Payload {
        public boolean flag10, flag11, flag12;
        public byte byte13;
        public float[] linear20, angular30;

        /** Preserve the actual CD28B0-created payload defaults before Work16 overwrites three fields. */
        public Payload(boolean original10, boolean original11, boolean original12, byte original13,
                       float[] original20, float[] original30) {
            flag10=original10;flag11=original11;flag12=original12;byte13=original13;
            linear20=vector(original20);angular30=vector(original30);
        }
        public Payload copy() { return new Payload(flag10,flag11,flag12,byte13,linear20,angular30); }
        public void work16(float[] value20, boolean value12, float[] value30) {
            float[] linear=vector(value20),angular=vector(value30);
            linear20=linear;flag12=value12;angular30=angular;
        }
    }

    public record Context(int originalFilter296, int parentPhysics258, int creation64,
                          boolean creation54, int scene0C, float actualSourceScale) {}

    public static final class State {
        public float[] linear1A0, angular1B0;
        public int flags288, byte2B1;
        public boolean moving290;
        public int parent254, filter258, creation278, scene25C, filter296, byte28F;
        public long weak270, weak2A0, pointer2A8;
        public float scalar260, scale264, scalar268;
        public boolean initialized28A;
        public int byte2B0;

        public State(float[] sourceLinear, float[] sourceAngular, int sourceFlags288,
                     boolean sourceMoving290, int sourceByte2B1) {
            linear1A0=vector(sourceLinear);angular1B0=vector(sourceAngular);
            flags288=sourceFlags288&255;moving290=sourceMoving290;byte2B1=sourceByte2B1&255;
        }
    }

    /** Actual parent lookup and scene ID are caller-owned; no source snapshot BSS is used. */
    public static State initialize(State state, Context context, Payload optionalPayload) {
        state.weak270=-1L;state.filter296=context.originalFilter296()&65535;
        state.initialized28A=true;
        state.filter258=context.parentPhysics258()==-1 ? state.filter296 : context.parentPhysics258();
        state.parent254=-1;state.creation278=context.creation64();
        state.flags288=(state.flags288|1)&~2;
        if(context.creation54())state.flags288|=2;
        state.scalar260=1.0f;state.scene25C=context.scene0C();
        state.pointer2A8=0;state.weak2A0=-1L;state.byte28F=255;
        float scale=context.actualSourceScale();
        //264F62..264F93: literal218C2E8=1,218C2E0=3A83126F; strictepsilon comparison.
        float difference=Float.intBitsToFloat(Float.floatToRawIntBits(scale-1.0f)&0x7FFFFFFF);
        state.scale264=(scale==1.0f||Float.intBitsToFloat(0x3A83126F)>difference)?1.0f:scale;
        state.scalar268=1.0f;
        if(optionalPayload!=null) {
            state.flags288=(state.flags288&~0x18)|(optionalPayload.flag11?0x10:0)|(optionalPayload.flag12?8:0);
            state.linear1A0=vector(optionalPayload.linear20);state.angular1B0=vector(optionalPayload.angular30);
            state.byte2B1=optionalPayload.byte13&255;state.moving290=optionalPayload.flag10;
        }
        if(!state.moving290) {
            float linear=squared(state.linear1A0),angular=squared(state.angular1B0);
            //302F930 original initializer: float4 bits322BCC76. Unordered comparisons also set290.
            float epsilon=Float.intBitsToFloat(0x322BCC76);
            state.byte2B0=0;
            state.moving290=!(absolute(linear)<=epsilon&&absolute(angular)<=epsilon);
        }
        return state;
    }

    private static float squared(float[] v) { return (v[1]*v[1]+v[0]*v[0])+v[2]*v[2]; }
    private static float absolute(float v) {
        float negative=0.0f-v,positive=negative*-1.0f;
        return negative>positive?negative:positive; //SSE MAX returns its second operand on unordered/equal.
    }
    private static float[] vector(float[] value) {
        if(value.length!=4)throw new IllegalArgumentException("Original float4 required");
        return value.clone();
    }
}
