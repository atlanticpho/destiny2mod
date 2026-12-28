package com.atlanticpho.destiny2mod.gametest;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Independent terminal evidence survives a later Main receipt failure.
 * The shared recorder preserves nonfinite values with pointer/type/raw-bit
 * witnesses; no observed array, numeric input, or production state is changed. */
public final class ArcNativeStandaloneReceipt {
    private static final Set<String> WRITTEN=new HashSet<>();
    public static synchronized void save(String key,Map<String,Object> receipt){
        if(WRITTEN.contains(key))return;
        if(!key.matches("[a-z0-9-]+"))throw new IllegalArgumentException("Bounded receipt key required");
        try{
            var mc=Minecraft.getInstance();var output=Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence",
                System.getProperty("destiny2mod.guardianFeedbackOutput",mc.gameDirectory.toPath().resolve("arc-integration-evidence").toString())));
            Files.createDirectories(output);var out=new LinkedHashMap<String,Object>();
            out.put("schema",1);out.put("segment",key);out.put("independent_terminal_receipt",true);
            out.put("frozen_candidate_sha256",System.getProperty("destiny2mod.guardianFeedbackCandidate",""));
            out.put("frozen_plan_sha256",System.getProperty("destiny2mod.guardianFeedbackPlanSha256",""));
            out.put("written_utc",java.time.Instant.now().toString());out.put("actual_segment_receipt",receipt);
            out.put("visual_acceptance",false);out.put("audible_acceptance",false);
            var target=output.resolve(key+"-terminal.json");var temporary=output.resolve(key+"-terminal.pending.json");
            Files.writeString(temporary,ArcIntegrationClientSmoke.recordedJson(out),StandardOpenOption.CREATE_NEW);
            try{Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException unsupported){Files.move(temporary,target);}
            WRITTEN.add(key);
        }catch(Exception error){throw new IllegalStateException("Independent terminal receipt was not persisted: "+key,error);}
    }
    private ArcNativeStandaloneReceipt(){}
}
