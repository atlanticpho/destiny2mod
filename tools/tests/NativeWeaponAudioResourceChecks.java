package com.atlanticpho.destiny2mod.client.sound;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Current bank sidecars, resource-bound compilation, independent random/DSP
 * states, and runtime lookup under a provider that rejects every resource read. */
public final class NativeWeaponAudioResourceChecks {
    private static int checks;
    private static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    private static final class Resources implements ResourceManager {
        final Path assets;boolean deny;int opens;final Set<ResourceLocation> clips=new java.util.HashSet<>();ResourceLocation corrupt;
        Resources(Path assets){this.assets=assets;}
        @Override public Optional<Resource> getResource(ResourceLocation id){
            if(deny)throw new AssertionError("runtime resource lookup "+id);
            var path=assets.resolve(id.getNamespace()).resolve(id.getPath());if(!Files.isRegularFile(path))return Optional.empty();
            return Optional.of(new Resource(null,()->{
                if(deny)throw new AssertionError("runtime resource open "+id);opens++;
                if(id.getPath().endsWith(".ogg"))clips.add(id);
                return id.equals(corrupt)?new java.io.ByteArrayInputStream("{\"schema\":99}".getBytes(java.nio.charset.StandardCharsets.UTF_8)):Files.newInputStream(path);
            }));
        }
        @Override public Set<String> getNamespaces(){try(var files=Files.list(assets)){return files.filter(Files::isDirectory).map(p->p.getFileName().toString()).collect(java.util.stream.Collectors.toSet());}catch(IOException e){throw new java.io.UncheckedIOException(e);}}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter){
            if(deny)throw new AssertionError("runtime resource enumeration");var result=new HashMap<ResourceLocation,Resource>();
            try(var files=Files.walk(assets)){
                for(var file:files.filter(Files::isRegularFile).toList()){
                    var relative=assets.relativize(file);if(relative.getNameCount()<2)continue;
                    String path=relative.subpath(1,relative.getNameCount()).toString().replace('\\','/');
                    if(!path.startsWith(prefix+"/"))continue;
                    var id=ResourceLocation.tryBuild(relative.getName(0).toString(),path);if(id!=null&&filter.test(id))result.put(id,getResource(id).orElseThrow());
                }
            }catch(IOException error){throw new java.io.UncheckedIOException(error);}
            return result;
        }
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter){var result=new HashMap<ResourceLocation,List<Resource>>();listResources(prefix,filter).forEach((id,r)->result.put(id,List.of(r)));return result;}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static Map<String,Float> host(com.google.gson.JsonObject profile){var result=new HashMap<String,Float>();profile.getAsJsonObject("inputs").keySet().forEach(key->result.put(key,0f));return result;}
    public static void main(String[] args)throws Exception{
        var resources=new Resources(Path.of(args[0]));var listener=NativeWeaponAudioResources.INSTANCE;
        var prepared=listener.prepare(resources,null);int reads=resources.opens;
        check(!prepared.audio().isEmpty()&&!prepared.tails().isEmpty()&&!prepared.exotic().isEmpty(),"Actual three sidecar families discovered");
        check(reads-resources.clips.size()==prepared.audio().size()+prepared.tails().size()+prepared.exotic().size(),"Each static source decoded once");
        var legacy=prepared.audio().get(ResourceLocation.parse("destiny2_gunpack:mountaintop"));
        check(legacy!=null&&!legacy.source().has("schema")&&!legacy.source().has("local_shot"),"Existing unversioned audio format and local display-sound selection remain supported");
        listener.apply(prepared,resources,null);
        System.out.println("PCM "+java.util.Arrays.toString(NativeSampleAccurateAudio.counters()));
        resources.deny=true;int charges=0,sequences=0,segmented=0;
        for(var entry:prepared.audio().entrySet()){
            var definition=entry.getValue();
            for(int i=0;i<900;i++)check(NativeWeaponAudioResources.definition(entry.getKey())==definition,"Runtime returns the exact prepared definition");
            if(definition.charge()!=null){
                charges++;var a=new com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.State(definition.charge().graph);
                var b=new com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.State(definition.charge().graph);
                var graph=a.getClass().getDeclaredField("graph");graph.setAccessible(true);
                check(graph.get(a)==definition.charge().graph&&graph.get(a)==graph.get(b),"Both charge instances share the compiled graph");
                var values=a.getClass().getDeclaredField("values");values.setAccessible(true);
                check(values.get(a)!=values.get(b),"Charge state remains instance owned");
            }
            if(definition.sequence()!=null){
                sequences++;var profile=definition.sequence().source;var a=new NativeSequenceAudioState(definition.sequence().state);
                var b=new NativeSequenceAudioState(definition.sequence().state);var inputs=host(profile);
                var before=b.values();a.step(1f/60f,inputs);check(b.values().equals(before),"Sequence mutable channel state remains instance owned");
                check(!definition.sequence().voices.isEmpty(),"Source sequence voice descriptors prepared");
            }
            if(definition.segmented()!=null)segmented++;
        }
        for(var entry:prepared.tails().entrySet())check(NativeWeaponAudioResources.tail(entry.getKey())==entry.getValue(),"DSP definition survives playback creation");
        for(var entry:prepared.exotic().entrySet())check(NativeWeaponAudioResources.exotic(entry.getKey())==entry.getValue(),"Exotic profile pure lookup");
        NativeWeaponAudio.clearProfiles();NativeWeaponSequenceAudio.clear();
        for(var entry:prepared.audio().entrySet())check(NativeWeaponAudioResources.definition(entry.getKey())==entry.getValue(),"Session cleanup retains current static bank");
        check(resources.opens==reads,"No source reopened during runtime or session cleanup");
        resources.deny=false;var replacement=listener.prepare(resources,null);listener.apply(replacement,resources,null);
        for(var entry:prepared.audio().entrySet())check(NativeWeaponAudioResources.definition(entry.getKey())!=entry.getValue(),"Reload replaces definition objects even for same ResourceManager");
        var victim=replacement.audio().keySet().iterator().next();resources.corrupt=ResourceLocation.fromNamespaceAndPath(victim.getNamespace(),"native/"+victim.getPath()+"_audio_runtime.json");
        boolean rejected=false;try{listener.prepare(resources,null);}catch(IllegalStateException expected){rejected=expected.getMessage().contains(resources.corrupt.toString());}
        check(rejected,"Bad source rejected during preparation with its resource identity");
        check(NativeWeaponAudioResources.definition(victim)==replacement.audio().get(victim),"Failed prepare never publishes incomplete banks");
        System.out.println("PASS NativeWeaponAudioResourceChecks checks="+checks+" audio="+prepared.audio().size()+" tails="+prepared.tails().size()+" exotic="+prepared.exotic().size()+" charge="+charges+" sequence="+sequences+" segmented="+segmented+" source_opens="+reads);
    }
}
