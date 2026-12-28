import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.google.gson.*;
import java.nio.file.*;

/** Finite original DC9D80 fixtures; no Minecraft, renderer or authored pose. */
public final class CurrentBodyRigCheck {
    public static void main(String[] args)throws Exception {
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var rig=NativeCurrentBodyRig.fromJson(root.getAsJsonObject("rig"));
        double max=0;int count=0;
        for(var element:root.getAsJsonArray("cases")){
            var row=element.getAsJsonObject();var values=row.getAsJsonArray("controls");float[][] controls=new float[values.size()][8];
            for(int i=0;i<controls.length;i++)for(int j=0;j<8;j++)controls[i][j]=values.get(i).getAsJsonArray().get(j).getAsFloat();
            float[] direction=new float[4];for(int i=0;i<4;i++)direction[i]=row.getAsJsonArray("direction").get(i).getAsFloat();
            var actual=rig.evaluate(controls,direction,direction);var expected=row.getAsJsonArray("expected");
            for(int i=0;i<actual.length;i++){
                double dot=0;for(int j=0;j<4;j++)dot+=actual[i][j]*expected.get(i).getAsJsonArray().get(j).getAsDouble();
                for(int j=0;j<8;j++){
                    double value=actual[i][j]*(j<4&&dot<0?-1:1);
                    max=Math.max(max,Math.abs(value-expected.get(i).getAsJsonArray().get(j).getAsDouble()));
                }
            }
            count++;
        }
        System.out.println("{\"cases\":"+count+",\"bones\":72,\"max_component_error\":"+max+",\"passed\":"+(max<=1e-5)+"}");
        if(max>1e-5)throw new AssertionError("Current body rig differs from original");
    }
}
