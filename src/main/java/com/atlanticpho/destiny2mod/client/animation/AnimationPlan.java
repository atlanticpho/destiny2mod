package com.atlanticpho.destiny2mod.client.animation;

import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.api.client.animation.AnimationPlan 逐字一致。 */
public class AnimationPlan {
    public final String animationName;
    @Nullable
    public final ObjectAnimation.PlayType playType;
    public final float transitionTimeS;

    public AnimationPlan(String animationName, ObjectAnimation.PlayType playType, float transitionTimeS) {
        this.animationName = animationName;
        this.playType = playType;
        this.transitionTimeS = transitionTimeS;
    }
}
