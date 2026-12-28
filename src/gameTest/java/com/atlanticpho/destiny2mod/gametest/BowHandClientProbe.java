package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Observe the actual posed rigid MC arms, not only the charge phase counter.
 * The decoded/FK hand target itself is separately checked by the source oracle.
 * Here its final sampled channel must reach the real model terminal and arm axis.
 */
final class BowHandClientProbe {
    private static boolean installed,enabled;
    private static int tick;
    private static long samples;
    private static long renderSerial,lastAcceptedSerial,lastProgress,continuousSteps,oldIdleChargeResetCount;
    private static Object lastRunner;
    private static double contactError,axisError,maxStep,maxAxisStep,minSeparation;
    private static final Set<String> clips=new TreeSet<>(),states=new TreeSet<>();
    private static final Map<String,Vector3f> previousContacts=new HashMap<>(),previousAxes=new HashMap<>();
    private static final Map<String,JsonObject> previousSamples=new HashMap<>();
    private static JsonObject terminalStepWitness,axisStepWitness;
    static void reset(boolean bow,JsonObject rig){
        enabled=bow;samples=0;contactError=axisError=maxStep=maxAxisStep=0;minSeparation=Double.POSITIVE_INFINITY;
        renderSerial=lastAcceptedSerial=lastProgress=continuousSteps=oldIdleChargeResetCount=0;lastRunner=null;
        clips.clear();states.clear();previousContacts.clear();previousAxes.clear();previousSamples.clear();terminalStepWitness=axisStepWitness=null;
        if(!bow)return;
        for(var name:List.of("lefthand","righthand")){
            var hand=rig.getAsJsonObject("hands").getAsJsonObject(name);
            if(!hand.has("source_contact_bind_local")||!hand.get("source_arm_axis_from_elbow_contact").getAsBoolean())
                throw new AssertionError("Bow runtime retained weapon-locator/wrist arm mapping: "+name);
        }
        if(!installed){installed=true;var previous=FirstPersonRenderGunEvent.posedModelProbe;
            FirstPersonRenderGunEvent.posedModelProbe=model->{if(previous!=null)previous.accept(model);sample(model);};}
    }
    static void tick(int value){tick=value;}
    private static double angle(Vector3f a,Vector3f b){return Math.toDegrees(Math.atan2(new Vector3f(a).cross(b).length(),a.dot(b)));}
    private static void sample(BedrockGunModel model){
        long serial=++renderSerial;
        var mc=Minecraft.getInstance();if(!enabled||mc.player==null||tick<70||tick>=270)return;
        var controller=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController();
        var runner=controller.getAnimation(0);if(runner==null||runner.isTransitioning())return;
        boolean continuous=lastAcceptedSerial==serial-1&&lastRunner==runner&&runner.getProgressNs()>=lastProgress;
        if(!continuous){previousContacts.clear();previousAxes.clear();previousSamples.clear();}
        var animation=runner.getAnimation();float time=(float)runner.getProgressNs()/1e9f;
        var contacts=new ArrayList<Vector3f>();
        for(String name:List.of("lefthand","righthand")){
            var hand=model.getNode(name);if(hand==null)throw new AssertionError("Rendered bow arm is missing: "+name);
            var channels=animation.getChannels().get(name);if(channels==null)throw new AssertionError("Source bow arm channels missing: "+name);
            float[][] values=new float[3][];for(var channel:channels)values[channel.type.ordinal()]=channel.getResult(time);
            for(var value:values)if(value==null)throw new AssertionError("Incomplete source bow arm TRS");
            var expectedRotation=values[1].length==4?new Quaternionf(values[1][0],values[1][1],values[1][2],values[1][3]):
                new Quaternionf().rotationZYX(values[1][2],values[1][1],values[1][0]);
            var actualContact=new Vector3f(hand.x/16+hand.offsetX,hand.y/16+hand.offsetY,hand.z/16+hand.offsetZ);
            var expectedContact=new Vector3f(hand.x/16+values[0][0],hand.y/16-values[0][1],hand.z/16+values[0][2]);
            var actualAxis=hand.additionalQuaternion.transform(new Vector3f(0,1,0)).normalize();
            var expectedAxis=expectedRotation.transform(new Vector3f(0,1,0)).normalize();
            double distance=actualContact.distance(expectedContact),rotation=angle(actualAxis,expectedAxis);
            if(!Double.isFinite(distance)||!Double.isFinite(rotation)||distance>1e-5||rotation>.01)
                throw new AssertionError("Actual bow hand differs from original sampled control output: "+name+" contact="+distance+" axis="+rotation+" clip="+animation.name);
            contactError=Math.max(contactError,distance);axisError=Math.max(axisError,rotation);samples++;
            var previous=previousContacts.put(name,new Vector3f(actualContact));var previousAxis=previousAxes.put(name,new Vector3f(actualAxis));
            var witness=new JsonObject();witness.addProperty("bone",name);witness.addProperty("clip",animation.name);
            witness.addProperty("runner_identity",System.identityHashCode(runner));witness.addProperty("render_frame_serial",serial);
            witness.addProperty("fixture_tick",tick);witness.addProperty("runner_progress_ns",runner.getProgressNs());witness.addProperty("wall_clock_ns",System.nanoTime());
            var machine=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
            if(machine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine nativeMachine&&nativeMachine.chargeController()!=null)
                witness.addProperty("mc_charge_parameter",nativeMachine.chargeController().phase());
            witness.add("sampled_source_channels",new Gson().toJsonTree(values));
            witness.add("rendered_terminal_blocks",new Gson().toJsonTree(new float[]{actualContact.x,actualContact.y,actualContact.z}));
            witness.add("rendered_axis",new Gson().toJsonTree(new float[]{actualAxis.x,actualAxis.y,actualAxis.z}));
            var priorWitness=previousSamples.put(name,witness);
            if(previous!=null){
                if((animation.name.equals("native.80a8a21c")||animation.name.equals("native.80a8a200"))
                        &&priorWitness.has("mc_charge_parameter")&&witness.has("mc_charge_parameter")
                        &&priorWitness.get("mc_charge_parameter").getAsFloat()>0&&witness.get("mc_charge_parameter").getAsFloat()==0)
                    oldIdleChargeResetCount++;
                continuousSteps++;double step=previous.distance(actualContact),axisStep=angle(previousAxis,actualAxis);
                if(step>maxStep){maxStep=step;terminalStepWitness=pair(priorWitness,witness,step);}
                if(axisStep>maxAxisStep){maxAxisStep=axisStep;axisStepWitness=pair(priorWitness,witness,axisStep);}
            }
            contacts.add(actualContact);
        }
        minSeparation=Math.min(minSeparation,contacts.get(0).distance(contacts.get(1)));clips.add(animation.name);
        lastAcceptedSerial=serial;lastRunner=runner;lastProgress=runner.getProgressNs();
        states.add(tick<80?"standing":tick<140?"hip_charge":tick<165?"nocking":tick<195?"ads_standing":tick<255?"ads_charge":"ads_nocking");
    }
    private static JsonObject pair(JsonObject before,JsonObject after,double delta){var result=new JsonObject();result.add("before",before.deepCopy());result.add("after",after.deepCopy());result.addProperty("delta",delta);return result;}
    static JsonObject result(){
        if(oldIdleChargeResetCount!=0)throw new AssertionError("Retired bow draw phase reset before action handoff: "+oldIdleChargeResetCount);
        if(samples<20||!states.containsAll(List.of("standing","hip_charge","nocking","ads_standing","ads_charge","ads_nocking")))
            throw new AssertionError("Bow actual-hand consumer coverage incomplete: "+samples+" "+states);
        var row=new JsonObject();row.addProperty("actual_hand_channel_samples",samples);row.addProperty("max_terminal_consumer_error_blocks",contactError);
        row.addProperty("max_axis_consumer_error_degrees",axisError);row.addProperty("max_rendered_terminal_step_blocks",maxStep);
        row.addProperty("max_rendered_axis_step_degrees",maxAxisStep);row.addProperty("min_rendered_hand_separation_blocks",minSeparation);
        row.addProperty("continuous_rendered_step_samples",continuousSteps);row.addProperty("step_metric_requires_consecutive_same_runner_no_clock_wrap",true);
        row.add("maximum_terminal_step_witness",terminalStepWitness);row.add("maximum_axis_step_witness",axisStepWitness);
        row.addProperty("same_bone_witness",true);row.addProperty("smooth_motion_accepted",false);
        row.addProperty("old_idle_same_runner_charge_reset_count",oldIdleChargeResetCount);row.addProperty("charge_handoff_accepted",true);
        row.add("source_clips",new Gson().toJsonTree(clips));row.add("states",new Gson().toJsonTree(states));
        row.addProperty("crossfade_frames_excluded",true);row.addProperty("native_external_ik_verified",false);return row;
    }
}
