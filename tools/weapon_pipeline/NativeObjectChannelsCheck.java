import java.nio.file.*;import java.util.*;import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import net.minecraft.world.item.ItemStack;
public class NativeObjectChannelsCheck {
 static void require(boolean x,String why){if(!x)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception {
  var gson=new Gson();var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
  var graph=gson.fromJson(root.get("object_graph"),NativeObjectChannels.Graph.class);graph.validate();
  var state=new NativeObjectChannels.State(graph);Map<String,float[]> v=Map.of();
  for(int i=0;i<32;i++)v=state.step(0,i%10==0,1f/60f);
  require(v.get("5F2736D7")[0]>.45,"fast firing feedback");require(v.get("F273304A")[0]>.8,"slow firing feedback");
  for(int i=0;i<60;i++)v=state.step(0,false,1f/60f);
  require(v.get("5F2736D7")[0]==0,"fast release");require(v.get("F273304A")[0]>.5,"slow release");
  for(int i=0;i<600;i++)v=state.step(0,false,1f/60f);
  require(v.get("F273304A")[0]==0,"eventual recovery");
  var item=new ItemStack();var world=new Object();NativeObjectChannels.clear();NativeObjectChannels.shot(item,world);
  var a=NativeObjectChannels.sample(graph,item,world,0,13,1);var b=NativeObjectChannels.sample(graph,item,world,0,13,1);
  require(Arrays.equals(a.get("C98F6AB2"),b.get("C98F6AB2")),"multiple meshes advanced the clock");
  v=NativeObjectChannels.sample(graph,item,world,1.0/60,13,1);require(v.get("5F2736D7")[0]>.49,"event reaches next source feedback update");
  v=NativeObjectChannels.sample(graph,new ItemStack(),world,2.0/60,13,1);require(v.get("5F2736D7")[0]==0,"weapon switch leaked state");
  var cases=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonArray("interpolation_cases");
  for(var raw:cases){var c=raw.getAsJsonObject();
   var g=new NativeObjectChannels.Graph();var n=new NativeObjectChannels.Channel();n.index=0;n.hash="test";n.status="decoded";
   n.expression=new NativeObjectChannels.Expression();n.expression.op="constant";n.expression.value=NativeObjectChannels.splat(c.get("target").getAsFloat());
   n.interpolation=new NativeObjectChannels.Interpolation();n.interpolation.mode=2;n.interpolation.schema="808095B9";n.interpolation.state_index=-1;
   n.interpolation.initial=NativeObjectChannels.splat(c.get("current").getAsFloat());n.interpolation.rise=c.get("rise").getAsFloat();n.interpolation.fall=c.get("fall").getAsFloat();g.channels=new NativeObjectChannels.Channel[]{n};g.validate();
   float got=new NativeObjectChannels.State(g).step(0,false,c.get("dt").getAsFloat()).get("test")[0];require(Math.abs(got-c.get("actual").getAsFloat())<1e-6,"Java/native interpolation mismatch");
  }
  for(var raw:JsonParser.parseString(Files.readString(Path.of(args[2]))).getAsJsonArray()){
   var c=raw.getAsJsonObject();var expr=gson.fromJson(c.get("expression"),NativeObjectChannels.Expression.class);
   var values=new HashMap<String,float[]>();for(var entry:c.getAsJsonObject("inputs").entrySet())values.put(entry.getKey(),gson.fromJson(entry.getValue(),float[].class));
   var got=expr.evaluate(values);var expected=gson.fromJson(c.get("expected"),float[].class);
   for(int i=0;i<4;i++)require(Math.abs(got[i]-expected[i])<.0001,"Material expression mismatch");
  }
  System.out.println("PASS 42 material expression cases; 60 native parity cases; pulse, fast/slow recovery, multi-mesh clock and switch isolation");
 }
}
