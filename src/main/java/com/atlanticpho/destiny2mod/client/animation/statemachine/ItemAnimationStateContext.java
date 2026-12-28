package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateContext;

/** 与 TACZ com.tacz.guns.client.animation.statemachine.ItemAnimationStateContext 逐字一致。 */
public class ItemAnimationStateContext extends AnimationStateContext {
    private float putAwayTime = 0.0f;

    public float getPutAwayTime() {
        return this.putAwayTime;
    }

    public void setPutAwayTime(float putAwayTime) {
        this.putAwayTime = putAwayTime;
    }
}
