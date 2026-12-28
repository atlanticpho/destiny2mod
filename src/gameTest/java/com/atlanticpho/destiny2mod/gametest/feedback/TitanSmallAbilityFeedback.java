package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Four cases in the shared client. Only real movement keys and the normal
 * air-jump request drive actions. Server reflection below is read-only and
 * verifies exact owner/world identity. No cast, pose, or velocity is injected. */
public final class TitanSmallAbilityFeedback {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Set<String> BONES=Set.of("torso","head","leftArm","rightArm","leftLeg","rightLeg");
    private static Path output;private static String candidate;private static Run current;
    private static volatile Facts latest;
    private static final Map<String,JsonObject> results=new LinkedHashMap<>();
    public static List<Spec> cases(){return List.of(
        new Spec("titan_ballistic_from_lift","minecraft:air","titan_small",180,false,false,0),
        new Spec("titan_seismic_from_lift","minecraft:air","titan_small",180,false,false,0),
        new Spec("titan_shield_from_lift","minecraft:air","titan_small",180,false,false,0),
        new Spec("titan_thunder_air_guard","minecraft:air","titan_small",180,false,false,0));}
    public static boolean matches(Spec spec){return spec.kind().equals("titan_small");}
    public static GuardianElement element(Spec spec){return spec.id().contains("shield")?GuardianElement.VOID:GuardianElement.ARC;}
    private static int action(Spec spec){return spec.id().contains("ballistic")?20:spec.id().contains("seismic")?7:spec.id().contains("shield")?189:14;}
    /** Fixture selection only, after the existing real Titan loadout is set. */
    public static void select(ServerPlayer player,Spec spec){
        if(spec.id().contains("shield")){
            var entries=NativeMeleeAnimations.options(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,GuardianElement.VOID);
            for(int i=0;i<entries.size();i++)if(entries.get(i).inventoryHash()==4220332375L){NativeMeleeAnimations.select(player,i);return;}
            throw new IllegalStateException("Own Shield Bash selection missing");
        }
        int choice=spec.id().contains("ballistic")?ArcLoadout.Melee.BALLISTIC.ordinal():spec.id().contains("seismic")?ArcLoadout.Melee.SEISMIC.ordinal():ArcLoadout.Melee.THUNDERCLAP.ordinal();
        if(ArcLoadout.select(player,false,choice)!=1)throw new IllegalStateException("Real Titan melee selection failed");
    }
    private record Facts(String id,long prepared,long tick,int entity,String dimension,boolean grounded,Vec3 position,Vec3 velocity,
        int cooldown,int busy,int liftTicks,boolean flight,int flightAge,long lift,long cast,int castAction,
        int arcAction,int arcElapsed,int sprint,boolean ballisticReady,int mobilityAction,int mobilityPhase,boolean diving,
        Vec3 direction,int dashAge,long dashHash,long dashCast,String error){}
    private static final class Run {
        final Spec spec;final Set<String> failures=new LinkedHashSet<>();final JsonArray samples=new JsonArray(),inputs=new JsonArray();
        final Map<Long,Set<String>> skin=new LinkedHashMap<>();
        long runway=-1,jump=-1,liftSeen=-1,press=-1,accepted=-1,lastServer=-1,groundPress=-1;
        long liftIdentity,castIdentity;int controlled,airReject,skinFrames;boolean requested,finished,retired,airReleased,groundReleased,groundCharge,groundRelease;
        Run(Spec spec){this.spec=spec;}
    }
    public static void configure(Path directory,String sha){output=directory.resolve("titan-small/receipt.json");candidate=sha;current=null;latest=null;results.clear();}
    public static void begin(Spec spec){current=matches(spec)?new Run(spec):null;latest=null;}
    private static Object field(Object owner,String name)throws ReflectiveOperationException{
        if(owner==null)return null;Class<?> type=owner instanceof Class<?> c?c:owner.getClass();Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(owner instanceof Class<?>?null:owner);
    }
    private static Object state(Class<?> type,String name,Object key)throws ReflectiveOperationException{return ((Map<?,?>)field(type,name)).get(key);}
    private static int number(Object owner,String name)throws ReflectiveOperationException{return owner==null?0:((Number)field(owner,name)).intValue();}
    private static boolean flag(Object owner,String name)throws ReflectiveOperationException{return owner!=null&&(boolean)field(owner,name);}
    private static void owned(Object object,ServerPlayer player)throws ReflectiveOperationException{
        if(object!=null&&(field(object,"owner")!=player||field(object,"level")!=player.serverLevel()))throw new IllegalStateException("Foreign Titan state owner/world");
    }
    /** Called on the server fixture thread. Reads the actual private states;
     * never calls ready(), since charge availability may mutate saved charge. */
    public static void serverTick(ServerPlayer player,Spec spec,long prepared){
        if(!matches(spec))return;
        try{
            Object flight=state(GuardianMobility.class,"FLIGHTS",player),arc=state(ArcAbilities.class,"states",player.getUUID()),mobility=state(ArcMobility.class,"states",player.getUUID()),dash=state(NativeMeleeGameplay.class,"DASHES",player);
            owned(flight,player);owned(arc,player);owned(mobility,player);owned(dash,player);
            var lift=GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.LIFT);
            var channel=action(spec)==20?GuardianActionAuthority.Channel.MOBILITY:action(spec)==189?GuardianActionAuthority.Channel.HUNTER_THROW:GuardianActionAuthority.Channel.ARC;
            var packet=GuardianActionAuthority.tracking(player,channel);
            if(packet!=null&&player.level().getGameTime()-packet.start()>=packet.duration())packet=null;
            var profile=dash==null?null:(NativeMeleeGameplay.Profile)field(dash,"profile");
            latest=new Facts(spec.id(),prepared,player.level().getGameTime(),player.getId(),player.level().dimension().location().toString(),player.onGround(),player.position(),player.getDeltaMovement(),
                player.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),player.getData(ModAttachmentTypes.ARC_BUSY.get()),player.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get()),flight!=null,number(flight,"age"),lift==null?0:lift.instance(),packet==null?0:packet.instance(),packet==null?0:packet.action(),
                number(arc,"action"),number(arc,"elapsed"),number(arc,"sprint"),ArcAbilities.ballisticReady(player),number(mobility,"action"),number(mobility,"phase"),flag(mobility,"diving"),
                (Vec3)field(action(spec)==20?mobility:arc,"direction"),number(dash,"age"),profile==null?0:profile.inventoryHash(),dash==null?0:((Number)field(dash,"castIdentity")).longValue(),"");
        }catch(Exception error){latest=new Facts(spec.id(),prepared,player.level().getGameTime(),player.getId(),player.level().dimension().location().toString(),player.onGround(),player.position(),player.getDeltaMovement(),0,0,0,false,0,0,0,0,0,0,0,false,0,0,false,null,0,0,0,error.toString());}
    }
    private static void keys(Minecraft mc,boolean forward,boolean sprint,boolean jump,boolean melee){
        mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keySprint.setDown(sprint);mc.options.keyJump.setDown(jump);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);AbilityClient.MELEE.setDown(melee);
    }
    private static void event(Run run,String name,long tick){var r=new JsonObject();r.addProperty("input",name);r.addProperty("client_tick",tick);run.inputs.add(r);}
    public static void tick(Minecraft mc,Spec spec,int age,long now){
        var r=current;if(r==null||!r.spec.id().equals(spec.id())||mc.player==null)return;
        keys(mc,false,false,false,false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        var s=latest;if(s==null||!s.id().equals(spec.id())||s.entity()!=mc.player.getId()||!s.dimension().equals(mc.player.level().dimension().location().toString()))return;
        if(!s.error().isEmpty()){r.failures.add("server_observer_failed: "+s.error());return;}
        boolean thunder=action(spec)==14;
        if(r.runway<0&&age>=4&&s.grounded()&&mc.player.onGround()){r.runway=now;event(r,"real_ground_runway",now);}
        if(r.runway>=0&&r.jump<0){
            keys(mc,true,true,false,false);mc.player.setYRot(0);mc.player.setXRot(0);
            if(now-r.runway>=42&&s.grounded()&&mc.player.onGround()){
                keys(mc,true,true,true,false);r.jump=now;event(r,"actual_ground_jump_key",now);
            }
        }else if(r.jump>=0&&r.accepted<0){
            keys(mc,true,true,false,false);
            if(!s.grounded()&&!mc.player.onGround()){
                if(thunder){if(r.press<0){r.press=now;event(r,"real_airborne_C_hold",now);}keys(mc,true,true,false,now-r.press<10);}
                else{
                    if(!r.requested&&mc.player.getDeltaMovement().y>0){NetworkHandler.sendToServer(new GuardianJumpPacket());r.requested=true;event(r,"normal_jump_request_starts_Lift",now);}
                    if(s.flight()&&s.lift()>0&&r.liftSeen<0){r.liftSeen=now;r.liftIdentity=s.lift();r.press=now;event(r,"real_C_hold_after_observed_Lift",now);}
                    if(r.press>=0)keys(mc,true,true,false,now-r.press<10);
                }
            }
            if(thunder&&r.press>=0&&now-r.press>=13){r.airReleased=true;
                if(s.grounded()&&mc.player.onGround()){
                    if(r.groundPress<0){r.groundPress=now;event(r,"real_grounded_C_hold_then_release",now);}
                    keys(mc,false,false,false,now-r.groundPress<12);r.groundReleased=now-r.groundPress>=12;
                }
            }
        }
        if(s.tick()==r.lastServer)return;r.lastServer=s.tick();
        if(r.samples.size()<50&&(s.castAction()!=0||s.flight()||r.press>=0))r.samples.add(JSON.toJsonTree(s));
        if(thunder){
            if(r.press>=0&&!r.airReleased&&!s.grounded()&&now-r.press>=6){
                if(s.arcAction()==14||s.arcAction()==15||s.cooldown()!=0||s.busy()!=0)r.failures.add("airborne_Thunderclap_accepted_or_spent");else r.airReject++;
            }
            if(r.groundPress>=0){if(s.arcAction()==14&&s.castAction()==14&&s.cast()>0)r.groundCharge=true;if(s.arcAction()==15&&s.castAction()==15&&s.cast()>0&&s.cooldown()>0)r.groundRelease=true;}
            return;
        }
        if(r.press>=0&&s.castAction()==action(spec)&&s.cast()>0){
            if(r.accepted<0){r.accepted=now;r.castIdentity=s.cast();event(r,"actual_server_accepted_own_melee",now);}
            if(s.cast()!=r.castIdentity)r.failures.add("melee_identity_changed_during_one_cast");
            if(s.flight()||s.lift()!=0||s.liftTicks()!=0)r.failures.add("old_Lift_still_owns_movement_after_melee_acceptance");
            if(action(spec)==20&&s.diving()&&s.mobilityAction()==20){if(s.velocity().y<=-.64)r.controlled++;else r.failures.add("Ballistic_dive_overwritten_by_upward_controller");}
            if(action(spec)==7&&s.arcAction()==7&&s.arcElapsed()>=ArcAbilityRules.DASH_START&&s.arcElapsed()<ArcAbilityRules.DASH_START+ArcAbilityRules.DASH_TICKS){
                if(s.direction()!=null&&s.velocity().distanceTo(s.direction().scale(ArcAbilityRules.DASH_SPEED))<1e-6)r.controlled++;
                else r.failures.add("Seismic_command_does_not_match_owned_dash");
            }
            if(action(spec)==189&&s.dashHash()==4220332375L&&s.dashCast()==r.castIdentity&&s.dashAge()>0)r.controlled++;
        }
        if(r.accepted>=0&&s.cast()==0&&!s.flight()&&s.lift()==0)r.retired=true;
    }
    /** Real PlayerAnimator returned source clip, joined by object identity to
     * the action accepted on this client; never independently samples a pose. */
    public static void skinConsumed(AbstractClientPlayer player,GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f result){
        var r=current;var mc=Minecraft.getInstance();if(r==null||mc.player!=player||IrisShadowPass.active()||mc.options.getCameraType().isFirstPerson()||type!=TransformType.ROTATION||!BONES.contains(bone)||!sample.active()||sample.weight()<=0)return;
        int action=action(r.spec);if(action!=7&&action!=189)return;var motion=GuardianActionClient.motion(player);
        String expected=action==7?NativeTitanDashAnimations.SEISMIC_STRIKE_CLIP:NativeTitanDashAnimations.SHIELD_BASH_CLIP;
        if(motion==null||motion.clip()!=clip||motion.definition().action()!=action||!motion.definition().clip().equals(expected)||GuardianActionClient.actionInstance(player)!=r.castIdentity)return;
        if(!Float.isFinite(result.getX())||!Float.isFinite(result.getY())||!Float.isFinite(result.getZ()))r.failures.add("nonfinite_actual_dash_skin_rotation");
        r.skin.computeIfAbsent(GuardianPoseSockets.frame(),key->new HashSet<>()).add(bone);
    }
    public static JsonObject finish(Spec spec){
        var r=current;var row=new JsonObject();if(r==null||!r.spec.id().equals(spec.id())){row.addProperty("handled",false);return row;}
        keys(Minecraft.getInstance(),false,false,false,false);
        if(r.jump<0)r.failures.add("not_covered_real_run_and_jump");
        if(action(spec)==14){if(r.airReject<2)r.failures.add("not_covered_airborne_Thunderclap_rejection");if(!r.groundCharge||!r.groundRelease)r.failures.add("not_covered_grounded_Thunderclap_charge_release");}
        else{
            if(r.liftIdentity<=0||r.accepted<0)r.failures.add("not_covered_real_Lift_to_paid_melee");
            if(r.controlled<2)r.failures.add("not_covered_multiple_actual_owned_movement_ticks");
            if(!r.retired)r.failures.add("not_covered_normal_melee_and_Lift_retirement");
            r.skinFrames=(int)r.skin.values().stream().filter(bones->bones.containsAll(BONES)).count();
            if((action(spec)==7||action(spec)==189)&&r.skinFrames<2)r.failures.add("not_covered_own_source_action_to_six_actual_skin_bones");
        }
        row.addProperty("handled",true);row.addProperty("case",spec.id());row.addProperty("candidate_sha256",candidate);row.addProperty("actual_old_Lift_identity",r.liftIdentity);row.addProperty("actual_melee_identity",r.castIdentity);
        row.addProperty("actual_owned_movement_ticks",r.controlled);row.addProperty("actual_airborne_rejected_ticks",r.airReject);row.addProperty("actual_own_dash_complete_six_bone_frames",r.skinFrames);
        row.addProperty("ground_charge_observed",r.groundCharge);row.addProperty("ground_release_observed",r.groundRelease);row.addProperty("normal_retirement",r.retired);row.addProperty("visual_acceptance",false);row.addProperty("complete_original_FP_TP",false);
        row.add("real_inputs",r.inputs);row.add("actual_server_snapshots",r.samples);row.add("failures",JSON.toJsonTree(r.failures));results.put(spec.id(),row);
        var document=new JsonObject();document.addProperty("candidate_sha256",candidate);document.add("cases",JSON.toJsonTree(results.values()));
        try{if(output!=null){Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(document)+"\n");}}catch(Exception error){r.failures.add("receipt_write_failed: "+error);row.add("failures",JSON.toJsonTree(r.failures));}
        return row;
    }
    private TitanSmallAbilityFeedback(){}
}
