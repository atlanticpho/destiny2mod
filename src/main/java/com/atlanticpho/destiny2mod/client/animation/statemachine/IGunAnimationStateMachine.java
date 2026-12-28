package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.AnimationController;

/**
 * 枪械动画状态机接口（Java 事件驱动，替代 TACZ Lua 状态机）。
 * 状态机负责：事件 → 状态转移 → 播放对应 ObjectAnimation（通过 AnimationController）。
 * 动画插值/过渡/混合仍由 TACZ 移植的 AnimationController/ObjectAnimationRunner 处理。
 */
public interface IGunAnimationStateMachine {
    /** 绑定动画控制器（加载枪械动画后调用）。 */
    void init(AnimationController controller);

    /** 处理枪械操作事件（射击/换弹/检视/切枪等）。 */
    void onEvent(GunAnimationEvent event);

    /** 每帧更新（驱动动画播完回待机等逻辑；子类可在此实现命运 2 特殊机制）。 */
    void update();

    /** 复位到初始状态。 */
    void reset();

    /** 当前状态名。 */
    String getCurrentState();
}
