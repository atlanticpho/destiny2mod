import com.atlanticpho.destiny2mod.client.render.NativeCameraPose;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov;
import com.google.gson.*;
import org.joml.*;
import java.nio.file.*;

/** Java adapter compared with actual offline native instruction outputs. */
public final class VerifyNativeCameraPose {
    static Matrix4f pose(JsonArray a){
        return new Matrix4f().translationRotateScale(new Vector3f(a.get(4).getAsFloat(),a.get(5).getAsFloat(),a.get(6).getAsFloat()),
            new Quaternionf(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat()),
            new Vector3f(a.get(7).getAsFloat()));
    }
    static void near(double a,double b){if(!Double.isFinite(a)||java.lang.Math.abs(a-b)>4e-6)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args)throws Exception{
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();int n=0;
        for(var value:root.getAsJsonArray("pose_cases")){
            var c=value.getAsJsonObject();var result=pose(c.getAsJsonArray("from_pose")).invert();
            NativeCameraPose.interpolate(result,pose(c.getAsJsonArray("to_pose")).invert(),result,c.get("weight").getAsFloat());
            var expected=c.getAsJsonArray("native_inverse");
            for(int row=0;row<4;row++)for(int col=0;col<4;col++)near(result.get(col,row),expected.get(row).getAsJsonArray().get(col).getAsDouble());
            n++;
        }
        var samples=new JsonArray();for(int i=0;i<=1000;i++)samples.add(i/1000.0);
        var profile=JsonParser.parseString("{\"ads_fov_degrees\":35,\"hip_fov_degrees\":90,\"fov_axis\":\"horizontal_16_9\",\"dolly\":{\"distance_metres\":0.2,\"model_units_per_metre\":38,\"focus_binding\":{\"bone\":\"root\",\"point_blocks\":[0,0,0]}}}").getAsJsonObject();
        profile.add("ads_curve_samples",samples);profile.add("pose_curve_samples",samples);profile.getAsJsonObject("dolly").add("curve_samples",samples);
        var camera=new Gson().fromJson(profile,NativeHandFov.class);camera.prepareFocus();
        near(camera.resolve(70,1),java.lang.Math.toDegrees(2*java.lang.Math.atan(java.lang.Math.tan(java.lang.Math.toRadians(35)/2)/(double)(16f/9f))));
        for(double phase:new double[]{0,.25,.5,1})for(double depth:new double[]{.1,.5,1.3}){
            near(camera.focusMetres((depth+.2*phase)*38/16,phase),depth);
            near(camera.dollyTangentRatio(phase,depth),depth/(depth+.2*phase));
        }
        near(camera.dollyTangentRatio(1,0),1);near(camera.dollyTangentRatio(1,-.2),1);
        var binding=camera.focusBinding();
        binding.reference=new float[][]{{1,0,0,.2f},{0,1,0,-1.5f},{0,0,1,-.7f},{0,0,0,1}};
        camera.prepareFocus();
        var point=new org.joml.Matrix4f(binding.referenceMatrix()).translate(0,1.5f,0).transformPosition(new Vector3f());
        near(point.x,.2);near(point.y,0);near(point.z,-.7);
        near(camera.sourceFocusMetres(.302*38/16),.302);
        System.out.println("PASS "+n+" native pose cases; same-frame focus, dolly scaling and native guards");
    }
}
