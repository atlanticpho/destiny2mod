import com.google.gson.JsonParser;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import java.nio.file.*;
import java.util.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL33C.*;

/** Link every generated production unit using the actual MC import processor. */
public final class CurrentForwardShaderChecks {
    private static final Path SHADERS=Path.of("src/main/resources/assets/minecraft/shaders");
    private static String preprocess(String source){
        var seen=new HashSet<String>();
        return String.join("",new GlslPreprocessor(){
            public String applyImport(boolean inline,String name){
                if(!seen.add(name))return null;
                var path=SHADERS.resolve(inline?"core":"include").resolve(name).normalize();
                if(!path.startsWith(SHADERS))throw new IllegalArgumentException("Escaping shader import");
                try{return Files.readString(path);}catch(java.io.IOException error){throw new java.io.UncheckedIOException(error);}
            }
        }.process(source));
    }
    public static void main(String[] args)throws Exception{
        Path root=Path.of("build/generated/weapon-forward-shaders/assets");
        var index=JsonParser.parseString(Files.readString(root.resolve("destiny2mod/native/current_forward_programs.json"))).getAsJsonObject();
        if(!GLFW.glfwInit())throw new AssertionError("GLFW init");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(8,8,"forward shader checks",0,0);
        if(window==0)throw new AssertionError("Hidden context unavailable");
        int count=0;double total=0,max=0;
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
            for(var value:index.getAsJsonArray("programs")){
                var row=value.getAsJsonObject();int variant=row.get("variant").getAsInt();
                String name=row.get("shader").getAsString().split(":",2)[1];
                String fragment=Files.readString(root.resolve("minecraft/shaders/core/"+name+".fsh"));
                if(!fragment.contains("#define D2_CURRENT_VARIANT "+variant+"\n"))throw new AssertionError("Shader identity mismatch");
                long start=System.nanoTime();int program=glCreateProgram();
                try{
                    for(int type:new int[]{GL_VERTEX_SHADER,GL_FRAGMENT_SHADER}){
                        String source=type==GL_VERTEX_SHADER?Files.readString(SHADERS.resolve("core/d2_lens_radial_cube.vsh")):fragment;
                        int shader=glCreateShader(type);glShaderSource(shader,preprocess(source));glCompileShader(shader);
                        if(glGetShaderi(shader,GL_COMPILE_STATUS)==0)throw new AssertionError(variant+": "+glGetShaderInfoLog(shader));
                        glAttachShader(program,shader);glDeleteShader(shader);
                    }
                    glLinkProgram(program);
                    if(glGetProgrami(program,GL_LINK_STATUS)==0)throw new AssertionError(variant+": "+glGetProgramInfoLog(program));
                }finally{glDeleteProgram(program);}
                double elapsed=(System.nanoTime()-start)/1e9;total+=elapsed;max=Math.max(max,elapsed);count++;
            }
            if(count==0||glGetError()!=GL_NO_ERROR)throw new AssertionError("Empty index or GL error");
            System.out.println("CURRENT_FORWARD_UNITS_PASS programs="+count+" total_seconds="+total+" max_seconds="+max+" GL="+glGetString(GL_VERSION));
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
