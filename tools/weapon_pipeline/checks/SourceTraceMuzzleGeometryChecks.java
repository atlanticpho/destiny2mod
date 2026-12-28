import com.atlanticpho.destiny2mod.client.render.NativeTraceMuzzleGeometry;
import com.google.gson.*;
import net.minecraft.world.phys.Vec3;
import java.nio.file.*;

public final class SourceTraceMuzzleGeometryChecks {
    private static Vec3 vector(JsonArray row){return new Vec3(row.get(0).getAsDouble(),row.get(1).getAsDouble(),row.get(2).getAsDouble());}
    public static void main(String[] args)throws Exception{
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();int vertices=0;double maximum=0;
        for(var entry:root.getAsJsonArray("cases")){
            var c=entry.getAsJsonObject();var a=c.getAsJsonArray("sample");float[] sample=new float[a.size()];for(int i=0;i<a.size();i++)sample[i]=a.get(i).getAsFloat();
            var actual=NativeTraceMuzzleGeometry.vertices(c.get("mode").getAsInt(),sample,vector(c.getAsJsonArray("origin")),vector(c.getAsJsonArray("axis")),vector(c.getAsJsonArray("camera")));
            if(actual.length!=4)throw new AssertionError("Missing source vertices "+c);
            for(int i=0;i<4;i++){double error=actual[i].distanceTo(vector(c.getAsJsonArray("expected").get(i).getAsJsonArray()));maximum=Math.max(maximum,error);vertices++;if(error>2e-6)throw new AssertionError("Original VS geometry differs at node "+c.get("node")+" vertex "+i+" error "+error);}
        }
        var result=new JsonObject();result.addProperty("status","passed");result.addProperty("original_vs_fixtures",root.getAsJsonArray("cases").size());result.addProperty("vertices",vertices);result.addProperty("max_world_metre_error",maximum);result.addProperty("degenerate_axis_rejected",NativeTraceMuzzleGeometry.vertices(2,new float[20],Vec3.ZERO,new Vec3(1,0,0),new Vec3(1,0,0)).length==0);Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
