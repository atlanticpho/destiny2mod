package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Actual cube declarations, worker-only file reads and exact resident GL
 * storage. Hidden-driver checks are not Minecraft visual acceptance. */
public final class NativeBowCubePreparationChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static final class Resources implements ResourceManager {
        final Path assets;boolean deny;int opens,closes,closeCalls;
        Resources(Path assets){this.assets=assets;}
        @Override public Optional<Resource> getResource(ResourceLocation id){
            if(deny)throw new AssertionError("resident cube reopened a resource");
            var path=assets.resolve(id.getNamespace()).resolve(id.getPath());
            if(!Files.isRegularFile(path))return Optional.empty();
            return Optional.of(new Resource(null,()->{
                if(deny)throw new AssertionError("resident cube opened a resource");opens++;
                return new java.io.FilterInputStream(Files.newInputStream(path)){
                    private boolean retired;
                    @Override public void close()throws IOException{
                        super.close();closeCalls++;
                        // NativeImage.read closes its input; the caller's
                        // resource block can close that same stream again.
                        if(!retired){retired=true;closes++;}
                    }
                };
            }));
        }
        @Override public Set<String> getNamespaces(){return Set.of();}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter){return Map.of();}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter){return Map.of();}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static Set<NativeBowCubeTexture.Source> declarations(Path assets)throws Exception{
        var sources=new LinkedHashSet<NativeBowCubeTexture.Source>();var gson=new Gson();int layers=0;
        try(var paths=Files.walk(assets)){
            for(var file:paths.filter(Files::isRegularFile).filter(p->p.getFileName().toString().endsWith("_lens.json")).toList()){
                NativeLensRenderer.Profile profile;try(var reader=Files.newBufferedReader(file)){profile=gson.fromJson(reader,NativeLensRenderer.Profile.class);}
                for(var layer:profile.layers)if(layer.gear_variant==54||layer.gear_variant==55){
                    layers++;var source=NativeBowCubeTexture.source(layer.faces,layer.cube_srgb);sources.add(source);
                    check(source.faces().size()==6,"actual native cube has six faces");
                    for(int face=0;face<6;face++)for(int level=0;level<layer.faces[face].mips.length;level++){
                        var raw=ResourceLocation.parse(layer.faces[face].mips[level].texture);
                        check(source.faces().get(face).get(level).equals(ResourceLocation.fromNamespaceAndPath(raw.getNamespace(),"textures/"+raw.getPath()+".png")),"source face/mip order preserved");
                    }
                }
            }
        }
        check(layers>0&&!sources.isEmpty(),"actual cube consumers discovered");
        check(sources.size()<layers,"identical actual layer cubes share the resident identity");
        return sources;
    }
    private static void cpu(Path assets,Set<NativeBowCubeTexture.Source> sources)throws Exception{
        var resources=new Resources(assets);var repeated=new ArrayList<>(sources);repeated.addAll(sources);
        int unique=(int)sources.stream().flatMap(s->s.faces().stream()).flatMap(List::stream).distinct().count();
        try(var prepared=NativeBowCubeTexture.prepare(resources,repeated)){
            check(resources.opens==unique&&resources.closes==unique,"worker decodes each distinct face/mip once and closes every stream: opens="+resources.opens+" streams_closed="+resources.closes+" close_calls="+resources.closeCalls+" unique_files="+unique);
            for(var source:sources){check(!NativeBowCubeTexture.uploaded(source),"CPU preparation publishes no GPU cube");check(NativeBowCubeTexture.bind(source)==null,"cold bind consumes absence without loading or touching GL");}
            resources.deny=true;
        }
        var source=sources.iterator().next();var badFaces=new ArrayList<>(source.faces());
        var badChain=new ArrayList<>(badFaces.getLast());badChain.set(badChain.size()-1,badChain.getFirst());badFaces.set(5,badChain);
        var malformed=new NativeBowCubeTexture.Source(badFaces,source.srgb());var bad=new Resources(assets);
        try{NativeBowCubeTexture.prepare(bad,List.of(malformed));throw new AssertionError("invalid cube mip dimensions accepted");}
        catch(IOException expected){check(bad.opens==bad.closes,"failed worker preparation closes all opened resources");}
    }
    private static final class Textures extends TextureManager {
        final Map<ResourceLocation,AbstractTexture> values=new LinkedHashMap<>();
        Textures(ResourceManager resources){super(resources);}
        @Override public void register(ResourceLocation id,AbstractTexture texture){values.put(id,texture);}
        @Override public AbstractTexture getTexture(ResourceLocation id,AbstractTexture fallback){return values.getOrDefault(id,fallback);}
        @Override public void release(ResourceLocation id){var texture=values.remove(id);if(texture!=null)texture.close();}
    }
    private static ResourceLocation leaseLocation(NativeMuzzleFlash.MaskLease lease)throws Exception{
        var targetField=lease.getClass().getDeclaredField("target");targetField.setAccessible(true);var target=targetField.get(lease);
        var location=target.getClass().getDeclaredField("location");location.setAccessible(true);return (ResourceLocation)location.get(target);
    }
    private static void muzzleTargets(ResourceManager resources)throws Exception{
        var textures=new Textures(resources);var type=Class.forName(NativeMuzzleFlash.class.getName()+"$MaskPool");
        var constructor=type.getDeclaredConstructor(TextureManager.class,int.class,int.class);constructor.setAccessible(true);
        var acquire=type.getDeclaredMethod("acquire");acquire.setAccessible(true);var close=type.getDeclaredMethod("close");close.setAccessible(true);
        var pool=constructor.newInstance(textures,13,7);
        var a=(NativeMuzzleFlash.MaskLease)acquire.invoke(pool);var b=(NativeMuzzleFlash.MaskLease)acquire.invoke(pool);var c=(NativeMuzzleFlash.MaskLease)acquire.invoke(pool);
        var first=leaseLocation(a);var second=leaseLocation(b);var third=leaseLocation(c);
        check(Set.of(first,second,third).size()==3,"concurrent shots and spatial expansions own independent output storage");
        var ids=new ArrayList<Integer>();
        for(var texture:textures.values.values()){
            int id=texture.getId();ids.add(id);GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);
            check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH)==13&&GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT)==7,"all output slots use final source dimensions");
            check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT)==GL30.GL_RGBA16F,"initial output storage uses final HDR format");
        }
        a.close();var reused=(NativeMuzzleFlash.MaskLease)acquire.invoke(pool);
        check(leaseLocation(reused).equals(first)&&textures.values.size()==3,"session retirement reuses existing output without allocation");
        close.invoke(pool);check(textures.values.isEmpty(),"resource retirement releases every output slot");
        for(int id:ids)check(!GL11.glIsTexture(id),"resource retirement deletes real GPU output storage");
        var replacement=constructor.newInstance(textures,17,11);var ready=textures.values.keySet().iterator().next();
        b.close();c.close();reused.close();
        var current=(NativeMuzzleFlash.MaskLease)acquire.invoke(replacement);
        check(leaseLocation(current).equals(ready)&&textures.values.size()==1,"old-generation lease retirement cannot contaminate the replacement pool");
        current.close();close.invoke(replacement);
    }
    private static void gpu(Path assets,Set<NativeBowCubeTexture.Source> sources)throws Exception{
        check(GLFW.glfwInit(),"GLFW init");GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(32,32,"native cube preparation",0,0);check(window!=0,"hidden real driver context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            var resources=new Resources(assets);
            muzzleTargets(resources);
            try(var batch=NativeBowCubeTexture.prepare(resources,sources)){
                resources.deny=true;int reads=resources.opens;
                int previous=GL11.glGenTextures();GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,previous);
                GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,37);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,3);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS,2);
                batch.upload();batch.upload();
                check(resources.opens==reads,"GPU preparation and repeat publication perform no file I/O");
                check(GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP)==previous,"cube upload restores host binding");
                check(GL11.glGetInteger(GL11.GL_UNPACK_ROW_LENGTH)==37&&GL11.glGetInteger(GL11.GL_UNPACK_SKIP_ROWS)==3&&GL11.glGetInteger(GL11.GL_UNPACK_SKIP_PIXELS)==2,"cube upload restores unpack strides");
                GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,0);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS,0);
                for(var source:sources){
                    check(NativeBowCubeTexture.uploaded(source),"resident cube published");
                    try(var binding=NativeBowCubeTexture.bind(source)){
                        check(binding!=null,"resident draw binding available");
                        GL13.glActiveTexture(GL13.GL_TEXTURE0+12);
                        for(int face=0;face<6;face++)for(int level=0;level<source.faces().get(face).size();level++){
                            var id=source.faces().get(face).get(level);var image=ImageIO.read(assets.resolve(id.getNamespace()).resolve(id.getPath()).toFile());
                            int width=image.getWidth();
                            check(GL11.glGetTexLevelParameteri(GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X+face,level,GL11.GL_TEXTURE_WIDTH)==width,"GPU face dimensions equal authored mip");
                            check(GL11.glGetTexLevelParameteri(GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X+face,level,GL11.GL_TEXTURE_INTERNAL_FORMAT)==(source.srgb()?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8),"original cube color format preserved");
                            ByteBuffer pixels=MemoryUtil.memAlloc(width*width*4).order(ByteOrder.nativeOrder());
                            try{
                                GL11.glGetTexImage(GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X+face,level,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
                                for(int y=0;y<width;y++)for(int x=0;x<width;x++){
                                    int argb=image.getRGB(x,y),rgba=((argb>>>16)&255)|(((argb>>>8)&255)<<8)|((argb&255)<<16)|(argb&0xff000000);
                                    check(pixels.getInt((y*width+x)*4)==rgba,"GPU face texels equal source row order and RGBA");
                                }
                            }finally{MemoryUtil.memFree(pixels);}
                        }
                    }
                }
                check(resources.opens==reads,"draw binds never read prepared resources");
                check(GL11.glGetError()==GL11.GL_NO_ERROR,"cube preparation and consumption produce no GL errors");
                NativeBowCubeTexture.clear();for(var source:sources)check(!NativeBowCubeTexture.uploaded(source),"resource reload retires resident cube");
                GL11.glDeleteTextures(previous);
            }
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>2)throw new IllegalArgumentException("assets-dir [--gl]");
        var assets=Path.of(args[0]);var sources=declarations(assets);cpu(assets,sources);boolean gl=List.of(args).contains("--gl");if(gl)gpu(assets,sources);
        System.out.println("NativeBowCubePreparationChecks PASS checks="+checks+" unique_cubes="+sources.size()+" actual_GL="+gl+" actual_client=false");
    }
}
