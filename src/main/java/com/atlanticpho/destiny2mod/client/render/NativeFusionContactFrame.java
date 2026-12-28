package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;

/** Fusion C2F942 selects 2AA1 mode1, unlike Thermite's mode0. BE4713's
 * selected branch calls 22F4C0 with contact170 and a projected incoming axis.
 * MC supplies its collision normal for contact170 and its horizontal incoming
 * forward for the second axis. This is a declared MC host interface: the
 * original contact170 writer/global302F980 producer is not claimed recovered. */
final class NativeFusionContactFrame {
    static float[] rotation(float[] incomingQuaternion,float[] mcContactNormal,NativeSolarFloatMath math) {
        var second=NativeSolarSpawnTransform.axes(incomingQuaternion).forward();
        second[2]=0;second[3]=0;
        return NativeSolarSpawnTransform.fromDirection(mcContactNormal,second,math);
    }
    private NativeFusionContactFrame(){}
}
