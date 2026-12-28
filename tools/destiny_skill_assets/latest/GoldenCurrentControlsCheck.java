import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.*;
import java.nio.file.*;

/** Real current normal-look triangles, selected action clocks and source stack. */
public final class GoldenCurrentControlsCheck {
    public static void main(String[] args)throws Exception {
        var input=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var oracle=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();
        var controls=new NativeHunterGoldenBodyControls(input);
        int aimFrames=input.getAsJsonObject("curves").getAsJsonObject("80A8A724").get("source_frames").getAsInt();
        double max=0;int count=0;
        for(var element:oracle.getAsJsonArray("cases")){
            var row=element.getAsJsonObject();var d=row.getAsJsonArray("direction");
            float yaw=(float)Math.atan2(d.get(1).getAsDouble(),d.get(0).getAsDouble());
            float pitch=(float)Math.atan2(d.get(2).getAsDouble(),Math.hypot(d.get(0).getAsDouble(),d.get(1).getAsDouble()));
            boolean ads=row.get("ads").getAsBoolean();
            var sample=controls.sample(row.get("bank").getAsInt(),row.get("frame").getAsFloat()/1.5f,row.get("ads_phase").getAsFloat(),row.get("ads_weight").getAsFloat(),yaw,pitch);
            var actual=sample.controls();var expected=row.getAsJsonArray("controls");double error=0;
            for(int i=0;i<actual.length;i++){
                double dot=0;for(int j=0;j<4;j++)dot+=actual[i][j]*expected.get(i).getAsJsonArray().get(j).getAsDouble();
                for(int j=0;j<8;j++)error=Math.max(error,Math.abs(actual[i][j]*(j<4&&dot<0?-1:1)-expected.get(i).getAsJsonArray().get(j).getAsDouble()));
            }
            max=Math.max(max,error);count++;System.out.println("CASE "+count+" bank="+sample.bank()+" error="+error+" layers="+sample.layerIds());
        }
        System.out.println("{\"cases\":"+count+",\"max_component_error\":"+max+",\"passed\":"+(max<=2e-4)+"}");
        if(max>2e-4)throw new AssertionError("Golden current control source differs");
    }
}
