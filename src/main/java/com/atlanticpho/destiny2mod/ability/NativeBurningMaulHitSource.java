package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonObject;
import java.util.List;

/** Selected Maul source hit records only. This does not claim the target query
 * is the entire spin attack or supply missing native actor damage context. */
public final class NativeBurningMaulHitSource {
    public record Hit(int action,long request,int sourceActionOffset,int sourceQueryOffset,
                      float delay,float offsetX,float offsetY,float offsetZ,
                      float extentX,float extentY,float length,String damageOverride,
                      String contactFeedback) {
        public boolean hasTargetQuery(){return length>0.0010000000474974513f;}
        public boolean hasOwnDamageOverride(){return !damageOverride.equals("FFFFFFFF");}
    }
    public static List<Hit> hits(){return GuardianSkillDefinitions.additionalComponents().maul().get(NativeBurningMaulAttackSource.INVENTORY_HASH).hits();}
    public static Hit hit(int actualAction){
        var hits=hits();
        for(int index=0;index<hits.size();index++){
            var hit=hits.get(index);
            if(hit.action()==actualAction)return hit;
        }
        throw new IllegalArgumentException("Not a selected Maul hit action: "+actualAction);
    }
    static List<Hit> loadDefinitions(GuardianAdditionalComponents.Inputs inputs){
        try{
            JsonObject root=inputs.json("/data/destiny2mod/native_burning_maul_hits.json");
            var entries=root.getAsJsonArray("entries");
            Hit[] hits=new Hit[entries.size()];
            for(int i=0;i<hits.length;i++){
                var row=entries.get(i).getAsJsonObject();
                var offset=row.getAsJsonArray("query_local_offset");
                hits[i]=new Hit(row.get("action").getAsInt(),Long.parseUnsignedLong(row.get("request").getAsString(),16),
                    row.get("source_20E3_offset").getAsInt(),row.get("source_38E9_offset").getAsInt(),
                    row.get("trigger_delay_seconds").getAsFloat(),offset.get(0).getAsFloat(),
                    offset.get(1).getAsFloat(),offset.get(2).getAsFloat(),row.get("query_extent_x").getAsFloat(),
                    row.get("query_extent_y").getAsFloat(),row.get("query_length").getAsFloat(),
                    row.get("damage_component_override").getAsString(),row.get("contact_feedback_resource").getAsString());
            }
            return List.of(hits);
        }catch(Exception error){throw new IllegalStateException("Cannot read actual Maul hit source",error);}
    }
    private NativeBurningMaulHitSource(){}
}
