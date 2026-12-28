import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

public final class VerifyControlCompositor {
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static void main(String[] args) throws Exception {
        JsonObject d = JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        float[][] rest=GSON.fromJson(d.get("rest"),float[][].class);
        Map<String,NativeControlCompositor.Sample> samples=new HashMap<>();
        for(var entry:d.getAsJsonObject("samples").entrySet()) {
            JsonObject s=entry.getValue().getAsJsonObject();
            samples.put(entry.getKey(),new NativeControlCompositor.Sample(s.get("composition_mode").getAsInt(),
                s.get("accepted_controls").getAsInt(),GSON.fromJson(s.get("controls"),float[][].class),GSON.fromJson(s.get("masks"),int[][].class)));
        }
        JsonArray results=new JsonArray();float worst=0;int count=0;
        for(JsonElement row:d.getAsJsonArray("cases")) {
            JsonObject c=row.getAsJsonObject();List<NativeControlCompositor.Layer> layers=new ArrayList<>();
            for(JsonElement entry:c.getAsJsonArray("layers")) {
                JsonObject l=entry.getAsJsonObject();List<NativeControlCompositor.Source> sources=new ArrayList<>();
                for(JsonElement item:l.getAsJsonArray("sources")) {
                    JsonObject s=item.getAsJsonObject();sources.add(new NativeControlCompositor.Source(samples.get(s.get("sample").getAsString()),s.get("weight").getAsFloat()));
                }
                layers.add(new NativeControlCompositor.Layer(l.get("id").getAsInt(),l.get("weight").getAsFloat(),
                    l.has("special")&&l.get("special").getAsBoolean(),true,sources));
            }
            float[][] actual=NativeControlCompositor.compose(rest,layers), expected=GSON.fromJson(c.get("expected"),float[][].class);
            float error=0;int bone=0,component=0;
            for(int i=0;i<actual.length;i++)for(int k=0;k<8;k++) {
                float e=Math.abs(actual[i][k]-expected[i][k]);
                if(e>error){error=e;bone=i;component=k;}
            }
            JsonObject result=new JsonObject();result.addProperty("name",c.get("name").getAsString());result.addProperty("max_component_error",error);
            result.addProperty("control",bone);result.addProperty("component",component);result.addProperty("expected",expected[bone][component]);result.addProperty("actual",actual[bone][component]);
            results.add(result);worst=Math.max(worst,error);count++;
            if(error>2e-6)System.out.println(result);
        }
        JsonObject report=new JsonObject();report.addProperty("cases",count);report.addProperty("max_component_error",worst);
        report.addProperty("passed",worst<=2e-6);report.add("results",results);
        Files.writeString(Path.of(args[1]),GSON.toJson(report));
        System.out.println("Native control compositor: "+count+" cases, maximum="+worst);
        if(worst>2e-6)throw new AssertionError("Native parity exceeded tolerance");
    }
}
