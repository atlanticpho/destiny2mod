package com.atlanticpho.destiny2mod.client.render;

import java.util.Set;

/** The six additional original D860 particle declarations. Loading declarations
 * never enables a Work or supplies its inputs. W30 still requires its actual
 * system_camera_distance publisher; no empty required-input list is invented. */
final class NativeFistsStartExtraLayerSources {
    static final Set<Integer> WORKS=Set.of(11,12,25,26,27,30);
    static Set<Integer> requiredChannels(int work){if(!WORKS.contains(work))throw new IllegalArgumentException("Foreign original Fists extra Work");return work==30?Set.of(0x3557489A):Set.of();}
    private NativeFistsStartExtraLayerSources(){}
}
