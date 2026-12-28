package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationConstant;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 状态机驱动：替代 TACZ LocalPlayerDraw/LocalPlayerShoot 等 gameplay 类中对状态机的调用。
 * 每 tick：检测切枪（重新初始化并 trigger draw），刷新当前枪械与 partialTicks，并调用 visualUpdate。
 * 收枪由 LocalPlayerDraw 使用上一把武器快照处理；驱动只解除旧装备的状态机。
 */
public final class GunAnimationStateMachineDriver {
    private record HeldGun(ResourceLocation id, int slot, String instance) { }
    private static final Map<UUID, HeldGun> CURRENT_GUN = new HashMap<>();
    private static final Map<UUID, AnimationStateMachine<GunAnimationStateContext>> LAST_STATE_MACHINE = new HashMap<>();
    /** 上一次触发的移动输入，用于做边沿触发（只在状态变化时 trigger，避免每 tick 刷屏）。 */
    private static final Map<UUID, String> LAST_MOVEMENT_INPUT = new HashMap<>();
    private static final Map<UUID, GunAnimationStateContext> LAST_MOVEMENT_CONTEXT = new HashMap<>();
    private static LocalPlayer owner;

    private GunAnimationStateMachineDriver() {
    }

    /**
     * 依据玩家移动状态判定移动输入。
     * TACZ 原版由 Java 侧每 tick 触发 INPUT_RUN / INPUT_WALK / INPUT_IDLE，
     * Lua 的 movement_track_states.idle 只负责接收，不负责触发。
     */
    private static String currentMovementInput(LocalPlayer player) {
        if(com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(player))return GunAnimationConstant.INPUT_IDLE;
        var delta = player.getDeltaMovement();
        double horizontalSpeedSq = delta.x * delta.x + delta.z * delta.z;
        if (horizontalSpeedSq <= 1.0e-6 || !player.onGround()) {
            return GunAnimationConstant.INPUT_IDLE;
        }
        return player.isSprinting() ? GunAnimationConstant.INPUT_RUN : GunAnimationConstant.INPUT_WALK;
    }

    private static void resetOwner(LocalPlayer player) {
        LAST_STATE_MACHINE.values().forEach(GunAnimationStateMachineDriver::detach);
        CURRENT_GUN.clear();
        LAST_STATE_MACHINE.clear();
        LAST_MOVEMENT_INPUT.clear();
        LAST_MOVEMENT_CONTEXT.clear();
        owner = player;
    }

    public static void tick(LocalPlayer player) {
        if (owner != player) resetOwner(player);
        ItemStack stack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(stack);
        HeldGun current = iGun == null ? null : new HeldGun(iGun.getGunId(stack), player.getInventory().selected,
            com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack));
        HeldGun previous = CURRENT_GUN.get(player.getUUID());
        boolean switched = !Objects.equals(previous, current);
        if (switched) {
            LAST_MOVEMENT_INPUT.remove(player.getUUID());
            LAST_MOVEMENT_CONTEXT.remove(player.getUUID());
            detach(LAST_STATE_MACHINE.remove(player.getUUID()));
            if (current == null) CURRENT_GUN.remove(player.getUUID());
            else CURRENT_GUN.put(player.getUUID(), current);
        }
        if (iGun == null) {
            LAST_MOVEMENT_CONTEXT.remove(player.getUUID());
            return;
        }
        TimelessAPI.getGunDisplay(stack).ifPresent(display -> {
            AnimationStateMachine<GunAnimationStateContext> stateMachine = display.getAnimationStateMachine();
            var oldMachine = LAST_STATE_MACHINE.put(player.getUUID(), stateMachine);
            if (oldMachine != stateMachine) detach(oldMachine);
            GunAnimationStateContext context = stateMachine.getContext();
            if (context == null || !stateMachine.isInitialized()) {
                context = GunAnimationStateContext.takeForDraw();
                stateMachine.setContext(context);
                // 必须先设置当前枪械（iGun 等），再 initialize()——initialize 会触发状态 entryAction，
                // 其中 isOverHeat()/getAmmoCount() 等需要 iGun，否则 NPE。
                context.setCurrentGunItem(stack);
                stateMachine.initialize();
                stateMachine.trigger(GunAnimationConstant.INPUT_DRAW);
            } else {
                context.setCurrentGunItem(stack);
                if (switched) {
                    stateMachine.trigger(GunAnimationConstant.INPUT_DRAW);
                }
            }
            context.setPartialTicks(1.0f);
            com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.weaponTick(player, stateMachine);
            // 移动输入：边沿触发，只在 跑/走/静止 之间切换时才 trigger
            String movementInput = currentMovementInput(player);
            boolean contextChanged = LAST_MOVEMENT_CONTEXT.put(player.getUUID(), context) != context;
            if (!Objects.equals(LAST_MOVEMENT_INPUT.put(player.getUUID(), movementInput), movementInput) || contextChanged) {
                stateMachine.trigger(movementInput);
            }
            stateMachine.visualUpdate();
        });
    }

    private static void detach(AnimationStateMachine<GunAnimationStateContext> stateMachine) {
        if (stateMachine == null) return;
        if (stateMachine.isInitialized()) stateMachine.exit();
        var context = stateMachine.getContext();
        if (context != null) {
            for (int track : context.getTrackArray()) stateMachine.getAnimationController().removeAnimation(track);
        }
        // Do not synthesize put_away here: menu PICKUP can already have reduced
        // the context's ItemStack to count zero. LocalPlayerDraw owns that action
        // and supplies a detached snapshot at ClientTick.Post.
    }
    public static void releaseWorld(Object world){if(owner!=null&&owner.level()==world)resetOwner(null);}
}
