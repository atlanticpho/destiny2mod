package com.atlanticpho.destiny2mod.client.skin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.shader.D2ShaderSynth;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeDecals;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.render.NativeFloatMapTexture;
import com.atlanticpho.destiny2mod.client.render.BlockTexture;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.mojang.blaze3d.systems.RenderSystem;
import com.atlanticpho.destiny2mod.client.render.FrameUploadBudget;
import com.atlanticpho.destiny2mod.client.render.RenderUploads;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureUploads;
import com.atlanticpho.destiny2mod.client.render.PreparedDynamicTexture;
import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.*;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Content-addressed, all-channel shader synthesis. No texture is published before its companions. */
public final class SkinApplier {
    private static final String[] CHANNELS={"color","normal","specular","roughness","metal","emission","emission_weights","native_material","dye_raw_color"};
    private static final String[] SUFFIXES={"","_n","_s","_r","_m","_emission","_dye_weights","_i","_dye_base"};
    private SkinApplier(){}
    public static Path gameDir(){return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get();}
    public static Path shaderDirectory(String shader){
        return com.atlanticpho.destiny2mod.item.WeaponShaderService.directory(gameDir(),shader);
    }
    public static String fileNameOf(ResourceLocation location){
        String path=location.getPath();path=path.substring(path.lastIndexOf('/')+1);
        return path.endsWith(".png")?path.substring(0,path.length()-4):path;
    }
    public static void applyAsync(GunDisplayInstance display,String shader,Runnable done,Consumer<String> error){
        applyAsync(display.getBaseModelTexture(),display.getGeoLocation(),shader,done,error);
    }
    public static void applyAsync(ResourceLocation base,ResourceLocation geometry,String shader,Runnable done,Consumer<String> error){
        applyAsync(base,geometry,shader,ClientSkinManager.generation(),done,failure->error.accept(failure.toString()));
    }
    static void applyAsync(ResourceLocation base,ResourceLocation geometry,String shader,long generation,Runnable done,Consumer<Throwable> error){
        if(generation!=ClientSkinManager.generation())return;
        var request=new ClientSkinManager.Request(base,geometry,shader);
        ResourceManager resources=Minecraft.getInstance().getResourceManager();
        var decals=ClientSkinManager.decals(base);
        // Keep requests cheap until a CPU + native staging slot is free.
        // Hold the slot through publication so slow GPUs cannot accumulate
        // a queue of full-size decoded plates in native memory.
        RenderSystem.assertOnRenderThreadOrInit();
        pending.add(()->CompletableFuture.runAsync(()->{
            try {
                if(generation!=ClientSkinManager.generation()){
                    Minecraft.getInstance().execute(SkinApplier::finished);
                    return;
                }
                var prepared=prepareUpload(prepare(resources,request,decals,generation),resources);
                try{
                    Minecraft.getInstance().execute(()->{
                        if(generation!=ClientSkinManager.generation()){try{prepared.close();}finally{finished();}return;}
                uploads.add(new Publication(prepared,generation,done,error));
                    });
                }catch(RuntimeException|Error ex){prepared.close();throw ex;}
            }catch(Exception|Error ex){Minecraft.getInstance().execute(()->{
                finished();
                if(generation==ClientSkinManager.generation())error.accept(ex);
            });}
        }));
        pump();
    }
    private static final Deque<Runnable> pending=new ArrayDeque<>();
    private static int activeJobs;
    private static void pump(){
        while(activeJobs<2&&!pending.isEmpty()){
            activeJobs++;
            pending.removeFirst().run();
        }
    }
    private static void finished(){activeJobs--;pump();}
    private record Bake(ClientSkinManager.Key key,Map<String,BufferedImage> images,DynamicDyeEmission.Program dynamic,NativeDynamicDye.Prepared fullMaterial,boolean nativeGbuffer,Map<ResourceLocation,BlockTexture> blocks){}
    // These are shared BC source plates, not SimpleTexture PNGs. Only active
    // GPU materials own references. Preparation retains the existing bytes.
    private static final class SharedPlate extends AbstractTexture {
        int owners;
        @Override public void load(ResourceManager resources){}
    }
    private static final Map<ResourceLocation,SharedPlate> sharedPlates=new HashMap<>();
    private static final Map<ClientSkinManager.MaterialSet,Set<ResourceLocation>> plateOwners=new IdentityHashMap<>();
    private static void releasePlates(Set<ResourceLocation> ids){
        var manager=Minecraft.getInstance().getTextureManager();
        for(var id:ids){
            var page=sharedPlates.get(id);
            if(--page.owners!=0)continue;
            sharedPlates.remove(id);
            if(manager.getTexture(id,null)==page)manager.release(id);
        }
    }
    static void releasePlates(ClientSkinManager.MaterialSet owner){
        var ids=plateOwners.remove(owner);
        if(ids!=null)releasePlates(ids);
    }
    private static Map<ResourceLocation,BlockTexture> blocks(NativeDynamicDye.Prepared full,Inputs inputs)throws IOException{
        if(full==null)return Map.of();
        var plates=new LinkedHashSet<ResourceLocation>();
        Collections.addAll(plates,full.albedo(),full.stack(),full.normal());
        for(var id:full.sharedDetails())if(id!=null)plates.add(id);
        var blocks=new HashMap<ResourceLocation,BlockTexture>();
        for(var id:plates)if(id.getPath().endsWith(".dds")){
            var raw=inputs.resource(id,true);
            if(raw==null)throw new IOException("Unprepared dye plate "+id);
            blocks.put(id,BlockTexture.parse(raw));
        }
        return Map.copyOf(blocks);
    }
    private record FullUpload(NativeFloatMapTexture.Staging mapping,NativeDynamicDye.Binding binding,
                              Set<ResourceLocation> sources,PreparedTextureImages.Batch images,Map<ResourceLocation,BlockTexture> blocks,Set<ResourceLocation> acquired) implements AutoCloseable {
        // Only the selected dye's dependencies. Shared source plates retain their
        // TextureManager ownership when an individual skin is discarded.
        void stage(ResourceLocation id,PreparedTextureUploads.Batch batch){
            var manager=Minecraft.getInstance().getTextureManager();
            var blocksForPlate=blocks.get(id);
            if(blocksForPlate!=null){
                var page=sharedPlates.get(id);
                if(page==null){
                    page=new SharedPlate();
                    try{
                        blocksForPlate.upload(page.getId(),false,false);
                        manager.register(id,page);
                    }catch(RuntimeException|Error error){page.releaseId();throw error;}
                    sharedPlates.put(id,page);
                }
                if(acquired.add(id))page.owners++;
                return;
            }
            try(var scope=images.bind();var transfer=batch.bind()){
                var texture=manager.getTexture(id);
                batch.texture(texture,()->{if(manager.getTexture(id,null)==texture)manager.release(id);});
            }
        }
        @Override public void close(){try{images.close();}finally{mapping.close();}}
    }
    private record Upload(ClientSkinManager.Key key,SkinUploadImages pixels,Map<String,ResourceLocation> channels,
                          DynamicDyeEmission.Program dynamic,FullUpload fullMaterial,boolean nativeGbuffer,
                          boolean emission,boolean coverage) implements AutoCloseable {
        @Override public void close(){try{pixels.close();}finally{if(fullMaterial!=null)fullMaterial.close();}}
    }
    private static final class Inputs {
        final Map<String,byte[]> bytes=new HashMap<>();
        final ResourceManager resources;final ResourceLocation base;final Path preset;final ResourceLocation presetResource;
        Inputs(ResourceManager resources,ResourceLocation base,Path preset,ResourceLocation presetResource){this.resources=resources;this.base=base;this.preset=preset;this.presetResource=presetResource;}
        byte[] resource(ResourceLocation path,boolean required)throws IOException{
            String key="resource:"+path;if(bytes.containsKey(key))return bytes.get(key);
            var found=com.atlanticpho.destiny2mod.client.render.DyeBlockPixels.resource(resources,path);
            if(found.isEmpty()){if(required)throw new java.io.FileNotFoundException("Missing shader input "+path);return null;}
            try(var stream=found.get().open()){byte[] value=stream.readAllBytes();bytes.put(key,value);return value;}
        }
        byte[] file(String path,boolean required)throws IOException{
            if(path.contains(":"))return resource(ResourceLocation.parse(path),required);
            if(presetResource!=null)return resource(path.equals("shader.json")?presetResource:resolve(presetResource,path),required);
            Path resolved=preset.resolve(path).normalize();if(!resolved.startsWith(preset))throw new IOException("Preset path leaves its directory: "+path);
            String key="preset:"+path;if(bytes.containsKey(key))return bytes.get(key);
            if(!Files.isRegularFile(resolved)){if(required)throw new java.io.FileNotFoundException("Missing shader input "+resolved);return null;}
            byte[] value=Files.readAllBytes(resolved);bytes.put(key,value);return value;
        }
        BufferedImage weapon(String path)throws IOException{return image(resource(resolve(base,path),true));}
        BufferedImage shader(String path)throws IOException{return image(file(path,true));}
    }
    private static Bake prepare(ResourceManager resources,ClientSkinManager.Request request,List<NativeDyeDecals.Input> decals,long generation)throws Exception{
        Path preset=shaderDirectory(request.shader());
        ResourceLocation definition=com.atlanticpho.destiny2mod.item.WeaponShaderService.resource(request.shader());
        ResourceLocation presetResource=resources.getResource(definition).isPresent()?definition:null;
        var inputs=new Inputs(resources,request.base(),preset,presetResource);
        byte[] shaderBytes=inputs.file("shader.json",true);
        JsonObject shader=JsonParser.parseReader(new java.io.InputStreamReader(new ByteArrayInputStream(shaderBytes),StandardCharsets.UTF_8)).getAsJsonObject();
        Map<String,BufferedImage> factory=new HashMap<>();
        boolean nativePreset=shader.has("schema")&&shader.get("schema").isJsonPrimitive()
            &&"destiny_native_dye_v1".equals(shader.get("schema").getAsString());
        JsonObject manifest=null;byte[] geo=null,gstack=null,regions=null,detail=null;
        if(nativePreset){
            byte[] bytes=inputs.resource(manifest(request.base()),true);
            manifest=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
        }else{
            // Native manifests declare their own channel dependencies. Avoid decoding
            // and retaining a second, unused copy of every factory image.
            for(int i=0;i<CHANNELS.length;i++){
                if(i!=0&&i!=1&&i!=2&&i!=5)continue;
                byte[] bytes=inputs.resource(withSuffix(request.base(),SUFFIXES[i]),i==0);
                if(bytes!=null)factory.put(CHANNELS[i],image(bytes));
            }
            if(request.geometry()==null)throw new IOException("Legacy shader requires source geometry");
            geo=inputs.resource(normalizeGeo(request.geometry()),true);
            gstack=inputs.resource(withSuffix(request.base(),"_gstack"),true);
            regions=inputs.resource(withSuffix(request.base(),"_regions"),true);
            detail=inputs.file("detail.png",true);
        }
        var key=new ClientSkinManager.Key(request,Long.toString(generation),ClientSkinManager.CACHE_VERSION);
        var sources=nativePreset?NativeDyeSynth.prepare(manifest,shader,inputs::weapon,inputs::shader,decals):null;
        NativeDynamicDye.Prepared full=null;
        try {
        if(nativePreset&&sources.fullMaterial){
            var selected=sources.rows;var detailResources=new ResourceLocation[6];
            for(int i=0;i<3;i++){
                boolean original=false;for(var row:manifest.getAsJsonArray("default_dyes"))if(row==selected[i])original=true;
                for(int j=0;j<2;j++){
                    String path=selected[i].getAsJsonArray("textures").get(j).getAsString();
                    detailResources[i*2+j]=original?resolve(request.base(),path):path.contains(":")?ResourceLocation.parse(path):presetResource!=null?resolve(presetResource,path):null;
                }
            }
            var source=manifest.getAsJsonObject("inputs");
            full=NativeDynamicDye.prepare(manifest,sources,detailResources,
                resolve(request.base(),source.get("albedo").getAsString()),resolve(request.base(),source.get("gstack").getAsString()),resolve(request.base(),source.get("normal").getAsString()),decals);
        }
        Map<String,BufferedImage> result=new HashMap<>();
        DynamicDyeEmission.Program dynamic=null;
        if(nativePreset){
            var out=NativeDyeSynth.synthesize(manifest,sources,inputs::weapon,decals);
            result.put("color",out.color());result.put("normal",out.normal());result.put("specular",out.specular());result.put("emission",out.emission());
            result.put("native_material",out.material());
            result.put("dye_raw_color",out.rawColor());
            if(out.emissionWeights()!=null){
                result.put("emission_weights",out.emissionWeights());
                dynamic=DynamicDyeEmission.compile(sources.rows,out.emissionWeightScale());
            }
        }else{
            BufferedImage[] out=D2ShaderSynth.synthesizeGeoCoreFull(new ByteArrayInputStream(geo),
                    factory.get("color"),image(gstack),image(regions),image(detail),factory.get("specular"),shader);
            BufferedImage legacyColor=filled(out[0].getWidth(),out[0].getHeight(),0);
            result.put("color",legacyColor);result.put("specular",out[1]);
            // Legacy synthesis was RGB-only. Preserve actual source transparent holes.
            BufferedImage original=factory.get("color");
            for(int y=0;y<out[0].getHeight();y++)for(int x=0;x<out[0].getWidth();x++)
                legacyColor.setRGB(x,y,(out[0].getRGB(x,y)&0xffffff)|(original.getRGB(x,y)&0xff000000));
        }
        for(String channel:List.of("normal","specular","emission"))if(result.get(channel)==null)result.put(channel,factory.get(channel));
        finishChannels(result);
        boolean nativeGbuffer=nativePreset&&manifest.has("output_encoding")&&"native_gbuffer_o0_o2_v1".equals(manifest.get("output_encoding").getAsString());
        return new Bake(key,result,dynamic,full,nativeGbuffer,blocks(full,inputs));
        } catch(Exception|Error failure) {
            if(full!=null)full.mapping().close();
            throw failure;
        }
    }
    private static BufferedImage image(byte[] bytes)throws IOException{
        if(com.atlanticpho.destiny2mod.client.render.DyeBlockPixels.encoded(bytes))
            return com.atlanticpho.destiny2mod.client.render.DyeBlockPixels.decode(bytes);
        var image=ImageIO.read(new ByteArrayInputStream(bytes));if(image==null)throw new IOException("Shader input is not an image");return image;
    }
    private static void finishChannels(Map<String,BufferedImage> images)throws IOException{
        var color=images.get("color");if(color==null)throw new IOException("Shader omitted color");
        int w=color.getWidth(),h=color.getHeight();
        if(images.get("normal")==null)images.put("normal",filled(w,h,0xff8080ff));
        if(images.get("specular")==null)throw new IOException("Shader and source both lack LabPBR material data");
        if(images.get("emission")==null)images.put("emission",filled(w,h,0));
        if(images.get("emission_weights")==null)images.put("emission_weights",filled(w,h,0));
        if(images.get("native_material")==null)images.put("native_material",filled(w,h,0));
        if(images.get("dye_raw_color")==null)images.put("dye_raw_color",filled(w,h,0));
        for(var entry:images.entrySet())if(entry.getValue().getWidth()!=w||entry.getValue().getHeight()!=h)
            throw new IOException("Mismatched shader channel dimensions: "+entry.getKey());
        BufferedImage rough=filled(w,h,0),metal=filled(w,h,0),specular=images.get("specular"),emission=images.get("emission");
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int pixel=specular.getRGB(x,y),r=255-((pixel>>16)&255),g=(pixel>>8)&255;
            // LabPBR G=230..255 denotes a conductor; lower values are dielectric F0, not metalness.
            int material=images.get("native_material").getRGB(x,y);
            int m=(material>>>24)>0?((material>>8)&255):g>=230?255:0,alpha=color.getRGB(x,y)&0xff000000;
            rough.setRGB(x,y,alpha|(r<<16)|(r<<8)|r);metal.setRGB(x,y,alpha|(m<<16)|(m<<8)|m);
            int e=emission.getRGB(x,y),emissionAlpha=Math.min(e>>>24,alpha>>>24);
            emission.setRGB(x,y,(e&0xffffff)==0?0:(e&0xffffff)|(emissionAlpha<<24));
        }
        images.put("roughness",rough);images.put("metal",metal);
    }
    private static BufferedImage filled(int w,int h,int pixel){
        var image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        int[] row=new int[w];Arrays.fill(row,pixel);for(int y=0;y<h;y++)image.setRGB(0,y,w,1,row,0,w);return image;
    }
    /** Complete every image operation on the existing preparation worker. */
    private static Upload prepareUpload(Bake bake,ResourceManager resources)throws Exception {
        FullUpload fullUpload=null;
        var pixels=new SkinUploadImages();var locations=new LinkedHashMap<String,ResourceLocation>();
        try{
            String root="d2skin/v"+bake.key().version()+"/"+bake.key().digest();
            var images=bake.images();
            boolean emission=hasEmission(images.get("emission"));
            boolean coverage=bake.dynamic()!=null&&hasCoverage(images.get("emission_weights"));
            for(int i=0;i<CHANNELS.length;i++){
                // Preserve the lossless disk bake. Publish only actual GPU consumers.
                if(switch(CHANNELS[i]){
                    case "emission" -> !emission;
                    case "emission_weights" -> !coverage;
                    case "dye_raw_color" -> !coverage&&!bake.nativeGbuffer();
                    default -> false;
                })continue;
                var location=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,root+SUFFIXES[i]);
                pixels.add(location,images.get(CHANNELS[i]));locations.put(CHANNELS[i],location);
            }
            var full=bake.fullMaterial();
            if(full!=null){
                var map=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,root+"_source_uv");
                var details=full.sharedDetails().clone();
                for(int i=0;i<6;i++)if(details[i]==null){
                    details[i]=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,root+"_detail_"+i);
                    pixels.add(details[i],full.details()[i]);
                }
                var fallback=new BufferedImage(full.width(),full.height(),BufferedImage.TYPE_INT_ARGB);
                for(int y=0;y<full.height();y++)for(int x=0;x<full.width();x++){
                    int m=images.get("native_material").getRGB(x,y),r=images.get("roughness").getRGB(x,y)&255;
                    fallback.setRGB(x,y,((m&255)<<24)|(r<<16)|(m&0xff00)|((m>>>16)&255));
                }
                var fallbackLocation=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,root+"_material_fallback");
                pixels.add(fallbackLocation,fallback);
                // Live color/n/s attachments and their immutable source inputs
                // each receive their own pixels, including when images alias.
                var immutable=new ResourceLocation[3];String[] names={"color","normal","specular"};
                for(int i=0;i<names.length;i++){
                    immutable[i]=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,root+"_"+names[i]+"_fallback");
                    pixels.add(immutable[i],images.get(names[i]));
                }
                var binding=new NativeDynamicDye.Binding(map,details,full.albedo(),full.stack(),full.normal(),immutable[0],immutable[1],immutable[2],fallbackLocation,new NativeDynamicDye.Program(full.rows(),full.recipes(),full.nativeUv()));
                var sources=new LinkedHashSet<ResourceLocation>();
                sources.add(full.albedo());sources.add(full.stack());sources.add(full.normal());
                for(var id:full.sharedDetails())if(id!=null)sources.add(id);
                var staging=full.mapping();
                try{
                    // Already running on the preparation worker. No deferred image
                    // reads or joins on unfinished work in a draw or render callback.
                    var prepared=PreparedTextureImages.prepareBatch(resources,Runnable::run,sources.stream().filter(id->!bake.blocks().containsKey(id)).toArray(ResourceLocation[]::new));
                    fullUpload=new FullUpload(staging,binding,sources,prepared,bake.blocks(),new HashSet<>());
                }catch(RuntimeException|Error ex){staging.close();throw ex;}
            }
            return new Upload(bake.key(),pixels,Map.copyOf(locations),bake.dynamic(),fullUpload,bake.nativeGbuffer(),
                emission,coverage);
        }catch(Exception|Error error){
            try { pixels.close(); } finally {
                if(fullUpload!=null)fullUpload.close();
                else if(bake.fullMaterial()!=null)bake.fullMaterial().mapping().close();
            }
            throw error;
        }
    }
    // Storage and row transfers run in the client preparation phase. The renderers
    // can only find complete sets. A single queue bounds simultaneous GPU staging.
    private static final Deque<Publication> uploads=new ArrayDeque<>();
    static void cancelUploads(){
        pending.clear();
        while(!uploads.isEmpty())uploads.removeFirst().close();
    }
    static void advanceUploads(){
        if(uploads.isEmpty())return;
        RenderSystem.assertOnRenderThread();
        RenderUploads.offer(RenderUploads.Lane.DYE,SkinApplier::advanceFrame);
    }
    private static void advanceFrame(FrameUploadBudget budget){
        if(uploads.isEmpty())return;
        var job=uploads.getFirst();
        long deadline=System.nanoTime()+1_000_000_000L/budget.fps()/6;
        int steps=Math.max(1,1024/budget.fps());
        boolean complete=false;
        Throwable failure=null;
        try(var state=com.atlanticpho.destiny2mod.client.render.UploadState.textures()){
            do{
                if(job.generation!=ClientSkinManager.generation()||job.advance(state)){complete=true;break;}
            }while(--steps>0&&System.nanoTime()<deadline&&budget.more());
        }catch(Exception|Error ex){failure=ex;complete=true;}
        if(complete){
            uploads.removeFirst();job.close();
            if(failure instanceof Error fatal)throw fatal;
            if(job.generation!=ClientSkinManager.generation())return;
            if(failure!=null)job.error.accept(failure);else if(job.published)job.done.run();
        }
    }

    /** GPU-only private input. GL consumes the original RGBA bytes and selects
     * the red component for scalar plates. No grayscale conversion or readback. */
    private static final class Plate extends AbstractTexture {
        Plate(com.mojang.blaze3d.platform.NativeImage image,int format,PreparedTextureUploads.Batch batch){
            // The publication worker retires private CPU storage after the final
            // row. Freeing multi-MiB allocations on the render thread stalls swaps.
            batch.image(image,getId(),0,format,false,false,false);
            batch.after(()->{
                GlStateManager._bindTexture(getId());
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
            });
        }
        @Override public void load(ResourceManager resources){}
        @Override public void reset(net.minecraft.client.renderer.texture.TextureManager manager,ResourceManager resources,
                                    ResourceLocation id,java.util.concurrent.Executor executor){}
    }

    private static final class Publication implements AutoCloseable {
        final Upload prepared;
        final long generation,bytes;
        final Runnable done;
        final Consumer<Throwable> error;
        final PreparedTextureUploads.Batch batch=new PreparedTextureUploads.Batch();
        final Map<ResourceLocation,AbstractTexture> textures=new LinkedHashMap<>();
        final Deque<ResourceLocation> sources,images;
        final List<com.mojang.blaze3d.platform.NativeImage> privatePixels=new ArrayList<>();
        Iterator<Map.Entry<ResourceLocation,AbstractTexture>> registrations;
        final ResourceLocation color;
        boolean reserved,published;
        Publication(Upload prepared,long generation,Runnable done,Consumer<Throwable> error){
            this.prepared=prepared;this.generation=generation;this.done=done;this.error=error;
            var channels=prepared.channels();
            color=channels.get("color");
            var full=prepared.fullMaterial();
            bytes=prepared.pixels().storageBytes(channels.get("roughness"),channels.get("metal"))+(full==null?0:full.mapping().bytes());
            sources=new ArrayDeque<>();if(full!=null)sources.addAll(full.sources());
            images=new ArrayDeque<>(prepared.pixels().locations());images.remove(color);images.addLast(color);
        }
        boolean advance(com.atlanticpho.destiny2mod.client.render.UploadState state){
            if(batch.pending()){batch.advance(state);return false;}
            if(!reserved){
                var current=ClientSkinManager.get(prepared.key().request());
                if(current!=null&&current.key().equals(prepared.key()))return true;
                DyeResidency.reserve(bytes);reserved=true;return false;
            }
            var full=prepared.fullMaterial();
            if(!sources.isEmpty()){full.stage(sources.removeFirst(),batch);return false;}
            if(full!=null&&!textures.containsKey(full.binding().mapping())){
                var map=new NativeFloatMapTexture(full.mapping());
                textures.put(full.binding().mapping(),map);
                map.stage(batch);
                return false;
            }
            var locations=prepared.channels();
            if(!images.isEmpty()){
                var id=images.removeFirst();
                try(var transfer=batch.bind()){
                    var texture=prepared.pixels().<AbstractTexture>transfer(id,image->{
                        if(id.equals(color))return com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge.createColor(image,
                            textures.get(locations.get("normal")),textures.get(locations.get("specular")));
                        if(id.equals(locations.get("normal"))||id.equals(locations.get("specular"))||id.equals(locations.get("emission_weights")))
                            return new PreparedDynamicTexture(image);
                        boolean red=id.equals(locations.get("roughness"))||id.equals(locations.get("metal"));
                        var plate=new Plate(image,red?GL30.GL_R8:GL11.GL_RGBA8,batch);
                        privatePixels.add(image);
                        return plate;
                    });
                    textures.put(id,texture);
                }
                return false;
            }
            var manager=Minecraft.getInstance().getTextureManager();
            // Only the material index exposes a usable set. Register its
            // already-uploaded dependencies incrementally, color last.
            if(registrations==null)registrations=textures.entrySet().iterator();
            if(registrations.hasNext()){
                var next=registrations.next();
                manager.register(next.getKey(),next.getValue());
                return false;
            }
            com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge.published(textures.get(color));
            var material=new ClientSkinManager.MaterialSet(prepared.key(),color,locations.get("normal"),
                locations.get("specular"),locations.get("roughness"),locations.get("metal"),locations.get("emission"),
                locations.get("native_material"),
                prepared.coverage()?new DynamicDyeEmission.Binding(locations.get("emission_weights"),locations.get("dye_raw_color"),prepared.dynamic()):null,
                full==null?null:full.binding(),prepared.nativeGbuffer(),textures.keySet());
            published=ClientSkinManager.publish(material,generation);
            if(published){
                if(full!=null&&!full.acquired().isEmpty())plateOwners.put(material,Set.copyOf(full.acquired()));
                DyeResidency.published(material,bytes);
            }
            return true;
        }
        public void close(){
            batch.close();
            if(!published&&prepared.fullMaterial()!=null)releasePlates(prepared.fullMaterial().acquired());
            // All GL reads from these client buffers have returned, or the
            // batch was canceled. Retain the preparation slot until native
            // memory is returned, including on reload and partial publication.
            CompletableFuture.runAsync(()->{
                try{prepared.close();}
                finally{privatePixels.forEach(com.mojang.blaze3d.platform.NativeImage::close);}
            }).whenComplete((ignored,ex)->{
                if(ex!=null)Destiny2Mod.LOGGER.error("Dye staging cleanup failed",ex);
                Minecraft.getInstance().execute(SkinApplier::finished);
            });
            if(reserved)DyeResidency.reserve(0);
            if(!published){
                var manager=Minecraft.getInstance().getTextureManager();
                textures.forEach((id,texture)->{
                    if(manager.getTexture(id,null)==texture)manager.release(id);
                    else {texture.close();texture.releaseId();}
                });
            }
        }
    }
    private static boolean hasCoverage(BufferedImage image){
        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)if((image.getRGB(x,y)>>>24)>0)return true;
        return false;
    }
    private static boolean hasEmission(BufferedImage image){
        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){
            int pixel=image.getRGB(x,y);if((pixel>>>24)>0&&(pixel&0xffffff)!=0)return true;
        }return false;
    }
    private static ResourceLocation resolve(ResourceLocation base,String path){
        if(path.contains(":"))return ResourceLocation.parse(path);
        String folder=base.getPath().substring(0,base.getPath().lastIndexOf('/')+1);
        String relative=Path.of(folder).resolve(path).normalize().toString().replace('\\','/');
        if(path.startsWith("/")||relative.startsWith("../"))throw new IllegalArgumentException("Resource leaves namespace: "+path);
        return ResourceLocation.fromNamespaceAndPath(base.getNamespace(),path.startsWith("textures/")?path:relative);
    }
    private static ResourceLocation normalizeGeo(ResourceLocation location){
        String path=location.getPath();if(!path.startsWith("geo_models/"))path="geo_models/"+path;if(!path.endsWith(".json"))path+=".json";
        return ResourceLocation.fromNamespaceAndPath(location.getNamespace(),path);
    }
    public static ResourceLocation withSuffix(ResourceLocation location,String suffix){
        String path=location.getPath();if(path.endsWith(".png"))path=path.substring(0,path.length()-4);
        return ResourceLocation.fromNamespaceAndPath(location.getNamespace(),path+suffix+".png");
    }
    private static ResourceLocation manifest(ResourceLocation location){
        String path=location.getPath();if(path.endsWith(".png"))path=path.substring(0,path.length()-4);
        return ResourceLocation.fromNamespaceAndPath(location.getNamespace(),path+".dye.json");
    }
}
