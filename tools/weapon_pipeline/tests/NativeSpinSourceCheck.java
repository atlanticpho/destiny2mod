import com.atlanticpho.destiny2mod.combat.SourceSpinUpMath;
import com.google.gson.*;
import java.nio.file.*;

/** Compare the production Java helper with current native-machine executions. */
public final class NativeSpinSourceCheck {
    static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        var gson=new Gson();var document=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var profile=gson.fromJson(document.get("profile"),SourceSpinUpMath.Profile.class);profile.validate();int clock=0,rate=0;
        for(var element:document.getAsJsonArray("clock_cases")){
            var row=element.getAsJsonObject();float value=SourceSpinUpMath.advance(profile,row.get("initial").getAsFloat(),row.get("dt").getAsFloat(),row.get("active").getAsBoolean());
            require(Float.floatToRawIntBits(value)==row.get("bits").getAsInt(),"Native writer f32 mismatch "+row+" actual="+value);clock++;
        }
        for(var element:document.getAsJsonArray("rate_cases")){
            var row=element.getAsJsonObject();profile.base_rate_per_second=row.get("base").getAsFloat();profile.max_rate_per_second=row.get("maximum").getAsFloat();
            float value=SourceSpinUpMath.ratePerSecond(profile,row.get("fraction").getAsFloat());
            require(Float.floatToRawIntBits(value)==row.get("bits").getAsInt(),"Native RPM f32 mismatch "+row+" actual="+value);rate++;
        }
        require(clock==108&&rate==771,"Incomplete native fixtures");
        var result=new JsonObject();result.addProperty("passed",true);result.addProperty("native_clock_cases",clock);result.addProperty("native_rate_cases",rate);
        result.addProperty("float_bits_exact",true);result.addProperty("native_max_rate_modifier_recovered",false);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
