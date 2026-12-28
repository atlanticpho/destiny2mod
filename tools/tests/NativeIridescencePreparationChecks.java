package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Shared shader lookup: source validation, pure resident binding and exact
 * half-float GPU storage. A hidden GL context is not client visual acceptance. */
public final class NativeIridescencePreparationChecks {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static final class Resources implements ResourceManager {
        final Path assets;final Map<ResourceLocation,byte[]> overrides=new HashMap<>();boolean deny;int opens,closes;
        Resources(Path assets){this.assets=assets;}
        @Override public Optional<Resource> getResource(ResourceLocation id){
            if(deny)throw new AssertionError("resident LUT requested a resource");
            var path=assets.resolve(id.getNamespace()).resolve(id.getPath());
            if(!overrides.containsKey(id)&&!Files.isRegularFile(path))return Optional.empty();
            return Optional.of(new Resource(null,()->{
                if(deny)throw new AssertionError("resident LUT opened a resource");opens++;
                var value=overrides.containsKey(id)?overrides.get(id):Files.readAllBytes(path);
                return new ByteArrayInputStream(value){@Override public void close()throws IOException{super.close();closes++;}};
            }));
        }
        @Override public Set<String> getNamespaces(){return Set.of();}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,Resource> listResources(String p,Predicate<ResourceLocation> f){return Map.of();}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String p,Predicate<ResourceLocation> f){return Map.of();}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
    private static void rejected(Resources resources,String why)throws Exception{
        try{NativeIridescenceTexture.read(resources);throw new AssertionError("invalid LUT accepted: "+why);}
        catch(IOException expected){check(resources.opens==resources.closes,"invalid input closes every source stream: "+why);}
    }
    private static NativeIridescenceTexture.Prepared cpu(Path assets)throws Exception{
        var resources=new Resources(assets);var prepared=NativeIridescenceTexture.INSTANCE.prepare(resources,InactiveProfiler.INSTANCE);
        check(resources.opens==2&&resources.closes==2,"prepare reads and closes only manifest plus declared pixel input");
        check(prepared.pixels().length==prepared.width()*prepared.height()*8,"prepared bytes retain exact source dimensions");
        check(!NativeIridescenceTexture.available()&&NativeIridescenceTexture.getTextureId()==0,"CPU preparation does not allocate or publish GPU storage");
        check(!NativeIridescenceTexture.bind(7),"cold bind neither allocates nor invents a sampler");
        var manifest=JsonParser.parseString(Files.readString(assets.resolve(NativeIridescenceTexture.MANIFEST.getNamespace()).resolve(NativeIridescenceTexture.MANIFEST.getPath()))).getAsJsonObject();
        var pixels=ResourceLocation.parse(manifest.get("resource").getAsString());
        var badSchema=new Resources(assets);var invalid=manifest.deepCopy();invalid.addProperty("format","RGBA8");badSchema.overrides.put(NativeIridescenceTexture.MANIFEST,invalid.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));rejected(badSchema,"format");
        var truncated=new Resources(assets);truncated.overrides.put(pixels,Arrays.copyOf(prepared.pixels(),prepared.pixels().length-1));rejected(truncated,"length");
        var mismatch=new Resources(assets);var changed=prepared.pixels().clone();changed[0]^=1;mismatch.overrides.put(pixels,changed);rejected(mismatch,"SHA");
        var nonfinite=new Resources(assets);var infinity=prepared.pixels().clone();infinity[0]=0;infinity[1]=0x7c;
        invalid=manifest.deepCopy();invalid.addProperty("pixel_bytes_sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(infinity)));
        nonfinite.overrides.put(pixels,infinity);nonfinite.overrides.put(NativeIridescenceTexture.MANIFEST,invalid.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));rejected(nonfinite,"half-float infinity with valid hash");
        return prepared;
    }
    private static void gpu(Path assets,NativeIridescenceTexture.Prepared prepared)throws Exception{
        check(GLFW.glfwInit(),"GLFW init");GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(32,32,"native iridescence preparation",0,0);check(window!=0,"hidden real driver context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            var resources=new Resources(assets);resources.deny=true;
            int host=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,host);
            GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,31);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS,2);
            NativeIridescenceTexture.INSTANCE.apply(prepared,resources,InactiveProfiler.INSTANCE);int first=NativeIridescenceTexture.getTextureId();
            check(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)==host,"GPU publication preserves host texture binding");
            check(GL11.glGetInteger(GL11.GL_UNPACK_ROW_LENGTH)==31&&GL11.glGetInteger(GL11.GL_UNPACK_SKIP_PIXELS)==2,"GPU publication preserves unpack state");
            check(NativeIridescenceTexture.available()&&GL11.glIsTexture(first),"apply publishes real GPU storage");
            check(NativeIridescenceTexture.bind(7)&&RenderSystem.getShaderTexture(7)==first,"Gear binding consumes only the published ID");
            check(NativeIridescenceTexture.bind(11)&&RenderSystem.getShaderTexture(11)==first,"opaque Lens shares the same resident lookup");
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,first);
            check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT)==GL30.GL_RGBA16F,"source half-float format preserved");
            ByteBuffer actual=MemoryUtil.memAlloc(prepared.pixels().length);
            try{GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL30.GL_HALF_FLOAT,actual);for(int i=0;i<prepared.pixels().length;i++)check(actual.get(i)==prepared.pixels()[i],"exact half-float bytes and source row order preserved");}
            finally{MemoryUtil.memFree(actual);}
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,host);
            NativeIridescenceTexture.INSTANCE.apply(prepared,resources,InactiveProfiler.INSTANCE);int next=NativeIridescenceTexture.getTextureId();
            check(next!=first&&!GL11.glIsTexture(first)&&GL11.glIsTexture(next),"next resource generation replaces and releases its own old storage");
            check(resources.opens==0,"publication and repeated draw bindings perform no resource I/O");
            NativeIridescenceTexture.INSTANCE.close();check(!NativeIridescenceTexture.available()&&!GL11.glIsTexture(next),"resource owner retires shared GPU storage");
            check(GL11.glGetError()==GL11.GL_NO_ERROR,"preparation and consumers produce no GL errors");GL11.glDeleteTextures(host);
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>2)throw new IllegalArgumentException("assets-dir [--gl]");
        var assets=Path.of(args[0]);var prepared=cpu(assets);boolean gl=List.of(args).contains("--gl");if(gl)gpu(assets,prepared);
        System.out.println("NativeIridescencePreparationChecks PASS checks="+checks+" pixel_bytes="+prepared.pixels().length+" actual_GL="+gl+" actual_client=false");
    }
}
