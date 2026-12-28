package com.atlanticpho.destiny2mod.client.animation;

import java.util.List;

/** MC palm mount, not recovered Guardian IK. Imported weapon locators can
 * move independently of the wrist. Keep original arm/socket rotations and
 * mount the mesh grip root at the existing ten-pixel MC palm center.
 * Server contact sweeps use the same mc_palm_grip_v1 adaptation. */
public final class SourceSwordGrip {
    static final List<GuardianMotionClips.Frame> PALM=List.of(new GuardianMotionClips.Frame(0,0,0,0));
    private SourceSwordGrip() { }
}
