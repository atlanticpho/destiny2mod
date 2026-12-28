package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Executes the actual source scheduler on both exported startup subtrees.
 * This has no MC client, particle/GPU submission or visual-acceptance claim. */
public final class GoldenActivationSourceGraphCheck {
    public static void main(String[] args)throws Exception {
        var source=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        int total=0;
        for(var value:source.getAsJsonArray("sequences")){
            var sequence=value.getAsJsonObject();
            int tag=Integer.parseUnsignedInt(sequence.get("sequence").getAsString(),16);
            var expected=new LinkedHashSet<Integer>();
            for(var element:sequence.getAsJsonArray("works")){
                var row=element.getAsJsonObject();int parent=row.get("parent").getAsInt();
                if(parent>=3&&parent<=13&&(Set.of(4,23,33,39).contains(row.get("kind").getAsInt())||row.get("index").getAsInt()==28))expected.add(row.get("index").getAsInt());
            }
            var started=new LinkedHashSet<Integer>();var ended=new LinkedHashSet<Integer>();var stopped=new LinkedHashSet<Integer>();
            var sourceTimes=new LinkedHashMap<Integer,Double>();final double[] now={0};
            var host=new NativeThermiteSourceTimeline.Host(){
                @Override public float scalar(int key){throw new AssertionError("Unselected original group asked for a fabricated input "+Integer.toHexString(key));}
                @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
                @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
                    if(!Set.of(4,23,33,39).contains(work.kind()))throw new AssertionError("Foreign callback escaped subtree "+work.index());
                    if(!started.add(work.index()))throw new AssertionError("Replayed startup particle "+work.index());
                    sourceTimes.put(work.index(),now[0]);
                }
                @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){ended.add(work.index());}
                @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){stopped.add(work.index());}
                @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){}
                @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean visible){}
                @Override public void completed(){}
            };
            var timeline=new NativeThermiteSourceTimeline(sequence,1,host,Set.of(0x80C38C62,0x80C38C69));
            timeline.start(0);
            for(int frame=1;frame<=1800&&timeline.active();frame++){
                now[0]=frame/60.;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            }
            // Work0's real callback is owned by NativeSolarWork0 and never
            // appears in Host.start; its serial wait must still delay29..33.
            expected.remove(28);
            var retired=new LinkedHashSet<>(ended);retired.addAll(stopped);
            if(!started.equals(expected)||!retired.containsAll(expected)||timeline.active())throw new AssertionError("Original startup did not naturally complete "+Integer.toHexString(tag)+" started="+started+" expected="+expected+" ended="+ended+" stopped="+stopped+" active="+timeline.active());
            if(sourceTimes.get(29)<.15||sourceTimes.get(29)>1.)throw new AssertionError("Original wait28 was skipped");
            total+=started.size();
            System.out.println(Integer.toHexString(tag)+" original_startup_works="+started.size()+" wait29_start="+sourceTimes.get(29)+" completed_seconds="+now[0]+" original_parent_stops="+stopped.size());
        }
        if(total!=72)throw new AssertionError("Changed two-variant source Work inventory "+total);
        System.out.println("PASS_original_scheduler_only_no_client_no_visual_acceptance");
    }
}
