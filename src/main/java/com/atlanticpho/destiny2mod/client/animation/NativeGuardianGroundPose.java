package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.armor.GuardianSlideEvents;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import java.util.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

/** Conditional native ground subset for local and tracked players. Visual only.
 * The cycle-to-MC-distance clock is an adaptation, not the original D2 scheduler. */
public final class NativeGuardianGroundPose {
    private static final Map<Player,State> STATES=new WeakHashMap<>();
    private static final class State {
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;NativeGuardianGroundAssets.Profile profile;
        final SourceSwordPoseCache<GuardianMotionClips.Clip> cache=new SourceSwordPoseCache<>();
        final NativeGuardianTurnClock turnClock=new NativeGuardianTurnClock();
        boolean moving;long goldenGripFrame=Long.MIN_VALUE;
        String mode="";double transitionStart,standingStart,newest=Double.NEGATIVE_INFINITY;
        Map<String,float[]> last,from;
        GuardianMotionClips.Clip actionBase,actionSource,composed;
        float actionTime,actionWeight;
    }
    private record Weighted(NativeGuardianGroundAssets.Cycle cycle,double weight){}
    private record Travel(List<Weighted> samples,double distance){}
    public static void clear(){STATES.clear();}
    static boolean carryingRelic(Player player){
        return com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.holding(player)||com.atlanticpho.destiny2mod.client.render.VoidAspectView.carrying(player);
    }
    static String context(Player player) {
        // 80CEF859 -> 80CEF7D9 +592 E24D9A0C, movement groups 36 / 35.
        if(com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.holding(player)&&!SuperClient.active(player))
            return player.isCrouching()?"carry_object_crouch":"carry_object";
        // 80C35A2B +588 selects the sword family, including the air context.
        if(carryingRelic(player))return player.isCrouching()?"sword_crouch":"sword";
        String superContext=NativeGuardianSuperMotion.context(player);
        if(superContext!=null)return superContext+(player.isCrouching()?"_crouch":"");
        var stack=player.getMainHandItem();if(stack.isEmpty())return player.isCrouching()?"unarmed_crouch":"unarmed";
        var gun=IGun.getIGunOrNull(stack);
        // Ordinary MC items use the recovered unarmed body, with their active
        // interaction arm left to vanilla. A shield/torch in the other hand
        // must not disable the character's entire native lower-body route.
        if(gun==null)return "unarmed"+(player.isCrouching()?"_crouch":"");
        var motion=GuardianActionClient.motion(player);
        boolean casting=motion!=null&&motion.definition().upperBodyOnly()&&motion.definition().clip().startsWith("native_");
        if(!casting&&player instanceof AbstractClientPlayer client) {
            var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player);
            // A shot cooldown is a gameplay gate, not a new body/weapon mount.
            // Dropping this pose on every round switched both wrists and the held root
            // to the legacy display frame, then snapped them back when the cooldown ended.
            // ADS, reload, chamber and draw retain the original body layer.
            // Accepted events compose their source actions onto this same hold.
            if(operator.getSynMeleeCoolDown()>0)return null;
        }
        String type=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).map(i->i.getType()).orElse("").toLowerCase(Locale.ROOT);
        // MC gun categories are more granular than the recovered action registry.
        // This family adapter is separate from the original live context producer.
        String family=switch(type) {
            case "auto_rifle","pulse_rifle","scout_rifle","trace_rifle" -> "rifle";
            case "hand_cannon" -> "pistol";
            case "sniper" -> "sniper_rifle";
            default -> type;
        };
        if(com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)!=null)family="bow";
        if(gun.getGunId(stack).toString().equals("destiny2_gunpack:mindbendersambition"))family="shotgun";
        String nativeFamily=NativeGuardianWeaponActions.bodyFamily(player);
        if(nativeFamily!=null)family=nativeFamily;
        return family+(player.isCrouching()?"_crouch":"");
    }
    private static boolean eligible(AbstractClientPlayer player) {
        var motion=GuardianActionClient.motion(player);
        var mc=net.minecraft.client.Minecraft.getInstance();
        // These are body-entity clips. Independent FP arms/camera are still a separate conversion.
        if(player==mc.player&&mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson())return false;
        return player.isAlive()&&!player.isRemoved()&&!player.isSpectator()&&!player.getAbilities().flying
            &&player.onGround()&&!player.isPassenger()&&!player.isFallFlying()&&!player.isSleeping()
            &&!player.isInWaterOrBubble()&&!player.isInLava()&&!player.onClimbable()&&!player.isVisuallySwimming()
            &&!GuardianSlideEvents.isSliding(player)&&!GuardianActionClient.suppressSwimAnimation(player)
            &&(!SuperClient.active(player)||NativeGuardianSuperMotion.context(player)!=null)
            &&(motion==null||NativeFistsStandingMotion.ownsLocomotion(player)||motion.definition().upperBodyOnly()&&motion.definition().clip().startsWith("native_"))&&!SourceSwordPose.active(player)
            &&EmoteClient.sample(player,0)==null;
    }
    private static Travel travel(NativeGuardianGroundAssets.Profile profile,double distance,double forward,double left,boolean sprinting) {
        var sets=profile.movements();if(sets.isEmpty())return null;
        var used=new ArrayList<Weighted>();
        if(sets.size()==1) {
            var set=sets.getFirst();
            if((forward*set.forward()+left*set.left())<=0||Math.abs(forward*set.left()-left*set.forward())/distance>profile.maximumLeft())return null;
            speedSamples(set,distance,1,sprinting,profile.compactMovement(),used);
        }else {
            double angle=Math.atan2(left,forward),a=sets.getLast().angle()-Math.PI*2,b=sets.getFirst().angle();
            var before=sets.getLast();var after=sets.getFirst();
            if(angle>b){a=before.angle();b=after.angle()+Math.PI*2;}
            for(int i=0;i<sets.size()-1;i++)if(angle>=sets.get(i).angle()&&angle<=sets.get(i+1).angle()) {
                before=sets.get(i);after=sets.get(i+1);a=before.angle();b=after.angle();break;
            }
            // Do not interpolate across an unrecovered direction sector.
            if(b-a>Math.PI/2+0.001||b-a<1e-6)return null;
            double blend=Math.clamp((angle-a)/(b-a),0,1);
            speedSamples(before,distance,1-blend,sprinting,profile.compactMovement(),used);speedSamples(after,distance,blend,sprinting,profile.compactMovement(),used);
        }
        double cycleDistance=0;for(var sample:used)cycleDistance+=sample.cycle().distance()*sample.weight();
        return cycleDistance>0?new Travel(List.copyOf(used),cycleDistance):null;
    }
    private static void speedSamples(NativeGuardianGroundAssets.Motion motion,double speed,double weight,boolean sprinting,boolean compact,List<Weighted> result) {
        if(weight<1e-7)return;var rows=motion.cycles();var first=rows.getFirst();
        if(sprinting&&motion.sprint()!=null){result.add(new Weighted(motion.sprint(),weight));return;}
        if(compact) {
            // The compact MC set has normal movement plus a forward sprint only.
            // Phase still follows observed entity distance; speed tiers are unnecessary.
            result.add(new Weighted(sprinting&&motion.forward()>.9?rows.getLast():first,weight));return;
        }
        for(int i=1;i<rows.size();i++) {
            var second=rows.get(i);
            if(speed<=second.blocksPerTick()) {
                double blend=Math.clamp((speed-first.blocksPerTick())/(second.blocksPerTick()-first.blocksPerTick()),0,1);
                if(blend<1)result.add(new Weighted(first,weight*(1-blend)));
                if(blend>0)result.add(new Weighted(second,weight*blend));return;
            }
            first=second;
        }
        result.add(new Weighted(first,weight));
    }
    public static GuardianMotionClips.Clip base(Player entity,float partial) {
        NativeGuardianAirPose.observe(entity);
        NativeGuardianSuperMotion.observeAim(entity,partial);
        if(!entity.onGround()){NativeGuardianSuperMotion.leaveStanding(entity);return NativeGuardianAirPose.base(entity,partial);}
        if(!(entity instanceof AbstractClientPlayer player)||!eligible(player)){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(entity);return null;}
        String context=context(player);
        var kind=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get());
        var profile=NativeGuardianGroundAssets.get(context,kind.getSerializedName());
        if(profile==null){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(entity);return null;}
        double dx=player.getX()-player.xo,dz=player.getZ()-player.zo,distance=Math.hypot(dx,dz);
        if(!Double.isFinite(distance)||distance>1.5){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(entity);return null;}
        // Render-scoped facing uses the player's view yaw; vanilla body-yaw lag must not
        // turn strafing into forward walking. Tick-zero selection keeps probes phase-neutral.
        double yaw=Math.toRadians(player.yRotO);
        double forward=-Math.sin(yaw)*dx+Math.cos(yaw)*dz,left=Math.cos(yaw)*dx+Math.sin(yaw)*dz;
        boolean moving=distance>=profile.minimumDistance();
        var travel=moving?travel(profile,distance,forward,left,player.isSprinting()&&!player.isCrouching()):null;
        var first=moving?travel==null?null:travel.samples().getFirst().cycle():profile.standing();
        if(first==null){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(entity);return null;}
        var clip=GuardianMotionClips.get(first.clip());
        if(!bodyClip(clip)){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(entity);return null;}
        if(moving)for(int i=1;i<travel.samples().size();i++)if(!bodyClip(GuardianMotionClips.get(travel.samples().get(i).cycle().clip()))){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(entity);return null;}
        partial=SourceSwordPoseCache.partial(partial);long tick=player.level().getGameTime();double clock=(double)tick+partial;
        var state=STATES.computeIfAbsent(entity,p->new State());
        if(!player.level().dimension().equals(state.dimension)||state.profile!=profile) {
            var previous=player.level().dimension().equals(state.dimension)?state.last:null;
            state=new State();state.dimension=player.level().dimension();state.profile=profile;state.last=previous;STATES.put(entity,state);
        }
        if(state.cache.begin(tick)) {
            state.cache.rate(moving?distance/travel.distance():0);state.moving=moving;
            state.turnClock.observe(tick,player.yRotO,moving,profile.turns(),profile.turnThreshold(),profile.fastTurnRate());
        }
        // Only the new Golden target depends on an owned palette frame.
        // Invalidate samples without advancing the accepted distance clock.
        long gripFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        if(NativeGuardianSuperMotion.goldenContinuousSkin(player)&&state.goldenGripFrame!=gripFrame){
            state.cache.invalidate();state.goldenGripFrame=gripFrame;
        }
        boolean relic=carryingRelic(player);
        var cached=state.cache.get(partial);if(cached!=null)return relic?cached:NativeGuardianWeaponActions.compose(player,partial,cached);
        double phase=state.cache.phase(partial);
        if(!moving&&!state.mode.equals("standing")&&clock>=state.newest)state.standingStart=clock;
        float time=moving?(float)(phase*first.period()):first.loop()?(float)(clock%first.period()):(float)Math.clamp(clock-state.standingStart,0,first.sourceEnd());
        NativeGuardianSuperMotion.StandingSample original=null;
        if(moving)NativeGuardianSuperMotion.leaveStanding(player);
        else original=NativeGuardianSuperMotion.standingSample(player,first.clip(),clock);
        Map<String,float[]> target;
        if(original!=null){
            var selected=GuardianMotionClips.get(original.clip());
            if(!bodyClip(selected)){STATES.remove(entity);NativeGuardianSuperMotion.leaveStanding(player);return null;}
            target=NativeGuardianSuperMotion.dynamicCycle(player,partial,original.clip(),original.time());
            if(target==null)target=NativeGuardianBodySockets.snapshot(original.clip(),selected,original.time());
        }else target=cyclePose(player,partial,first,clip,time);
        if(moving) {
            double total=travel.samples().getFirst().weight();
            for(int i=1;i<travel.samples().size();i++) {
                var sample=travel.samples().get(i);var next=sample.cycle();
                target=GuardianPoseComposition.mixHandTransitions(target,cyclePose(player,partial,next,GuardianMotionClips.get(next.clip()),(float)(phase*next.period())),(float)(sample.weight()/(total+sample.weight())));
                total+=sample.weight();
            }
        }
        var turn=state.turnClock.turn();
        if(!moving&&turn!=null) {
            var turnClip=GuardianMotionClips.get(turn.clip());
            if(!bodyClip(turnClip)){STATES.remove(entity);return null;}
            target=NativeGuardianBodySockets.snapshot(turn.clip(),turnClip,state.turnClock.time(tick,partial));
        }
        String mode=moving?"locomotion":turn==null?"standing":"turn:"+turn.clip()+":"+state.turnClock.started();
        boolean newest=clock>=state.newest;
        if(newest&&!mode.equals(state.mode)){state.from=state.last;state.transitionStart=clock;state.mode=mode;}
        float weight=state.from==null||profile.transitionTicks()<=0?1:(float)Math.clamp((clock-state.transitionStart)/profile.transitionTicks(),0,1);
        var result=weight<1?GuardianPoseComposition.mixHandTransitions(state.from,target,weight):target;
        if(newest){state.last=result;state.newest=clock;}
        var connected=GuardianPoseComposition.connected(result);
        connected=NativeWarlockSuperMotion.landing(player,partial,connected);
        var frozen=relic||NativeFistsStandingMotion.ownsLocomotion(player)?connected:NativeGuardianHeldItems.adapt(player,NativeGuardianBodySockets.fitSupport(player,connected,partial));state.cache.put(partial,frozen);
        return relic?frozen:NativeGuardianWeaponActions.compose(player,partial,frozen);
    }
    /** Render-scoped body orientation only; the camera and server yaw are untouched. */
    public static Float facingYaw(Player player,float partial) {
        if(base(player,partial)==null)return null;
        var state=STATES.get(player);
        if(!player.onGround()||state==null||state.moving||state.profile.turns().isEmpty())
            return net.minecraft.util.Mth.rotLerp(partial,player.yRotO,player.getYRot());
        return state.turnClock.facing(player.level().getGameTime(),SourceSwordPoseCache.partial(partial));
    }
    /** Upper skills and base share the same pose for skin, armor and hand sockets. */
    public static EmoteClient.Sample presentation(Player player,float partial) {
        var airborne=NativeGuardianAirPose.presentation(player,partial);if(airborne!=null)return airborne;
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
        if(motion==null||!motion.definition().upperBodyOnly()||!motion.definition().clip().startsWith("native_"))return new EmoteClient.Sample(base,0,1);
        var sample=motion.sample(player.level().getGameTime(),partial,SuperClient.active(player));
        if(!sample.active()||motion.clip()==null||!motion.clip().localRig())return new EmoteClient.Sample(base,0,1);
        var state=STATES.get(player);
        if(state.actionBase!=base||state.actionSource!=motion.clip()||state.actionTime!=sample.time()||state.actionWeight!=sample.weight()) {
            state.actionBase=base;state.actionSource=motion.clip();state.actionTime=sample.time();state.actionWeight=sample.weight();
            state.composed=NativeGuardianSuperMotion.upperBody(player,base,motion.clip(),sample.time(),sample.weight(),partial);
        }
        return new EmoteClient.Sample(state.composed,0,1);
    }
    public static org.joml.Quaternionf joint(net.minecraft.world.entity.LivingEntity entity,String bone,float partial) {
        return entity instanceof Player p?EmoteClient.joint(presentation(p,partial),bone):null;
    }
    private static boolean bodyClip(GuardianMotionClips.Clip clip) {
        return clip!=null&&clip.exactBody();
    }
    private static Map<String,float[]> cyclePose(Player player,float partial,NativeGuardianGroundAssets.Cycle cycle,GuardianMotionClips.Clip clip,float time) {
        if(time<=cycle.sourceEnd()||cycle.closure()<=0)return cycleSnapshot(player,partial,cycle,clip,time);
        float weight=Math.clamp((time-cycle.sourceEnd())/cycle.closure(),0,1);
        return GuardianPoseComposition.mixHandTransitions(cycleSnapshot(player,partial,cycle,clip,cycle.sourceEnd()),cycleSnapshot(player,partial,cycle,clip,0),weight);
    }
    private static Map<String,float[]> cycleSnapshot(Player player,float partial,NativeGuardianGroundAssets.Cycle cycle,GuardianMotionClips.Clip clip,float time){
        var dynamic=NativeGuardianSuperMotion.dynamicCycle(player,partial,cycle.clip(),time);
        return dynamic==null?NativeGuardianBodySockets.snapshot(cycle.clip(),clip,time):dynamic;
    }
    private NativeGuardianGroundPose(){}

    /** Validation observes the actual shared consumer, not resource presence. */
    public static Map<String,Object> diagnostic(Player player,float partial) {
        var result=new LinkedHashMap<String,Object>();var clip=base(player,partial);
        result.put("native_base_selected",clip!=null);result.put("context",String.valueOf(context(player)));
        result.put("grounded",player.onGround());result.put("flying",player.getAbilities().flying);
        result.put("offhand_empty",player.getOffhandItem().isEmpty());result.put("swinging",player.swinging);
        var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player);
        result.put("aiming",operator.getSynIsAiming());result.put("aim_progress",operator.getSynAimingProgress());
        result.put("reloading",operator.getSynReloadState().getStateType().isReloading());
        var state=STATES.get(player);
        if(state!=null&&state.profile!=null){result.put("standing_clip",state.profile.standing().clip());result.put("mode",state.mode);}
        return result;
    }
}
