package com.atlanticpho.destiny2mod.client.render;

/** SK2999 1226B20: view 2 requires bit 0, iron-sight view 3 requires bit 2.
 * Only the local first-person gun receives this filter. Missing metadata retains
 * legacy behavior; this never unhides a part hidden by animation or equipment.
 */
public final class NativePartVisibility {
    private NativePartVisibility() {}

    public static boolean visible(Integer flags, boolean localFirstPerson, boolean ironSight) {
        return flags == null || !localFirstPerson || (flags & (ironSight ? 4 : 1)) != 0;
    }
}
