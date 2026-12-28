package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.ability.WeakIdentityMap;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.compat.playeranimator.GuardianAnimationBridge;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import com.atlanticpho.destiny2mod.client.animation.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Pose;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import java.util.*;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class GuardianActionClient {
    private record Action(AbstractClientPlayer player,int kind,long start,int duration,float facing,float dx,float dz,long instance,GuardianActionMotion motion){}
    private static final Map<Integer,Action> actions=new HashMap<>();
    // An independently accepted lift/glide/jump survives cast presentation with
    // its original motion, identity and fuel clock, including solar super throws.
    private static final Map<Integer,GuardianGlideOverlayState<Action>> glideOverlays=new HashMap<>();
    // Keep wire identities across tracking removal/reentry and dimension replacement. Entity IDs
    // are connection-scoped; logout clears the whole ledger. Weak actor refs retain no old model.
    private static final Map<Integer,GuardianActionSequence> sequences=new HashMap<>();
    private static final Map<Integer,java.lang.ref.WeakReference<AbstractClientPlayer>> sequenceActors=new HashMap<>();
    private static final WeakIdentityMap<AbstractClientPlayer,GuardianActionMotion> fadingMotions=new WeakIdentityMap<>();
    private static final WeakIdentityMap<AbstractClientPlayer,GuardianNamedOutputs> namedOutputs=new WeakIdentityMap<>();
    public static void clearNamedOutputs(){namedOutputs.clear();NativeArcStaffAttackMotion.clear();}
    private static void updateNamedOutputs(AbstractClientPlayer player,float partial){
        if(player.isRemoved()||!player.isAlive()||player.level()!=Minecraft.getInstance().level){namedOutputs.remove(player);return;}
        var current=actions.get(player.getId());
        var motion=current!=null&&current.player()==player?current.motion():fadingMotions.get(player);
        // Reload retires the output resource version, including live motions
        // that still hold their old pose clip until the next publication.
        if(motion!=null&&GuardianMotionClips.get(motion.definition().clip())!=motion.clip())motion=null;
        var state=namedOutputs.get(player);
        if(state==null){
            if(motion==null||motion.clip()==null||motion.clip().namedOutputs().isEmpty())return;
            state=new GuardianNamedOutputs();namedOutputs.put(player,state);
        }
        state.begin();
        if(NativeArcStaffAttackMotion.namedOutputs(player,partial,state))return;
        // The MC foreground layer replaces its predecessor directly. Its own
        // sample carries fade/lifetime; do not manufacture a crossfade timer.
        // Multiple native source groups use the same mixer's two-group API.
        if(motion!=null){var sample=motion.sample(player.level().getGameTime(),partial,SuperClient.active(player));
            if(sample.active())state.add(motion.clip(),sample.time(),sample.weight(),true);}
        state.finish(1);
    }
    public static boolean namedOutput(AbstractClientPlayer player,String name,float partial,float[] destination){
        updateNamedOutputs(player,partial);var state=namedOutputs.get(player);
        return state!=null&&state.copy(name,destination);
    }
    /** A completed pose may be a one-frame clip. Its sample time must not
     * replace the accepted source clock used by attachment curves/lifetimes. */
    public record MotionFrame(GuardianActionDefinitions.Definition definition,GuardianMotionClips.Clip clip,GuardianActionPlayback.Sample sample,float sourceTime){
        public MotionFrame(GuardianActionDefinitions.Definition definition,GuardianMotionClips.Clip clip,GuardianActionPlayback.Sample sample){this(definition,clip,sample,sample.time());}
    }
    private static final com.atlanticpho.destiny2mod.client.animation.CastCameraState castCamera=new com.atlanticpho.destiny2mod.client.animation.CastCameraState();
    private static AbstractClientPlayer cameraOwner,blinkViewer;
    private static long blinkViewStart;
    private static void restoreCastCamera() {
        var previous=castCamera.end();cameraOwner=null;
        if(previous!=null)Minecraft.getInstance().options.setCameraType(previous);
    }
    /** Transfer the saved origin without restoring it between two owners of one cast. */
    public static net.minecraft.client.CameraType takeCastCameraOrigin(AbstractClientPlayer owner) {
        if(cameraOwner!=owner)return null;
        var origin=castCamera.end();cameraOwner=null;return origin;
    }
    private static final WeakIdentityMap<AbstractClientPlayer,Long> slidePoseRecovery=new WeakIdentityMap<>();
    public static boolean suppressSwimAnimation(AbstractClientPlayer player) {
        // Keep the short collision box, but let our seated pose control the rendering.
        // Include the vanilla swimAmount decay after release; actual swimming still wins.
        return com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled()
            && !player.isInWaterOrBubble() && !player.isInLava()
            && (GuardianSlideEvents.isSliding(player)
                || player.level().getGameTime()<slidePoseRecovery.getOrDefault(player,Long.MIN_VALUE));
    }
    private static boolean crouchHeld,jumpHeld,wasSprinting;
    private static int resumeSprintTicks;
    private static boolean slideSprintPending;
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static long movementInstance,movementStart;
    private static int movementForward,movementLeft;
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void nativeShoulderInput(MovementInputUpdateEvent event){
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||event.getEntity()!=player)return;
        var action=actions.get(player.getId());
        if(action==null||action.player()!=player||!player.isAlive()||player.isRemoved()
                ||!(com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.seismic(action.kind())||action.kind()==11)){
            movementInstance=0;return;
        }
        // Publish only changes in actual MC input, including release. Do not
        // cancel the local pose: the server's event gate publishes STOP or the
        // super's locomotion phase to this player and every tracking observer.
        var input=event.getInput();
        int forward=mc.screen==null?(int)Math.signum(input.forwardImpulse):0;
        int left=mc.screen==null?(int)Math.signum(input.leftImpulse):0;
        if(movementInstance!=action.instance()||movementStart!=action.start()||movementForward!=forward||movementLeft!=left){
            NetworkHandler.sendToServer(new GuardianActionMovementPacket(action.instance(),action.start(),forward,left));
            movementInstance=action.instance();movementStart=action.start();movementForward=forward;movementLeft=left;
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void nativeDodgeInput(MovementInputUpdateEvent event) {
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||event.getEntity()!=player||!player.isAlive()||player.isRemoved()||player.level()!=mc.level)return;
        var action=actions.get(player.getId());
        if(action==null||action.player()!=player||!HunterActionRules.nativeDodge(action.kind()))return;
        long elapsed=player.level().getGameTime()-action.start();
        if(elapsed<0||elapsed>=action.duration())return;
        // The server owns this sample's horizontal root motion. Leave raw keys
        // untouched so held movement resumes naturally after END or cancellation.
        var input=event.getInput();
        input.forwardImpulse=0;input.leftImpulse=0;
        input.up=false;input.down=false;input.left=false;input.right=false;
    }
    public static void receive(GuardianActionPacket packet) {
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        if(world!=mc.level){reset();world=mc.level;}
        // Identity zero exists only for source-compatible historical Java fixtures.
        if(!GuardianActionIdentity.valid(packet.instance()))return;
        var sequence=sequences.computeIfAbsent(packet.entityId(),ignored->new GuardianActionSequence());
        var entity=mc.level.getEntity(packet.entityId());
        var p=entity instanceof AbstractClientPlayer actor?actor:null;
        if(NativeHunterAirActionClient.receive(packet,p))return;
        if(packet.action()==GuardianActionPacket.CLEAR_ALL){
            var overlay=glideOverlays.get(packet.entityId());boolean retiredOverlay=false;
            if(overlay!=null){boolean present=overlay.present();overlay.retireClear(packet.instance());retiredOverlay=present&&!overlay.present();if(!overlay.present())glideOverlays.remove(packet.entityId());}
            boolean accepted=sequence.acceptsClear(packet.instance());var current=actions.get(packet.entityId());
            if(accepted||retiredOverlay||current!=null&&current.player()==p&&GuardianGlideOverlayState.retiredBy(current.instance(),packet.instance())){
                NativeWarlockGlideClient.acceptedAction(packet);NativeBladeRootMotionClient.accepted(packet);
            }
            if(p!=null)com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.clearOwner(p,packet.instance());
            // The ledger may remember the newer, already-ended throw while the visual restored an older glide.
            if(p!=null&&(accepted||current!=null&&current.player()==p&&GuardianGlideOverlayState.retiredBy(current.instance(),packet.instance()))){
                // The retained glide may have been accepted after fire_1. A
                // barrier retiring only the older fire must preserve that glide.
                if(current!=null&&current.player()==p&&NativeWarlockSuperMotion.completedAction(current.kind())
                        &&overlay!=null&&overlay.current(p,p.level(),p.level().getGameTime(),normalGlideEligible(p))!=null)end(p);
                else clear(p);
            }
            return;
        }
        if(packet.action()==GuardianActionPacket.STOP||packet.action()==GuardianActionPacket.STOP_SLIDE||packet.action()==GuardianActionPacket.STOP_LIFT){
            var overlay=glideOverlays.get(packet.entityId());boolean retiredOverlay=false;
            if(overlay!=null){boolean present=overlay.present();overlay.retireStop(packet.instance());retiredOverlay=present&&!overlay.present();if(!overlay.present())glideOverlays.remove(packet.entityId());}
            var current=actions.get(packet.entityId());
            boolean owned=current!=null&&current.player()==p;
            boolean accepted=sequence.acceptsOwnedStop(packet.instance(),owned?current.instance():0);
            if(accepted||retiredOverlay){NativeWarlockGlideClient.acceptedAction(packet);NativeBladeRootMotionClient.accepted(packet);}
            if(accepted){
                if(p==blinkViewer)blinkViewer=null;end(p);
            }
            return;
        }
        if(p==null||!p.isAlive()||p.isRemoved())return;
        if(!GuardianActionDefinitions.supportedBody(packet.action(),packet.bodyAction()))return;
        var preceding=actions.get(p.getId());
        if(preceding!=null&&preceding.player()!=p)end(preceding.player());
        // The server publishes the actual action lifetime. This receiver checks
        // publication ordering and expiry, not a second hardcoded duration budget.
        if(!Float.isFinite(packet.dx())||!Float.isFinite(packet.dz()))return;
        if(HunterActionRules.nativeDodge(packet.action())&&!Float.isFinite(packet.facing()))return;
        long now=mc.level.getGameTime();
        if(NativeSkillClientClock.ownAction(packet.action())){
            if(!NativeSkillClientClock.bind(p.getId(),packet.instance(),packet.start(),packet.serverPublishedTick(),GuardianActionClient.class,()->{var a=actions.get(packet.entityId());return a!=null&&GuardianActionIdentity.cast(a.instance())==GuardianActionIdentity.cast(packet.instance())||NativeRoamingSuperClient.ownsClock(packet.entityId(),packet.instance());}))return;
            now=(long)Math.floor(NativeSkillClientClock.serverTicks(p.getId(),packet.instance(),0));
        }
        if(packet.bodyAction()==STORM_GLIDE_EXIT_BODY&&packet.layerStart()>packet.start())return;
        if(publicationTimedAction(packet.action())||stormGlideBody(packet.bodyAction())||com.atlanticpho.destiny2mod.ability.NativeArcStaffAttackSource.action(packet.action())){
            if(packet.serverPublishedTick()<packet.start())return;
            now=packet.serverPublishedTick(); // Actual publication age, independent of SetTime corrections.
        }
        var reference=sequenceActors.get(p.getId());
        boolean reentry=reference!=null&&reference.get()!=p;
        if(!sequence.acceptOwned(packet.action(),packet.start(),packet.duration(),now,actionKind(p),packet.instance())
            &&!(reentry&&sequence.resumeOwned(packet.action(),packet.start(),packet.duration(),now,packet.instance())))return;
        sequenceActors.put(p.getId(),new java.lang.ref.WeakReference<>(p));
        NativeWarlockGlideClient.acceptedAction(packet);
        NativeBladeRootMotionClient.accepted(packet);
        // Accepted glide and its same-cast exit keep their own clocks under an
        // independent cast. The exit cannot replace the foreground skill.
        if(!stormGlideBody(packet.bodyAction())&&preceding!=null&&preceding.player()==p
                &&(packet.action()==38&&NativeWarlockSuperMotion.completedAction(preceding.kind())
                    ||packet.action()==39&&GuardianGlideOverlayState.throwAction(preceding.kind()))
                &&normalGlideEligible(p)&&preceding.motion().sample(mc.level.getGameTime(),0,SuperClient.active(p)).active()){
            var glideDefinition=GuardianActionDefinitions.resolve(packet.action(),p.getMainHandItem().getItem() instanceof net.minecraft.world.item.SwordItem,
                p==mc.player&&mc.options.getCameraType().isFirstPerson(),p.getYRot(),packet.dx(),packet.dz());
            var glideMotion=new GuardianActionMotion(glideDefinition,GuardianMotionClips.get(glideDefinition.clip()),packet.start(),packet.duration());
            var glide=new Action(p,packet.action(),packet.start(),packet.duration(),p.getYRot(),packet.dx(),packet.dz(),packet.instance(),glideMotion);
            var overlay=new GuardianGlideOverlayState<Action>();
            if(overlay.cover(p,p.level(),packet.action(),SuperClient.active(p),packet.start(),packet.duration(),packet.instance(),preceding.kind(),preceding.instance(),glide)){
                glideOverlays.put(p.getId(),overlay);return;
            }
        }
        if(p==mc.player) {
            if(packet.action()==GuardianActionPacket.ARC_STAFF_GUARD)SuperClient.staffGuardCamera();
            if(packet.action()==86)SuperClient.beginHammerCamera(p,packet.instance());
            if(packet.action()==119)com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeldSource.beginCamera(p,packet.instance());
            boolean importedMelee=com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.nativeAction(packet.action())||com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.nativeAction(packet.action())||com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.nativeAction(packet.action())||packet.action()==22&&com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.directionalAvailable(489583098L);
            boolean independentFP=NativeGuardianFPAssets.get(packet.action())!=null||com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.ownsAction(packet.action());
            if(independentFP&&cameraOwner!=null)restoreCastCamera();
            if(packet.action()==HUNTER_BLINK){blinkViewer=p;blinkViewStart=packet.start();}
            else blinkViewer=null;
            if(!importedMelee&&!HunterActionRules.dodge(packet.action())&&packet.action()!=NATIVE_SNARE_BOMB&&packet.action()!=26&&packet.action()!=24&&packet.action()!=3&&packet.action()!=4&&packet.action()!=7&&packet.action()!=14&&packet.action()!=15&&packet.action()!=20&&packet.action()!=21&&cameraOwner!=null)restoreCastCamera();
            // Imported body casts use the existing temporary TP policy. This does not imply a decoded native FP clip.
            if(!SuperClient.roamingCameraOwned(p)&&!com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeldSource.cameraOwned(p)&&!independentFP&&(importedMelee||HunterActionRules.dodge(packet.action())||packet.action()==NATIVE_SNARE_BOMB||packet.action()==26||packet.action()==24||packet.action()==7||packet.action()==14||packet.action()==15||packet.action()==20||packet.action()==21||((packet.action()==3||packet.action()==4)&&com.atlanticpho.destiny2mod.config.client.RenderConfig.BARRICADE_THIRD_PERSON.get()))) {
                cameraOwner=p;mc.options.setCameraType(castCamera.begin(mc.options.getCameraType()));
            }
        }
        if(packet.action()==GuardianActionPacket.SLIDE) {
            if(p==mc.player&&(!mc.options.keyShift.isDown()||mc.screen!=null)) {
                NetworkHandler.sendToServer(new GuardianSlidePacket(0));return;
            }
            var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());s.active=true;s.start=packet.start();s.dx=packet.dx();s.dz=packet.dz();
            if(p==mc.player)slideSprintPending=true;
            GuardianSlideEvents.forcePose(p);
        }
        // A replacement must also release the preceding slide's collision pose.
        if(packet.action()!=GuardianActionPacket.SLIDE&&p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active)releaseSlide(p);
        float facing=(HunterActionRules.nativeDodge(packet.action())||packet.action()==22&&Float.isFinite(packet.facing()))?packet.facing()
            :(com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.seismic(packet.action())||packet.action()==11)?(float)Math.toDegrees(Math.atan2(-packet.dx(),packet.dz())):p.getYRot();
        var definition=GuardianActionDefinitions.resolve(packet.action(),packet.bodyAction(),p.getMainHandItem().getItem() instanceof net.minecraft.world.item.SwordItem,
            p==mc.player&&mc.options.getCameraType().isFirstPerson(),facing,packet.dx(),packet.dz());
        definition=NativeWarlockBlinkMotion.resolve(p,definition,packet.dx());
        java.util.function.DoubleUnaryOperator elapsed=null;
        if(publicationTimedAction(packet.action())||stormGlideBody(packet.bodyAction())){
            var clock=new NativeSkillCastClock(packet.start(),packet.serverPublishedTick(),
                    NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false)));
            elapsed=partial->clock.elapsedTicks(NativeSkillClientClock.eventOrdinal((float)partial));
        }else if(com.atlanticpho.destiny2mod.ability.NativeArcStaffAttackSource.action(packet.action())){
            elapsed=NativeArcStaffAttackMotion.elapsedProvider(packet);
        }else if(NativeSkillClientClock.ownAction(packet.action())){
            elapsed=NativeSkillClientClock.elapsedProvider(p.getId(),packet.instance());
        }
        // The packet owns the strike clock. Its Work18 request owns the clip,
        // so no fixed preview pose can reach the skin while selection is pending.
        var clip=definition.clip().isEmpty()?null:GuardianMotionClips.get(definition.clip());
        if(packet.bodyAction()==GuardianActionPacket.CRACKSHOT_SUPPORTED||packet.bodyAction()==GuardianActionPacket.CRACKSHOT_AIR)
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.solarMotion(p,packet.instance(),packet.start(),packet.start()+packet.duration(),false);
        var motion=new GuardianActionMotion(definition,clip,packet.start(),packet.duration(),elapsed);
        if(stormGlideBody(packet.bodyAction()))NativeStormtranceGlideExit.accept(motion,packet.start()-packet.layerStart());
        if(GuardianGlideOverlayState.throwAction(packet.action())&&preceding!=null&&preceding.player()==p&&GuardianGlideOverlayState.movementAction(preceding.kind())){
            var overlay=new GuardianGlideOverlayState<Action>();
            if(overlay.cover(p,p.level(),preceding.kind(),SuperClient.active(p),preceding.start(),preceding.duration(),preceding.instance(),packet.action(),packet.instance(),preceding))glideOverlays.put(p.getId(),overlay);
            else dropGlideOverlay(p);
        }else if(!GuardianGlideOverlayState.throwAction(packet.action())||preceding==null||preceding.player()!=p||!GuardianGlideOverlayState.throwAction(preceding.kind()))dropGlideOverlay(p);
        updateNamedOutputs(p,mc.getTimer().getGameTimeDeltaPartialTick(false));
        NativeArcStaffAttackMotion.accepted(p,packet,motion,mc.getTimer().getGameTimeDeltaPartialTick(false));
        fadingMotions.remove(p);
        actions.put(p.getId(),new Action(p,packet.action(),packet.start(),packet.duration(),facing,packet.dx(),packet.dz(),packet.instance(),motion));
        updateNamedOutputs(p,mc.getTimer().getGameTimeDeltaPartialTick(false));
        com.atlanticpho.destiny2mod.client.animation.NativeStormtranceDischarge.accepted(p,packet,motion);
        com.atlanticpho.destiny2mod.client.animation.NativeArcStaffStandingMotion.receive(packet);
        com.atlanticpho.destiny2mod.client.animation.NativeArcStaffTravelMotion.receive(packet);
        NativeFistsStandingMotion.receive(packet);
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stasisAction(p,packet);
        NativeSkillReleaseClient.started(p,packet.instance());
        com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.accepted(p,packet);
        if(packet.action()==141)com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.accepted(p,packet.instance());
        else if(packet.action()==144||packet.action()==187)
            com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.accepted(p);
        if((packet.action()!=3&&packet.action()!=4)||com.atlanticpho.destiny2mod.config.client.RenderConfig.BARRICADE_CAST_ANIMATION.get())
            GuardianAnimationBridge.play(p,definition.clip(),packet.start(),packet.duration());
        else GuardianAnimationBridge.stop(p);
    }
    // Light attacks use the charged Seismic body route. Work18 only selects
    // the super's heavy attack and cannot replace the shared shoulder clip.
    private static boolean fistsRequestedStrike(int kind){return kind==12;}
    /** Startup, strikes, idle publications and landing share the actual server-publication
     * age and local simulation ordinal. A corrected world clock must not reject or
     * seek startup while the same paid source effects have just been accepted. */
    private static boolean publicationTimedAction(int kind){
        return switch(kind){
            case 10,11,12,13,16,17,18,19,31,32,33,36,37,com.atlanticpho.destiny2mod.ability.NativeDaybreakEquipmentActions.PUT_AWAY -> true;
            default -> false;
        };
    }
    public static boolean awaitingPublication(AbstractClientPlayer player,long identity){
        var sequence=sequences.get(player.getId());
        var previous=sequenceActors.get(player.getId());
        return sequence==null||sequence.awaitingStart(identity,previous!=null&&previous.get()!=player);
    }
    /** The accepted Work18 key selects a clip for this exact foreground publication.
     * The same phase clock, game inputs and authority instance continue. */
    public static void fistsBodyRequest(AbstractClientPlayer player,long identity,
            com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.Action source,boolean holdLast,float sourceElapsedSeconds){
        sourceBodyRequest(player,identity,source,holdLast,sourceElapsedSeconds,false);
    }
    public static void thundercrashBodyRequest(AbstractClientPlayer player,long identity,
            com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.Action source,boolean holdLast,float sourceElapsedSeconds){
        sourceBodyRequest(player,identity,source,holdLast,sourceElapsedSeconds,true);
    }
    private static void sourceBodyRequest(AbstractClientPlayer player,long identity,
            com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.Action source,boolean holdLast,float sourceElapsedSeconds,boolean thundercrash){
        var current=actions.get(player.getId());
        if(current==null||current.player()!=player||current.instance()!=identity
                ||(thundercrash?current.kind()!=17&&current.kind()!=19:!fistsRequestedStrike(current.kind())))return;
        var clip=GuardianMotionClips.get(source.clip());
        if(clip==null)return;
        var definition=new GuardianActionDefinitions.Definition(current.kind(),source.clip(),
                holdLast?GuardianActionPlayback.Mode.HOLD:GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float sourceStart=current.motion().elapsedTicks(player.level().getGameTime(),partial)-sourceElapsedSeconds*20;
        var replacement=current.motion().withSource(definition,clip,sourceStart);
        actions.put(player.getId(),new Action(player,current.kind(),current.start(),current.duration(),current.facing(),current.dx(),current.dz(),identity,replacement));
        GuardianAnimationBridge.play(player,source.clip(),current.start(),current.duration());
    }
    public static float arcPoseWeight(AbstractClientPlayer player,float partial) {
        var action=actions.get(player.getId());
        if(action==null||action.player()!=player||(action.kind()!=6&&action.kind()!=7))return 0;
        float elapsed=player.level().getGameTime()-action.start()+partial;
        return Math.clamp(Math.min(elapsed/2f,(action.duration()-elapsed)/3f),0,1);
    }
    public static float throwTime(AbstractClientPlayer player,float partial) {
        var action=actions.get(player.getId());
        return action!=null&&action.player()==player&&(action.kind()==6||action.kind()==SKIP_THROW)
            ?player.level().getGameTime()-action.start()+partial:-1;
    }
    /** Existing accepted foreground actors for one action; no world population scan. */
    public static java.util.List<AbstractClientPlayer> actors(int kind){
        var currentLevel=Minecraft.getInstance().level;
        java.util.List<AbstractClientPlayer> result=null;
        for(var action:actions.values())if(action.kind()==kind&&action.player().level()==currentLevel
                &&currentLevel!=null&&currentLevel.getEntity(action.player().getId())==action.player()){
            if(result==null)result=new java.util.ArrayList<>();
            result.add(action.player());
        }
        return result==null?java.util.List.of():result;
    }
    public static int actionKind(net.minecraft.world.entity.LivingEntity player){var a=actions.get(player.getId());return a!=null&&a.player()==player?a.kind():NativeHunterAirActionClient.kind(player);}
    /** Read-only identity of the active server cast; fading poses have no held-prop ownership. */
    public static long actionInstance(net.minecraft.world.entity.LivingEntity player){var a=actions.get(player.getId());return a!=null&&a.player()==player?a.instance():NativeHunterAirActionClient.instance(player);}
    public static float actionTime(net.minecraft.world.entity.LivingEntity p,float partial){var a=actions.get(p.getId());return a!=null&&a.player()==p?(publicationTimedAction(a.kind())||NativeSkillClientClock.ownAction(a.kind())?a.motion().elapsedTicks(p.level().getGameTime(),partial):p.level().getGameTime()-a.start()+partial):NativeHunterAirActionClient.time(p,partial);}
    public static float meleeTime(AbstractClientPlayer player,float partial){var a=actions.get(player.getId());return a!=null&&a.player()==player&&a.kind()==9?player.level().getGameTime()-a.start()+partial:-1;}
    /** 连锁闪电（40）的施法时间：第一人称手臂与枪身下压共用。 */
    public static float castTime(AbstractClientPlayer player,float partial){var a=actions.get(player.getId());return a!=null&&a.player()==player&&a.kind()==40?player.level().getGameTime()-a.start()+partial:blinkTime(player,partial);}
    public static float blinkTime(AbstractClientPlayer player,float partial){
        float hunterTime=NativeHunterAirActionClient.blinkTime(player,partial);if(hunterTime>=0)return hunterTime;
        if(player!=blinkViewer||!player.isAlive())return -1;
        float t=player.level().getGameTime()-blinkViewStart+partial;
        return t>=0&&t<HunterActionRules.BLINK_FP_TICKS?t:-1;
    }
    public static boolean hideHeld(net.minecraft.world.entity.LivingEntity p){if(com.atlanticpho.destiny2mod.client.render.NativeSolarSuperSustain.suppressesEquipment(p))return true;if(com.atlanticpho.destiny2mod.client.render.NativeFistsEquipmentSuppression.actualEquippedItemsSuppressed(p))return true;if(com.atlanticpho.destiny2mod.client.render.NativeFistsWholeEquipmentHost.suppressesEquipment(p))return true;int a=actionKind(p);if(com.atlanticpho.destiny2mod.ability.NativeArcStaffAttackSource.action(a))return true;if(p instanceof net.minecraft.world.entity.player.Player player&&com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.active(player))return true;if(HunterActionRules.nativeMarksman(a)){var m=motion(p);return m!=null&&m.definition().clip().startsWith("solar_aspects/");}return com.atlanticpho.destiny2mod.ability.NativeDaybreakEquipmentActions.action(a)||com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.nativeAction(a)||com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.nativeAction(a)||com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.nativeAction(a)||HunterActionRules.nativeGambler(a)||a==NATIVE_SNARE_BOMB||a==HUNTER_BLINK||a==SKIP_THROW||a==ARC_STAFF_GUARD||a==ARC_STAFF_AIR_SLAM||a==ARC_STAFF_SWEEP_REVERSE||(a>=23&&a<=33)||(a>=36&&a<=40)||a==9||a==14||a==15||a==20||a==21||SuperClient.active(p);}
    /** Actual ordinary-gun input replaces only this own post-super visual.
     * The existing slot5 request retires it on the server before the gun packet. */
    public static void interruptDaybreakPutAway(){
        var mc=Minecraft.getInstance();var player=mc.player;if(player==null)return;
        var current=actions.get(player.getId());
        if(current==null||current.player()!=player
                ||current.kind()!=com.atlanticpho.destiny2mod.ability.NativeDaybreakEquipmentActions.PUT_AWAY)return;
        NetworkHandler.sendToServer(new AbilityRequestPacket(5));
        current.motion().stop(player.level().getGameTime(),true);end(player);
    }
    /** The exact clip and variant chosen when the action began, including resource-pack overrides. */
    public static GuardianActionMotion motion(net.minecraft.world.entity.LivingEntity entity) {
        var action=actions.get(entity.getId());
        if(action!=null&&action.player()==entity)return action.motion();
        var hunterAir=NativeHunterAirActionClient.motion(entity);if(hunterAir!=null)return hunterAir;
        return entity instanceof AbstractClientPlayer p?fadingMotions.get(p):null;
    }
    /** Independently accepted air movement, including while a cast owns the
     * visible upper body. The caller decides how to compose its presentation. */
    public static GuardianActionMotion airMovementMotion(net.minecraft.world.entity.LivingEntity entity){
        if(!(entity instanceof AbstractClientPlayer p)||!normalGlideEligible(p))return null;
        var hunterAir=NativeHunterAirActionClient.motion(p);if(hunterAir!=null)return hunterAir;
        var current=actions.get(p.getId());
        if(current!=null&&current.player()==p&&GuardianGlideOverlayState.movementAction(current.kind()))return current.motion();
        var overlay=glideOverlays.get(p.getId());
        var covered=overlay==null?null:overlay.current(p,p.level(),p.level().getGameTime(),true);
        return covered==null?null:covered.motion();
    }
    /** Wire identity of that same accepted movement, including a covered glide.
     * Reading this never samples or creates an animation/action. */
    public static long airMovementInstance(net.minecraft.world.entity.LivingEntity entity){
        var selected=airMovementMotion(entity);
        if(selected==null||!(entity instanceof AbstractClientPlayer p))return 0;
        if(selected==NativeHunterAirActionClient.motion(p))return NativeHunterAirActionClient.instance(p);
        var current=actions.get(p.getId());
        if(current!=null&&current.player()==p&&current.motion()==selected)return current.instance();
        var overlay=glideOverlays.get(p.getId());
        var covered=overlay==null?null:overlay.current(p,p.level(),p.level().getGameTime(),true);
        return covered!=null&&covered.motion()==selected?covered.instance():0;
    }
    public static MotionFrame motionFrame(net.minecraft.world.entity.LivingEntity entity,float partial) {
        if(entity instanceof AbstractClientPlayer player) {
            var arrival=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.frame(player,partial);if(arrival!=null)return arrival;
            var nativeAir=NativeGuardianAirPose.actionFrame(player,partial);if(nativeAir!=null)return nativeAir;
        }
        var motion=motion(entity);
        if(motion==null||!entity.isAlive()||entity.isRemoved()||entity.level()!=world)return null;
        var sample=motion.sample(entity.level().getGameTime(),partial,SuperClient.active(entity));
        if(!sample.active())return null;
        var frame=new MotionFrame(motion.definition(),motion.clip(),sample);
        if(entity instanceof AbstractClientPlayer player)frame=NativeGuardianSuperMotion.fullBody(player,frame,partial);
        return frame.clip()==null?null:frame;
    }
    public static boolean allowsArmMotion(AbstractClientPlayer player,GuardianActionDefinitions.Definition definition) {
        // Cast actions and supers animate the hand even while the hidden gun is still equipped.
        return definition.castArms()||!(player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.api.item.IGun)
            ||hideHeld(player);
    }
    public static org.joml.Quaternionf castJoint(net.minecraft.world.entity.LivingEntity entity,String bone,float partial) {
        // Without PlayerAnimator, keep armor on the same vanilla skeleton as the player skin.
        if(!PlayerAnimatorCompat.isInstalled()||!(entity instanceof AbstractClientPlayer player))return null;
        var frame=motionFrame(entity,partial);if(frame==null||!frame.clip().localRig())return null;
        int kind=frame.definition().action();
        if((kind==3||kind==4)&&!com.atlanticpho.destiny2mod.config.client.RenderConfig.BARRICADE_CAST_ANIMATION.get())return null;
        if(bone.endsWith("Arm")&&!allowsArmMotion(player,frame.definition()))return null;
        return GuardianActionPlayback.joint(frame.definition(),frame.clip(),bone,frame.sample());
    }
    public static float thrustAmount(float partial){var p=Minecraft.getInstance().player;if(p==null||actionKind(p)!=22)return 0;return (float)Math.sin(Math.PI*Math.clamp(actionTime(p,partial)/8,0,1));}
    @SubscribeEvent public static void thrustCamera(ViewportEvent.ComputeCameraAngles event){
        var mc=Minecraft.getInstance();if(mc.player==null||!mc.options.getCameraType().isFirstPerson())return;
        var a=actions.get(mc.player.getId());if(a==null||a.kind()!=22)return;
        float weight=thrustAmount((float)event.getPartialTick());double yaw=Math.toRadians(a.facing());
        float left=(float)(Math.cos(yaw)*a.dx()+Math.sin(yaw)*a.dz());event.setRoll(event.getRoll()+left*5*weight);event.setPitch(event.getPitch()+2*weight);
    }
    public static String mirrorBone(String bone){return GuardianActionDefinitions.mirrorBone(bone);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void blinkVisibility(RenderPlayerEvent.Pre event){
        if(NativeHunterAirActionClient.hidden(event.getEntity(),event.getPartialTick())||actionKind(event.getEntity())==HUNTER_BLINK&&HunterActionRules.blinkHidden(actionTime(event.getEntity(),event.getPartialTick())))event.setCanceled(true);
    }
    private static void clear(AbstractClientPlayer p){
        NativeThundercrashMotion.release(p);
        updateNamedOutputs(p,0);
        NativeArcStaffAttackMotion.retire(p);
        dropGlideOverlay(p);
        if(p==cameraOwner)restoreCastCamera();if(p==blinkViewer)blinkViewer=null;
        var current=actions.get(p.getId());if(current!=null&&current.player()==p){actions.remove(p.getId());current.motion().stop(p.level().getGameTime(),true);}
        releaseSlide(p);slidePoseRecovery.remove(p);fadingMotions.remove(p);GuardianAnimationBridge.stop(p,true);
    }
    private static void end(AbstractClientPlayer p) {
        NativeThundercrashMotion.release(p);
        updateNamedOutputs(p,0);
        boolean completedStaffExit=NativeArcStaffAttackMotion.release(p,0);
        if(p==cameraOwner)restoreCastCamera();
        var current=actions.get(p.getId());
        var removed=current!=null&&current.player()==p?actions.remove(p.getId()):null;
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());
        if(removed==null&&!s.active)return; // A late acknowledgement must not restart fade-out.
        releaseSlide(p);
        var overlay=glideOverlays.get(p.getId());
        if(removed!=null&&GuardianGlideOverlayState.throwAction(removed.kind())&&overlay!=null&&overlay.belongsTo(p)){
            var base=overlay.take(p,p.level(),p.level().getGameTime(),normalGlideEligible(p));glideOverlays.remove(p.getId());
            if(base!=null){
                removed.motion().stop(p.level().getGameTime(),true);fadingMotions.remove(p);actions.put(p.getId(),base);
                GuardianAnimationBridge.play(p,base.motion().definition().clip(),base.start(),base.duration());return;
            }
        }else if(removed!=null)dropGlideOverlay(p);
        // A retained completed pose owns its exit presentation. Raw full-turn
        // attack clips still use immediateStop; do not Euler-fade those turns.
        boolean immediate=removed!=null&&!completedStaffExit&&HunterActionRules.immediateStop(removed.kind());
        if(removed!=null){removed.motion().stop(p.level().getGameTime(),immediate);if(!immediate)fadingMotions.put(p,removed.motion());}
        GuardianAnimationBridge.stop(p,immediate);
    }
    private static void dropGlideOverlay(AbstractClientPlayer p){var state=glideOverlays.get(p.getId());if(state!=null&&state.belongsTo(p)){state.clear();glideOverlays.remove(p.getId());}}
    private static boolean normalGlideEligible(AbstractClientPlayer p){return p.isAlive()&&!p.isRemoved()&&p.level()==world&&!p.onGround()&&!p.isInWaterOrBubble()&&!p.isInLava()&&!p.isPassenger()&&!p.getAbilities().flying&&!p.onClimbable()&&!p.isFallFlying();}
    private static void releaseSlide(AbstractClientPlayer p) {
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());
        if(s.active){slidePoseRecovery.put(p,p.level().getGameTime()+6);s.active=false;if(p.getForcedPose()==Pose.SWIMMING)p.setForcedPose(null);}
    }
    private static void reset(){
        clearNamedOutputs();
        movementInstance=0;
        for(var a:actions.values()){releaseSlide(a.player());a.motion().stop(a.player().level().getGameTime(),true);GuardianAnimationBridge.stop(a.player(),true);}
        fadingMotions.forEach((p,motion)->GuardianAnimationBridge.stop(p,true));
        actions.clear();glideOverlays.values().forEach(GuardianGlideOverlayState::clear);glideOverlays.clear();fadingMotions.clear();if(cameraOwner!=null)restoreCastCamera();blinkViewer=null;slidePoseRecovery.clear();crouchHeld=false;jumpHeld=false;wasSprinting=false;resumeSprintTicks=0;slideSprintPending=false;
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ClientTickEvent.Pre event) {
        var mc=Minecraft.getInstance();if(world!=mc.level){reset();world=mc.level;}
        namedOutputs.removeIf((actor,state)->actor.isRemoved()||!actor.isAlive()||actor.level()!=mc.level);
        if(cameraOwner!=null&&(cameraOwner!=mc.player||cameraOwner.isRemoved()||!cameraOwner.isAlive()))restoreCastCamera();
        if(blinkViewer!=null&&(blinkViewer!=mc.player||blinkViewer.isRemoved()||!blinkViewer.isAlive()
            ||blinkViewer.level()!=mc.level||blinkViewer.level().getGameTime()-blinkViewStart>=HunterActionRules.BLINK_FP_TICKS))blinkViewer=null;
        if(mc.player==null||mc.level==null||mc.isPaused())return;
        fadingMotions.removeIf((actor,motion)->{
            boolean ended=actor.isRemoved()||!actor.isAlive()||actor.level()!=mc.level
                ||!motion.sample(mc.level.getGameTime(),0,SuperClient.active(actor)).active();
            if(ended)NativeArcStaffAttackMotion.retire(actor);
            return ended;
        });
        slidePoseRecovery.removeIf((actor,until)->actor.isRemoved()||!actor.isAlive()||actor.level()!=mc.level||until<=mc.level.getGameTime());
        var p=mc.player;boolean crouch=mc.options.keyShift.isDown(),jump=mc.options.keyJump.isDown();
        glideOverlays.entrySet().removeIf(entry->{var top=actions.get(entry.getKey());boolean keep=top!=null&&GuardianGlideOverlayState.throwAction(top.kind())&&entry.getValue().activeFor(top.player(),world,mc.level.getGameTime(),normalGlideEligible(top.player()));if(!keep)entry.getValue().clear();return !keep;});
        // The cast is the visible pose, but it cannot stop LocalPlayer's
        // accepted lift integration. Server packets alone do not supply the
        // same per-tick gravity integration as the local player.
        var covered=glideOverlays.get(p.getId());
        var air=covered==null?null:covered.current(p,world,mc.level.getGameTime(),normalGlideEligible(p));
        if(air!=null)applyLiftVelocity(p,air,mc.level.getGameTime()-air.start());
        if(mc.screen==null) {
            if(slideSprintPending&&!crouch&&crouchHeld){resumeSprintTicks=4;slideSprintPending=false;}
            if(GuardianSlideEvents.isSliding(p)) {
                if(jump&&!jumpHeld||!crouch&&crouchHeld) {
                    NetworkHandler.sendToServer(new GuardianSlidePacket(jump&&!jumpHeld?2:0));end(p);
                    if(!crouch)resumeSprintTicks=4;
                }
            }else if(crouch&&!crouchHeld&&(p.isSprinting()||wasSprinting)&&GuardianSlideEvents.eligible(p))
                NetworkHandler.sendToServer(new GuardianSlidePacket(1));
        } else {slideSprintPending=false;if(GuardianSlideEvents.isSliding(p)){NetworkHandler.sendToServer(new GuardianSlidePacket(0));end(p);}}
        crouchHeld=crouch;jumpHeld=jump;wasSprinting=p.isSprinting();
        if(actions.isEmpty())return;
        // end() can replace a completed overlay with its underlying glide in this same map.
        for(var a:actions.values().toArray(new Action[actions.size()])) {
            var actor=a.player();long elapsed=publicationTimedAction(a.kind())||NativeSkillClientClock.ownAction(a.kind())?(long)Math.floor(a.motion().elapsedTicks(mc.level.getGameTime(),0)):mc.level.getGameTime()-a.start();
            if(actor.isAlive()&&!actor.isRemoved()&&actor.level()==mc.level)updateNamedOutputs(actor,0);
            if(actor.isRemoved()||!actor.isAlive()||actor.level()!=mc.level||(elapsed>=a.duration()&&!(a.kind()==13&&SuperClient.active(actor)))||elapsed< -2
                ||((a.kind()==GuardianActionPacket.AIR_JUMP||a.kind()==5||a.kind()==34||a.kind()==35||a.kind()==38)&&elapsed>2&&actor.onGround())
                ||((a.kind()==34||a.kind()==35||a.kind()==38)&&(actor.isInWaterOrBubble()||actor.isInLava()||actor.isPassenger()||actor.getAbilities().flying||actor.onClimbable()))
                ||(a.kind()==5&&(actor.isInWaterOrBubble()||actor.isInLava()||actor.isPassenger()||actor.getAbilities().flying||actor.onClimbable()))){end(actor);continue;}
            if(actor==p)applyLiftVelocity(p,a,elapsed);
            if(a.kind()==18){actor.yBodyRot=actor.getYRot();actor.yBodyRotO=actor.yBodyRot;}
            if(com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.seismic(a.kind())||a.kind()==11||HunterActionRules.dodge(a.kind())){actor.yBodyRot=a.facing();actor.yBodyRotO=a.facing();}
            if(a.kind()==GuardianActionPacket.SLIDE) {
                GuardianSlideEvents.forcePose(actor);
                if(actor==p) {
                    var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());var equipped=GuardianSkillClient.elementalLoadout;
                    double speed=SlideRules.speed((int)Math.max(0,elapsed))
                        *(p==Minecraft.getInstance().player&&equipped!=null&&equipped.aspects().contains(com.atlanticpho.destiny2mod.ability.StasisPassives.CRYO)?1.55:1);
                    p.setSprinting(false);p.setDeltaMovement(s.dx*speed,Math.min(0,p.getDeltaMovement().y),s.dz*speed);
                }
            }
        }
    }
    private static void applyLiftVelocity(AbstractClientPlayer p,Action a,long elapsed){
        if(a.kind()!=5||elapsed<0||elapsed>=(Math.round(a.dx())==com.atlanticpho.destiny2mod.ability.GuardianMobility.Mode.HIGH_LIFT.ordinal()?40:RocketLiftRules.POWERED_TICKS))return;
        var velocity=p.getDeltaMovement();p.setDeltaMovement(velocity.x,com.atlanticpho.destiny2mod.ability.GuardianMobility.liftVelocity(p,(int)elapsed,velocity.y,Math.round(a.dx())),velocity.z);
    }
    @SubscribeEvent public static void post(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();var p=mc.player;
        NativeSolarSuperMovementClient.tick();
        com.atlanticpho.destiny2mod.client.animation.NativeArcStaffTravelMotion.tick();
        if(resumeSprintTicks<=0||mc.isPaused())return;
        resumeSprintTicks--;
        if(p==null||mc.screen!=null||!mc.options.keyUp.isDown()||mc.options.keyShift.isDown()
            ||!p.isAlive()||p.isPassenger()||p.isUsingItem()||p.isInWaterOrBubble()
            ||(p.getFoodData().getFoodLevel()<=6&&!p.getAbilities().mayfly)) {resumeSprintTicks=0;return;}
        // After vanilla updates crouching/input; it synchronizes sprint to the server.
        if(!GuardianSlideEvents.isSliding(p)&&!p.horizontalCollision)p.setSprinting(true);
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){reset();NativeSolarSuperMovementClient.reset();sequences.clear();sequenceActors.clear();world=null;}
}
