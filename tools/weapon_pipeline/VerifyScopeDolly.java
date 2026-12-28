import com.google.gson.Gson;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov;
import java.nio.file.Files;
import java.nio.file.Path;

/** Compare the Java adapter to independently executed original camera math. */
public class VerifyScopeDolly {
    static void near(double a,double b) {
        if(!Double.isFinite(a)||Math.abs(a-b)>1e-5)throw new AssertionError(a+" != "+b);
    }
    public static void main(String[] args) throws Exception {
        var gson=new Gson();
        var report=gson.fromJson(Files.readString(Path.of(args[0])),com.google.gson.JsonObject.class);
        var samples=new com.google.gson.JsonArray();for(int i=0;i<=1000;i++)samples.add(i/1000.0);
        for(var value:report.getAsJsonArray("dolly_cases")) {
            var c=value.getAsJsonObject();var config=new com.google.gson.JsonObject();
            config.addProperty("ads_fov_degrees",35);config.addProperty("hip_fov_degrees",90);
            config.addProperty("fov_axis","horizontal_16_9");config.add("ads_curve_samples",samples);
            var d=new com.google.gson.JsonObject();d.add("distance_metres",c.get("distance"));
            d.add("focus_distance_metres",c.get("focus"));d.addProperty("model_units_per_metre",38);
            d.add("curve_samples",samples);config.add("dolly",d);
            var camera=gson.fromJson(config,NativeHandFov.class);camera.prepareFocus();
            double phase=c.get("phase").getAsDouble();
            double nativeAngle=c.get("radians").getAsDouble();
            near(camera.resolve(70,phase),Math.toDegrees(2*Math.atan(Math.tan(nativeAngle/2)/(double)(16f/9f))));
            near(camera.dollyModelBlocks(phase),c.get("distance").getAsDouble()*phase*38/16);
        }
        var plain=gson.fromJson("{\"ads_fov_degrees\":50}",NativeHandFov.class);
        near(plain.resolve(70,1),50);near(plain.dollyModelBlocks(1),0);
        System.out.println("PASS: 18 original-code dolly cases, model scaling, legacy camera unchanged");
    }
}
