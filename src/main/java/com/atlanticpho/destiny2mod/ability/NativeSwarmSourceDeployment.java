package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.phys.Vec3;

/** Generated from C3B0D0 Work16/8492 and C30450. Count is read by
 * 1116A30; directions follow142DD80 ->8A1090, with actual zero jitter.
 * MC supplies the collision frame; no guessed fan geometry or delay. */
public final class NativeSwarmSourceDeployment {
    public static final int COUNT=9;
    public static final float INITIAL_SPEED=20f;
    private static final float INNER=Float.intBitsToFloat(0x3F5F66F3),OUTER=Float.intBitsToFloat(0x3FB2B8C2);
    public static Vec3 direction(int ordinal,Vec3 forward,Vec3 perpendicular,Vec3 second){
        if(ordinal<0||ordinal>=COUNT)throw new IllegalArgumentException("Swarm source ordinal");
        if(ordinal==4)return forward;
        int angular=ordinal<4?ordinal:ordinal-5;
        float radius=ordinal<4?INNER:OUTER;
        float angle=((angular+.5f)/4)*Float.intBitsToFloat(0x40C90FDB)-Float.intBitsToFloat(0x40490FDB);
        Vec3 axis=perpendicular.scale((float)Math.cos(angle)).add(second.scale((float)Math.sin(angle)));
        return forward.scale((float)Math.cos(radius)).add(axis.cross(forward).scale((float)Math.sin(radius))).normalize();
    }
    private NativeSwarmSourceDeployment(){}
}
