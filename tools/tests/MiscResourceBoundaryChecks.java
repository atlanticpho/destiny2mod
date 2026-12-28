package com.atlanticpho.destiny2mod.client.render;

import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.InactiveProfiler;

/** Actual menu, HUD, energy and entity model inputs must survive denied runtime I/O. */
public final class MiscResourceBoundaryChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static final class Resources implements ResourceManager {
        final Path assets;boolean deny;int opens;
        Resources(Path assets){this.assets=assets;}
        @Override public Optional<Resource> getResource(ResourceLocation id){
            if(deny)throw new AssertionError("Runtime reopened "+id);
            var path=assets.resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->{if(deny)throw new AssertionError("Runtime opened "+id);opens++;return Files.newInputStream(path);})):Optional.empty();
        }
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter){
            if(deny)throw new AssertionError("Runtime rediscovered resources");
            var result=new LinkedHashMap<ResourceLocation,Resource>();
            try(var paths=Files.walk(assets)){
                for(var path:paths.filter(Files::isRegularFile).toList()){
                    var rel=assets.relativize(path);if(rel.getNameCount()<2)continue;
                    var name=rel.subpath(1,rel.getNameCount()).toString().replace('\\','/');
                    var id=ResourceLocation.tryBuild(rel.getName(0).toString(),name);
                    if(id!=null&&name.startsWith(prefix+"/")&&filter.test(id))result.put(id,getResource(id).orElseThrow());
                }
            }catch(IOException e){throw new UncheckedIOException(e);}return result;
        }
        @Override public Set<String> getNamespaces(){return Set.of("tacz","destiny2mod","destiny2_gunpack");}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter){var result=new LinkedHashMap<ResourceLocation,List<Resource>>();listResources(prefix,filter).forEach((id,r)->result.put(id,List.of(r)));return result;}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static Object call(Object owner,String name,Object... args)throws Exception{
        Class<?> type=owner instanceof Class<?> c?c:owner.getClass();Method found=null;
        for(var method:type.getDeclaredMethods())if(method.getName().equals(name)&&!method.isBridge()&&method.getParameterCount()==args.length){found=method;break;}
        if(found==null)throw new NoSuchMethodException(type.getName()+"."+name);found.setAccessible(true);
        try{return found.invoke(owner instanceof Class<?>?null:owner,args);}catch(InvocationTargetException e){if(e.getCause() instanceof Exception x)throw x;if(e.getCause() instanceof Error x)throw x;throw e;}
    }
    private static void set(Class<?> type,String field,Object value)throws Exception{var f=type.getDeclaredField(field);f.setAccessible(true);f.set(null,value);}
    public static void main(String[] args)throws Exception{
        var resources=new Resources(Path.of(args[0]));var profiler=InactiveProfiler.INSTANCE;
        var energy=RenegadesEnergyRenderer.prepareDefinitions(resources);check(energy.strips().size()==2&&energy.secondary().size()==1,"Actual energy sidecars discovered");
        set(RenegadesEnergyRenderer.class,"definitions",energy);
        var hud=SourceTargetHudRenderer.preparePrograms(resources);check(hud.size()==1,"Actual HUD source discovered");set(SourceTargetHudRenderer.class,"programs",hud);
        var poses=com.atlanticpho.destiny2mod.client.gui.SelectionPoseAssets.INSTANCE;
        var poseDefinitions=call(poses,"prepare",resources,profiler);call(poses,"apply",poseDefinitions,resources,profiler);
        check(((Map<?,?>)poseDefinitions).size()==3,"All indexed class poses prepared");
        var armor=com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets.INSTANCE;
        var armorDefinitions=call(armor,"prepare",resources,profiler);call(armor,"apply",armorDefinitions,resources,profiler);
        long armorFiles=resources.listResources("armor_models",id->id.getNamespace().equals("destiny2mod")&&id.getPath().endsWith(".json")).size();
        check(((Map<?,?>)armorDefinitions).size()==armorFiles,"All actual armor-model resources discovered without set/sex/part preload lists");
        var common=com.atlanticpho.destiny2mod.resource.CommonAssetsManager.prepareClient(resources,profiler);
        var entityDefinitions=com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader.prepare(resources,common);
        com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader.apply(entityDefinitions);
        resources.deny=true;int readBefore=resources.opens;
        for(var key:energy.strips().keySet()){
            var frames=new LinkedHashSet<ResourceLocation>();RenegadesEnergyRenderer.directReads(key,frames::add);check(!frames.isEmpty(),"Prepared energy dependency closure");
            check(call(RenegadesEnergyRenderer.class,"profile",key)!=null,"Resident energy profile");
        }
        check(call(SourceTargetHudRenderer.class,"program","destiny2mod:native_hud/77e00439.json")!=null,"Resident HUD program");
        for(var kind:com.atlanticpho.destiny2mod.armor.GuardianClass.values()){
            var matrix=call(poses.getClass(),"get",kind,"guardian");check(matrix instanceof org.joml.Matrix4f,"Resident selection pose");
        }
        var model=com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader.getBedrockModel(ResourceLocation.parse("destiny2_gunpack:models/bedrock/weapon_2399110176_grenade.json"));
        check(model.isPresent(),"Actual projectile-derived model prepared before first draw");
        check(com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader.getBedrockModel(ResourceLocation.parse("destiny2_gunpack:models/bedrock/no_such_grenade.json")).isEmpty(),"Unknown model is a pure absent lookup");
        SourceTargetHudRenderer.clear();check(call(SourceTargetHudRenderer.class,"program","destiny2mod:native_hud/77e00439.json")!=null,"World state cleanup retains HUD definition");
        check(resources.opens==readBefore,"All runtime lookups and cleanup perform zero resource reads");
        System.out.println("PASS MiscResourceBoundaryChecks checks="+checks+" prepared_opens="+resources.opens);
    }
}
