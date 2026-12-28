package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.ghost.GhostRequest;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Coordinates native weapon clips with the original Ghost joint rig; authors no arm poses. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class GhostFirstPerson {
    private static LocalPlayer owner;
    private static AnimationStateMachine<GunAnimationStateContext> machine;
    private static GunAnimationStateContext context;
    private static boolean stowed, recallRequested;
    private static int slot = -1;
    private static double hideAt, readyAt;
    private record Playback(int track, com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner runner) {}
    private static Playback holster, draw;

    private static Playback action(AnimationStateMachine<GunAnimationStateContext> state, String name) {
        boolean nativeSource = state instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
        for (int track : state.getContext().getTrackArray()) {
            var runner = state.getAnimationController().getAnimation(track);
            if (runner == null) continue;
            while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
            if (runner.getAnimation().name.equals(name) || nativeSource && track == state.getContext().getTrack(0, 0))
                return new Playback(track, runner);
        }
        return null;
    }

    private static boolean playing(Playback playback) {
        if (playback == null || machine == null) return false;
        var runner = machine.getAnimationController().getAnimation(playback.track());
        if (runner == null) return false;
        while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
        return runner == playback.runner() && !runner.isHolding() && !runner.isStopped();
    }

    public static boolean navigationActive() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isAlive() || mc.player.isSpectator()) return false;
        var ghost = GhostClient.ownGhost();
        return ghost != null && ghost.phase() != GhostEntity.RECALLING;
    }

    private static double now(float partial) {
        var mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime() + (double) partial;
    }

    /** Called after the gun driver initializes/contextualizes the actual equipped model. */
    public static void weaponTick(LocalPlayer player, AnimationStateMachine<GunAnimationStateContext> current) {
        if (owner != player) { reset(); owner = player; }
        boolean next = navigationActive() || GhostHands.blocksWeapon();
        boolean changed = machine != current || context != current.getContext() || slot != player.getInventory().selected;
        if (next && (!stowed || changed)) {
            var putAway = current.getAnimationController().getPrototype("put_away");
            if (putAway != null) current.getContext().setPutAwayTime(putAway.getMaxEndTimeS());
            current.trigger("put_away");
            holster = action(current, "put_away"); draw = null;
            hideAt = now(0) + duration(current, "put_away");
            readyAt = 0;
        } else if (!next && stowed) {
            current.trigger("draw");
            draw = action(current, "draw"); holster = null;
            readyAt = now(0) + duration(current, "draw");
        } else if (!next && changed) { readyAt = 0; draw = holster = null; }
        stowed = next; machine = current; context = current.getContext(); slot = player.getInventory().selected;
    }

    /** The normal weapon switch queues a delayed draw, which must not undo navigation. */
    public static boolean scheduledDraw(LocalPlayer player, AnimationStateMachine<GunAnimationStateContext> current) {
        if (Minecraft.getInstance().player != player || !navigationActive() && !GhostHands.blocksWeapon()) return false;
        weaponTick(player,current);
        return true;
    }

    private static double duration(AnimationStateMachine<GunAnimationStateContext> state, String clip) {
        var animation = state.getAnimationController().getPrototype(clip);
        // Source selectors expose hash-named clips rather than the adapter action name.
        if (state instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine) {
            var runner = state.getAnimationController().getAnimation(0);
            if (runner != null) {
                while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
                animation = runner.getAnimation();
            }
        }
        return animation == null ? 0 : Math.max(0, animation.getMaxEndTimeS() * 20);
    }

    /** While stowed, a combat request recalls exactly once and waits for the draw clip. */
    public static boolean interceptGunInput(boolean combat) {
        var mc = Minecraft.getInstance();
        if (owner != null && owner != mc.player) reset();
        if (navigationActive()) {
            if (combat && !recallRequested) {
                recallRequested = true;
                NetworkHandler.sendToServer(new GhostRequest(GhostRequest.RECALL));
            }
            return true;
        }
        recallRequested = false;
        // A tick-order-independent barrier: the driver must start draw before input resumes.
        // Track completion includes the state machine's transition blend. Game ticks
        // alone can finish earlier than this wall-clock-driven animation.
        return stowed || now(0) < readyAt || playing(draw);
    }

    public static boolean hidesHands(float partial) {
        if (!navigationActive() && !GhostHands.blocksWeapon()) return false;
        var mc = Minecraft.getInstance();
        boolean gun = mc.player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.api.item.IGun;
        return !gun || owner == mc.player && stowed && now(partial) >= hideAt && !playing(holster);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (hidesHands(event.getPartialTick())) { event.setCanceled(true); GhostHands.render(event); }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interaction(InputEvent.InteractionKeyMappingTriggered event) {
        if (navigationActive()) {
            interceptGunInput(true);
            event.setCanceled(true); event.setSwingHand(false);
        }
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Pre event) {
        var mc = Minecraft.getInstance();
        if (owner != null && (owner != mc.player || !owner.isAlive() || owner.isSpectator())) reset();
        // A gun may be replaced by an ordinary item while the projection is out.
        if (mc.player != null && !(mc.player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.api.item.IGun)) {
            stowed = false; machine = null; context = null; slot = -1; readyAt = hideAt = 0;
            draw = holster = null;
        }
        if (!navigationActive()) recallRequested = false;
        GhostHands.tick();
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { reset(); }
    private static void reset() {
        GhostHands.reset();
        owner = null; machine = null; context = null; slot = -1; stowed = recallRequested = false; hideAt = readyAt = 0;
        draw = holster = null;
    }
    private GhostFirstPerson() {}
}
