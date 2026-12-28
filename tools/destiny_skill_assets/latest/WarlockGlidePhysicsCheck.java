import com.atlanticpho.destiny2mod.ability.NativeWarlockGlidePhysics;
import com.google.gson.*;
import java.nio.file.*;
import net.minecraft.world.phys.Vec3;

/** Actual production Java against originalCD4510 finite kernel outputs. */
public final class WarlockGlidePhysicsCheck {
    private static Vec3 vec(JsonArray a){return new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
    private static float f(JsonObject o,String name){return o.get(name).getAsFloat();}
    public static void main(String[] args)throws Exception{
        JsonObject root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        int cases=0,catchCases=0;double worst=0;
        for(JsonElement element:root.getAsJsonArray("cases")){
            JsonObject row=element.getAsJsonObject();long inventory=row.get("inventory").getAsLong();
            var p=NativeWarlockGlidePhysics.parameters(inventory);
            Vec3 velocity=vec(row.getAsJsonArray("velocity"));
            boolean catches=row.get("first").getAsBoolean()&&NativeWarlockGlidePhysics.catchesFastFall(p,velocity.z);
            if(catches!=row.get("catch").getAsBoolean())throw new AssertionError("source entry comparison");
            var keys=row.getAsJsonArray("keys");
            var result=NativeWarlockGlidePhysics.step(p,null,velocity.x,velocity.y,velocity.z,row.get("heading").getAsDouble(),keys.get(0).getAsDouble(),keys.get(1).getAsDouble(),
                vec(row.getAsJsonArray("carry")),f(row,"dt"),f(row,"height"),f(row,"previous_scale"),f(row,"gravity"),f(row,"ascending_world_scale"),f(row,"falling_world_scale"),catches);
            Vec3 expected=vec(row.getAsJsonArray("expected"));double error=new Vec3(result.x(),result.y(),result.z()).subtract(expected).length();
            error=Math.max(error,Math.abs(result.gravityScale()-f(row,"expected_scale")));
            if(!Double.isFinite(error)||error>2.0e-5)throw new AssertionError("source kernel case "+cases+" error "+error+" actual "+result+" expected "+expected);
            worst=Math.max(worst,error);cases++;if(catches)catchCases++;
        }
        System.out.println("{\"actual_java_cases\":"+cases+",\"first_fast_fall_cases\":"+catchCases+",\"maximum_error\":"+worst+",\"all_passed\":true,\"MC_started\":false}");
    }
}
