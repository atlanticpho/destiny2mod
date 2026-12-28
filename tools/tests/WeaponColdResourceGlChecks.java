package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge;
import com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Real driver checks, no Minecraft instance, world, Iris pipeline or MRT update. */
public final class WeaponColdResourceGlChecks {
    private static int checks;
    private static final int[] PACK={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL12.GL_PACK_IMAGE_HEIGHT,
        GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SKIP_ROWS,GL12.GL_PACK_SKIP_IMAGES,GL11.GL_PACK_SWAP_BYTES,GL11.GL_PACK_LSB_FIRST,
        GL42.GL_PACK_COMPRESSED_BLOCK_WIDTH,GL42.GL_PACK_COMPRESSED_BLOCK_HEIGHT,GL42.GL_PACK_COMPRESSED_BLOCK_DEPTH,GL42.GL_PACK_COMPRESSED_BLOCK_SIZE};
    private static final int[] UNPACK={GL11.GL_UNPACK_ALIGNMENT,GL11.GL_UNPACK_ROW_LENGTH,GL12.GL_UNPACK_IMAGE_HEIGHT,
        GL11.GL_UNPACK_SKIP_PIXELS,GL11.GL_UNPACK_SKIP_ROWS,GL12.GL_UNPACK_SKIP_IMAGES,GL11.GL_UNPACK_SWAP_BYTES,GL11.GL_UNPACK_LSB_FIRST,
        GL42.GL_UNPACK_COMPRESSED_BLOCK_WIDTH,GL42.GL_UNPACK_COMPRESSED_BLOCK_HEIGHT,GL42.GL_UNPACK_COMPRESSED_BLOCK_DEPTH,GL42.GL_UNPACK_COMPRESSED_BLOCK_SIZE};
    private static void check(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    private static Field field(Class<?> owner,String name)throws Exception{var f=owner.getDeclaredField(name);f.setAccessible(true);return f;}
    private static int integer(Class<?> owner,String name)throws Exception{return field(owner,name).getInt(null);}
    private static ResourceProvider resources(Path assets,AtomicInteger reads){
        return id->{
            var file=assets.resolve(id.getNamespace()).resolve(id.getPath());
            String name="assets/"+id.getNamespace()+"/"+id.getPath();
            if(!Files.isRegularFile(file)&&WeaponColdResourceGlChecks.class.getClassLoader().getResource(name)==null)return Optional.empty();
            return Optional.of(new Resource(null,()->{
                reads.incrementAndGet();
                if(Files.isRegularFile(file))return Files.newInputStream(file);
                var input=WeaponColdResourceGlChecks.class.getClassLoader().getResourceAsStream(name);
                if(input==null)throw new FileNotFoundException(name);return input;
            }));
        };
    }
    private static ResourceProvider invalid(ResourceProvider real,String shader){
        return id->id.getPath().equals("shaders/program/"+shader+".fsh")
            ?Optional.of(new Resource(null,()->new ByteArrayInputStream("#version 330\nthis is an actual shader syntax error\n".getBytes(StandardCharsets.UTF_8))))
            :real.getResource(id);
    }
    private static int shader(int type,String source){
        int id=GL20.glCreateShader(type);GL20.glShaderSource(id,source);GL20.glCompileShader(id);
        check(GL20.glGetShaderi(id,GL20.GL_COMPILE_STATUS)!=0,GL20.glGetShaderInfoLog(id));return id;
    }
    private static int hostProgram(){
        int v=shader(GL20.GL_VERTEX_SHADER,"#version 330\nvoid main(){gl_Position=vec4(0,0,0,1);}"),
            f=shader(GL20.GL_FRAGMENT_SHADER,"#version 330\nout vec4 color;void main(){color=vec4(.25);}");
        int id=GL20.glCreateProgram();GL20.glAttachShader(id,v);GL20.glAttachShader(id,f);GL20.glLinkProgram(id);
        check(GL20.glGetProgrami(id,GL20.GL_LINK_STATUS)!=0,GL20.glGetProgramInfoLog(id));GL20.glDeleteShader(v);GL20.glDeleteShader(f);return id;
    }
    private static int[] dyeLocations()throws Exception{
        var result=new int[6];String[] names={"fieldsLocation","recipesLocation","modeLocation","shellCountLocation","shellMaskLocation","shellColorsLocation"};
        for(int i=0;i<result.length;i++)result[i]=integer(NativeDynamicDyePbr.class,names[i]);return result;
    }
    @SuppressWarnings("unchecked") private static Map<String,Integer> opaqueLocations()throws Exception{
        return (Map<String,Integer>)field(SourceOpaquePbrAtlas.class,"LOCATIONS").get(null);
    }
    private static void sharedPrograms(ResourceProvider real,AtomicInteger reads,int host)throws Exception{
        GL20.glUseProgram(host);NativeDynamicDyePbr.prepareProgram(real);
        check(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==host,"dye prepare host program");
        int dye=integer(NativeDynamicDyePbr.class,"program"),vao=integer(NativeDynamicDyePbr.class,"vao");int[] locations=dyeLocations();
        check(GL20.glIsProgram(dye)&&vao>0,"prepared dye program/VAO name");
        int hostVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);GL30.glBindVertexArray(vao);
        check(GL30.glIsVertexArray(vao),"prepared dye VAO is a real driver object when bound");GL30.glBindVertexArray(hostVao);
        for(int location:locations)check(location>=0,"prepared dye uniform");
        int preparedReads=reads.get();NativeDynamicDyePbr.clear();
        check(reads.get()==preparedReads&&integer(NativeDynamicDyePbr.class,"program")==dye&&integer(NativeDynamicDyePbr.class,"vao")==vao,"material clear preserves shared dye resources without IO");
        check(Arrays.equals(locations,dyeLocations())&&GL20.glIsProgram(dye),"material clear preserves dye locations");
        try{NativeDynamicDyePbr.prepareProgram(invalid(real,"native_dye_pbr"));throw new AssertionError("bad dye candidate accepted");}catch(IOException expected){checks++;}
        check(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==host&&integer(NativeDynamicDyePbr.class,"program")==dye&&Arrays.equals(locations,dyeLocations())&&GL20.glIsProgram(dye),"failed dye candidate preserves old generation and host");
        NativeDynamicDyePbr.prepareProgram(real);
        check(integer(NativeDynamicDyePbr.class,"program")!=dye&&!GL20.glIsProgram(dye)&&!GL30.glIsVertexArray(vao),"successful dye reload retires old program/VAO");
        check(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==host,"successful dye reload restores host");

        SourceOpaquePbrAtlas.reload(real);
        int opaque=integer(SourceOpaquePbrAtlas.class,"program");
        check(GL20.glIsProgram(opaque)&&GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==host,"prepared opaque program and host");
        int sampler=GL20.glGetUniformLocation(opaque,"Sampler0");check(sampler>=0,"actual opaque sampler location");opaqueLocations().put("Sampler0",sampler);
        preparedReads=reads.get();SourceOpaquePbrAtlas.clear();
        check(reads.get()==preparedReads&&integer(SourceOpaquePbrAtlas.class,"program")==opaque&&GL20.glIsProgram(opaque)&&opaqueLocations().get("Sampler0")==sampler,"owner clear preserves opaque program/location cache without IO");
        try{SourceOpaquePbrAtlas.reload(invalid(real,"source_opaque_pbr"));throw new AssertionError("bad opaque candidate accepted");}catch(IOException expected){checks++;}
        check(integer(SourceOpaquePbrAtlas.class,"program")==opaque&&GL20.glIsProgram(opaque)&&opaqueLocations().get("Sampler0")==sampler&&GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==host,"failed opaque candidate preserves old generation and host");
        SourceOpaquePbrAtlas.reload(real);
        check(integer(SourceOpaquePbrAtlas.class,"program")!=opaque&&!GL20.glIsProgram(opaque)&&opaqueLocations().isEmpty(),"successful opaque reload retires old program and uniform locations");
        check(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==host,"successful opaque reload restores host");
    }
    private static void pixelDefaults(int[] keys){for(int i=0;i<keys.length;i++)GL11.glPixelStorei(keys[i],i==0?1:0);}
    private static int texture(int width,int height,byte[] pixels){
        int id=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);
        var bytes=BufferUtils.createByteBuffer(pixels.length);bytes.put(pixels).flip();
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,width,height,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);return id;
    }
    private static int frame(int target,int first,int second){
        int id=GL30.glGenFramebuffers();GL30.glBindFramebuffer(target,id);
        GL30.glFramebufferTexture2D(target,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,first,0);
        GL30.glFramebufferTexture2D(target,GL30.GL_COLOR_ATTACHMENT1,GL11.GL_TEXTURE_2D,second,0);
        if(target==GL30.GL_READ_FRAMEBUFFER)GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT1);else GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT1);
        check(GL30.glCheckFramebufferStatus(target)==GL30.GL_FRAMEBUFFER_COMPLETE,"external framebuffer fixture");return id;
    }
    private static int buffer(int target){int id=GL15.glGenBuffers();GL15.glBindBuffer(target,id);GL15.glBufferData(target,256,GL15.GL_STATIC_DRAW);return id;}
    private static Map<String,Object> state(){
        var result=new LinkedHashMap<String,Object>();
        for(int key:new int[]{GL30.GL_READ_FRAMEBUFFER_BINDING,GL30.GL_DRAW_FRAMEBUFFER_BINDING,GL11.GL_READ_BUFFER,GL13.GL_ACTIVE_TEXTURE,GL11.GL_TEXTURE_BINDING_2D,GL21.GL_PIXEL_PACK_BUFFER_BINDING,GL21.GL_PIXEL_UNPACK_BUFFER_BINDING,GL20.GL_CURRENT_PROGRAM})result.put("state"+key,GL11.glGetInteger(key));
        for(int[] keys:List.of(PACK,UNPACK))for(int key:keys)result.put("pixelstore"+key,GL11.glGetInteger(key));
        for(int target=0;target<8;target++){
            var mask=BufferUtils.createByteBuffer(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,target,mask);
            result.put("mask"+target,List.of(mask.get(0),mask.get(1),mask.get(2),mask.get(3)));
        }
        return result;
    }
    private static byte[] pixels(int texture,int count){
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),bound=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),pbo=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] saved=Arrays.stream(PACK).map(GL11::glGetInteger).toArray();
        try{
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);pixelDefaults(PACK);GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
            ByteBuffer bytes=BufferUtils.createByteBuffer(count);GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);byte[] result=new byte[count];bytes.get(result);return result;
        }finally{
            for(int i=0;i<PACK.length;i++)GL11.glPixelStorei(PACK[i],saved[i]);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);
            GL13.glActiveTexture(active);GL11.glBindTexture(GL11.GL_TEXTURE_2D,bound);
        }
    }
    private static final class OwnedTexture extends AbstractTexture {
        OwnedTexture(int uploaded){id=uploaded;}
        @Override public void load(ResourceManager ignored){}
        @Override public void close(){releaseId();}
    }
    private static AbstractTexture borrowed(AbstractTexture owner,AbstractTexture target)throws Exception{
        Class<?> type=Arrays.stream(IrisDynamicPbrBridge.class.getDeclaredClasses()).filter(c->c.getSimpleName().equals("BorrowedTexture")).findFirst().orElseThrow();
        var constructor=type.getDeclaredConstructors()[0];constructor.setAccessible(true);return (AbstractTexture)constructor.newInstance(owner,target);
    }
    private static void copies()throws Exception{
        boolean bridgeAvailable=IrisDynamicPbrBridge.isAvailable();
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);pixelDefaults(PACK);pixelDefaults(UNPACK);
        byte[] pattern={0,17,(byte)255,0, 1,2,3,1, 9,77,(byte)191,127, (byte)255,(byte)128,3,(byte)128, 4,5,6,(byte)254, (byte)255,0,99,(byte)255};
        var source=new OwnedTexture(texture(3,2,pattern));
        var normal=new OwnedTexture(texture(3,2,new byte[pattern.length]));var specular=new OwnedTexture(texture(3,2,pattern.clone()));
        int sourceId=source.getId(),normalId=normal.getId(),specularId=specular.getId();
        int sentinel=texture(3,2,new byte[pattern.length]);int read=frame(GL30.GL_READ_FRAMEBUFFER,sentinel,normalId),draw=frame(GL30.GL_DRAW_FRAMEBUFFER,sentinel,specularId);
        int pack=buffer(GL21.GL_PIXEL_PACK_BUFFER),unpack=buffer(GL21.GL_PIXEL_UNPACK_BUFFER);
        GL13.glActiveTexture(GL13.GL_TEXTURE5);GL11.glBindTexture(GL11.GL_TEXTURE_2D,sentinel);
        int[] poison={8,13,17,2,3,1,1,1,4,4,1,16};
        for(int[] keys:List.of(PACK,UNPACK))for(int i=0;i<keys.length;i++)GL11.glPixelStorei(keys[i],poison[i]);
        for(int target=0;target<8;target++)GL30.glColorMaski(target,(target&1)==0,false,true,(target&1)!=0);
        Map<String,Object> before=state();
        try{
            int copied;
            try(var atlas=new SourceAtlasTexture(sourceId)){
                copied=atlas.getId();check(atlas.width()==3&&atlas.height()==2,"direct copy non-square dimensions");
                check(before.equals(state()),"direct copy preserves host GL state");
                check(Arrays.equals(pattern,pixels(copied,pattern.length)),"direct copy exact RGBA8 including zero/partial alpha RGB");
                check(before.equals(state()),"direct readback fixture restores state");
            }
            check(!GL11.glIsTexture(copied)&&GL11.glIsTexture(sourceId),"direct atlas closes only its own texture");
            SourceAtlasTexture color=IrisDynamicPbrBridge.copyColor(source,normal,specular);int colorId=color.getId();
            try{
                check(IrisDynamicPbrBridge.isManaged(color),"copied color adopts production ColorSource contract");
                check(before.equals(state()),"copyColor preserves host GL state");
                check(Arrays.equals(pattern,pixels(colorId,pattern.length)),"copyColor exact RGBA8");
                var n=borrowed(color,normal);var s=borrowed(color,specular);
                check(n.getId()==normalId&&s.getId()==specularId,"borrowed views use actual companion IDs");n.close();s.close();n.releaseId();s.releaseId();
                check(GL11.glIsTexture(normalId)&&GL11.glIsTexture(specularId),"borrowed view disposal preserves companion owners");
                color.close();check(n.getId()==0&&s.getId()==0,"closed color retires its borrowed view visibility");
            }finally{color.close();}
            check(!GL11.glIsTexture(colorId)&&GL11.glIsTexture(sourceId)&&GL11.glIsTexture(normalId)&&GL11.glIsTexture(specularId),"copied color closes itself, preserves source/N/S");
            check(before.equals(state()),"copyColor disposal preserves external state");
            int empty=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,empty);GL11.glBindTexture(GL11.GL_TEXTURE_2D,sentinel);
            try{new SourceAtlasTexture(empty);throw new AssertionError("unallocated source accepted");}catch(IOException expected){checks++;}
            check(before.equals(state())&&GL11.glIsTexture(empty),"failed source copy preserves host/source ownership");GL11.glDeleteTextures(empty);
        }finally{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,0);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,0);GL30.glDeleteFramebuffers(read);GL30.glDeleteFramebuffers(draw);
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);GL15.glDeleteBuffers(pack);GL15.glDeleteBuffers(unpack);
            source.close();normal.close();specular.close();GL11.glDeleteTextures(sentinel);pixelDefaults(PACK);pixelDefaults(UNPACK);
        }
        System.out.println("actualIris=false bridge_api_available="+bridgeAvailable+" production_borrowed_view_contract=true actual_MRT_updates=false");
    }
    public static void main(String[] args)throws Exception{
        Path assets=args.length==0?Path.of("src/main/resources/assets"):Path.of(args[0]);var reads=new AtomicInteger();
        check(GLFW.glfwInit(),"GLFW init");GLFW.glfwDefaultWindowHints();GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(16,16,"Weapon cold resource checks",0,0);check(window!=0,"hidden GL context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            int host=hostProgram();try{sharedPrograms(resources(assets,reads),reads,host);copies();check(GL11.glGetError()==GL11.GL_NO_ERROR,"driver error after actual lifecycle/copy checks");}
            finally{GL20.glUseProgram(0);GL20.glDeleteProgram(host);}
            System.out.println("WeaponColdResourceGlChecks PASS checks="+checks+" source_reads="+reads.get()+" actual_driver=true bootstrap_game=false actual_MRT_updates=false");
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
