package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Real D863 declarations: finite launch -> held air pose -> actual ground
 * predicate. Exercises both sides of the independent optional camera group. */
public class NativeFistsAirSequenceChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static final class Host implements NativeThermiteSourceTimeline.Host {
        final float optionalCamera;
        float airborne=1;
        final List<String> events=new ArrayList<>();
        Host(float optionalCamera){this.optionalCamera=optionalCamera;}
        public float scalar(int key){return key==0x6A68789F?airborne:optionalCamera;}
        public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
        public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float age){
            events.add("start:"+work.index());
            // Prepared AD9B is 40 half-frame intervals at 60 Hz. Work4's
            // source +2A retains its last pose until the landing predicate.
            if(work.index()==3)NativeFistsEquipmentRequests.bodyStarted(clock,2f/3,age,false);
            if(work.index()==4)NativeFistsEquipmentRequests.bodyStarted(clock,1,age,true);
        }
        public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){events.add("end:"+work.index());}
        public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){events.add("stop:"+work.index());}
        public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){}
        public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){}
        public void completed(){events.add("root:end");}
    }
    public static void main(String[] args)throws Exception {
        var path=Path.of("src/main/resources/assets/destiny2mod/native_skills/arc/fists_actions_complete/parameter/arc_fists_all_action_timeline.json");
        JsonObject declaration=null;
        for(var item:JsonParser.parseString(Files.readString(path)).getAsJsonObject().getAsJsonArray("sequences")){
            var row=item.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C3D863"))declaration=row;
        }
        check(declaration!=null,"Missing actual air sequence");
        for(float camera:new float[]{0,1}){
            var host=new Host(camera);
            var timeline=new NativeThermiteSourceTimeline(declaration,1,host,Set.of(0x80C3D863));
            timeline.start(0);
            for(int frame=0;frame<57;frame++){
                timeline.advance(11220); // actual source tick rate / 60
                check(timeline.active(),"New air sequence ended before its ground predicate, camera="+camera);
                check(!host.events.contains("stop:3")&&!host.events.contains("stop:4"),"Live air pose was stopped");
            }
            check(host.events.indexOf("end:3")>=0&&host.events.indexOf("start:4")>host.events.indexOf("end:3"),"Finite body did not unblock held source body");
            check(host.events.stream().filter("start:4"::equals).count()==1,"Held body started more than once");
            host.airborne=0;
            for(int frame=0;frame<3;frame++)timeline.advance(11220);
            check(host.events.contains("stop:4"),"Actual ground predicate did not stop the held pose");
            timeline.stopAll();check(!timeline.active(),"Owner retirement left source nodes alive");
        }
        System.out.println("PASS: Fists air sequence "+checks+" checks; actual source graph, both optional predicates, finite-to-held handoff and landing; client=false visual_acceptance=false");
    }
}
