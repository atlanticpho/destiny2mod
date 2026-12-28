package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.lang.reflect.Array;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;

/** Complete actual world/beam DTO parity and reload ownership. No MC or GL bootstrap. */
public final class NativeWeaponEffectDefinitionsChecks {
    private static final Gson GSON=new Gson();
    private static final String WORLD="_world_effects.json",BEAM="_beam_effects.json";
    private static int checks;
    private static void check(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("effect_check",path);}
    private static boolean beam(ResourceLocation source){return source.getPath().endsWith(BEAM);}
    private static ResourceLocation profileId(ResourceLocation source){
        String path=source.getPath(),suffix=beam(source)?BEAM:WORLD;
        return ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring("native/".length(),path.length()-suffix.length()));
    }
    private static final class Resources implements ResourceManager {
        final Path assets;
        final Map<ResourceLocation,Path> files;
        final Map<ResourceLocation,List<String>> overrides=new LinkedHashMap<>();
        final Set<ResourceLocation> failingClose=new HashSet<>();
        final Map<ResourceLocation,Error> errors=new LinkedHashMap<>();
        long opens,lookups,scans,pngOpens;
        boolean deny,brokenDiscovery;
        Resources(Path assets,Map<ResourceLocation,Path> files){this.assets=assets;this.files=files;}
        private void io(){if(deny)throw new AssertionError("lookup reopened a prepared resource");}
        private Resource text(ResourceLocation location,String value){return new Resource(null,()->{
            io();opens++;var error=errors.get(location);if(error!=null)throw error;
            return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8)){
                @Override public void close()throws IOException{super.close();if(failingClose.contains(location))throw new IOException("reader close fixture");}
            };
        });}
        private Resource file(Path path){return new Resource(null,()->{
            io();opens++;if(path.toString().endsWith(".png"))pngOpens++;return Files.newInputStream(path);
        });}
        @Override public Optional<Resource> getResource(ResourceLocation location){
            io();lookups++;var override=overrides.get(location);
            if(override!=null)return override.isEmpty()?Optional.empty():Optional.of(text(location,override.getLast()));
            if(assets==null)return Optional.empty();
            var path=assets.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(file(path)):Optional.empty();
        }
        @Override public List<Resource> getResourceStack(ResourceLocation location){
            io();var override=overrides.get(location);
            if(override!=null)return override.stream().map(value->text(location,value)).toList();
            return getResource(location).map(List::of).orElse(List.of());
        }
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter){
            io();scans++;if(brokenDiscovery)throw new IllegalStateException("discovery fixture");
            var result=new LinkedHashMap<ResourceLocation,Resource>();
            files.forEach((key,path)->{if(key.getPath().startsWith(prefix+"/")&&filter.test(key))result.put(key,file(path));});
            overrides.forEach((key,layers)->{if(key.getPath().startsWith(prefix+"/")&&filter.test(key)){
                if(layers.isEmpty())result.remove(key);else result.put(key,text(key,layers.getLast()));
            }});
            return result;
        }
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter){throw new AssertionError("owner must not revive lower-priority resources");}
        @Override public Set<String> getNamespaces(){io();return Set.of("effect_check");}
        @Override public Stream<PackResources> listPacks(){io();return Stream.empty();}
    }
    @SuppressWarnings("unchecked") private static <T> Map<ResourceLocation,T> table(NativeWeaponEffectDefinitions.Prepared prepared,String field)throws Exception{
        var member=prepared.getClass().getDeclaredField(field);member.setAccessible(true);return (Map<ResourceLocation,T>)member.get(prepared);
    }
    private record Parity(String dto,String bits){}
    private static Parity digest(Object value)throws Exception{
        var json=MessageDigest.getInstance("SHA-256");
        try(var writer=new OutputStreamWriter(new DigestOutputStream(OutputStream.nullOutputStream(),json),StandardCharsets.UTF_8)){GSON.toJson(value,writer);}
        var bits=MessageDigest.getInstance("SHA-256");
        try(var out=new DataOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(),bits))){bits(out,value);}
        return new Parity(HexFormat.of().formatHex(json.digest()),HexFormat.of().formatHex(bits.digest()));
    }
    private static void text(DataOutputStream out,String value)throws IOException{
        byte[] bytes=value.getBytes(StandardCharsets.UTF_8);out.writeInt(bytes.length);out.write(bytes);
    }
    private static void bits(DataOutputStream out,Object value)throws Exception{
        out.writeBoolean(value!=null);if(value==null)return;
        if(value instanceof Float number){out.writeInt(Float.floatToRawIntBits(number));return;}
        if(value instanceof Double number){out.writeLong(Double.doubleToRawLongBits(number));return;}
        if(value instanceof Number number){out.writeLong(number.longValue());return;}
        if(value instanceof Boolean flag){out.writeBoolean(flag);return;}
        if(value instanceof String string){text(out,string);return;}
        if(value instanceof JsonElement json){text(out,json.toString());return;}
        if(value.getClass().isArray()){
            int length=Array.getLength(value);out.writeInt(length);
            for(int i=0;i<length;i++)bits(out,Array.get(value,i));return;
        }
        if(value instanceof Map<?,?> map){
            out.writeInt(map.size());
            for(var key:map.keySet().stream().map(Object::toString).sorted().toList()){text(out,key);bits(out,map.get(key));}return;
        }
        var fields=Arrays.stream(value.getClass().getFields()).filter(field->!Modifier.isStatic(field.getModifiers())&&!Modifier.isTransient(field.getModifiers()))
            .sorted(java.util.Comparator.comparing(java.lang.reflect.Field::getName)).toList();
        out.writeInt(fields.size());for(var field:fields){text(out,field.getName());bits(out,field.get(value));}
    }
    private static Map<ResourceLocation,Path> definitions(Path assets)throws IOException{
        var files=new LinkedHashMap<ResourceLocation,Path>();
        try(var paths=Files.walk(assets)){
            paths.filter(Files::isRegularFile).filter(path->path.toString().endsWith(WORLD)||path.toString().endsWith(BEAM)).sorted().forEach(path->{
                var relative=assets.relativize(path);String location=relative.subpath(1,relative.getNameCount()).toString().replace('\\','/');
                if(location.startsWith("native/"))files.put(ResourceLocation.fromNamespaceAndPath(relative.getName(0).toString(),location),path);
            });
        }
        return files;
    }
    private static String world(){return "{\"schema\":1,\"units_per_metre\":1,\"smoke\":[],\"casings\":[],\"physics\":{}}";}
    private static JsonObject smoke(){
        var profile=JsonParser.parseString(world()).getAsJsonObject();var layer=new JsonObject();
        layer.addProperty("smoke",true);layer.addProperty("tile_count",1);layer.addProperty("smoke_mode",0);
        layer.add("tile_scale",JsonParser.parseString("[1,1]"));layer.add("tile_offset",JsonParser.parseString("[0,0]"));
        layer.add("texture",JsonParser.parseString("{\"texture\":\"effect_check:smoke\"}"));layer.add("atlas",JsonParser.parseString("{\"texture\":\"effect_check:atlas\"}"));
        var aim=new JsonArray();
        for(int i=0;i<11;i++){var variants=new JsonArray();for(int j=0;j<8;j++)variants.add(JsonParser.parseString("{\"lifetime\":1,\"samples\":[[0,0,0,0,0,0,0,0,0,0],[1,0,0,0,0,0,0,0,0,0]]}"));aim.add(variants);}
        layer.add("aim_steps",aim);profile.getAsJsonArray("smoke").add(layer);return profile;
    }
    private static String beam(){
        var profile=JsonParser.parseString("{\"schema\":1,\"source\":\"weapon_owned_firing_beam\",\"source_components\":{\"actual\":1},\"units_per_metre\":1,\"refresh_timeout_seconds\":0.1,\"layers\":[{\"mode\":0,\"source_record_vec4s\":4,\"perspective\":\"first_person\",\"mask_mix\":1}]} ").getAsJsonObject();
        var layer=profile.getAsJsonArray("layers").get(0).getAsJsonObject();
        layer.add("texture",JsonParser.parseString("{\"texture\":\"effect_check:beam\",\"mips\":[{\"texture\":\"effect_check:beam\"}],\"lod\":[0,0,0,1],\"wrap\":[false,false]}"));
        var expressions=new JsonObject();for(var name:List.of("uv","width","color","mask_bias","mask_gain","intensity"))
            expressions.add(name,JsonParser.parseString("{\"op\":\"constant\",\"value\":[1,1,1,1]}"));
        layer.add("expressions",expressions);return profile.toString();
    }
    private static void rejectsWorld(JsonObject value,String reason){
        try{NativeWeaponEffectDefinitions.readWorld(new StringReader(value.toString()),new Resources(null,Map.of()));throw new AssertionError("accepted "+reason);}
        catch(IllegalArgumentException expected){checks++;}
    }
    private static void validationAndPublication(NativeWeaponEffectDefinitions owner,Object active)throws Exception{
        var resources=new Resources(null,Map.of());
        resources.overrides.put(id("textures/beam.png"),List.of("not decoded"));
        var validSmoke=smoke();NativeWeaponEffectDefinitions.readWorld(new StringReader(validSmoke.toString()),resources);checks++;
        var invalid=validSmoke.deepCopy();invalid.addProperty("schema",2);rejectsWorld(invalid,"world schema");
        invalid=validSmoke.deepCopy();invalid.getAsJsonArray("smoke").get(0).getAsJsonObject().addProperty("smoke_mode",3);rejectsWorld(invalid,"world smoke material");
        invalid=validSmoke.deepCopy();invalid.getAsJsonArray("smoke").get(0).getAsJsonObject().getAsJsonArray("aim_steps").remove(0);rejectsWorld(invalid,"world aim steps");
        invalid=validSmoke.deepCopy();invalid.getAsJsonArray("smoke").get(0).getAsJsonObject().getAsJsonArray("aim_steps").get(0).getAsJsonArray().remove(0);rejectsWorld(invalid,"world variants");
        var validBeam=NativeWeaponEffectDefinitions.readBeam(new StringReader(beam()),resources,id("beam"));
        check(validBeam.layers[0].uniformPlans.length==1&&validBeam.layers[0].uniformPlans[0]!=null,"original beam derived plans were not prepared");
        var missing=new Resources(null,Map.of());
        try{NativeWeaponEffectDefinitions.readBeam(new StringReader(beam()),missing,id("beam"));throw new AssertionError("missing source mip was accepted");}
        catch(IllegalArgumentException expected){check(expected.getMessage().startsWith("Missing original beam mip"),"beam original missing-mip failure changed");}
        var worldSource=id("native/test_world_effects.json");var beamSource=id("native/test_beam_effects.json");
        resources.overrides.put(worldSource,List.of(world(),"{\"schema\":2}"));
        resources.overrides.put(beamSource,List.of(beam()));resources.failingClose.add(beamSource);
        var rejected=owner.prepare(resources,InactiveProfiler.INSTANCE);
        check(table(rejected,"worlds").isEmpty()&&table(rejected,"beams").isEmpty(),"invalid override or failed reader close published a definition");
        check(table(rejected,"rejected").keySet().equals(Set.of(worldSource,beamSource)),"original optional rejection boundary changed");
        check(NativeWeaponEffectDefinitions.world(id("absent"))==null,"missing optional profile is not null");
        var originalError=new AssertionError("fatal original resource failure");resources.errors.put(worldSource,originalError);
        try{owner.prepare(resources,InactiveProfiler.INSTANCE);throw new AssertionError("resource Error was swallowed");}
        catch(AssertionError failure){check(failure==originalError,"original Error identity changed");}
        resources.errors.clear();resources.failingClose.clear();resources.overrides.put(worldSource,List.of(world()));
        var aliasedBeam=JsonParser.parseString(beam()).getAsJsonObject();
        var beamLayer=aliasedBeam.getAsJsonArray("layers").get(0).getAsJsonObject();
        var unrelatedPrimary=beamLayer.getAsJsonObject("texture").deepCopy();
        unrelatedPrimary.addProperty("texture","effect_check:unused_primary");
        unrelatedPrimary.getAsJsonArray("mips").get(0).getAsJsonObject().addProperty("texture","effect_check:unused_primary");
        var slots=new JsonArray();slots.add(unrelatedPrimary);beamLayer.add("textures",slots);
        resources.overrides.put(id("textures/unused_primary.png"),List.of("not decoded"));
        resources.overrides.put(beamSource,List.of(aliasedBeam.toString()));
        var prepared=owner.prepare(resources,InactiveProfiler.INSTANCE);long oldGeneration=NativeWeaponEffectDefinitions.generation();
        var currentField=NativeWeaponEffectDefinitions.class.getDeclaredField("current");currentField.setAccessible(true);
        check(currentField.get(null)==active,"prepare replaced the active resource generation");
        owner.apply(prepared,resources,InactiveProfiler.INSTANCE);
        check(NativeWeaponEffectDefinitions.generation()==oldGeneration+1,"one publication did not advance exactly one generation");
        var oldWorld=NativeWeaponEffectDefinitions.world(id("test"));var oldBeam=NativeWeaponEffectDefinitions.beam(id("test"));
        check(oldWorld!=null&&oldBeam!=null,"published world and beam tables were not visible together");
        var primaryDependencies=new LinkedHashSet<NativeMipTexture.Sampler>();resources.deny=true;
        NativeBeamEffects.mipReads(id("test"),primaryDependencies::add);resources.deny=false;
        check(primaryDependencies.equals(Set.of(NativeMuzzleFlash.sourceSampler(oldBeam.layers[0].texture))),"beam primary must replace textures[0] rather than preload an unused slot");
        oldBeam.layers[0].uniformPlans[0].begin(1,.5f,.2f,3);
        var value=oldBeam.layers[0].uniformPlans[0].value(NativeBeamUniforms.UV,.5f);value[0]=9;
        var next=owner.prepare(resources,InactiveProfiler.INSTANCE);
        check(NativeWeaponEffectDefinitions.world(id("test"))==oldWorld&&NativeWeaponEffectDefinitions.beam(id("test"))==oldBeam,"pending reload changed the active table");
        var nextBeam=NativeWeaponEffectDefinitionsChecks.<NativeBeamEffects.Profile>table(next,"beams").get(id("test"));
        check(nextBeam!=oldBeam&&nextBeam.layers[0].uniformPlans[0]!=oldBeam.layers[0].uniformPlans[0],"new generation borrowed the previous beam runtime plan");
        nextBeam.layers[0].uniformPlans[0].begin(1,.5f,.2f,3);
        check(nextBeam.layers[0].uniformPlans[0].value(NativeBeamUniforms.UV,.5f)[0]==1,"previous generation runtime output contaminated the new source plan");
        owner.apply(next,resources,InactiveProfiler.INSTANCE);
        check(NativeWeaponEffectDefinitions.world(id("test"))!=oldWorld&&NativeWeaponEffectDefinitions.beam(id("test"))==nextBeam,"reload retained an old DTO");
        var empty=new Resources(null,Map.of());var removed=owner.prepare(empty,InactiveProfiler.INSTANCE);owner.apply(removed,empty,InactiveProfiler.INSTANCE);
        check(NativeWeaponEffectDefinitions.world(id("test"))==null&&NativeWeaponEffectDefinitions.beam(id("test"))==null,"removed resources survived into a new generation");
        var saved=currentField.get(null);empty.brokenDiscovery=true;
        try{owner.prepare(empty,InactiveProfiler.INSTANCE);throw new AssertionError("discovery failure was swallowed");}
        catch(IllegalStateException expected){check(expected.getMessage().equals("discovery fixture"),"wrong discovery failure");}
        check(currentField.get(null)==saved,"failed prepare changed active generation");
    }
    private static void dependencies(Map<ResourceLocation,NativeWeaponEffects.Profile> worlds,
                                     Map<ResourceLocation,NativeBeamEffects.Profile> beams){
        worlds.forEach((gun,profile)->{
            var expected=new LinkedHashSet<ResourceLocation>();
            for(var layer:profile.smoke){
                expected.add(NativeMuzzleFlash.directLocation(layer.texture));
                expected.add(NativeMuzzleFlash.directLocation(layer.atlas));
                if(layer.smoke_mode==2)expected.add(NativeMuzzleFlash.directLocation(layer.distortion));
            }
            for(var casing:profile.casings)expected.add(NativeMuzzleFlash.directLocation(casing.texture));
            var actual=new LinkedHashSet<ResourceLocation>();NativeWeaponEffects.directReads(gun,actual::add);
            check(actual.equals(expected),"actual world smoke/casing direct dependencies differ "+gun);
            var samplers=new LinkedHashSet<NativeMipTexture.Sampler>();NativeWeaponEffects.mipReads(gun,samplers::add);
            check(samplers.isEmpty(),"ordinary world smoke/casing invented native samplers "+gun);
            var masks=new LinkedHashSet<NativeMuzzleFlash.Layer>();NativeWeaponEffects.maskLayers(gun,masks::add);
            check(masks.equals(new LinkedHashSet<>(Arrays.asList(profile.smoke))),"all actual world smoke targets selected "+gun);
        });
        beams.forEach((gun,profile)->{
            var expected=new LinkedHashSet<NativeMipTexture.Sampler>();
            for(var layer:profile.layers){
                expected.add(NativeMuzzleFlash.sourceSampler(layer.texture));
                int slots=switch(layer.mode){case 0->1;case 1->2;case 2,3->3;case 4->4;default->throw new AssertionError(layer.mode);};
                for(int i=1;i<slots;i++)expected.add(NativeMuzzleFlash.sourceSampler(layer.textures[i]));
            }
            if(profile.field_model!=null){
                for(var texture:profile.field_model.textures)expected.add(NativeMuzzleFlash.sourceSampler(texture));
                if(profile.field_model.secondary!=null)for(var work:profile.field_model.secondary)
                    for(var texture:work.textures)expected.add(NativeMuzzleFlash.sourceSampler(texture));
            }
            var actual=new LinkedHashSet<NativeMipTexture.Sampler>();NativeBeamEffects.mipReads(gun,actual::add);
            check(actual.equals(expected),"actual beam sampler slots differ "+gun);
        });
        var absent=new LinkedHashSet<ResourceLocation>();NativeWeaponEffects.directReads(id("absent"),absent::add);
        var absentMips=new LinkedHashSet<NativeMipTexture.Sampler>();NativeBeamEffects.mipReads(id("absent"),absentMips::add);
        check(absent.isEmpty()&&absentMips.isEmpty(),"absent optional effects acquired dependencies");
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("NativeWeaponEffectDefinitionsChecks <src/main/resources/assets>");
        Path assets=Path.of(args[0]);var files=definitions(assets);check(!files.isEmpty(),"no actual world/beam source definitions");
        var expected=new LinkedHashMap<ResourceLocation,Parity>();long bytes=0;
        for(var entry:files.entrySet())try(var reader=Files.newBufferedReader(entry.getValue(),StandardCharsets.UTF_8)){
            bytes+=Files.size(entry.getValue());Object profile=beam(entry.getKey())
                ?GSON.fromJson(reader,NativeBeamEffects.Profile.class):GSON.fromJson(reader,NativeWeaponEffects.Profile.class);
            expected.put(entry.getKey(),digest(profile));
        }
        var resources=new Resources(assets,files);var owner=new NativeWeaponEffectDefinitions();
        var active=NativeWeaponEffectDefinitions.class.getDeclaredField("current");active.setAccessible(true);Object saved=active.get(null);
        try{
            var prepared=owner.prepare(resources,InactiveProfiler.INSTANCE);
            Map<ResourceLocation,NativeWeaponEffects.Profile> worlds=table(prepared,"worlds");Map<ResourceLocation,NativeBeamEffects.Profile> beams=table(prepared,"beams");
            check(table(prepared,"rejected").isEmpty(),"actual source profile rejected");
            check(worlds.size()+beams.size()==files.size(),"actual full source inventory differs");
            for(var entry:expected.entrySet()){
                var key=profileId(entry.getKey());Object actual=beam(entry.getKey())?beams.get(key):worlds.get(key);
                check(entry.getValue().equals(digest(actual)),"full DTO/float-bit source parity differs "+entry.getKey());
            }
            for(var profile:beams.values())for(var layer:profile.layers){
                check(layer.uniformPlans.length==(layer.expression_variants==null?1:8),"real source variation plans differ");
            }
            try{worlds.clear();throw new AssertionError("world table mutable");}catch(UnsupportedOperationException expectedImmutable){checks++;}
            try{beams.clear();throw new AssertionError("beam table mutable");}catch(UnsupportedOperationException expectedImmutable){checks++;}
            check(active.get(null)==saved,"complete prepare published prematurely");owner.apply(prepared,resources,InactiveProfiler.INSTANCE);
            long opens=resources.opens,lookups=resources.lookups,scans=resources.scans;resources.deny=true;
            for(int repeat=0;repeat<8;repeat++){
                worlds.forEach((key,value)->check(NativeWeaponEffectDefinitions.world(key)==value,"world lookup replaced prepared identity"));
                beams.forEach((key,value)->check(NativeWeaponEffectDefinitions.beam(key)==value,"beam lookup replaced prepared identity"));
                check(NativeWeaponEffectDefinitions.world(id("absent"))==null&&NativeWeaponEffectDefinitions.beam(null)==null,"missing optional lookup changed");
            }
            dependencies(worlds,beams);
            check(resources.opens==opens&&resources.lookups==lookups&&resources.scans==scans,"render profile lookup performed I/O");
            check(resources.pngOpens==0,"definition preparation decoded a texture");
            validationAndPublication(owner,active.get(null));
            System.out.println("NativeWeaponEffectDefinitionsChecks PASS checks="+checks+" world="+worlds.size()+" beam="+beams.size()+" source_bytes="+bytes+" full_DTO_bitwise_parity=true render_IO=0 optional_policy=true generation_isolation=true actual_GL=false");
        }finally{active.set(null,saved);}
    }
}
