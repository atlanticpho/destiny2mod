package com.atlanticpho.destiny2mod.client.sound;

import com.google.gson.*;
import java.nio.file.*;
import net.minecraft.resources.ResourceLocation;

/** Compatibility entry point for the old single-profile diagnostic. The broad
 * actual-sidecar and deny-I/O fixture is NativeWeaponAudioResourceChecks. */
public final class NativeAudioCacheCheck {
    static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        var file=Path.of(args[0]).toAbsolutePath();var json=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var gun=ResourceLocation.parse(json.get("gun_id").getAsString());var id=ResourceLocation.fromNamespaceAndPath(gun.getNamespace(),"native/"+gun.getPath()+"_audio_runtime.json");
        int[] reads={0};boolean[] deny={false};
        net.minecraft.server.packs.resources.Resource resource=new net.minecraft.server.packs.resources.Resource(null,()->{
            if(deny[0])throw new AssertionError("runtime source read");reads[0]++;return Files.newInputStream(file);
        });
        var manager=new net.minecraft.server.packs.resources.ResourceManager(){
            public java.util.Set<String> getNamespaces(){return java.util.Set.of(gun.getNamespace());}
            public java.util.Optional<net.minecraft.server.packs.resources.Resource> getResource(ResourceLocation key){if(deny[0])throw new AssertionError("runtime resource lookup");return key.equals(id)?java.util.Optional.of(resource):java.util.Optional.empty();}
            public java.util.List<net.minecraft.server.packs.resources.Resource> getResourceStack(ResourceLocation key){return getResource(key).map(java.util.List::of).orElseGet(java.util.List::of);}
            public java.util.Map<ResourceLocation,net.minecraft.server.packs.resources.Resource> listResources(String prefix,java.util.function.Predicate<ResourceLocation> filter){if(deny[0])throw new AssertionError("runtime enumeration");return filter.test(id)?java.util.Map.of(id,resource):java.util.Map.of();}
            public java.util.Map<ResourceLocation,java.util.List<net.minecraft.server.packs.resources.Resource>> listResourceStacks(String prefix,java.util.function.Predicate<ResourceLocation> filter){return java.util.Map.of(id,java.util.List.of(resource));}
            public java.util.stream.Stream<net.minecraft.server.packs.PackResources> listPacks(){return java.util.stream.Stream.empty();}
        };
        var listener=NativeWeaponAudioResources.INSTANCE;var prepared=listener.prepare(manager,null);listener.apply(prepared,manager,null);deny[0]=true;
        var original=NativeWeaponAudioResources.definition(gun);
        for(int i=0;i<900;i++)require(NativeWeaponAudioResources.definition(gun)==original,"Source definition not reused");
        for(int i=0;i<100;i++)require(NativeWeaponAudioResources.definition(ResourceLocation.parse("test:absent"))==null,"Absent sidecar synthesized");
        NativeWeaponAudio.clearProfiles();require(NativeWeaponAudioResources.definition(gun)==original,"World/session cleanup retired static bank");require(reads[0]==1,"Playback reopened sidecar");
        deny[0]=false;listener.apply(listener.prepare(manager,null),manager,null);require(NativeWeaponAudioResources.definition(gun)!=original,"Reload retained old object");
        var report=new JsonObject();report.addProperty("passed",true);report.addProperty("shots",900);report.addProperty("present_reads",1);
        report.addProperty("runtime_resource_reads",0);report.addProperty("reload_returns_new_source",true);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));System.out.println(report);
    }
}
