import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Convert authored numeric data to the exact CPU layout used by the client.
 * No quantization. The JSON loaders remain available for pack overrides. */
public final class PackClientArrays {
    private static void header(DataOutputStream out, JsonObject fields) throws IOException {
        byte[] bytes=fields.toString().getBytes(StandardCharsets.UTF_8);
        out.writeInt(bytes.length);
        out.write(bytes);
    }

    private static void floats(DataOutputStream out,JsonArray data) throws IOException {
        out.writeInt(data.size());
        for(var value:data)out.writeFloat(value.getAsFloat());
    }

    private static void armor(DataOutputStream out,JsonObject root) throws IOException {
        out.writeInt(0x41524d01);
        var batches=root.remove("batches").getAsJsonArray();
        root.keySet().retainAll(Set.of("schema","texture","emissive_texture","cloth","fp_bind"));
        header(out,root);
        out.writeInt(batches.size());
        for(var element:batches){
            var batch=element.getAsJsonObject();
            out.writeUTF(batch.get("bone").getAsString());
            out.writeUTF(batch.get("segment").getAsString());
            out.writeUTF(batch.has("cloth")?batch.get("cloth").getAsString():"");
            floats(out,batch.getAsJsonArray("vertices"));
            if(batch.has("weights"))floats(out,batch.getAsJsonArray("weights"));
            else out.writeInt(-1);
            if(batch.has("cell")){
                var cells=batch.getAsJsonArray("cell");
                out.writeInt(cells.size());
                for(var value:cells)out.writeInt(value.getAsInt());
            }else out.writeInt(-1);
        }
    }

    private static void pose(DataOutputStream out,JsonObject root) throws IOException {
        out.writeInt(0x504f5301);
        var tracks=root.remove("tracks").getAsJsonObject();
        header(out,root);
        out.writeInt(tracks.size());
        for(var track:tracks.entrySet()){
            out.writeUTF(track.getKey());
            var frames=track.getValue().getAsJsonArray();
            out.writeInt(frames.size());
            for(var frame:frames){
                if(frame.getAsJsonArray().size()!=4)throw new IOException("Pose frame width");
                for(var value:frame.getAsJsonArray())out.writeFloat(value.getAsFloat());
            }
        }
    }

    private static void ornament(DataOutputStream out,JsonObject root) throws IOException {
        out.writeInt(0x4f524e01);
        var parts=root.getAsJsonArray("parts");
        out.writeInt(parts.size());
        for(var part:parts){
            var p=part.getAsJsonObject();
            JsonArray[] lanes={p.getAsJsonArray("positions"),p.getAsJsonArray("normals"),p.getAsJsonArray("tangents"),
                    p.getAsJsonArray("uv"),p.getAsJsonArray("uv1"),p.getAsJsonArray("colour_slots")};
            int count=lanes[0].size();
            for(var lane:lanes)if(lane.size()!=count)throw new IOException("Inconsistent ornament lanes");
            var triangles=p.getAsJsonArray("triangles");
            out.writeInt(count);
            out.writeInt(triangles.size()*3);
            for(int i=0;i<count;i++){
                for(int lane=0;lane<lanes.length;lane++){
                    var row=lanes[lane].get(i).getAsJsonArray();
                    float x=(float)row.get(0).getAsDouble(),y=(float)row.get(1).getAsDouble();
                    out.writeFloat(lane<3?-x:x);
                    if(lane<3)out.writeFloat((float)row.get(2).getAsDouble());
                    out.writeFloat(y);
                    if(lane==2)out.writeFloat((float)row.get(3).getAsDouble());
                }
            }
            for(var face:triangles){
                if(face.getAsJsonArray().size()!=3)throw new IOException("Invalid triangle");
                for(var index:face.getAsJsonArray())out.writeInt(index.getAsInt());
            }
        }
    }

    public static void main(String[] args)throws IOException {
        Path base=Path.of(args[0]),dest=Path.of(args[1]);
        Set<Path> generated=new HashSet<>();
        for(String path:Files.readAllLines(Path.of(args[2]))){
            Path file=base.resolve(path);
            Path target=dest.resolve(path.substring(0,path.length()-5)+".d2b");
            Files.createDirectories(target.getParent());
            generated.add(target);
            try(var in=Files.newBufferedReader(file);
                var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(target),65536))){
                var root=JsonParser.parseReader(in).getAsJsonObject();
                if(path.startsWith("armor_models/"))armor(out,root);
                else if(path.startsWith("guardian_animations/"))pose(out,root);
                else ornament(out,root);
            }catch(Exception failure){throw new IOException("Packing "+file,failure);}
        }
        if(Files.isDirectory(dest))try(var files=Files.walk(dest)){
            for(Path old:files.filter(p->p.toString().endsWith(".d2b")).toList())
                if(!generated.contains(old))Files.delete(old);
        }
        System.out.println("Compiled "+generated.size()+" client resources");
    }
}
