package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Actual GL3.3 driver fixture. Readback and PNG decoding exist only here. */
public final class EmissionCoverageGlChecks {
    private static int checks;
    private static final int[] FLAGS={GL11.GL_DEPTH_TEST,GL11.GL_CULL_FACE,GL11.GL_SCISSOR_TEST,
        GL11.GL_STENCIL_TEST,GL11.GL_DITHER,GL11.GL_COLOR_LOGIC_OP,GL30.GL_FRAMEBUFFER_SRGB,
        GL30.GL_RASTERIZER_DISCARD,GL13.GL_SAMPLE_ALPHA_TO_COVERAGE,GL13.GL_SAMPLE_COVERAGE};
    private static void check(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    private static ResourceLocation key(String name){return ResourceLocation.fromNamespaceAndPath("coverage_check",name);}
    private static int field(EmissionCoveragePass pass,String name)throws Exception{
        var field=EmissionCoveragePass.class.getDeclaredField(name);field.setAccessible(true);return field.getInt(pass);
    }
    private static int texture(int width,int height,byte[] data,boolean srgb){
        int texture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
        var bytes=BufferUtils.createByteBuffer(data.length);bytes.put(data).flip();
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,srgb?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8,
            width,height,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);return texture;
    }
    private static byte[] pixels(int texture,int size){
        int binding=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),pack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int alignment=GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT),row=GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH);
        try{
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,1);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);var bytes=BufferUtils.createByteBuffer(size);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);var result=new byte[size];bytes.get(result);return result;
        }finally{
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,binding);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pack);
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,alignment);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,row);
        }
    }
    private static byte[] expected(byte[] original){
        var result=original.clone();for(int i=0;i<result.length;i+=4)
            if(original[i]==0&&original[i+1]==0&&original[i+2]==0)result[i+3]=0;return result;
    }
    private static java.util.Map<String,Object> state(){
        var state=new LinkedHashMap<String,Object>();
        for(int name:new int[]{GL13.GL_ACTIVE_TEXTURE,GL11.GL_TEXTURE_BINDING_2D,GL30.GL_READ_FRAMEBUFFER_BINDING,
            GL30.GL_DRAW_FRAMEBUFFER_BINDING,GL11.GL_READ_BUFFER,GL20.GL_DRAW_BUFFER0,GL20.GL_DRAW_BUFFER1,
            GL20.GL_CURRENT_PROGRAM,GL30.GL_VERTEX_ARRAY_BINDING,GL15.GL_ARRAY_BUFFER_BINDING,
            GL21.GL_PIXEL_PACK_BUFFER_BINDING,GL21.GL_PIXEL_UNPACK_BUFFER_BINDING,GL11.GL_UNPACK_ALIGNMENT,
            GL11.GL_UNPACK_ROW_LENGTH,GL11.GL_UNPACK_SKIP_ROWS,GL11.GL_UNPACK_SKIP_PIXELS,
            GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_SCISSOR_BOX,GL11.GL_DEPTH_FUNC}){
            if(name==GL11.GL_SCISSOR_BOX){int[] value=new int[4];GL11.glGetIntegerv(name,value);state.put("state"+name,Arrays.toString(value));}
            else state.put("state"+name,GL11.glGetInteger(name));
        }
        for(int name:FLAGS)state.put("enabled"+name,GL11.glIsEnabled(name));
        for(int i=0;i<GL11.glGetInteger(GL30.GL_MAX_CLIP_DISTANCES);i++)state.put("clip"+i,GL11.glIsEnabled(GL30.GL_CLIP_DISTANCE0+i));
        for(int i=0;i<2;i++){
            var mask=BufferUtils.createByteBuffer(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,i,mask);
            state.put("mask"+i,List.of(mask.get(0),mask.get(1),mask.get(2),mask.get(3)));
            state.put("blend"+i,GL30.glIsEnabledi(GL11.GL_BLEND,i));
        }
        int[] viewport=new int[4],polygon=new int[2];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygon);
        state.put("viewport",Arrays.toString(viewport));state.put("polygon",Arrays.toString(polygon));
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);GL13.glActiveTexture(GL13.GL_TEXTURE0);
        state.put("unit0texture",GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D));state.put("unit0sampler",GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,0));
        GL13.glActiveTexture(active);return state;
    }
    private static int hostProgram(){
        int v=GL20.glCreateShader(GL20.GL_VERTEX_SHADER),f=GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER),p=GL20.glCreateProgram();
        GL20.glShaderSource(v,"#version 330 core\nvoid main(){gl_Position=vec4(0,0,0,1);}");
        GL20.glShaderSource(f,"#version 330 core\nout vec4 Color;void main(){Color=vec4(.5);}");
        GL20.glCompileShader(v);GL20.glCompileShader(f);GL20.glAttachShader(p,v);GL20.glAttachShader(p,f);GL20.glLinkProgram(p);
        check(GL20.glGetProgrami(p,GL20.GL_LINK_STATUS)!=0,"Host program linked");GL20.glDeleteShader(v);GL20.glDeleteShader(f);return p;
    }
    private static void verifyPixels(EmissionCoveragePass pass,String name,int width,int height,byte[] original,boolean srgb){
        int source=texture(width,height,original,srgb);Object owner=new Object();
        try{
            var before=state();var result=pass.prepare(key(name),owner,source);
            check(before.equals(state()),"Conversion restores host state: "+name);
            check(result.width()==width&&result.height()==height,"Original dimensions retained: "+name);
            check(Arrays.equals(expected(original),pixels(result.texture(),original.length)),"GPU RGBA exact coverage conversion: "+name);
            check(Arrays.equals(original,pixels(source,original.length)),"GPU original E untouched: "+name);
            check(pass.prepare(key(name),owner,source)==result,"Repeated owner preparation reuses image: "+name);
            int target=result.texture();result.close();check(!GL11.glIsTexture(target)&&GL11.glIsTexture(source),"Derived retirement preserves source: "+name);
        }finally{GL11.glDeleteTextures(source);}
    }
    private static void lifecycle(EmissionCoveragePass pass)throws Exception{
        byte[] value={0,0,0,(byte)255,1,2,3,4};int source=texture(2,1,value,false);
        try{
            var resident=new ArrayList<EmissionCoveragePass.Image>();
            for(int i=0;i<40;i++)resident.add(pass.prepare(key("resident_"+i),new Object(),source));
            for(var image:resident)check(GL11.glIsTexture(image.texture()),"More than 32 live residents remain owned");
            var old=resident.getFirst();int retired=old.texture();
            var replacement=pass.prepare(key("resident_0"),new Object(),source);
            check(replacement!=old&&!GL11.glIsTexture(retired),"Source object replacement retires derived image even if GL source ID is shared");
            old.close();check(GL11.glIsTexture(replacement.texture()),"Late retired owner cannot close replacement");
            int program=field(pass,"program"),vao=field(pass,"vao");
            int[] textures=resident.stream().skip(1).mapToInt(EmissionCoveragePass.Image::texture).toArray();int last=replacement.texture();
            pass.close();for(int texture:textures)check(!GL11.glIsTexture(texture),"Generation closes live derived texture");
            check(!GL11.glIsTexture(last)&&!GL20.glIsProgram(program)&&!GL30.glIsVertexArray(vao),"Generation releases replacement, program and VAO");
            check(GL11.glIsTexture(source),"Generation retirement preserves borrowed source E");
            try(var next=new EmissionCoveragePass()){
                var image=next.prepare(key("resident_0"),new Object(),source);
                check(image.texture()!=0&&Arrays.equals(expected(value),pixels(image.texture(),value.length)),"Next generation independently prepares current resident");
            }
        }finally{GL11.glDeleteTextures(source);}
    }
    public static void main(String[] args)throws Exception{
        check(GLFW.glfwInit(),"GLFW initializes");GLFW.glfwDefaultWindowHints();GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(16,16,"Emission coverage driver check",0,0);check(window!=0,"Hidden GL3.3 context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
            com.mojang.blaze3d.systems.RenderSystem.initRenderThread();
            int host=hostProgram(),hostVao=GL30.glGenVertexArrays();GL30.glBindVertexArray(hostVao);GL20.glUseProgram(host);
            int unit0=texture(1,1,new byte[]{1,2,3,4},false),sampler=GL33.glGenSamplers();GL33.glBindSampler(0,sampler);
            GL13.glActiveTexture(GL13.GL_TEXTURE3);int unit3=texture(1,1,new byte[]{5,6,7,8},false);
            int unpack=GL15.glGenBuffers();GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);GL15.glBufferData(GL21.GL_PIXEL_UNPACK_BUFFER,64,GL15.GL_STATIC_DRAW);
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
            var before=state();
            try(var pass=EmissionCoverageTextures.prepareProgram()){
                check(pass!=null,"Resource-stage utility compiles before any Iris world pipeline exists");
                check(before.equals(state()),"Program preparation preserves host state");
                byte[] values=new byte[256*13*4];new Random(829114).nextBytes(values);
                for(int i=0;i<256;i++){int offset=i*4;values[offset]=(byte)i;values[offset+1]=0;values[offset+2]=0;values[offset+3]=(byte)(255-i);}
                for(int i=1024;i<values.length;i+=36){values[i]=values[i+1]=values[i+2]=0;}
                verifyPixels(pass,"rgba8",256,13,values,false);verifyPixels(pass,"srgb8",256,13,values,true);
                if(args.length>0){
                    var image=ImageIO.read(Path.of(args[0]).toFile());byte[] rgba=new byte[image.getWidth()*image.getHeight()*4];
                    for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){
                        int argb=image.getRGB(x,y),i=(y*image.getWidth()+x)*4;rgba[i]=(byte)(argb>>>16);rgba[i+1]=(byte)(argb>>>8);rgba[i+2]=(byte)argb;rgba[i+3]=(byte)(argb>>>24);
                    }
                    verifyPixels(pass,"actual_pack_e",image.getWidth(),image.getHeight(),rgba,false);
                }
                // A real external FBO with two attachments, non-default masks,
                // sampler, raster state and unpack PBO must survive conversion.
                GL13.glActiveTexture(GL13.GL_TEXTURE0);int a=texture(2,1,new byte[8],false),b=texture(2,1,new byte[8],false);
                int fbo=GL30.glGenFramebuffers();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,fbo);
                GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,a,0);
                GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT1,GL11.GL_TEXTURE_2D,b,0);
                GL20.glDrawBuffers(new int[]{GL30.GL_COLOR_ATTACHMENT1,GL30.GL_COLOR_ATTACHMENT0});GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT1);
                GL11.glViewport(3,5,9,7);GL11.glScissor(1,2,3,4);GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_LINE);
                for(int flag:FLAGS)GL11.glEnable(flag);GL11.glEnable(GL30.GL_CLIP_DISTANCE0);
                GL30.glEnablei(GL11.GL_BLEND,0);GL30.glDisablei(GL11.GL_BLEND,1);GL30.glColorMaski(0,false,true,false,true);GL30.glColorMaski(1,true,false,true,false);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,unit0);GL13.glActiveTexture(GL13.GL_TEXTURE3);GL11.glBindTexture(GL11.GL_TEXTURE_2D,unit3);
                int source=texture(2,1,new byte[]{0,0,0,(byte)255,1,2,3,4},false);
                GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,7);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,2);
                before=state();var result=pass.prepare(key("host_state"),new Object(),source);
                check(before.equals(state()),"Full hostile host state restored exactly");
                check(Arrays.equals(pixels(result.texture(),8),new byte[]{0,0,0,0,1,2,3,4}),"Host raster state cannot alter conversion pixels");
                result.close();GL11.glDeleteTextures(source);GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,0);GL30.glDeleteFramebuffers(fbo);GL11.glDeleteTextures(a);GL11.glDeleteTextures(b);
                for(int flag:FLAGS)GL11.glDisable(flag);GL11.glDisable(GL30.GL_CLIP_DISTANCE0);GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
                GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,0);GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_FILL);
                lifecycle(pass);
            }
            check(GL11.glGetError()==GL11.GL_NO_ERROR,"All conversion and retirement operations have no GL errors");
            GL20.glUseProgram(0);GL20.glDeleteProgram(host);GL30.glBindVertexArray(0);GL30.glDeleteVertexArrays(hostVao);
            GL33.glBindSampler(0,0);GL33.glDeleteSamplers(sampler);GL11.glDeleteTextures(unit0);GL11.glDeleteTextures(unit3);GL15.glDeleteBuffers(unpack);
            System.out.println("EmissionCoverageGlChecks PASS checks="+checks+" actual_pack_E="+(args.length>0));
        }finally{GL.setCapabilities(null);GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
