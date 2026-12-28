package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationState;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.combat.SourceSwordProfile;
import com.atlanticpho.destiny2mod.network.SourceSwordPackets;
import java.util.List;

/** Plays only the exact source clip chosen by the authoritative sword adapter.
 * It cannot inherit a gun's fire, reload, aim, recoil or muzzle-flash actions. */
public final class SourceSwordStateMachine extends AnimationStateMachine<GunAnimationStateContext> {
    private SourceSwordProfile profile;
    private String current;
    public SourceSwordStateMachine(AnimationController controller) {
        super(controller);
        // The display owns the stateless adapter. Only the live context and
        // playback state change on equip, never the adapter implementation.
        var state=new State();
        setStatesSupplier(() -> List.of(state));
    }
    @Override public void initialize() {
        profile = SourceSwordCombat.profile(context.getCurrentGunItem());
        if (profile == null) throw new IllegalArgumentException("Sword has no enabled original action profile");
        for (var action : profile.actions.values()) require(action.clip);
        require(profile.idleClip);
        if (profile.guard != null) require(profile.guard.clip);
        if (profile.drawClip != null) require(profile.drawClip);
        if (profile.putAwayClip != null) require(profile.putAwayClip);
        context.ensureTrackLineSize(1); context.ensureTracksAmount(0,1);
        super.initialize();
    }
    private void require(String clip) {
        if (profile.thirdPerson) {
            if (com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get(
                    com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.resource(clip))==null)
                throw new IllegalArgumentException("Missing original Guardian sword clip "+clip);
            return;
        }
        if (!getAnimationController().containPrototype(clip)) throw new IllegalArgumentException("Missing original sword clip " + clip);
    }
    private void play(String clip, boolean loop, double duration) {
        current=clip;
        if (profile.thirdPerson) return;
        context.runAnimation(clip,context.getTrack(0,0),false,
            (loop ? ObjectAnimation.PlayType.LOOP : ObjectAnimation.PlayType.PLAY_ONCE_HOLD).ordinal(),0);
        if (duration > 0) {
            var runner=getAnimationController().getAnimation(context.getTrack(0,0));
            while (runner.getTransitionTo()!=null) runner=runner.getTransitionTo();
            runner.setPlaybackRate(runner.getAnimation().getMaxEndTimeS()/duration);
        }
    }
    public void accept(SourceSwordPackets.State packet) {
        if (!isInitialized()) return;
        if (packet.action().equals("guard") && profile.guard != null) play(profile.guard.clip,true,0);
        else if (packet.action().equals("idle")) play(profile.idleClip,true,0);
        else if (profile.actions.containsKey(packet.action())) play(profile.actions.get(packet.action()).clip,false,packet.durationSeconds());
    }
    private final class State implements AnimationState<GunAnimationStateContext> {
        @Override public void entryAction(GunAnimationStateContext context) { play(profile.idleClip,true,0); }
        @Override public void exitAction(GunAnimationStateContext context) { current=null; }
        @Override public void update(GunAnimationStateContext context) {
            if (!profile.thirdPerson && current!=null && context.isHolding(context.getTrack(0,0)) && (current.equals(profile.drawClip) || current.equals(profile.putAwayClip)))
                play(profile.idleClip,true,0);
        }
        @Override public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext context,String input) {
            if (input.equals("draw") && profile.drawClip!=null) play(profile.drawClip,false,0);
            else if (input.equals("put_away") && profile.putAwayClip!=null) play(profile.putAwayClip,false,0);
            return null;
        }
    }
}
