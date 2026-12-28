import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.google.gson.*;
import java.nio.file.*;

/** Compare the runtime solver to separately executed current original jobs. */
public final class CurrentBodyAuxiliaryCheck {
    private static double[][] values(JsonArray rows){double[][] out=new double[rows.size()][8];for(int i=0;i<out.length;i++)for(int k=0;k<8;k++)out[i][k]=rows.get(i).getAsJsonArray().get(k).getAsDouble();return out;}
    public static void main(String[] args)throws Exception {
        var golden=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var rig=golden.getAsJsonObject("source_rig");int cases=0,components=0;double maximum=0;
        for(String path:args) {
            var document=JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
            for(var value:document.getAsJsonArray("cases")) {
                var row=value.getAsJsonObject();var schema=rig.deepCopy();schema.add("default_auxiliary_rows",row.getAsJsonArray("prepared_auxiliary_rows"));
                var runtime=NativeCurrentBodyAuxiliary.fromJson(schema);
                int preserved=row.has("preserve_bone")?row.get("preserve_bone").getAsInt():29;
                var actual=runtime.evaluate(values(row.getAsJsonArray("primary")),preserved);
                var expected=values(row.getAsJsonArray("completed"));
                for(int bone=0;bone<72;bone++) {
                    double dot=0;for(int k=0;k<4;k++)dot+=actual[bone][k]*expected[bone][k];
                    for(int k=0;k<8;k++) {
                        double candidate=k<4&&dot<0? -actual[bone][k]:actual[bone][k];
                        double difference=Math.abs(candidate-expected[bone][k]);
                        if(!Double.isFinite(candidate)||difference>2e-5)
                            throw new AssertionError("Original aux mismatch case="+cases+" bone="+bone+" channel="+k+" error="+difference);
                        maximum=Math.max(maximum,difference);components++;
                    }
                }cases++;
            }
        }
        System.out.println("{\"cases\":"+cases+",\"original_SRT_components\":"+components+",\"maximum_component_error\":"+maximum+",\"MC_run\":false}");
    }
}
