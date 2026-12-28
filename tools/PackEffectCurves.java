import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Compile immutable samples once. Preserve numeric spelling, object order and source layer order. */
public final class PackEffectCurves {
    private final Map<String,Integer> tracks=new LinkedHashMap<>(), uniforms=new LinkedHashMap<>();
    private static void index(JsonArray row,Map<String,Integer> pool){
        for(int i=0;i<row.size();i++){
            var v=row.get(i);
            if(v.isJsonNull())continue;
            var text=v.getAsJsonObject().toString();
            int id=pool.computeIfAbsent(text,k->pool.size());
            row.set(i,new JsonPrimitive(id));
        }
    }
    private void compile(Path source,Path output,boolean smoke)throws IOException{
        JsonObject profile;
        try(var in=Files.newBufferedReader(source)){profile=JsonParser.parseReader(in).getAsJsonObject();}
        var layers=profile.get(smoke?"smoke":"layers");
        if(layers!=null&&!layers.isJsonNull())for(var item:layers.getAsJsonArray()){
            var layer=item.getAsJsonObject();
            for(var field:List.of("aim_steps","prism_uniforms","trace_noise_uniforms")){
                var v=layer.get(field);
                if(v==null||v.isJsonNull())continue;
                if(field.equals("trace_noise_uniforms"))index(v.getAsJsonArray(),uniforms);
                else for(var row:v.getAsJsonArray())if(!row.isJsonNull())
                    index(row.getAsJsonArray(),field.equals("aim_steps")?tracks:uniforms);
            }
        }
        Files.writeString(output,profile.toString());
    }
    private static void write(Writer out,Map<String,Integer> pool)throws IOException{
        out.write('[');
        boolean first=true;
        for(String item:pool.keySet()){
            if(!first)out.write(',');
            out.write(item);first=false;
        }
        out.write(']');
    }
    public static void main(String[] args)throws IOException{
        var src=Path.of(args[0]);
        var root=Path.of(args[1]);
        var dest=Files.createDirectories(root.resolve("assets/destiny2_gunpack/native"));
        var tables=Files.createDirectories(root.resolve("assets/destiny2mod/effect_curves"));
        for(boolean smoke:new boolean[]{false,true}){
            var group=new PackEffectCurves();
            int count=0;
            try(var entries=Files.list(src)){
                for(Path p:entries.sorted().toList()){
                    String name=p.getFileName().toString();
                    if(smoke?name.endsWith("_world_effects.json"):name.endsWith("_muzzle_flash.json")||name.endsWith("_muzzle_links.json")){
                        group.compile(p,dest.resolve(name),smoke);count++;
                    }
                }
            }
            String kind=smoke?"world":"muzzle";
            try(var writer=Files.newBufferedWriter(tables.resolve(kind+".d2c"))){
                writer.write("{\"tracks\":");write(writer,group.tracks);
                writer.write(",\"uniforms\":");write(writer,group.uniforms);writer.write('}');
            }
            System.out.println(kind+" profiles="+count+" tracks="+group.tracks.size()+" uniforms="+group.uniforms.size());
        }
    }
}
