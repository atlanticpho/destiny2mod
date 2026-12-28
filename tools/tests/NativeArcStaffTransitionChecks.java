package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Original instruction fixtures include independent attack clocks, primary
 * pairs and both directions across a sparse guard/primary boundary. */
public final class NativeArcStaffTransitionChecks {
    private static int checks;
    private static double maxControl,maxAngle,maxPosition;
    private static int fittedHands;
    private static org.joml.Quaternionf rotation(Map<String,float[]> p,String key){var a=p.get(key);float r=(float)Math.PI/180;return new org.joml.Quaternionf().rotationZYX(a[2]*r,a[1]*r,a[0]*r);}
    private static org.joml.Quaternionf forearm(Map<String,float[]> p,String arm){return rotation(p,arm+".rotation").mul(rotation(p,arm+".joint_rotation"));}
    private static org.joml.Vector3f palm(Map<String,float[]> p,String arm,org.joml.Vector3f anchor){
        return new org.joml.Vector3f(p.get(arm+".position")).add(arm.equals("rightArm")?-5:5,2,0)
            .add(rotation(p,arm+".rotation").transform(new org.joml.Vector3f(0,4,0)))
            .add(forearm(p,arm).transform(new org.joml.Vector3f(anchor).sub(0,4,0)));
    }
    private static void hands(Map<String,float[]> source){
        for(float width:new float[]{2,2.5f}){
            var values=new HashMap<String,float[]>();source.forEach((k,v)->values.put(k,v.clone()));
            var right=new org.joml.Vector3f(-width,9,0);var left=new org.joml.Vector3f(width,9,0);
            var before=forearm(source,"rightArm").mul(rotation(source,"weapon.rotation"));
            if(!NativeSuperWristConstraint.fit(values,right,left))continue; // Authored released hands may exceed MC reach.
            var after=forearm(values,"rightArm").mul(rotation(values,"weapon.rotation"));
            if(1-Math.abs(before.dot(after))>1e-5)throw new AssertionError("MC hand fitting rotates the original locator");
            var delta=new org.joml.Vector3f(values.get("weapon.left_wrist_position")).mul((float)(1/com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK));
            forearm(values,"rightArm").transform(delta);
            var actual=palm(values,"leftArm",left).sub(palm(values,"rightArm",right));
            if(actual.distance(delta)>.002)throw new AssertionError("Final MC palms do not preserve original wrist separation: "+actual.distance(delta));
            fittedHands++;
        }
    }
    private static void close(double actual,double expected,String channel){
        double error=Math.abs(actual-expected);
        boolean angle=channel.contains("rotation")||channel.contains(".bend");
        if(angle){error=Math.abs(Math.IEEEremainder(actual-expected,360));maxAngle=Math.max(maxAngle,error);}
        else if(channel.startsWith("track"))maxPosition=Math.max(maxPosition,error);
        else maxControl=Math.max(maxControl,error);
        checks++;
        if(!Double.isFinite(actual)||error>(angle?.03:channel.startsWith("track")?.002:.0008))
            throw new AssertionError(channel+" actual="+actual+" native="+expected+" error="+error);
    }
    private static JsonObject read(String path)throws Exception{return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();}
    private static NativeControlCompositor.Pose pose(JsonObject row,NativeArcStaffStandingControlSampler staff,NativeArcStaffTravelControlSampler travel){
        float phase=row.get("phase").getAsFloat();
        return switch(row.get("kind").getAsString()){
            case "attack" -> staff.attackPose(row.get("clip").getAsString(),phase);
            case "standing" -> staff.standingPose(phase);
            case "guard" -> staff.guardPose(phase,staff.standingControls(phase),.37f);
            case "travel" -> travel.controlPose(List.of(new NativeArcStaffTravelControlSampler.Weighted(
                travel.profiles().stream().filter(p->p.bankRow()==1066).findFirst().orElseThrow(),1)),phase,0);
            default -> throw new AssertionError("Unknown fixture request");
        };
    }
    private static NativeControlCompositor.Activity activity(JsonObject row,float weight,NativeArcStaffStandingControlSampler staff,NativeArcStaffTravelControlSampler travel){
        return new NativeControlCompositor.Activity(pose(row,staff,travel),row.get("kind").getAsString().equals("guard")?2:1,weight);
    }
    public static void main(String[] args)throws Exception{
        var staff=new NativeArcStaffStandingControlSampler(read("src/main/resources/assets/destiny2mod/arc/arc_staff_standing_controls.json"));
        var travel=new NativeArcStaffTravelControlSampler(read("src/main/resources/assets/destiny2mod/arc/arc_staff_travel_controls.json"));
        var fixture=read("tools/tests/fixtures/native_staff_control_transitions.json");int cases=0;
        for(var value:fixture.getAsJsonArray("cases")){
            var row=value.getAsJsonObject();var requests=new ArrayList<NativeControlCompositor.Activity>();
            float weight=row.get("current_weight").getAsFloat();requests.add(activity(row.getAsJsonObject("current"),weight,staff,travel));
            if(!row.get("previous").isJsonNull())requests.add(activity(row.getAsJsonObject("previous"),1-weight,staff,travel));
            var result=staff.completeActivities(requests);var expected=row.getAsJsonArray("controls");
            for(int i=0;i<expected.size();i++)for(int k=0;k<8;k++)close(result.controls()[i][k],expected.get(i).getAsJsonArray().get(k).getAsDouble(),"control "+cases+"/"+i+"/"+k);
            var primary=row.getAsJsonArray("primary");
            for(int i=0;i<primary.size();i++){
                double dot=0;for(int k=0;k<4;k++)dot+=result.primary()[i][k]*primary.get(i).getAsJsonArray().get(k).getAsDouble();
                for(int k=0;k<8;k++)close(result.primary()[i][k]*(k<4&&dot<0?-1:1),primary.get(i).getAsJsonArray().get(k).getAsDouble(),"rig "+cases+"/"+i+"/"+k);
            }
            var tracks=row.getAsJsonObject("tracks");
            if(!result.values().keySet().equals(tracks.keySet()))throw new AssertionError("Final channel ownership differs");
            for(var entry:tracks.entrySet())for(int k=0;k<3;k++)close(result.values().get(entry.getKey())[k],entry.getValue().getAsJsonArray().get(k).getAsDouble(),"track "+cases+"/"+entry.getKey()+"/"+k);
            hands(result.values());cases++;
        }
        System.out.println("PASS "+cases+" original Staff control transition cases, "+checks+" values; max control/rig="+maxControl+", angle="+maxAngle+", position="+maxPosition);
        if(fittedHands==0)throw new AssertionError("No reachable final hand pair checked");
        System.out.println("PASS "+fittedHands+" final hand-pair/locator orientation checks");
    }
}
