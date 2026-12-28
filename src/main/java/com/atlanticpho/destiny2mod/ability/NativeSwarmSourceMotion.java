package com.atlanticpho.destiny2mod.ability;

/** Generated from C30451 by prepare_swarm_continuation.py motion.
 * Source SHA256 3e4128843c15198c6f5cc2c90a35397f32c3998faff877d2c9e23640aca6bdf0.
 * B7CA0: a0=age,30=distance,d0=446FE0; extra90=speed(active160).
 * B9F20: 1C0 rad/s, min(angle,rate*strength*delta), then1042620. */
public final class NativeSwarmSourceMotion {
    public static final float TURN_RADIANS_PER_SECOND=Float.intBitsToFloat(0x41490FDB);
    public static final float MAX_SPEED_CHANGE=Float.intBitsToFloat(0x40400000);
    public static float age(float input){return sat(input);}
    public static float distance(float input){return (Float.intBitsToFloat(0x3F000000)+(Float.intBitsToFloat(0x3F800000)-Float.intBitsToFloat(0x3F000000))*sat(((Float.intBitsToFloat(0xC0000000)*sat(sat(((input*Float.intBitsToFloat(0xBEAAAA9F))+Float.intBitsToFloat(0x3FD55558))))+Float.intBitsToFloat(0x40400000))*(sat(sat(((input*Float.intBitsToFloat(0xBEAAAA9F))+Float.intBitsToFloat(0x3FD55558))))*sat(sat(((input*Float.intBitsToFloat(0xBEAAAA9F))+Float.intBitsToFloat(0x3FD55558)))))+(Float.intBitsToFloat(0x00000000)*sat(sat(((input*Float.intBitsToFloat(0xBEAAAA9F))+Float.intBitsToFloat(0x3FD55558))))+Float.intBitsToFloat(0x00000000)))));}
    public static float turnScale(float input){return (Float.intBitsToFloat(0x3ECCCCCD)+(Float.intBitsToFloat(0x3F800000)-Float.intBitsToFloat(0x3ECCCCCD))*sat(((Float.intBitsToFloat(0x00000000)*sat(input)+Float.intBitsToFloat(0x00000000))*(sat(input)*sat(input))+(Float.intBitsToFloat(0x3F800000)*sat(input)+Float.intBitsToFloat(0x00000000)))));}
    public static float clock(float input){return sat(input);}
    public static float speed(float input){return (Float.intBitsToFloat(0x41200000)*sat(((Float.intBitsToFloat(0xBF333333)*sat(sat(input))+Float.intBitsToFloat(0x40533333))*(sat(sat(input))*sat(sat(input)))+(Float.intBitsToFloat(0xC0000000)*sat(sat(input))+Float.intBitsToFloat(0x3ECCCCCD)))));}
    private static float sat(float x){return Math.min(Math.max(x,0f),1f);}
    private NativeSwarmSourceMotion(){}
}
