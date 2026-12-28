package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.SegmentedReload;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

/** Static bank sidecars belong to a resource generation. Actual voices retain
 * their own random histories, interpolators, DSP kernels and playback clocks. */
public final class NativeWeaponAudioResources extends SimplePreparableReloadListener<NativeWeaponAudioResources.Prepared> {
    public static final NativeWeaponAudioResources INSTANCE=new NativeWeaponAudioResources();
    record Definition(JsonObject source,NativeChargeAudio.Profile charge,SegmentedReload segmented,
                      NativeWeaponSequenceAudio.Definition sequence,Map<String,List<NativeSoundGrainSelector.Definition>> sustainedGrains,Events events) {}
    record Cue(double time,ResourceLocation effect){}
    record View(List<ResourceLocation> local,List<ResourceLocation> remote){
        List<ResourceLocation> forListener(boolean own){return own?local:remote;}
    }
    record Events(View shot,View aimed,View alternate,View inside,View outside,Map<String,List<Cue>> reload){}
    private static List<ResourceLocation> sounds(JsonObject root,String name){
        if(root==null||!root.has(name))return List.of();
        var sounds=new ArrayList<ResourceLocation>();
        for(var audio:root.getAsJsonArray(name))sounds.add(ResourceLocation.parse(audio.getAsString()));
        return List.copyOf(sounds);
    }
    private static View view(JsonObject root){return new View(sounds(root,"local"),sounds(root,"remote"));}
    private static List<Cue> cues(com.google.gson.JsonArray items){
        var result=new ArrayList<Cue>();
        for(var item:items){
            var cue=item.getAsJsonObject();
            result.add(new Cue(cue.get("time").getAsDouble(),ResourceLocation.parse(cue.get("effect").getAsString())));
        }
        return List.copyOf(result);
    }
    private static Events prepareEvents(JsonObject root){
        var stages=new HashMap<String,List<Cue>>();
        if(root.has("remote_reload"))stages.put("remote_reload",cues(root.getAsJsonArray("remote_reload")));
        if(root.has("remote_reload_stages"))for(var entry:root.getAsJsonObject("remote_reload_stages").entrySet())
            stages.put(entry.getKey(),cues(entry.getValue().getAsJsonArray()));
        if(root.has("remote_vent_stages"))for(var entry:root.getAsJsonObject("remote_vent_stages").entrySet())
            stages.put(entry.getKey(),cues(entry.getValue().getAsJsonArray()));
        var env=root.getAsJsonObject("environment");
        return new Events(new View(sounds(root,"local_shot"),sounds(root,"remote_shot")),
                view(root.getAsJsonObject("aimed_shot")),view(root.getAsJsonObject("alternate_shot")),
                view(env==null?null:env.getAsJsonObject("inside")),view(env==null?null:env.getAsJsonObject("outside")),Map.copyOf(stages));
    }
    record ExoticVoice(ResourceLocation event,boolean loop) {}
    record ExoticView(List<ExoticVoice> entry,List<ExoticVoice> exit) {}
    record ExoticRole(Map<String,ExoticView> views,float delaySeconds) {}
    record ExoticProfile(String inventoryHash,Map<String,ExoticRole> roles) {}
    record Prepared(Map<ResourceLocation,Definition> audio,Map<ResourceLocation,NativeFutzBoxProfile> tails,
                    Map<ResourceLocation,ExoticProfile> exotic) {}
    private static Prepared current=new Prepared(Map.of(),Map.of(),Map.of());
    private static long loads,hits;
    static Definition definition(ItemStack stack){var gun=IGun.getIGunOrNull(stack);return gun==null?null:definition(gun.getGunId(stack));}
    static Definition definition(ResourceLocation gun){var definition=current.audio().get(gun);if(definition!=null)hits++;return definition;}
    public static NativeFutzBoxProfile tail(ResourceLocation gun){return current.tails().get(gun);}
    static ExoticProfile exotic(ResourceLocation gun){return current.exotic().get(gun);}
    static long[] counters(){return new long[]{loads,hits,current.audio().size()};}
    static long[] pcmCounters(){
        long[] totals=new long[4];
        for(var audio:current.audio().values())if(audio.sequence()!=null)audio.sequence().countPcm(totals);
        return totals;
    }
    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        var audio=new HashMap<ResourceLocation,Definition>();var tails=new HashMap<ResourceLocation,NativeFutzBoxProfile>();
        var exotic=new HashMap<ResourceLocation,ExoticProfile>();var gson=new Gson();
        for(var entry:NativeResourceIndex.json(manager,id->{String p=id.getPath();return p.endsWith("_audio_runtime.json")||p.endsWith("_tail_dsp.json")||p.endsWith("_exotic_audio.json");}).entrySet()){
            var resource=entry.getKey();String path=resource.getPath();
            try(var reader=entry.getValue().openAsReader()){
                var json=JsonParser.parseReader(reader).getAsJsonObject();
                String suffix=path.endsWith("_audio_runtime.json")?"_audio_runtime.json":path.endsWith("_tail_dsp.json")?"_tail_dsp.json":"_exotic_audio.json";
                var gun=ResourceLocation.fromNamespaceAndPath(resource.getNamespace(),path.substring("native/".length(),path.length()-suffix.length()));
                if(suffix.equals("_tail_dsp.json")){tails.put(gun,new NativeFutzBoxProfile(json));continue;}
                if(suffix.equals("_exotic_audio.json")){
                    exotic.put(gun,prepareExotic(json));continue;
                }
                var charge=json.has("charge")?NativeChargeAudio.prepare(json.getAsJsonObject("charge"),gson):null;
                var segmented=json.has("segmented_reload")?gson.fromJson(json.get("segmented_reload"),SegmentedReload.class):null;
                var sequence=json.has("sequence_gates")?NativeWeaponSequenceAudio.prepare(json.getAsJsonObject("sequence_gates"),manager,gson):null;
                var grains=new HashMap<String,List<NativeSoundGrainSelector.Definition>>();
                if(json.has("sustained")){
                    var sustained=json.getAsJsonObject("sustained");
                    for(String view:List.of("local","remote")){
                        var voice=sustained.getAsJsonObject(view);var definitions=new ArrayList<NativeSoundGrainSelector.Definition>();
                        if(voice.has("grains"))for(var grain:voice.getAsJsonArray("grains"))definitions.add(NativeSoundGrainSelector.prepare(grain.getAsJsonObject()));
                        grains.put(view,List.copyOf(definitions));
                    }
                }
                audio.put(gun,new Definition(json,charge,segmented,sequence,Map.copyOf(grains),prepareEvents(json)));
            }catch(IOException|RuntimeException error){throw new IllegalStateException("Could not prepare native weapon audio "+resource,error);}
        }
        return new Prepared(Map.copyOf(audio),Map.copyOf(tails),Map.copyOf(exotic));
    }
    private static List<ExoticVoice> voices(com.google.gson.JsonArray source){
        var result=new ArrayList<ExoticVoice>();for(var element:source){var row=element.getAsJsonObject();result.add(new ExoticVoice(ResourceLocation.parse(row.get("event").getAsString()),row.get("loop").getAsBoolean()));}return List.copyOf(result);
    }
    private static ExoticProfile prepareExotic(JsonObject source){
        var roles=new HashMap<String,ExoticRole>();
        for(var entry:source.getAsJsonObject("roles").entrySet()){
            var row=entry.getValue().getAsJsonObject();var views=new HashMap<String,ExoticView>();
            for(var view:row.getAsJsonObject("views").entrySet()){
                var raw=view.getValue().getAsJsonObject();views.put(view.getKey(),new ExoticView(voices(raw.getAsJsonArray("entry")),voices(raw.getAsJsonArray("exit"))));
            }
            float delay=row.has("delay_seconds")?row.get("delay_seconds").getAsFloat():0;
            roles.put(entry.getKey(),new ExoticRole(Map.copyOf(views),delay));
        }
        return new ExoticProfile(source.get("inventory_hash").getAsString(),Map.copyOf(roles));
    }
    @Override protected void apply(Prepared prepared,ResourceManager manager,ProfilerFiller profiler){
        NativeWeaponAudio.clearProfiles();NativeWeaponSequenceAudio.clear();
        current=prepared;loads+=prepared.audio().size();
    }
}
