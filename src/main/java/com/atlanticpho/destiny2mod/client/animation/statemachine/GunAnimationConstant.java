package com.atlanticpho.destiny2mod.client.animation.statemachine;

/** 与 TACZ com.tacz.guns.client.animation.statemachine.GunAnimationConstant 逐字一致；另含自定义状态机输入。 */
public class GunAnimationConstant {
    public static final String INPUT_BOLT = "bolt"; // TACZ 原版为 "blot"（拼写错误），本地 trigger("bolt") 与之匹配
    public static final String INPUT_DRAW = "draw";
    public static final String INPUT_PUT_AWAY = "put_away";
    public static final String INPUT_FIRE_SELECT = "fire_select";
    public static final String INPUT_INSPECT = "inspect";
    public static final String INPUT_BAYONET_MUZZLE = "bayonet_muzzle";
    public static final String INPUT_BAYONET_STOCK = "bayonet_stock";
    public static final String INPUT_BAYONET_PUSH = "bayonet_push";
    public static final String INPUT_RELOAD = "reload";
    public static final String INPUT_CANCEL_RELOAD = "cancel_reload";
    public static final String INPUT_SHOOT = "shoot";
    public static final String INPUT_WALK = "walk";
    public static final String INPUT_RUN = "run";
    public static final String INPUT_IDLE = "idle";
    // sweetbusiness_state_machine.lua 专属输入（转管机枪状态机）
    public static final String INPUT_BOLT_CAUGHT = "bolt_caught";
    public static final String INPUT_STOP_SHOOT = "stop_shoot";
    public static final String INPUT_OVER_HEAT = "over_heat";

    /**
     * 各状态的「退出」信号，参照 TACZ Lua 的 INPUT_INSPECT_RETREAT 命名习惯。
     * 必须与移动的 {@link #INPUT_IDLE} 区分开：INPUT_IDLE 由 GunAnimationStateMachineDriver
     * 每 tick 按玩家移动状态触发，若换弹/检视也监听它，会被移动信号误触发而提前退出。
     */
    public static final String INPUT_INSPECT_RETREAT = "inspect_retreat";
    public static final String INPUT_RELOAD_RETREAT = "reload_retreat";
}
