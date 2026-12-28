import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.atlanticpho.destiny2mod.client.resource.serialize.Vector3fSerializer;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Validate the actual generated complete display, rather than a synthetic fragment. */
public final class VerifyReticlePack {
    public static void main(String[] args)throws Exception {
        var root=Path.of(args[0]);
        var report=JsonParser.parseString(Files.readString(root.resolve("reticle_pack_report.json"))).getAsJsonObject();
        var gson=new GsonBuilder().registerTypeAdapter(org.joml.Vector3f.class,new Vector3fSerializer()).registerTypeAdapter(ResourceLocation.class,
            (JsonDeserializer<ResourceLocation>)(e,t,c)->ResourceLocation.parse(e.getAsString())).create();
        int count=0;
        for(var entry:report.getAsJsonArray("displays")) {
            var path=root.resolve(entry.getAsJsonObject().get("file").getAsString());
            var display=gson.fromJson(Files.readString(path),GunDisplay.class);display.init();
            for(var layer:display.getCrosshairs().select(false,1).layers) {
                if(layer.sourceMesh==null || layer.nativeMaterial==null)throw new AssertionError("source layer missing");
                var texture=root.resolve("assets/"+layer.texture.getNamespace()+"/"+layer.texture.getPath());
                var image=ImageIO.read(texture.toFile());
                if(image.getWidth()!=layer.textureSize[0] || image.getHeight()!=layer.textureSize[1])
                    throw new AssertionError("shared texture dimensions");
                if(layer.nativeMaterial.evaluate(1)[0]!=1)throw new AssertionError("aim control");
                count++;
            }
        }
        if(count==0)throw new AssertionError("empty pack");
        System.out.println("Complete folder pack GunDisplay/texture/aim checks passed: "+count+" layers");
    }
}
