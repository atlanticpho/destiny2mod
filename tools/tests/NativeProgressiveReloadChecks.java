package com.atlanticpho.destiny2mod.client.animation.statemachine;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Run the real listener, including pinned FP controls and effective pack payloads. */
public final class NativeProgressiveReloadChecks {
    private static final class Pack implements ResourceManager {
        final Path assets;
        final Map<ResourceLocation,Integer> opened=new HashMap<>();
        final PackResources source=(PackResources)java.lang.reflect.Proxy.newProxyInstance(
                PackResources.class.getClassLoader(),new Class<?>[]{PackResources.class},
                (proxy,method,args)->"mod/destiny2mod");
        final Set<ResourceLocation> thermal = new HashSet<>();
        ResourceLocation corrupt;
        boolean empty;

        Pack(Path assets) { this.assets=assets; }

        public Set<String> getNamespaces() {
            try (var roots=Files.list(assets)) {
                var result=new HashSet<String>();
                roots.filter(Files::isDirectory).forEach(path->result.add(path.getFileName().toString()));
                return result;
            } catch (IOException error) { throw new UncheckedIOException(error); }
        }
        public Optional<Resource> getResource(ResourceLocation id) {
            Path path=assets.resolve(id.getNamespace()).resolve(id.getPath());
            if(!Files.isRegularFile(path))return Optional.empty();
            return Optional.of(new Resource(source,()->{
                opened.merge(id,1,Integer::sum);
                if(!id.getPath().endsWith(".json"))thermal.add(id);
                if(id.equals(corrupt))return new ByteArrayInputStream(new byte[]{1,2,3});
                return Files.newInputStream(path);
            }));
        }
        public List<Resource> getResourceStack(ResourceLocation id) {
            return getResource(id).stream().toList();
        }
        public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter) {
            var result=new HashMap<ResourceLocation,Resource>();
            if(empty)return result;
            for(String ns:getNamespaces()) {
                var base=assets.resolve(ns);
                var dir=base.resolve(prefix);
                if(!Files.isDirectory(dir))continue;
                try(var files=Files.walk(dir)) {
                    for(Path p:files.filter(Files::isRegularFile).toList()) {
                        var id=ResourceLocation.fromNamespaceAndPath(ns,base.relativize(p).toString().replace('\\','/'));
                        if(filter.test(id))result.put(id,getResource(id).orElseThrow());
                    }
                } catch(IOException error) { throw new UncheckedIOException(error); }
            }
            return result;
        }
        public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter) {
            var result=new HashMap<ResourceLocation,List<Resource>>();
            listResources(prefix,filter).forEach((key,value)->result.put(key,List.of(value)));
            return result;
        }
        public Stream<PackResources> listPacks() { return Stream.empty(); }
    }

    private static NativeProgressiveDefinitions.Generation prepare(Pack pack) {
        pack.opened.clear();
        var profiler=net.minecraft.util.profiling.InactiveProfiler.INSTANCE;
        var common=com.atlanticpho.destiny2mod.resource.CommonAssetsManager.prepareClient(pack,profiler);

        var internal=com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader.prepare(pack,common);
        if(internal.pistol().isEmpty()||internal.rifle().isEmpty())throw new AssertionError("default animations");
        var sockets=new com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.Prepared(pack);
        var displays=new com.atlanticpho.destiny2mod.client.resource.manager.DisplayManager<>(
            com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay.class,
            com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager.GSON,"display/guns","GunDisplayLoader"){
                private NativeProgressiveDefinitions.Generation controls(){
                    return NativeProgressiveDefinitions.prepare(pack,common,prepareStaticDefinitions(pack).data(),sockets);
                }
            };
        var result=displays.controls();
        pack.opened.forEach((id,count)->{
            if(count!=1)throw new AssertionError("Duplicate stream "+id+" x"+count);
        });
        System.out.printf("models=%d selectedRuntime=%d mounts=%d%n",internal.models().size(),
                pack.opened.keySet().stream().filter(id->id.getPath().endsWith("_runtime.json")).count(),
                pack.opened.keySet().stream().filter(id->id.getPath().endsWith("_mounts.json")).count());
        return result;
    }
    public static void main(String[] args) {
        var pack=new Pack(Path.of(args[0]));
        var initial=prepare(pack);
        if(initial.firstPerson().isEmpty() || pack.thermal.isEmpty())throw new AssertionError("Missing control or thermal data");
        NativeProgressiveDefinitions.apply(initial);
        var reused=prepare(pack);
        for(var entry:initial.firstPerson().entrySet()){
            var next=reused.firstPerson().get(entry.getKey());
            boolean pinned=entry.getValue().profile().thermalComplete==null;
            if(next==null || pinned!=(next==entry.getValue()))throw new AssertionError(entry.getKey());
        }
        for(var entry:initial.worldBows().entrySet())
            if(entry.getValue()==reused.worldBows().get(entry.getKey()))throw new AssertionError("stale TP profile");
        NativeProgressiveDefinitions.apply(reused);
        pack.corrupt=pack.thermal.iterator().next();
        boolean rejected=false;
        try { prepare(pack); } catch(RuntimeException expected) { rejected=true; }
        if(!rejected)throw new AssertionError("Stale thermal data reused");
        for(var entry:reused.firstPerson().entrySet())
            if(entry.getValue()!=NativeProgressiveDefinitions.require(entry.getKey()))throw new AssertionError("failed reload published");
        pack.corrupt=null;
        pack.empty=true;
        NativeProgressiveDefinitions.apply(prepare(pack));
        for(String key:initial.firstPerson().keySet()){
            try { NativeProgressiveDefinitions.require(key);throw new AssertionError("stale display"); }
            catch(IllegalArgumentException expected) { }
        }
        pack.empty=false;
        var restored=prepare(pack);
        if(!restored.firstPerson().keySet().equals(initial.firstPerson().keySet()))throw new AssertionError("restore");
        System.out.printf("PASS runtime=%d worldBows=%d thermal=%d reject=true restore=true%n",
            restored.firstPerson().size(),restored.worldBows().size(),pack.thermal.size());
    }
}
