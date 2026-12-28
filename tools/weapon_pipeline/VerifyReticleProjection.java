import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import java.nio.file.*;
import com.atlanticpho.destiny2mod.client.render.NativeReticleRenderer;

/** Load real generated layouts and compare projection with scalar perspective math. */
public final class VerifyReticleProjection {
    static void check(boolean ok,String message) { if(!ok)throw new AssertionError(message); }
    static void near(double a,double b) { check(Math.abs(a-b)<0.0002,"projection: "+a+" != "+b); }
    public static void main(String[] args)throws Exception {
        var gson=new GsonBuilder().registerTypeAdapter(ResourceLocation.class,
            (JsonDeserializer<ResourceLocation>)(e,t,c)->ResourceLocation.parse(e.getAsString())).create();
        int meshes=0,points=0;
        for(String path:args) {
            var doc=JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
            check(doc.get("mc_projection_ready").getAsBoolean(),"incomplete layout");
            check(!doc.get("native_optics_recovered").getAsBoolean(),"must preserve adapter limitation");
            var fragment=doc.getAsJsonObject("display_fragment");
            var display=gson.fromJson(fragment,GunDisplay.class);display.init();
            var legacy=fragment.deepCopy();
            for(var entry:legacy.getAsJsonObject("crosshairs").getAsJsonObject("ads").getAsJsonArray("layers"))
                entry.getAsJsonObject().getAsJsonObject("source_mesh").remove("display_scale");
            var oldDisplay=gson.fromJson(legacy,GunDisplay.class);oldDisplay.init();
            check(oldDisplay.getCrosshairs().select(false,1).layers.getFirst().sourceMesh.displayScale==2f,"existing packs use new readable default");
            check(display.getCrosshairs().select(false,0)==null,"hip retains existing display");
            for(var layer:display.getCrosshairs().select(false,1).layers) {
                check(layer.size==null && layer.uv==null,"no fabricated rectangle");
                var mesh=layer.sourceMesh;
                check(mesh.displayScale==2f,"MC readability scale doubles original size");
                for(float degrees:new float[]{20,70,110}) {
                    float radians=(float)Math.toRadians(degrees);double focal=1/Math.tan(radians/2);
                    var projection=new Matrix4f().perspective(radians,16f/9f,.05f,1000f);
                    NativeReticleRenderer.captureLens(projection);
                    var captured=NativeReticleRenderer.class.getDeclaredField("worldProjection");captured.setAccessible(true);
                    var clean=new Matrix4f((Matrix4f)captured.get(null));
                    projection.rotateZ(.4f).translate(.1f,.2f,0); // vanilla bob/portal later mutates the same object
                    check(clean.equals((Matrix4f)captured.get(null)),"captured lens must not inherit later bob");
                    projection.set(clean);
                    var a=mesh.project(projection,1920,1080);var b=mesh.project(projection,960,540);
                    check(a!=null && b!=null,"valid mesh projected");
                    for(int i=0;i<a.length;i++) {
                        var p=mesh.positions[i];double depth=mesh.depthOffset-p[2];
                        near(a[i][0],960+960*p[0]*mesh.displayScale*focal/(16f/9f)/depth);
                        near(a[i][1],540-540*p[1]*mesh.displayScale*focal/depth);
                        near(a[i][0],b[i][0]*2);near(a[i][1],b[i][1]*2);points++;
                    }
                }
                check(mesh.project(new Matrix4f().zero(),1920,1080)==null,"zero w rejected");
                check(mesh.project(new Matrix4f().perspective(1,1,100,1000),1920,1080)==null,"near plane rejected");
                check(mesh.project(new Matrix4f(),0,1080)==null,"empty viewport rejected");
                meshes++;
            }
            var broken=fragment.deepCopy();broken.getAsJsonObject("crosshairs").getAsJsonObject("ads")
                .getAsJsonArray("layers").get(0).getAsJsonObject().add("size",JsonParser.parseString("[32,32]"));
            try { gson.fromJson(broken,GunDisplay.class).init();throw new AssertionError("mixed manual and source placement accepted"); }
            catch(IllegalArgumentException expected) {}
        }
        check(meshes>0,"no real layouts supplied");
        System.out.println("Source reticle display/projection checks passed: "+meshes+" meshes, "+points+" vertices across FOV/GUI scales");
    }
}
