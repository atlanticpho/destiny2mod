package com.atlanticpho.destiny2mod.client.animation;

import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.api.client.animation.AnimationListenerSupplier 逐字一致。 */
public interface AnimationListenerSupplier {
    @Nullable
    AnimationListener supplyListeners(String nodeName, ObjectAnimationChannel.ChannelType type);
}
