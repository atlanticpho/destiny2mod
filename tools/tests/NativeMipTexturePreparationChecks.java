package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Raw authored levels, source sampler parity and CPU/GPU ownership. --gl uses
 * a hidden real driver context; neither mode is an actual Minecraft client. */
public final class NativeMipTexturePreparationChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private record Expected(List<ResourceLocation> levels,boolean srgb,List<Float> lod,int anisotropy,List<Boolean> wrap,int minFilter){}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("new_mip_fixture",path);}
    private static ResourceLocation png(NativeLensRenderer.Texture texture){
        var id=ResourceLocation.parse(texture.texture);return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");
    }
    private static List<ResourceLocation> levels(NativeLensRenderer.Texture texture){return java.util.Arrays.stream(texture.mips).map(NativeMipTexturePreparationChecks::png).toList();}
    private static Expected exact(NativeMipTexture.Sampler sampler){return new Expected(sampler.levels(),sampler.srgb(),sampler.lod(),sampler.anisotropy(),sampler.wrap(),sampler.minFilter());}
    private static void originalSample(List<Expected> result,NativeLensRenderer.Texture t){
        if(t.mips!=null&&t.mips.length>=2)result.add(new Expected(levels(t),false,List.of(),0,List.of(),GL11.GL_NEAREST_MIPMAP_LINEAR));
    }
    private static void originalSample(List<Expected> result,NativeLensRenderer.Texture t,boolean srgb,float[] lod,int anisotropy,boolean[] wrap){
        if(anisotropy==0)originalSample(result,t);
        else result.add(new Expected(levels(t),srgb,List.of(lod[0],lod[1],lod[2],lod[3]),anisotropy,List.of(wrap[0],wrap[1]),GL11.GL_LINEAR_MIPMAP_LINEAR));
    }
    private static void originalLinear(List<Expected> result,NativeLensRenderer.Texture t,boolean srgb,boolean[] wrap){
        result.add(new Expected(levels(t),srgb,List.of(0f,0f,(float)t.mips.length-1,1f),1,List.of(wrap[0],wrap[1]),GL11.GL_LINEAR_MIPMAP_LINEAR));
    }
    /** Independent enumeration of the selected shader's final sampler inputs. */
    private static List<Expected> originalPlan(NativeLensRenderer.Layer l){
        var result=new ArrayList<Expected>();
        boolean pattern="d2_lens_gear_pattern_v1".equals(l.program),gear="d2_lens_gear_cube_v1".equals(l.program),flow="d2_gear_flow_v1".equals(l.program);
        if(pattern&&l.gear_variant==46)return result; // Analytic sourceBowArrow has no sampler inputs.
        boolean linearMask=pattern&&(l.gear_variant==16||l.gear_variant==48||l.gear_variant==57);
        if(linearMask)originalLinear(result,l.mask,l.mask_srgb,l.pattern_wrap);
        else if(l.mask_lod!=null)originalSample(result,l.mask,l.mask_srgb,l.mask_lod,l.mask_anisotropy,l.pattern_wrap);
        if(l.gear_variant!=54&&l.gear_variant!=55)for(var t:l.faces)originalSample(result,t);
        if(flow)for(int i=0;i<3;i++)originalSample(result,l.flow_textures[i]);
        if(gear||pattern){
            if((!pattern||l.gear_variant!=26&&l.gear_variant!=31&&l.gear_variant!=48&&l.gear_variant!=53&&l.gear_variant!=56&&l.gear_variant!=57&&l.gear_variant!=58&&(l.gear_variant<36||l.gear_variant>=40))&&l.gstack_anisotropy>0)
                originalSample(result,l.gstack,false,l.gstack_lod,l.gstack_anisotropy,l.pattern_wrap);
            if(pattern&&(l.gear_variant==26||l.gear_variant==27||l.gear_variant==32||l.gear_variant==34||l.gear_variant==52||l.gear_variant==56)){
                for(int i=0;i<3;i++)if(l.gear_variant==52||l.gear_variant==56)originalLinear(result,l.flow_textures[i],l.flow_srgb[i],l.flow_wrap[i]);else originalSample(result,l.flow_textures[i]);
            }
            if(pattern&&l.pattern_aux!=null)originalSample(result,l.pattern_aux);
        }
        if(pattern&&l.gear_variant==59){originalSample(result,l.gstack);originalSample(result,l.normal);}
        if(pattern&&l.gear_variant==43)originalSample(result,l.gstack);
        if(pattern&&l.gear_variant==48)originalLinear(result,l.gstack,l.gstack_srgb,l.pattern_wrap);
        if(pattern&&l.gear_variant==53)originalLinear(result,l.flow_textures[0],l.flow_srgb[0],l.flow_wrap[0]);
        if(pattern&&(l.gear_variant==54||l.gear_variant==55)){
            originalSample(result,l.normal,false,l.normal_lod,l.normal_anisotropy,l.pattern_wrap);
            originalSample(result,l.detail_normal,l.detail_normal_srgb,l.detail_normal_lod,1,l.detail_normal_wrap);
        }
        if(pattern&&(l.gear_variant==44||l.gear_variant==45||l.gear_variant>=60))for(var t:l.pattern_textures)originalSample(result,t);
        return result;
    }
    private static List<NativeMipTexture.Sampler> plan(NativeLensRenderer.Layer l){var result=new ArrayList<NativeMipTexture.Sampler>();NativeLensTextureReads.mipReads(l,result::add);return result;}
    private static int[] declarations(Path assets)throws Exception{
        var gson=new Gson();int profiles=0,layers=0,reads=0;var unique=new LinkedHashSet<NativeMipTexture.Sampler>();
        try(var paths=Files.walk(assets)){
            for(var path:paths.filter(Files::isRegularFile).filter(p->p.getFileName().toString().endsWith("_lens.json"))
                    .filter(p->assets.relativize(p).toString().replace('\\','/').contains("/native/")).sorted().toList()){
                NativeLensRenderer.Profile p;try(var reader=Files.newBufferedReader(path)){p=gson.fromJson(reader,NativeLensRenderer.Profile.class);}
                profiles++;for(int i=0;i<p.layers.length;i++){
                    var actual=plan(p.layers[i]);var expected=originalPlan(p.layers[i]);
                    check(actual.stream().map(NativeMipTexturePreparationChecks::exact).toList().equals(expected),"actual authored sampler/order mismatch "+path+"#"+i);
                    unique.addAll(actual);layers++;reads+=actual.size();
                }
            }
        }
        check(profiles>0&&layers>0&&reads>0,"actual authored declarations visited");
        return new int[]{profiles,layers,reads,unique.size()};
    }
    private static final class Resources implements ResourceManager {
        final Map<ResourceLocation,byte[]> files;final AtomicInteger opens=new AtomicInteger(),closes=new AtomicInteger(),closeCalls=new AtomicInteger();
        ResourceLocation failing;RuntimeException runtime;Error error;
        Resources(Map<ResourceLocation,byte[]> files){this.files=files;}
        @Override public Optional<Resource> getResource(ResourceLocation location){
            if(location.equals(failing)){if(runtime!=null)throw runtime;if(error!=null)throw error;}
            var bytes=files.get(location);return bytes==null?Optional.empty():Optional.of(new Resource(null,()->{
                opens.incrementAndGet();return new ByteArrayInputStream(bytes){
                    private boolean retired;
                    @Override public void close()throws IOException{
                        super.close();closeCalls.incrementAndGet();
                        // NativeImage.read closes its input itself; the caller's
                        // try-with-resources may close that same stream again.
                        if(!retired){retired=true;closes.incrementAndGet();}
                    }
                };
            },()->ResourceMetadata.EMPTY));
        }
        @Override public Set<String> getNamespaces(){return Set.of("new_mip_fixture");}
        @Override public List<Resource> getResourceStack(ResourceLocation location){return getResource(location).map(List::of).orElse(List.of());}
        @Override public Map<ResourceLocation,Resource> listResources(String path,Predicate<ResourceLocation> filter){throw new AssertionError("raw batch must not discover unused resources");}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String path,Predicate<ResourceLocation> filter){throw new AssertionError("raw batch must not discover unused resources");}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static byte[] image(int width,int height,int seed)throws Exception{
        var image=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<height;y++)for(int x=0;x<width;x++)image.setRGB(x,y,((x+y+seed)%3==0?0x40000000:0xff000000)|((x*37+seed*53)&255)<<16|((y*31+seed*19)&255)<<8|((x+y+seed*7)&255));
        var output=new ByteArrayOutputStream();check(ImageIO.write(image,"png",output),"fixture PNG encoder");return output.toByteArray();
    }
    private static NativeLensRenderer.Texture chain(){
        var source=new NativeLensRenderer.Texture();source.texture="new_mip_fixture:unused_top";source.mips=new NativeLensRenderer.Texture[3];
        for(int i=0;i<3;i++){var t=new NativeLensRenderer.Texture();t.texture="new_mip_fixture:raw_level"+i;source.mips[i]=t;}return source;
    }
    private static Resources resources(NativeLensRenderer.Texture texture)throws Exception{
        var files=new LinkedHashMap<ResourceLocation,byte[]>();for(int i=0;i<3;i++)files.put(png(texture.mips[i]),image(Math.max(1,4>>i),Math.max(1,2>>i),i+1));return new Resources(files);
    }
    @SuppressWarnings("unchecked") private static Map<ResourceLocation,NativeImage> images(NativeMipTexture.Batch batch)throws Exception{
        var field=batch.getClass().getDeclaredField("images");field.setAccessible(true);return (Map<ResourceLocation,NativeImage>)field.get(batch);
    }
    private static void closed(NativeImage image){try{image.getPixelRGBA(0,0);throw new AssertionError("raw CPU image remains allocated");}catch(IllegalStateException expected){checks++;}}
    private static List<NativeMipTexture.Sampler> variants(NativeLensRenderer.Texture texture){
        return List.of(NativeMipTexture.sampled(texture),NativeMipTexture.authored(texture,true,new float[]{.25f,0,2,1},4,new boolean[]{true,false},21),
            NativeMipTexture.authored(texture,false,new float[]{-.5f,0,2,1},2,new boolean[]{false,true},20));
    }
    private static void cpu()throws Exception{
        var texture=chain();var resource=resources(texture);var variants=variants(texture);var requested=new ArrayList<>(variants);requested.addAll(variants);
        var batch=NativeMipTexture.prepare(resource,requested);var owned=new ArrayList<>(images(batch).values());
        check(resource.opens.get()==3&&resource.closes.get()==3&&owned.size()==3,"sampler variants and duplicate requests share each raw level decode exactly once: opens="+resource.opens+" closed_streams="+resource.closes+" close_calls="+resource.closeCalls+" images="+owned.size());
        for(var entry:images(batch).entrySet())try(var expected=NativeImage.read(new ByteArrayInputStream(resource.files.get(entry.getKey())))){
            var actual=entry.getValue();check(actual.getWidth()==expected.getWidth()&&actual.getHeight()==expected.getHeight(),"raw rectangular mip dimensions preserved");
            for(int y=0;y<actual.getHeight();y++)for(int x=0;x<actual.getWidth();x++)check(actual.getPixelRGBA(x,y)==expected.getPixelRGBA(x,y),"exact raw PNG RGBA pixel preserved");
        }
        var sampler=variants.getFirst();String legacy="Key[levels="+sampler.levels()+", srgb="+sampler.srgb()+", lod="+sampler.lod()+", anisotropy="+sampler.anisotropy()+", wrap="+sampler.wrap()+", minFilter="+sampler.minFilter()+"]";
        check(NativeMipTexture.location(sampler).equals(ResourceLocation.fromNamespaceAndPath("destiny2mod","native_mips/"+UUID.nameUUIDFromBytes(legacy.getBytes(java.nio.charset.StandardCharsets.UTF_8)))),"generated resource identity remains exact original Key UUID");
        try{sampler.levels().clear();throw new AssertionError("mutable sampler levels exposed");}catch(UnsupportedOperationException expected){checks++;}
        var lod=new float[]{.5f,0,2,1};var wrap=new boolean[]{true,false};var fixed=NativeMipTexture.authored(texture,true,lod,8,wrap,21);
        lod[0]=99;wrap[0]=false;texture.mips[0].texture="new_mip_fixture:changed_after_compile";
        check(fixed.lod().getFirst()==.5f&&fixed.wrap().getFirst()&&fixed.levels().getFirst().equals(sampler.levels().getFirst()),"sampler owns fixed source vector/list snapshot");
        batch.close();batch.close();for(var image:owned)closed(image);
        try{batch.upload(null);throw new AssertionError("closed batch accepted upload");}catch(IllegalStateException expected){checks++;}
        texture=chain();var twentyOne=NativeMipTexture.authored(texture,true,new float[]{0,0,2,1},1,new boolean[]{true,true},21);
        check(twentyOne.equals(NativeMipTexture.authored(texture,true,new float[]{0,0,2,1},1,new boolean[]{true,true},85)),"original 21/85 filtering shares one sampler key");
        check(!twentyOne.equals(NativeMipTexture.authored(texture,true,new float[]{0,0,2,1},1,new boolean[]{true,true},20)),"source20 nearest-mip remains a separate sampler");
        var one=new NativeLensRenderer.Texture();one.texture="new_mip_fixture:single";one.mips=new NativeLensRenderer.Texture[]{new NativeLensRenderer.Texture()};
        check(NativeMipTexture.sampled(one)==null,"single-level ordinary sample remains SimpleTexture");
        try(var empty=NativeMipTexture.prepare(resource,List.of())){check(images(empty).isEmpty(),"empty plan performs no raw reads");}
        // Exercise the actual image decoder's failure path, independent of authored mip dimensions.
        var bad=resources(texture);bad.files.put(png(texture.mips[1]),new byte[]{1,2,3,4});
        try(var unexpected=NativeMipTexture.prepare(bad,List.of(NativeMipTexture.sampled(texture)))){
            throw new AssertionError("undecodable mip accepted");
        }catch(IOException expected){checks++;}
        check(bad.opens.get()==2&&bad.closes.get()==2,"decode failure closes all opened raw streams");
        for(boolean fatal:List.of(false,true)){
            var failed=resources(texture);failed.failing=png(texture.mips[1]);var runtime=new IllegalArgumentException("original raw resource failure");var error=new AssertionError("original raw resource error");
            if(fatal)failed.error=error;else failed.runtime=runtime;
            try{NativeMipTexture.prepare(failed,List.of(NativeMipTexture.sampled(texture)));throw new AssertionError("raw provider failure became success");}
            catch(RuntimeException caught){check(!fatal&&caught==runtime,"raw RuntimeException identity preserved");}
            catch(Error caught){check(fatal&&caught==error,"raw Error identity preserved");}
            check(failed.opens.get()==1&&failed.closes.get()==1,"partial raw preparation closes prior stream");
        }
    }
    private static void gpu()throws Exception{
        check(GLFW.glfwInit(),"GLFW init");GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(32,32,"native mip preparation check",0,0);check(window!=0,"hidden driver context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            for(boolean staged:List.of(false,true)){
            var texture=chain();var resource=resources(texture);var samplers=variants(texture);var manager=new TextureManager(resource);
            int external=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,external);
            Throwable bodyFailure=null;
            var borrowed=new ArrayList<NativeImage>();
            try(var batch=NativeMipTexture.prepare(resource,samplers);var transfers=new PreparedTextureUploads.Batch()){
                borrowed.addAll(images(batch).values());int preparedReads=resource.opens.get();
                var originalPixels=new java.util.IdentityHashMap<NativeImage,Integer>();for(var image:borrowed)originalPixels.put(image,image.getPixelRGBA(0,0));
                if(staged){try(var scope=transfers.bind()){batch.upload(manager);}}
                else batch.upload(manager);
                check(resource.opens.get()==preparedReads,"render upload performs no raw file IO or PNG decode");
                check(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)==external,"upload preserves host texture binding");
                if(staged){
                    check(transfers.pending()&&transfers.slices()==0,"scoped registration queues transfers without claiming GPU readiness");
                    int steps=0;
                    while(transfers.pending()){
                        for(var image:borrowed)check(image.getPixelRGBA(0,0)==originalPixels.get(image),"borrowed mip image remains alive and unchanged before each transfer step");
                        try(var state=UploadState.textures()){
                            check(transfers.advance(state),"pending staged upload advances one allocation/row/finalization step");steps++;
                        }
                        check(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)==external,"host binding restored between upload budgets");
                    }
                    long expectedBytes=0;for(var sampler:samplers)for(var location:sampler.levels()){
                        var image=images(batch).get(location);expectedBytes+=(long)image.getWidth()*image.getHeight()*image.format().components();
                    }
                    check(steps>samplers.size()&&transfers.slices()>0&&transfers.bytes()==expectedBytes,"all original sampler levels drained exactly once");
                    transfers.close();for(var image:borrowed)check(image.getWidth()>0&&image.getPixelRGBA(0,0)==originalPixels.get(image),"transfer completion/close retains caller-owned raw images");
                }
                batch.upload(manager);check(resource.opens.get()==preparedReads,"repeat upload reuses registered sampler without IO");
                for(var sampler:samplers){
                    check(NativeMipTexture.uploaded(sampler),"sampler recorded after real registration");
                    var actual=manager.getTexture(NativeMipTexture.location(sampler),null);check(actual instanceof NativeMipTexture,"TM holds actual authored texture");
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D,actual.getId());
                    for(int level=0;level<sampler.levels().size();level++){
                        int width=Math.max(1,4>>level),height=Math.max(1,2>>level);
                        check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,level,GL11.GL_TEXTURE_WIDTH)==width&&GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,level,GL11.GL_TEXTURE_HEIGHT)==height,"driver mip dimensions match raw rectangular source");
                        check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,level,GL11.GL_TEXTURE_INTERNAL_FORMAT)==(sampler.anisotropy()>0&&sampler.srgb()?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8),"original RGBA8/sRGB allocation preserved");
                        ByteBuffer pixels=MemoryUtil.memAlloc(width*height*4).order(ByteOrder.nativeOrder());try{
                            GL11.glGetTexImage(GL11.GL_TEXTURE_2D,level,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
                            var expected=images(batch).get(sampler.levels().get(level));
                            for(int y=0;y<height;y++)for(int x=0;x<width;x++)check(pixels.getInt((y*width+x)*4)==expected.getPixelRGBA(x,y),"actual driver mip texel matches exact raw RGBA");
                        }finally{MemoryUtil.memFree(pixels);}
                    }
                    check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL)==2,"source max mip level preserved");
                    check(GL11.glGetTexParameterf(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MIN_LOD)==(sampler.anisotropy()>0?sampler.lod().get(1):0f),"source minimum LOD preserved");
                    check(GL11.glGetTexParameterf(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LOD)==(sampler.anisotropy()>0?sampler.lod().get(2):2f),"source maximum LOD preserved");
                    check(GL11.glGetTexParameterf(GL11.GL_TEXTURE_2D,GL14.GL_TEXTURE_LOD_BIAS)==(sampler.anisotropy()>0?sampler.lod().get(0):0f),"source LOD bias preserved");
                    if(sampler.anisotropy()>0){
                        check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER)==sampler.minFilter(),"source minification filter preserved");
                        check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S)==(sampler.wrap().get(0)?GL11.GL_REPEAT:GL12.GL_CLAMP_TO_EDGE),"source S wrap preserved");
                        check(GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T)==(sampler.wrap().get(1)?GL11.GL_REPEAT:GL12.GL_CLAMP_TO_EDGE),"source T wrap preserved");
                    }
                }
                check(GL11.glGetError()==GL11.GL_NO_ERROR,"real uploads without GL error");
            }catch(Exception|Error failure){bodyFailure=failure;throw failure;
            }finally{
                try{
                    // TM.safeClose consults Minecraft's missing-texture singleton;
                    // this hidden context deliberately has no Minecraft instance.
                    for(var sampler:samplers){
                        var owned=manager.getTexture(NativeMipTexture.location(sampler),null);
                        if(owned instanceof NativeMipTexture){try{owned.close();}finally{owned.releaseId();}}
                    }
                    GL11.glDeleteTextures(external);
                    var cache=NativeMipTexture.class.getDeclaredField("CACHE");cache.setAccessible(true);((Map<?,?>)cache.get(null)).clear();
                }catch(Exception|Error cleanup){if(bodyFailure!=null)bodyFailure.addSuppressed(cleanup);else throw cleanup;}
            }
            for(var image:borrowed)closed(image);
            }
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>3)throw new IllegalArgumentException("assetsdir [report] [--gl]");
        var assets=Path.of(args[0]).toAbsolutePath().normalize();boolean gl=List.of(args).contains("--gl");
        var declaration=declarations(assets);cpu();if(gl)gpu();
        var report=new LinkedHashMap<String,Object>();report.put("checks",checks);report.put("profiles",declaration[0]);report.put("layers",declaration[1]);report.put("native_binding_calls",declaration[2]);report.put("unique_samplers",declaration[3]);report.put("actual_gl",gl);report.put("actual_client",false);
        report.put("gl_upload_modes",gl?List.of("immediate","staged"):List.of());
        if(args.length>=2&&!args[1].equals("--gl"))Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));
        System.out.println("NativeMipTexturePreparationChecks PASS checks="+checks+" profiles="+declaration[0]+" layers="+declaration[1]+" samplers="+declaration[3]+" actual_GL="+gl+" actual_client=false");
    }
}
