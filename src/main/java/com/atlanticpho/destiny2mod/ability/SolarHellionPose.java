package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Converted from 245298 80C3CAD8 W0 and 80C3CBF1. Keep the transient
 * launch pose separate from the camera-relative companion controller. */
public final class SolarHellionPose {
    private SolarHellionPose() {}

    static Vec3 spawn(Entity owner) {
        return owner.position().add(Vec3.directionFromRotation(0,owner.getYRot())
                .scale(NativeSkillMetric.blocks(0.899999976f))).add(0,NativeSkillMetric.blocks(1.75f),0);
    }

    // 80C3CAF3 +3600 reads 8629BFE6. MC uses this left-side base in both
    // views. Selection of +3504 (301A9289), animation blends and orbit inputs
    // in the source controller remain unresolved.
    public static Vec3 follow(Entity owner,float partial,float sinceShot) {
        float yaw=owner.getViewYRot(partial), pitch=owner.getViewXRot(partial);
        var forward=Vec3.directionFromRotation(pitch,yaw);
        var left=Vec3.directionFromRotation(0,yaw-90);
        var up=forward.cross(left);
        float x=1f,z=0.150000006f;
        if(sinceShot>=0 && sinceShot<1) {
            x+=-0.300000012f*spline(FORWARD,sinceShot);
            z+=-0.150000006f*spline(UP,sinceShot);
        }
        return owner.getEyePosition(partial).add(forward.scale(NativeSkillMetric.blocks(x)))
                .add(left.scale(NativeSkillMetric.blocks(0.610000014f))).add(up.scale(NativeSkillMetric.blocks(z)));
    }

    // CBBB W0 writes one second of linear progress to 04BD67A4. Both
    // op46 curves have finite sorted knots and operate on a broadcast X.
    private static float spline(float[][] c,float t) {
        int half=t>=c[9][0]?4:0;
        float[] knots=c[8+half/4];
        int i=3;
        while(i>0 && t<knots[i])i--;
        return (c[half][i]*t+c[half+1][i])*(t*t)+(c[half+2][i]*t+c[half+3][i]);
    }
    // 995E970A and 995E9708 feed X and Z of 6CFB9BC2.
    private static final float[][] FORWARD={
        {1753.20227f, 1.47286999f, 11.5001755f, -0.739051998f},
        {-485.695007f, -6.581707f, -12.6661758f, 2.93884301f},
        {41.3749962f, 1.46691096f, 2.63144493f, -3.9666059f},
        {0f, 0.916127026f, 0.847696006f, 1.77216101f},
        {-0.691576004f, 0.847716987f, 0f, 0f},
        {2.72031403f, -1.75579798f, 0f, 0f},
        {-3.71818495f, 0.62579298f, 0f, 0f},
        {1.68910694f, 0.282288015f, 0f, 0f},
        {0f, 0.117962003f, 0.220866993f, 0.446276009f},
        {0.696187019f, 0.94609803f, 1f, 1f}
    };
    private static final float[][] UP={
        {418.01947f, 5.93726683f, 2.93979597f, -0.73169899f},
        {-167.97995f, -8.70877647f, -3.17459893f, 2.74917603f},
        {22.4666672f, 2.02410793f, -0.705015004f, -3.83132911f},
        {0f, 0.870877981f, 1.27682304f, 1.81306601f},
        {0.0459749997f, 0f, 0f, 0f},
        {0.568970025f, 0f, 0f, 0f},
        {-1.78747594f, 0f, 0f, 0f},
        {1.17251599f, 0f, 0f, 0f},
        {0f, 0.136729002f, 0.338158995f, 0.601935983f},
        {0.913672984f, 1f, 1f, 1f}
    };
}
