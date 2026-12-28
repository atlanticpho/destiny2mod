package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.phys.Vec3;

/** MC host inputs for the recovered Solar glide kernel. The world gravity,
 * 20 Hz step and one source distance unit per block remain explicit adapters. */
public final class WarlockGlideBinding {
    public static NativeWarlockGlidePhysics.Step step(NativeWarlockGlidePhysics.Parameters parameters,
                            NativeWarlockSuperMovement.Tuning tuning,Vec3 blocksPerTick,
            int forward,int left,float yaw,double heightGain,float previousGravityScale,
            double gravityPerTick,boolean catchFirstStep) {
        double size=Math.max(1,Math.hypot(forward,left));
        double heading=Math.toRadians(yaw)+Math.PI/2;
        return NativeWarlockGlidePhysics.step(parameters,tuning,blocksPerTick.x*20,blocksPerTick.z*20,blocksPerTick.y*20,
            heading,forward/size,-left/size,Vec3.ZERO,.05f,(float)heightGain,previousGravityScale,
            (float)(gravityPerTick*400),1,1,catchFirstStep);
    }
    private WarlockGlideBinding(){}
}
