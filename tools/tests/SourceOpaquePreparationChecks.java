package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;

/** Real declaration/CPU image ownership checks. GPU MRT commit and server
 * ownership delivery are covered by the unified client, not simulated here. */
public final class SourceOpaquePreparationChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("unlisted_opaque",path);}
    private static final class Resources implements ResourceManager {
        final Map<ResourceLocation,Integer> opened=new LinkedHashMap<>();
        final Path assets;final Map<ResourceLocation,byte[]> overrides=new LinkedHashMap<>();int opens,lookups,scans;
        Resources(Path assets){this.assets=assets;}
        public Optional<Resource> getResource(ResourceLocation id){
            lookups++;
            byte[] data=overrides.get(id);var file=assets.resolve(id.getNamespace()).resolve(id.getPath());
            if(data==null&&!Files.isRegularFile(file))return Optional.empty();
            byte[] explicit=data;
            return Optional.of(new Resource(null,()->{opens++;opened.merge(id,1,Integer::sum);return explicit==null?Files.newInputStream(file):new ByteArrayInputStream(explicit);}));
        }
        public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElse(List.of());}
        public Set<String> getNamespaces(){return Set.of("unlisted_opaque","destiny2_gunpack","destiny2mod");}
        public Map<ResourceLocation,Resource> listResources(String path,Predicate<ResourceLocation> predicate){
            if(path.isEmpty())throw new IllegalArgumentException("Empty resource directory is unsupported by PathPackResources");
            scans++;var result=new LinkedHashMap<ResourceLocation,Resource>();
            try(var files=Files.walk(assets)){
                files.filter(Files::isRegularFile).map(file->location(assets,file)).filter(java.util.Objects::nonNull).filter(id->id.getPath().startsWith(path+"/")&&predicate.test(id)).forEach(id->getResource(id).ifPresent(resource->result.put(id,resource)));
            }catch(IOException failure){throw new java.io.UncheckedIOException(failure);}
            overrides.keySet().stream().filter(id->id.getPath().startsWith(path+"/")&&predicate.test(id)).forEach(id->getResource(id).ifPresent(resource->result.put(id,resource)));
            return result;
        }
        public Map<ResourceLocation,List<Resource>> listResourceStacks(String path,Predicate<ResourceLocation> predicate){
            var result=new LinkedHashMap<ResourceLocation,List<Resource>>();listResources(path,predicate).forEach((id,resource)->result.put(id,List.of(resource)));return result;
        }
        public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static ResourceLocation location(Path assets,Path file){
        var relative=assets.relativize(file);return ResourceLocation.tryBuild(relative.getName(0).toString(),relative.subpath(1,relative.getNameCount()).toString().replace('\\','/'));
    }
    private static int actualDefinitions(Path assets,Resources resources)throws Exception{
        var initial=SourceOpaqueFallback.INSTANCE.prepare(resources,null);
        SourceOpaqueFallback.INSTANCE.apply(initial,resources,null);
        int count=0;
        try(var files=Files.walk(assets)){
            for(var file:files.filter(Files::isRegularFile).filter(f->f.toString().endsWith(".opaque_fallback.json")).sorted().toList()){
                var metadata=location(assets,file);if(metadata==null)continue;var base=metadata.withPath(metadata.getPath().replace(".opaque_fallback.json",".png"));
                var raw=JsonParser.parseString(Files.readString(file)).getAsJsonObject();var definition=SourceOpaqueFallback.resolve(base);
                check(definition.base().equals(base)&&definition.fallback().equals(ResourceLocation.parse(raw.get("texture").getAsString())),"Actual fallback identity "+base);
                check(definition.metadataPresent()&&definition.merged()==raw.get("merged_into_main").getAsBoolean(),"Actual metadata flags "+base);
                check(definition.charts().size()==raw.getAsJsonArray("layers").size(),"Actual complete chart coverage "+base);
                for(var row:raw.getAsJsonArray("layers")){
                    var layer=row.getAsJsonObject();var rect=layer.getAsJsonArray("rect");var chart=definition.charts().get(layer.get("material").getAsString());
                    check(chart!=null&&chart.x()==rect.get(0).getAsInt()&&chart.y()==rect.get(1).getAsInt()&&chart.width()==rect.get(2).getAsInt()&&chart.height()==rect.get(3).getAsInt(),"Actual source rect "+base);
                    var copy=chart.rect();copy[0]++;check(chart.rect()[0]==chart.x(),"Chart array accessor owns its copy");
                }
                try{definition.charts().clear();throw new AssertionError("Mutable chart definition");}catch(UnsupportedOperationException expected){checks++;}
                int reads=resources.opens,lookups=resources.lookups;
                check(SourceOpaqueFallback.resolve(base)==definition&&resources.opens==reads&&resources.lookups==lookups,"Published selection performs no resource lookup or I/O");count++;
            }
        }
        check(initial.size()==count,"Every fallback declaration is discovered at reload");
        var newBase=id("textures/new_unlisted.png");var meta=newBase.withPath("textures/new_unlisted.opaque_fallback.json");
        resources.overrides.put(newBase,new byte[0]);resources.overrides.put(meta,("{\"schema\":1,\"texture\":\""+newBase+"\",\"merged_into_main\":true,\"layers\":[{\"material\":\"NEW_SOURCE_MATERIAL\",\"rect\":[3,5,7,11]}]}").getBytes(StandardCharsets.UTF_8));
        var prepared=SourceOpaqueFallback.INSTANCE.prepare(resources,null);
        check(!SourceOpaqueFallback.resolve(newBase).metadataPresent(),"Prepared generation is not visible before apply");
        SourceOpaqueFallback.INSTANCE.apply(prepared,resources,null);var added=SourceOpaqueFallback.resolve(newBase);
        check(added.charts().get("NEW_SOURCE_MATERIAL").width()==7,"New namespace declaration needs no Java resource list");
        GunSurfaceProfiles.clear();check(SourceOpaqueFallback.resolve(newBase)==added,"Clearing skin/runtime selection preserves static fallback declarations");
        int reads=resources.opens,lookups=resources.lookups;var missing=SourceOpaqueFallback.resolve(id("textures/no_optional_metadata.png"));
        check(!missing.metadataPresent()&&missing.base().equals(missing.fallback())&&missing.charts().isEmpty(),"Absent metadata is an ordinary identity value");
        check(resources.opens==reads&&resources.lookups==lookups,"Absent metadata starts no resource task");
        var invalid=id("textures/invalid.png");var invalidMetadata=invalid.withPath("textures/invalid.opaque_fallback.json");
        resources.overrides.put(invalidMetadata,"{\"schema\":9}".getBytes(StandardCharsets.UTF_8));
        try{SourceOpaqueFallback.INSTANCE.prepare(resources,null);throw new AssertionError("Invalid present metadata accepted");}catch(IllegalArgumentException expected){checks++;}
        check(SourceOpaqueFallback.resolve(newBase)==added,"Failed preparation leaves published generation intact");
        resources.overrides.remove(invalidMetadata);resources.overrides.remove(meta);
        SourceOpaqueFallback.INSTANCE.apply(SourceOpaqueFallback.INSTANCE.prepare(resources,null),resources,null);
        check(!SourceOpaqueFallback.resolve(newBase).metadataPresent(),"Removed declarations disappear at the next reload");
        return count;
    }
    private static int surfaceDefinitions(Resources resources){
        var prepared=GunSurfaceProfiles.INSTANCE.prepare(resources,null);GunSurfaceProfiles.INSTANCE.apply(prepared,resources,null);
        check(!prepared.isEmpty(),"Actual surface declarations discovered");
        var sunshot=ResourceLocation.parse("destiny2mod:class_weapons/sunshot_color.png");var profile=prepared.get(sunshot);
        check(profile!=null&&profile.aimOnlyBones().contains("bone3"),"Class preview surfaces share the reload lifecycle");
        var fire=profile.states().get("firing").emission();var powered=profile.states().get("powered").emission();
        check(fire.at(99).equals(fire.textures().getLast()),"Nonlooping source animation holds its last frame");
        check(powered.at(powered.textures().size()+1).equals(powered.textures().get(1)),"Looping source animation wraps");
        check(profile.states().get("sight").emission().at(3).equals(profile.states().get("sight").emission().textures().get(1)),"Source frame_ticks is preserved");
        int reads=resources.opens,lookups=resources.lookups;
        var dependencies=GunSurfaceProfiles.dependencies(sunshot);GunSurfaceProfiles.clear();
        check(dependencies.equals(GunSurfaceProfiles.dependencies(sunshot)),"Runtime clear preserves resource-owned surface frames");
        check(resources.opens==reads&&resources.lookups==lookups,"Surface lookup and dependencies perform no resource I/O");
        var base=id("class_weapons/unlisted/path/new_surface.png");var texture=id("class_weapons/unlisted/path/actual_emission.png");var metadata=base.withPath("class_weapons/unlisted/path/new_surface.surface.json");
        resources.overrides.put(texture,new byte[0]);resources.overrides.put(metadata,("{\"idle\":{\"emission\":\""+texture+"\"}}").getBytes(StandardCharsets.UTF_8));
        var next=GunSurfaceProfiles.INSTANCE.prepare(resources,null);
        check(!GunSurfaceProfiles.dependencies(base).emissions().contains(texture),"New surface is unpublished during preparation");
        GunSurfaceProfiles.INSTANCE.apply(next,resources,null);
        check(GunSurfaceProfiles.dependencies(base).emissions().contains(texture),"Surface discovery accepts new namespaces and paths");
        resources.overrides.remove(metadata);GunSurfaceProfiles.INSTANCE.apply(GunSurfaceProfiles.INSTANCE.prepare(resources,null),resources,null);
        check(GunSurfaceProfiles.dependencies(base).emissions().isEmpty(),"Removed surface declaration cannot survive reload");
        return prepared.size();
    }
    private static void derivedRetirement()throws Exception{
        var base=ResourceLocation.parse("destiny2mod:class_weapons/sunshot_color.png");
        var color=id("dynamic/shared_color");var firstEmission=id("dynamic/first_emission");var secondEmission=id("dynamic/second_emission");
        var key=new ClientSkinManager.Key(new ClientSkinManager.Request(base,id("geometry/preview"),"lifecycle_fixture"),"same_source",ClientSkinManager.CACHE_VERSION);
        var first=new ClientSkinManager.MaterialSet(key,color,null,null,null,null,firstEmission,null,null,null,false,Set.of());
        var second=new ClientSkinManager.MaterialSet(key,color,null,null,null,null,secondEmission,null,null,null,false,Set.of());
        var field=GunSurfaceProfiles.class.getDeclaredField("derived");field.setAccessible(true);var cache=(Map<?,?>)field.get(null);
        try{
            check(ClientSkinManager.publish(first,ClientSkinManager.generation()),"First exact material generation published");
            check(GunSurfaceProfiles.dependencies(color).emissions().contains(firstEmission)&&cache.containsKey(color),"Generated surface follows its actual material");
            check(ClientSkinManager.publish(second,ClientSkinManager.generation()),"Replacement with the same color identity published");
            check(!cache.containsKey(color),"Replacing a MaterialSet retires its derived surface even when color is unchanged");
            var dependencies=GunSurfaceProfiles.dependencies(color);
            check(dependencies.emissions().contains(secondEmission)&&!dependencies.emissions().contains(firstEmission),"Same-color replacement cannot return an old derived profile");
            ClientSkinManager.discard(first);
            check(ClientSkinManager.get(key.request())==second&&cache.containsKey(color),"Retiring an older same-key set preserves the new selection and derived view");
            ClientSkinManager.discard(second);
            check(!cache.containsKey(color),"Material retirement releases its generated surface view");
        }finally{ClientSkinManager.discard(first);ClientSkinManager.discard(second);}
    }
    private static boolean originalSupport(NativeLensRenderer.Layer l){return l.source_opaque&&"d2_lens_gear_pattern_v1".equals(l.program)&&((l.gear_variant>=31&&l.gear_variant<=34&&l.bones.length==1)||(l.gear_variant==87&&l.bones.length>0));}
    private static void originalTexture(NativeLensRenderer.Texture texture,List<ResourceLocation> direct,List<NativeMipTexture.Sampler> mips){
        if(texture.mips==null||texture.mips.length<2)direct.add(NativeLensTextureReads.texture(texture));else mips.add(NativeMipTexture.sampled(texture));
    }
    private static int producerClosure(Path assets)throws Exception{
        int layers=0;var gson=new Gson();
        try(var files=Files.walk(assets)){
            for(var path:files.filter(Files::isRegularFile).filter(f->f.toString().endsWith("_lens.json")).sorted().toList()){
                var profile=gson.fromJson(Files.readString(path),NativeLensRenderer.Profile.class);var expectedDirect=new ArrayList<ResourceLocation>();var expectedMips=new ArrayList<NativeMipTexture.Sampler>();
                for(var l:profile.layers)if(originalSupport(l)){
                    layers++;originalTexture(l.mask,expectedDirect,expectedMips);
                    if(l.flow_textures!=null)for(int i=0;i<3;i++)originalTexture(l.flow_textures[i],expectedDirect,expectedMips);
                    if(l.gear_variant!=31&&l.normal!=null)originalTexture(l.normal,expectedDirect,expectedMips);
                    if(l.gear_variant!=31&&l.gstack!=null)originalTexture(l.gstack,expectedDirect,expectedMips);
                    if(l.pattern_aux!=null)originalTexture(l.pattern_aux,expectedDirect,expectedMips);
                    if(l.gear_variant==87)for(var t:l.pattern_textures)originalTexture(t,expectedDirect,expectedMips);
                }
                var identity=new SourceOpaqueFallback.Identity(id("textures/factory.png"),id("textures/factory.png"),id("textures/source.png"),id("geo/new.json"),profile,ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,null,true);
                var direct=new ArrayList<ResourceLocation>();var mips=new ArrayList<NativeMipTexture.Sampler>();
                SourceOpaquePbrAtlas.producerDirectReads(identity,direct::add);SourceOpaquePbrAtlas.producerMipReads(identity,mips::add);
                check(direct.equals(expectedDirect)&&mips.equals(expectedMips),"Exact original Atlas producer inputs "+path);
            }
        }
        check(layers>0,"Actual source-supported atlas declarations visited");return layers;
    }
    private static Object invoke(Object image,String name)throws Exception{
        var method=image.getClass().getDeclaredMethod(name);method.setAccessible(true);
        try{return method.invoke(image);}catch(InvocationTargetException failure){if(failure.getCause() instanceof Exception error)throw error;if(failure.getCause() instanceof Error error)throw error;throw failure;}
    }
    private static Object prepared(CompletableFuture<NativeImage> image)throws Exception{
        var type=Class.forName("com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas$PreparedImage");var ctor=type.getDeclaredConstructor(CompletableFuture.class);ctor.setAccessible(true);return ctor.newInstance(image);
    }
    private static void closed(NativeImage image,String why){try{image.getPixelRGBA(0,0);throw new AssertionError("Image remained open: "+why);}catch(IllegalStateException expected){checks++;}}
    private static void cpuImages()throws Exception{
        var pending=new CompletableFuture<NativeImage>();var owned=prepared(pending);
        check(!(boolean)invoke(owned,"ready"),"Pending private source image not ready");invoke(owned,"close");check(!pending.isDone(),"Retiring pending decoder does not join it");
        var later=new NativeImage(2,1,false);pending.complete(later);closed(later,"Pending image retired on completion");
        var original=new NativeImage(2,1,false);original.setPixelRGBA(0,0,0x7f123456);
        var copy=SourceOpaquePbrAtlas.class.getDeclaredMethod("copyPixels",NativeImage.class);copy.setAccessible(true);var snapshot=copy.invoke(null,original);
        original.setPixelRGBA(0,0,0x01020304);original.close();
        check((boolean)invoke(snapshot,"ready"),"Published dynamic texture snapshot completed on owning thread");
        var transferred=(NativeImage)invoke(snapshot,"take");check(transferred.getPixelRGBA(0,0)==0x7f123456,"Independent pixels survive original mutation and retirement");
        invoke(snapshot,"close");check(transferred.getPixelRGBA(0,0)==0x7f123456,"Transferred source pixels remain caller-owned");transferred.close();
        try{invoke(snapshot,"take");throw new AssertionError("Duplicate transfer allowed");}catch(IllegalStateException expected){checks++;}
        var failure=new IOException("real source decoder failure");var failed=prepared(CompletableFuture.<NativeImage>failedFuture(failure));
        check((boolean)invoke(failed,"ready"),"Completed decoder failure is readiness, not success");
        try{invoke(failed,"take");throw new AssertionError("Decoder failure hidden");}catch(IOException expected){check(expected==failure,"Original decoder IOException identity retained");}invoke(failed,"close");
    }
    private static String body(String source,String signature){
        int begin=source.indexOf(signature);check(begin>=0,"Production entry "+signature);begin=source.indexOf('{',begin);int end=begin+1,depth=1;
        while(end<source.length()&&depth>0){char c=source.charAt(end++);if(c=='{')depth++;else if(c=='}')depth--;}
        check(depth==0,"Balanced production entry "+signature);return source.substring(begin+1,end-1).replaceAll("\\s+","");
    }
    private static void actualWiring(Path assets)throws Exception{
        var java=assets.getParent().getParent().resolve("java/com/atlanticpho/destiny2mod/client/render");var atlas=Files.readString(java.resolve("SourceOpaquePbrAtlas.java"));var fallback=Files.readString(java.resolve("SourceOpaqueFallback.java"));
        var select=body(atlas,"static ResourceLocation select(");check(!select.contains("create(")&&!select.contains("getResource(")&&!select.contains("prepare("),"Draw selection only looks up prepared owner");
        var create=body(atlas,"private static Entry create(");check(!create.contains("JsonParser")&&!create.contains("NativeImage.read")&&!create.contains("getResource("),"GPU commit has no metadata/image decoding");
        check(create.contains("tm.getTexture(identity.source(),null)"),"Factory C must already be registered; commit cannot lazily load");
        check(create.contains("for(varrow:prepared.geometry)")&&create.contains("upload(mesh,row.vertices(),row.indices(),"),"GPU commit consumes actual model base geometry before first draw");
        var upload=body(atlas,"private static void upload(Mesh mesh,");check(upload.contains("GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER,0L,data)")&&upload.contains("if(mesh.indices!=indices)"),"Dynamic values reuse storage and immutable indices");
        var commit=body(atlas,"public ResourceLocation commit()");
        check(commit.indexOf("varentry=create(this)")<commit.indexOf("batch.after(()->retireSuperseded(entry))")&&body(atlas,"private static void retireSuperseded(").contains("old.context==entry.context"),"Old same-view material retires after replacement transfers");
        check(commit.contains("batch.texture(entry,()->retire(entry))"),"Pending instance is tracked by its exact transfer owner");
        check(atlas.contains("new PreparedDynamicTexture(normalPixels)")&&atlas.contains("new PreparedDynamicTexture(specularPixels)"),"Private dynamic channels keep pixel owner while slicing upload");
        check(body(atlas,"public static void reload(").contains("IrisDynamicPbrBridge.prepareLoader()"),"Original loader registration belongs to resource phase");
        check(body(atlas,"public static boolean ready(").contains("find(stack,identity.source(),identity.geometry(),identity.context())"),"Pipeline readiness observes exact still-owned material");
        var update=body(atlas,"static boolean update(");check(!update.contains("glGenFramebuffers")&&!update.contains("glFramebufferTexture2D"),"First draw does not allocate MRT attachment storage");
        check(update.contains("producerInputs(l,"),"Producer draw and preparation share actual slot definitions");
        check(!atlas.contains("1200")&&!atlas.contains("entry.used"),"Frame TTL is not an ownership policy");
        var retain=body(atlas,"public static void retainOwned(");check(retain.contains("retainedIds=Set.copyOf(uuids)")&&retain.contains("!retainedIds.contains(entry.instanceId)"),"Only supplied real UUID ownership retires identified entries");
        var pipeline=body(Files.readString(java.resolve("WeaponResourcePreparation.java")),"public static void tick(");
        check(atlas.contains("private static Set<String> retainedIds;")&&pipeline.contains("if(ownership!=null&&ownership.player().equals(mc.player.getUUID())"),"Only an actual ownership snapshot initiates UUID retirement; a new display is not rejected by an older snapshot");
        var identity=body(fallback,"public static Identity identity(");check(!identity.contains("getResource(")&&!identity.contains("GunSkins.materialFor")&&!identity.contains("SourceOpaquePbrAtlas.select"),"Pure source identity starts no I/O, GL or skin tasks");
        var prepare=body(atlas,"private static PreparedImage preparePixels(");check(prepare.indexOf("if(source!=null)returncopyPixels(source);")<prepare.indexOf("supplyAsync("),"Mutable dynamic pixels copied before any worker submission");
    }
    private static Object field(Object target,String name)throws Exception{var f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);}
    private static long counter(String name)throws Exception{var f=SourceOpaquePbrAtlas.class.getDeclaredField(name);f.setAccessible(true);return f.getLong(null);}
    /** Actual private chart-buffer driver fixture: base storage, first dynamic
     * values and resized geometry; no Minecraft singleton or weapon IDs. */
    private static void driverGeometry()throws Exception{
        check(org.lwjgl.glfw.GLFW.glfwInit(),"Hidden chart GL initialization");long window=0;
        try{
            org.lwjgl.glfw.GLFW.glfwWindowHint(org.lwjgl.glfw.GLFW.GLFW_VISIBLE,org.lwjgl.glfw.GLFW.GLFW_FALSE);
            org.lwjgl.glfw.GLFW.glfwWindowHint(org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);org.lwjgl.glfw.GLFW.glfwWindowHint(org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
            org.lwjgl.glfw.GLFW.glfwWindowHint(org.lwjgl.glfw.GLFW.GLFW_OPENGL_PROFILE,org.lwjgl.glfw.GLFW.GLFW_OPENGL_CORE_PROFILE);
            window=org.lwjgl.glfw.GLFW.glfwCreateWindow(32,32,"Opaque chart ownership",0,0);check(window!=0,"Hidden chart GL context");
            org.lwjgl.glfw.GLFW.glfwMakeContextCurrent(window);org.lwjgl.opengl.GL.createCapabilities();
            var type=Class.forName("com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas$Mesh");var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);var mesh=ctor.newInstance();
            var upload=SourceOpaquePbrAtlas.class.getDeclaredMethod("upload",type,float[].class,int[].class,float[][].class,float[].class);upload.setAccessible(true);
            var close=type.getDeclaredMethod("close");close.setAccessible(true);
            try{
                float[] vertices={0,0,0,0,0,0,1,0, 1,0,0,1,0,0,1,0, 0,1,0,0,1,0,1,0};int[] indices={0,1,2};float[] tangent={1,0,0,1};
                long allocations=counter("geometryAllocations"),indexUpdates=counter("geometryIndexUpdates");
                upload.invoke(null,mesh,vertices,indices,null,tangent);
                int vao=(int)field(mesh,"vao"),vbo=(int)field(mesh,"vbo"),ebo=(int)field(mesh,"ebo");var scratch=field(mesh,"data");
                check(counter("geometryAllocations")==allocations+2,"Base preparation allocates VBO and EBO exactly once");
                check(org.lwjgl.opengl.GL15.glGetBufferParameteri(org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER,org.lwjgl.opengl.GL15.GL_BUFFER_SIZE)==3*12*Float.BYTES,"Prepared chart VBO size matches real stride");
                var changed=vertices.clone();changed[0]=2.5f;tangent=new float[]{0,1,0,-1};upload.invoke(null,mesh,changed,indices,null,tangent);
                check(counter("geometryAllocations")==allocations+2&&counter("geometryIndexUpdates")==indexUpdates+1,"Same-size dynamic update preserves storage and unchanged EBO");
                check(field(mesh,"data")==scratch,"Dynamic chart uses its own reusable CPU interleave storage");
                float[] gpu=new float[36];org.lwjgl.opengl.GL15.glBindBuffer(org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER,vbo);org.lwjgl.opengl.GL15.glGetBufferSubData(org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER,0L,gpu);
                check(gpu[0]==2.5f&&gpu[8]==0&&gpu[9]==1&&gpu[11]==-1,"GPU receives current dynamic position and authored tangent");
                int[] reversed={2,1,0};upload.invoke(null,mesh,changed,reversed,null,tangent);int[] gpuIndices=new int[3];
                org.lwjgl.opengl.GL15.glBindBuffer(org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER,ebo);org.lwjgl.opengl.GL15.glGetBufferSubData(org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER,0L,gpuIndices);
                check(java.util.Arrays.equals(gpuIndices,reversed)&&counter("geometryAllocations")==allocations+2,"New equal-sized index stream updates existing EBO");
                float[] enlarged=java.util.Arrays.copyOf(changed,32);int[] moreIndices={0,1,2,0,2,3};upload.invoke(null,mesh,enlarged,moreIndices,null,tangent);
                check(counter("geometryAllocations")==allocations+4,"Only actual geometry-size change reallocates storage");
                check((int)field(mesh,"vao")==vao&&(int)field(mesh,"vbo")==vbo&&(int)field(mesh,"ebo")==ebo,"Geometry resize preserves owned GL object identity");
                check(org.lwjgl.opengl.GL11.glGetError()==org.lwjgl.opengl.GL11.GL_NO_ERROR,"Chart driver operations completed without GL errors");
                close.invoke(mesh);check(!org.lwjgl.opengl.GL15.glIsBuffer(vbo)&&!org.lwjgl.opengl.GL15.glIsBuffer(ebo)&&!org.lwjgl.opengl.GL30.glIsVertexArray(vao),"Owner retirement deletes all private chart objects");mesh=null;
            }finally{if(mesh!=null)close.invoke(mesh);}
        }finally{org.lwjgl.opengl.GL.setCapabilities(null);if(window!=0)org.lwjgl.glfw.GLFW.glfwDestroyWindow(window);org.lwjgl.glfw.GLFW.glfwTerminate();}
    }
    private static int materialMetadata(Resources resources)throws Exception{
        var color=id("class_weapons/unlisted_material.png");var normal=id("class_weapons/unlisted_material_n.png");var manifest=id("class_weapons/unlisted_material.dye.json");
        resources.overrides.put(manifest,"{\"schema\":\"destiny_native_dye_v1\",\"output_encoding\":\"native_gbuffer_o0_o2_v1\"}".getBytes(StandardCharsets.UTF_8));
        for(String suffix:List.of("_n","_r","_m","_i","_emission"))resources.overrides.put(id("class_weapons/unlisted_material"+suffix+".png"),new byte[0]);
        var prepare=ClientSkinManager.class.getDeclaredMethod("prepare",ResourceManager.class,net.minecraft.util.profiling.ProfilerFiller.class);prepare.setAccessible(true);
        var field=ClientSkinManager.class.getDeclaredField("files");field.setAccessible(true);Object saved=field.get(null);
        resources.opened.clear();
        var data=(ClientSkinManager.FileMaterials)prepare.invoke(ClientSkinManager.INSTANCE,resources,null);
        check(field.get(null)==saved,"pending metadata preparation cannot publish over the current resource generation");
        var actualReads=Map.copyOf(resources.opened);
        var requiredReads=new LinkedHashMap<ResourceLocation,Integer>();
        for(var shader:resources.listResources("shaders",r->r.getPath().endsWith(".json")).keySet())
            requiredReads.put(shader,1);
        int manifests=0;
        var manifestsByDirectory=new LinkedHashMap<ResourceLocation,Resource>();
        for(String directory:List.of("textures","class_weapons"))manifestsByDirectory.putAll(resources.listResources(directory,r->r.getPath().endsWith(".dye.json")));
        for(var entry:manifestsByDirectory.entrySet()){
            var source=entry.getKey();com.google.gson.JsonObject raw;
            try(var reader=entry.getValue().openAsReader()){raw=JsonParser.parseReader(reader).getAsJsonObject();}
            var base=source.withPath(source.getPath().substring(0,source.getPath().length()-9)+".png");
            boolean lab=raw.has("schema")&&"destiny_native_dye_v1".equals(raw.get("schema").getAsString());
            boolean nativeOutput=raw.has("output_encoding")&&"native_gbuffer_o0_o2_v1".equals(raw.get("output_encoding").getAsString());
            requiredReads.merge(source,1,Integer::sum);
            if(lab&&raw.has("decal_inputs"))for(var tile:raw.getAsJsonArray("decal_inputs"))
                requiredReads.merge(ResourceLocation.parse(tile.getAsJsonObject().get("resource").getAsString()),1,Integer::sum);
            check(data.labColors().contains(base)==lab&&data.gbufferColors().contains(base)==nativeOutput,"actual source schema/output metadata retained "+source);manifests++;
        }
        check(actualReads.equals(requiredReads),
                "Expected one read per dye manifest and shader entry plus declared decal inputs, without unrelated texture reads");
        for(var base:data.channels())for(String suffix:List.of("_n","_r","_m"))check(data.textures().contains(GunSurfaceProfiles.siblingTexture(base,suffix)),"complete channel set follows actual directory dependencies");
        try{data.textures().clear();throw new AssertionError("mutable metadata texture set");}catch(UnsupportedOperationException expected){checks++;}
        ClientSkinManager.MaterialSet dynamic=null;
        try{
            field.set(null,data);int reads=resources.opens;int lookups=resources.lookups;
            check(ClientSkinManager.hasFileMaterialChannels(color)&&ClientSkinManager.hasFileTexture(normal),"new namespace channel set needs no Java preload list");
            check(ClientSkinManager.isLabPbrNormal(normal)&&ClientSkinManager.isNativeGbuffer(color),"static encoding lookup consumes published metadata");
            var request=new ClientSkinManager.Request(color,null,"metadata_fixture");var key=new ClientSkinManager.Key(request,"metadata_fixture",ClientSkinManager.CACHE_VERSION);
            dynamic=new ClientSkinManager.MaterialSet(key,id("runtime/material"),id("runtime/material_n"),null,null,null,null,null,null,null,false,Set.of());
            check(ClientSkinManager.publish(dynamic,ClientSkinManager.generation()),"dynamic metadata fixture published");
            check(ClientSkinManager.isLabPbrNormal(dynamic.normal()),"dynamic normal inherits its own actual material source schema");
            check(!ClientSkinManager.isNativeGbuffer(dynamic.color()),"dynamic output encoding remains the published MaterialSet property");
            check(resources.opens==reads&&resources.lookups==lookups,"runtime metadata lookups do not query resources or parse manifests");
            resources.overrides.remove(id("class_weapons/unlisted_material_m.png"));
            var next=(ClientSkinManager.FileMaterials)prepare.invoke(ClientSkinManager.INSTANCE,resources,null);
            field.set(null,next);check(!ClientSkinManager.hasFileMaterialChannels(color)&&ClientSkinManager.isLabPbrNormal(normal),"reload removes missing channels while retaining independent schema metadata");
        }finally{
            if(dynamic!=null)ClientSkinManager.discard(dynamic);field.set(null,saved);resources.overrides.remove(manifest);
            for(String suffix:List.of("_n","_r","_m","_i","_emission"))resources.overrides.remove(id("class_weapons/unlisted_material"+suffix+".png"));
        }
        return manifests;
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>3)throw new IllegalArgumentException("assetsdir [report] [--gl]");var assets=Path.of(args[0]).toAbsolutePath().normalize();var resources=new Resources(assets);
        try{resources.listResources("",id->true);throw new AssertionError("fixture accepted an unsupported empty directory");}catch(IllegalArgumentException expected){checks++;}
        boolean gl=false;Path output=null;for(int i=1;i<args.length;i++)if(args[i].equals("--gl"))gl=true;else output=Path.of(args[i]);
        int definitions=actualDefinitions(assets,resources),surfaces=surfaceDefinitions(resources),layers=producerClosure(assets),materialManifests=materialMetadata(resources);derivedRetirement();cpuImages();actualWiring(assets);if(gl)driverGeometry();
        var report=new LinkedHashMap<String,Object>();report.put("checks",checks);report.put("actual_metadata",definitions);report.put("actual_surface_definitions",surfaces);report.put("actual_atlas_layers",layers);report.put("actual_material_manifests",materialManifests);report.put("actual_GL_chart_buffers",gl);report.put("actual_GL_MRT",false);report.put("actual_server_ownership_delivery",false);
        if(output!=null)Files.writeString(output,new GsonBuilder().setPrettyPrinting().create().toJson(report));
        System.out.println("SourceOpaquePreparationChecks PASS checks="+checks+" metadata="+definitions+" atlas_layers="+layers+" actual_GL_chart_buffers="+gl);
    }
}
