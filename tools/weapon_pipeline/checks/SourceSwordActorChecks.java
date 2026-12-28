import com.atlanticpho.destiny2mod.combat.SourceSwordProfile;
import com.atlanticpho.destiny2mod.combat.SourceSwordTimeline;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Real profile sampling and deadline classes, checked against independently
 * native-decoded actor endpoints. No Minecraft client or fake dash speed. */
public final class SourceSwordActorChecks {
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    public static void main(String[] arguments)throws Exception {
        Path repo=Path.of(arguments[0]),output=Path.of(arguments[1]);Gson gson=new Gson();
        var proof=JsonParser.parseString(Files.readString(output.resolve("all-action-trajectories.json"))).getAsJsonObject().getAsJsonObject("clips");
        int actions=0,cases=0,contacts=0;double worst=0;
        for(String item:List.of("1270948323","3487253372","3366545721")) {
            var root=JsonParser.parseString(Files.readString(repo.resolve("src/main/resources/data/destiny2_gunpack/data/guns/weapon_"+item+"_data.json"))).getAsJsonObject();
            var profile=gson.fromJson(root.get("source_sword"),SourceSwordProfile.class);profile.validate();
            for(var action:profile.actions.values()) {
                actions++;var actor=action.actorTrajectory;check(actor!=null,"all installed attacks require their original actor stream");
                var expected=proof.getAsJsonObject(action.clip.substring(7).toUpperCase(Locale.ROOT)).getAsJsonObject("trajectory").getAsJsonArray("displacement_metres");
                for(double scale:new double[]{.5,1,1.7,2.3})for(double yaw:new double[]{0,90,180,-43})for(boolean late:new boolean[]{false,true}) {
                    var timeline=new SourceSwordTimeline(0,action.durationSeconds*scale,action.contacts.stream().mapToDouble(c->c.timeSeconds*scale).toArray());
                    double[] actual={0,0,0},previous=actor.sample(0);double clock=0;int used=0;
                    while(!timeline.finished(clock)) {
                        clock+=late?(used%2==0?.17:.031):.05;
                        int end=timeline.drain(clock);check(end>=used,"deadline consumed backwards");contacts+=end-used;used=end;
                        var next=actor.sample(clock/scale);double f=next[0]-previous[0],left=next[1]-previous[1],r=Math.toRadians(yaw);
                        actual[0]+=-Math.sin(r)*f+Math.cos(r)*left;actual[1]+=next[2]-previous[2];actual[2]+=Math.cos(r)*f+Math.sin(r)*left;previous=next;
                    }
                    check(used==action.contacts.size()&&timeline.drain(clock+60)==used,"retiming duplicates or loses contacts");
                    double r=Math.toRadians(yaw),f=expected.get(0).getAsDouble(),left=expected.get(1).getAsDouble();
                    double[] target={-Math.sin(r)*f+Math.cos(r)*left,expected.get(2).getAsDouble(),Math.cos(r)*f+Math.sin(r)*left};
                    for(int axis=0;axis<3;axis++){double error=Math.abs(actual[axis]-target[axis]);worst=Math.max(worst,error);check(error<1e-8,"retiming or yaw changes original cumulative distance");}
                    cases++;
                }
                int frames=actor.sourceFrames;actor.sourceFrames++;
                try{profile.validate();throw new AssertionError("Invalid actor source frame count accepted");}catch(IllegalArgumentException expectedFailure){}finally{actor.sourceFrames=frames;}
            }
        }
        var result=new LinkedHashMap<String,Object>();result.put("status","PASS");result.put("profile_actions",actions);result.put("retiming_yaw_clock_cases",cases);result.put("contacts_consumed_once",contacts);result.put("cumulative_endpoint_max_error_metres",worst);
        Files.writeString(output.resolve("java-numeric-audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
