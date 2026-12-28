package com.atlanticpho.destiny2mod.ability;

import java.util.*;

/** Each element's own item selects the same original basic barricade family.
 * Preserve the real inventory hash; element does not recolor this source.
 * Successful MC basic placement selects its declared basic world branch.
 * Original world-variant predicates and independent FP remain unresolved. */
public final class NativeTitanBarricadeSources {
    public record Source(long inventoryHash,GuardianElement element,boolean rally,int worldWrapper,int sequence,String model){}
    record Sources(Map<Long,Source> items,Map<GuardianElement,Source> rally,Map<GuardianElement,Source> tower){}
    static Sources loadDefinitions(GuardianAdditionalComponents.Inputs inputs){
        try{
            var root=inputs.json("/data/destiny2mod/guardian_native_barricade_sources.json");
            var items=root.getAsJsonArray("items");
            var result=HashMap.<Long,Source>newHashMap(items.size());
            var rallySources=new EnumMap<GuardianElement,Source>(GuardianElement.class);
            var towerSources=new EnumMap<GuardianElement,Source>(GuardianElement.class);
            for(var value:items){
                var row=value.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();boolean rally=row.get("rally").getAsBoolean();
                var element=GuardianElement.byId(row.get("element").getAsString()).orElseThrow();
                var source=new Source(hash,element,rally,(int)Long.parseLong(row.get("world_wrapper").getAsString(),16),
                    (int)Long.parseLong(row.get("sequence").getAsString(),16),row.get("model").getAsString());
                result.put(hash,source);
                (rally?rallySources:towerSources).put(element,source);
            }
            return new Sources(result,rallySources,towerSources);
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot read owned Titan barricade sources",error);}
    }
    public static Source of(long inventory){return GuardianSkillDefinitions.additionalComponents().barricades().items().get(inventory);}
    public static Source of(GuardianElement element,boolean rally){var sources=GuardianSkillDefinitions.additionalComponents().barricades();return (rally?sources.rally():sources.tower()).get(element);}
    public static Source require(long inventory){return Objects.requireNonNull(of(inventory),"Unbound Titan barricade source item");}
    public static boolean supports(long inventory){return of(inventory)!=null;}
    public static boolean matches(long inventory,boolean rally){var source=of(inventory);return source!=null&&source.rally()==rally;}
    /** Geometry cache keys identify the two shared physical models, not the
     * actual event's inventory identity. Network/sourceHash are never aliased. */
    public static long geometryKey(long inventory){return require(inventory).rally()?2495523341L:2495523340L;}
    private NativeTitanBarricadeSources(){}
}
