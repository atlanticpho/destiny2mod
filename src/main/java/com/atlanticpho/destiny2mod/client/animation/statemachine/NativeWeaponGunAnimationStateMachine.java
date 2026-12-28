package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationState;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import java.util.List;

/**
 * Plays imported full-pose weapon/hand clips on one replacement track.
 * This is a Minecraft input adapter, not Destiny's recovered AI/state program.
 * Missing required source clips fail explicitly instead of playing rifle defaults.
 */
public final class NativeWeaponGunAnimationStateMachine extends AnimationStateMachine<GunAnimationStateContext> {
    private final NativeWeaponActionPolicy policy = new NativeWeaponActionPolicy();
    private String playing;
    private final MainState state = new MainState();

    public NativeWeaponGunAnimationStateMachine(AnimationController controller) {
        super(controller);
        for (String name : List.of("idle", "draw", "shoot", "reload_empty", "put_away")) {
            if (!controller.containPrototype(name)) {
                throw new IllegalArgumentException("Native weapon is missing its imported clip: " + name);
            }
        }
        setStatesSupplier(() -> List.of(state));
    }

    @Override
    public void initialize() {
        policy.reset();
        playing = null;
        context.ensureTrackLineSize(1);
        context.ensureTracksAmount(0, 1);
        super.initialize();
    }

    private boolean has(String name) { return getAnimationController().containPrototype(name); }

    private String idleClip(GunAnimationStateContext ctx) {
        if (ctx.isAiming() && has("idle_aim")) return "idle_aim";
        String move = policy.movement();
        if (ctx.isOnGround() && has(move)) return move;
        return "idle";
    }

    private void play(GunAnimationStateContext ctx, boolean restart) {
        if (!restart && playing != null && policy.action() != NativeWeaponActionPolicy.Action.IDLE) return;
        String clip = switch (policy.action()) {
            case IDLE -> idleClip(ctx);
            case DRAW -> "draw";
            case SHOOT -> ctx.isAiming() && has("shoot_aim") ? "shoot_aim" : "shoot";
            case RELOAD -> (ctx.getAmmoCount() > 0 || ctx.hasBulletInBarrel()) && has("reload_tactical")
                ? "reload_tactical" : "reload_empty";
            case INSPECT -> "inspect";
            case PUT_AWAY -> "put_away";
        };
        if (!restart && clip.equals(playing)) return;
        boolean idle = policy.action() == NativeWeaponActionPolicy.Action.IDLE;
        float blend = playing == null ? 0.0f : policy.action() == NativeWeaponActionPolicy.Action.SHOOT ? 0.035f : 0.12f;
        ctx.runAnimation(clip, ctx.getTrack(0, 0), false,
            (idle ? ObjectAnimation.PlayType.LOOP : ObjectAnimation.PlayType.PLAY_ONCE_HOLD).ordinal(), blend);
        playing = clip;
        ctx.setShouldHideCrossHair(policy.action() == NativeWeaponActionPolicy.Action.INSPECT);
    }

    private final class MainState implements AnimationState<GunAnimationStateContext> {
        @Override public void entryAction(GunAnimationStateContext ctx) { play(ctx, true); }
        @Override public void exitAction(GunAnimationStateContext ctx) { ctx.setShouldHideCrossHair(false); }
        @Override public void update(GunAnimationStateContext ctx) {
            int track = ctx.getTrack(0, 0);
            if (ctx.isHolding(track) || ctx.isStopped(track)) policy.finished();
            play(ctx, false);
        }
        @Override public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext ctx, String input) {
            if (input.equals("inspect") && !has("inspect")) return null;
            boolean restart = policy.input(input);
            play(ctx, restart);
            return null;
        }
    }
}
