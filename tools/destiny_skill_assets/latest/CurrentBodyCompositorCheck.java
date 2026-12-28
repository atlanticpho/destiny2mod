import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Actual current 51AD70 stacks, including sparse absolute mode2. */
public final class CurrentBodyCompositorCheck {
    public static void main(String[] args)throws Exception {
        var input=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var root=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
        var rig=NativeCurrentBodyRig.fromJson(input.getAsJsonObject("rig"));
        var curves=new HashMap<String,NativeControlClip>();var accepted=new HashMap<String,Integer>();
        for(var entry:input.getAsJsonObject("curves").entrySet()){
            var value=entry.getValue().getAsJsonObject();curves.put(entry.getKey(),new NativeControlClip(value));
            accepted.put(entry.getKey(),value.get("accepted_controls").getAsInt());
        }
        double max=0;int count=0;
        for(var element:root.getAsJsonArray("cases")){
            var row=element.getAsJsonObject();var layers=new ArrayList<NativeControlCompositor.Layer>();
            for(var le:row.getAsJsonArray("layers")){
                var layer=le.getAsJsonObject();var samples=new ArrayList<NativeControlCompositor.Source>();
                for(var se:layer.getAsJsonArray("sources")){
                    var source=se.getAsJsonObject();String tag=source.get("tag").getAsString();var curve=curves.get(tag);
                    float frames=curve.duration()*30;
                    float phase=frames==0?0:source.get("frame").getAsFloat()/frames;
                    samples.add(new NativeControlCompositor.Source(curve.sample(phase,accepted.get(tag)),source.get("weight").getAsFloat()));
                }
                layers.add(new NativeControlCompositor.Layer(layer.get("id").getAsInt(),layer.get("weight").getAsFloat(),samples));
            }
            var actual=NativeControlCompositor.composeCurrent(rig.rest(),layers);var expected=row.getAsJsonArray("expected");double error=0;int worstBone=0,worstComponent=0;
            for(int i=0;i<actual.length;i++){
                double dot=0;for(int j=0;j<4;j++)dot+=actual[i][j]*expected.get(i).getAsJsonArray().get(j).getAsDouble();
                for(int j=0;j<8;j++){double difference=Math.abs(actual[i][j]*(j<4&&dot<0?-1:1)-expected.get(i).getAsJsonArray().get(j).getAsDouble());if(difference>error){error=difference;worstBone=i;worstComponent=j;}}
            }
            max=Math.max(max,error);count++;
            System.out.println("CASE "+count+" mode2="+row.get("mode2_weight")+" error="+error+" worst="+worstBone+":"+worstComponent);
        }
        System.out.println("{\"cases\":"+count+",\"max_component_error\":"+max+",\"passed\":"+(max<=2e-4)+"}");
        if(max>2e-4)throw new AssertionError("Current source control composition differs");
    }
}
