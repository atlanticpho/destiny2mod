import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeWeaponLayerPlayer;
import com.google.gson.*;
import java.nio.file.*;
import org.joml.Quaternionf;

/** Native oracle composition fixtures + persistent original clock/filter. */
public final class NativeWeaponLayerCheck {
    static JsonObject read(String path)throws Exception{return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();}
    static Quaternionf q(JsonArray a){return new Quaternionf(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat()).normalize();}
    static void require(boolean condition,String text){if(!condition)throw new AssertionError(text);}
    public static void main(String[] args)throws Exception{
        var source=read(args[0]);var cases=read(args[1]).getAsJsonArray("cases");
        var player=new NativeWeaponLayerPlayer(source);String bone=source.getAsJsonArray("rotation_bones").get(0).getAsString();
        var baseline=q(cases.get(0).getAsJsonObject().getAsJsonArray("mapped_bone_rotation_xyzw"));double error=0;
        for(var row:cases){var sample=row.getAsJsonObject();var expected=new Quaternionf(baseline).invert().mul(q(sample.getAsJsonArray("mapped_bone_rotation_xyzw"))).normalize();
            var actual=player.sample(sample.get("phase").getAsFloat()).get(bone);double dot=Math.min(1,Math.abs(expected.dot(actual)));error=Math.max(error,Math.toDegrees(2*Math.acos(dot)));}
        require(error<.02,"Original compositor/FK axis mismatch "+error);
        player.advance(0,false);for(int i=0;i<10;i++)player.advance(.01f,true);
        require(Math.abs(player.phase()-.2)<.00002,"Source parameter speed clock");
        float prior=player.phase();player.advance(.01f,true);require(player.phase()>prior,"Shot-like input reset persistent clock");
        float beforeRelease=player.phase();player.advance(.45044684410095215f,false);
        require(Math.abs(player.speed()-.5)<.000002,"Original half life not consumed");
        require(player.phase()!=beforeRelease,"Release must coast rather than stop");
        float phaseAfterHalfLife=player.phase();
        for(int i=0;i<300;i++)player.advance(.02f,false);
        float stop=player.phase();player.advance(.1f,false);require(Math.abs(stop-player.phase())<1e-6,"Clock deadzone must retain angle");
        var replacement=new NativeWeaponLayerPlayer(source);replacement.advance(0,false);require(replacement.phase()==0&&replacement.speed()==0,"Instance reset");
        var ownedSource=source.deepCopy();var definition=new NativeWeaponLayerPlayer.Definition(ownedSource);ownedSource.entrySet().clear();
        var compiled=definition.newPlayer();var independent=definition.newPlayer();var original=new NativeWeaponLayerPlayer(source);
        for(int i=0;i<180;i++){
            boolean firing=i<60||i>=120;float dt=i==0?0:.01f;
            var actual=compiled.advance(dt,firing);var expected=original.advance(dt,firing);
            require(compiled.phase()==original.phase()&&compiled.speed()==original.speed(),"Compiled definition changed source clock/filter");
            for(var entry:expected.entrySet())require(Math.abs(actual.get(entry.getKey()).dot(entry.getValue()))>0.999999f,"Compiled definition changed source rotation");
        }
        require(independent.phase()==0&&independent.speed()==0,"Shared compiled source contaminated another player's mutable state");
        var result=new JsonObject();result.addProperty("source_composition_cases",cases.size());result.addProperty("maximum_rotation_degrees",error);result.addProperty("half_life_speed",.5);result.addProperty("phase_after_half_life",phaseAfterHalfLife);result.addProperty("persistent_clock",true);result.addProperty("release_coasts",true);result.addProperty("instance_reset",true);result.addProperty("PASS",true);
        Files.writeString(Path.of(args[2]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
