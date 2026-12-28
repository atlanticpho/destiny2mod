import java.nio.file.*;import java.util.*;import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.NativeVertexDeformation;
public class NativeVertexDeformationCheck {
 static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  var gson=new Gson();var cases=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();int count=0;
  for(var raw:cases){var row=raw.getAsJsonObject();var p=gson.fromJson(row.get("profile"),NativeVertexDeformation.class);
   p.validate(Set.of(),p.meshes.keySet());
   for(var entry:p.meshes.entrySet()){
    String bone=entry.getKey();var m=entry.getValue();float[] vertices=new float[m.positions.length*8];
    for(int i=0;i<m.positions.length;i++){System.arraycopy(m.positions[i],0,vertices,i*8,3);for(int k=3;k<8;k++)vertices[i*8+k]=k;}
    var original=vertices.clone();var neutral=p.apply(bone,vertices,Map.of());require(Arrays.equals(neutral,vertices),"neutral must not displace");
    for(var sample:row.getAsJsonArray("samples")){
     var s=sample.getAsJsonObject();float input=s.get("input").getAsFloat();
     var actual=p.apply(bone,vertices,Map.of("F061CA4E",new float[]{input,input,input,input}));
     var expected=gson.fromJson(s.getAsJsonObject("positions").get(bone),float[][].class);
     for(int i=0;i<expected.length;i++)for(int k=0;k<8;k++){
      float want=k<3?expected[i][k]:vertices[i*8+k];require(Math.abs(actual[i*8+k]-want)<.00001,"source/Java deformation mismatch");
     }
     require(Arrays.equals(vertices,original),"mutated shared mesh");count++;
    }
    var changed=vertices.clone();changed[0]+=.01f;
    try{p.apply(bone,changed,Map.of());throw new AssertionError("stale mesh accepted");}catch(IllegalArgumentException expected){}
   }
  }
  System.out.println("PASS "+count+" source/Java vertex cases; neutral, UV attributes, shared mesh isolation, stale mesh rejection");
 }
}
