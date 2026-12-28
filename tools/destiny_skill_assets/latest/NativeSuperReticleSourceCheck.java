package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Bounded catalog/real inventory and original constant-expression contract.
 * No GL, native visibility, client screenshot or visual acceptance is claimed.
 */
public final class NativeSuperReticleSourceCheck {
    public static void main(String[] args)throws Exception {
        var catalog=JsonParser.parseString(Files.readString(Path.of(args[0],
            "assets/destiny2mod/native_skills/super_reticles/catalog.json"))).getAsJsonObject();
        var blocked=new AtomicBoolean();var opens=new AtomicInteger();var root=Path.of(args[0]).resolve("assets");
        ResourceManager resources=new ResourceManager(){
            @Override public Optional<Resource> getResource(ResourceLocation id){
                if(blocked.get())throw new AssertionError("reticle selection queried a resource");
                var path=root.resolve(id.getNamespace()).resolve(id.getPath());if(!Files.isRegularFile(path))return Optional.empty();
                return Optional.of(new Resource(null,()->{if(blocked.get())throw new AssertionError("reticle selection opened a resource");opens.incrementAndGet();return Files.newInputStream(path);}));
            }
            @Override public Set<String> getNamespaces(){return Set.of("destiny2mod");}
            @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
            @Override public Map<ResourceLocation,Resource> listResources(String p,Predicate<ResourceLocation> f){throw new AssertionError("fixed source catalog must not scan other content");}
            @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String p,Predicate<ResourceLocation> f){return Map.of();}
            @Override public Stream<PackResources> listPacks(){return Stream.empty();}
        };
        var prepared=NativeSuperReticle.DEFINITIONS.prepare(resources,null);
        require(opens.get()==1,"source catalog prepared exactly once");
        NativeSuperReticle.DEFINITIONS.apply(prepared,resources,null);blocked.set(true);
        int selectionCases=0,constantCases=0,complete=0,partial=0,missing=0;
        for(var value:catalog.getAsJsonArray("entries")){
            var row=value.getAsJsonObject();long inventory=row.get("inventory_hash").getAsLong();
            var released=NativeSuperReticle.selection(inventory,false,true);
            require(released.takeover()&&released.inventory()==inventory&&released.phase().equals("released"),"released identity");
            var cast=NativeSuperReticle.selection(inventory,true,true);
            require(cast.takeover()&&cast.program()==null&&cast.phase().equals("accepted_cast"),"startup is not a held actor");
            require(!NativeSuperReticle.selection(inventory,false,false).takeover(),"non-consuming field/buff keeps its actual gun");
            selectionCases+=3;
            if(released.program()==null){missing++;continue;}
            var program=released.program();
            if(released.status().equals("original_complete"))complete++;
            else{require(released.status().equals("original_partial_unbound_inputs"),"explicit partial boundary");partial++;}
            String expected=inventory==2747500761L?"80C2FA6F":inventory==2747500760L?"80C2F280":"80C36C44";
            require(program.sourceTag.equals(expected),"own program, no gun identity");
            require(program.primitives.size()==(inventory==2747500761L?4:1),"no missing primitive hidden by fallback");
            for(float height:new float[]{360,720,1080,2160}){
                float[] original=program.evaluate(height,0,1);
                for(float bloom:new float[]{-100,0,12,100})for(float fov:new float[]{.3f,1,2.8f}){
                    require(Arrays.equals(original,program.evaluate(height,bloom,fov)),"static source geometry must not acquire gun dynamics");
                    constantCases++;
                }
            }
        }
        var unlisted=NativeSuperReticle.selection(1,false,true);
        require(unlisted.takeover()&&unlisted.program()==null&&unlisted.status().equals("original_inventory_program_unresolved"),
            "a genuinely active but unlisted super must not leak a gun fallback");
        require(complete==3&&partial==1&&missing==19,"complete/partial/missing boundaries");
        require(opens.get()==1,"all runtime selection and expression cases must consume prepared source");
        System.out.println("PASS super reticles: actual inventories=23 selections="+(selectionCases+1)
            +" constant expression input cases="+constantCases+" complete=3 partial=1 source missing=19; GL/client/appearance untested");
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private NativeSuperReticleSourceCheck(){}
}
