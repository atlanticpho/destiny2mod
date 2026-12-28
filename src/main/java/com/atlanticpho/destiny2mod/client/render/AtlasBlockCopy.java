package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import static org.lwjgl.opengl.GL32C.*;
import org.lwjgl.system.MemoryStack;

/** Block formats can be sampled but cannot be attached as colour targets.
 * Only the active, writable material gets an RGBA8 surface. */
final class AtlasBlockCopy {
    private static int program,vao,targetSize;
    private static final String VERTEX="""
        #version 150
        void main(){
            vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
            gl_Position = vec4(p*2.0-1.0,0.0,1.0);
        }
        """;
    private static final String FRAGMENT="""
        #version 150
        uniform sampler2D sourcePixels;
        uniform vec2 outputSize;
        out vec4 result;
        void main(){
            ivec2 size = textureSize(sourcePixels,0);
            ivec2 p = ivec2(gl_FragCoord.xy * vec2(size) / outputSize);
            result = texelFetch(sourcePixels, min(p,size-1), 0);
        }
        """;
    private static void attach(int candidate,int kind,String code)throws IOException{
        int shader=glCreateShader(kind);
        try{
            glShaderSource(shader,code);
            glCompileShader(shader);
            if(glGetShaderi(shader,GL_COMPILE_STATUS)==0)throw new IOException(glGetShaderInfoLog(shader));
            glAttachShader(candidate,shader);
        }finally{glDeleteShader(shader);}
    }
    static void reload()throws IOException{
        int candidate=glCreateProgram();
        try{
            attach(candidate,GL_VERTEX_SHADER,VERTEX);
            attach(candidate,GL_FRAGMENT_SHADER,FRAGMENT);
            glLinkProgram(candidate);
            if(glGetProgrami(candidate,GL_LINK_STATUS)==0)throw new IOException(glGetProgramInfoLog(candidate));
        }catch(IOException|RuntimeException|Error e){glDeleteProgram(candidate);throw e;}
        release();
        program=candidate;
        targetSize=glGetUniformLocation(program,"outputSize");
        vao=glGenVertexArrays();
    }
    static void release(){
        if(vao!=0)glDeleteVertexArrays(vao);
        if(program!=0)glDeleteProgram(program);
        vao=program=0;
    }
    private static final int[] STATES={GL_SCISSOR_TEST,GL_DEPTH_TEST,GL_CULL_FACE,GL_STENCIL_TEST,GL_DITHER,GL_COLOR_LOGIC_OP};
    static void draw(int source,int target,int width,int height){
        if(program==0)throw new IllegalStateException("Compressed atlas copy program unavailable");
        int oldProgram=glGetInteger(GL_CURRENT_PROGRAM),oldVao=glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int unit=glGetInteger(GL_ACTIVE_TEXTURE);
        glActiveTexture(GL_TEXTURE0);
        int tex=glGetInteger(GL_TEXTURE_BINDING_2D);
        try(var stack=MemoryStack.stackPush()){
            var port=stack.mallocInt(4);glGetIntegerv(GL_VIEWPORT,port);
            var mask=stack.malloc(4);glGetBooleani_v(GL_COLOR_WRITEMASK,0,mask);
            boolean blend=glIsEnabledi(GL_BLEND,0);
            int enabled=0;
            for(int i=0;i<STATES.length;i++)if(glIsEnabled(STATES[i])){enabled|=1<<i;glDisable(STATES[i]);}
            try{
                glBindFramebuffer(GL_DRAW_FRAMEBUFFER,target);
                glViewport(0,0,width,height);glDisablei(GL_BLEND,0);glColorMaski(0,true,true,true,true);
                glUseProgram(program);glUniform2f(targetSize,width,height);
                glBindVertexArray(vao);glBindTexture(GL_TEXTURE_2D,source);
                glDrawArrays(GL_TRIANGLES,0,3);
            }finally{
                if(blend)glEnablei(GL_BLEND,0);
                glColorMaski(0,mask.get(0)!=0,mask.get(1)!=0,mask.get(2)!=0,mask.get(3)!=0);
                glViewport(port.get(0),port.get(1),port.get(2),port.get(3));
                for(int i=0;i<STATES.length;i++)if((enabled&(1<<i))!=0)glEnable(STATES[i]);
                glBindVertexArray(oldVao);glUseProgram(oldProgram);
                glBindTexture(GL_TEXTURE_2D,tex);glActiveTexture(unit);
            }
        }
    }
}
