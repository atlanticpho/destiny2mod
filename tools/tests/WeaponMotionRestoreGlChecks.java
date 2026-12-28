package com.atlanticpho.destiny2mod.client.render;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.IntBuffer;
import java.util.Arrays;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryStack;

/** Runs the real motion restore method on a hidden GL context, with and
 * without its diagnostic reads. Does not initialize a game or Iris pipeline. */
public final class WeaponMotionRestoreGlChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static int shader(int type,String body){
        int shader=GL20.glCreateShader(type);GL20.glShaderSource(shader,body);GL20.glCompileShader(shader);
        check(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)!=0,GL20.glGetShaderInfoLog(shader));return shader;
    }
    private static int program(){
        int vertex=shader(GL20.GL_VERTEX_SHADER,"#version 430\nlayout(std430,binding=2) buffer ExistingSkin {vec4 rows[];};uniform int enabled;uniform int skin;void main(){gl_Position=vec4(rows[0].xy,float(enabled+skin),1);}");
        int pixel=shader(GL20.GL_FRAGMENT_SHADER,"#version 430\nlayout(location=0) out vec4 color;void main(){color=vec4(1);}");
        int program=GL20.glCreateProgram();GL20.glAttachShader(program,vertex);GL20.glAttachShader(program,pixel);GL20.glLinkProgram(program);
        check(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)!=0,GL20.glGetProgramInfoLog(program));
        GL20.glDeleteShader(vertex);GL20.glDeleteShader(pixel);return program;
    }
    private static int texture(){
        int texture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,8,8,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,(java.nio.ByteBuffer)null);return texture;
    }
    private static int framebuffer(int texture){
        int frame=GL30.glGenFramebuffers();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,frame);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,texture,0);
        GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);return frame;
    }
    private static int buffer(){int id=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,id);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,4096,GL15.GL_DYNAMIC_DRAW);return id;}
    private static Constructor<?> constructor(Class<?> type){var ctor=type.getDeclaredConstructors()[0];ctor.setAccessible(true);return ctor;}
    private static Field field(Class<?> type,String name)throws Exception{var f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    private static void exercise(boolean storage,int program,int savedFbo,int returnFbo,int readFbo,int privateTexture,int oldBuffer,int newBuffer,int generic)throws Exception{
        int slot=PhotonWeaponMotionPatch.OUTPUT;int[] draw=new int[GL11.glGetInteger(GL20.GL_MAX_DRAW_BUFFERS)];Arrays.fill(draw,GL11.GL_NONE);draw[0]=GL30.GL_COLOR_ATTACHMENT0;
        int enabled=GL20.glGetUniformLocation(program,"enabled"),skin=GL20.glGetUniformLocation(program,"skin");
        GL20.glUseProgram(program);GL20.glUniform1i(enabled,1);GL20.glUniform1i(skin,1);
        Class<?> leaseType=Class.forName(IrisWeaponMotionBridge.class.getName()+"$Lease");
        boolean[] mask={false,true,false,true};
        var lease=constructor(leaseType).newInstance(draw.length);
        field(leaseType,"fbo").setInt(lease,savedFbo);
        field(leaseType,"blend").setBoolean(lease,true);
        field(leaseType,"uniform").setInt(lease,enabled);
        field(leaseType,"skinUniform").setInt(lease,skin);
        System.arraycopy(draw,0,field(leaseType,"buffers").get(lease),0,draw.length);
        System.arraycopy(mask,0,field(leaseType,"mask").get(lease),0,4);
        int block=GL43.glGetProgramResourceIndex(program,GL43.GL_SHADER_STORAGE_BLOCK,"ExistingSkin");
        int point=3;long offset=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_OFFSET_ALIGNMENT),size=128;
        if(storage){
            Class<?> type=Class.forName(IrisWeaponMotionBridge.class.getName()+"$Storage");
            field(leaseType,"storage").set(lease,constructor(type).newInstance(point,oldBuffer,offset,size,generic,program,block,2));
            GL43.glShaderStorageBlockBinding(program,block,point);GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,point,newBuffer);
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,newBuffer);
        }
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,savedFbo);
        GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+slot,GL11.GL_TEXTURE_2D,privateTexture,0);
        var active=draw.clone();active[slot]=GL30.GL_COLOR_ATTACHMENT0+slot;GL20.glDrawBuffers(active);
        GL30.glDisablei(GL11.GL_BLEND,slot);GL30.glColorMaski(slot,true,false,true,false);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,readFbo);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,returnFbo);
        field(IrisWeaponMotionBridge.class,"lease").set(null,lease);
        IrisWeaponMotionBridge.beforeShaderClear();
        check(field(IrisWeaponMotionBridge.class,"lease").get(null)==null,"Owned lease must retire once");
        check(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==returnFbo,"Current host draw FBO must be preserved");
        check(GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING)==readFbo&&GL11.glGetInteger(GL11.GL_READ_BUFFER)==GL30.GL_COLOR_ATTACHMENT0,"Read target must remain untouched");
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,savedFbo);
        check(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+slot,GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE)==GL11.GL_NONE,"Temporary motion attachment must detach");
        for(int i=0;i<draw.length;i++)check(GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i)==draw[i],"Host draw buffer "+i);
        check(GL30.glIsEnabledi(GL11.GL_BLEND,slot),"Host blend state");
        try(var stack=MemoryStack.stackPush()){
            var actual=stack.malloc(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,slot,actual);
            for(int i=0;i<4;i++)check((actual.get(i)!=0)==mask[i],"Host color mask "+i);
            if(storage){
                check(GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,point)==oldBuffer,"Indexed buffer owner");
                check(GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,point)==offset&&GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,point)==size,"Indexed range");
                check(GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING)==generic,"Generic buffer binding");
                IntBuffer prior=stack.mallocInt(1);GL43.glGetProgramResourceiv(program,GL43.GL_SHADER_STORAGE_BLOCK,block,stack.ints(GL43.GL_BUFFER_BINDING),null,prior);
                check(prior.get(0)==2,"Program block binding");
            }
        }
        check(GL20.glGetUniformi(program,enabled)==0&&GL20.glGetUniformi(program,skin)==0,"Owned uniforms must be disabled before shader clear");
        long restored=IrisWeaponMotionBridge.attachmentRestores;IrisWeaponMotionBridge.beforeShaderClear();
        check(IrisWeaponMotionBridge.attachmentRestores==restored,"A second close must perform no restoration");
    }
    public static void main(String[] args)throws Exception{
        check(GLFW.glfwInit(),"GLFW initialization");GLFW.glfwDefaultWindowHints();GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(16,16,"Motion restore checks",0,0);check(window!=0,"Hidden GL context");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
            int p=program(),a=texture(),b=texture(),c=texture(),d=texture();int fa=framebuffer(a),fb=framebuffer(b),fc=framebuffer(c);
            int old=buffer(),next=buffer(),generic=buffer();
            exercise(false,p,fa,fb,fc,d,old,next,generic);exercise(true,p,fa,fb,fc,d,old,next,generic);
            boolean audit=Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke");
            check(IrisWeaponMotionBridge.restoreAudits==(audit?2:0),"Only the explicit fixture should run driver audits");
            check(IrisWeaponMotionBridge.restoresFailed==0,"Actual restored driver state must match in audit mode");
            check(GL11.glGetError()==GL11.GL_NO_ERROR,"No GL error");
            System.out.println("PASS WeaponMotionRestoreGlChecks "+checks+" checks; actual_hidden_GL=true audit="+audit+" game=false Iris_pipeline=false");
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
