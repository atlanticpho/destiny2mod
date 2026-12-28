package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeWarlockGlideClient;
import com.atlanticpho.destiny2mod.ability.NativeWarlockGlidePhysics;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.network.GuardianJumpPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Three ordinary movement cases in the existing shared batch. Real keys and
 * normal jump requests drive it; actual server flight commands prove control.
 * This does not sample poses, write velocity, or start a client/subscriber. */
public final class WarlockGlideFeedback {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String,String> STYLES=Map.of("warlock_burst_glide","BURST","warlock_strafe_glide","STRAFE","warlock_balanced_glide","BALANCED");
    private static final Map<String,Long> INVENTORIES=Map.of("BURST",3686638442L,"STRAFE",3686638443L,"BALANCED",3686638441L);
    private static Path output;private static String candidate;private static Run current;
    private static final Map<String,JsonObject> results=new LinkedHashMap<>();
    private static final class Run {
        final Spec spec;final Set<String> failures=new LinkedHashSet<>();final JsonArray inputs=new JsonArray(),samples=new JsonArray();
        final Map<String,Integer> saved=new HashMap<>();
        boolean platform,jumped,requested,initialDirection,actualAir,stopped,restored;
        long runway=-1,jump=-1,accepted=-1,instance,start,cancel=-1,lastCommand=Long.MIN_VALUE,coastSequence,leftSequence;
        int age,coastFrames,leftFrames,backFrames,nativeFrames,clientTravelFrames;long lastLocalTick=Long.MIN_VALUE;
        double cancelY;String phase="platform";
        Run(Spec spec){this.spec=spec;}
    }
    public static void configure(Path directory,String sha){output=directory.resolve("ordinary-warlock-glide/receipt.json");candidate=sha;current=null;results.clear();WarlockGlideExitFeedback.configure(sha);}
    public static void begin(Spec spec){current=spec.kind().equals("warlock_glide")?new Run(spec):null;WarlockGlideExitFeedback.begin(spec);}
    private static void keys(Minecraft mc,int forward,int left,boolean jump){
        mc.options.keyUp.setDown(forward>0);mc.options.keyDown.setDown(forward<0);mc.options.keyLeft.setDown(left>0);mc.options.keyRight.setDown(left<0);
        mc.options.keyJump.setDown(jump);mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    private static void turn(Minecraft mc,float yaw,float pitch){mc.player.setYRot(yaw);mc.player.setXRot(pitch);}
    private static void event(Run run,String name,long now){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",now);row.addProperty("age",run.age);run.inputs.add(row);}
    private static void phase(Run run,String phase,long now){if(!run.phase.equals(phase)){run.phase=phase;event(run,"phase_"+phase,now);}}
    private static long number(Map<String,Object> facts,String key,long missing){var value=facts.get(key);return value instanceof Number n?n.longValue():missing;}
    private static double scalar(Map<String,Object> facts,String key){var value=facts.get(key);return value instanceof Number n?n.doubleValue():Double.NaN;}
    private static Vec3 vector(Map<String,Object> facts,String key){return facts.get(key) instanceof Vec3 v?v:null;}
    private static double flatCross(Vec3 a,Vec3 b){return a.x*b.z-a.z*b.x;}
    private static boolean finite(Vec3 value){return value!=null&&Double.isFinite(value.x)&&Double.isFinite(value.y)&&Double.isFinite(value.z);}
    public static void tick(Minecraft mc,Spec spec,Snapshot server,int age,long now){
        var run=current;if(run==null||!run.spec.id().equals(spec.id())||mc.player==null)return;run.age=age;
        keys(mc,0,0,false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(server==null||!server.id().equals(spec.id()))return;
        WarlockGlideExitFeedback.tick(mc,spec,server);
        if(server.superCast()!=0||NativeRoamingSuperClient.state(mc.player)!=null)run.failures.add("ordinary_glide_used_a_super");
        var facts=server.ordinaryGlide();
        if(!run.platform&&age>=4){mc.player.connection.sendCommand("d2motionfeedback warlock_glide_platform");run.platform=true;event(run,"restricted_real_platform_prepare",now);}
        if(run.runway<0&&run.platform&&server.y()>96.5&&mc.player.getY()>96.5&&server.grounded()&&mc.player.onGround()){
            run.runway=now;phase(run,"real_ground_runway",now);
        }
        if(run.runway>=0&&!run.jumped){
            turn(mc,0,0);keys(mc,1,0,false);
            if(now-run.runway>=8&&server.grounded()&&mc.player.onGround()){
                keys(mc,1,0,true);run.jumped=true;run.jump=now;phase(run,"real_ground_jump",now);event(run,"actual_jump_key",now);
            }
        }else if(run.jumped&&run.accepted<0){
            keys(mc,1,0,false);turn(mc,0,0);
            if(!server.grounded()&&!mc.player.onGround()){
                run.actualAir=true;
                if(!run.requested&&mc.player.getDeltaMovement().y>0){NetworkHandler.sendToServer(new GuardianJumpPacket());run.requested=true;event(run,"normal_air_jump_starts_glide",now);}
            }
        }
        if(run.requested&&run.accepted<0&&!facts.isEmpty()){
            long identity=number(facts,"actual_instance",0),start=number(facts,"actual_start",-1);
            if(identity>0&&identity==server.airCast()&&server.airAction()==38&&identity==GuardianActionClient.airMovementInstance(mc.player)
                &&start==server.airStart()&&Boolean.TRUE.equals(facts.get("authority_matches_flight"))){
                run.instance=identity;run.start=start;run.accepted=now;phase(run,"view_only_coast",now);event(run,"actual_same_server_client_glide38",now);
                if(!STYLES.get(spec.id()).equals(facts.get("style"))||number(facts,"inventory_hash",0)!=INVENTORIES.get(STYLES.get(spec.id())))run.failures.add("actual_server_selected_different_glide_mode");
                var entry=vector(facts,"entry_known_movement");var initial=vector(facts,"initial_commanded_velocity");
                if(finite(entry)&&finite(initial)&&entry.horizontalDistance()>.015&&initial.horizontalDistance()>.015){
                    double cross=Math.abs(flatCross(entry,initial))/(entry.horizontalDistance()*initial.horizontalDistance());
                    if(cross<=1e-6&&entry.x*initial.x+entry.z*initial.z>0)run.initialDirection=true;
                    else run.failures.add("initial_glide_replaced_actual_entry_momentum_direction");
                }
            }
        }
        if(run.accepted>=0&&run.cancel<0){
            long elapsed=now-run.accepted;
            if(elapsed<12){phase(run,"view_only_coast",now);keys(mc,0,0,false);turn(mc,elapsed<6?90:-90,elapsed<6?-60:60);}
            else if(elapsed<24){phase(run,"real_left_key",now);keys(mc,0,1,false);turn(mc,0,0);}
            else if(elapsed<36){phase(run,"real_back_key",now);keys(mc,-1,0,false);turn(mc,0,0);}
            if(elapsed>=36||age>=spec.ticks()-40){
                keys(mc,0,0,false);turn(mc,0,0);NetworkHandler.sendToServer(new GuardianJumpPacket());run.cancel=now;run.cancelY=server.y();
                phase(run,"normal_stop_request",now);event(run,"normal_air_jump_stops_same_glide",now);
            }
        }
        observe(run,facts,server);
        var local=NativeWarlockGlideClient.snapshot(mc.player);
        if(run.instance>0&&number(local,"actual_instance",0)==run.instance&&number(local,"actual_start",-1)==run.start
            &&Boolean.TRUE.equals(local.get("active"))&&number(local,"moved_at",Long.MIN_VALUE)>=now-1){
            long localTick=number(local,"actual_local_tick",Long.MIN_VALUE);
            if(localTick!=run.lastLocalTick){
                run.lastLocalTick=localTick;
                if(!Boolean.TRUE.equals(local.get("vanilla_travel_cancelled"))||!Boolean.FALSE.equals(local.get("client_reapplied_first_catch")))run.failures.add("native_glide_client_did_not_exclusively_consume_command");
                else run.clientTravelFrames++;
                if(run.saved.getOrDefault("actual_native_client_travel",0)<2){
                    run.saved.merge("actual_native_client_travel",1,Integer::sum);var row=new JsonObject();row.addProperty("observation","actual_native_client_travel");row.add("actual_client_travel",JSON.toJsonTree(local));run.samples.add(row);
                }
            }
        }
        if(run.cancel>=0){
            if(facts.isEmpty()&&server.airAction()!=38&&GuardianActionClient.airMovementInstance(mc.player)==0){
                if(!run.stopped){run.stopped=true;event(run,"actual_server_client_glide_retired",now);}
                if((server.grounded()&&mc.player.onGround())||(server.y()<run.cancelY-.5&&mc.player.getDeltaMovement().y<-.1))run.restored=true;
            }
        }
    }
    private static void observe(Run run,Map<String,Object> facts,Snapshot server){
        if(run.instance<=0||facts.isEmpty())return;
        if(number(facts,"actual_instance",0)!=run.instance||number(facts,"actual_start",-1)!=run.start){run.failures.add("ordinary_glide_identity_changed_inside_one_cast");return;}
        if(!Boolean.TRUE.equals(facts.get("authority_matches_flight"))){run.failures.add("ordinary_glide_snapshot_is_not_current_authority");return;}
        long tick=number(facts,"command_tick",Long.MIN_VALUE);if(tick<run.start||tick==run.lastCommand)return;run.lastCommand=tick;
        var momentum=vector(facts,"command_momentum");var command=vector(facts,"commanded_velocity");
        if(!finite(momentum)||!finite(command)){run.failures.add("nonfinite_actual_glide_command");return;}
        if(!"original_CD4510_with_explicit_MC_host_binding".equals(facts.get("physics_origin"))
            ||!(facts.get("native_parameters") instanceof NativeWarlockGlidePhysics.Parameters parameters)){
            run.failures.add("actual_glide_did_not_use_recovered_native_kernel");return;
        }
        run.nativeFrames++;
        int forward=(int)number(facts,"command_forward",9),left=(int)number(facts,"command_left",9);
        long sequence=number(facts,"command_input_sequence",0);double yaw=scalar(facts,"command_yaw"),pitch=scalar(facts,"command_pitch");
        String observed=null;
        if(forward==0&&left==0&&(Math.abs(yaw)>45||Math.abs(pitch)>30)&&momentum.horizontalDistance()>.015&&command.horizontalDistance()>.015&&sequence>0){
            run.coastSequence=Math.max(run.coastSequence,sequence);
            // CD4510 adds braking after turning the old velocity, so its final
            // direction can exceed the turn angle alone. Bound the whole change
            // by the rotation chord plus the maximum source acceleration step;
            // source velocities are per second, while these facts are per tick.
            double dt=.05f,turn=Math.abs(parameters.momentumTurnPerSecond())*dt;
            double rotation=2*momentum.horizontalDistance()*Math.sin(Math.min(Math.PI,turn)*.5);
            double acceleration=Math.max(Math.abs(parameters.acceleration()),Math.abs(parameters.signedSlowAcceleration()))*dt/20;
            double change=Math.hypot(command.x-momentum.x,command.z-momentum.z);
            if(change>rotation+acceleration+1e-6)run.failures.add("view_only_glide_exceeds_original_bounded_velocity_change");
            else {run.coastFrames++;observed="actual_no_key_view_turn";}
        }
        if(forward==0&&left==1&&Math.abs(yaw)<15&&sequence>0&&sequence>run.coastSequence){
            run.leftSequence=Math.max(run.leftSequence,sequence);
            if(command.x-momentum.x>1e-6){run.leftFrames++;observed="actual_left_key_consumed";}
        }
        if(forward==-1&&left==0&&Math.abs(yaw)<15&&sequence>0&&sequence>run.leftSequence){
            if(command.z-momentum.z< -1e-6){run.backFrames++;observed="actual_back_key_consumed";}
        }
        if(observed!=null&&run.saved.getOrDefault(observed,0)<2){
            run.saved.merge(observed,1,Integer::sum);var sample=new JsonObject();sample.addProperty("observation",observed);sample.addProperty("server_snapshot_tick",server.tick());
            sample.add("actual_server_flight",JSON.toJsonTree(facts));run.samples.add(sample);
        }
    }
    private static void require(Run run,boolean value,String failure){if(!value)run.failures.add(failure);}
    public static JsonObject finish(Spec spec){
        var run=current;if(run==null||!run.spec.id().equals(spec.id())){var empty=new JsonObject();empty.addProperty("handled",false);empty.add("failures",new JsonArray());return empty;}
        require(run,run.platform&&run.runway>=0&&run.jumped&&run.actualAir,"not_covered_real_platform_run_and_jump");
        require(run,run.instance>0&&run.accepted>=0,"not_covered_actual_same_server_client_glide38");
        require(run,run.initialDirection,"not_covered_nonzero_actual_entering_momentum_direction");
        require(run,run.coastFrames>=2,"not_covered_no_keys_view_turn_preserves_actual_momentum");
        require(run,run.leftFrames>=2,"not_covered_real_left_input_consumed_by_same_server_glide");
        require(run,run.backFrames>=2,"not_covered_real_back_input_consumed_by_same_server_glide");
        require(run,run.cancel>=0&&run.stopped,"not_covered_normal_request_and_glide_retirement");
        require(run,run.restored,"not_covered_normal_descent_or_landing_after_glide_stop");
        var exit=WarlockGlideExitFeedback.finish(spec);for(var failure:exit.getAsJsonArray("failures"))run.failures.add("exit39/"+failure.getAsString());
        require(run,run.nativeFrames>=6,"not_covered_actual_server_native_kernel_commands");
        require(run,run.clientTravelFrames>=6,"not_covered_actual_native_client_travel_without_vanilla_gravity_drag");
        var mc=Minecraft.getInstance();if(mc.player!=null)keys(mc,0,0,false);
        var row=new JsonObject();row.addProperty("handled",true);row.addProperty("case",spec.id());row.addProperty("candidate_sha256",candidate);
        row.addProperty("actual_glide_instance",run.instance);row.addProperty("actual_glide_start",run.start);row.addProperty("actual_no_key_view_turn_frames",run.coastFrames);
        row.addProperty("actual_left_input_command_frames",run.leftFrames);row.addProperty("actual_back_input_command_frames",run.backFrames);
        row.addProperty("normal_retirement",run.stopped);row.addProperty("normal_descent_or_landing_restored",run.restored);
        row.addProperty("native_server_command_frames",run.nativeFrames);row.addProperty("native_client_travel_frames",run.clientTravelFrames);
        row.addProperty("native_D2_physics_complete",false);row.addProperty("physics_origin","original_CD4510_with_explicit_MC_host_binding");row.addProperty("visual_acceptance",false);
        row.add("native_exit_render",exit);row.add("real_inputs",run.inputs);row.add("actual_server_command_samples",run.samples);row.add("failures",JSON.toJsonTree(run.failures));results.put(spec.id(),row);
        var document=new JsonObject();document.addProperty("candidate_sha256",candidate);document.add("cases",JSON.toJsonTree(results.values()));
        try{if(output!=null){Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(document)+"\n");}}
        catch(Exception error){run.failures.add("receipt_write_failed_"+error.getClass().getSimpleName());row.add("failures",JSON.toJsonTree(run.failures));}
        return row;
    }
    private WarlockGlideFeedback(){}
}
