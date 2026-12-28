import java.nio.*;
import java.nio.file.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;
import static org.lwjgl.opengl.GL43C.*;

/** Execute the shipped original D40D vertex wrapper, not a restated tile formula. */
public final class SolarUdivTileGpuCheck {
    public static void main(String[] args) throws Exception {
        if(!GLFW.glfwInit())throw new AssertionError("GLFW initialization failed");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(16,16,"Original tile coordinates",0,0);
        if(window==0)throw new AssertionError("Hidden GL context unavailable");
        GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();
        int shader=glCreateShader(GL_VERTEX_SHADER),program=glCreateProgram();
        int vao=glGenVertexArrays(),buffer=glGenBuffers(),texture=glGenTextures();
        FloatBuffer result=MemoryUtil.memAllocFloat(192*6*4);
        try {
            String source=Files.readString(Path.of(args[0]));
            source=source.replace("void main(){", "out vec4 OriginalTestPosition;\nvoid main(){");
            int end=source.lastIndexOf('}');
            source=source.substring(0,end)+"OriginalTestPosition=gl_Position;"+source.substring(end);
            glShaderSource(shader,source);glCompileShader(shader);
            if(glGetShaderi(shader,GL_COMPILE_STATUS)==0)throw new AssertionError(glGetShaderInfoLog(shader));
            glAttachShader(program,shader);glTransformFeedbackVaryings(program,new CharSequence[]{"OriginalTestPosition"},GL_INTERLEAVED_ATTRIBS);glLinkProgram(program);
            if(glGetProgrami(program,GL_LINK_STATUS)==0)throw new AssertionError(glGetProgramInfoLog(program));
            glUseProgram(program);glUniform4fv(glGetUniformLocation(program,"C_cb0[0]"),new float[]{0,0,0,0,16,12,1f/16,1f/12});
            float[] view=new float[40];view[36]=.5f;glUniform4fv(glGetUniformLocation(program,"C_cb12[0]"),view);
            glActiveTexture(GL_TEXTURE0);glBindTexture(GL_TEXTURE_2D,texture);
            glTexImage2D(GL_TEXTURE_2D,0,GL_R8,16,12,0,GL_RED,GL_UNSIGNED_BYTE,ByteBuffer.allocateDirect(192));
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
            glUniform1i(glGetUniformLocation(program,"C_t0_s1"),0);
            glBindVertexArray(vao);glBindBuffer(GL_TRANSFORM_FEEDBACK_BUFFER,buffer);glBufferData(GL_TRANSFORM_FEEDBACK_BUFFER,result.capacity()*4L,GL_STATIC_READ);
            glBindBufferBase(GL_TRANSFORM_FEEDBACK_BUFFER,0,buffer);glEnable(GL_RASTERIZER_DISCARD);
            glBeginTransformFeedback(GL_POINTS);glDrawArrays(GL_POINTS,0,192*6);glEndTransformFeedback();glDisable(GL_RASTERIZER_DISCARD);
            glGetBufferSubData(GL_TRANSFORM_FEEDBACK_BUFFER,0,result);
            for(int tile=0;tile<192;tile++) {
                float minX=Float.POSITIVE_INFINITY,minY=minX,maxX=Float.NEGATIVE_INFINITY,maxY=maxX;
                for(int corner=0;corner<6;corner++) {
                    int offset=(tile*6+corner)*4;float x=result.get(offset),y=result.get(offset+1);
                    if(!Float.isFinite(x)||!Float.isFinite(y))throw new AssertionError("Nonfinite tile "+tile);
                    minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);
                }
                float left=(tile%16)/8f-1,right=(tile%16+1)/8f-1,bottom=(tile/16)/6f-1,top=(tile/16+1)/6f-1;
                if(Math.abs(minX-left)>1e-6||Math.abs(maxX-right)>1e-6||Math.abs(minY-bottom)>1e-6||Math.abs(maxY-top)>1e-6)
                    throw new AssertionError("Original tile "+tile+" rectangle differs: "+minX+","+maxX+","+minY+","+maxY);
            }
            if(glGetError()!=GL_NO_ERROR)throw new AssertionError("OpenGL error");
            System.out.println("original_D40D_GPU_tiles=192 original_vertices=1152 failures=0 MC=false visual_accepted=false");
        } finally {
            MemoryUtil.memFree(result);glDeleteTextures(texture);glDeleteBuffers(buffer);glDeleteVertexArrays(vao);glDeleteProgram(program);glDeleteShader(shader);
            GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();
        }
    }
}
