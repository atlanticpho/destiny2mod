package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.DigestOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.IdentityHashMap;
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

/** Complete exported-definition parity and ownership checks; no GL or game bootstrap. */
public final class NativeMuzzleDefinitionsChecks {
    private static final Gson GSON=new Gson();
    private static final String SUFFIX="_muzzle_flash.json";
    private static long checks;
    private static void require(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("muzzle_check",path);}
    private static ResourceLocation profileId(ResourceLocation source){
        String path=source.getPath();return ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring("native/".length(),path.length()-SUFFIX.length()));
    }

    private static final class Resources implements ResourceManager {
        final Path assets;
        final Map<ResourceLocation,Path> definitions;
        final Map<ResourceLocation,List<String>> overrides=new LinkedHashMap<>();
        final Set<ResourceLocation> failingClose=new HashSet<>();
        long lookups,opens,scans,pngOpens;
        boolean deny,brokenDiscovery;
        Resources(Path assets,Map<ResourceLocation,Path> definitions){this.assets=assets;this.definitions=definitions;}
        private void io(){if(deny)throw new AssertionError("resource access after preparation");}
        private Resource text(ResourceLocation location,String value){
            return new Resource(null,()->{io();opens++;return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8)){
                @Override public void close()throws IOException{super.close();if(failingClose.contains(location))throw new IOException("close failure fixture");}
            };});
        }
        private Resource file(Path path){return new Resource(null,()->{io();opens++;if(path.toString().endsWith(".png"))pngOpens++;return Files.newInputStream(path);});}
        @Override public Set<String> getNamespaces(){
            io();return Stream.concat(definitions.keySet().stream(),overrides.keySet().stream()).map(ResourceLocation::getNamespace).collect(java.util.stream.Collectors.toSet());
        }
        @Override public Optional<Resource> getResource(ResourceLocation location){
            io();lookups++;
            var layers=overrides.get(location);if(layers!=null)return layers.isEmpty()?Optional.empty():Optional.of(text(location,layers.getLast()));
            if(assets==null)return Optional.empty();
            var path=assets.resolve(location.getNamespace()).resolve(location.getPath());return Files.isRegularFile(path)?Optional.of(file(path)):Optional.empty();
        }
        @Override public List<Resource> getResourceStack(ResourceLocation location){
            io();lookups++;
            var layers=overrides.get(location);if(layers!=null)return layers.stream().map(value->text(location,value)).toList();
            if(assets==null)return List.of();
            var path=assets.resolve(location.getNamespace()).resolve(location.getPath());return Files.isRegularFile(path)?List.of(file(path)):List.of();
        }
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> predicate){
            io();scans++;if(brokenDiscovery)throw new IllegalStateException("discovery failure fixture");
            var result=new LinkedHashMap<ResourceLocation,Resource>();
            definitions.forEach((key,path)->{if(key.getPath().startsWith(prefix+"/")&&predicate.test(key))result.put(key,file(path));});
            overrides.forEach((key,layers)->{if(key.getPath().startsWith(prefix+"/")&&predicate.test(key)){
                if(layers.isEmpty())result.remove(key);else result.put(key,text(key,layers.getLast()));
            }});
            return result;
        }
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> predicate){
            io();var result=new LinkedHashMap<ResourceLocation,List<Resource>>();
            definitions.forEach((key,path)->{if(key.getPath().startsWith(prefix+"/")&&predicate.test(key))result.put(key,List.of(file(path)));});
            overrides.forEach((key,layers)->{if(key.getPath().startsWith(prefix+"/")&&predicate.test(key))result.put(key,layers.stream().map(value->text(key,value)).toList());});
            return result;
        }
        @Override public Stream<PackResources> listPacks(){io();return Stream.empty();}
    }

    private record Parity(String json,String bits){}
    private static Parity digest(NativeMuzzleFlash.Profile profile)throws Exception{
        // Only the digests survive. No second giant JSON tree/string is built.
        var json=MessageDigest.getInstance("SHA-256");
        try(var writer=new OutputStreamWriter(new DigestOutputStream(OutputStream.nullOutputStream(),json),StandardCharsets.UTF_8)){
            GSON.toJson(profile,writer);
        }
        var bits=MessageDigest.getInstance("SHA-256");
        try(var out=new DataOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(),bits))){
            out.writeInt(Float.floatToRawIntBits(profile.units_per_metre));out.writeInt(profile.layers.length);
            for(var layer:profile.layers){
                for(var field:NativeMuzzleFlash.Layer.class.getFields())if(field.getType()==float.class)out.writeInt(Float.floatToRawIntBits(field.getFloat(layer)));
                floats(out,layer.tile_scale);floats(out,layer.tile_offset);
                for(var texture:new NativeMuzzleFlash.Texture[]{layer.texture,layer.atlas,layer.distortion,layer.palette,layer.palette_input}){
                    out.writeBoolean(texture!=null);if(texture!=null)floats(out,texture.lod);
                }
                out.writeInt(layer.prism_constants==null?-1:layer.prism_constants.size());
                if(layer.prism_constants!=null)for(var key:layer.prism_constants.keySet().stream().sorted().toList()){
                    out.writeUTF(key);floats(out,layer.prism_constants.get(key));
                }
                out.writeInt(layer.aim_steps.length);
                for(var step:layer.aim_steps){out.writeInt(step.length);for(var track:step)track(out,track);}
            }
        }
        return new Parity(HexFormat.of().formatHex(json.digest()),HexFormat.of().formatHex(bits.digest()));
    }
    private static void floats(DataOutputStream out,float[] values)throws IOException{
        out.writeInt(values==null?-1:values.length);if(values!=null)for(float value:values)out.writeInt(Float.floatToRawIntBits(value));
    }
    private static void rows(DataOutputStream out,float[][] values)throws IOException{
        out.writeInt(values==null?-1:values.length);if(values!=null)for(var row:values)floats(out,row);
    }
    private static void track(DataOutputStream out,NativeMuzzleFlash.Track track)throws IOException{
        out.writeInt(Float.floatToRawIntBits(track.lifetime));rows(out,track.samples);rows(out,track.spatial_samples);
        out.writeInt(track.trace_points==null?-1:track.trace_points.length);if(track.trace_points!=null)for(var child:track.trace_points)track(out,child);
    }
    @SuppressWarnings("unchecked") private static Map<ResourceLocation,NativeMuzzleFlash.Profile> profiles(Object prepared)throws Exception{
        var field=prepared.getClass().getDeclaredField("profiles");field.setAccessible(true);return (Map<ResourceLocation,NativeMuzzleFlash.Profile>)field.get(prepared);
    }
    @SuppressWarnings("unchecked") private static Map<ResourceLocation,String> rejected(Object prepared)throws Exception{
        var field=prepared.getClass().getDeclaredField("rejected");field.setAccessible(true);return (Map<ResourceLocation,String>)field.get(prepared);
    }
    private static long counter(Object prepared,String name)throws Exception{
        var field=prepared.getClass().getDeclaredField(name);field.setAccessible(true);return ((Number)field.get(prepared)).longValue();
    }

    private static final class Sharing {
        long trackReferences,curveBytes,expressionReferences;
        final IdentityHashMap<NativeMuzzleFlash.Track,Boolean> tracks=new IdentityHashMap<>();
        final IdentityHashMap<JsonObject,Boolean> expressions=new IdentityHashMap<>();
        void track(NativeMuzzleFlash.Track value){
            trackReferences++;for(var row:value.samples)curveBytes+=4L*row.length;
            if(value.spatial_samples!=null)for(var row:value.spatial_samples)curveBytes+=4L*row.length;
            if(value.trace_points!=null)for(var child:value.trace_points)track(child);
            tracks.put(value,Boolean.TRUE);
        }
        void expression(JsonObject value){expressionReferences++;expressions.put(value,Boolean.TRUE);}
        void profile(NativeMuzzleFlash.Profile profile){
            for(var layer:profile.layers){
                for(var step:layer.aim_steps)for(var value:step)track(value);
                if(layer.prism_uniforms!=null)for(var variation:layer.prism_uniforms)for(var value:variation)expression(value);
                if(layer.trace_noise_uniforms!=null)for(var value:layer.trace_noise_uniforms)expression(value);
            }
        }
    }
    private static void sameBits(float[] expected,float[] actual,String reason){
        require(expected.length==actual.length,reason+" width");
        for(int i=0;i<expected.length;i++)require(Float.floatToRawIntBits(expected[i])==Float.floatToRawIntBits(actual[i]),reason+" lane="+i);
    }
    private static void inputs(JsonElement element,Map<String,Float> inputs){
        if(element.isJsonObject()){
            var object=element.getAsJsonObject();
            if(object.has("op")&&object.has("key")&&Set.of("beam_input","skill_input","projectile_input").contains(object.get("op").getAsString()))inputs.put(object.get("key").getAsString(),.25f);
            for(var entry:object.entrySet())inputs(entry.getValue(),inputs);
        }else if(element.isJsonArray())for(var child:element.getAsJsonArray())inputs(child,inputs);
    }
    private static void independentResults(Sharing shared)throws Exception{
        for(var track:shared.tracks.keySet()){
            float first=track.samples[0][0],last=track.samples[track.samples.length-1][0];
            for(float age:new float[]{first,first+(last-first)*.37f,last}){
                var a=NativeMuzzleFlash.sample(track,age);var expected=a.clone();var b=NativeMuzzleFlash.sample(track,age);
                require(a!=b,"sample callers share a writable result");a[0]=Float.NaN;
                sameBits(expected,b,"other sample result changed");sameBits(expected,NativeMuzzleFlash.sample(track,age),"source curve was modified");
            }
        }
        for(var expression:shared.expressions.keySet()){
            String before=expression.toString();var input=new HashMap<String,Float>();inputs(expression,input);
            var a=NativeParticleUniforms.evaluate(expression,.37f,input);var expected=a.clone();var b=NativeParticleUniforms.evaluate(expression,.37f,input);
            require(a!=b,"uniform callers share a writable result");a[0]=Float.NaN;
            sameBits(expected,b,"other uniform result changed");sameBits(expected,NativeParticleUniforms.evaluate(expression,.37f,input),"source uniform was modified");
            require(before.equals(expression.toString()),"evaluate mutated the shared expression");
        }
    }

    private static Map<ResourceLocation,Path> definitions(Path assets)throws IOException{
        var result=new LinkedHashMap<ResourceLocation,Path>();
        try(var namespaces=Files.list(assets)){
            for(var namespace:namespaces.filter(Files::isDirectory).sorted().toList()){
                var nativeRoot=namespace.resolve("native");if(!Files.isDirectory(nativeRoot))continue;
                try(var paths=Files.walk(nativeRoot)){
                    for(var path:paths.filter(p->p.getFileName().toString().endsWith(SUFFIX)).sorted().toList())
                        result.put(ResourceLocation.fromNamespaceAndPath(namespace.getFileName().toString(),namespace.relativize(path).toString().replace('\\','/')),path);
                }
            }
        }
        return result;
    }

    private static NativeMuzzleFlash.Track simpleTrack(int width,float lifetime){
        var track=new NativeMuzzleFlash.Track();track.lifetime=lifetime;track.samples=new float[2][width];track.samples[1][0]=.5f;return track;
    }
    private static NativeMuzzleFlash.Texture texture(){
        var texture=new NativeMuzzleFlash.Texture();texture.texture="muzzle_check:mask";texture.wrap=new boolean[]{true,true};texture.lod=new float[]{0,0,0,1};
        var mip=new NativeLensRenderer.Texture();mip.texture=texture.texture;texture.mips=new NativeLensRenderer.Texture[]{mip};return texture;
    }
    private static NativeMuzzleFlash.Layer layer(int width,float lifetime){
        var layer=new NativeMuzzleFlash.Layer();layer.texture=texture();layer.view="first";layer.mask_gamma=1;layer.aim_steps=new NativeMuzzleFlash.Track[11][8];
        for(var step:layer.aim_steps)for(int i=0;i<step.length;i++)step[i]=simpleTrack(width,lifetime);return layer;
    }

    private static ResourceLocation png(NativeMuzzleFlash.Texture source){
        var location=ResourceLocation.parse(source.texture);
        return ResourceLocation.fromNamespaceAndPath(location.getNamespace(),"textures/"+location.getPath()+".png");
    }
    /** Independent oracle for the actual bake shader's source samplers. */
    private static void bakedReads(NativeMuzzleFlash.Layer layer,Set<ResourceLocation> out){
        out.add(png(layer.texture));
        if(layer.modulated)out.add(png(layer.palette_input));
        if(layer.palette!=null&&!layer.prism){out.add(png(layer.palette));out.add(png(layer.palette_input));}
        if(layer.prism){out.add(png(layer.atlas));out.add(png(layer.palette));}
        if(layer.distorted_flare){out.add(png(layer.atlas));out.add(png(layer.distortion));}
        if(layer.smoke){out.add(png(layer.atlas));if(layer.smoke_mode==2)out.add(png(layer.distortion));}
    }
    private static String dependencyReads(Map<ResourceLocation,NativeMuzzleFlash.Profile> profiles){
        int hand=0,world=0,trace=0,moving=0,spatial=0;
        for(var entry:profiles.entrySet()){
            var gun=entry.getKey();
            require(NativeWeaponEffectDefinitions.world(gun)==null,"independent muzzle fixture acquired a world-effects profile "+gun);
            var expectedHand=new ArrayList<NativeMuzzleFlash.Layer>();
            var expectedWorld=new ArrayList<NativeMuzzleFlash.Layer>();
            var handDirect=new LinkedHashSet<ResourceLocation>();var worldDirect=new LinkedHashSet<ResourceLocation>();
            var worldMips=new LinkedHashSet<NativeMipTexture.Sampler>();
            for(var layer:entry.getValue().layers){
                // Hand prepare() excludes third-person and source/world families.
                if(!"third".equals(layer.view)&&!layer.axial&&!layer.source_billboard){
                    expectedHand.add(layer);bakedReads(layer,handDirect);hand++;
                }
                // World frame() consumes every third-person layer and only
                // axial/source billboards from the first-person source route.
                boolean first="first".equals(layer.view);
                if(first&&!layer.axial&&!layer.source_billboard)continue;
                world++;
                if(layer.trace_flash_mode!=0){
                    trace++;worldMips.add(NativeMuzzleFlash.sourceSampler(layer.texture));
                    if(layer.trace_flash_mode>=4){
                        if(layer.atlas!=null)worldMips.add(NativeMuzzleFlash.sourceSampler(layer.atlas));
                        if(layer.distortion!=null)worldMips.add(NativeMuzzleFlash.sourceSampler(layer.distortion));
                        if(layer.palette!=null)worldMips.add(NativeMuzzleFlash.sourceSampler(layer.palette));
                    }
                }else if(layer.moving_mask){
                    moving++;worldMips.add(NativeMuzzleFlash.sourceSampler(layer.texture));
                    worldMips.add(NativeMuzzleFlash.sourceSampler(layer.atlas));
                    worldMips.add(NativeMuzzleFlash.sourceSampler(layer.distortion));
                }else{
                    expectedWorld.add(layer);bakedReads(layer,worldDirect);if(layer.spatial)spatial++;
                }
            }
            var actualHand=new ArrayList<NativeMuzzleFlash.Layer>();NativeMuzzleFlash.maskLayers(gun,actualHand::add);
            require(actualHand.equals(expectedHand),"actual hand target filtering differs "+gun);
            var actualHandDirect=new LinkedHashSet<ResourceLocation>();NativeMuzzleFlash.directReads(gun,actualHandDirect::add);
            require(actualHandDirect.equals(handDirect),"actual hand bake source reads differ "+gun);
            var actualWorld=new ArrayList<NativeMuzzleFlash.Layer>();NativeWeaponEffects.maskLayers(gun,actualWorld::add);
            require(actualWorld.equals(expectedWorld),"world bake targets include direct-native layers or omit source layers "+gun);
            var actualWorldDirect=new LinkedHashSet<ResourceLocation>();NativeWeaponEffects.directReads(gun,actualWorldDirect::add);
            require(actualWorldDirect.equals(worldDirect),"actual world muzzle direct reads differ "+gun);
            var actualWorldMips=new LinkedHashSet<NativeMipTexture.Sampler>();NativeWeaponEffects.mipReads(gun,actualWorldMips::add);
            require(actualWorldMips.equals(worldMips),"actual trace/moving-mask sampler reads differ "+gun);
        }
        var absent=new ArrayList<NativeMuzzleFlash.Layer>();NativeMuzzleFlash.maskLayers(id("absent"),absent::add);NativeWeaponEffects.maskLayers(id("absent"),absent::add);
        require(absent.isEmpty(),"absent optional muzzle acquired output targets");
        return " dependency_hand="+hand+" dependency_world="+world+" dependency_trace="+trace+" dependency_moving_mask="+moving+" dependency_spatial="+spatial;
    }
    private static NativeMuzzleFlash.Profile keyFixture(){
        var normal=layer(9,.5f);var signed=layer(9,.5f);for(var step:signed.aim_steps)for(var track:step)track.samples[0][3]=-0f;
        var lifetime=layer(9,.75f);
        var traceA=layer(20,.5f);var traceB=layer(20,.5f);
        for(var layer:List.of(traceA,traceB)){
            layer.trace_flash_mode=2;layer.trace_angle_span=90;layer.source_world_metres=layer.source_billboard=layer.additive=true;
            for(var step:layer.aim_steps)for(var track:step){var child=simpleTrack(20,.5f);child.samples[0][3]=layer==traceA?1:2;track.trace_points=new NativeMuzzleFlash.Track[]{child};}
        }
        var spatialA=layer(15,.5f);var spatialB=layer(15,.5f);
        for(var layer:List.of(spatialA,spatialB)){
            layer.spatial=layer.thermal=layer.axial=layer.view_stretched=true;layer.tile_count=1;layer.tile_scale=new float[]{1,1};layer.tile_offset=new float[]{0,0};layer.angle_span=90;
            for(var step:layer.aim_steps)for(var track:step){track.spatial_samples=new float[1][18];track.spatial_samples[0][3]=layer==spatialA?1:2;}
        }
        normal.prism_uniforms=new JsonObject[][]{{JsonParser.parseString("{\"op\":\"constant\",\"value\":[0.0,0,0,0]}").getAsJsonObject()}};
        signed.prism_uniforms=new JsonObject[][]{{JsonParser.parseString("{\"op\":\"constant\",\"value\":[-0.0,0,0,0]}").getAsJsonObject()}};
        var profile=new NativeMuzzleFlash.Profile();profile.schema=1;profile.units_per_metre=1;
        profile.layers=new NativeMuzzleFlash.Layer[]{normal,signed,lifetime,traceA,traceB,spatialA,spatialB};return profile;
    }
    private static Resources fixtureResources(String json){
        var resources=new Resources(null,Map.of());resources.overrides.put(id("native/nested/fixture"+SUFFIX),List.of(json));resources.overrides.put(id("textures/mask.png"),List.of("unused texture bytes"));return resources;
    }
    private static void publicationEdges(NativeMuzzleDefinitions owner,Field active,Object realPrepared)throws Exception{
        var source=keyFixture();String json=GSON.toJson(source);var resources=fixtureResources(json);
        var first=owner.prepare(resources,InactiveProfiler.INSTANCE);
        require(active.get(null)==realPrepared,"prepare changed active generation");require(rejected(first).isEmpty(),"valid key fixture rejected");
        var a=profiles(first).get(id("nested/fixture"));require(a!=null,"nested profile ID missing");require(digest(source).equals(digest(a)),"key interning changed source values");
        require(a.layers[0].aim_steps[0][0]==a.layers[0].aim_steps[10][7],"identical tracks were not shared");
        require(a.layers[0].aim_steps[0][0]!=a.layers[1].aim_steps[0][0],"signed-zero samples were merged");
        require(a.layers[0].aim_steps[0][0]!=a.layers[2].aim_steps[0][0],"different lifetimes were merged");
        require(a.layers[3].aim_steps[0][0]!=a.layers[4].aim_steps[0][0],"different trace children were merged");
        require(a.layers[5].aim_steps[0][0]!=a.layers[6].aim_steps[0][0],"different spatial samples were merged");
        require(a.layers[0].prism_uniforms[0][0]!=a.layers[1].prism_uniforms[0][0],"distinct signed-zero JSON text was merged");
        owner.apply(first,resources,InactiveProfiler.INSTANCE);
        var second=owner.prepare(resources,InactiveProfiler.INSTANCE);require(active.get(null)==first,"second prepare published early");
        var b=profiles(second).get(id("nested/fixture"));
        require(a!=b&&a.layers[0].aim_steps[0][0]!=b.layers[0].aim_steps[0][0],"track graph escaped its resource generation");
        require(a.layers[0].prism_uniforms[0][0]!=b.layers[0].prism_uniforms[0][0],"expression graph escaped its resource generation");
        owner.apply(second,resources,InactiveProfiler.INSTANCE);require(NativeMuzzleFlash.profile(id("nested/fixture"))==b,"replacement not published");
        require(digest(source).equals(digest(a)),"next generation changed previous graph");

        var optional=new Resources(null,Map.of());String valid="{\"schema\":1,\"units_per_metre\":1,\"layers\":[]}";
        optional.overrides.put(id("native/nested/valid"+SUFFIX),List.of(valid));
        optional.overrides.put(id("native/bad_json"+SUFFIX),List.of("{"));
        optional.overrides.put(id("native/override"+SUFFIX),List.of(valid,"{\"schema\":0,\"units_per_metre\":1,\"layers\":[]}"));
        optional.overrides.put(id("native/missing_texture"+SUFFIX),List.of(json.replace("muzzle_check:mask","muzzle_check:missing")));
        var closeFailure=id("native/close_failure"+SUFFIX);
        optional.overrides.put(closeFailure,List.of(json));optional.failingClose.add(closeFailure);
        optional.overrides.put(id("textures/mask.png"),List.of("unused texture bytes"));
        optional.overrides.put(id("native/ignored.json"),List.of("{"));
        var next=owner.prepare(optional,InactiveProfiler.INSTANCE);
        require(profiles(next).keySet().equals(Set.of(id("nested/valid"))),"optional policy or suffix discovery changed");
        require(rejected(next).keySet().equals(Set.of(id("native/bad_json"+SUFFIX),id("native/override"+SUFFIX),id("native/missing_texture"+SUFFIX),closeFailure)),"rejected resources lack exact diagnostics");
        require(rejected(next).get(closeFailure).contains("close failure fixture"),"valid resource close failure lost its original reason");
        require(counter(next,"uniqueTracks")==0&&counter(next,"uniqueExpressions")==0,"failed close interned an unpublished profile");
        owner.apply(next,optional,InactiveProfiler.INSTANCE);
        require(NativeMuzzleFlash.profile(id("override"))==null,"invalid top override revived lower data");
        require(NativeMuzzleFlash.profile(id("close_failure"))==null,"resource was both rejected and published after close failure");
        require(NativeMuzzleFlash.profile(id("nested/fixture"))==null,"removed profile survived publication");
        resources.brokenDiscovery=true;
        try{owner.prepare(resources,InactiveProfiler.INSTANCE);throw new AssertionError("discovery failure swallowed");}
        catch(IllegalStateException expected){require(expected.getMessage().equals("discovery failure fixture"),"wrong discovery failure");}
        require(active.get(null)==next,"failed discovery destroyed active generation");
    }

    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("NativeMuzzleDefinitionsChecks <src/main/resources/assets>");
        Path assets=Path.of(args[0]);var files=definitions(assets);require(!files.isEmpty(),"no actual muzzle definitions found");
        var expected=new LinkedHashMap<ResourceLocation,Parity>();long sourceBytes=0;
        // The oracle retains only two SHA values per profile, not another full DTO table.
        for(var entry:files.entrySet())try(var reader=Files.newBufferedReader(entry.getValue(),StandardCharsets.UTF_8)){
            sourceBytes+=Files.size(entry.getValue());expected.put(profileId(entry.getKey()),digest(GSON.fromJson(reader,NativeMuzzleFlash.Profile.class)));
        }
        var resources=new Resources(assets,files);var owner=new NativeMuzzleDefinitions();
        var active=NativeMuzzleDefinitions.class.getDeclaredField("current");active.setAccessible(true);Object saved=active.get(null);
        try{
            var prepared=owner.prepare(resources,InactiveProfiler.INSTANCE);require(active.get(null)==saved,"prepare published incomplete data");
            var profiles=profiles(prepared);require(profiles.keySet().equals(expected.keySet()),"actual full source inventory differs");require(rejected(prepared).isEmpty(),"actual exported definitions were rejected");
            for(var entry:expected.entrySet())require(entry.getValue().equals(digest(profiles.get(entry.getKey()))),"full DTO/float-bit parity differs "+entry.getKey());
            try{profiles.clear();throw new AssertionError("prepared table is mutable");}catch(UnsupportedOperationException expectedImmutable){checks++;}
            owner.apply(prepared,resources,InactiveProfiler.INSTANCE);
            long oldLookups=resources.lookups,oldOpens=resources.opens,oldScans=resources.scans;resources.deny=true;
            for(var entry:profiles.entrySet())for(int repeat=0;repeat<8;repeat++)require(NativeMuzzleFlash.profile(entry.getKey())==entry.getValue(),"lookup lost prepared identity");
            require(NativeMuzzleFlash.profile(id("absent"))==null,"absent optional definition changed");
            var dependencies=dependencyReads(profiles);
            require(resources.lookups==oldLookups&&resources.opens==oldOpens&&resources.scans==oldScans,"draw lookup performed IO");require(resources.pngOpens==0,"definition preparation decoded texture data");
            var shared=new Sharing();for(var profile:profiles.values())shared.profile(profile);
            require(shared.tracks.size()<shared.trackReferences,"real source tracks were not shared");require(shared.expressions.size()<shared.expressionReferences,"real source expressions were not shared");
            require(counter(prepared,"uniqueTracks")==shared.tracks.size(),"retained track accounting differs");require(counter(prepared,"uniqueExpressions")==shared.expressions.size(),"retained expression accounting differs");
            require(counter(prepared,"curveBytes")<shared.curveBytes,"curve storage was not reduced");
            independentResults(shared);
            for(var entry:expected.entrySet())require(entry.getValue().equals(digest(profiles.get(entry.getKey()))),"read consumers changed source graph "+entry.getKey());
            publicationEdges(owner,active,prepared);
            System.out.println("NativeMuzzleDefinitionsChecks PASS checks="+checks+" profiles="+profiles.size()+" source_bytes="+sourceBytes+" bitwise_parity=true render_IO=0 original_curve_bytes="+shared.curveBytes+" shared_curve_bytes="+counter(prepared,"curveBytes")+" unique_tracks="+shared.tracks.size()+" unique_expressions="+shared.expressions.size()+dependencies+" optional_policy=true generation_isolation=true actual_GL=false");
        }finally{active.set(null,saved);}
    }
}
