package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Bounded opt-in observation only; callbacks keep their original behavior. */
final class NativeSolarWarlockMeleeSourceProbe {
    private static final ArrayDeque<Map<String,Object>> PENDING=new ArrayDeque<>();
    private static int dropped;
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.solarMeleeFullHarness")&&Boolean.getBoolean("destiny2mod.solarMeleeSourceProbe");}
    static void event(NativeSolarWarlockMeleePresentation.Phase p,String event,int work,Float elapsed){
        if(!enabled())return;if(PENDING.size()>=1024){dropped++;return;}
        var mc=Minecraft.getInstance();var row=new LinkedHashMap<String,Object>();row.put("event",event);row.put("monotonic_nanos",System.nanoTime());
        row.put("cast",p.cast.id.toString());row.put("client_world_tick",mc.level.getGameTime());row.put("client_partial_tick",mc.getTimer().getGameTimeDeltaPartialTick(false));
        row.put("accepted_server_tick",p.cast.accepted.serverTick());row.put("pose_frame",GuardianPoseSockets.frame());row.put("sequence",String.format("%08X",p.sequence));
        row.put("work",work);row.put("source_simulation_seconds",p.cast.simulationTime);row.put("source_phase_age_seconds",p.cast.simulationTime-p.born);row.put("original_callback_elapsed_seconds",elapsed);
        PENDING.add(row);
    }
    static void flush(Path output){
        if(!enabled()||PENDING.isEmpty()&&dropped==0)return;
        // Called by the diagnostic only after the real final frame. JSON/I/O
        // never runs inside the short source Work or pose-admission callback.
        var json=new GsonBuilder().serializeNulls().create();var text=new StringBuilder();
        while(!PENDING.isEmpty())text.append(json.toJson(PENDING.removeFirst())).append('\n');
        if(dropped!=0){text.append(json.toJson(Map.of("event","diagnostic_queue_dropped","count",dropped))).append('\n');dropped=0;}
        try{Files.createDirectories(output);Files.writeString(output.resolve("source_points.jsonl"),text,StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
    }
    private NativeSolarWarlockMeleeSourceProbe(){}
}
