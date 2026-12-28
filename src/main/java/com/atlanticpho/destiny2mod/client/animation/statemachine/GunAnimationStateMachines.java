package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import com.google.gson.JsonObject;

/**
 * 显示配置 state_machine 路径 → Java 动画状态机 注册表（Lua 裁剪后的替代分发）。
 * 未注册的路径回退 DefaultGunAnimationStateMachine（标准 rifle）。
 */
public final class GunAnimationStateMachines {
    private record Entry(Function<AnimationController,AnimationStateMachine<GunAnimationStateContext>> create,
                         Function<String,String> nativeProfile) {}
    private static final Map<String,Entry> REGISTRY=new HashMap<>();
    static {
        REGISTRY.put("destiny2_gunpack:source_sword_state_machine",new Entry(SourceSwordStateMachine::new,null));
        REGISTRY.put("destiny2_gunpack:mountaintop_source_state_machine",new Entry(MountaintopSourceStateMachine::new,
            profile->profile==null?MountaintopSourceStateMachine.DEFAULT_PROFILE:profile));
        REGISTRY.put("destiny2_gunpack:native_source_state_machine",new Entry(NativeSourceStateMachine::new,
            Function.identity()));
        REGISTRY.put("destiny2_gunpack:native_weapon_state_machine",new Entry(NativeWeaponGunAnimationStateMachine::new,null));
        REGISTRY.put("destiny2_gunpack:sweetbusiness_state_machine",new Entry(SweetbusinessGunAnimationStateMachine::new,null));
        REGISTRY.put("destiny2_gunpack:mindbendersambition_state_machine",new Entry(MindbenderGunAnimationStateMachine::new,null));
    }
    public static String nativeProfileReference(String stateMachineLocation,JsonObject params){
        var value=params==null?null:params.get("native_profile");
        return profileName(stateMachineLocation,value!=null&&value.isJsonPrimitive()&&value.getAsJsonPrimitive().isString()?value.getAsString():null);
    }
    static String profileName(String location,String configured){
        var entry=REGISTRY.get(location);
        return entry==null||entry.nativeProfile==null?null:entry.nativeProfile.apply(configured);
    }

    private GunAnimationStateMachines() {
    }

    /** 按显示配置的 state_machine 路径创建状态机；未注册回退默认（rifle）。 */
    public static AnimationStateMachine<GunAnimationStateContext> create(String stateMachineLocation, AnimationController controller) {
        Entry entry=stateMachineLocation!=null?REGISTRY.get(stateMachineLocation):null;
        AnimationStateMachine<GunAnimationStateContext> stateMachine =
            entry!=null?entry.create.apply(controller):new DefaultGunAnimationStateMachine(controller);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[AnimSM] {} -> {}",
            stateMachineLocation, stateMachine.getClass().getSimpleName());
        return stateMachine;
    }
}
