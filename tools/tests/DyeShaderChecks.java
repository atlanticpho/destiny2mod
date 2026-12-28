import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL33C.*;
import java.nio.*;
import java.nio.file.*;
import org.lwjgl.BufferUtils;

/** Hidden independent driver context: compile real shaders and sample categorical dye/normal outputs. */
public final class DyeShaderChecks {
    private static final Path ROOT=Path.of("src/main/resources/assets/minecraft/shaders/core");
    private static int program(String vertex,String fragment){
        int p=glCreateProgram();
        for(int type:new int[]{GL_VERTEX_SHADER,GL_FRAGMENT_SHADER}){
            var included=new java.util.HashSet<String>();
            var processor=new com.mojang.blaze3d.preprocessor.GlslPreprocessor(){
                @Override public String applyImport(boolean inline,String name){
                    if(!included.add(name))return null;
                    Path file=(inline?ROOT:ROOT.getParent().resolve("include")).resolve(name).normalize();
                    if(!file.startsWith(ROOT.getParent()))throw new IllegalArgumentException("Shader import outside shader directory");
                    try{return Files.readString(file);}catch(java.io.IOException error){throw new java.io.UncheckedIOException(error);}
                }
            };
            String source=String.join("",processor.process(type==GL_VERTEX_SHADER?vertex:fragment));
            int s=glCreateShader(type);glShaderSource(s,source);glCompileShader(s);
            if(glGetShaderi(s,GL_COMPILE_STATUS)==0)throw new AssertionError(glGetShaderInfoLog(s));
            glAttachShader(p,s);glDeleteShader(s);
        }
        glLinkProgram(p);if(glGetProgrami(p,GL_LINK_STATUS)==0)throw new AssertionError(glGetProgramInfoLog(p));return p;
    }
    private static void setup(int p){
        glUseProgram(p);float[] identity={1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1};
        glUniformMatrix4fv(glGetUniformLocation(p,"ModelViewMat"),false,identity);glUniformMatrix4fv(glGetUniformLocation(p,"ProjMat"),false,identity);
        int vao=glGenVertexArrays();glBindVertexArray(vao);int buffer=glGenBuffers();glBindBuffer(GL_ARRAY_BUFFER,buffer);
        glBufferData(GL_ARRAY_BUFFER,new float[]{-1,-1,0,3,-1,0,-1,3,0},GL_STATIC_DRAW);
        int position=glGetAttribLocation(p,"Position");glEnableVertexAttribArray(position);glVertexAttribPointer(position,3,GL_FLOAT,false,12,0L);
        int color=glGetAttribLocation(p,"Color");if(color>=0)glVertexAttrib4f(color,1,1,1,1);
        int uv=glGetAttribLocation(p,"UV0");if(uv>=0)glVertexAttrib2f(uv,.5f,.5f);
        int normal=glGetAttribLocation(p,"Normal");if(normal>=0)glVertexAttrib3f(normal,0,0,1);
    }
    private static int texture(int unit){int tex=glGenTextures();glActiveTexture(GL_TEXTURE0+unit);glBindTexture(GL_TEXTURE_2D,tex);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);return tex;}
    private static float[] draw(){glClearColor(0,0,0,0);glClear(GL_COLOR_BUFFER_BIT);glDrawArrays(GL_TRIANGLES,0,3);float[] pixel=new float[4];glReadPixels(1,1,1,1,GL_RGBA,GL_FLOAT,pixel);return pixel;}
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static float srgb(float v){return v<=.0031308?v*12.92f:(float)(1.055*Math.pow(v,1/2.4)-.055);}
    public static void main(String[] args)throws Exception{
        if(!GLFW.glfwInit())throw new AssertionError("GLFW initialization failed");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,3);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(8,8,"shader checks",0,0);check(window!=0,"Hidden GL context unavailable");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
            String meshVertex=Files.readString(ROOT.resolve("destiny_mesh.vsh")),meshFragment=Files.readString(ROOT.resolve("destiny_mesh.fsh"));
            glDeleteProgram(program(meshVertex,meshFragment));
            int dye=program(Files.readString(ROOT.resolve("d2_dye_emission.vsh")),Files.readString(ROOT.resolve("d2_dye_emission.fsh")));
            int fb=glGenFramebuffers();glBindFramebuffer(GL_FRAMEBUFFER,fb);int target=texture(0);
            glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA32F,4,4,0,GL_RGBA,GL_FLOAT,(ByteBuffer)null);glFramebufferTexture2D(GL_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,target,0);
            check(glCheckFramebufferStatus(GL_FRAMEBUFFER)==GL_FRAMEBUFFER_COMPLETE,"Float framebuffer unavailable");glViewport(0,0,4,4);
            setup(dye);texture(0);glUniform1i(glGetUniformLocation(dye,"Sampler0"),0);glUniform1f(glGetUniformLocation(dye,"WeightScale"),2);
            texture(1);glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA32F,1,1,0,GL_RGBA,GL_FLOAT,new float[]{0,0,0,1});
            glUniform1i(glGetUniformLocation(dye,"Sampler1"),1);glActiveTexture(GL_TEXTURE0);
            for(int i=0;i<6;i++)glUniform4f(glGetUniformLocation(dye,"Dye"+i),.05f*(i+1),.02f*(6-i),.1f,1);
            float maxError=0;
            for(int slot=0;slot<6;slot++){
                ByteBuffer bytes=BufferUtils.createByteBuffer(4).put((byte)slot).put((byte)128).put((byte)0).put((byte)255);bytes.flip();
                glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,1,1,0,GL_RGBA,GL_UNSIGNED_BYTE,bytes);var actual=draw();
                float weight=32768f/65535f*2;
                float[] emission={.05f*(slot+1)*weight,.02f*(6-slot)*weight,.1f*weight};
                double peak=Math.max(emission[0],Math.max(emission[1],emission[2]));
                double packed=.5*(1+Math.clamp(Math.log(peak+1./128)/Math.log(2)*.0769230798+.538461566,0,1));
                float gain=(float)(Math.pow(2,Math.clamp(2*packed-1.00784314,0,1)*13-7)-1./128);
                float[] expected={srgb(emission[0]*gain),srgb(emission[1]*gain),srgb(emission[2]*gain),1};
                for(int i=0;i<4;i++)maxError=Math.max(maxError,Math.abs(actual[i]-expected[i]));
            }
            check(maxError<2e-5,"GPU categorical slot or 16-bit weight incorrect: "+maxError);
            // Reuse the exact production branch; output the decoded normal to isolate B semantics.
            String debug=meshFragment.replace("fragColor = vec4(diffuse + spec, albedo.a) * vertexColor * ColorModulator;","fragColor = vec4(normalize(tangentNormal) * .5 + .5, 1.0);");
            int normalProgram=program(meshVertex,debug);setup(normalProgram);
            texture(0);glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA32F,1,1,0,GL_RGBA,GL_FLOAT,new float[]{1,1,1,1});glUniform1i(glGetUniformLocation(normalProgram,"Sampler0"),0);
            texture(3);glUniform1i(glGetUniformLocation(normalProgram,"Sampler3"),3);
            float[][] normalResult=new float[4][];
            for(int i=0;i<4;i++){
                glUniform1f(glGetUniformLocation(normalProgram,"LabPbrNormal"),i<2?1:0);
                glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA32F,1,1,0,GL_RGBA,GL_FLOAT,new float[]{.8f,.4f,i%2==0?.1f:.9f,1});normalResult[i]=draw();
            }
            check(Math.abs(normalResult[0][2]-normalResult[1][2])<1e-6,"LabPBR AO rotated the normal");
            check(Math.abs(normalResult[0][2]-(Math.sqrt(.6)*.5+.5))<1e-6,"LabPBR Z reconstruction incorrect");
            check(Math.abs(normalResult[2][2]-normalResult[3][2])>.5,"Older XYZ decoding changed");
            check(glGetError()==GL_NO_ERROR,"OpenGL error during source shader checks");
            System.out.println("DYE_SHADER_CHECKS_PASS GL="+glGetString(GL_VERSION)+" weight_slot_cases=6 error="+maxError+" labpbr_rg=true legacy_xyz=true");
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
