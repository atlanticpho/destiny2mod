import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Installed source TFX slots must consume the very same normalized spin leaf. */
public final class NativeSpinMaterialCheck {
    static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        var profile=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();var gson=new Gson();
        var graph=gson.fromJson(profile.get("object_graph"),NativeObjectChannels.Graph.class);graph.validate();
        require(graph.spin_input!=null&&graph.spin_input.native_producer_recovered,"Original spin producer absent");
        var state=new NativeObjectChannels.State(graph);var records=new JsonArray();int changed=0;
        for(var element:profile.getAsJsonArray("layers")){
            var layer=element.getAsJsonObject();if(!layer.has("object_constants"))continue;
            for(String slot:List.of("6","10","12")){
                if(!layer.getAsJsonObject("object_constants").has(slot))continue;
                var ast=layer.getAsJsonObject("object_constants").get(slot);
                if(!ast.toString().contains("BF74EA1A"))continue;
                var expression=gson.fromJson(ast,NativeObjectChannels.Expression.class);
                var zero=expression.evaluate(state.step(150,1f,0,0,1,0,0,null,0));
                var full=expression.evaluate(state.step(150,1f,0,0,1,0,0,null,1));
                var mid=state.step(150,1f,0,0,1,0,0,null,.5f);
                require(mid.get("BF74EA1A")[0]==.5f,"Actual spin adapter was discarded");
                boolean different=false;for(int i=0;i<4;i++){require(Float.isFinite(zero[i])&&Float.isFinite(full[i]),"Nonfinite source dynamic result");different|=zero[i]!=full[i];}
                if(different)changed++;
                var row=new JsonObject();row.addProperty("material",layer.get("material").getAsString());row.addProperty("slot",slot);
                row.add("stopped",gson.toJsonTree(zero));row.add("fullspeed",gson.toJsonTree(full));row.addProperty("changed",different);records.add(row);
            }
        }
        require(records.size()==6&&changed==6,"Both original charts / all three original spin slots not dynamic");
        var result=new JsonObject();result.addProperty("passed",true);result.add("source_material_slots",records);
        result.addProperty("shared_input",true);result.addProperty("original_native_getter_recovered",true);result.addProperty("actual_client_visual_acceptance",false);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
