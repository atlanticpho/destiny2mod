package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Driver compilation of the selected catalog using production GLSL adaptation. */
public final class NativeArcMaterialGlChecks {
    public static void main(String[] args)throws Exception{
        Path assets=Path.of(args[0]);var catalog=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
        if(!GLFW.glfwInit())throw new IllegalStateException("GLFW init failed");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(32,32,"Source shader check",0,0);
        if(window==0)throw new IllegalStateException("Hidden GL context failed");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
            int count=0;
            for(var value:catalog.getAsJsonArray("stages")){
                var row=value.getAsJsonObject();var ref=row.getAsJsonObject("wrapper");
                var text=Files.readString(assets.resolve(ref.get("resource").getAsString().split(":",2)[1]));
                String stage=row.get("stage").getAsString(),material=row.get("material").getAsString();
                var source=new NativeSolarMaterialGl.StageText(material,stage,text,ref.get("sha256").getAsString(),row.getAsJsonObject("ABI"));
                Map<String,Integer> locations=new LinkedHashMap<>();
                for(var signature:row.getAsJsonObject("ABI").getAsJsonArray("signature")){
                    var entry=signature.getAsJsonObject();String semantic=entry.get("semantic").getAsString();
                    if(!semantic.startsWith("SV_"))locations.putIfAbsent(semantic,locations.size());
                }
                int shader=GL20.glCreateShader(switch(stage){case "Vertex"->GL20.GL_VERTEX_SHADER;case "Pixel"->GL20.GL_FRAGMENT_SHADER;case "Compute"->GL43.GL_COMPUTE_SHADER;default->throw new AssertionError(stage);}),program=0;
                try{
                    GL20.glShaderSource(shader,NativeSolarMaterialGl.adaptedSource(source,locations,false,false));GL20.glCompileShader(shader);
                    if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==0)throw new AssertionError(material+"/"+stage+": "+GL20.glGetShaderInfoLog(shader));
                    program=GL20.glCreateProgram();GL41.glProgramParameteri(program,GL41.GL_PROGRAM_SEPARABLE,GL11.GL_TRUE);
                    GL20.glAttachShader(program,shader);GL20.glLinkProgram(program);
                    if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==0)throw new AssertionError(material+"/"+stage+": "+GL20.glGetProgramInfoLog(program));
                    count++;
                }finally{GL20.glDeleteShader(shader);if(program!=0)GL20.glDeleteProgram(program);}
            }
            System.out.println("PASS: "+count+" source stages compiled/linked on "+GL11.glGetString(GL11.GL_RENDERER)+"; no visual acceptance inferred");
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
