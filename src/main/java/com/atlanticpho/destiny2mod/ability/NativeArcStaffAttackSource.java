package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

/** Arc Staff's own36F2 requests. Input/contact and damage remain explicit MC
 * bridges; all body keys, followup intervals and zero/nonzero tests are source. */
public final class NativeArcStaffAttackSource {
    public static final long INVENTORY_HASH=3769507633L;
    public static final String CONTRACT_SHA256="75b80c0dcff4c1c97c31f425d358cd2f45aaf3a466de59d70838ff12140280e7";
    public record Window(int flags,int contactMode,float acceptStart,float transition,float acceptEnd,int nextNode) {
        public boolean contact(boolean support){return contactMode==0||contactMode==1&&support||contactMode==2&&!support;}
    }
    public record Route(int node,int action,String request,String clip,String sourceClip,int bank,
                        float sourceEnd,int duration,int hostLifetime,boolean heavy,List<Window> windows) {}
    public record Followup(Route next,int transitionTick,Window source) {}
    record Definition(long inventoryHash,String sourceComponent,Int2ObjectMap<Route> nodes,Int2ObjectMap<Route> actions) {}
    private static Definition source(){return GuardianSkillDefinitions.staffAttacks(INVENTORY_HASH);}
    public static boolean action(int action){return action==29||action==30||action==45||action==46||action>=190&&action<=192;}
    public static Route byAction(int action){return source().actions().get(action);}
    /** Only actual authoritative host support contact bridges CDC840 zero/nonzero. */
    public static Route start(boolean support,boolean heavy){return source().nodes().get(support?(heavy?19280:10832):(heavy?8944:5696));}
    public static Followup followup(Route current,boolean heavy,boolean support,int elapsedTicks){
        if(current==null)return null;
        int mask=heavy?1:2;double seconds=elapsedTicks/20.0;
        for(var w:current.windows())if((w.flags()&mask)!=0&&w.contact(support)
                &&seconds>=w.acceptStart()&&seconds<=w.acceptEnd())
            return new Followup(source().nodes().get(w.nextNode()),Math.max(elapsedTicks,(int)Math.ceil(w.transition()*20)),w);
        return null;
    }
    static void loadDefinitions(it.unimi.dsi.fastutil.longs.Long2ObjectMap<GuardianSkillDefinitions.Components> components){
        try(var stream=NativeArcStaffAttackSource.class.getResourceAsStream("/data/destiny2mod/native_arc_staff_attacks.json")){
            if(stream==null)throw new IllegalStateException("Missing source Arc Staff attacks");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            var result=new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<Route>();
            var actions=new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<Route>();
            for(var value:root.getAsJsonArray("nodes")){
                var row=value.getAsJsonObject();var windows=new ArrayList<Window>(row.getAsJsonArray("windows").size());
                for(var v:row.getAsJsonArray("windows")){
                    var w=v.getAsJsonObject();windows.add(new Window(w.get("flags").getAsInt(),w.get("contact_mode").getAsInt(),
                        w.get("accept_start_seconds").getAsFloat(),w.get("transition_seconds").getAsFloat(),w.get("accept_end_seconds").getAsFloat(),w.get("next_node").getAsInt()));
                }
                int node=row.get("node").getAsInt();
                var route=new Route(node,row.get("action").getAsInt(),row.get("request").getAsString(),row.get("clip").getAsString(),
                    row.get("source_clip").getAsString(),row.get("bank").getAsInt(),row.get("source_end_ticks").getAsFloat(),
                    row.get("duration_ticks").getAsInt(),row.get("MC_gameplay_lifetime_ticks").getAsInt(),row.get("MC_secondary_damage").getAsBoolean(),List.copyOf(windows));
                result.put(node,route);
                // Several nodes share one host action. Preserve source-order first match.
                actions.putIfAbsent(route.action(),route);
            }
            long inventory=root.get("inventory_hash").getAsLong();
            var definition=new Definition(inventory,root.get("source_component").getAsString(),result,actions);
            components.put(inventory,new GuardianSkillDefinitions.Components(null,null,null,definition));
        }catch(Exception error){throw new IllegalStateException("Cannot bind actual Arc Staff source attacks",error);}
    }
    private NativeArcStaffAttackSource(){}
}
