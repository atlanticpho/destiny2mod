package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import java.util.HashMap;
import java.util.Map;

/**
 * 枪械动画状态机抽象基类。
 * 提供：状态转移表（当前状态 + 事件 → 目标状态）、进入/退出状态回调、每帧更新。
 * 子类通过 onEnterState 播放动画，通过 onUpdate 实现特殊机制（如 spin up 逐帧加速）。
 */
public abstract class AbstractGunStateMachine implements IGunAnimationStateMachine {
    public static final String IDLE = "idle";

    protected AnimationController controller;
    protected String currentState = IDLE;
    /** 转移表：currentState → (event → targetState)。空值表示不转移。 */
    protected final Map<String, Map<GunAnimationEvent, String>> transitions = new HashMap<>();

    @Override
    public void init(AnimationController controller) {
        this.controller = controller;
        this.reset();
    }

    @Override
    public void reset() {
        this.transition(IDLE);
    }

    @Override
    public String getCurrentState() {
        return this.currentState;
    }

    @Override
    public void onEvent(GunAnimationEvent event) {
        Map<GunAnimationEvent, String> table = this.transitions.get(this.currentState);
        if (table == null) {
            return;
        }
        String target = table.get(event);
        if (target != null && !target.equals(this.currentState)) {
            this.transition(target);
        }
    }

    /** 执行状态转移（同状态忽略；触发 onExitState/onEnterState）。 */
    protected void transition(String state) {
        if (state == null || state.equals(this.currentState)) {
            return;
        }
        this.onExitState(this.currentState);
        this.currentState = state;
        this.onEnterState(state);
    }

    /** 进入状态：子类实现，通常调用 controller.runAnimation(动画名, PlayType, 过渡)。 */
    protected abstract void onEnterState(String state);

    /** 退出状态：子类可选实现。 */
    protected void onExitState(String state) {
    }

    @Override
    public void update() {
        this.onUpdate();
    }

    /** 每帧更新：子类实现（播放完回待机、spin up 等）。 */
    protected abstract void onUpdate();
}
