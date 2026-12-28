package com.atlanticpho.destiny2mod.api.event.common;

import net.neoforged.bus.api.Event;

/**
 * 与 TACZ com.tacz.guns.api.event.common.KubeJSGunEventPoster 一致（1.21.1 适配：Event 基类）。
 * KubeJS 事件桥接接口。项目无 KubeJS 依赖时保持空实现；
 * 后续接入 KubeJS 的插件（对应 TACZ TimelessKubeJSPlugin）在此转发事件给 KubeJS。
 */
public interface KubeJSGunEventPoster<E extends Event> {
    default void postEventToKubeJS(E event) {
    }

    default void postClientEventToKubeJS(E event) {
    }

    default void postServerEventToKubeJS(E event) {
    }
}
