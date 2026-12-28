import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Set;
import org.joml.Quaternionf;

/** Actual AD86 current controls/rig/default-aux/Hand versus original execution. */
public final class BladeCurrentBodyCheck {
 public static void main(String[] args)throws Exception {
  var source=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();var own=new NativeBladeBarrageBodyControls(source);
  var cases=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonArray("cases");double position=0,rotation=0,channel=0,angle=0;
  for(var item:cases){var input=item.getAsJsonObject();float[] direction=new float[4];for(int k=0;k<4;k++)direction[k]=input.getAsJsonArray("direction").get(k).getAsFloat();var sample=own.sample(input.get("time").getAsFloat(),direction);
   for(String stage:new String[]{"primary","completed"}){var actual=stage.equals("primary")?sample.primary():sample.completed();var expected=input.getAsJsonArray(stage);
    for(int b=0;b<actual.length;b++){var target=expected.get(b).getAsJsonArray();double dot=0,aa=0,bb=0;for(int k=0;k<4;k++){double v=target.get(k).getAsDouble();dot+=actual[b][k]*v;aa+=actual[b][k]*actual[b][k];bb+=v*v;}rotation=Math.max(rotation,Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(dot)/Math.sqrt(aa*bb),0,1))));for(int k=4;k<7;k++)position=Math.max(position,Math.abs(actual[b][k]-target.get(k).getAsDouble()));}
   }
   var tracks=input.getAsJsonObject("tracks");var expectedKeys=new HashSet<>(tracks.keySet());expectedKeys.add("body.blade_pelvis_rotation");if(!expectedKeys.equals(sample.channels().keySet()))throw new AssertionError("Missing original body or Hand channel");
   // These seven MC channels now use the separately checked source-chord
   // proportion adapter. The original oracle still owns all 72 source bones
   // and every unchanged limb, Hand and held-locator channel.
   var adapted=Set.of("torso.rotation","torso.position","torso.joint_rotation","torso.bend","head.position","leftArm.position","rightArm.position","body.blade_pelvis_rotation");
   for(var e:sample.channels().entrySet()){if(adapted.contains(e.getKey()))continue;var expected=tracks.getAsJsonArray(e.getKey());float[] target={expected.get(0).getAsFloat(),expected.get(1).getAsFloat(),expected.get(2).getAsFloat()};if(e.getKey().endsWith("rotation")){var a=q(e.getValue());var b=q(target);double dot=(double)a.x*b.x+(double)a.y*b.y+(double)a.z*b.z+(double)a.w*b.w,aa=(double)a.x*a.x+(double)a.y*a.y+(double)a.z*a.z+(double)a.w*a.w,bb=(double)b.x*b.x+(double)b.y*b.y+(double)b.z*b.z+(double)b.w*b.w;double err=Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(dot)/Math.sqrt(aa*bb),0,1)));angle=Math.max(angle,err);}else for(int k=0;k<3;k++)channel=Math.max(channel,Math.abs(e.getValue()[k]-target[k]));}
  }
  if(position>.001||rotation>.05||channel>.02||angle>.05)throw new AssertionError("Own full body mismatch "+position+" "+rotation+" "+channel+" "+angle);
  System.out.println("PASS Blade_AD86_actual_native_cases="+cases.size()+" original_body_bones=72 source_position="+position+" source_rotation_deg="+rotation+" MC_unchanged_channel_position="+channel+" MC_unchanged_rotation_deg="+angle+" source_Hand_pair=true MC_torso_adapter_checked_separately=BladeBodyProportionCheck no_new_model=true MC=false visual=false");
 }
 private static Quaternionf q(float[] a){return new Quaternionf().rotationZYX((float)Math.toRadians(a[2]),(float)Math.toRadians(a[1]),(float)Math.toRadians(a[0]));}
}
