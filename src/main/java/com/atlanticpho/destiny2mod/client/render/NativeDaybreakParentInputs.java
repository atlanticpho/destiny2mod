package com.atlanticpho.destiny2mod.client.render;

/** Original A5AA17 named export at interface5E0+20: FF04497C -> C3A1AA ->
 * 2D47 selector14 (B98D0), runtime+164. C3A1AB/selector15 is the following
 * interface's elapsed clock and does not supply FF. The getter returns zero
 * for state0 or an invalid target; otherwise it broadcasts target distance.
 *
 * MC supplies the actual server steering target distance at contact and the
 * actual parent retirement, whose unlink restores the child's original zero.
 * This explicit steering-event adapter leaves original CPU35D0A expressions,
 * particle35D10, material, geometry and particle lifetime unchanged. */
final class NativeDaybreakParentInputs {
    static float targetDistance(double now,float actualDistance,Double removed){
        if(!Double.isFinite(now)||!Float.isFinite(actualDistance)||actualDistance<0
                ||removed!=null&&!Double.isFinite(removed))throw new IllegalArgumentException("Finite Daybreak parent target distance required");
        return removed!=null&&now+1e-8>=removed?0:actualDistance;
    }
    private NativeDaybreakParentInputs(){}
}
