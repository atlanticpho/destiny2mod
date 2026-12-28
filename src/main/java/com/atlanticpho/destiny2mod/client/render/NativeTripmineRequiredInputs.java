package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.util.*;

/** Original initialized graph values and an absent input remain distinct.
 * Actual selected CPU/TFX readers retain their required-input admission. */
final class NativeTripmineRequiredInputs {
    static final int UNAVAILABLE_KEY=0x9EAFCBCF;
    private static boolean bodyRequiresImport;
    static Set<String> install(NativeSolarSourceAssets assets)throws IOException{
        var particles=new HashSet<String>();var contract=assets.parameter("tripmine_required_inputs");
        for(var value:contract.getAsJsonArray("particle_requirements")){
            var row=value.getAsJsonObject();String tag=row.get("particle").getAsString(),cpu=row.get("CPU").getAsString();
            var required=new TreeSet<>(assets.cpu(cpu).objectKeys());
            for(var stageValue:row.getAsJsonArray("selected_TFX_stages")){
                var stageRow=stageValue.getAsJsonObject();String mat=stageRow.get("material").getAsString(),stage=stageRow.get("stage").getAsString();
                var tfx=assets.stage(mat,stage).tfx();var needed=objectKeys(tfx);
                required.addAll(needed);
            }
            if(required.contains("9EAFCBCF"))particles.add(tag);
        }
        var body=contract.getAsJsonObject("Work5");var required=new TreeSet<String>();
        for(var value:body.getAsJsonArray("selected_stages")){
            var row=value.getAsJsonObject();var tfx=assets.stage(row.get("material").getAsString(),row.get("stage").getAsString()).tfx();var needed=objectKeys(tfx);
            required.addAll(needed);
        }
        bodyRequiresImport=required.contains("9EAFCBCF");
        return particles;
    }
    static boolean rejectMaterial(NativeTripmineGrenadePresentation.Phase phase){
        return bodyRequiresImport&&phase.recipientGraph==null;
    }
    static Set<String> objectKeys(JsonElement value){
        var out=new TreeSet<String>();
        collectKeys(value,out);
        return out;
    }
    private static void collectKeys(JsonElement value,Set<String> out){
        if(value==null||value.isJsonNull())return;
        if(value.isJsonArray()){for(var child:value.getAsJsonArray())collectKeys(child,out);return;}
        if(!value.isJsonObject())return;
        var row=value.getAsJsonObject();
        String op=row.has("op")?row.get("op").getAsString():"";
        if(op.equals("channel")||op.equals("input")&&row.has("kind")&&row.get("kind").getAsString().equals("object_channel")){
            if(!row.has("key")||row.get("key").isJsonNull())throw new IllegalArgumentException("Actual named source key missing");out.add(row.get("key").getAsString().toUpperCase(Locale.ROOT));
        }
        for(var e:row.entrySet())collectKeys(e.getValue(),out);
    }
    private NativeTripmineRequiredInputs(){}
}
