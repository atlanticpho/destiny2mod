import com.atlanticpho.destiny2mod.gametest.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Read the actual compiled case registries without creating a client/world. */
public final class FeedbackCaseCatalogCheck {
    public static void main(String[] args)throws Exception {
        var catalogs=new LinkedHashMap<String,List<String>>();
        catalogs.put("base",GuardianFeedbackBatchFixture.CASES.stream().map(GuardianFeedbackBatchFixture.Case::id).toList());
        catalogs.put("motion",GuardianMotionFeedbackFixture.CASES.stream().map(GuardianMotionFeedbackFixture.Spec::id).toList());
        catalogs.put("thermal",GuardianThermalHudFeedbackFixture.CASES.stream().map(GuardianThermalHudFeedbackFixture.Spec::id).toList());
        catalogs.put("projectile",GuardianProjectileFeedbackFixture.CASES.stream().map(GuardianProjectileFeedbackFixture.Spec::id).toList());
        var plan=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var requested=plan.getAsJsonObject("selected");
        if(!requested.keySet().equals(catalogs.keySet()))throw new IllegalStateException("Plan segment inventory differs");
        int total=0;
        for(var entry:catalogs.entrySet()){
            var unique=new HashSet<String>();
            for(var value:requested.getAsJsonArray(entry.getKey())){
                String id=value.getAsString();
                if(!entry.getValue().contains(id)||!unique.add(id))throw new IllegalStateException("Unknown/duplicate selected case: "+entry.getKey()+"/"+id);
                total++;
            }
        }
        if(total!=plan.get("selected_current_cases").getAsInt())throw new IllegalStateException("Explicit combined case total differs");
        System.out.println("FEEDBACK_CASE_CATALOG_PASS selected="+total+" actual_compiled_registries=4 client=false world=false");
    }
}
