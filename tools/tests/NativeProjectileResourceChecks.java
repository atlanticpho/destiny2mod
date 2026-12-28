package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.client.animation.statemachine.SourceAnimationProviders;
import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;

/** Production metadata preparation on current references, without MC or GL.
 * The packaged native math DLL is verified and supplied explicitly, avoiding
 * Minecraft's game-directory extraction adapter in this offline fixture. */
public final class NativeProjectileResourceChecks {
    private static int checks;
    private static void check(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    private static void nativeMath()throws Exception{
        var rootField=NativeSolarMcNativeLibrary.class.getDeclaredField("ROOT");rootField.setAccessible(true);String root=(String)rootField.get(null);
        var dll=NativeSolarMcNativeLibrary.class.getResource(root+"destiny2_solar_math.dll");
        check(dll!=null&&dll.getProtocol().equals("file"),"Offline fixture requires the current exploded classpath DLL resource");
        var library=Path.of(dll.toURI()).toAbsolutePath();String expected;
        try(var stream=NativeSolarMcNativeLibrary.class.getResourceAsStream(root+"destiny2_solar_math.sha256")){
            check(stream!=null,"Actual packaged math SHA resource exists");
            expected=new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.US_ASCII).trim();
        }
        check(expected.matches("[0-9a-f]{64}")&&HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(library))).equals(expected),"Actual packaged math DLL digest");
        var field=NativeSolarMcNativeLibrary.class.getDeclaredField("loaded");field.setAccessible(true);
        field.set(null,new NativeSolarFloatMath(library));
    }
    private static Object field(Object owner,String name)throws Exception{
        var field=owner.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(owner);
    }
    private static Object source(Class<?> type,String name)throws Exception{
        var field=type.getDeclaredField(name);field.setAccessible(true);return field.get(null);
    }
    private static void skillDefinitions(Resources resources)throws Exception{
        var shield=NativeShieldThrowEffect.prepare(resources);var silence=NativeSilenceSquallEffect.prepare(resources);
        check(shield!=null&&silence.smoke()!=null&&silence.radial()!=null,"Actual Shield/Silence metadata prepares successfully");
        check(source(NativeShieldThrowEffect.class,"drawResources")==null&&source(NativeSilenceSquallEffect.class,"drawResources")==null,"Pure metadata prepare does not construct shader render resources");
        NativeShieldThrowEffect.resources(shield);NativeSilenceSquallEffect.resources(silence);
        int reads=resources.reads;resources.frozen=true;
        var shieldInputs=new ArrayList<NativeMipTexture.Sampler>();var silenceInputs=new ArrayList<NativeMipTexture.Sampler>();
        NativeShieldThrowEffect.mipReads(shield.inventory_hash,shieldInputs::add);
        NativeSilenceSquallEffect.mipReads(silence.smoke().inventory_hash,silenceInputs::add);
        for(var profile:List.of(shield,silence.smoke())){
            var type=profile.getClass();var textures=(NativeMuzzleFlash.Texture[])type.getField("textures").get(profile);
            var samplers=(NativeMipTexture.Sampler[])field(profile,"samplers");var locations=(ResourceLocation[])field(profile,"samplerLocations");
            check(textures.length==samplers.length&&samplers.length==locations.length,"Every actual skill texture has a prepared sampler and resource key");
            for(int i=0;i<textures.length;i++)check(NativeMuzzleFlash.sourceSampler(textures[i]).equals(samplers[i])&&NativeMipTexture.location(samplers[i]).equals(locations[i]),"Skill sampler preserves actual authored input");
        }
        check(shieldInputs.size()==shield.textures.length&&silenceInputs.size()==silence.smoke().textures.length,"Actor hash declarations cover actual texture slots");
        var unrelated=new ArrayList<NativeMipTexture.Sampler>();
        NativeShieldThrowEffect.mipReads(0,unrelated::add);NativeSilenceSquallEffect.mipReads(0,unrelated::add);
        check(unrelated.isEmpty(),"Unrelated/default actor hash prepares no skill image library");
        for(var owner:List.of(NativeShieldThrowEffect.class,NativeSilenceSquallEffect.class)){
            var clear=owner.getDeclaredMethod(owner==NativeShieldThrowEffect.class?"clear":"reset");clear.setAccessible(true);clear.invoke(null);
        }
        check(source(NativeShieldThrowEffect.class,"profile")==shield&&source(NativeSilenceSquallEffect.class,"smoke")==silence.smoke(),"World/cast session clear retains typed skill definitions");
        check(resources.reads==reads&&resources.imageReads==0,"Skill runtime declarations and clear read no metadata/PNG");
        resources.frozen=false;
        var nextShield=NativeShieldThrowEffect.prepare(resources);var nextSilence=NativeSilenceSquallEffect.prepare(resources);
        check(nextShield!=shield&&nextSilence.smoke()!=silence.smoke(),"Skill resource reload prepares new source owners");
    }
    private static void dynamicDefinitions(Resources resources)throws Exception{
        var listener=new NativeWeaponDynamicDefinitions();var first=listener.prepare(resources,InactiveProfiler.INSTANCE);
        long thermalFiles=resources.files.keySet().stream().filter(id->id.getPath().startsWith("native/")&&id.getPath().endsWith("_thermal_parts.json")).count();
        long firingFiles=resources.files.keySet().stream().filter(id->id.getPath().startsWith("native_material_firing/")&&id.getPath().endsWith(".json")).count();
        check(!first.thermal().isEmpty()&&!first.firing().isEmpty()&&first.rejected().isEmpty(),"Actual dynamic definitions all prepare: "+first.rejected());
        check(first.thermal().size()==thermalFiles&&first.firing().size()==firingFiles,"Thermal/firing discovery covers effective resource directory");
        var owners=new TreeMap<ResourceLocation,NativePerkStats>();
        for(var gun:first.firing().keySet()){
            var source=ResourceLocation.fromNamespaceAndPath(gun.getNamespace(),"data/guns/"+gun.getPath()+"_data.json");
            try(var reader=resources.getResourceOrThrow(source).openAsReader()){
                var json=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
                var owner=new com.google.gson.Gson().fromJson(json.get("source_perk_stats"),NativePerkStats.class);owner.validate();owners.put(gun,owner);
            }
        }
        listener.apply(first,resources,InactiveProfiler.INSTANCE);int reads=resources.reads;resources.frozen=true;
        int programs=0;
        for(var entry:first.thermal().entrySet()){
            var profile=entry.getValue();check(NativeThermalWeaponParts.profile(entry.getKey())==profile,"Thermal runtime borrows its published source");
            if(profile.schema==2){
                check(!profile.meshPrograms.isEmpty(),"Schema2 mesh ownership already compiled in prepare");
                for(var mesh:profile.meshPrograms.keySet())check(NativeThermalWeaponParts.deforms(entry.getKey(),mesh),"Runtime mesh ownership query uses prepared program");
                programs+=profile.meshPrograms.size();
            }
        }
        for(var entry:first.firing().entrySet()){
            check(NativeMaterialFiringInput.profile(entry.getKey())==entry.getValue(),"Firing runtime borrows compiled typed provider definition");
            var owner=owners.get(entry.getKey());new SourceAnimationProviders(entry.getValue().providers(),owner);
            var wrong=new NativePerkStats();wrong.source=new NativePerkStats.Source();wrong.source.inventoryHash="different_owner";
            wrong.source.component=owner.source.component;wrong.source.sha256=owner.source.sha256;wrong.source.group=owner.source.group;
            try{new SourceAnimationProviders(entry.getValue().providers(),wrong);throw new AssertionError("Provider accepted a different live investment owner");}
            catch(IllegalArgumentException expected){checks++;}
        }
        NativeThermalWeaponParts.clear();NativeMaterialFiringInput.clear();
        for(var entry:first.thermal().entrySet())check(NativeThermalWeaponParts.profile(entry.getKey())==entry.getValue(),"Thermal session clear retains static profile and compiled mesh program");
        for(var entry:first.firing().entrySet())check(NativeMaterialFiringInput.profile(entry.getKey())==entry.getValue(),"Material session clear retains provider source definition");
        check(reads==resources.reads&&resources.imageReads==0,"Dynamic queries, owner binding and session clear perform no resource I/O");
        resources.frozen=false;var second=listener.prepare(resources,InactiveProfiler.INSTANCE);listener.apply(second,resources,InactiveProfiler.INSTANCE);
        for(var gun:first.thermal().keySet())check(second.thermal().get(gun)!=first.thermal().get(gun),"Thermal resource reload replaces profile owner");
        for(var gun:first.firing().keySet())check(second.firing().get(gun).providers()!=first.firing().get(gun).providers(),"Firing reload replaces compiled provider definition");
        System.out.println("Dynamic resource inputs thermal="+thermalFiles+" compiled_meshes="+programs+" firing="+firingFiles+" frozen_IO=0 owner_mismatch_rejected=true");
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("assets absolute directory");
        com.mojang.blaze3d.systems.RenderSystem.initRenderThread();
        var assets=Path.of(args[0]).toAbsolutePath();nativeMath();var resources=new Resources(assets);
        var first=NativeProjectileEffects.prepareProfiles(resources);
        check(!first.profiles().isEmpty(),"Actual directory discovers projectile definitions");
        check(first.rejected().isEmpty(),"Current projectile definitions are valid: "+first.rejected());
        check(first.profiles().size()==resources.profileFiles,"Every effective profile is prepared");
        check(resources.reads==resources.profileFiles&&resources.imageReads==0,"Preparation reads metadata once and opens no PNG images");
        NativeProjectileEffects.publish(first);long generation=NativeProjectileEffects.generation();
        int readCount=resources.reads;resources.frozen=true;
        int slots=0,optionalSlots=0;var allSamplers=new LinkedHashSet<NativeMipTexture.Sampler>();
        for(var entry:first.profiles().entrySet()){
            var gun=entry.getKey();var profile=entry.getValue();
            check(NativeProjectileEffects.profile(gun)==profile,"Runtime profile is published source object");
            var declared=new ArrayList<NativeMipTexture.Sampler>();var direct=new ArrayList<ResourceLocation>();
            NativeProjectileEffects.mipReads(gun,declared::add);NativeProjectileEffects.directReads(gun,direct::add);
            check(direct.isEmpty(),"Native projectile slots have no direct SimpleTexture consumer");
            var expected=new ArrayList<NativeMipTexture.Sampler>();
            for(var layer:profile.layers){
                var locations=(ResourceLocation[])field(layer,"samplerLocations");
                var samplers=(NativeMipTexture.Sampler[])field(layer,"samplers");
                check(locations.length==layer.textures.length&&samplers.length==layer.textures.length,"Every actual slot owns ready sampler metadata");
                for(int i=0;i<layer.textures.length;i++){
                    var texture=layer.textures[i];var ref=new NativeLensRenderer.Texture();ref.texture=texture.texture;ref.mips=texture.mips;
                    int filter=layer.mode==11?20:21;
                    var sampler=NativeMipTexture.authored(ref,texture.srgb,texture.lod,1,texture.wrap,filter);
                    check(sampler.equals(samplers[i])&&NativeMipTexture.location(sampler).equals(locations[i]),"Prepared key preserves source mip, format, wrap, LOD and filter");
                    expected.add(sampler);slots++;
                }
                if(layer.mode==12)check(field(profile,"birthFrameBuilder")!=null,"Mode12 native builder prepared before path acceptance");
            }
            check(declared.equals(expected),"Dependency export exactly covers active draw slots");allSamplers.addAll(declared);
            if(profile.optional_source_layers!=null)for(var optional:profile.optional_source_layers)optionalSlots+=optional.textures.length;
        }
        check(resources.reads==readCount,"Runtime definition/dependency queries perform no resource reads");
        check(NativeProjectileEffects.profile(ResourceLocation.fromNamespaceAndPath("unknown","no_profile"))==null,"Absent optional profile is a pure query");
        resources.frozen=false;skillDefinitions(resources);dynamicDefinitions(resources);
        var second=NativeProjectileEffects.prepareProfiles(resources);NativeProjectileEffects.publish(second);
        check(NativeProjectileEffects.generation()==generation+1,"Resource publication advances one generation");
        for(var gun:first.profiles().keySet())check(second.profiles().get(gun)!=first.profiles().get(gun),"Reload replaces typed definition owner");
        // Corrupt one actual optional source; its original rejection boundary
        // must not erase the other independently valid definitions.
        var invalidSource=resources.files.keySet().stream().filter(id->id.getPath().endsWith("_projectile_effects.json")).findFirst().orElseThrow();
        for(var gun:first.profiles().keySet())
            check(second.profiles().get(gun).layers==first.profiles().get(gun).layers,"Unchanged validated CPU tables reused");
        var texture=second.inputs().values().stream().flatMap(source->source.textures().stream()).findFirst().orElseThrow();
        var removed=resources.files.remove(texture);
        var missing=NativeProjectileEffects.prepareProfiles(resources);
        check(!missing.rejected().isEmpty(),"Missing dependency invalidates unchanged JSON");
        resources.files.put(texture,removed);
        var file=resources.files.remove(invalidSource);
        var fewer=NativeProjectileEffects.prepareProfiles(resources);
        check(fewer.profiles().size()==first.profiles().size()-1&&fewer.rejected().isEmpty(),"Removed file disappears");
        resources.files.put(invalidSource,file);
        resources.corrupt=invalidSource;var invalid=NativeProjectileEffects.prepareProfiles(resources);
        check(invalid.rejected().size()==1&&invalid.profiles().size()==first.profiles().size()-1,"One invalid optional profile preserves unrelated profiles");
        System.out.println("NativeProjectileResourceChecks PASS checks="+checks+" profiles="+first.profiles().size()+" active_slots="+slots+" unique_samplers="+allSamplers.size()+" excluded_optional_slots="+optionalSlots+" PNG_reads="+resources.imageReads);
    }
    private static final class Resources implements ResourceManager {
        final Map<ResourceLocation,Path> files=new TreeMap<>();int reads,imageReads,profileFiles;boolean frozen;ResourceLocation corrupt;
        Resources(Path assets)throws Exception{
            try(var paths=Files.walk(assets)){paths.filter(Files::isRegularFile).forEach(path->{
                var relative=assets.relativize(path);if(relative.getNameCount()<2)return;
                var id=ResourceLocation.tryBuild(relative.getName(0).toString(),relative.subpath(1,relative.getNameCount()).toString().replace('\\','/'));
                if(id!=null){files.put(id,path);if(id.getPath().startsWith("native/")&&id.getPath().endsWith("_projectile_effects.json"))profileFiles++;}
            });}
        }
        private void available(){check(!frozen,"Runtime accessed the frozen ResourceManager");}
        @Override public Optional<Resource> getResource(ResourceLocation id){
            available();var file=files.get(id);if(file==null)return Optional.empty();return Optional.of(new Resource(null,()->{
                available();reads++;if(id.getPath().endsWith(".png"))imageReads++;
                if(id.equals(corrupt))return new java.io.ByteArrayInputStream("{\"schema\":0}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
                return Files.newInputStream(file);
            }));
        }
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter){
            available();var result=new TreeMap<ResourceLocation,Resource>();files.keySet().stream().filter(id->id.getPath().startsWith(prefix+"/")).filter(filter).forEach(id->result.put(id,getResource(id).orElseThrow()));return result;
        }
        @Override public Set<String> getNamespaces(){var result=new java.util.HashSet<String>();files.keySet().forEach(id->result.add(id.getNamespace()));return Set.copyOf(result);}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter){var result=new TreeMap<ResourceLocation,List<Resource>>();listResources(prefix,filter).forEach((id,resource)->result.put(id,List.of(resource)));return result;}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
}
