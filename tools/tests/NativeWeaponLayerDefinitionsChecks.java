package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeWeaponLayerPlayer;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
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
import net.minecraft.util.profiling.InactiveProfiler;

/** Actual exported layer inventory, immutable source reuse and independent
 * clocks/parameter state. No game bootstrap, GPU or synthetic shot. */
public final class NativeWeaponLayerDefinitionsChecks {
    private static final String SUFFIX="_weapon_layers.json";
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static ResourceLocation gun(ResourceLocation source){String path=source.getPath();return source.withPath(path.substring("native/".length(),path.length()-SUFFIX.length()));}
    private static final class Resources implements ResourceManager {
        final Map<ResourceLocation,byte[]> files=new LinkedHashMap<>();boolean deny;ResourceLocation failingClose;int opens,closes;
        private Resource resource(ResourceLocation id,byte[] bytes){return new Resource(null,()->{
            if(deny)throw new AssertionError("runtime layer reopened source");opens++;
            return new ByteArrayInputStream(bytes){@Override public void close()throws IOException{super.close();closes++;if(id.equals(failingClose))throw new IOException("fixture reader close");}};
        });}
        @Override public Optional<Resource> getResource(ResourceLocation id){if(deny)throw new AssertionError("runtime layer queried resource");var bytes=files.get(id);return bytes==null?Optional.empty():Optional.of(resource(id,bytes));}
        @Override public Set<String> getNamespaces(){return Set.of();}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,Resource> listResources(String path,Predicate<ResourceLocation> filter){
            if(deny)throw new AssertionError("runtime layer scanned resources");var result=new LinkedHashMap<ResourceLocation,Resource>();
            files.forEach((id,bytes)->{if(id.getPath().startsWith(path+"/")&&filter.test(id))result.put(id,resource(id,bytes));});return result;
        }
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String p,Predicate<ResourceLocation> f){var result=new LinkedHashMap<ResourceLocation,List<Resource>>();listResources(p,f).forEach((id,r)->result.put(id,List.of(r)));return result;}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static void players(NativeWeaponLayerPlayer.Definition definition,byte[] bytes){
        var json=JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        var old=new NativeWeaponLayerPlayer(json);var one=definition.newPlayer();var two=definition.newPlayer();
        var independentSource=json.deepCopy();var independentDefinition=new NativeWeaponLayerPlayer.Definition(independentSource);independentSource.entrySet().clear();
        var detached=independentDefinition.newPlayer();
        for(int i=0;i<180;i++){
            float dt=i==0?0:.01f;boolean firing=i<60||i>=120;
            var expected=old.advance(dt,firing);var actual=one.advance(dt,firing);var second=detached.advance(dt,firing);
            check(old.phase()==one.phase()&&old.speed()==one.speed()&&old.phase()==detached.phase(),"compiled source preserves original clock and release filter");
            check(expected.keySet().equals(actual.keySet()),"compiled source preserves complete target bones");
            for(var entry:expected.entrySet())check(Math.abs(entry.getValue().dot(actual.get(entry.getKey())))>.999999f&&Math.abs(entry.getValue().dot(second.get(entry.getKey())))>.999999f,"compiled source preserves sampled bone quaternion");
        }
        check(two.phase()==0&&two.speed()==0,"players sharing the resource definition keep independent mutable state");
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("assets-dir");var assets=Path.of(args[0]);var resources=new Resources();
        try(var paths=Files.walk(assets)){
            for(var file:paths.filter(Files::isRegularFile).filter(p->p.getFileName().toString().endsWith(SUFFIX)).toList()){
                var relative=assets.relativize(file);var id=ResourceLocation.tryBuild(relative.getName(0).toString(),relative.subpath(1,relative.getNameCount()).toString().replace('\\','/'));
                if(id!=null)resources.files.put(id,Files.readAllBytes(file));
            }
        }
        check(!resources.files.isEmpty(),"actual layer documents discovered");
        var field=NativeWeaponLayers.class.getDeclaredField("definitions");field.setAccessible(true);Object saved=field.get(null);
        var owner=NativeWeaponLayers.DEFINITIONS;
        try{
            var prepared=owner.prepare(resources,InactiveProfiler.INSTANCE);
            check(field.get(null)==saved,"preparation does not publish unfinished layer definitions");
            check(prepared.size()==resources.files.size()&&resources.opens==resources.files.size()&&resources.closes==resources.opens,"all actual layers compiled once with successful reader ownership");
            owner.apply(prepared,resources,InactiveProfiler.INSTANCE);resources.deny=true;int reads=resources.opens;
            for(var entry:resources.files.entrySet()){
                var key=gun(entry.getKey());check(NativeWeaponLayers.profile(key)==prepared.get(key),"runtime profile consumes published typed definition");
                players(prepared.get(key),entry.getValue());NativeWeaponLayers.reload();
                check(NativeWeaponLayers.profile(key)==prepared.get(key),"world/shader mutable clear retains static source definition");
            }
            check(resources.opens==reads,"new player and runtime source lookup perform no resource I/O");
            resources.deny=false;var original=resources.files.entrySet().iterator().next();
            var extra=ResourceLocation.fromNamespaceAndPath("new_layer_namespace","native/nested/new_weapon_layers.json");resources.files.put(extra,original.getValue());
            var replacement=owner.prepare(resources,InactiveProfiler.INSTANCE);check(NativeWeaponLayers.profile(gun(extra))==null,"new prepared namespace not visible before publication");
            owner.apply(replacement,resources,InactiveProfiler.INSTANCE);check(NativeWeaponLayers.profile(gun(extra))!=null,"new namespace source requires no preload ID list");
            resources.failingClose=extra;var rejected=owner.prepare(resources,InactiveProfiler.INSTANCE);check(!rejected.containsKey(gun(extra)),"failed reader close cannot publish a partial optional definition");
            resources.failingClose=null;resources.files.remove(extra);owner.apply(owner.prepare(resources,InactiveProfiler.INSTANCE),resources,InactiveProfiler.INSTANCE);
            check(NativeWeaponLayers.profile(gun(extra))==null,"removed resource does not survive the new generation");
            System.out.println("NativeWeaponLayerDefinitionsChecks PASS checks="+checks+" actual_profiles="+prepared.size()+" runtime_IO=0 shared_definition=true independent_state=true actual_client=false");
        }finally{field.set(null,saved);NativeWeaponLayers.reload();}
    }
}
