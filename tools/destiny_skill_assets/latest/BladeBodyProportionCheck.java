import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Real AD86 native oracles remain the source authority. This separately checks
 * the explicit MC proportion mapping, its independent pelvis, and STOP fade. */
public final class BladeBodyProportionCheck {
 private static double positionError,rotationError,sourcePositionError,sourceRotationError,chordError;
 private static final float RAD=(float)(Math.PI/180);
 private static final Set<String> CHANGED=Set.of("torso.rotation","torso.position","torso.joint_rotation","torso.bend","head.position","leftArm.position","rightArm.position");
 public static void main(String[] args)throws Exception{
  var manifest=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
  var controls=new NativeBladeBarrageBodyControls(manifest);
  var rows=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonArray("cases");
  int fades=0;
  for(var item:rows){
   var row=item.getAsJsonObject();var d=row.getAsJsonArray("direction");float[] direction={d.get(0).getAsFloat(),d.get(1).getAsFloat(),d.get(2).getAsFloat(),d.get(3).getAsFloat()};
   var actual=controls.sample(row.get("time").getAsFloat(),direction);var values=actual.channels();
   for(String stage:new String[]{"primary","completed"}){
    var source=stage.equals("primary")?actual.primary():actual.completed();var expected=row.getAsJsonArray(stage);
    for(int b=0;b<source.length;b++){
     var e=expected.get(b).getAsJsonArray();double[] target=new double[8];for(int k=0;k<8;k++)target[k]=e.get(k).getAsDouble();
     sourceRotationError=Math.max(sourceRotationError,angle(source[b],target));
     for(int k=4;k<7;k++)sourcePositionError=Math.max(sourcePositionError,Math.abs(source[b][k]-target[k]));
    }
   }
   var prior=new HashMap<String,float[]>();row.getAsJsonObject("tracks").entrySet().forEach(e->{var a=e.getValue().getAsJsonArray();prior.put(e.getKey(),new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat()});});
   var expectedKeys=new HashSet<>(prior.keySet());expectedKeys.add("body.blade_pelvis_rotation");require(expectedKeys.equals(values.keySet()),"Source body/Hand channel set changed");
   for(var e:prior.entrySet())if(!CHANGED.contains(e.getKey())){
    if(e.getKey().endsWith("rotation"))same(rotation(e.getValue()),rotation(values.get(e.getKey())));else same(new Vector3f(e.getValue()),new Vector3f(values.get(e.getKey())));
   }
   var oldLower=rotation(prior.get("torso.rotation"));var lower=rotation(values.get("torso.rotation"));
   var oldChest=new Quaternionf(oldLower).mul(rotation(prior.get("torso.joint_rotation")));
   var chest=new Quaternionf(lower).mul(rotation(values.get("torso.joint_rotation")));same(chest,oldChest);
   var oldHip=oldLower.transform(new Vector3f(0,12,0)).add(new Vector3f(prior.get("torso.position")));
   var hip=lower.transform(new Vector3f(0,12,0)).add(new Vector3f(values.get("torso.position")));same(hip,oldHip);
   var p=row.getAsJsonArray("completed");var a=p.get(1).getAsJsonArray();var b=p.get(11).getAsJsonArray();
   var chord=new Vector3f(a.get(5).getAsFloat()-b.get(5).getAsFloat(),b.get(6).getAsFloat()-a.get(6).getAsFloat(),b.get(4).getAsFloat()-a.get(4).getAsFloat()).normalize();
   var axis=lower.transform(new Vector3f(0,1,0));chordError=Math.max(chordError,new Vector3f(chord).sub(axis).length());
   var shift=new Vector3f(hip).sub(lower.transform(new Vector3f(0,6,0))).sub(new Vector3f(oldHip).sub(oldLower.transform(new Vector3f(0,6,0))));
   for(String part:new String[]{"head","leftArm","rightArm"})same(new Vector3f(values.get(part+".position")).sub(new Vector3f(prior.get(part+".position"))),shift);
   for(String side:new String[]{"left","right"})same(hand(values,side).sub(hand(prior,side)),shift);
   var evidence=controls.evidence(actual,values);require(evidence.get("source_pelvis_bone").equals(1)&&evidence.get("source_chest_bone").equals(11),"Actual source torso identity changed");
   for(float weight:new float[]{0,.125f,.5f,.875f,1}){
    var faded=NativeBladeBarrageBodyPose.fade(values,weight);var r=rotation(faded.get("torso.rotation"));var pelvis=new Quaternionf().slerp(oldLower,weight);
    var expectedHip=new Vector3f(0,12,0).lerp(oldHip,weight);var actualHip=r.transform(new Vector3f(0,12,0)).add(new Vector3f(faded.get("torso.position")));same(actualHip,expectedHip);
    var waist=new Vector3f(expectedHip).sub(r.transform(new Vector3f(0,6,0)));var top=new Quaternionf(r).mul(rotation(faded.get("torso.joint_rotation")));
    for(String part:new String[]{"leftLeg","rightLeg"}){var pivot=pivot(part);var expected=pelvis.transform(new Vector3f(pivot).sub(0,12,0)).add(expectedHip);same(new Vector3f(faded.get(part+".position")).add(pivot),expected);}
    for(String part:new String[]{"head","leftArm","rightArm"}){var pivot=pivot(part);var expected=top.transform(new Vector3f(pivot).sub(0,6,0)).add(waist);same(new Vector3f(faded.get(part+".position")).add(pivot),expected);}
    if(weight==0)for(String part:new String[]{"torso","head","leftArm","rightArm","leftLeg","rightLeg"}){same(new Vector3f(faded.get(part+".position")),new Vector3f());same(rotation(faded.get(part+".rotation")),new Quaternionf());}
    if(weight==1)require(faded==values,"Unit lifetime must preserve exact completed pose");fades++;
   }
  }
  require(sourcePositionError<.001&&sourceRotationError<.05&&positionError<.002&&rotationError<.05&&chordError<.00002,"Native/MC adapter mismatch");
  System.out.println(new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("status","PASS","native_oracle_cases",rows.size(),"fade_cases",fades,"source_position_error",sourcePositionError,"source_rotation_error_degrees",sourceRotationError,"MC_endpoint_error_pixels",positionError,"MC_preserved_rotation_error_degrees",rotationError,"source_chord_axis_error",chordError,"live_client_verified",false,"visual_acceptance",false)));
 }
 private static Vector3f hand(Map<String,float[]> p,String side){var q=rotation(p.get(side+"Arm.rotation"));var elbow=new Quaternionf(q).mul(rotation(p.get(side+"Arm.joint_rotation")));return new Vector3f(p.get(side+"Arm.position")).add(pivot(side+"Arm")).add(q.transform(new Vector3f(0,4,0))).add(elbow.transform(new Vector3f(side.equals("left")?.5f:-.5f,5,0)));}
 private static Vector3f pivot(String part){return switch(part){case "leftArm"->new Vector3f(5,2,0);case "rightArm"->new Vector3f(-5,2,0);case "leftLeg"->new Vector3f(1.9f,12,0);case "rightLeg"->new Vector3f(-1.9f,12,0);default->new Vector3f();};}
 private static Quaternionf rotation(float[] a){return a==null?new Quaternionf():new Quaternionf().rotationZYX(a[2]*RAD,a[1]*RAD,a[0]*RAD);}
 private static void same(Vector3f a,Vector3f b){positionError=Math.max(positionError,new Vector3f(a).sub(b).length());}
 private static void same(Quaternionf a,Quaternionf b){rotationError=Math.max(rotationError,angle(new double[]{a.x,a.y,a.z,a.w},new double[]{b.x,b.y,b.z,b.w}));}
 private static double angle(double[] a,double[] b){double aa=0,bb=0,dot=0;for(int i=0;i<4;i++){aa+=a[i]*a[i];bb+=b[i]*b[i];dot+=a[i]*b[i];}return Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(dot)/Math.sqrt(aa*bb),0,1)));}
 private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message+": source position="+sourcePositionError+", source rotation="+sourceRotationError+", MC endpoint="+positionError+", MC rotation="+rotationError+", chord="+chordError);}
}
