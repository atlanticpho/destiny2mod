import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;
import java.nio.file.*;

/** Execute the production scene-light compute on a hidden actual GL context.
 * This tests the transport/algebra, not the final smoke's appearance. */
public final class NativeSceneLightShaderChecks {
    public static void main(String[] args)throws Exception{
        if(!GLFW.glfwInit())throw new AssertionError("GLFW initialization failed");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
        long window=GLFW.glfwCreateWindow(32,32,"scene-light-check",0,0);
        if(window==0)throw new AssertionError("Hidden GL4.3 context unavailable");
        try{
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
            var source=Files.readString(Path.of(args[0]));int from=source.indexOf("#version 430 core"),to=source.indexOf("\"\"\";",from);
            int shader=GL20.glCreateShader(GL43.GL_COMPUTE_SHADER);GL20.glShaderSource(shader,source.substring(from,to));GL20.glCompileShader(shader);
            if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==0)throw new AssertionError(GL20.glGetShaderInfoLog(shader));
            int program=GL20.glCreateProgram();GL20.glAttachShader(program,shader);GL20.glLinkProgram(program);
            if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==0)throw new AssertionError(GL20.glGetProgramInfoLog(program));
            int cells=8*8*4;int[] packed=new int[cells];for(int i=0;i<cells;i++)packed[i]=i;
            int buffer=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,buffer);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,packed,GL15.GL_STATIC_DRAW);GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,buffer);
            float[] lightmap=new float[16*16*4];for(int i=0;i<256;i++){lightmap[i*4]=(i&15)/15f;lightmap[i*4+1]=(i>>4)/15f;lightmap[i*4+2]=.25f;lightmap[i*4+3]=1;}
            GL13.glActiveTexture(GL13.GL_TEXTURE0);int light=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,light);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_RGBA32F,16,16,0,GL11.GL_RGBA,GL11.GL_FLOAT,lightmap);GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
            int[] outputs=new int[3];float[] owned=new float[cells*4];for(int i=0;i<cells;i++){owned[i*4]=-.5f;owned[i*4+1]=.125f;owned[i*4+2]=-.25f;owned[i*4+3]=.75f;}
            for(int c=0;c<3;c++){
                GL13.glActiveTexture(GL13.GL_TEXTURE1+c);int input=GL11.glGenTextures();GL11.glBindTexture(GL12.GL_TEXTURE_3D,input);
                GL12.glTexImage3D(GL12.GL_TEXTURE_3D,0,GL30.GL_RGBA16F,8,8,4,0,GL11.GL_RGBA,GL11.GL_FLOAT,owned);GL11.glTexParameteri(GL12.GL_TEXTURE_3D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
                outputs[c]=GL11.glGenTextures();GL13.glActiveTexture(GL13.GL_TEXTURE4+c);GL11.glBindTexture(GL12.GL_TEXTURE_3D,outputs[c]);
                GL12.glTexImage3D(GL12.GL_TEXTURE_3D,0,GL30.GL_RGBA16F,8,8,4,0,GL11.GL_RGBA,GL11.GL_FLOAT,(java.nio.ByteBuffer)null);
                GL42.glBindImageTexture(c,outputs[c],0,true,0,GL15.GL_WRITE_ONLY,GL30.GL_RGBA16F);
            }
            GL20.glUseProgram(program);GL43.glDispatchCompute(1,1,4);GL42.glMemoryBarrier(GL42.GL_TEXTURE_UPDATE_BARRIER_BIT);
            int checks=0;
            for(int c=0;c<3;c++){
                GL11.glBindTexture(GL12.GL_TEXTURE_3D,outputs[c]);float[] actual=new float[owned.length];GL11.glGetTexImage(GL12.GL_TEXTURE_3D,0,GL11.GL_RGBA,GL11.GL_FLOAT,actual);
                for(int i=0;i<cells;i++)for(int lane=0;lane<4;lane++){
                    float expected=owned[i*4+lane]+(lane==3?lightmap[i*4+c]:0);
                    if(Math.abs(actual[i*4+lane]-expected)>.002f)throw new AssertionError("cell="+i+" colour="+c+" lane="+lane+" actual="+actual[i*4+lane]+" expected="+expected);
                    checks++;
                }
            }
            if(GL11.glGetError()!=GL11.GL_NO_ERROR)throw new AssertionError("GL transport error");
            System.out.println("PASS NativeSceneLightShaderChecks: "+checks+" actual GPU values;256 sky/block combinations, signed owned SH preserved; "+GL11.glGetString(GL11.GL_RENDERER));
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
