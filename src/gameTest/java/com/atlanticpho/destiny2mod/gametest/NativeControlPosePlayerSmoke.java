package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlPosePlayer;
import com.google.gson.*;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Native compositor + native FK + independent Python mapping end-to-end oracle. */
public final class NativeControlPosePlayerSmoke {
    private NativeControlPosePlayerSmoke() { }
    public static void main(String[] args) throws Exception {
        Path summaryPath=Path.of(args[0]);JsonObject summary=read(summaryPath);
        JsonArray weapons=new JsonArray();int cases=0,boneCount=0;double maximumDelta=0,maximumApplied=0,maximumSourceGap=0;
        for(JsonElement e:summary.getAsJsonArray("weapons")) {
            JsonObject index=e.getAsJsonObject();JsonObject fixture=read(Path.of(index.get("fixture").getAsString()));
            JsonObject resources=fixture.getAsJsonObject("resources");
            NativeControlPosePlayer player=new NativeControlPosePlayer(fixture.getAsJsonObject("bundle"),location->new com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip(resources.getAsJsonObject(location)));
            double weaponDelta=0,weaponApplied=0,sourceGap=0;
            for(JsonElement ce:fixture.getAsJsonArray("cases")) {
                JsonObject c=ce.getAsJsonObject();JsonObject parameters=c.getAsJsonObject("parameters");
                Map<String,NativeControlPosePlayer.Correction> actual=player.sample("fire",fixture.get("hip_clip").getAsString(),
                        c.get("phase").getAsFloat(),fixture.get("ads_clip").getAsString(),c.get("scope").getAsFloat(),
                        key->{if(!parameters.has(key))throw new AssertionError("Undeclared operator input "+key);return parameters.get(key).getAsDouble();});
                for(Map.Entry<String,JsonElement> b:c.getAsJsonObject("bones").entrySet()) {
                    JsonObject expected=b.getValue().getAsJsonObject();String label=index.get("weapon")+" "+c.get("phase")+" "+c.get("scope")+" "+c.get("driver")+" "+b.getKey();
                    NativeControlPosePlayer.Correction correction=actual.get(b.getKey());
                    Matrix4d delta=correction==null?new Matrix4d():correction.delta();
                    weaponDelta=Math.max(weaponDelta,compare(delta,expected.getAsJsonArray("delta"),label+" delta"));
                    double[][] raw=matrix(expected.getAsJsonArray("current_channels"));float[][] channel=new float[3][];
                    for(int i=0;i<3;i++){channel[i]=new float[raw[i].length];for(int j=0;j<raw[i].length;j++)channel[i][j]=(float)raw[i][j];}
                    float[][] corrected=correction==null?channel:correction.apply(channel);
                    if(correction!=null) {
                        float[][] adapted={channel[0].clone(),channel[1].clone(),channel[2].clone()};
                        adapted[0][0]+=.25f/16;
                        float[][] preserved=correction.apply(adapted);
                        if(Math.abs((preserved[0][0]-corrected[0][0])*16-.25)>.00002)
                            throw new AssertionError(label+" discarded an existing MC holding/part translation");
                    }
                    double[] rest=values(expected.getAsJsonArray("rest"));
                    Matrix4d pose=new Matrix4d().translationRotateScale(
                        new Vector3d(rest[0]+corrected[0][0]*16,rest[1]-corrected[0][1]*16,rest[2]+corrected[0][2]*16),
                        new Quaterniond(corrected[1][0],corrected[1][1],corrected[1][2],corrected[1][3]).normalize(),
                        new Vector3d(corrected[2][0],corrected[2][1],corrected[2][2]));
                    weaponApplied=Math.max(weaponApplied,compare(pose,expected.getAsJsonArray("expected_applied"),label+" applied"));
                    double[][] full=matrix(expected.getAsJsonArray("expected_full"));
                    sourceGap=Math.max(sourceGap,new Vector3d(pose.m30()-full[0][3],pose.m31()-full[1][3],pose.m32()-full[2][3]).length());
                    boneCount++;
                }
                cases++;
            }
            maximumDelta=Math.max(maximumDelta,weaponDelta);maximumApplied=Math.max(maximumApplied,weaponApplied);maximumSourceGap=Math.max(maximumSourceGap,sourceGap);
            JsonObject row=new JsonObject();row.addProperty("weapon",index.get("weapon").getAsString());row.addProperty("maximum_delta_error",weaponDelta);
            row.addProperty("maximum_applied_error",weaponApplied);row.addProperty("maximum_corrected_source_gap_model_units",sourceGap);
            row.addProperty("source_gap_within_half_export_pixel",sourceGap<=.005);weapons.add(row);System.out.println(row);
            if(sourceGap>.0002)throw new AssertionError(index.get("weapon")+" does not close against original full controls: "+sourceGap);
        }
        JsonObject result=new JsonObject();result.addProperty("passed",true);result.add("weapons",weapons);result.addProperty("cases",cases);result.addProperty("bones",boneCount);
        result.addProperty("maximum_delta_error",maximumDelta);result.addProperty("maximum_applied_error",maximumApplied);result.addProperty("maximum_corrected_source_gap_model_units",maximumSourceGap);
        result.addProperty("source_gap_is_separate_from_operator_correctness",true);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));
    }
    private static JsonObject read(Path path)throws Exception{return JsonParser.parseString(Files.readString(path)).getAsJsonObject();}
    private static double compare(Matrix4d actual,JsonArray expected,String label){
        double maximum=0;
        for(int r=0;r<4;r++)for(int c=0;c<4;c++){
            double error=Math.abs(actual.get(c,r)-expected.get(r).getAsJsonArray().get(c).getAsDouble());
            if(!(error<.0002))throw new AssertionError(label+" "+r+","+c+" error="+error);
            maximum=Math.max(maximum,error);
        }return maximum;
    }
    private static double[] values(JsonArray array){double[] out=new double[array.size()];for(int i=0;i<out.length;i++)out[i]=array.get(i).getAsDouble();return out;}
    private static double[][] matrix(JsonArray array){double[][] out=new double[array.size()][];for(int i=0;i<out.length;i++)out[i]=values(array.get(i).getAsJsonArray());return out;}
}
