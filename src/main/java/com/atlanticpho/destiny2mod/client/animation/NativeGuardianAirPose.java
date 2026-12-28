package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.HUNTER_JUMP;

/** TP body presentation only. Existing server action identities/timers own jump/glide.
 * Native air sampling parameters and full auxiliary/IK composition remain open. */
public final class NativeGuardianAirPose {
    private static final Map<Player,State> STATES=new WeakHashMap<>();
    private static final class State {
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;boolean airborne,seenGround,enteredFromGround;long entered;
        double baseClock=Double.NaN,actionClock=Double.NaN;long goldenGripFrame=Long.MIN_VALUE;
        NativeGuardianAirAssets.Profile profile;
        GuardianActionMotion action;
        GuardianActionMotion foreground;
        float lifetimeWeight;
        GuardianMotionClips.Clip base;
        GuardianMotionClips.Clip actionBase,actionSource,composed;
        float actionTime,actionWeight;
        GuardianActionClient.MotionFrame frame;
    }
    private static void goldenGripFrame(Player player,State state){
        long frame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        if(NativeGuardianSuperMotion.goldenContinuousSkin(player)&&state.goldenGripFrame!=frame){
            state.baseClock=Double.NaN;state.actionClock=Double.NaN;state.goldenGripFrame=frame;
        }
    }
    public static void clear(){STATES.clear();}
    public static void observe(Player player) {
        if(!player.isAlive()||player.isRemoved()||player.level()!=Minecraft.getInstance().level){STATES.remove(player);return;}
        var s=STATES.computeIfAbsent(player,p->new State());
        if(!player.level().dimension().equals(s.dimension)){s=new State();s.dimension=player.level().dimension();STATES.put(player,s);}
        boolean air=!player.onGround();
        if(air&&!s.airborne){s.entered=player.level().getGameTime();s.enteredFromGround=s.seenGround;}
        if(!air){s.seenGround=true;s.enteredFromGround=false;s.base=null;s.baseClock=Double.NaN;}
        s.airborne=air;
    }
    private static boolean eligible(Player player) {
        var mc=Minecraft.getInstance();
        if(!(player instanceof AbstractClientPlayer)||player.level()!=mc.level||!player.isAlive()||player.isRemoved()
            ||player==mc.player&&mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson())return false;
        return !player.isSpectator()&&!player.getAbilities().flying&&!player.isPassenger()&&!player.isFallFlying()
            &&!player.isSleeping()&&!player.isInWaterOrBubble()&&!player.isInLava()&&!player.onClimbable()&&!player.isVisuallySwimming()
            &&!com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(player)
            &&(!SuperClient.active(player)||NativeGuardianSuperMotion.context(player)!=null)
            &&EmoteClient.sample(player,0)==null;
    }
    private static String context(Player player) {
        String context=NativeGuardianGroundPose.context(player);
        return context!=null&&context.endsWith("_crouch")?context.substring(0,context.length()-7):context;
    }
    private static NativeGuardianAirAssets.Profile profile(Player player) {
        var kind=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get());
        return NativeGuardianAirAssets.get(context(player),kind.getSerializedName());
    }
    private static GuardianMotionClips.Clip clip(NativeGuardianAirAssets.Source source) {
        if(source==null)return null;var clip=GuardianMotionClips.get(source.clip());
        return clip!=null&&clip.localRig()&&clip.length()+.001f>=source.end()?clip:null;
    }
    private static Map<String,float[]> sample(Player player,float partial,NativeGuardianAirAssets.Source source,
            GuardianMotionClips.Clip clip,float time){
        if(source.clip().startsWith("warlock/daybreak_row_")){
            var dynamic=NativeWarlockSuperMotion.dynamicCycle(player,partial,source.clip(),time);
            if(dynamic!=null)return dynamic;
        }
        if(source.clip().startsWith("super_layered/solar_375052468_row_")
                ||source.clip().startsWith("super_layered/solar_375052469_row_")){
            var dynamic=NativeGuardianSuperMotion.dynamicCycle(player,partial,source.clip(),time);
            if(dynamic!=null)return dynamic;
        }
        return NativeGuardianBodySockets.snapshot(source.clip(),clip,time);
    }
    private static Map<String,float[]> pose(Player player,float partial,NativeGuardianAirAssets.Source source,float time) {
        var clip=clip(source);if(clip==null)return null;
        float t=source.loop()?Math.max(0,time)%(source.end()+source.closure()):Math.clamp(time,0,source.end());
        if(t>source.end()&&source.closure()>0)return GuardianPoseComposition.mixHandTransitions(sample(player,partial,source,clip,source.end()),
            sample(player,partial,source,clip,0),(t-source.end())/source.closure());
        return sample(player,partial,source,clip,t);
    }
    /** This frame replaces the legacy body pose at layer110 and for armor together. */
    public static GuardianActionClient.MotionFrame actionFrame(Player player,float partial) {
        observe(player);
        var stormExit=NativeStormtranceGlideExit.frame(player,partial);
        if(stormExit!=null)return stormExit;
        if(!eligible(player))return null;
        var motion=GuardianActionClient.airMovementMotion(player);
        if(motion==null){var current=GuardianActionClient.motion(player);if(current!=null&&current.definition().action()==39)motion=current;}
        if(motion==null)return null;
        int kind=motion.definition().action();
        boolean hunterBlink=NativeHunterBlinkMotion.owns(player,motion.definition());
        if(!hunterBlink&&kind!=HUNTER_JUMP&&kind!=1&&kind!=5&&kind!=38&&kind!=39)return null;
        var foreground=GuardianActionClient.motion(player);
        boolean casting=foreground!=null&&foreground!=motion&&foreground.sample(player.level().getGameTime(),partial,SuperClient.active(player)).active();
        // The independent movement clock remains alive during a cast. A full
        // body cast keeps its own original pose; an upper cast composes over
        // this native air base instead of erasing the jump or the skill arms.
        if(casting&&(!foreground.definition().upperBodyOnly()||!foreground.definition().clip().startsWith("native_")))return null;
        var profile=profile(player);if(profile==null)return null;
        partial=SourceSwordPoseCache.partial(partial);double now=player.level().getGameTime()+(double)partial;
        var s=STATES.get(player);if(s==null)return null;
        goldenGripFrame(player,s);
        var lifetime=motion.sample(player.level().getGameTime(),partial,false);if(!lifetime.active())return null;
        if(s.action==motion&&s.foreground==foreground&&s.profile==profile&&s.actionClock==now&&s.lifetimeWeight==lifetime.weight())return s.frame;
        float elapsed=motion.elapsedTicks(player.level().getGameTime(),partial);Map<String,float[]> target;
        NativeGuardianAirAssets.Source source;
        if(hunterBlink){
            // Blink owns only the original sparse upper request. Its lower
            // body remains this actual Hunter held-context airborne source.
            source=profile.action("airborne");if(source==null)return null;
            target=pose(player,partial,source,(float)(now-s.entered));
        }else if(kind==HUNTER_JUMP||kind==1||kind==39) {
            source=profile.action(kind==39?"glide_deactivate":"double_jump");if(source==null)return null;
            target=pose(player,partial,source,elapsed/motion.duration()*source.end());
        }else {
            source=profile.action("glide_activate");var sustain=profile.action("glide");
            if(source==null||sustain==null)return null;
            if(elapsed<=source.end())target=pose(player,partial,source,elapsed);
            else {
                float after=elapsed-source.end();target=pose(player,partial,sustain,after);
                if(target!=null&&after<profile.transition()&&profile.transition()>0) {
                    var from=pose(player,partial,source,source.end());if(from==null)return null;
                    target=GuardianPoseComposition.mixHandTransitions(from,target,after/profile.transition());
                }
            }
        }
        if(target==null)return null;
        float in=profile.blendIn()<=0?1:elapsed/profile.blendIn();
        float out=profile.blendOut()<=0?1:(motion.duration()-elapsed)/profile.blendOut();
        float weight=Math.min(lifetime.weight(),Math.clamp(Math.min(in,out),0,1));
        var definition=new GuardianActionDefinitions.Definition(kind,source.clip(),GuardianActionPlayback.Mode.HOLD,true,false);
        // Apply the lifetime blend in the original body family before fitting
        // MC contacts. Blending the fitted arm rotations/joints afterward pulls
        // the second hand off the prop during every entry/exit (Maul in R3).
        // The outgoing body is the same source airborne pose used by base().
        if(weight<1){
            var airborne=pose(player,partial,profile.action("airborne"),(float)(now-s.entered));
            if(airborne==null)return null;
            target=GuardianPoseComposition.mixHandTransitions(airborne,target,weight);
        }
        var body=NativeGuardianWeaponActions.compose(player,partial,
            NativeGuardianBodySockets.fitSupport(player,GuardianPoseComposition.connected(target),partial));
        if(hunterBlink)body=NativeGuardianSuperMotion.upperBody(player,body,motion.clip(),lifetime.time(),lifetime.weight(),partial);
        if(casting&&foreground.clip()!=null&&foreground.clip().localRig()){
            var cast=foreground.sample(player.level().getGameTime(),partial,SuperClient.active(player));
            body=NativeGuardianSuperMotion.upperBody(player,body,foreground.clip(),cast.time(),cast.weight(),partial);
        }
        body=NativeGuardianHeldItems.adapt(player,body);
        // Skin, rigid hinges, hand sockets and the held prop consume this same
        // already blended/connected/constrained pose at full presentation weight.
        var frame=new GuardianActionClient.MotionFrame(definition,body,new GuardianActionPlayback.Sample(0,1,true));
        if(hunterBlink)NativeHunterBlinkMotion.committed(player,motion,frame,lifetime.time(),partial);
        s.action=motion;s.foreground=foreground;s.profile=profile;s.actionClock=now;s.lifetimeWeight=lifetime.weight();s.frame=frame;return frame;
    }
    public static GuardianMotionClips.Clip base(Player player,float partial) {
        observe(player);if(!eligible(player)||player.onGround())return null;
        var motion=GuardianActionClient.motion(player);
        if(motion!=null&&!NativeFistsStandingMotion.ownsLocomotion(player)&&(!motion.definition().upperBodyOnly()||!motion.definition().clip().startsWith("native_")))return null;
        var profile=profile(player);if(profile==null)return null;
        var source=profile.action("airborne");if(source==null)return null;
        partial=SourceSwordPoseCache.partial(partial);double now=player.level().getGameTime()+(double)partial;var s=STATES.get(player);
        if(s==null)return null;goldenGripFrame(player,s);
        float airborneElapsed=(float)(now-s.entered);
        var activeDaybreak=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
        var acceptedAir=GuardianActionClient.airMovementMotion(player);
        var takeoff=profile.action("double_jump");
        if(activeDaybreak!=null&&activeDaybreak.inventoryHash()==2274196886L&&activeDaybreak.consumesWeapons()
            &&s.enteredFromGround&&acceptedAir==null&&player.getDeltaMovement().y>0
            &&takeoff!=null&&airborneElapsed>=0&&airborneElapsed<takeoff.end())source=takeoff;
        boolean relic=NativeGuardianGroundPose.carryingRelic(player);
        if(s.baseClock==now&&s.profile==profile)return relic?s.base:NativeGuardianWeaponActions.compose(player,partial,s.base);
        var target=pose(player,partial,source,airborneElapsed);if(target==null)return null;
        var connected=GuardianPoseComposition.connected(target);
        s.base=relic||NativeFistsStandingMotion.ownsLocomotion(player)?connected:NativeGuardianHeldItems.adapt(player,NativeGuardianBodySockets.fitSupport(player,connected,partial));s.baseClock=now;s.profile=profile;
        return relic?s.base:NativeGuardianWeaponActions.compose(player,partial,s.base);
    }
    public static EmoteClient.Sample presentation(Player player,float partial) {
        var action=actionFrame(player,partial);
        if(action!=null)return new EmoteClient.Sample(action.clip(),action.sample().time(),action.sample().weight());
        var base=base(player,partial);if(base==null)return null;
        var charge=VoidChargePose.sample(player,partial);
        if(charge!=null){
            var state=STATES.get(player);
            if(state.actionBase!=base||state.actionSource!=charge.clip()||state.actionTime!=charge.time()||state.actionWeight!=1){
                state.actionBase=base;state.actionSource=charge.clip();state.actionTime=charge.time();state.actionWeight=1;
                state.composed=NativeGuardianSuperMotion.upperBody(player,base,charge.clip(),charge.time(),1,partial);
            }
            return new EmoteClient.Sample(state.composed,0,1);
        }
        var motion=GuardianActionClient.motion(player);
        if(motion!=null&&motion.definition().upperBodyOnly()&&motion.definition().clip().startsWith("native_")&&motion.clip()!=null&&motion.clip().localRig()) {
            var sample=motion.sample(player.level().getGameTime(),partial,false);
            if(sample.active()) {
                var state=STATES.get(player);
                // Skin, armor and the held actor must consume the identical
                // completed pose, including when the jump action has ended
                // but the player is still airborne during an upper-body cast.
                if(state.actionBase!=base||state.actionSource!=motion.clip()
                    ||state.actionTime!=sample.time()||state.actionWeight!=sample.weight()) {
                    state.actionBase=base;state.actionSource=motion.clip();
                    state.actionTime=sample.time();state.actionWeight=sample.weight();
                    state.composed=NativeGuardianSuperMotion.upperBody(player,base,motion.clip(),sample.time(),sample.weight(),partial);
                }
                base=state.composed;
            }
        }
        return new EmoteClient.Sample(base,0,1);
    }
    private NativeGuardianAirPose(){}
}
