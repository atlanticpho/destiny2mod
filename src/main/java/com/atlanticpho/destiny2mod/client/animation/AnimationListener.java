package com.atlanticpho.destiny2mod.client.animation;

/** 与 TACZ com.tacz.guns.api.client.animation.AnimationListener 逐字一致。 */
public interface AnimationListener {
    void update(float[] var1, boolean var2);

    float[] initialValue();

    ObjectAnimationChannel.ChannelType getType();
}
