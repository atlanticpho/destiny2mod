package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.Files;
import java.nio.file.Path;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/** Real driver linkage of the production normal-space admission. No client,
 * shader pack, first-use benchmark or final-image equivalence is claimed. */
public final class SourceResidentShaderInputsChecks {
    private static int checks,programs;
    private static void check(boolean value,String detail){checks++;if(!value)throw new AssertionError(detail);}
    private static int compile(int type,String source){
        int shader=GL20.glCreateShader(type);
        try {
            GL20.glShaderSource(shader,source);GL20.glCompileShader(shader);
            if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==0)throw new AssertionError(GL20.glGetShaderInfoLog(shader));
            return shader;
        }catch(RuntimeException|Error error){GL20.glDeleteShader(shader);throw error;}
    }
    private static int program(String declarations,String position){
        String vertex="#version 330 core\nin vec3 Position; uniform mat4 iris_ModelViewMat;\n"+declarations
            +"\nvoid main(){gl_Position=iris_ModelViewMat*vec4("+position+",1.0);}\n";
        int vs=compile(GL20.GL_VERTEX_SHADER,vertex),fs=0,program=0;
        try {
            fs=compile(GL20.GL_FRAGMENT_SHADER,"#version 330 core\nout vec4 color; void main(){color=vec4(1.0);}\n");
            program=GL20.glCreateProgram();GL20.glAttachShader(program,vs);GL20.glAttachShader(program,fs);GL20.glLinkProgram(program);
            check(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)!=0,"driver link: "+GL20.glGetProgramInfoLog(program));
            check(GL20.glGetUniformLocation(program,"iris_ModelViewMat")>=0,"actual model-view input stays live");
            programs++;return program;
        }catch(RuntimeException|Error error){if(program!=0)GL20.glDeleteProgram(program);throw error;}
        finally{GL20.glDeleteShader(vs);if(fs!=0)GL20.glDeleteShader(fs);}
    }
    private static boolean admitted(int program){
        // ExtendedShader.getUniform("NormalMat") resolves this Iris uniform.
        return SourceSwordMeshRender.linkedNormalSpaceSupported(program,GL20.glGetUniformLocation(program,"iris_NormalMat")>=0);
    }
    private static void noDirections(){
        int p=program("","Position");
        try {check(admitted(p),"normal-less linked program is allowed without a pass-type exception");}
        finally{GL20.glDeleteProgram(p);}
        p=program("in vec3 Normal; in vec3 iris_Normal; in vec4 at_tangent;","Position");
        try {
            for(String input:new String[]{"Normal","iris_Normal","at_tangent"})check(GL20.glGetAttribLocation(p,input)<0,"driver optimized unused "+input);
            check(admitted(p),"declared but inactive directions need no normal matrix");
        }finally{GL20.glDeleteProgram(p);}
    }
    private static void liveDirections(){
        for(String name:new String[]{"Normal","iris_Normal"}){
            int p=program("in vec3 "+name+";","Position+0.01*"+name);
            try {
                check(GL20.glGetAttribLocation(p,name)>=0,"actual live normal: "+name);
                check(GL20.glGetUniformLocation(p,"iris_NormalMat")<0,"normal matrix really absent");
                check(!admitted(p),"live "+name+" without normal matrix is rejected");
            }finally{GL20.glDeleteProgram(p);}
        }
        int p=program("in vec4 at_tangent;","Position+0.01*(at_tangent.xyz+vec3(at_tangent.w))");
        try {
            check(GL20.glGetAttribLocation(p,"at_tangent")>=0,"actual Iris tangent input is live");
            check(!admitted(p),"live tangent without normal matrix is rejected even with no Normal input");
        }finally{GL20.glDeleteProgram(p);}
    }
    private static void normalMatrix(){
        int p=program("in vec3 iris_Normal; in vec4 at_tangent; uniform mat3 iris_NormalMat;",
            "Position+0.01*iris_NormalMat*(iris_Normal+at_tangent.xyz*at_tangent.w)");
        try {
            check(GL20.glGetUniformLocation(p,"iris_NormalMat")>=0,"normal matrix really linked");
            check(GL20.glGetAttribLocation(p,"iris_Normal")>=0&&GL20.glGetAttribLocation(p,"at_tangent")>=0,"normal and tangent remain live");
            check(admitted(p),"existing normal-matrix path is preserved");
        }finally{GL20.glDeleteProgram(p);}
        p=program("in vec3 iris_Normal; uniform mat3 iris_NormalMat;","Position+0.01*iris_Normal");
        try {
            check(GL20.glGetUniformLocation(p,"iris_NormalMat")<0,"unused declared matrix was optimized out");
            check(!admitted(p),"a declaration does not replace an actual linked transform");
        }finally{GL20.glDeleteProgram(p);}
    }
    public static void main(String[] args)throws Exception{
        check(GLFW.glfwInit(),"GLFW init");GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(16,16,"Resident linked-input check",0,0);check(window!=0,"hidden driver context");
        try {
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();noDirections();liveDirections();normalMatrix();
            check(GL11.glGetError()==GL11.GL_NO_ERROR,"no GL errors");
            String result="{\"status\":\"PASS\",\"checks\":"+checks+",\"linked_programs\":"+programs+",\"actual_client_run\":false,\"actual_iris_pipeline_run\":false}";
            if(args.length>0)Files.writeString(Path.of(args[0]),result);System.out.println(result);
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
