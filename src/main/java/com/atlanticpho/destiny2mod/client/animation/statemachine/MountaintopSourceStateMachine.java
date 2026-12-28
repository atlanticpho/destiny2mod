package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.AnimationController;

/** Compatibility ID for existing gun packs; playback uses the shared source player. */
public final class MountaintopSourceStateMachine extends NativeSourceStateMachine {
    static final String DEFAULT_PROFILE="destiny2_gunpack:mountaintop";
    public MountaintopSourceStateMachine(AnimationController controller) {
        super(controller,DEFAULT_PROFILE);
    }
}
