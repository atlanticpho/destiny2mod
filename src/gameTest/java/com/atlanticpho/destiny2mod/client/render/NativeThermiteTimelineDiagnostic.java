package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Development timing diagnostic. No GL, emitter, MC client or visual pass. */
public final class NativeThermiteTimelineDiagnostic {
    public static void main(String[] args) throws Exception {
        var data=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        if(data.get("format").getAsInt()!=2||data.get("item").getAsLong()!=3969294337L||data.has("invalid"))
            throw new IllegalArgumentException("Corrected actual Thermite timing source required");
        JsonObject field=null;
        for(var row:data.getAsJsonArray("sequences"))if(row.getAsJsonObject().get("sequence").getAsString().equals("80C394D3"))field=row.getAsJsonObject();
        if(field==null)throw new IllegalArgumentException("Actual direct impact sequence is absent");
        for(int hz:new int[]{20,60})for(int relationship:new int[]{1,0})run(field,relationship,hz);
    }
    private static void run(JsonObject field,int relationship,int hz) {
        final int[] tick={0};final boolean[] completed={false};
        Map<Integer,Integer> births=new LinkedHashMap<>();Map<Integer,List<Integer>> particleTicks=new LinkedHashMap<>();List<Integer> childTicks=new ArrayList<>();
        var host=new NativeThermiteSourceTimeline.Host() {
            @Override public float scalar(int key) {
                if(key!=0xE729F6E8)throw new IllegalArgumentException("Unprovided actual predicate key "+Integer.toHexString(key));
                return relationship;
            }
            @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
            @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed) {
                if(work.kind()==4){births.merge(work.index(),1,Integer::sum);particleTicks.computeIfAbsent(work.index(),k->new ArrayList<>()).add(tick[0]);}
                if(work.kind()==16)childTicks.add(tick[0]);
                //The MC facade owns combat, with no native Work29 query queues.
                //Existing Work29's real empty-queue branch completes its clock.
                if(work.kind()==29)clock.remainingTicks=0;
            }
            //These callbacks represent the explicitly stated MC boundary of
            //this timing diagnostic. No native combat/audio/child is executed.
            @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){}
            @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){}
            @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float delta){}
            @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){}
            @Override public void completed(){completed[0]=true;}
        };
        var timeline=new NativeThermiteSourceTimeline(field,123,host);timeline.start(0);
        boolean activeAt80=false;
        for(tick[0]=1;tick[0]<=20*hz&&timeline.active();tick[0]++) {
            timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1.0f/hz));
            if(tick[0]==4*hz)activeAt80=timeline.active();
        }
        boolean externallyControlled=timeline.active(),naturallyCompleted=completed[0];
        //Source flags10 leave native combat Works indefinite. The MC host must
        //retire those at its authoritative field deadline, rather than infer a
        //finite duration from the zero authored duration field.
        timeline.stop();
        if(timeline.active())throw new IllegalStateException("Actual source root stop retained live timing entries");
        if(relationship==1&&(births.containsKey(4)||births.containsKey(24)))throw new IllegalStateException("Own-view range predicate incorrectly admitted hostile-only work");
        if(relationship==0&&(!births.containsKey(4)||!births.containsKey(24)))throw new IllegalStateException("Hostile-view source range predicate was never reached");
        var result=new JsonObject();result.addProperty("development_timing_diagnostic",true);result.addProperty("visual_acceptance_passed",false);
        result.addProperty("relationship",relationship);result.addProperty("completed_tick",tick[0]-1);
        result.addProperty("MC_presentation_steps_per_second",hz);result.addProperty("completed_seconds",(tick[0]-1.0)/hz);
        result.addProperty("natural_root_completed",naturallyCompleted);result.addProperty("externally_controlled_work_remaining",externallyControlled);
        result.addProperty("still_active_at_MC_field_tick80",activeAt80);result.addProperty("MC_callback_policy","authored duration; empty native combat queues complete Work29; audio/child presentation observed only");
        result.addProperty("particle_work_starts",births.toString());result.addProperty("particle_work_start_ticks",particleTicks.toString());result.addProperty("child_creation_ticks",childTicks.toString());
        System.out.println(result);
    }
    private NativeThermiteTimelineDiagnostic(){}
}
