package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 枪械服务端 tick 处理（Phase 6）：
 * 换弹冷却（GUN_RELOAD_UNTIL）到期后由这里自动填充弹匣，不依赖下一次射击。
 * 之前换弹完成只在 tryShoot 时顺带触发，导致"换弹动画播完弹匣仍是 0"，客户端于是反复触发
 * 自动换弹动画。改成每 tick 检查后，动画结束即有弹药，循环停止。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class GunEvents {

    private GunEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack stack = sp.getMainHandItem();
        var perkState = sp.getData(com.atlanticpho.destiny2mod.perk.PlayerPerkState.PLAYER_PERK_STATE.get());
        if (!perkState.weaponId().isEmpty() && (!sp.isAlive() || !perkState.weaponId().equals(
                com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack)))) {
            if (!sp.isAlive()) com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.clear(sp);
            else com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.weaponChanged(sp);
        }
        GunItem.tickReload(sp, stack);
        // W4.2：武器 Trait 运行时状态衰减（狂暴层数过期归零；每 20 tick 检查一次）
        if ((sp.tickCount & 0xF) == 0) {
            tickPerkState(sp);
        }
    }

    /** 狂暴层数过期（未续层）归零；以一敌百目标窗口过期清空。 */
    private static void tickPerkState(ServerPlayer sp) {
        com.atlanticpho.destiny2mod.perk.PlayerPerkState state =
            sp.getData(com.atlanticpho.destiny2mod.perk.PlayerPerkState.PLAYER_PERK_STATE.get());
        if (state.rampageStacks() <= 0 && state.oneForAllTargets().isEmpty()) {
            return;
        }
        long now = sp.level().getGameTime();
        boolean changed = false;
        int rampageStacks = state.rampageStacks();
        long rampageUntil = state.rampageUntil();
        if ((rampageStacks!=0||rampageUntil!=0)&&rampageUntil<=now) {
            rampageStacks = 0;
            rampageUntil = 0L;
            changed = true;
        }
        // 一敌百目标窗口：窗口超时且一敌百未激活时清空目标集合
        java.util.List<java.util.UUID> targets = state.oneForAllTargets();
        if (!targets.isEmpty() && state.oneForAllWindowUntil() <= now && state.oneForAllUntil() <= now) {
            targets = new java.util.ArrayList<>();
            changed = true;
        }
        if (changed) {
            sp.setData(com.atlanticpho.destiny2mod.perk.PlayerPerkState.PLAYER_PERK_STATE.get(),
                new com.atlanticpho.destiny2mod.perk.PlayerPerkState(
                    rampageStacks, rampageUntil, state.killClipUntil(), state.outlawUntil(),
                    state.oneForAllUntil(), state.oneForAllWindowUntil(),
                    state.lastShotPrecision(), targets, state.weaponId(), state.killClipReadyUntil()));
        }
    }
}
