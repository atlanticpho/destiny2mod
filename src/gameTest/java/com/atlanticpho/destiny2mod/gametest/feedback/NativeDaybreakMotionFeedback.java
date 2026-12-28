package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.NativeDaybreakActions;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** One existing batch case. Real keys/normal ability requests drive it; the
 * RETURN probes and skin callback only observe actual consumers. Air samples
 * retain their actual returned Clip owner across pre-world/cache queries. */
public final class NativeDaybreakMotionFeedback {
    private static final long DAYBREAK=2274196886L;
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Set<String> BONES=Set.of("torso","head","leftArm","rightArm","leftLeg","rightLeg");
    private static final List<Set<Integer>> NEW_DIRECTIONS=List.of(Set.of(402,1412,1414,78),Set.of(1420,400,1411,1417),Set.of(404,1410,1415),Set.of(406,1413,1416));
    private static final Map<String,Integer> AIR_ACTIONS=Map.of("double_jump",76,"airborne",1428,"glide_activate",1426,"glide",1425,"glide_deactivate",1427);
    private static Path output;private static String candidate;private static Run current;
    private record AirWitness(String action,int bank,String source,float time,int channels,long frame,long tick,
                              boolean world,boolean shadow,JsonObject actualDynamicOutput){}
    private static final class AirScope {
        final String method;final Player owner;final Object level;final long parent;
        final List<AirWitness> sources=new ArrayList<>();
        AirScope(String method,Player owner,Run r){this.method=method;this.owner=owner;level=owner.level();parent=r.parent;}
    }
    private static final class AirOwner {
        final Player owner;final Object level;final long parent;final String method;final List<AirWitness> sources;
        long returnedFrame;
        AirOwner(AirScope scope){owner=scope.owner;level=scope.level;parent=scope.parent;method=scope.method;sources=List.copyOf(scope.sources);}
        boolean matches(Player player,Run r){return owner==player&&level==player.level()&&parent==r.parent;}
    }
    private record Swing(int action,long instance,String source,float sourceTime){}
    private static final class Seen {
        final long frame,parent,tick;final String phase;final boolean sprinting,grounded;final double speed;
        final Set<Integer> ground=new TreeSet<>(),air=new TreeSet<>();
        final IdentityHashMap<GuardianMotionClips.Clip,Set<String>> skins=new IdentityHashMap<>();
        final IdentityHashMap<GuardianMotionClips.Clip,AirOwner> airOwners=new IdentityHashMap<>();
        AirOwner consumedAir;
        final IdentityHashMap<GuardianMotionClips.Clip,Swing> swingPoses=new IdentityHashMap<>();
        final Map<Integer,Map<String,Vec3f>> exitSkinDraws=new HashMap<>();
        boolean joinedGlideExit;
        Swing drawnSwing;
        boolean landing,committed;float landingTime=Float.NaN;
        Seen(Player p,Run r){frame=GuardianPoseSockets.frame();parent=r.parent;tick=p.level().getGameTime();phase=r.phase;
            sprinting=p.isSprinting();grounded=p.onGround();speed=Math.hypot(p.getX()-p.xo,p.getZ()-p.zo);}
    }
    private static final class Run {
        final Spec spec;final JsonArray inputs=new JsonArray(),samples=new JsonArray();final Set<String> failures=new LinkedHashSet<>();
        final LinkedHashMap<Long,Seen> frames=new LinkedHashMap<>();final Map<Integer,Integer> ground=new TreeMap<>(),air=new TreeMap<>();
        final Map<String,Integer> saved=new HashMap<>();
        final Deque<AirScope> airScopes=new ArrayDeque<>();
        final IdentityHashMap<GuardianMotionClips.Clip,AirOwner> airClips=new IdentityHashMap<>();
        final Deque<GuardianMotionClips.Clip> airClipOrder=new ArrayDeque<>();
        String phase="await_paid";long parent,live=-1,glide=-1,landingTick=-1,groundAfterPlatform=-1,cancel=-1,glideCancelTick=-1;
        long authorityExpiry=-1;
        boolean standingLook,crouchedLook,standingReady,crouchedReady;
        long glideAuthorityInstance,exitAuthorityInstance;
        int exitLayerBoneCalls,exitFallbackBoneCalls;
        final JsonArray glideExitSkinFrames=new JsonArray();
        float descentFallDistance;
        String exitKind;
        int groundFireTicks,airFireTicks;boolean groundFireRequested,airFireRequested,followupRequested;
        final Set<Integer> observedSwings=new LinkedHashSet<>();
        final Map<String,JsonObject> pictures=new LinkedHashMap<>();
        final Map<String,JsonObject> swordMaterials=new LinkedHashMap<>();
        final Map<String,Integer> swordReads=new HashMap<>();
        CameraType startingCamera,restoredCamera;
        long startupCameraCast,firstStartupCameraFrame=-1,lastStartupCameraFrame=-1,normalViewFrame=-1;
        int age,skinFrames,slowFrames,sprintFrames,landingFrames,airSourceWitnesses,airSourceReturns,airCachedReturns,airSkinJoins;float landingMin=Float.POSITIVE_INFINITY,landingMax=-1;
        int dynamicMovingFrames;float directionMinX=Float.POSITIVE_INFINITY,directionMaxX=Float.NEGATIVE_INFINITY,
            directionMinY=Float.POSITIVE_INFINITY,directionMaxY=Float.NEGATIVE_INFINITY;
        int activationFrames,activationIndependentFrames;float activationMin=Float.POSITIVE_INFINITY,activationMax=Float.NEGATIVE_INFINITY;
        final Set<Long> activationInstances=new LinkedHashSet<>();
        boolean requested,platform,jump,glideRequested,glideCancel,serverGlide,serverAir,landingRetired,exited,finished;
        Run(Spec spec){this.spec=spec;}
    }
    public static void configure(Path directory,String sha){output=directory.resolve("daybreak-motion/receipt.json");candidate=sha;current=null;}
    private static boolean handles(Spec spec){return spec.kind().equals("daybreak_motion");}
    public static void begin(Spec spec){if(handles(spec))current=new Run(spec);}
    private static void keys(Minecraft mc,boolean forward,boolean back,boolean left,boolean right,boolean sprint,boolean crouch,boolean jump){
        mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(back);mc.options.keyLeft.setDown(left);mc.options.keyRight.setDown(right);
        mc.options.keySprint.setDown(sprint);mc.options.keyShift.setDown(crouch);mc.options.keyJump.setDown(jump);
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    private static JsonObject event(Run r,String input,long now){var row=new JsonObject();row.addProperty("input",input);row.addProperty("client_tick",now);row.addProperty("age",r.age);r.inputs.add(row);return row;}
    private static void turn(Run r,Minecraft mc,Snapshot server,float degrees,String input,long now){
        float before=mc.player.getYRot();
        mc.player.turn(degrees/.15,0);
        var row=event(r,input,now);row.addProperty("yaw_before",before);row.addProperty("yaw_after",mc.player.getYRot());
        row.addProperty("server_horizontal_velocity",server.horizontalVelocity());row.addProperty("crouching",mc.player.isCrouching());
    }
    private static void phase(Run r,String next,long now){if(r.phase.equals(next))return;r.phase=next;event(r,"phase_"+next,now);}
    public static void tick(Minecraft mc,Spec spec,Snapshot server,int age,long now){
        var r=current;if(r==null||r.finished||!r.spec.id().equals(spec.id())||mc.player==null)return;
        r.age=age;
        keys(mc,false,false,false,false,false,false,false);
        if(server==null||!server.id().equals(spec.id()))return;
        if(age>=8&&!r.requested){r.startingCamera=mc.options.getCameraType();NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.requested=true;event(r,"normal_slot3_paid_request",now);}
        var applied=com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera.lastApplied();
        if(r.requested&&applied!=null&&applied.owner()==mc.player.getId()&&applied.inventory()==DAYBREAK){
            if(applied.profile().equals("80C38D57")&&applied.selection().equals("MC_actual_source_Work21_80C348B1_W1")){
                if(r.normalViewFrame>=0)r.failures.add("daybreak_start_camera_replayed_after_source_end");
                r.startupCameraCast=applied.identity();
                if(r.firstStartupCameraFrame<0)r.firstStartupCameraFrame=applied.frame();
                r.lastStartupCameraFrame=applied.frame();
            }else if(r.live>=0&&r.normalViewFrame<0&&r.lastStartupCameraFrame>=0&&applied.frame()>r.lastStartupCameraFrame){
                r.normalViewFrame=applied.frame();
            }
        }
        var state=NativeRoamingSuperClient.state(mc.player);
        if(state!=null&&state.inventoryHash()==DAYBREAK&&server.superHash()==DAYBREAK&&server.superCast()==state.castId()
            &&server.superCast()>0&&server.superCharge()<com.atlanticpho.destiny2mod.ability.FistsRules.CHARGE){
            if(mc.options.getCameraType().isFirstPerson())r.failures.add("first_person_during_paid_daybreak");
            if(r.parent==0){r.parent=state.castId();event(r,"actual_server_and_client_paid_parent",now);}
            else if(r.parent!=state.castId())r.failures.add("paid_parent_changed_inside_one_case");
        }
        int action=GuardianActionClient.actionKind(mc.player);
        if(r.live<0&&r.parent>0&&state!=null&&state.castId()==r.parent&&state.consumesWeapons()&&server.grounded()&&mc.player.onGround()
            &&action!=87&&action!=98&&action!=261&&server.throwAction()!=87&&server.throwAction()!=98&&server.throwAction()!=261){
            r.live=now;phase(r,"idle",now);
        }
        var authority=server.actualRoamingState();
        if(r.parent>0&&authority!=null&&authority.castIdentity()==r.parent&&authority.inventoryHash()==DAYBREAK)
            r.authorityExpiry=server.tick()+authority.remainingTicks();
        if(r.glideAuthorityInstance>0&&server.airAction()==39&&GuardianActionIdentity.cast(server.airCast())==GuardianActionIdentity.cast(r.glideAuthorityInstance))
            r.exitAuthorityInstance=server.airCast();
        if(r.live<0)return;
        int t=(int)(now-r.live);
        // Keep the landing and its six-tick retirement inside the same paid cast after three sword costs.
        if(t<4)phase(r,"idle",now);
        else if(t<18){phase(r,"slow_walk",now);keys(mc,(t%6)<3,false,false,false,false,false,false);}
        else if(t<29){phase(r,"forward",now);keys(mc,true,false,false,false,false,false,false);}
        else if(t<40){phase(r,"backward",now);keys(mc,false,true,false,false,false,false,false);}
        else if(t<54){phase(r,"left",now);keys(mc,false,false,true,false,false,false,false);}
        else if(t<71){phase(r,"right",now);keys(mc,false,false,false,true,false,false,false);}
        else if(t<85){phase(r,"sprint",now);keys(mc,true,false,false,false,true,false,false);}
        else if(t<93){phase(r,"crouch_walk",now);keys(mc,true,false,false,false,false,true,false);}
        else if(!r.standingLook||t<113){
            phase(r,"stationary_standing_turn",now);
            if(!r.standingLook&&r.standingReady&&mc.player.onGround()&&!mc.player.isCrouching()&&server.grounded()&&server.horizontalVelocity()<.01){
                r.standingLook=true;turn(r,mc,server,60,"stationary_look_right_60",now);
            }
        }else if(!r.crouchedLook||t<128){
            phase(r,"stationary_crouched_turn",now);
            keys(mc,false,false,false,false,false,true,false);
            if(!r.crouchedLook&&r.crouchedReady&&mc.player.onGround()&&mc.player.isCrouching()&&server.grounded()&&server.horizontalVelocity()<.01){
                r.crouchedLook=true;turn(r,mc,server,-60,"crouched_look_left_60",now);
            }
        }else {
            if(!r.platform){mc.player.connection.sendCommand("d2motionfeedback daybreak_motion_platform");r.platform=true;phase(r,"platform_prepare",now);event(r,"restricted_actual_platform_prepare_once",now);}
            // Move off the real five-block platform before releasing forward.
            // Jumping vertically above it would land back on its top and could
            // never cover a genuine hard landing onto the arena below.
            if(r.jump&&!r.glideCancel&&mc.player.getZ()<4)keys(mc,true,false,false,false,false,false,false);
            // Wait for the actual server teleport and actual ground collision.
            if(!r.jump&&server.y()>96.5&&mc.player.getY()>96.5&&server.grounded()&&mc.player.onGround()){
                keys(mc,true,false,false,false,false,false,true);r.jump=true;phase(r,"real_platform_jump",now);event(r,"actual_jump_key",now);
            }
            if(r.jump&&!mc.player.onGround()&&!server.grounded()){
                r.serverAir=true;
                if(!r.glideRequested&&mc.player.getDeltaMovement().y>0){
                    NetworkHandler.sendToServer(new GuardianJumpPacket());r.glideRequested=true;phase(r,"real_glide",now);event(r,"normal_air_jump_request_starts_glide",now);
                }
            }
            if(r.glideRequested&&server.airAction()==38&&server.airCast()>0&&server.tick()>=server.airStart()&&server.tick()<server.airStart()+server.airDuration()){
                r.serverGlide=true;if(r.glide<0){r.glide=now;r.glideAuthorityInstance=server.airCast();event(r,"actual_server_glide38",now);}
            }
            if(r.glide>=0&&!r.glideCancel&&r.followupRequested&&r.pictures.containsKey("air-swing-266")
                    &&r.air.getOrDefault(1425,0)>0&&server.airAction()==38&&server.tick()<server.airStart()+server.airDuration()
                    &&!NativeDaybreakActions.isFire(action)
                    &&!(NativeDaybreakActions.isFire(server.throwAction())&&server.tick()<server.throwStart()+server.throwDuration())){
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.glideCancel=true;r.glideCancelTick=now;phase(r,"natural_fall_after_glide",now);event(r,"normal_air_jump_request_stops_glide",now);
            }
            if(r.glideCancel&&!server.grounded()&&!mc.player.onGround()){
                long falling=now-r.glideCancelTick;
                // Real movement input exercises the restored airborne pose-space;
                // no source weight, pose or physical velocity is injected.
                keys(mc,false,falling>=8&&falling<16,falling<8,false,false,false,false);
            }
            if(r.glideCancel&&!mc.player.onGround())r.descentFallDistance=Math.max(r.descentFallDistance,mc.player.fallDistance);
            if(r.serverAir&&server.grounded()&&mc.player.onGround()&&r.groundAfterPlatform<0){
                r.groundAfterPlatform=now;phase(r,"actual_landing",now);
                var row=event(r,"actual_server_client_ground_contact",now);
                row.addProperty("server_y",server.y());row.addProperty("client_y",mc.player.getY());
                row.addProperty("client_descent_fall_distance",r.descentFallDistance);
                row.addProperty("authority_parent",server.superCast());row.addProperty("authority_remaining_ticks",authority==null?0:authority.remainingTicks());
            }
        }
        if(state!=null&&state.castId()==r.parent){
            if(!r.groundFireRequested&&t>=43&&t<50&&mc.player.onGround()){
                mc.options.keyAttack.setDown(true);
                r.groundFireRequested=true;event(r,"ground_primary_attack_key",now);
            }
            // Observe the real activation before the combo, the sustained glide after it,
            // then cancel while glide 38 still owns the flight and the body is free.
            if(!r.airFireRequested&&r.glide>=0&&r.activationIndependentFrames>=2&&r.activationMax-r.activationMin>.05f
                    &&!r.glideCancel&&!mc.player.onGround()){
                mc.options.keyAttack.setDown(true);
                r.airFireRequested=true;event(r,"gliding_primary_attack_key",now);
            }
            if(r.airFireRequested&&!r.followupRequested&&server.throwAction()==NativeDaybreakActions.FIRE
                    &&server.tick()-server.throwStart()>=12&&server.tick()-server.throwStart()<=16&&!mc.player.onGround()){
                mc.options.keyUse.setDown(true);
                r.followupRequested=true;event(r,"gliding_secondary_combo_input",now);
            }
            if(NativeDaybreakActions.isFire(action)&&!mc.options.getCameraType().isFirstPerson()){
                if(mc.player.onGround()&&server.grounded())r.groundFireTicks++;
                if(!mc.player.onGround()&&!server.grounded())r.airFireTicks++;
            }
        }
        if(r.cancel<0&&r.groundAfterPlatform>=0&&r.landingFrames>0&&r.landingRetired
                &&authority!=null&&authority.castIdentity()==r.parent&&state!=null&&state.castId()==r.parent){
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancel=now;phase(r,"normal_cancel",now);
            var row=event(r,"normal_slot3_cancel_same_parent",now);
            row.addProperty("paid_parent",r.parent);row.addProperty("authority_remaining_ticks",authority.remainingTicks());
        }
        if(r.authorityExpiry>=0&&server.superCast()==0&&state==null){
            if(!r.exited){
                r.exited=true;
                r.exitKind=r.cancel>=0&&server.tick()<r.authorityExpiry?"requested":
                    (r.cancel<0&&server.tick()>=r.authorityExpiry?"natural":"undetermined");
                var row=event(r,"actual_server_client_exit_"+r.exitKind,now);
                row.addProperty("paid_parent",r.parent);row.addProperty("server_tick",server.tick());
                row.addProperty("last_authority_expiry",r.authorityExpiry);phase(r,"exited",now);
            }
            r.restoredCamera=mc.options.getCameraType();
        }
    }
    /** Source collection may happen before the world pass or inside shadow
     * preparation. It cannot count coverage. Only active() admits skin joins. */
    private static Run sourceOwner(Player player){
        var r=current;var mc=Minecraft.getInstance();
        if(r==null||r.finished||r.parent<=0||player!=mc.player||player.level()!=mc.level||mc.options.getCameraType().isFirstPerson()
            )return null;
        var state=NativeRoamingSuperClient.state(player);
        return state!=null&&state.inventoryHash()==DAYBREAK&&state.castId()==r.parent&&state.consumesWeapons()?r:null;
    }
    private static Run active(Player player){return GuardianPoseSockets.worldPass()&&!IrisShadowPass.active()?sourceOwner(player):null;}
    private static Seen seen(Run r,Player player){
        long frame=GuardianPoseSockets.frame();var seen=r.frames.get(frame);
        if(seen==null){seen=new Seen(player,r);r.frames.put(frame,seen);while(r.frames.size()>48)r.frames.remove(r.frames.keySet().iterator().next());}
        return seen;
    }
    private static int row(String clip){if(!clip.startsWith("warlock/daybreak_row_"))return -1;try{return Integer.parseInt(clip.substring("warlock/daybreak_row_".length()));}catch(NumberFormatException ignored){return -1;}}
    public static void ground(Player player,String clip,Map<String,float[]> actual){
        var r=active(player);int bank=row(clip);if(r==null||bank<0||actual==null)return;
        var seen=seen(r,player);seen.ground.add(bank);
        if(bank==1458&&!player.isSprinting())r.failures.add("native_sprint1458_consumed_when_actual_player_not_sprinting");commit(r,seen);
    }
    public static void airBegin(Player player,String method){
        var r=sourceOwner(player);if(r!=null)r.airScopes.push(new AirScope(method,player,r));
    }
    public static void air(Player player,NativeGuardianAirAssets.Source source,GuardianMotionClips.Clip clip,float time,Map<String,float[]> actual){
        var r=sourceOwner(player);if(r==null||actual==null||!Float.isFinite(time)||r.airScopes.isEmpty())return;
        var scope=r.airScopes.peek();if(scope.owner!=player||scope.level!=player.level()||scope.parent!=r.parent)return;
        var profile=NativeGuardianAirAssets.get("daybreak");if(profile==null||GuardianMotionClips.get(source.clip())!=clip)return;
        // The Source object must be the actual profile action passed into
        // sample(), not a guessed row from an actionFrame definition/name.
        for(var entry:AIR_ACTIONS.entrySet())if(profile.action(entry.getKey())==source){
            if(!source.clip().equals("warlock/daybreak_row_"+entry.getValue())){r.failures.add("actual_daybreak_air_profile_source_changed_"+entry.getKey());return;}
            JsonObject dynamics=null;
            if(entry.getValue()==1428){
                Object facts=NativeWarlockSuperMotion.movementSnapshot(player).get("air_motion");
                if(facts instanceof Map<?,?> map){
                    dynamics=JSON.toJsonTree(map).getAsJsonObject();
                    if(!dynamics.has("consumed_frame")||dynamics.get("consumed_frame").getAsLong()!=GuardianPoseSockets.frame()
                        ||!dynamics.has("actual_paid_parent")||dynamics.get("actual_paid_parent").getAsLong()!=r.parent
                        ||!dynamics.has("actual_cast_matches_history")||!dynamics.get("actual_cast_matches_history").getAsBoolean()
                        ||!dynamics.has("dynamic_output_source")||!dynamics.get("dynamic_output_source").getAsString().equals("completed_daybreak_air_grid")){
                        r.failures.add("airborne1428_has_no_actual_same_source_dynamic_output");dynamics=null;
                    }
                }
            }else if(entry.getValue()==1426){
                Object facts=NativeWarlockSuperMotion.movementSnapshot(player).get("glide_activation");
                if(facts instanceof Map<?,?> map){
                    dynamics=JSON.toJsonTree(map).getAsJsonObject();long movement=GuardianActionClient.airMovementInstance(player);
                    var actualMovement=GuardianActionClient.airMovementMotion(player);
                    if(!dynamics.has("consumed_frame")||dynamics.get("consumed_frame").getAsLong()!=GuardianPoseSockets.frame()
                        ||!dynamics.has("actual_paid_parent")||dynamics.get("actual_paid_parent").getAsLong()!=r.parent
                        ||!dynamics.has("level_identity")||dynamics.get("level_identity").getAsInt()!=System.identityHashCode(player.level())
                        ||movement==0||actualMovement==null||actualMovement.definition().action()!=38
                        ||!dynamics.has("movement_instance")||dynamics.get("movement_instance").getAsLong()!=movement
                        ||!dynamics.has("source_time_ticks")||Math.abs(dynamics.get("source_time_ticks").getAsFloat()-time)>.001f
                        ||!dynamics.has("source_control_rig_aux_then_retarget")||!dynamics.get("source_control_rig_aux_then_retarget").getAsBoolean()){
                        r.failures.add("activation1426_has_no_actual_same_frame_parent_glide38_control_rig_aux_output");dynamics=null;
                    }
                }else r.failures.add("activation1426_actual_dynamic_source_missing");
            }
            scope.sources.add(new AirWitness(entry.getKey(),entry.getValue(),source.clip(),time,actual.size(),GuardianPoseSockets.frame(),player.level().getGameTime(),GuardianPoseSockets.worldPass(),IrisShadowPass.active(),dynamics));
            r.airSourceWitnesses++;return;
        }
    }
    public static void airReturn(Player player,String method,GuardianMotionClips.Clip actual){
        var r=current;if(r==null||r.finished||r.airScopes.isEmpty())return;
        var scope=r.airScopes.peek();if(scope.owner!=player||!scope.method.equals(method))return;
        r.airScopes.pop();
        if(sourceOwner(player)!=r||scope.level!=player.level()||scope.parent!=r.parent||actual==null)return;
        AirOwner owner;
        if(!scope.sources.isEmpty()){
            owner=new AirOwner(scope);r.airSourceReturns++;
            if(!r.airClips.containsKey(actual))r.airClipOrder.addLast(actual);
            r.airClips.put(actual,owner);
            while(r.airClipOrder.size()>96)r.airClips.remove(r.airClipOrder.removeFirst());
        }else{
            // A real cache return can only reuse an earlier witnessed output
            // with the same identity, owner, level and paid parent.
            owner=r.airClips.get(actual);if(owner==null||!owner.matches(player,r))return;
            r.airCachedReturns++;
        }
        owner.returnedFrame=GuardianPoseSockets.frame();
    }
    /** RETURN of the actual airborne branch of PlayerAnimator's own get3DTransform.
     * Each rotation came from this call's already selected action frame and its sampled clip. */
    public static void airSkinReturned(Player player,String bone,TransformType type,float partial,Vec3f result,
            GuardianActionClient.MotionFrame selected){
        var r=active(player);
        if(r==null||!r.glideCancel||type!=TransformType.ROTATION||!BONES.contains(bone)
                ||selected==null||selected.definition().action()!=39)return;
        r.exitLayerBoneCalls++;
        if(!selected.definition().clip().equals("warlock/daybreak_row_1427")||!selected.clip().localRig()
                ||!selected.clip().tracks().containsKey(bone+".rotation")||!selected.sample().active()||selected.sample().weight()<=0)return;
        long instance=GuardianActionClient.airMovementInstance(player);
        if(instance<=0&&GuardianActionClient.actionKind(player)==39)instance=GuardianActionClient.actionInstance(player);
        if(instance<=0||instance!=r.exitAuthorityInstance||GuardianActionIdentity.cast(instance)!=GuardianActionIdentity.cast(r.glideAuthorityInstance))return;
        if(!Float.isFinite(result.getX())||!Float.isFinite(result.getY())||!Float.isFinite(result.getZ())){
            r.failures.add("nonfinite_actual_exit_39_skin_rotation");return;
        }
        var seen=seen(r,player);
        if(seen.joinedGlideExit)return;
        var outputs=seen.exitSkinDraws.computeIfAbsent(Float.floatToIntBits(partial),key->new TreeMap<>());
        outputs.put(bone,result);
        if(!outputs.keySet().containsAll(BONES))return;
        seen.joinedGlideExit=true;
        if(seen.air.add(1427))r.air.merge(1427,1,Integer::sum);
        var row=new JsonObject();row.addProperty("layer","GuardianLocomotionAnimation.get3DTransform");
        row.addProperty("world_frame",seen.frame);row.addProperty("tick",seen.tick);row.addProperty("partial",partial);
        row.addProperty("paid_parent",seen.parent);row.addProperty("server_glide38",r.glideAuthorityInstance);
        row.addProperty("server_and_client_exit39",instance);row.addProperty("source",selected.definition().clip());
        var rotations=new JsonObject();outputs.forEach((name,value)->rotations.add(name,JSON.toJsonTree(
            new float[]{value.getX(),value.getY(),value.getZ()})));row.add("returned_world_skin_rotation_radians",rotations);
        r.glideExitSkinFrames.add(row);
    }
    public static void actionCompositionReturned(Player player,String bone,TransformType type){
        var r=active(player);
        if(r!=null&&r.glideCancel&&type==TransformType.ROTATION&&BONES.contains(bone)&&GuardianActionClient.actionKind(player)==39)
            r.exitFallbackBoneCalls++;
    }
    public static void landing(Player player,GuardianMotionClips.Clip base,GuardianMotionClips.Clip actual){
        var r=active(player);if(r==null)return;
        var facts=NativeWarlockSuperMotion.movementSnapshot(player);Object started=facts.get("landed_tick");
        if(actual==base){if(r.landingTick>=0&&player.level().getGameTime()>=r.landingTick+6)r.landingRetired=true;return;}
        var seen=seen(r,player);Object frame=facts.get("consumed_frame"),time=facts.get("consumed_time"),parent=facts.get("actual_paid_parent");
        if(!(frame instanceof Number f)||f.longValue()!=seen.frame||!(time instanceof Number t)||!(parent instanceof Number p)||p.longValue()!=r.parent){
            r.failures.add("landing_return_has_no_same_frame_actual_paid_source_witness");return;
        }
        // The landing return replaces its input base completely. Do not count
        // discarded ground samples as contributions to the rendered landing.
        seen.ground.clear();seen.landing=true;seen.landingTime=t.floatValue();if(started instanceof Number n)r.landingTick=n.longValue();
        if(!Float.isFinite(seen.landingTime)||seen.landingTime<0||seen.landingTime>=6)r.failures.add("landing429_consumed_outside_original_6_tick_window");commit(r,seen);
    }
    public static void swingPose(Player player,GuardianActionClient.MotionFrame source,GuardianActionClient.MotionFrame completed){
        var r=sourceOwner(player);
        if(r==null||source==completed||!source.sample().active()||source.sample().weight()<=0)return;
        int action=source.definition().action();
        if(!NativeDaybreakActions.isFire(action)||action!=GuardianActionClient.actionKind(player))return;
        String clip=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.action(action).clip();
        if(!source.definition().clip().equals(clip)||source.clip()!=GuardianMotionClips.get(clip))return;
        long instance=GuardianActionClient.actionInstance(player);
        if(instance>0)seen(r,player).swingPoses.put(completed.clip(),new Swing(action,instance,clip,source.sample().time()));
    }
    public static void skinConsumed(Player player,GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f actual){
        var r=active(player);if(r==null||type!=TransformType.ROTATION||clip==null||!clip.localRig()||!sample.active()||sample.weight()<=0||!BONES.contains(bone))return;
        if(!Float.isFinite(actual.getX())||!Float.isFinite(actual.getY())||!Float.isFinite(actual.getZ())){r.failures.add("nonfinite_actual_shared_skin_output");return;}
        var seen=seen(r,player);seen.skins.computeIfAbsent(clip,key->new HashSet<>()).add(bone);
        var swing=seen.swingPoses.get(clip);
        if(swing!=null&&swing.instance()==GuardianActionClient.actionInstance(player)&&seen.skins.get(clip).containsAll(BONES)){
            seen.drawnSwing=swing;r.observedSwings.add(swing.action());
        }
        var air=r.airClips.get(clip);
        if(air!=null&&air.matches(player,r)&&air.returnedFrame==seen.frame)seen.airOwners.put(clip,air);
        commit(r,seen);
    }
    private static void commit(Run r,Seen seen){
        boolean joinedAir=false;
        if(seen.consumedAir==null)for(var entry:seen.skins.entrySet()){
            var owned=seen.airOwners.get(entry.getKey());
            if(owned!=null&&entry.getValue().containsAll(BONES)){
                seen.consumedAir=owned;for(var witness:owned.sources)seen.air.add(witness.bank());
                boolean counted1428=false,counted1426=false;
                for(var witness:owned.sources)if(witness.actualDynamicOutput()!=null&&witness.bank()==1428&&!counted1428){
                    counted1428=true;
                    var dynamics=witness.actualDynamicOutput();var direction=dynamics.getAsJsonArray("pose_filtered_parameter_1_1");
                    float weight=dynamics.get("pose_source_weight_1_42").getAsFloat(),x=direction.get(0).getAsFloat(),y=direction.get(1).getAsFloat();
                    if(!Float.isFinite(weight)||weight<0||weight>1||!Float.isFinite(x)||!Float.isFinite(y))r.failures.add("nonfinite_actual_air_dynamic_input");
                    else if(weight>.001f&&Math.hypot(x,y)>.05){
                        r.dynamicMovingFrames++;r.directionMinX=Math.min(r.directionMinX,x);r.directionMaxX=Math.max(r.directionMaxX,x);
                        r.directionMinY=Math.min(r.directionMinY,y);r.directionMaxY=Math.max(r.directionMaxY,y);
                    }
                }else if(witness.actualDynamicOutput()!=null&&witness.bank()==1426&&!counted1426&&witness.frame()==seen.frame){
                    counted1426=true;var dynamics=witness.actualDynamicOutput();
                    float weight=dynamics.get("selected_action_curve_0_27").getAsFloat();var directions=dynamics.getAsJsonArray("independent_directions_1_1_1_3_1_4");
                    if(!Float.isFinite(weight)||weight<0||weight>1||directions==null||directions.size()!=3){r.failures.add("nonfinite_actual_activation1426_curve_or_filter_shape");continue;}
                    boolean finite=true;float difference=0;
                    for(int i=0;i<3;i++)for(int k=0;k<4;k++){
                        float value=directions.get(i).getAsJsonArray().get(k).getAsFloat();finite&=Float.isFinite(value);
                        if(i>0)difference=Math.max(difference,Math.abs(value-directions.get(0).getAsJsonArray().get(k).getAsFloat()));
                    }
                    if(!finite){r.failures.add("nonfinite_actual_activation1426_independent_direction");continue;}
                    r.activationFrames++;r.activationMin=Math.min(r.activationMin,weight);r.activationMax=Math.max(r.activationMax,weight);
                    r.activationInstances.add(dynamics.get("movement_instance").getAsLong());if(difference>.0001f)r.activationIndependentFrames++;
                }
                seen.air.forEach(bank->{if(bank!=1427||!seen.joinedGlideExit)r.air.merge(bank,1,Integer::sum);});r.airSkinJoins++;joinedAir=true;break;
            }
        }
        // A prior ground-layer commit cannot suppress a later, separately
        // witnessed six-bone air Clip in the same main-world frame.
        if(seen.grounded&&seen.skins.values().stream().anyMatch(bones->bones.containsAll(BONES))){
            if(seen.phase.equals("stationary_standing_turn")&&seen.ground.contains(61))r.standingReady=true;
            if(seen.phase.equals("stationary_crouched_turn")&&seen.ground.contains(1429))r.crouchedReady=true;
        }
        if(seen.committed){if(!joinedAir)return;}
        else {
            if(seen.ground.isEmpty()&&seen.air.isEmpty()&&!seen.landing||seen.skins.values().stream().noneMatch(bones->bones.containsAll(BONES)))return;
            seen.committed=true;r.skinFrames++;
            seen.ground.forEach(bank->r.ground.merge(bank,1,Integer::sum));
            if(seen.phase.equals("slow_walk")&&seen.grounded&&seen.speed>.015&&seen.speed<.12)r.slowFrames++;
            if(seen.ground.contains(1458)&&seen.sprinting)r.sprintFrames++;
            if(seen.landing){r.landingFrames++;r.landingMin=Math.min(r.landingMin,seen.landingTime);r.landingMax=Math.max(r.landingMax,seen.landingTime);}
        }
        String key=seen.phase+"/"+seen.ground+"/"+seen.air+"/"+seen.landing;int stored=r.saved.getOrDefault(key,0);
        if(stored<2&&r.samples.size()<100){r.saved.put(key,stored+1);var out=new JsonObject();out.addProperty("actual_frame",seen.frame);out.addProperty("client_tick",seen.tick);
            out.addProperty("actual_paid_parent",seen.parent);out.addProperty("phase",seen.phase);out.addProperty("actual_sprinting",seen.sprinting);out.addProperty("actual_grounded",seen.grounded);
            out.addProperty("actual_horizontal_distance",seen.speed);out.add("ground_source_rows",JSON.toJsonTree(seen.ground));out.add("air_source_rows",JSON.toJsonTree(seen.air));
            out.addProperty("same_frame_six_skin_bones",true);
            if(seen.consumedAir!=null){out.addProperty("actual_air_return_method",seen.consumedAir.method);out.add("actual_air_source_witnesses",JSON.toJsonTree(seen.consumedAir.sources));out.addProperty("same_returned_air_clip_identity_consumed",true);}
            out.addProperty("landing429",seen.landing);if(seen.landing)out.addProperty("original_landing_time",seen.landingTime);r.samples.add(out);}
    }
    /** This is only called after the model's stage-0 raster and HDR resolve have returned. */
    public static void swordSubmitted(String model,Map<String,float[]> inputs,Object targets,String name,
            boolean transparent,boolean firstPerson,int passes){
        var r=current;
        if(r==null||r.finished||r.live<0||r.exited||transparent||firstPerson||passes<=0||!"80C34CE1".equals(model))return;
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||sourceOwner(p)!=r||!name.equals("daybreak_source_"+p.getId()))return;
        float[] input=inputs.get("A98CE5CA");
        if(input==null)return;
        int action=GuardianActionClient.actionKind(p);
        boolean attack=NativeDaybreakActions.isFire(action);
        String phase;
        if(attack){
            if(input[0]<1||mc.options.keyAttack.isDown()||mc.options.keyUse.isDown())return;
            phase=p.onGround()?"ground_swing_released":"air_swing_released";
        }else if(p.onGround()&&"idle".equals(r.phase))phase="idle";
        else if(!p.onGround()&&r.serverGlide)phase="glide";
        else return;
        if(r.swordMaterials.containsKey(phase)||r.swordReads.getOrDefault(phase,0)>=3)return;
        r.swordReads.merge(phase,1,Integer::sum);
        var materialTargets=(Map<?,?>)NativeSolarSixFxClientObserver.read(targets,"targets");
        Object surface=materialTargets.get(name+"_surface");
        if(surface==null)return;
        float packed=peakSourceEmissionCode(surface);
        double radiance=com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth.emissionScalar(packed);
        var row=new JsonObject();
        row.addProperty("frame",GuardianPoseSockets.frame());row.addProperty("tick",p.level().getGameTime());
        row.addProperty("owner",p.getId());row.addProperty("paid_parent",r.parent);row.addProperty("action",action);
        row.addProperty("model",model);row.addProperty("material","80C34CDD");row.addProperty("draws",passes);
        row.addProperty("weapon_input",input[0]);row.addProperty("peak_sword_surface_g",packed);
        row.addProperty("decoded_emission_scalar",radiance);
        if(packed>0&&(!attack||radiance>0)||r.swordReads.get(phase)==3)r.swordMaterials.put(phase,row);
    }

    /** Read the sword's isolated MRT, before any other object can write to it. */
    private static float peakSourceEmissionCode(Object target){
        var view=NativeSolarSixFxClientObserver.read(target,"view");
        int texture=((Number)NativeSolarSixFxClientObserver.read(view,"texture")).intValue();
        int width=((Number)NativeSolarSixFxClientObserver.read(target,"width")).intValue();
        int height=((Number)NativeSolarSixFxClientObserver.read(target,"height")).intValue();
        int previous=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
        var values=org.lwjgl.system.MemoryUtil.memAllocFloat(width*height*4);
        try{
            org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,texture);
            org.lwjgl.opengl.GL11.glGetTexImage(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,0,
                org.lwjgl.opengl.GL11.GL_RGBA,org.lwjgl.opengl.GL11.GL_FLOAT,values);
            float peak=0;
            for(int index=1;index<values.capacity();index+=4)peak=Math.max(peak,values.get(index));
            return peak;
        }finally{
            org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,previous);
            org.lwjgl.system.MemoryUtil.memFree(values);
        }
    }

    public static void frame(Minecraft mc,Spec spec){
        var r=current;
        if(r==null||!handles(spec)||r.finished||r.exited||r.parent<=0||mc.player==null||mc.options.getCameraType().isFirstPerson())return;
        var state=NativeRoamingSuperClient.state(mc.player);
        if(state==null||state.castId()!=r.parent)return;
        int action=GuardianActionClient.actionKind(mc.player);
        long frame=GuardianPoseSockets.frame();var seen=r.frames.get(frame);
        String key;
        if(NativeDaybreakActions.isFire(action)){
            float age=GuardianActionClient.actionTime(mc.player,0);
            if(age<5||age>15||seen==null||seen.drawnSwing==null||seen.drawnSwing.action()!=action
                    ||seen.drawnSwing.instance()!=GuardianActionClient.actionInstance(mc.player))return;
            key=(mc.player.onGround()?"ground":"air")+"-swing-"+action;
        }else if(seen!=null&&seen.consumedAir!=null&&seen.air.contains(1425))key="sustained-glide";
        else return;
        if(r.pictures.containsKey(key))return;
        Path file=output.resolveSibling(key+".png");
        try(var image=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            Files.createDirectories(file.getParent());image.writeToFile(file);
            var row=new JsonObject();row.addProperty("file",file.getFileName().toString());row.addProperty("frame",frame);
            row.addProperty("paid_cast",r.parent);row.addProperty("action",action);row.addProperty("action_time",GuardianActionClient.actionTime(mc.player,0));
            if(NativeDaybreakActions.isFire(action)){
                row.addProperty("swing_instance",seen.drawnSwing.instance());row.addProperty("source_clip",seen.drawnSwing.source());
                row.addProperty("source_tick",seen.drawnSwing.sourceTime());row.addProperty("same_pose_six_world_skin_bones",true);
            }
            row.addProperty("camera",mc.options.getCameraType().name());row.addProperty("grounded",mc.player.onGround());r.pictures.put(key,row);
        }catch(java.io.IOException e){r.failures.add("picture_write_failed_"+key);}
    }
    private static void require(Run r,boolean value,String failure){if(!value)r.failures.add(failure);}
    public static JsonObject finish(Spec spec){
        var r=current;if(r==null||!r.spec.id().equals(spec.id())){var empty=new JsonObject();empty.addProperty("handled",false);empty.add("failures",new JsonArray());return empty;}
        if(!r.finished){
            for(String phase:List.of("idle","glide","ground_swing_released","air_swing_released")){
                var sample=r.swordMaterials.get(phase);
                boolean attack=phase.endsWith("_released");
                require(r,sample!=null&&sample.get("peak_sword_surface_g").getAsFloat()>0
                    &&(attack?sample.get("decoded_emission_scalar").getAsDouble()>0:sample.get("weapon_input").getAsFloat()==0),
                    "sword_material_"+phase+"_missing");
            }
            require(r,r.parent>0,"not_covered_real_paid_daybreak_parent");require(r,r.live>=0,"not_covered_completed_initial_and_ready");
            require(r,r.firstStartupCameraFrame>=0&&r.startupCameraCast==r.parent,"missing_paid_Daybreak_W1_actual_camera_setup");
            require(r,r.normalViewFrame>r.lastStartupCameraFrame,"Daybreak_W1_no_return_to_roaming_view");
            require(r,r.ground.getOrDefault(61,0)>0,"not_covered_native_idle61_with_actual_skin");require(r,r.slowFrames>0,"not_covered_real_slow_walk_with_actual_skin");
            for(int i=0;i<NEW_DIRECTIONS.size();i++){var expected=NEW_DIRECTIONS.get(i);require(r,expected.stream().mapToInt(bank->r.ground.getOrDefault(bank,0)).sum()>=2,"not_covered_new_speed_tier_direction_"+List.of("forward","backward","left","right").get(i));}
            require(r,r.sprintFrames>=2,"not_covered_independent_original_sprint1458_with_actual_skin");
            require(r,r.ground.getOrDefault(1448,0)>0,"standing_right_60_original_turn_missing");
            require(r,r.ground.getOrDefault(1431,0)>0,"crouched_left_60_original_turn_missing");
            require(r,r.jump&&r.serverAir,"not_covered_real_platform_jump");require(r,r.serverGlide,"not_covered_actual_server_glide38");
            for(int bank:new int[]{1426,1425,1427,1428})require(r,r.air.getOrDefault(bank,0)>0,"not_covered_actual_air_source_"+bank+"_with_shared_skin");
            require(r,!r.glideExitSkinFrames.isEmpty(),"no_same_glide_exit_39_original_1427_return_consumed_on_six_bones");
            require(r,r.dynamicMovingFrames>=2&&Math.hypot(r.directionMaxX-r.directionMinX,r.directionMaxY-r.directionMinY)>.05,
                "not_covered_actual_airborne1428_dynamic_direction_change_with_six_skin_bones");
            require(r,r.activationFrames>=2&&r.activationMax-r.activationMin>.05f,
                "not_covered_actual_activation1426_own_curve_range_with_same_frame_six_skin_bones");
            require(r,r.activationIndependentFrames>=2&&r.activationInstances.size()==1,
                "not_covered_actual_activation1426_independent_filters_and_same_glide38_instance");
            require(r,r.landingFrames>0,"not_covered_actual_hardlanding429_and_shared_skin");require(r,r.landingRetired,"not_covered_original_landing429_6tick_retirement");
            require(r,r.groundFireTicks>0,"ground_primary_did_not_show_third_person_swing");
            require(r,r.airFireTicks>0,"air_primary_did_not_show_third_person_swing");
            require(r,r.observedSwings.containsAll(Set.of(NativeDaybreakActions.FIRE,NativeDaybreakActions.FIRE_FOLLOWUP)),"both_source_swings_not_observed_third_person");
            require(r,r.pictures.containsKey("ground-swing-"+NativeDaybreakActions.FIRE),"actual_ground_primary_skin_picture_missing");
            require(r,r.pictures.containsKey("air-swing-"+NativeDaybreakActions.FIRE),"actual_air_primary_skin_picture_missing");
            require(r,r.pictures.containsKey("air-swing-"+NativeDaybreakActions.FIRE_FOLLOWUP),"actual_air_followup_skin_picture_missing");
            require(r,r.cancel>=0&&"requested".equals(r.exitKind),"not_covered_normal_cancel_and_actual_server_client_exit");
            require(r,r.startingCamera==CameraType.FIRST_PERSON&&r.restoredCamera==r.startingCamera,"original_camera_not_restored_after_paid_exit");r.finished=true;r.airScopes.clear();r.airClips.clear();r.airClipOrder.clear();
            var mc=Minecraft.getInstance();if(mc.player!=null)keys(mc,false,false,false,false,false,false,false);
        }
        var result=new JsonObject();result.addProperty("handled",true);result.addProperty("candidate_sha256",candidate);result.addProperty("case",spec.id());
        result.addProperty("air_layer_39_bone_calls",r.exitLayerBoneCalls);result.addProperty("fallback_composition_39_bone_calls",r.exitFallbackBoneCalls);result.add("glide_exit_39_original_1427_skin_frames",r.glideExitSkinFrames);result.addProperty("actual_exit_kind",r.exitKind);result.addProperty("actual_paid_parent",r.parent);result.addProperty("shared_skin_frames",r.skinFrames);result.add("actual_ground_rows",JSON.toJsonTree(r.ground));result.add("actual_air_rows",JSON.toJsonTree(r.air));
        result.addProperty("actual_air_raw_source_witnesses",r.airSourceWitnesses);result.addProperty("actual_air_source_returns",r.airSourceReturns);result.addProperty("actual_air_cached_returns",r.airCachedReturns);result.addProperty("main_world_six_skin_air_joins",r.airSkinJoins);
        result.addProperty("actual_airborne1428_dynamic_moving_frames",r.dynamicMovingFrames);
        result.addProperty("actual_activation1426_same_frame_six_skin_dynamic_frames",r.activationFrames);
        result.addProperty("actual_activation1426_independent_filter_frames",r.activationIndependentFrames);
        result.add("actual_activation1426_glide38_instances",JSON.toJsonTree(r.activationInstances));
        if(r.activationFrames>0){result.addProperty("actual_activation1426_curve_minimum",r.activationMin);result.addProperty("actual_activation1426_curve_maximum",r.activationMax);}
        if(r.dynamicMovingFrames>0)result.addProperty("actual_filtered_air_direction_range",Math.hypot(r.directionMaxX-r.directionMinX,r.directionMaxY-r.directionMinY));
        result.add("observed_third_person_swing_actions",JSON.toJsonTree(r.observedSwings));
        result.add("held_sword_material",JSON.toJsonTree(r.swordMaterials));
        result.add("third_person_pictures",JSON.toJsonTree(r.pictures));result.add("starting_camera",JSON.toJsonTree(r.startingCamera));result.add("restored_camera",JSON.toJsonTree(r.restoredCamera));
        result.addProperty("third_person_ground_fire_ticks",r.groundFireTicks);result.addProperty("third_person_air_fire_ticks",r.airFireTicks);
        var camera=new JsonObject();
        camera.addProperty("parent",r.startupCameraCast);camera.addProperty("source_track","80C38D57");
        camera.addProperty("first_selected_frame",r.firstStartupCameraFrame);camera.addProperty("last_selected_frame",r.lastStartupCameraFrame);
        camera.addProperty("roaming_camera_frame",r.normalViewFrame);result.add("paid_startup_Work21",camera);
        result.addProperty("real_slow_walk_frames",r.slowFrames);result.addProperty("actual_sprint1458_frames",r.sprintFrames);result.addProperty("actual_landing429_frames",r.landingFrames);
        if(r.landingFrames>0){result.addProperty("landing_original_min_tick",r.landingMin);result.addProperty("landing_original_max_tick",r.landingMax);}
        result.addProperty("original_landing_retirement_observed",r.landingRetired);result.addProperty("native_air_dynamic_inputs_complete",false);result.addProperty("native_landing_dispatch_threshold_recovered",false);
        result.addProperty("visual_acceptance",false);result.add("failures",JSON.toJsonTree(r.failures));result.add("real_inputs",r.inputs);result.add("actual_consumer_frames",r.samples);
        try{if(output!=null){Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(result)+"\n");}}
        catch(Exception error){r.failures.add("receipt_write_failed_"+error.getClass().getSimpleName());result.add("failures",JSON.toJsonTree(r.failures));}
        return result;
    }
    private NativeDaybreakMotionFeedback(){}
}
