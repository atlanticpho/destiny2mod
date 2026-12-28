import com.atlanticpho.destiny2mod.client.shader.NativeDyeSynth;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeDecals;
import java.nio.file.*;
import javax.imageio.ImageIO;
public class NativeDyeProbe {
 public static void main(String[] args)throws Exception{
  Gson gson=new Gson();
  if(args[0].equals("shade")||args[0].equals("material")){
   JsonArray rows=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonArray(),out=new JsonArray();
   for(JsonElement e:rows){JsonObject r=e.getAsJsonObject();
    double[] metal=NativeDyeSynth.baseMetallicScaleBias(r);
    if(args[0].equals("material"))out.add(NativeDyeSynth.materialPixel(v(r,"gs"),r.getAsJsonObject("fields"),r.get("prefix").getAsString(),r.has("base_index")?r.get("base_index").getAsDouble():0,metal));
    else out.add(gson.toJsonTree(NativeDyeSynth.shade(v(r,"albedo"),v(r,"gs"),v(r,"normal"),v(r,"detail"),v(r,"detail_normal"),r.getAsJsonObject("fields"),r.get("prefix").getAsString(),v(r,"decode"),r.getAsJsonObject("emission"),metal)));
   }Files.writeString(Path.of(args[2]),gson.toJson(out));
  }else{
   Path mf=Path.of(args[1]),pf=Path.of(args[2]),resources=Path.of(args[3]),dest=Path.of(args[4]);Files.createDirectories(dest);
   NativeDyeSynth.ImageLoader weapon=ref->{String[] p=ref.split(":",2);return ImageIO.read(resources.resolve("assets").resolve(p[0]).resolve(p[1]).toFile());};
   NativeDyeSynth.ImageLoader preset=ref->ref.contains(":")?weapon.load(ref):ImageIO.read(pf.getParent().resolve(ref).toFile());
   var manifest=JsonParser.parseString(Files.readString(mf)).getAsJsonObject();
   var decals=NativeDyeDecals.prepare(manifest,path->Files.newInputStream(resources.resolve("assets").resolve(path.replace(':','/'))));
   var result=NativeDyeSynth.synthesize(manifest,JsonParser.parseString(Files.readString(pf)).getAsJsonObject(),weapon,preset,decals);
   ImageIO.write(result.color(),"png",dest.resolve("color.png").toFile());ImageIO.write(result.normal(),"png",dest.resolve("normal.png").toFile());
   ImageIO.write(result.specular(),"png",dest.resolve("specular.png").toFile());ImageIO.write(result.emission(),"png",dest.resolve("emission.png").toFile());
   ImageIO.write(result.material(),"png",dest.resolve("native_material.png").toFile());
   ImageIO.write(result.rawColor(),"png",dest.resolve("raw_color.png").toFile());
  }
 }
 static double[] v(JsonObject row,String key){JsonArray a=row.getAsJsonArray(key);double[] r=new double[a.size()];for(int i=0;i<r.length;i++)r[i]=a.get(i).getAsDouble();return r;}
}
