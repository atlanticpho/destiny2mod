package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;

/** Current standing row1068 and guard1687 control stacks. The omitted
 * B219A354 pose-space input is not replaced by a synthetic zero producer. */
public final class NativeArcStaffStandingControlSampler {
    public record Completed(float[][] controls,double[][] primary,Map<String,float[]> values) {}
    private final NativeControlClip body,hand;
    private final int bodyAccepted,handAccepted,weaponParent;
    private final float duration;
    private final float[][] rest;
    private static final float[] FORWARD={1,0,0,0};
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;
    private final NativeControlClip guard,guardOverlay;
    private final int guardAccepted,guardOverlayAccepted;
    private final float guardDuration;
    private final NativeAnimationParameters.Program guardParameters;
    private final NativeControlClip air,airOverlay;
    private final int airAccepted,airOverlayAccepted,airLayer;
    private final com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyPoseSpace airSpace;
    private final NativeAnimationParameters.Program airParameters;
    private final Map<String,NativeControlClip> attacks=new java.util.HashMap<>();
    private final Map<String,Integer> attackAccepted=new java.util.HashMap<>();

    public NativeArcStaffStandingControlSampler(JsonObject source){
        var curves=source.getAsJsonObject("curves");
        var main=curves.getAsJsonObject("80A8A923");var overlay=curves.getAsJsonObject("80A8A961");
        body=new NativeControlClip(main);hand=new NativeControlClip(overlay);
        bodyAccepted=main.get("accepted_controls").getAsInt();handAccepted=overlay.get("accepted_controls").getAsInt();
        duration=source.get("duration_seconds").getAsFloat();
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();var locator=source.getAsJsonArray("weapon_locator");double[] srt=new double[8];
        for(int i=0;i<8;i++)srt[i]=locator.get(i).getAsDouble();retarget=new NativeCurrentBodyRetarget(schema,weaponParent,srt);
        var request=source.getAsJsonObject("guard_request");
        var guardCurves=request.getAsJsonObject("curves");
        var idle=guardCurves.getAsJsonObject("80A8AB00");var overlayGuard=guardCurves.getAsJsonObject("80A8AAF0");
        guard=new NativeControlClip(idle);guardOverlay=new NativeControlClip(overlayGuard);
        guardAccepted=idle.get("accepted_controls").getAsInt();guardOverlayAccepted=overlayGuard.get("accepted_controls").getAsInt();
        guardDuration=idle.get("source_duration_seconds").getAsFloat();
        guardParameters=NativeAnimationParameters.compileProgram(request.getAsJsonObject("parameter_program"));
        var airborne=source.getAsJsonObject("airborne");
        var airCurves=airborne.getAsJsonObject("curves");
        var airSource=airCurves.getAsJsonObject(airborne.get("primary").getAsString());
        var secondary=airborne.getAsJsonObject("secondary");
        var airSecondary=airCurves.getAsJsonObject(secondary.get("clip").getAsString());
        air=new NativeControlClip(airSource);airOverlay=new NativeControlClip(airSecondary);
        airAccepted=airSource.get("accepted_controls").getAsInt();airOverlayAccepted=airSecondary.get("accepted_controls").getAsInt();
        airLayer=secondary.get("layer_id").getAsInt();airSpace=new com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyPoseSpace(secondary);
        airParameters=NativeAnimationParameters.compileProgram(airborne.getAsJsonObject("parameter_program"));
        var attackSource=source.getAsJsonObject("attack_controls");
        for(var entry:attackSource.getAsJsonObject("curves").entrySet()){
            var curve=entry.getValue().getAsJsonObject();var clip=new NativeControlClip(curve);
            attacks.put(entry.getKey(),clip);attackAccepted.put(entry.getKey(),curve.get("accepted_controls").getAsInt());
        }
    }
    public float duration(){return duration;}
    public float guardDuration(){return guardDuration;}
    int activityClass(boolean guarding){
        int mode=(guarding?guard:body).compositionMode();
        return mode==0?1:mode==1||mode==2?2:0; // Current B83450, source clip +181.
    }
    NativeAnimationParameters newGuardState(){return guardParameters.newState();}
    NativeAnimationParameters newAirState(){return airParameters.newState();}
    public float airDuration(){return air.duration();}
    public float[][] airborneControls(float phase,float x,float y,float weight){
        return compose(airbornePose(phase,x,y,weight));
    }
    float[][] compose(NativeControlCompositor.Pose pose){return NativeControlCompositor.composeCurrent(rest,pose.base()==null?rest:pose.base(),pose.layers());}
    NativeControlCompositor.Pose airbornePose(float phase,float x,float y,float weight){
        var stack=new java.util.ArrayList<NativeControlCompositor.Layer>();
        stack.add(new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(air.sample(phase,airAccepted),1))));
        stack.add(new NativeControlCompositor.Layer(10,1,List.of(new NativeControlCompositor.Source(hand.sample(phase,handAccepted),1))));
        if(weight>0){
            var sources=new java.util.ArrayList<NativeControlCompositor.Source>();
            for(var point:airSpace.sample(x,y))sources.add(new NativeControlCompositor.Source(airOverlay.sample(point.frame()/(airOverlay.duration()*30),airOverlayAccepted),point.weight()));
            stack.add(new NativeControlCompositor.Layer(airLayer,Math.clamp(weight,0,1),sources));
        }
        return new NativeControlCompositor.Pose(stack);
    }
    /** MC guard action supplies the activity clock and actual locomotion base.
     * Source mode2 preserves unkeyed controls; layer20 uses speed/crouch1:126. */
    public Completed guard(float phase,float[][] locomotion,float overlayWeight){
        var pose=guardPose(phase,locomotion,overlayWeight);
        return complete(NativeControlCompositor.composeCurrent(rest,locomotion,pose.layers()));
    }
    NativeControlCompositor.Pose guardPose(float phase,float[][] locomotion,float overlayWeight){
        if(!Float.isFinite(phase)||phase<0||phase>1)throw new IllegalArgumentException("Actual guard phase required");
        return new NativeControlCompositor.Pose(List.of(
            new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(guard.sample(phase,guardAccepted),1))),
            new NativeControlCompositor.Layer(20,overlayWeight,List.of(new NativeControlCompositor.Source(guardOverlay.sample(phase,guardOverlayAccepted),1)))),locomotion);
    }
    /** Both curves use the same normalized activity time. Original layer10
     * mode2 maps that phase to its own one-frame interval. */
    public Completed sample(float normalizedPhase){
        return complete(standingControls(normalizedPhase));
    }
    float[][] standingControls(float normalizedPhase){
        return NativeControlCompositor.composeCurrent(rest,standingPose(normalizedPhase).layers());
    }
    NativeControlCompositor.Pose standingPose(float normalizedPhase){
        if(!Float.isFinite(normalizedPhase)||normalizedPhase<0||normalizedPhase>1)
            throw new IllegalArgumentException("Actual normalized standing activity time required");
        var stack=List.of(new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(body.sample(normalizedPhase,bodyAccepted),1))),
            new NativeControlCompositor.Layer(10,1,List.of(new NativeControlCompositor.Source(hand.sample(normalizedPhase,handAccepted),1))));
        return new NativeControlCompositor.Pose(stack);
    }
    public NativeControlCompositor.Pose attackPose(String sourceClip,float phase){
        var clip=attacks.get(sourceClip);
        if(clip==null)throw new IllegalArgumentException("Unprepared Staff source attack "+sourceClip);
        return new NativeControlCompositor.Pose(List.of(new NativeControlCompositor.Layer(0,1,
            List.of(new NativeControlCompositor.Source(clip.sample(phase,attackAccepted.get(sourceClip)),1)))));
    }
    public Completed completeActivities(List<NativeControlCompositor.Activity> requests){
        return complete(NativeControlCompositor.composeActivities(rest,requests));
    }
    Completed complete(float[][] controls){
        var primary=rig.evaluate(controls,FORWARD,FORWARD);
        return new Completed(controls,primary,Map.copyOf(retarget.map(auxiliary.evaluate(primary,weaponParent),true)));
    }
}
