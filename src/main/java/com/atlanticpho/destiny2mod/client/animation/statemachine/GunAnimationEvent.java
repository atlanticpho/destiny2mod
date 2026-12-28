package com.atlanticpho.destiny2mod.client.animation.statemachine;

/**
 * 枪械动画状态机事件（对应 TACZ Lua 状态机脚本里的事件触发点）。
 * Java 事件驱动：比 Lua 更灵活、可编程，支持命运 2 特殊机制的扩展。
 */
public enum GunAnimationEvent {
    SHOOT,
    SHOOT_END,
    RELOAD_START,
    RELOAD_END,
    INSPECT,
    INSPECT_END,
    DRAW,
    PUT_AWAY,
    BOLT,
    FIRE_SELECT,
    MELEE
}
