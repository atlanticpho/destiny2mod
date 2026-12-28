package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeObjectPoseMapper;
import com.google.gson.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Original x64 object poses, independently mapped by the existing Python exporter. */
public final class NativeObjectPoseMapperSmoke {
    private NativeObjectPoseMapperSmoke() { }
    public static void main(String[] args) throws Exception {
        JsonObject document = JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        int count=0, bones=0;
        double maximum=0, quaternionMaximum=0;
        for (JsonElement e : document.getAsJsonArray("weapons")) {
            JsonObject row = e.getAsJsonObject();
            NativeObjectPoseMapper mapper = new NativeObjectPoseMapper(row.getAsJsonObject("weapon_rig"),row.getAsJsonArray("source_skeleton"),2);
            for (JsonElement se : row.getAsJsonArray("samples")) {
                JsonObject sample = se.getAsJsonObject();
                Map<String,NativeObjectPoseMapper.LocalPose> actual = mapper.map(matrix(sample.getAsJsonArray("object_poses")));
                JsonObject expected = sample.getAsJsonObject("expected");
                if (actual.size()!=expected.size()) throw new AssertionError("Bone count differs");
                for (Map.Entry<String,NativeObjectPoseMapper.LocalPose> entry : actual.entrySet()) {
                    NativeObjectPoseMapper.LocalPose pose = entry.getValue();
                    JsonObject want = expected.getAsJsonObject(entry.getKey());
                    String label = row.get("weapon")+" "+sample.get("label")+" "+entry.getKey();
                    maximum=Math.max(maximum,compare(pose.positionPixels(),values(want.getAsJsonArray("position")),label));
                    maximum=Math.max(maximum,compare(pose.scale(),values(want.getAsJsonArray("scale")),label));
                    maximum=Math.max(maximum,compare(pose.restPixels(),values(want.getAsJsonArray("rest")),label));
                    double[][] m=matrix(want.getAsJsonArray("matrix"));
                    for (int i=0;i<4;i++) maximum=Math.max(maximum,compare(pose.matrixPixels()[i],m[i],label));
                    double[] q=pose.rotationXyzw(),wq=values(want.getAsJsonArray("rotation_xyzw"));
                    double dot=0;for(int i=0;i<4;i++)dot+=q[i]*wq[i];
                    if(dot<0)for(int i=0;i<4;i++)wq[i]*=-1;
                    quaternionMaximum=Math.max(quaternionMaximum,compare(q,wq,label));
                    bones++;
                }
                count++;
            }
        }
        JsonObject result = new JsonObject();result.addProperty("passed",true);
        result.addProperty("weapons",document.getAsJsonArray("weapons").size());
        result.addProperty("samples",count);result.addProperty("mapped_bones",bones);
        result.addProperty("maximum_absolute_error",maximum);result.addProperty("maximum_quaternion_error",quaternionMaximum);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
    private static double compare(double[] actual,double[] expected,String label) {
        if(actual.length!=expected.length)throw new AssertionError("Wrong width: "+label);
        double max=0;for(int i=0;i<actual.length;i++){
            double error=Math.abs(actual[i]-expected[i]);if(!(error<2e-6))throw new AssertionError(label+" component "+i+" error "+error
                    +" actual="+java.util.Arrays.toString(actual)+" expected="+java.util.Arrays.toString(expected));
            max=Math.max(max,error);
        }return max;
    }
    private static double[] values(JsonArray array) {
        double[] result=new double[array.size()];for(int i=0;i<result.length;i++)result[i]=array.get(i).getAsDouble();return result;
    }
    private static double[][] matrix(JsonArray array) {
        double[][] result=new double[array.size()][];for(int i=0;i<result.length;i++)result[i]=values(array.get(i).getAsJsonArray());return result;
    }
}
