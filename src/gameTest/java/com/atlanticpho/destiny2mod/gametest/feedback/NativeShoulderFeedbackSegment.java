package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSuperCastContext;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeSuperReticle;
import com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera;
import com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.phys.Vec3;

/** One bounded segment of the existing batch. Only shoulder_camera cases own
 * inputs here. Existing Golden cases are read-only observations of their real
 * driver, HUD draw and camera. One bounded actual BACK image uses MC's existing
 * screenshot writer; no subscriber or launcher. */
public final class NativeShoulderFeedbackSegment {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Set<String> GOLDEN=Set.of("hunter_solar_375052468_ground","hunter_solar_375052469_ground");
    private static final Map<String,Run> RUNS=new LinkedHashMap<>();
    private static final class Run {
        final Spec spec;final JsonArray frames=new JsonArray(),inputs=new JsonArray();final List<String> failures=new ArrayList<>();
        final Map<String,Integer> stored=new HashMap<>();final Set<Long> serverTicks=new HashSet<>();
        final ConcurrentLinkedQueue<String> photoMessages=new ConcurrentLinkedQueue<>();final JsonObject photo=new JsonObject();
        int age=-1,backFrames,sourceFrames,fpFrames,collisionFrames,clearFrames,shotSuccesses,initialAmmo=-1,minimumAmmo=Integer.MAX_VALUE;
        int target=-1;float initialHealth=Float.NaN,minimumHealth=Float.POSITIVE_INFINITY;
        long press,lastFrame=-1;boolean requested,primary,released,canceled,wall,wallRemoved,shotOne,shotTwo,serverActive,serverExit,serverHit,reticleReleased,photoRequested,finished;
        Run(Spec value){spec=value;}
        boolean driver(){return spec.kind().equals("shoulder_camera");}
        boolean superCase(){return spec.superHash()>0;}
        boolean gun(){return spec.id().equals("shoulder_gun");}
        boolean rangedTarget(){return gun()||spec.id().equals("shoulder_hos")||spec.id().equals("shoulder_daybreak");}
        String releaseKey(){return spec.id()+"/released";}
        String exitKey(){return spec.id()+"/exit_after_release";}
    }
    private static Path output;private static String candidate;
    public static void configure(Path directory,String sha){
        RUNS.clear();candidate=sha;output=directory.resolve("shoulder-camera/receipt.json");
        NativeSuperReticleObserver.configure(directory,sha);
    }
    private static boolean handles(Spec spec){return spec.kind().equals("shoulder_camera")||GOLDEN.contains(spec.id());}
    public static void begin(Spec spec){
        if(!handles(spec))return;
        var run=new Run(spec);if(RUNS.putIfAbsent(spec.id(),run)!=null)throw new IllegalStateException("Duplicate shoulder feedback case");
        if(run.superCase()){
            String program=switch((int)spec.superHash()){
                case 375052468,375052469->"80C36C44";
                case (int)2747500761L->"80C2FA6F";
                case (int)2747500760L->"80C2F280";
                default->null;
            };
            int primitives=spec.superHash()==2747500761L?4:program==null?0:1;
            NativeSuperReticleObserver.expect(run.releaseKey(),spec.superHash(),"released",program,primitives,true);
            NativeSuperReticleObserver.expect(run.exitKey(),0,"equipped_weapon",null,0,false);
        }
    }
    public static void tick(Minecraft mc,Spec spec,Snapshot actual,int age,long now){
        var run=RUNS.get(spec.id());if(run==null||!run.driver()||mc.player==null)return;
        run.age=age;
        mc.options.setCameraType(age<96?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
        if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        mc.options.hideGui=false;clearKeys(mc);
        var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);operator.aim(run.gun()&&age>=32&&age<=44);
        if(actual!=null&&actual.id().equals(spec.id())&&run.serverTicks.add(actual.tick())){
            if(run.rangedTarget()){
                run.target=actual.target();run.initialHealth=actual.initialTargetHealth();
                run.minimumHealth=Math.min(run.minimumHealth,actual.targetHealth());run.serverHit|=actual.hit();
            }
            if(run.gun()){
                if(run.initialAmmo<0)run.initialAmmo=actual.ammo();run.minimumAmmo=Math.min(run.minimumAmmo,actual.ammo());
            }
            if(run.superCase()){
                var roaming=actual.actualRoamingState();
                run.serverActive|=roaming!=null&&roaming.inventoryHash()==spec.superHash()&&roaming.castIdentity()>0&&actual.superCast()>0;
                run.serverExit|=run.serverActive&&age>=90&&roaming==null&&actual.superCast()==0;
            }
        }
        if(run.superCase()&&age>=8&&!run.requested){
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));run.requested=true;input(run,"ordinary_slot3_paid_request",age,now);
        }
        if(run.gun()){
            if(age>=24&&!run.shotOne){shoot(run,operator,age,now);run.shotOne=true;}
            if(age>=40&&!run.shotTwo){shoot(run,operator,age,now);run.shotTwo=true;}
            if(age>=60&&!run.wall){mc.player.connection.sendCommand("d2motionfeedback shoulder_wall true");run.wall=true;input(run,"actual_fixture_wall_true",age,now);}
            if(age>=85&&!run.wallRemoved){mc.player.connection.sendCommand("d2motionfeedback shoulder_wall false");run.wallRemoved=true;input(run,"actual_fixture_wall_false",age,now);}
        }
        if((spec.superHash()==2747500761L||spec.superHash()==2274196886L)&&age>=60&&!run.primary){
            run.press=AbilityRequestPacket.sendPress(5);run.primary=true;input(run,"ordinary_super_primary5",age,now);
        }
        if(run.primary&&age>=61&&!run.released){
            NetworkHandler.sendToServer(new AttackReleasePacket(5,run.press));run.released=true;input(run,"ordinary_super_release5",age,now);
        }
        if(run.superCase()&&age>=90&&!run.canceled){
            var state=NativeRoamingSuperClient.state(mc.player);
            if(state!=null&&state.inventoryHash()==spec.superHash()){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));run.canceled=true;input(run,"ordinary_slot3_cancel_actual_parent",age,now);
            }
        }
    }
    private static void shoot(Run run,IClientPlayerGunOperator operator,int age,long now){
        var result=operator.shoot();if(result==ShootResult.SUCCESS)run.shotSuccesses++;
        var row=input(run,"actual_operator_shoot",age,now);row.addProperty("result",result.name());row.addProperty("actual_ADS",operator.isAim());
    }
    private static JsonObject input(Run run,String name,int age,long now){
        var row=new JsonObject();row.addProperty("input",name);row.addProperty("age",age);row.addProperty("client_tick",now);run.inputs.add(row);return row;
    }
    private static void clearKeys(Minecraft mc){
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keySprint.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    public static void frame(Minecraft mc,Spec spec){
        var run=RUNS.get(spec.id());if(run==null||run.finished||mc.player==null||IrisShadowPass.active())return;
        if(run.superCase()){
            var hud=NativeSuperReticleObserver.lastFrame();
            if(hud!=null&&hud.inventory()==spec.superHash()&&hud.phase().equals("released"))run.reticleReleased=true;
            NativeSuperReticleObserver.frame(run.releaseKey());
            // An ordinary HUD before the cast is not an exit witness.
            if(run.reticleReleased&&hud!=null&&hud.inventory()==0&&hud.phase().equals("equipped_weapon")
                    &&NativeRoamingSuperClient.state(mc.player)==null&&NativeSuperCastContext.context(mc.player)==null)
                NativeSuperReticleObserver.frame(run.exitKey());
        }
        long frame=GuardianPoseSockets.frame();if(frame==run.lastFrame)return;run.lastFrame=frame;
        var applied=NativeThirdPersonCamera.lastApplied();var mode=mc.options.getCameraType();
        if(mode==CameraType.THIRD_PERSON_BACK){
            if(applied==null){fail(run,false,"BACK camera never reached actual source application");return;}
            run.backFrames++;
            fail(run,applied.frame()==frame&&applied.owner()==mc.player.getId(),"camera snapshot is stale or belongs to another owner");
            fail(run,NativeThirdPersonCameraProfile.SOURCE_TAG.equals(applied.profile())
                &&NativeThirdPersonCameraProfile.SELECTION.equals(applied.selection()),"actual source camera track/MC selection differs");
            fail(run,finite(applied.eye())&&finite(applied.desired())&&finite(applied.actual())&&finite(applied.direction())
                &&Float.isFinite(applied.inputPitch())&&Float.isFinite(applied.inputYaw()),"nonfinite actual camera application");
            fail(run,Math.abs(applied.direction().length()-1)<1.e-4,"actual source view direction is not unit length");
            double desired=applied.eye().distanceTo(applied.desired()),actual=applied.eye().distanceTo(applied.actual());
            fail(run,desired>0&&actual<=desired+1.e-5,"collision increased actual eye-camera distance");
            var paid=NativeRoamingSuperClient.state(mc.player);var cast=NativeSuperCastContext.context(mc.player);
            long expected=paid!=null?paid.inventoryHash():cast!=null?cast.inventoryHash():GunDataAccess.gunData(mc.player.getMainHandItem()).map(d->d.getSourceInventoryHash()).orElse(0L);
            fail(run,applied.inventory()==expected,"actual source camera inventory differs from the accepted owner/actual item");
            if(run.superCase()&&paid!=null&&paid.inventoryHash()==spec.superHash())run.sourceFrames++;
            String phase=run.gun()&&run.age>=62&&run.age<85?"wall":run.gun()&&run.age>=87?"wall_removed":
                run.gun()&&run.age>=32&&run.age<=44?"ADS":paid!=null?"released_super":"ordinary_BACK";
            if(run.gun()&&run.age>=62&&run.age<85&&applied.collision()&&actual<desired-1.e-4)run.collisionFrames++;
            if(run.gun()&&run.age>=87&&run.age<96&&!applied.collision())run.clearFrames++;
            if(run.gun()&&!run.photoRequested&&run.age>=44&&run.age<=50&&applied.frame()==frame&&applied.owner()==mc.player.getId())
                photograph(mc,run,applied);
            if(store(run,phase)){
                var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("age",run.age);row.addProperty("phase",phase);
                row.addProperty("owner",applied.owner());row.addProperty("profile",applied.profile());row.addProperty("selection",applied.selection());
                row.addProperty("inventory",applied.inventory());row.addProperty("action",applied.action());row.addProperty("identity",applied.identity());
                row.addProperty("input_pitch",applied.inputPitch());row.addProperty("input_yaw",applied.inputYaw());row.add("actual_source_sample",JSON.toJsonTree(applied.source()));
                row.add("eye",point(applied.eye()));row.add("desired",point(applied.desired()));row.add("actual",point(applied.actual()));row.add("direction",point(applied.direction()));
                row.addProperty("desired_distance",desired);row.addProperty("actual_distance",actual);row.addProperty("collision",applied.collision());run.frames.add(row);
            }
        }else if(mode==CameraType.FIRST_PERSON){
            fail(run,applied==null,"source shoulder camera remained applied in first person");
            if(!run.driver()||run.age>=98){
                double distance=mc.gameRenderer.getMainCamera().getPosition().distanceTo(mc.player.getEyePosition(mc.getTimer().getGameTimeDeltaPartialTick(false)));
                fail(run,Double.isFinite(distance)&&distance<.5,"first-person camera did not return to the actual eye");run.fpFrames++;
                if(store(run,"first_person_restored")){var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("age",run.age);
                    row.addProperty("phase","first_person_restored");row.addProperty("source_camera_applied",false);row.addProperty("actual_camera_eye_distance",distance);run.frames.add(row);}
            }
        }
    }
    private static boolean store(Run run,String phase){int count=run.stored.getOrDefault(phase,0);if(count>=4||run.frames.size()>=32)return false;run.stored.put(phase,count+1);return true;}
    private static void photograph(Minecraft mc,Run run,NativeThirdPersonCamera.Applied applied){
        run.photoRequested=true;var file=output.getParent().resolve("screenshots/shoulder-gun-actual-back.png");
        run.photo.addProperty("requested",true);run.photo.addProperty("file",file.toString());run.photo.addProperty("actual_frame",applied.frame());
        run.photo.addProperty("age",run.age);run.photo.addProperty("owner",applied.owner());run.photo.addProperty("camera_mode","THIRD_PERSON_BACK");
        run.photo.addProperty("source_profile",applied.profile());run.photo.addProperty("source_selection",applied.selection());
        run.photo.addProperty("actual_viewport_width",mc.getMainRenderTarget().width);run.photo.addProperty("actual_viewport_height",mc.getMainRenderTarget().height);
        run.photo.addProperty("visual_acceptance",false);run.photo.addProperty("retry_for_missing_image",false);
        try{
            Files.createDirectories(output.getParent());
            Screenshot.grab(output.getParent().toFile(),file.getFileName().toString(),mc.getMainRenderTarget(),
                message->run.photoMessages.add(message.getString()));
        }catch(Exception error){run.photo.addProperty("request_error",error.toString());}
    }
    private static void photographResult(Run run){
        if(!run.photoRequested)return;var messages=new JsonArray();String value;
        while((value=run.photoMessages.poll())!=null)messages.add(value);
        if(!messages.isEmpty())run.photo.add("actual_write_callbacks",messages);
        try{
            var file=Path.of(run.photo.get("file").getAsString());boolean exists=Files.isRegularFile(file);
            run.photo.addProperty("file_exists",exists);run.photo.addProperty("file_bytes",exists?Files.size(file):0);
            run.photo.addProperty("write_observed",exists&&Files.size(file)>0&&run.photo.has("actual_write_callbacks"));
        }catch(Exception error){run.photo.addProperty("write_observed",false);run.photo.addProperty("write_error",error.toString());}
    }
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private static JsonArray point(Vec3 p){var row=new JsonArray();row.add(p.x);row.add(p.y);row.add(p.z);return row;}
    private static void fail(Run run,boolean passed,String message){if(!passed&&!run.failures.contains(message))run.failures.add(message);}
    public static JsonObject finish(Spec spec){
        var run=RUNS.get(spec.id());if(run==null){var empty=new JsonObject();empty.addProperty("handled",false);empty.add("failures",new JsonArray());return empty;}
        if(!run.finished){
            if(run.driver()){
                fail(run,run.backFrames>0,"no actual BACK source camera frames");fail(run,run.fpFrames>0,"no actual first-person restoration frames");
                if(run.gun()){
                    fail(run,run.shotSuccesses==2,"two ordinary operator shots did not succeed");
                    fail(run,run.initialAmmo>=0&&run.minimumAmmo<=run.initialAmmo-2,"actual server gun ammo did not consume both shots");
                    fail(run,run.collisionFrames>0&&run.clearFrames>0,"actual fixture wall shortening/removal not observed");
                }
                if(run.rangedTarget())fail(run,run.target>0&&run.serverHit&&Float.isFinite(run.initialHealth)
                    &&Float.isFinite(run.minimumHealth)&&run.minimumHealth<run.initialHealth,
                    "screen-centre attack did not damage the actual server target");
                if(run.superCase()){
                    fail(run,run.serverActive&&run.sourceFrames>0,"actual paid super/camera owner not observed");
                    fail(run,run.canceled&&run.serverExit,"ordinary super cancel did not reach actual server exit");
                }
                var mc=Minecraft.getInstance();if(mc.player!=null){clearKeys(mc);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);}
            }
            if(run.superCase()){
                run.failures.addAll(NativeSuperReticleObserver.finish(run.releaseKey()));
                run.failures.addAll(NativeSuperReticleObserver.finish(run.exitKey()));
            }
            run.finished=true;
        }
        photographResult(run);
        var result=summary(run);
        try{persist();NativeSuperReticleObserver.persist();}catch(Exception error){fail(run,false,"could not persist actual camera/reticle receipt: "+error);result=summary(run);}
        return result;
    }
    private static JsonObject summary(Run run){
        var result=new JsonObject();result.addProperty("handled",true);result.addProperty("driver_owned_here",run.driver());
        result.addProperty("actual_BACK_frames",run.backFrames);result.addProperty("actual_super_source_frames",run.sourceFrames);result.addProperty("actual_FP_restore_frames",run.fpFrames);
        result.addProperty("actual_wall_shortened_frames",run.collisionFrames);result.addProperty("actual_wall_removed_frames",run.clearFrames);
        result.addProperty("actual_operator_shot_successes",run.shotSuccesses);result.addProperty("actual_server_super_accepted",run.serverActive);result.addProperty("actual_server_super_exited",run.serverExit);
        if(run.rangedTarget()){
            result.addProperty("actual_server_target",run.target);result.addProperty("actual_server_snapshot_hit",run.serverHit);
            if(Float.isFinite(run.initialHealth))result.addProperty("initial_server_target_health",run.initialHealth);
            if(Float.isFinite(run.minimumHealth))result.addProperty("minimum_actual_server_target_health",run.minimumHealth);
        }
        if(run.gun())result.add("one_actual_BACK_image",run.photo);
        result.addProperty("original_creator_recovered",false);result.addProperty("source_camera_selection",NativeThirdPersonCameraProfile.SELECTION);
        result.addProperty("appearance_accepted",false);result.add("failures",JSON.toJsonTree(run.failures));result.add("inputs",run.inputs);result.add("actual_camera_frames",run.frames);return result;
    }
    private static void persist()throws Exception {
        if(output==null)return;var root=new JsonObject();root.addProperty("candidate_sha256",candidate);var rows=new JsonObject();
        RUNS.forEach((name,run)->{photographResult(run);rows.add(name,summary(run));});root.add("cases",rows);Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(root)+"\n");
    }
    private NativeShoulderFeedbackSegment(){}
}
