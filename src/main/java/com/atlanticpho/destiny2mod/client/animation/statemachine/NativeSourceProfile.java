package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Generated resource contract; no weapon hashes or clip IDs in the player. */
public final class NativeSourceProfile {
    final NativeActionSelector selectors;
    final Map<Integer, String> context;
    final Map<String, Map<Integer, String>> actionContexts = new HashMap<>();
    final Map<String, String> overrides = new HashMap<>();
    final Map<String, String> adsFireClips = new HashMap<>();
    final Map<String, String> adsReloadClips = new HashMap<>();
    final boolean sourceAdsFirePhase;
    final JsonObject progressive;
    final JsonObject chargeControls;
    final NativeThermalCompletePoses.Definition thermalComplete;
    final Map<String,List<String>> aimChargePoses=new HashMap<>();
    final com.atlanticpho.destiny2mod.combat.SegmentedReload segmentedReload;
    final Map<String, String> reloadActions = new HashMap<>();
    final Map<String, String> heatActions = new HashMap<>();
    final float transitionSeconds, sprintCycleDistance;

    public NativeSourceProfile(Reader reader){this(JsonParser.parseReader(reader).getAsJsonObject());}
    NativeSourceProfile(JsonObject data){this(data,true);}
    NativeSourceProfile(JsonObject data,boolean retainProgressiveSource){this(data,retainProgressiveSource,true);}
    NativeSourceProfile(JsonObject data,boolean retainProgressiveSource,boolean retainChargeSource) {
        this(data,retainProgressiveSource,retainChargeSource,prepareThermal(data,NativeSourceProfile::readPinnedThermalPayload));
    }
    NativeSourceProfile(JsonObject data,boolean retainProgressiveSource,boolean retainChargeSource,NativeThermalCompletePoses.Definition thermalComplete) {
        selectors = new NativeActionSelector(data.getAsJsonObject("selectors"));
        var fixedContext=new HashMap<Integer,String>();
        data.getAsJsonObject("context").entrySet().forEach(e -> fixedContext.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
        context=fixedContext;
        if (data.has("action_contexts")) data.getAsJsonObject("action_contexts").entrySet().forEach(e -> {
            Map<Integer, String> values = new HashMap<>();
            e.getValue().getAsJsonObject().entrySet().forEach(v -> values.put(Integer.valueOf(v.getKey()), v.getValue().getAsString()));
            values.putAll(context);
            actionContexts.put(e.getKey(), values);
        });
        data.getAsJsonObject("motion_overrides").entrySet().forEach(e -> overrides.put(e.getKey(), e.getValue().getAsString()));
        sourceAdsFirePhase = data.has("source_ads_fire_dispatch")
            && data.getAsJsonObject("source_ads_fire_dispatch").get("time_policy").getAsString().equals("normalized_source_action_phase");
        // Review/staging bundles are deliberately inert. The exporter may
        // enable this only after the actual activity composition is verified.
        JsonObject progressiveSource=activeProgressive(data);
        progressive=progressiveSource!=null&&retainProgressiveSource?progressiveSource:null;
        JsonObject chargeSource=activeCharge(data);
        chargeControls=chargeSource!=null&&retainChargeSource?chargeSource:null;
        this.thermalComplete=thermalComplete;
        if(data.has("current_aim_charge")){
            var bundle=data.getAsJsonObject("current_aim_charge");
            for(var e:bundle.getAsJsonObject("clips").entrySet()){
                var clips=e.getValue().getAsJsonArray();
                var poses=new java.util.ArrayList<String>(clips.size());
                for(var pose:clips)poses.add(pose.getAsString());
                if(!poses.isEmpty())aimChargePoses.put(e.getKey(),poses);
            }
        }
        if (data.has("mc_ads_fire_clips")) data.getAsJsonObject("mc_ads_fire_clips").entrySet().forEach(e -> {
            String target=e.getValue().getAsString();
            adsFireClips.put(e.getKey(),target);
        });
        if(data.has("mc_ads_reload_clips"))data.getAsJsonObject("mc_ads_reload_clips").entrySet().forEach(e->{
            String target=e.getValue().getAsString();
            adsReloadClips.put(e.getKey(),target);
        });
        transitionSeconds = data.get("mc_transition_seconds").getAsFloat();
        sprintCycleDistance = data.get("mc_sprint_cycle_distance").getAsFloat();
        if (data.has("heat_vent")) {
            var heat=data.getAsJsonObject("heat_vent");
            heat.getAsJsonObject("actions").entrySet().forEach(e->heatActions.put(e.getKey(),e.getValue().getAsString()));
            segmentedReload=null;
        } else if (data.has("segmented_reload")) {
            var json = data.getAsJsonObject("segmented_reload");
            segmentedReload = new com.google.gson.Gson().fromJson(json, com.atlanticpho.destiny2mod.combat.SegmentedReload.class);
            json.getAsJsonObject("actions").entrySet().forEach(e -> reloadActions.put(e.getKey(), e.getValue().getAsString()));
        } else { segmentedReload = null; }
    }

    Map<Integer, String> inputs(String action) {
        return actionContexts.getOrDefault(action,context);
    }

    static JsonObject activeProgressive(JsonObject data){
        var source=data.has("source_progressive")?data.getAsJsonObject("source_progressive"):null;
        return source!=null&&source.has("runtime_enabled")&&source.get("runtime_enabled").getAsBoolean()?source:null;
    }
    public static JsonObject activeCharge(JsonObject data){
        var source=data.has("source_charge_controls")?data.getAsJsonObject("source_charge_controls"):null;
        return source!=null&&source.get("runtime_enabled").getAsBoolean()?source:null;
    }
    /** Explicit pinned reader retained for offline profile tools. Runtime uses
     * the published NativeProgressiveDefinitions resource generation. */
    static NativeSourceProfile load(String id){return new NativeSourceProfile(readPinned(id));}
    static NativeThermalCompletePoses.Definition prepareThermal(JsonObject data,java.util.function.Function<String,byte[]> payloads){
        return data.has("current_thermal_complete")?new NativeThermalCompletePoses.Definition(data.getAsJsonObject("current_thermal_complete"),payloads):null;
    }
    /** Explicit offline profile construction uses the same eager decoder. */
    static byte[] readPinnedThermalPayload(String location){
        String[] parts=location.split(":",2);
        try(var stream=NativeSourceProfile.class.getResourceAsStream("/assets/"+parts[0]+"/"+parts[1])){
            if(stream==null)throw new IllegalArgumentException("Missing thermal pose payload "+location);
            return stream.readAllBytes();
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
    }
    private static String pinnedPath(String id){
        if(id==null||!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||id.contains(".."))
            throw new IllegalArgumentException("Invalid native profile resource: "+id);
        String[] parts=id.split(":",2);return "/assets/"+parts[0]+"/native/"+parts[1]+"_runtime.json";
    }
    static boolean installed(String id){return NativeSourceProfile.class.getResource(pinnedPath(id))!=null;}
    /** The NeoForge union URL handler materializes the entire file. Open
     * the same class-selected path through its streaming NIO provider. */
    static java.io.InputStream openBundled(String path){
        var location=NativeSourceProfile.class.getResource(path);
        if(location==null)return null;
        try{
            if("union".equals(location.getProtocol()))
                return java.nio.file.Files.newInputStream(java.nio.file.Path.of(location.toURI()));
            return location.openStream();
        }catch(java.net.URISyntaxException|java.io.IOException e){
            throw new IllegalStateException("Cannot open bundled action "+path,e);
        }
    }
    static java.io.InputStream openPinned(String id){
        var stream=openBundled(pinnedPath(id));
        if(stream==null)throw new IllegalArgumentException("Missing native profile: "+id);
        return stream;
    }
    static JsonObject readPinned(String id){
        try(var reader=new InputStreamReader(openPinned(id),StandardCharsets.UTF_8)){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
}
