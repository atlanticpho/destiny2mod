package com.atlanticpho.destiny2mod.api.client.animation.statemachine;

/** 与 TACZ com.tacz.guns.api.client.animation.statemachine.AnimationState 逐字一致。 */
public interface AnimationState<T extends AnimationStateContext> {
    void update(T var1);

    void entryAction(T var1);

    void exitAction(T var1);

    AnimationState<T> transition(T var1, String var2);
}
