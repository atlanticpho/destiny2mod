package com.atlanticpho.destiny2mod.client.animation;
import com.google.gson.*;
import java.nio.file.*;
import java.util.Map;

/** Compares the declared six-layer stack to independent245048 VM outputs. */
public final class ThundercrashControlCheck {
 public static void main(String[] args)throws Exception {
  var profile=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
  var oracle=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
  var sampler=new NativeThundercrashControlSampler(profile);
  var definition=GuardianActionDefinitions.resolve(18,false,false,0,0,1);
  if(!definition.clip().isEmpty()||definition.mode()!=GuardianActionPlayback.Mode.CONTROLS)
      throw new AssertionError("Flight must consume native controls without a carrier clip");
  for(float age:new float[]{0,20,59.9f,60,80}){
      var active=GuardianActionPlayback.sample(definition.mode(),null,age,60,true);
      if(active.active()!=(age<60))throw new AssertionError("Flight outlived authoritative phase");
  }
  var half=profile.getAsJsonObject("prediction_input").getAsJsonObject("interpolation").getAsJsonArray("half_lives");
  float[] rise=sampler.prediction(new float[4],1,half.get(0).getAsFloat());
  float[] fall=sampler.prediction(new float[]{1,1,1,1},0,half.get(1).getAsFloat());
  for(int k=0;k<4;k++)if(Math.abs(rise[k]-.5f)>1e-6||Math.abs(fall[k]-.5f)>1e-6)
      throw new AssertionError("Collision filter lost its distinct source rise/fall history");
  var first=sampler.newParameters();var second=sampler.newParameters();
  first.begin(0,Map.of("4B2EED7B",new float[]{1,1,1,1}),Map.of(5,new float[]{0,0,8,0}),Map.of());
  second.begin(0,Map.of("4B2EED7B",new float[4]),Map.of(5,new float[]{0,0,-8,0}),Map.of());
  if(first.read("1:127")[0]!=1||second.read("1:127")[0]!=0)
      throw new AssertionError("Particle/body input history leaked between casts");
  double control=0,primary=0,position=0,angle=0;int cases=0,channels=0;
  for(var entry:oracle.getAsJsonArray("cases")){
   var c=entry.getAsJsonObject();var input=c.getAsJsonObject("source_inputs");var params=sampler.newParameters();
   for(int tick=0;tick<=input.get("steps").getAsInt();tick++){
    float v=input.get("collision_property").getAsFloat();params.begin(tick==0?0:1f/60,Map.of("4B2EED7B",new float[]{v,v,v,v}),Map.of(5,new float[]{0,0,input.get("vertical_velocity").getAsFloat(),0}),Map.of());
    for(String key:new String[]{"1:122","1:127","1:128","1:129"})params.read(key);
   }
   var phase=c.getAsJsonObject("phases");var actual=sampler.sample(phase.get("80A8AAE6").getAsFloat(),phase.get("80A8AAD7").getAsFloat(),phase.get("80A8AB01").getAsFloat(),params);
   for(int i=0;i<actual.controls().length;i++){
    var a=c.getAsJsonArray("controls").get(i).getAsJsonArray();var b=c.getAsJsonArray("primary").get(i).getAsJsonArray();double dot=0;
    for(int k=0;k<4;k++)dot+=actual.primary()[i][k]*b.get(k).getAsDouble();
    for(int k=0;k<8;k++){
     control=Math.max(control,Math.abs(actual.controls()[i][k]-a.get(k).getAsDouble()));
     double expected=b.get(k).getAsDouble();if(k<4&&dot<0)expected=-expected;
     primary=Math.max(primary,Math.abs(actual.primary()[i][k]-expected));
    }
   }
   var tracks=c.getAsJsonObject("tracks");if(!actual.values().keySet().equals(tracks.keySet()))throw new AssertionError("Missing source channels");
   for(var v:actual.values().entrySet())for(int k=0;k<3;k++){
    double error=Math.abs(v.getValue()[k]-tracks.getAsJsonArray(v.getKey()).get(k).getAsDouble());
    if(v.getKey().endsWith("rotation")||v.getKey().endsWith("bend")){error=Math.min(error,Math.abs(error-360));angle=Math.max(angle,error);}
    else position=Math.max(position,error);channels++;
   }
   cases++;
  }
  boolean passed=cases==6&&channels==486&&control<.0002&&primary<.0003&&position<.002&&angle<.03;
  var report=new JsonObject();report.addProperty("all_six_source_layer_comparisons_passed",passed);
  report.addProperty("original_cases",cases);report.addProperty("output_values",channels);
  report.addProperty("maximum_control_error",control);report.addProperty("maximum_primary_error",primary);
  report.addProperty("maximum_position_pixels_error",position);report.addProperty("maximum_angle_degrees_error",angle);
  report.addProperty("reader_version","245048");report.addProperty("current_245114_reader_verified",false);
  report.addProperty("source_stack_complete",true);report.addProperty("actual_lifecycle_admitted",false);
  report.addProperty("MC_launched",false);report.addProperty("visual_acceptance",false);
  Files.writeString(Path.of(args[2]),new GsonBuilder().setPrettyPrinting().create().toJson(report)+"\n");System.out.println(report);
  if(!passed)throw new AssertionError("Independent six-layer oracle comparison failed");
 }
}
