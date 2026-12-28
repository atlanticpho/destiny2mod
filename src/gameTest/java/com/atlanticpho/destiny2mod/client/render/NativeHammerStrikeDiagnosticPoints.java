package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Bounded observations of actual paid-cast processing, never playback clocks. */
final class NativeHammerStrikeDiagnosticPoints {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerStrikeFullHarness");
    private static final Map<Long,List<JsonObject>> POINTS=new LinkedHashMap<>();
    private static final Map<Long,Long> START=new LinkedHashMap<>();
    static void once(long cast,long accepted,String event,double source,String detail){
        if(!ENABLED||cast<=0)return;
        var points=POINTS.computeIfAbsent(cast,k->new ArrayList<>());
        if(points.size()>=96||points.stream().anyMatch(r->r.get("point").getAsString().equals(event)))return;
        long now=System.nanoTime();long first=START.computeIfAbsent(cast,k->now);var mc=Minecraft.getInstance();
        var row=new JsonObject();row.addProperty("point",event);row.addProperty("cast",cast);row.addProperty("accepted_server_tick",accepted);
        row.addProperty("actual_client_game_tick",mc.level==null?-1:mc.level.getGameTime());row.addProperty("actual_render_frame",GuardianPoseSockets.frame());
        row.addProperty("actual_action_age_ticks",mc.level==null?-1:mc.level.getGameTime()-accepted);row.addProperty("wall_ms_since_first_point",(now-first)/1_000_000.);
        if(Double.isFinite(source)){row.addProperty("source_time_seconds",source);row.addProperty("source_age_seconds",source-accepted/20.);}
        row.addProperty("detail",detail);points.add(row);
        while(POINTS.size()>24){long old=POINTS.keySet().iterator().next();POINTS.remove(old);START.remove(old);}
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[HammerStrikeTiming] {}",row);
    }
    static void once(NativeHammerStrikePresentation.Cast cast,String event,String detail){once(cast.id.cast(),cast.accepted.serverTick(),event,cast.simulationTime,detail);}
    static JsonArray snapshot(long cast){var out=new JsonArray();for(var row:POINTS.getOrDefault(cast,List.of()))out.add(row.deepCopy());return out;}
    private NativeHammerStrikeDiagnosticPoints(){}
}
