package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Static actor-owned air action choices, with an explicit MC presentation clock. */
public final class NativeGuardianAirAssets extends SimplePreparableReloadListener<Map<String,NativeGuardianAirAssets.Profile>> {
    public record Source(String clip,float end,boolean loop,float closure){}
    public record Profile(Map<String,Source> actions,float transition,float blendIn,float blendOut) {
        public Source action(String key){return actions.get(key);}
    }
    public static final NativeGuardianAirAssets INSTANCE=new NativeGuardianAirAssets();
    private static volatile Map<String,Profile> profiles=Map.of();
    public static Profile get(String context){return context==null?null:profiles.get(context);}
    public static Profile get(String context,String guardianClass) {
        if(context==null)return null;var classified=profiles.get(context+"_"+guardianClass);
        return classified==null?get(context):classified;
    }
    private static float number(JsonObject row,String key) {
        return row.get(key).getAsFloat();
    }
    @Override protected Map<String,Profile> prepare(ResourceManager manager,ProfilerFiller profiler) {
        var resource=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_airborne_profiles.json"));
        if(resource.isEmpty())return Map.of();
        try(var reader=resource.get().openAsReader()) {
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var scheduler=root.getAsJsonObject("scheduler");
            float transition=number(scheduler,"phase_transition_ticks"),in=number(scheduler,"action_blend_in_ticks"),out=number(scheduler,"action_blend_out_ticks");
            var result=new HashMap<String,Profile>();
            var profileRows=root.getAsJsonArray("profiles");
            profileRows.addAll(NativeWarlockSuperMotion.profiles(manager,"air"));
            for(var value:profileRows) {
                var row=value.getAsJsonObject();String context=row.get("context").getAsString();
                var actions=new HashMap<String,Source>();
                for(var entry:row.getAsJsonObject("actions").entrySet()) {
                    var source=entry.getValue().getAsJsonObject();String clip=source.get("clip").getAsString();float end=number(source,"source_end_ticks");int loop=source.get("source_loop_raw").getAsInt();
                    float closure=source.has("loop_closure_ticks")?number(source,"loop_closure_ticks"):0;
                    actions.put(entry.getKey(),new Source(clip,end,loop==1,closure));
                }
                var profile=new Profile(Map.copyOf(actions),transition,in,out);
                result.put(context,profile);
                if(row.has("aliases"))for(var alias:row.getAsJsonArray("aliases")) {
                    String name=alias.getAsString();
                    result.put(name,profile);
                }
            }
            return result;
        }catch(Exception e){throw new IllegalStateException("Could not load native airborne profiles",e);}
    }
    @Override protected void apply(Map<String,Profile> loaded,ResourceManager manager,ProfilerFiller profiler) {
        profiles=loaded;NativeGuardianAirPose.clear();
    }
    private NativeGuardianAirAssets(){}
}
