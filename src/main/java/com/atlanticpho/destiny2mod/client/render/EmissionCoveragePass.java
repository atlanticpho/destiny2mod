package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntConsumer;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryStack;

/** GL3.3 resident-image conversion. No CPU pixels, source edits or readbacks. */
final class EmissionCoveragePass implements AutoCloseable {
    private static final String VERTEX="""
        #version 330 core
        void main(){
            vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);
            gl_Position=vec4(p*2.0-1.0,0.0,1.0);
        }
        """;
    private static final String FRAGMENT="""
        #version 330 core
        uniform sampler2D Source;
        layout(location=0) out vec4 Color;
        void main(){
            vec4 value=texelFetch(Source,ivec2(gl_FragCoord.xy),0);
            if(all(equal(value.rgb,vec3(0.0))))value.a=0.0;
            Color=value;
        }
        """;
    private final Map<ResourceLocation,Image> images=new HashMap<>();
    private final IntConsumer deleteTexture;
    private int program,vao;

    EmissionCoveragePass(){this(GL11::glDeleteTextures);}
    EmissionCoveragePass(IntConsumer deleteTexture){
        this.deleteTexture=deleteTexture;
        int vertex=0,fragment=0,previous=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        try{
            vertex=shader(GL20.GL_VERTEX_SHADER,VERTEX);fragment=shader(GL20.GL_FRAGMENT_SHADER,FRAGMENT);
            program=GL20.glCreateProgram();GL20.glAttachShader(program,vertex);GL20.glAttachShader(program,fragment);
            GL20.glLinkProgram(program);
            if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==0)
                throw new IllegalStateException("Emission coverage link: "+GL20.glGetProgramInfoLog(program));
            GL20.glDetachShader(program,vertex);GL20.glDetachShader(program,fragment);
            GL20.glUseProgram(program);GL20.glUniform1i(GL20.glGetUniformLocation(program,"Source"),0);
            vao=GL30.glGenVertexArrays();
        }catch(RuntimeException|Error error){close();throw error;}
        finally{
            GL20.glUseProgram(previous);
            if(vertex!=0)GL20.glDeleteShader(vertex);if(fragment!=0)GL20.glDeleteShader(fragment);
        }
    }
    private static int shader(int type,String source){
        int shader=GL20.glCreateShader(type);
        GL20.glShaderSource(shader,source);GL20.glCompileShader(shader);
        if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)!=0)return shader;
        var log=GL20.glGetShaderInfoLog(shader);GL20.glDeleteShader(shader);
        throw new IllegalStateException("Emission coverage compile: "+log);
    }
    Image prepare(ResourceLocation key,Object owner,int source){
        var old=images.get(key);
        if(old!=null&&old.owner==owner&&old.source==source)return old;
        if(program==0)throw new IllegalStateException("Emission coverage generation is closed");
        int texture=0,framebuffer=0;
        try(var state=new State()){
            GL13.glActiveTexture(GL13.GL_TEXTURE0);GL33.glBindSampler(0,0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,source);
            int base=GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D,org.lwjgl.opengl.GL12.GL_TEXTURE_BASE_LEVEL);
            int width=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,base,GL11.GL_TEXTURE_WIDTH);
            int height=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,base,GL11.GL_TEXTURE_HEIGHT);
            if(width<=0||height<=0)throw new IllegalStateException("Emission source has no uploaded level zero: "+key);
            int format=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,base,GL11.GL_TEXTURE_INTERNAL_FORMAT);
            boolean srgb=format==GL21.GL_SRGB8_ALPHA8||format==GL21.GL_SRGB8;
            texture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,srgb?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8,
                width,height,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,(ByteBuffer)null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
            framebuffer=GL30.glGenFramebuffers();GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,framebuffer);
            GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,texture,0);
            GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);
            if(GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE)
                throw new IllegalStateException("Emission coverage framebuffer is incomplete: "+key);
            state.conversion(srgb);GL11.glViewport(0,0,width,height);
            GL20.glUseProgram(program);GL30.glBindVertexArray(vao);GL11.glBindTexture(GL11.GL_TEXTURE_2D,source);
            GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);
            var image=new Image(key,owner,source,texture,width,height);
            images.put(key,image);texture=0;
            if(old!=null)old.close();
            return image;
        }finally{
            if(framebuffer!=0)GL30.glDeleteFramebuffers(framebuffer);
            if(texture!=0)deleteTexture.accept(texture);
        }
    }
    final class Image implements AutoCloseable {
        private final ResourceLocation key;
        private final Object owner;
        private final int source,width,height;
        private int texture;
        private Image(ResourceLocation key,Object owner,int source,int texture,int width,int height){
            this.key=key;this.owner=owner;this.source=source;this.texture=texture;this.width=width;this.height=height;
        }
        int texture(){return texture;}
        int width(){return width;}
        int height(){return height;}
        @Override public void close(){
            images.remove(key,this);
            if(texture!=0){deleteTexture.accept(texture);texture=0;}
        }
    }
    @Override public void close(){
        for(var image:images.values().toArray(Image[]::new))image.close();
        if(vao!=0){GL30.glDeleteVertexArrays(vao);vao=0;}
        if(program!=0){GL20.glDeleteProgram(program);program=0;}
    }
    /** Raw calls leave Minecraft's cached state untouched; restore the actual
     * host state before any cached Minecraft renderer resumes. */
    private static final class State implements AutoCloseable {
        private static final int[] FLAGS={GL11.GL_DEPTH_TEST,GL11.GL_CULL_FACE,GL11.GL_SCISSOR_TEST,
            GL11.GL_STENCIL_TEST,GL11.GL_DITHER,GL11.GL_COLOR_LOGIC_OP,GL30.GL_FRAMEBUFFER_SRGB,
            GL30.GL_RASTERIZER_DISCARD,GL13.GL_SAMPLE_ALPHA_TO_COVERAGE,GL13.GL_SAMPLE_COVERAGE};
        private final int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),
            draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),
            program=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),vao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),
            unpack=GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
        private final int texture,sampler;
        private final int[] viewport=new int[4],polygon=new int[2];
        private final boolean[] flags=new boolean[FLAGS.length],clips;
        private final boolean blend=GL30.glIsEnabledi(GL11.GL_BLEND,0);
        private final byte[] mask=new byte[4];
        State(){
            GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);GL11.glGetIntegerv(GL11.GL_POLYGON_MODE,polygon);
            for(int i=0;i<FLAGS.length;i++)flags[i]=GL11.glIsEnabled(FLAGS[i]);
            clips=new boolean[GL11.glGetInteger(GL30.GL_MAX_CLIP_DISTANCES)];
            for(int i=0;i<clips.length;i++)clips[i]=GL11.glIsEnabled(GL30.GL_CLIP_DISTANCE0+i);
            try(var stack=MemoryStack.stackPush()){
                var value=stack.malloc(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,0,value);value.get(mask);
            }
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);sampler=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,0);
            GL13.glActiveTexture(active);
        }
        void conversion(boolean srgb){
            for(int flag:FLAGS)GL11.glDisable(flag);
            if(srgb)GL11.glEnable(GL30.GL_FRAMEBUFFER_SRGB);
            for(int i=0;i<clips.length;i++)GL11.glDisable(GL30.GL_CLIP_DISTANCE0+i);
            GL30.glDisablei(GL11.GL_BLEND,0);GL30.glColorMaski(0,true,true,true,true);
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,GL11.GL_FILL);
        }
        @Override public void close(){
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);GL20.glUseProgram(program);GL30.glBindVertexArray(vao);
            GL11.glViewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK,polygon[0]);
            for(int i=0;i<FLAGS.length;i++)enabled(FLAGS[i],flags[i]);
            for(int i=0;i<clips.length;i++)enabled(GL30.GL_CLIP_DISTANCE0+i,clips[i]);
            if(blend)GL30.glEnablei(GL11.GL_BLEND,0);else GL30.glDisablei(GL11.GL_BLEND,0);
            GL30.glColorMaski(0,mask[0]!=0,mask[1]!=0,mask[2]!=0,mask[3]!=0);
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
            GL33.glBindSampler(0,sampler);GL13.glActiveTexture(active);
        }
        private static void enabled(int flag,boolean yes){if(yes)GL11.glEnable(flag);else GL11.glDisable(flag);}
    }
}
