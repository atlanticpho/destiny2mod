import com.atlanticpho.destiny2mod.combat.MountaintopRules;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.util.CaseInsensitiveEnumTypeAdapterFactory;
import com.atlanticpho.destiny2mod.resource.serialize.PairSerializer;
import org.apache.commons.lang3.tuple.Pair;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.*;

/** Actual data/model deserialization and damage policy checks; no claim of a world simulation. */
public final class VerifyMountaintopIntegration {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void near(double value,double expected){check(Math.abs(value-expected)<1e-5,value+" != "+expected);}
    public static void main(String[] args) throws Exception {
        var root=Path.of(args[0]);
        var gson=new GsonBuilder()
            .registerTypeAdapterFactory(new CaseInsensitiveEnumTypeAdapterFactory())
            .registerTypeAdapter(Pair.class,new PairSerializer())
            .registerTypeAdapter(ResourceLocation.class,
            (JsonDeserializer<ResourceLocation>)(json,type,context)->ResourceLocation.parse(json.getAsString())).create();
        var data=gson.fromJson(Files.readString(root.resolve("data/guns/mountaintop_data.json")),GunData.class);
        check(data.getAmmoAmount()==1 && data.getBulletData().getExplosionData().isExplode(),"single-shot explosive data");
        check(data.getBulletData().getGravity()==0 && data.getBulletData().getSpeed()/20<3.9,"straight synchronized velocity");
        check(!data.getBulletData().getExplosionData().isDestroyBlock(),"no terrain damage");
        float direct=data.getBulletData().getDamageAmount(),blast=data.getBulletData().getExplosionData().getDamage();
        double radius=data.getBulletData().getExplosionData().getRadius();
        near(MountaintopRules.damage(direct,blast,true,false,false,0,radius),24);
        near(MountaintopRules.damage(direct,blast,false,false,false,radius/2,radius),8);
        near(MountaintopRules.damage(direct,blast,true,true,true,0,radius),1.6);
        near(MountaintopRules.damage(direct,blast,true,false,true,0,radius),20.8);
        near(MountaintopRules.damage(direct,blast,false,false,false,radius,radius),0);
        near(MountaintopRules.falloff(Double.NaN,radius),0);
        var pojo=gson.fromJson(Files.readString(root.resolve("models/bedrock/mountaintop_grenade.json")),BedrockModelPOJO.class);
        new BedrockModel(pojo,BedrockVersion.NEW);
        var runtime=JsonParser.parseString(Files.readString(root.resolve("native/mountaintop_audio_runtime.json"))).getAsJsonObject();
        var definitions=JsonParser.parseString(Files.readString(root.resolve("sounds.json"))).getAsJsonObject();
        check(runtime.getAsJsonArray("remote_reload").size()==5,"five native reload events");
        check(runtime.getAsJsonArray("remote_shot").size()==2,"two simultaneous remote body layers");
        for(String environment:new String[]{"inside","outside"}) {
            var e=runtime.getAsJsonObject("environment").getAsJsonObject(environment);
            check(e.getAsJsonArray("local").size()==2 && e.getAsJsonArray("remote").size()==1,"environment layers");
            for(String perspective:new String[]{"local","remote"})for(var sound:e.getAsJsonArray(perspective))
                check(definitions.has(ResourceLocation.parse(sound.getAsString()).getPath()),"missing tail sound");
        }
        System.out.println("PASS actual gun data + projectile mesh loader; direct/splash/self/PvP/falloff; audio layer references");
    }
}
