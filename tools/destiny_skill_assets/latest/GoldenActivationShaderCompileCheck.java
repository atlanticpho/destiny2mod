import com.google.gson.*;
import java.nio.file.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL20C;

/** Actual production wrappers, hidden standalone GL context; no MC. */
public final class GoldenActivationShaderCompileCheck {
    public static void main(String[] args)throws Exception {
        var assets=Path.of(args[0]);var catalog=JsonParser.parseString(Files.readString(
            assets.resolve("native_skills/hunter_golden/activation_source/catalog.json"))).getAsJsonObject();
        if(!GLFW.glfwInit())throw new IllegalStateException("Standalone GLFW unavailable");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(16,16,"Golden original material compile",0,0);
        if(window==0){GLFW.glfwTerminate();throw new IllegalStateException("Hidden standalone GL4.3 context unavailable");}
        GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();int count=0;
        try{
            for(var value:catalog.getAsJsonArray("stages")){
                var row=value.getAsJsonObject();String material=row.get("material").getAsString(),stage=row.get("stage").getAsString();
                String resource=row.getAsJsonObject("wrapper").get("resource").getAsString().split(":",2)[1];
                int shader=GL20C.glCreateShader(stage.equals("Vertex")?GL20C.GL_VERTEX_SHADER:GL20C.GL_FRAGMENT_SHADER);
                GL20C.glShaderSource(shader,Files.readString(assets.resolve(resource)));GL20C.glCompileShader(shader);
                if(GL20C.glGetShaderi(shader,GL20C.GL_COMPILE_STATUS)==GL20C.GL_FALSE)
                    throw new AssertionError(material+" "+stage+" "+GL20C.glGetShaderInfoLog(shader));
                GL20C.glDeleteShader(shader);count++;System.out.println("GOLDEN_ORIGINAL_SHADER_COMPILE_PASS "+material+" "+stage);
            }
            if(count!=22)throw new AssertionError("Changed original Golden admitted stage count "+count);
            System.out.println("PASS production_wrappers=22 GL_compile_only=true draw=false MC=false visual=false");
        }finally{GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
