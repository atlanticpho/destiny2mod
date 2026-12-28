package com.atlanticpho.destiny2mod.client.animation.statemachine;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 枪械动画状态机注册表（对应 TACZ GunModelTypeManager 的注册模式）。
 * 每把枪可通过 gun display 或代码注册自定义状态机，支持命运 2 特殊机制。
 */
public final class GunStateMachineRegistry {
    public static final String DEFAULT_TYPE = "default";
    private static final Map<String, Supplier<IGunAnimationStateMachine>> REGISTRY = new HashMap<>();

    public static synchronized void register(String typeName, Supplier<IGunAnimationStateMachine> supplier) {
        REGISTRY.put(typeName, supplier);
    }

    public static synchronized IGunAnimationStateMachine getStateMachine(String typeName) {
        Supplier<IGunAnimationStateMachine> supplier = REGISTRY.getOrDefault(typeName, REGISTRY.get(DEFAULT_TYPE));
        if (supplier == null) {
            return new DefaultGunStateMachine();
        }
        return supplier.get();
    }

    public static synchronized void registerDefault() {
        REGISTRY.put(DEFAULT_TYPE, DefaultGunStateMachine::new);
    }
}
