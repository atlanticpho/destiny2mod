package com.atlanticpho.destiny2mod.client.skin;

import net.minecraft.client.Minecraft;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeDecals;
import net.minecraft.resources.ResourceLocation;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Shared immutable material sets; selection always comes from the rendered stack. */
public final class ClientSkinManager extends net.minecraft.server.packs.resources.SimplePreparableReloadListener<ClientSkinManager.FileMaterials> {
    public static final ClientSkinManager INSTANCE=new ClientSkinManager();
    public static final int CACHE_VERSION=8;
    public record Request(ResourceLocation base,ResourceLocation geometry,String shader){}
    public record Key(Request request,String sourceHash,int version) {
        public String digest(){return hash(version+"\n"+request.base()+"\n"+request.geometry()+"\n"+request.shader()+"\n"+sourceHash);}
    }
    public record MaterialSet(Key key,ResourceLocation color,ResourceLocation normal,
                              ResourceLocation specular,ResourceLocation roughness,
                              ResourceLocation metal,ResourceLocation emission,ResourceLocation nativeMaterial,DynamicDyeEmission.Binding dynamicEmission,NativeDynamicDye.Binding dynamicMaterial,boolean nativeGbuffer,Set<ResourceLocation> owned) {
        public MaterialSet {owned=Set.copyOf(owned);}
        /** SkinApplier already uploads this independent, unnormalised source RGB.
         * Source-atlas wrappers do not own it and are deliberately not inferred. */
        public ResourceLocation dyeRawColor(){
            var raw=color.withSuffix("_dye_base");return nativeGbuffer&&owned.contains(raw)?raw:null;
        }
        public ResourceLocation channel(String suffix){return switch(suffix){
            case ""->color;case "_n"->normal;case "_s"->specular;case "_r"->roughness;
            case "_m"->metal;case "_i"->nativeMaterial;case "_emission"->emission;default->null;};}
    }
    private static final Map<Key,MaterialSet> MATERIALS=new ConcurrentHashMap<>();
    private static final Map<Request,Key> SELECTED=new ConcurrentHashMap<>();
    private static final Map<ResourceLocation,MaterialSet> BY_COLOR=new ConcurrentHashMap<>();
    public record FileMaterials(Set<ResourceLocation> gbufferColors,Set<ResourceLocation> labColors,
                                Set<ResourceLocation> channels,Set<ResourceLocation> textures,Set<ResourceLocation> armor,List<ShaderCatalog.Entry> presets,
                                Map<ResourceLocation,List<NativeDyeDecals.Input>> decals) {
        public FileMaterials {gbufferColors=Set.copyOf(gbufferColors);labColors=Set.copyOf(labColors);channels=Set.copyOf(channels);textures=Set.copyOf(textures);armor=Set.copyOf(armor);presets=List.copyOf(presets);decals=Map.copyOf(decals);}
    }
    private static volatile FileMaterials files=new FileMaterials(Set.of(),Set.of(),Set.of(),Set.of(),Set.of(),List.of(),Map.of());
    static List<NativeDyeDecals.Input> decals(ResourceLocation texture){return files.decals().getOrDefault(texture,List.of());}
    static boolean dyeableArmor(ResourceLocation texture){return files.armor().contains(texture);}
    static List<ShaderCatalog.Entry> shaderPresets(){return files.presets();}
    private static final AtomicLong GENERATION=new AtomicLong();
    private ClientSkinManager(){}
    /** Material sidecars use these two resource formats. ResourceManager
     * discovers every namespace and descendant within each directory. */
    public enum MaterialFiles {
        CHANNELS, DYE, SURFACE, OPAQUE, VIEW;
        static MaterialFiles kind(ResourceLocation id) {
            String path=id.getPath();
            if(path.endsWith("_n.png")||path.endsWith("_r.png")||path.endsWith("_m.png")
                    ||path.endsWith("_i.png")||path.endsWith("_emission.png"))return CHANNELS;
            if(path.startsWith("textures/") && path.endsWith(".view.json"))return VIEW;
            if(path.endsWith(".dye.json"))return DYE;
            if(path.endsWith(".surface.json"))return SURFACE;
            if(path.endsWith(".opaque_fallback.json"))return OPAQUE;
            return null;
        }
    }

    // One scan for all material consumers. No resource handles (which can retain
    // the entire pack) in the weak manager index. Preserve each root's order.
    private static final Map<net.minecraft.server.packs.resources.MultiPackResourceManager,List<ResourceLocation>>
            materialFiles=new java.util.WeakHashMap<>();
    private static List<ResourceLocation> discover(net.minecraft.server.packs.resources.ResourceManager manager){
        var ids=new java.util.ArrayList<ResourceLocation>();
        for(String folder:List.of("textures","class_weapons"))
            ids.addAll(manager.listResources(folder,id->MaterialFiles.kind(id)!=null).keySet());
        return List.copyOf(ids);
    }
    private static List<ResourceLocation> materials(net.minecraft.server.packs.resources.ResourceManager manager){
        if(manager instanceof net.minecraft.server.packs.resources.MultiPackResourceManager packs){
            synchronized(materialFiles){
                return materialFiles.computeIfAbsent(packs,ClientSkinManager::discover);
            }
        }
        return discover(manager);
    }
    public static Map<ResourceLocation,net.minecraft.server.packs.resources.Resource> materialResources(
            net.minecraft.server.packs.resources.ResourceManager resources,MaterialFiles files){
        var discovered=new LinkedHashMap<ResourceLocation,net.minecraft.server.packs.resources.Resource>();
        for(var id:materials(resources))if(MaterialFiles.kind(id)==files)
            discovered.put(id,resources.getResource(id).orElseThrow());
        return discovered;
    }
    // This index consumes schema, channel availability and decal inputs.
    // UV chart/mesh data belongs to the dye decoder. Skip it in the stream
    // instead of materializing a second copy of every chart on this worker.
    private static com.google.gson.JsonObject readMaterialIndex(java.io.Reader input) throws java.io.IOException {
        var reader=new com.google.gson.stream.JsonReader(input);
        reader.setLenient(true);
        var result=new com.google.gson.JsonObject();
        reader.beginObject();
        while(reader.hasNext()){
            String key=reader.nextName();
            switch(key){
                case "schema","dye_family","default_dyes","output_encoding",
                     "decal_inputs","width","height","gutter" ->
                    result.add(key,com.google.gson.JsonParser.parseReader(reader));
                default -> reader.skipValue();
            }
        }
        reader.endObject();
        if(reader.peek()!=com.google.gson.stream.JsonToken.END_DOCUMENT)
            throw new com.google.gson.JsonSyntaxException("Trailing data in material index");
        return result;
    }
    @Override protected FileMaterials prepare(net.minecraft.server.packs.resources.ResourceManager resources,net.minecraft.util.profiling.ProfilerFiller profiler){
        var armor=new HashSet<ResourceLocation>();var nativeColors=new HashSet<ResourceLocation>();var labColors=new HashSet<ResourceLocation>();
        // Directory names are sufficient for channel availability: no image is
        // opened, decoded or uploaded by this metadata owner.
        var textures=new HashSet<ResourceLocation>();
        for(var id:materials(resources))if(MaterialFiles.kind(id)==MaterialFiles.CHANNELS)textures.add(id);
        for(var id:resources.listResources("textures/gun/uv",f->f.getPath().endsWith(".dds")&&f.getNamespace().equals("destiny2_gunpack")).keySet())
            textures.add(id.withPath(id.getPath().substring(0,id.getPath().length()-4)+".png"));
        var channels=new HashSet<ResourceLocation>();
        for(var normal:textures)if(normal.getPath().endsWith("_n.png")){
            String path=normal.getPath().substring(0,normal.getPath().length()-6);
            if(textures.contains(normal.withPath(path+"_r.png"))&&textures.contains(normal.withPath(path+"_m.png")))channels.add(normal.withPath(path+".png"));
        }
        var decals=new HashMap<ResourceLocation,List<NativeDyeDecals.Input>>();
        for(var entry:materialResources(resources,MaterialFiles.DYE).entrySet()){
            try(var reader=entry.getValue().openAsReader()){
                var json=readMaterialIndex(reader);
                var id=entry.getKey();var color=id.withPath(id.getPath().substring(0,id.getPath().length()-9)+".png");
                if(json.has("schema")&&com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth.SCHEMA.equals(json.get("schema").getAsString()))labColors.add(color);
                if(labColors.contains(color)&&json.has("decal_inputs")){
                    decals.put(color,NativeDyeDecals.prepare(json,path->
                        resources.getResourceOrThrow(ResourceLocation.parse(path)).open()));
                }
                if(json.has("dye_family")&&"armor".equals(json.get("dye_family").getAsString())&&labColors.contains(color)){
                    for(var row:json.getAsJsonArray("default_dyes"))if(!row.getAsJsonObject().get("locked").getAsBoolean()){
                        armor.add(color);break;
                    }
                }
                if(json.has("output_encoding")&&"native_gbuffer_o0_o2_v1".equals(json.get("output_encoding").getAsString())){
                    nativeColors.add(color);
                }
            }catch(java.io.IOException failure){throw new java.io.UncheckedIOException("Could not prepare material encoding "+entry.getKey(),failure);}
        }
        return new FileMaterials(nativeColors,labColors,channels,textures,armor,ShaderCatalog.prepare(resources),decals);
    }
    @Override protected void apply(FileMaterials loaded,net.minecraft.server.packs.resources.ResourceManager resources,net.minecraft.util.profiling.ProfilerFiller profiler){
        clearAll();files=loaded;
    }
    public static long generation(){return GENERATION.get();}
    public static String hash(String text){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));}
        catch(java.security.NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    public static MaterialSet get(Request request){var key=SELECTED.get(request);return key==null?null:MATERIALS.get(key);}
    public static MaterialSet forColor(ResourceLocation color){return color==null?null:BY_COLOR.get(color);}
    /** Encoding is explicit: legacy skins also have an inert _i texture and must not lose their emission. */
    public static boolean isNativeGbuffer(ResourceLocation color){
        if(color==null)return false;
        var set=forColor(color);if(set!=null)return set.nativeGbuffer();
        return files.gbufferColors.contains(color);
    }
    public static boolean hasFileTexture(ResourceLocation texture){return files.textures.contains(texture);}
    public static boolean hasFileMaterialChannels(ResourceLocation color){return files.channels.contains(color);}
    /** Normal encoding is a static manifest property; dynamic normal IDs inherit
     * their actual published MaterialSet's source, never another selected skin. */
    public static boolean isLabPbrNormal(ResourceLocation normal){
        if(normal==null)return false;
        var material=forNormal(normal);ResourceLocation base;
        if(material!=null){
            base=material.key().request().base();String path=base.getPath();
            if(!path.endsWith(".png"))base=base.withPath(path+".png");
        }else{
            String path=normal.getPath();if(!path.endsWith("_n.png"))return false;
            base=normal.withPath(path.substring(0,path.length()-6)+".png");
        }
        return files.labColors.contains(base);
    }
    public static MaterialSet forNormal(ResourceLocation normal){
        if(normal==null)return null;
        for(var material:MATERIALS.values())if(normal.equals(material.normal()))return material;
        return null;
    }
    /** Publish only after all channels uploaded; an old async job cannot resurrect a resource reload. */
    public static boolean publish(MaterialSet value,long generation){
        if(generation!=GENERATION.get()){release(value.owned());return false;}
        var old=MATERIALS.put(value.key(),value);
        BY_COLOR.put(value.color(),value);SELECTED.put(value.key().request(),value.key());
        if(old!=null&&old!=value){
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.discard(old.color());
            if(!old.color().equals(value.color())){BY_COLOR.remove(old.color(),old);release(old.owned());}
        }
        return true;
    }
    /** Remove only this owner's material; other skins of the same base stay live. */
    public static void discard(MaterialSet value){
        if(value==null)return;
        boolean ownsMaterial=MATERIALS.remove(value.key(),value);boolean ownsColor=BY_COLOR.remove(value.color(),value);
        if(ownsMaterial)SELECTED.remove(value.key().request(),value.key());
        if(ownsColor){DyeResidency.removed(value);com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.discard(value.color());release(value.owned());}
    }
    /** No stack/shader context means factory material, never the last skin used by another item. */
    public static ResourceLocation apply(ResourceLocation base){return base;}
    public static void clear(ResourceLocation base){
        GENERATION.incrementAndGet();
        // Private framebuffer attachments retain deleted texture storage until
        // detached. Release producer owners on the render thread as well.
        Minecraft.getInstance().execute(com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas::clear);
        SkinApplier.cancelUploads();
        // The generation is global, so every pending request must be allowed to reacquire a lease.
        GunSkins.clearPending();ArmorDyes.clear();
        for(var entry:MATERIALS.entrySet())if(entry.getKey().request().base().equals(base)&&MATERIALS.remove(entry.getKey(),entry.getValue())){
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.discard(entry.getValue().color());
            DyeResidency.removed(entry.getValue());
            BY_COLOR.remove(entry.getValue().color(),entry.getValue());release(entry.getValue().owned());
        }
        SELECTED.keySet().removeIf(request->request.base().equals(base));
    }
    public static void clearAll(){
        GENERATION.incrementAndGet();
        Minecraft.getInstance().execute(com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas::clear);
        DyeResidency.reset();
        var owned=new HashSet<ResourceLocation>();
        MATERIALS.values().forEach(value->{owned.addAll(value.owned());com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.discard(value.color());});
        MATERIALS.clear();SELECTED.clear();BY_COLOR.clear();release(owned);
        GunSkins.clearPending();ArmorDyes.clear();
        com.atlanticpho.destiny2mod.client.render.DyeEmissionRenderer.clear();
    }
    private static void release(Collection<ResourceLocation> textures){
        if(textures.isEmpty())return;
        Minecraft.getInstance().execute(()->{
            NativeDynamicDyePbr.release(textures);
            textures.forEach(Minecraft.getInstance().getTextureManager()::release);
        });
    }
}
