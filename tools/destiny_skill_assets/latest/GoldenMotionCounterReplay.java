package com.atlanticpho.destiny2mod.gametest.feedback;

import com.google.gson.*;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Replays the actual fixture's pure counter against an existing receipt.
 * Never changes its original failures or invents missing draw witnesses. */
public final class GoldenMotionCounterReplay {
    private static Method counter;
    private static JsonArray replay(int owner,long inventory,long parent,JsonArray server,JsonArray frames,JsonArray draws)throws Exception {
        return (JsonArray)counter.invoke(null,owner,inventory,parent,server,frames,draws);
    }
    public static void main(String[] args)throws Exception {
        counter=GuardianMotionFeedbackSegment.class.getDeclaredMethod("hunterGoldenMotionJoins",int.class,long.class,long.class,JsonArray.class,JsonArray.class,JsonArray.class);counter.setAccessible(true);
        var path=Path.of(args[0]);byte[] bytes=Files.readAllBytes(path);var receipt=JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        var result=new JsonObject();result.addProperty("original_receipt",path.toString());result.addProperty("original_receipt_sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
        result.addProperty("MC_run",false);result.addProperty("original_receipt_modified",false);result.addProperty("original_all_logic_passed",receipt.get("all_logic_passed").getAsBoolean());result.addProperty("FP_visual_acceptance",false);
        result.addProperty("boundary","Counter method invoked directly from the compiled fixture. Existing R37 phase-deduplicated held samples cannot recreate its discarded row36 same-frame witnesses. Zero movement joins stay a coverage gap; no nearby draw or new live history is supplied.");
        var cases=new JsonArray();int negatives=0;
        for(var value:receipt.getAsJsonArray("cases")){
            var c=value.getAsJsonObject();if(!c.has("hunter_solar"))continue;var h=c.getAsJsonObject("hunter_solar");
            var server=c.getAsJsonArray("actual_server_snapshots");var frames=c.getAsJsonArray("actual_rendered_frames");var draws=h.getAsJsonArray("actual_source_draws");
            int owner=draws.get(0).getAsJsonObject().get("owner").getAsInt();long parent=draws.get(0).getAsJsonObject().get("castId").getAsLong(),inventory=h.get("inventory_hash").getAsLong();
            var joins=replay(owner,inventory,parent,server,frames,draws);int crouch=0,moving=0;
            for(var entry:joins){if(entry.getAsJsonObject().get("crouch_source").getAsBoolean())crouch++;else moving++;}
            if(crouch!=1||moving!=0)throw new AssertionError("Existing R37 strict same-frame coverage changed "+c.get("id")+" "+crouch+"/"+moving);
            if(!replay(owner,inventory,parent+1,server,frames,draws).isEmpty())throw new AssertionError("Wrong paid parent admitted");negatives++;
            if(!replay(owner,inventory,parent,server,frames,new JsonArray()).isEmpty())throw new AssertionError("Missing held source witness admitted");negatives++;
            var shifted=draws.deepCopy();for(var d:shifted)d.getAsJsonObject().addProperty("frame",d.getAsJsonObject().get("frame").getAsLong()+10000);
            if(!replay(owner,inventory,parent,server,frames,shifted).isEmpty())throw new AssertionError("Nearby/unmatched held frame admitted");negatives++;
            var wrongClip=draws.deepCopy();for(var d:wrongClip)d.getAsJsonObject().addProperty("sourceClip","00000000");
            if(!replay(owner,inventory,parent,server,frames,wrongClip).isEmpty())throw new AssertionError("Wrong source clip admitted");negatives++;
            var join=joins.get(0).getAsJsonObject();long before=join.get("previous_server_tick").getAsLong(),after=join.get("next_server_tick").getAsLong();
            var pair=new JsonArray();for(var s:server){long t=s.getAsJsonObject().get("tick").getAsLong();if(t==before||t==after)pair.add(s.deepCopy());}
            pair.get(1).getAsJsonObject().addProperty("tick",join.get("accepted_start").getAsLong()+join.get("accepted_duration").getAsLong());
            if(!replay(owner,inventory,parent,pair,frames,draws).isEmpty())throw new AssertionError("Position interval crossing shot end admitted");negatives++;
            var row=new JsonObject();row.add("id",c.get("id"));row.add("original_failures",c.get("failures").deepCopy());row.add("original_logic_passed",c.get("logic_passed"));row.addProperty("replayed_strict_crouch_joins",crouch);row.addProperty("replayed_strict_moving_joins",moving);row.add("actual_interval_joins",joins);cases.add(row);
            System.out.println(c.get("id").getAsString()+" actual_counter_replay crouch="+crouch+" moving="+moving+" original_false_preserved=true");
        }
        if(cases.size()!=2)throw new AssertionError("Expected both existing R37 Golden cases");
        result.add("cases",cases);result.addProperty("negative_cases_passed",negatives);result.addProperty("finite_counter_check_passed",true);
        if(!Arrays.equals(bytes,Files.readAllBytes(path)))throw new AssertionError("Original receipt changed during replay");
        if(args.length>1)Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result)+"\n");
        System.out.println("PASS_actual_counter_replay_and_10_negative_cases MC_run=false original_receipt_modified=false");
    }
}
