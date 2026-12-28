package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationState;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.combat.SourceReloadClock;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Original resource selection with explicit Minecraft event scheduling.
 * Transition blending is an MC adapter setting, not a recovered Destiny duration.
 */
public class NativeSourceStateMachine extends AnimationStateMachine<GunAnimationStateContext> {
    private final NativeWeaponActionPolicy policy = new NativeWeaponActionPolicy();
    private NativeSourceProfile profile;
    private final String defaultProfile;
    private final Random random = new Random();
    private final MainState state = new MainState();
    private String playingAction, movement = "idle";
    private boolean grounded = true, environmentKnown, sprintEntered;
    private String transientAction;
    private String reloadStage;
    // The accepted magazine snapshot selects an original action once. Feeding
    // and duration ACKs must not turn an empty reload into a tactical one.
    private String magazineReloadAction;
    private String heatStage;
    private int reloadRounds, reloadLoopIndex, reloadDurationMs;
    private com.atlanticpho.destiny2mod.combat.SegmentedReload reloadTimeline;
    private long reloadSessionTick;
    private int confirmedReloadLoop=-1;
    private SourceReloadClock magazineReloadClock;
    private boolean magazineReloadObserved;
    private NativeProgressiveController progressive;
    private NativeProgressiveController.Definition progressiveDefinition;
    private NativeChargeControls chargeControls;
    private NativeChargeControls.Definition chargeDefinition;
    private NativeThermalCompletePoses thermalComplete;
    private long chargeNanos;
    private String progressiveInstance;
    private int progressiveSlot=-1;
    private long progressiveNanos;
    private List<String> selectedShotClips=List.of();
    public long confirmedLocalShots;

    public NativeSourceStateMachine(AnimationController controller) { this(controller, (String) null); }

    protected NativeSourceStateMachine(AnimationController controller, String defaultProfile) {
        super(controller); this.defaultProfile = defaultProfile;
        setStatesSupplier(() -> List.of(state));
    }

    public NativeSourceStateMachine(AnimationController controller, NativeSourceProfile profile) {
        this(controller,(String)null);this.profile=java.util.Objects.requireNonNull(profile);
        // Explicit profile construction is used by offline integration tools.
        // Normal game instances acquire this definition from the reload owner.
        progressiveDefinition=profile.progressive==null?null:new NativeProgressiveController.Definition(profile.progressive,
            location->new NativeControlClip(NativeProgressiveController.resource(location)));
        chargeDefinition=profile.chargeControls==null?null:new NativeChargeControls.Definition(profile.chargeControls,
            location->new NativeControlClip(NativeProgressiveController.resource(location)));
    }

    @Override public void initialize() {
        if (profile == null) {
            Object configured = context.getStateMachineParams().get("native_profile");
            var prepared=NativeProgressiveDefinitions.require(configured instanceof String id?id:defaultProfile);
            profile=prepared.profile();progressiveDefinition=prepared.progressive();chargeDefinition=prepared.charge();
        }
        policy.reset(); playingAction = null; movement = "idle";
        transientAction = null; environmentKnown = false; sprintEntered = false;
        reloadStage = null;
        magazineReloadAction = null;
        heatStage = null;
        magazineReloadClock = null; magazineReloadObserved = false;
        progressive=null;progressiveInstance=null;progressiveSlot=-1;progressiveNanos=0;
        chargeControls=chargeDefinition==null?null:new NativeChargeControls(chargeDefinition);
        thermalComplete=profile.thermalComplete==null?null:new NativeThermalCompletePoses(profile.thermalComplete);
        chargeNanos=0;
        selectedShotClips=List.of();
        context.ensureTrackLineSize(1); context.ensureTracksAmount(0, 1);
        super.initialize();
    }

    private void ensureProgressive() {
        if(profile==null||progressiveDefinition==null||context==null)return;
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if(player==null||com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(context.getCurrentGunItem())==null) {
            progressive=null;progressiveInstance=null;progressiveSlot=-1;progressiveNanos=0;return;
        }
        var stack=context.getCurrentGunItem();
        String instance=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack);
        int slot=player.getInventory().selected;
        if(progressive!=null&&java.util.Objects.equals(instance,progressiveInstance)&&slot==progressiveSlot)return;
        var owner=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack)
            .map(com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData::getNativePerkStats)
            .orElseThrow(()->new IllegalStateException("Missing owned progressive investment inputs"));
        progressive=new NativeProgressiveController(progressiveDefinition,owner,random::nextDouble);
        progressiveInstance=instance;progressiveSlot=slot;progressiveNanos=0;
    }

    /** Accepted local dispatch or an authoritative source-volley bolt calls this;
     * a generic animation signal/server echo is not another projectile. */
    public void confirmedLocalShot(long acceptedIntervalMs) {
        ensureProgressive();
        if(progressive!=null) {
            if(selectedShotClips.isEmpty())throw new IllegalStateException("Shot has no selected native clip");
            progressive.confirmedShot(selectedShotClips,context.getAimingProgress(),context.getCurrentGunItem(),acceptedIntervalMs);
        }
        confirmedLocalShots++;
    }

    /** Read the actual selected destination runner without advancing its clock. */
    public Map<String,Object> shotPlaybackSnapshot(){
        if(context==null)return Map.of();
        var runner=getAnimationController().getAnimation(context.getTrack(0,0));
        while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
        return runner==null?Map.of():Map.of("action",playingAction,"clips",selectedShotClips,
            "runner_identity",System.identityHashCode(runner),"progress_ns",runner.getProgressNs(),
            "duration_seconds",runner.getAnimation().getMaxEndTimeS());
    }

    @Override public void update() {
        ensureProgressive();
        if(context==null||com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(context.getCurrentGunItem())==null)return;
        if(thermalComplete!=null)thermalComplete.update(context.getCurrentGunItem());
        if(chargeControls!=null) {
            var charge=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(context.getCurrentGunItem());
            long now=System.nanoTime();float dt=chargeNanos==0||net.minecraft.client.Minecraft.getInstance().isPaused()?0:(now-chargeNanos)*1.0e-9f;
            chargeNanos=now;
            chargeControls.request(charge==null?null:charge.token());
            chargeControls.begin(charge==null?0:charge.fraction(),charge!=null&&!charge.released()&&charge.fraction()>=1,dt);
        }
        if(progressive!=null) {
            var minecraft=net.minecraft.client.Minecraft.getInstance();var player=minecraft.player;
            var stack=context.getCurrentGunItem();
            var data=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow();
            var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            var mode=gun.getFireMode(stack);
            long interval=mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST
                ?data.getBurstShootInterval():data.getShootInterval(player,mode);
            long now=System.nanoTime();float dt=progressiveNanos==0?0:(now-progressiveNanos)*1.0e-9f;progressiveNanos=now;
            // This interruption boundary belongs to the MC action adapter.
            boolean stop=policy.action()==NativeWeaponActionPolicy.Action.RELOAD
                ||policy.action()==NativeWeaponActionPolicy.Action.DRAW||policy.action()==NativeWeaponActionPolicy.Action.PUT_AWAY
                ||!player.isAlive();
            boolean held=minecraft.screen==null&&minecraft.options.keyAttack.isDown();
            progressive.begin(dt,context.getAimingProgress(),context.getAimingPoseProgress(),held,stop,stack,interval);
        }
        super.update();
    }

    public NativeProgressiveController progressiveController(){return progressive;}
    public NativeChargeControls chargeController(){return chargeControls;}
    public NativeThermalCompletePoses thermalCompleteController(){return thermalComplete;}

    @Override public void visualUpdate() {
        // LocalPlayer's tick uses visualUpdate, before the render-frame update.
        // Refresh stage/owner before binding, without taking elapsed time away
        // from the rendered source filter and animation-layer clocks.
        if(thermalComplete!=null&&context!=null
                &&com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(context.getCurrentGunItem())!=null)
            thermalComplete.refresh(context.getCurrentGunItem());
        super.visualUpdate();
    }

    @Override public void trigger(String input) {
        if (context == null || com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(context.getCurrentGunItem()) == null) return;
        super.trigger(input);
    }

    private Map<Integer,String> inputs(GunAnimationStateContext ctx,String action){
        var inputs=profile.inputs(action);
        if((action.equals("reload_full")||action.equals("reload_empty"))
                &&ctx.getStateMachineParams().get("native_reload_token") instanceof String text){
            var dynamic=new java.util.HashMap<>(inputs);dynamic.put(4,text);return dynamic;
        }
        return inputs;
    }

    private String action(GunAnimationStateContext ctx) {
        if(heatStage!=null)return profile.heatActions.get(heatStage);
        return switch (policy.action()) {
            case DRAW -> "ready";
            case SHOOT -> "fire";
            case RELOAD -> reloadStage == null ? magazineReloadAction() : profile.reloadActions.get(reloadStage);
            case PUT_AWAY -> "put_away";
            case INSPECT -> throw new IllegalStateException("No verified source inspect action");
            // ADS suppresses locomotion shake; combat actions above still play.
            case IDLE -> ctx.isAiming() ? "iron_sight_idle"
                : transientAction != null ? transientAction
                : !ctx.isOnGround() ? "jump"
                : movement.equals("run") ? (sprintEntered ? "sprint_loop" : "sprint_enter") : "idle";
        };
    }

    private String magazineReloadAction() {
        if (magazineReloadAction == null)
            throw new IllegalStateException("Magazine reload has no accepted entry snapshot");
        return magazineReloadAction;
    }

    private void play(GunAnimationStateContext ctx, boolean restart) {
        var stack = ctx.getCurrentGunItem();
        var gun = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        if (gun == null) return;
        String next = action(ctx);
        if (!restart && next.equals(playingAction)) return;
        // The second idle choice is a rare hand-adjustment, not a locomotion
        // loop. A latched random selection used to repeat it forever. The
        // first source choice is the continuous holding/breathing cycle.
        String clip = profile.overrides.containsKey(next) ? profile.overrides.get(next)
            : next.equals("idle") ? profile.selectors.choices(next, inputs(ctx, next)).getFirst().animation()
            : profile.selectors.choose(next, inputs(ctx, next), random);
        String adsFire = next.equals("fire") ? profile.adsFireClips.get(clip) : null;
        if (adsFire != null && profile.sourceAdsFirePhase)
            adsFire = profile.selectors.choose("iron_sight_fire", inputs(ctx, "iron_sight_fire"), random);
        // Bow nock has its own authored ADS action. Keep the same live aim
        // weight and normalized phase through recovery, nock and the next draw.
        // Merely preserving the aim boolean while playing the hip nock lowers
        // the entire bow despite the world/FOV remaining aimed.
        boolean bowNock=chargeControls!=null&&(next.equals("reload_full")||next.equals("reload_empty"))
            &&com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)!=null;
        if(!bowNock&&(next.equals("reload_full")||next.equals("reload_empty")))adsFire=profile.adsReloadClips.get(clip);
        if(next.equals("fire"))selectedShotClips=adsFire==null?List.of(clip):List.of(clip,adsFire);

        // Latch choice at entry; ammo updates and ADS must not swap a reload mid-clip.
        // The short native vent-continue clip is a sustain pose, not a cyclic
        // magazine reload. Hold its final frame until the heat stage changes.
        boolean loop = next.equals("idle") || next.equals("iron_sight_idle") || next.equals("sprint_loop");
        Object configured = ctx.getStateMachineParams().get("mc_transition_seconds");
        float blend = configured instanceof Number n ? n.floatValue() : profile.transitionSeconds;
        if (!Float.isFinite(blend) || blend < 0 || blend > 1) blend = profile.transitionSeconds;
        // Keep the first shot's authored onset. A repeated shot must transition
        // from the currently displayed pose: replacing the runner with frame
        // zero while the previous kick is near its peak causes a hard sight
        // reset every round. Use the existing MC transition setting, including
        // its explicit zero opt-out, without retiming or scaling source clips.
        boolean continuingFire = next.equals("fire") && "fire".equals(playingAction);
        if (next.equals("fire") && !continuingFire
            || reloadStage != null && policy.action() == NativeWeaponActionPolicy.Action.RELOAD) blend = 0;
        boolean adsTransition = policy.action() == NativeWeaponActionPolicy.Action.IDLE && playingAction != null
            && (next.equals("iron_sight_idle") || playingAction.equals("iron_sight_idle"));
        if (adsTransition) blend = 1; // Clock below owns its duration, including reversal.
        float aimStart = ctx.getAimingPoseProgress();
        ctx.runAnimation(clip, ctx.getTrack(0, 0), false,
            (loop ? ObjectAnimation.PlayType.LOOP : ObjectAnimation.PlayType.PLAY_ONCE_HOLD).ordinal(),
            playingAction == null ? 0 : blend);
        var shot=getAnimationController().getAnimation(ctx.getTrack(0,0));
        while(shot!=null&&shot.getTransitionTo()!=null)shot=shot.getTransitionTo();
        if (adsFire != null) {
            // Sample hip and ADS at the same shot phase, including during
            // repeated-fire transitions. The shared aim clock also drives FOV.
            // Do not latch isAiming(): it jumps to the ADS endpoint before the
            // view transition completes and ignores aim changes mid-shot.
            shot.getAnimation().bindPoseBlend(getAnimationController().getPrototype(adsFire), ctx::getAimingPoseProgress,
                profile.sourceAdsFirePhase||next.equals("reload_full")||next.equals("reload_empty"));
        }
        if(progressive!=null) {

            progressive.bind(shot.getAnimation(),next,clip,adsFire,ctx::getAimingPoseProgress);
        }
        if(chargeControls!=null) {

            if(bowNock){
                // Preserve the nock clock, ammo events and sound. The next draw
                // starts from the same held pose as the released bow, without
                // replaying the magazine-style rotation during auto nock.
                String hip=profile.selectors.choices("idle",inputs(ctx,"idle")).getFirst().animation();
                String aimed=profile.selectors.choices("iron_sight_idle",inputs(ctx,"iron_sight_idle")).getFirst().animation();
                var held=new ObjectAnimation(getAnimationController().getPrototype(hip));
                held.bindPoseBlend(getAnimationController().getPrototype(aimed),ctx::getAimingPoseProgress,true);
                shot.getAnimation().bindHeldPose(held);
            }else chargeControls.bind(shot.getAnimation(),next,clip,adsFire,ctx::getAimingPoseProgress);
        }
        if(profile.aimChargePoses.containsKey(clip)){

            var poses=profile.aimChargePoses.get(clip).stream().map(getAnimationController()::getPrototype).toArray(ObjectAnimation[]::new);
            shot.getAnimation().bindPoseSampler(new NativeAimChargePoses(poses,
                ()->com.atlanticpho.destiny2mod.combat.RenegadesExotics.aimCharge(ctx.getCurrentGunItem())),true);
        }
        if(thermalComplete!=null&&heatStage!=null){

            thermalComplete.bind(shot.getAnimation(),next,clip);
        }
        if (adsTransition) {
            boolean entering = next.equals("iron_sight_idle");
            var transition = getAnimationController().getAnimation(ctx.getTrack(0, 0));
            if (transition != null && transition.isTransitioning())
                transition.setTransitionClock(() -> entering
                    ? (aimStart >= .9999f ? 1 : (ctx.getAimingPoseProgress() - aimStart) / (1 - aimStart))
                    : (aimStart <= .0001f ? 1 : (aimStart - ctx.getAimingPoseProgress()) / aimStart));
        }
        if (next.equals("ready") || next.equals("put_away")) {
            var index = com.atlanticpho.destiny2mod.api.TimelessAPI.getClientGunIndex(
                gun.getGunId(stack));
            index.ifPresent(i -> retimeReload(ctx, Math.max(1, Math.round(1000
                * (next.equals("ready") ? i.getGunData().getDrawTime() : i.getGunData().getPutAwayTime())
                * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(stack, next.equals("ready") ? "draw" : "put_away")))));
        }
        if (next.equals("reload_full") || next.equals("reload_empty")) {
            int ticks = com.atlanticpho.destiny2mod.item.GunDataAccess.reloadTicks(
                ctx.getCurrentGunItem(), net.minecraft.client.Minecraft.getInstance().player);
            // Snapshot tactical/empty before feeding changes the magazine.
            // The selected source clip remains independent of selector dimension 4.
            double original = com.atlanticpho.destiny2mod.item.GunDataAccess.originalReloadSeconds(stack);
            var runner = getAnimationController().getAnimation(ctx.getTrack(0, 0));
            while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
            magazineReloadClock = Double.isFinite(original) && ticks > 0
                ? new SourceReloadClock(original, runner.getAnimation().getMaxEndTimeS(), ticks * 50,
                    com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack)
                        .map(d -> d.getSourceReloadTiming().completion)
                        .filter(c -> com.atlanticpho.destiny2mod.item.GunDataAccess.hasNativeMagazineCompletion(stack))
                        .map(c -> c.feed_fraction).orElse(1d),
                    com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack)
                        .map(d -> d.getSourceReloadTiming().completion)
                        .filter(c -> com.atlanticpho.destiny2mod.item.GunDataAccess.hasNativeMagazineCompletion(stack))
                        .map(c -> c.ready_fraction).orElse(1d)) : null;
            magazineReloadObserved = false;
            retimeMagazineReload(ctx, ticks * 50);
        } else if (reloadStage != null && policy.action() == NativeWeaponActionPolicy.Action.RELOAD) {
            retimeReload(ctx, reloadTimeline.stageMillis(reloadStage, reloadRounds, reloadDurationMs));
        }
        if (next.equals("sprint_loop")) ctx.anchorWalkDist();
        else if (!next.equals("sprint_enter")) sprintEntered = false;
        if(heatStage!=null&&!heatStage.equals("vent_loop")) {
            var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.profile(stack);
            if(heat!=null)retimeReload(ctx,50d*(heatStage.equals("vent_enter")?heat.ventEnterTicks:heat.ventExitTicks));
        }
        playingAction = next;
    }

    private void retimeReload(GunAnimationStateContext ctx, double durationMs) {
        if (durationMs <= 0) return;
        var runner = getAnimationController().getAnimation(ctx.getTrack(0, 0));
        if (runner == null) return;
        while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
        float length = runner.getAnimation().getMaxEndTimeS();
        if (Float.isFinite(length) && length > 0) runner.setPlaybackRate(length * 1000.0 / durationMs);
    }

    private void retimeMagazineReload(GunAnimationStateContext ctx, int durationMs) {
        if (durationMs <= 0) return;
        if (magazineReloadClock == null) { retimeReload(ctx, durationMs); return; }
        magazineReloadClock = magazineReloadClock.withCompletionMillis(durationMs);
        var runner = getAnimationController().getAnimation(ctx.getTrack(0, 0));
        if (runner == null) return;
        while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
        // An ACK adjusts the rate without restarting the source pose/audio phase.
        runner.setPlaybackRate(magazineReloadClock.playbackRate());
    }

    public SourceReloadClock magazineReloadClock() { return magazineReloadClock; }
    public String currentSourceAction() { return playingAction; }
    public String currentHeatStage() { return heatStage; }

    /** Inventory synchronization is authoritative. Render frames never cool a
     * battery or complete a vent, and a loop cannot restart the entry segment. */
    private boolean updateHeatAnimation(GunAnimationStateContext ctx) {
        if(profile.heatActions.isEmpty())return false;
        var stack=ctx.getCurrentGunItem();
        var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack);
        String next=heat.animationStage();
        boolean thermalOwnerChanged=thermalComplete!=null&&thermalComplete.consumeLifecycleChange();
        // An owner/slot change resets the thermal filter. With no vent
        // on either side it must not finish a newly selected draw or fire.
        // An active vent still needs rebinding to the new owner.
        if(!java.util.Objects.equals(next,heatStage)||(thermalOwnerChanged&&next!=null)) {
            heatStage=next;reloadStage=null;magazineReloadClock=null;clearLocalReload();
            if(next==null)policy.finished();
            play(ctx,true);
            if(next!=null&&!next.equals("vent_loop")) {
                var p=com.atlanticpho.destiny2mod.combat.HeatWeapons.profile(stack);
                int duration=next.equals("vent_enter")?p.ventEnterTicks:p.ventExitTicks;
                var runner=getAnimationController().getAnimation(ctx.getTrack(0,0));
                while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                if(runner!=null&&duration>0)runner.seekWithSoundCatchup((long)(runner.getAnimation().getMaxEndTimeS()
                    *Math.max(0,Math.min(1,1d-heat.phaseTicks()/(double)duration))*1e9));
            }
        }
        return next!=null;
    }

    private boolean serverReloading(GunAnimationStateContext ctx) {
        return ctx.getReloadStateType() != com.atlanticpho.destiny2mod.api.entity.ReloadState.StateType.NOT_RELOADING.ordinal();
    }

    private void updateMagazineCompletion(GunAnimationStateContext ctx) {
        if (magazineReloadClock == null || policy.action() != NativeWeaponActionPolicy.Action.RELOAD) return;
        boolean reloading = serverReloading(ctx);
        magazineReloadObserved |= reloading;
        // Ammo and attack permission belong to the synchronized server state.
        // A completed reload may retain its authored visual/audio tail.
        if (magazineReloadObserved && !reloading) clearLocalReload();
    }

    /** Server duration includes the same tick rounding and modifiers as ammo feeding. */
    public boolean synchronizeReloadDuration(int durationMs) {
        return synchronizeReloadDuration(durationMs,0);
    }
    public boolean synchronizeReloadDuration(int durationMs,double nativeLoopSeconds) {
        return synchronizeReloadDuration(durationMs,nativeLoopSeconds,0);
    }
    public boolean synchronizeReloadDuration(int durationMs,double nativeLoopSeconds,long sessionTick) {
        if (reloadStage != null && policy.action() == NativeWeaponActionPolicy.Action.RELOAD && durationMs > 0) {
            if(reloadSessionTick>sessionTick && sessionTick>0)return true;
            reloadRounds = plannedReloadRounds(context);
            reloadDurationMs = durationMs;
            if(sessionTick>0)reloadSessionTick=sessionTick;
            if(reloadTimeline.schema==2&&Double.isFinite(nativeLoopSeconds)&&nativeLoopSeconds>0)
                reloadTimeline=reloadTimeline.withLoopSeconds(nativeLoopSeconds);
            retimeReload(context,reloadTimeline.stageMillis(reloadStage,reloadRounds,durationMs));
            return true;
        }
        if (durationMs <= 0 || !("reload_full".equals(playingAction) || "reload_empty".equals(playingAction))) return false;
        retimeMagazineReload(context, durationMs);
        return true;
    }

    /** A rejected prediction can discover an older still-active server action.
     * Its snapshot uses the original session's elapsed time, not a new timer. */
    public void seekReloadSnapshot(long sessionTick) {
        if(sessionTick<=0||context==null||policy.action()!=NativeWeaponActionPolicy.Action.RELOAD)return;
        if(reloadStage!=null&&reloadTimeline.schema==2&&!"reload_intro".equals(reloadStage))return;
        var runner=getAnimationController().getAnimation(context.getTrack(0,0));
        while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
        var level=net.minecraft.client.Minecraft.getInstance().level;
        if(runner==null||level==null)return;
        double elapsed=Math.max(0,(level.getGameTime()-sessionTick)/20.0);
        double seconds=Math.min(runner.getAnimation().getMaxEndTimeS(),elapsed*runner.getPlaybackRate());
        runner.seekWithSoundCatchup((long)(seconds*1e9));
    }

    /** The server confirms one phase at a time. Waiting at an authored phase's
     * end prevents a future loop's obsolete speed/sounds from being predicted. */
    public boolean synchronizeReloadStage(net.minecraft.world.item.ItemStack stack,long sessionTick,int index,
                                          double startSeconds,double loopSeconds,int remainingRounds) {
        if(reloadStage==null || policy.action()!=NativeWeaponActionPolicy.Action.RELOAD
                || reloadTimeline.schema!=2 || sessionTick!=reloadSessionTick
                || index<=confirmedReloadLoop)return false;
        if(!Double.isFinite(startSeconds)||startSeconds<0||remainingRounds<0)return false;
        if(remainingRounds>0 && (!Double.isFinite(loopSeconds)||loopSeconds<.05||loopSeconds>10))return false;
        confirmedReloadLoop=index;
        context.setCurrentGunItem(stack);
        // The final positive duration with no more rounds is the authored
        // exit. A zero duration closes the session, including no-exit rigs.
        boolean exiting=remainingRounds==0 && reloadTimeline.endSeconds>0 && loopSeconds>0;
        if(remainingRounds==0 && !exiting) {
            reloadStage=null;policy.finished();clearLocalReload();play(context,true);return true;
        }
        if(!exiting)reloadTimeline=profile.segmentedReload.withPerks(stack).withLoopSeconds(loopSeconds);
        reloadLoopIndex=index;reloadRounds=remainingRounds;reloadStage=exiting?"reload_end":"reload_loop";
        play(context,true);
        var runner=getAnimationController().getAnimation(context.getTrack(0,0));
        while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
        if(runner!=null) {
            // Server/client world time is synchronized. Seek only this newly
            // confirmed phase; late updates cannot reset another loop.
            var level=net.minecraft.client.Minecraft.getInstance().level;
            double elapsed=level==null?0:Math.max(0,(level.getGameTime()-sessionTick)/20.0-startSeconds);
            runner.seekWithSoundCatchup((long)(Math.min(loopSeconds,elapsed)*runner.getPlaybackRate()*1e9));
        }
        return true;
    }

    private int plannedReloadRounds(GunAnimationStateContext ctx) {
        int rounds = Math.max(1, ctx.getMaxAmmoCount() - ctx.getAmmoCount());
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && !player.getAbilities().instabuild)
            rounds = Math.max(1, Math.min(rounds, com.atlanticpho.destiny2mod.item.AmmoEconomy.count(ctx.getCurrentGunItem())));
        return rounds;
    }

    private void beginSegmentedReload(GunAnimationStateContext ctx) {
        magazineReloadAction = null;
        reloadSessionTick=0;confirmedReloadLoop=-1;
        reloadRounds = plannedReloadRounds(ctx);
        var player = net.minecraft.client.Minecraft.getInstance().player;
        reloadTimeline=profile.segmentedReload.withClock(ctx.getCurrentGunItem(),player);
        reloadDurationMs = com.atlanticpho.destiny2mod.item.GunItem.reloadTotalTicks(ctx.getCurrentGunItem(), player, reloadRounds) * 50;
        reloadLoopIndex = 0; reloadStage = "reload_intro";
    }

    private boolean advanceSegmentedReload(GunAnimationStateContext ctx) {
        if (reloadStage == null || policy.action() != NativeWeaponActionPolicy.Action.RELOAD) return false;
        if(reloadTimeline.schema==2)return true;
        if (reloadStage.equals("reload_intro")) reloadStage = "reload_loop";
        else if (reloadStage.equals("reload_loop") && ++reloadLoopIndex < reloadTimeline.loops(reloadRounds)) { }
        else if (reloadStage.equals("reload_loop") && profile.reloadActions.containsKey("reload_end")) reloadStage = "reload_end";
        else { reloadStage = null; policy.finished(); clearLocalReload(); }
        play(ctx, true);
        return true;
    }

    private void clearLocalReload() {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) return;
        var holder = com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder();
        holder.clientReloading = false;
    }

    private void driveSprintCycle(GunAnimationStateContext ctx) {
        if (!"sprint_loop".equals(playingAction)) return;
        Object configured = ctx.getStateMachineParams().get("mc_sprint_cycle_distance");
        float distance = configured instanceof Number n ? n.floatValue() : profile.sprintCycleDistance;
        if (!Float.isFinite(distance) || distance <= 0) distance = profile.sprintCycleDistance;
        int track = ctx.getTrack(0, 0);
        // Pause the destination, not the crossfade itself. Movement distance
        // samples the original curve; no authored sine/bob is added.
        var runner = getAnimationController().getAnimation(track);
        if (runner != null) {
            while (runner.getTransitionTo() != null) runner = runner.getTransitionTo();
            runner.pause();
            // setAnimationProgress addresses the outer track while its running
            // crossfade is active. Seek the actual source destination directly.
            double phase = Math.max(0, ctx.getWalkDist()) % distance / distance;
            runner.setProgressNs((long)(runner.getAnimation().getMaxEndTimeS() * phase * 1e9));
        }
    }

    /** Authored ADS reference, independent of the currently playing fire/transition clip. */
    /** Presentation actions do not expose a firing reticle. In particular the
     * vent/reload pose must never project its off-screen muzzle into the HUD. */
    public boolean exposesFiringReticle() {
        if(heatStage!=null)return false;
        return switch(policy.action()) {
            case IDLE,SHOOT -> true;
            default -> false;
        };
    }

    public ObjectAnimation adsReferenceAnimation() {
        return referenceAnimation("iron_sight_idle");
    }

    public ObjectAnimation hipReferenceAnimation() {
        return referenceAnimation("idle");
    }

    private ObjectAnimation referenceAnimation(String action) {
        if (profile == null) return null;
        String clip = profile.overrides.get(action);
        if (clip == null) {
            var choices = profile.selectors.choices(action, inputs(context, action));
            if (choices.isEmpty()) return null;
            clip = choices.getFirst().animation();
        }
        return getAnimationController().getPrototype(clip);
    }

    private final class MainState implements AnimationState<GunAnimationStateContext> {
        @Override public void entryAction(GunAnimationStateContext ctx) { play(ctx, true); }
        @Override public void exitAction(GunAnimationStateContext ctx) {
            magazineReloadAction = null;
            ctx.setShouldHideCrossHair(false);
        }
        @Override public void update(GunAnimationStateContext ctx) {
            if(updateHeatAnimation(ctx))return;
            updateMagazineCompletion(ctx);
            boolean now = ctx.isOnGround();
            if (ctx.isAiming()) transientAction = null;
            if (!ctx.isAiming() && environmentKnown && !grounded && now && policy.action() == NativeWeaponActionPolicy.Action.IDLE
                    &&(chargeControls==null||chargeControls.phase()==0))
                transientAction = "land_soft";
            grounded = now; environmentKnown = true;
            int track = ctx.getTrack(0, 0);
            if (ctx.isHolding(track) || ctx.isStopped(track)) {
                if (advanceSegmentedReload(ctx)) return;
                // One bound table ends after its clip. Hold the original final
                // pose until gameplay completion instead of unlocking early.
                if (magazineReloadClock != null && policy.action() == NativeWeaponActionPolicy.Action.RELOAD
                        && serverReloading(ctx)) return;
                if (policy.action() == NativeWeaponActionPolicy.Action.RELOAD) {
                    clearLocalReload(); magazineReloadClock = null; magazineReloadAction = null;
                }
                if ("sprint_enter".equals(playingAction)) sprintEntered = true;
                if (transientAction != null && transientAction.equals(playingAction)) transientAction = null;
                policy.finished();
            }
            play(ctx, false);
            driveSprintCycle(ctx);
        }
        @Override public AnimationState<GunAnimationStateContext> transition(GunAnimationStateContext ctx, String input) {
            // R is handled by the server heat controller; a generic reload
            // signal must never select magazine clips or feed ammunition.
            if(input.equals("reload")&&!profile.heatActions.isEmpty())return null;
            if (input.equals("inspect")) return null;
            if (input.equals("idle") || input.equals("walk") || input.equals("run")) {
                if (movement.equals("run") && !input.equals("run")
                        && !ctx.isAiming() && ctx.isOnGround() && policy.action() == NativeWeaponActionPolicy.Action.IDLE)
                    transientAction = "sprint_exit";
                movement = input;
            }
            boolean restart = policy.input(input);
            if (restart && input.equals("reload") && profile.segmentedReload != null) beginSegmentedReload(ctx);
            else if (restart && input.equals("reload"))
                magazineReloadAction = ctx.getAmmoCount() > 0 || ctx.hasBulletInBarrel() ? "reload_full" : "reload_empty";
            else if (restart && reloadStage != null) { reloadStage = null; clearLocalReload(); }
            if (restart && !input.equals("reload")) magazineReloadAction = null;
            if (restart && !input.equals("reload") && magazineReloadClock != null) {
                magazineReloadClock = null; magazineReloadObserved = false; clearLocalReload();
            }
            if (restart) transientAction = null;
            play(ctx, restart);
            return null;
        }
    }
}
