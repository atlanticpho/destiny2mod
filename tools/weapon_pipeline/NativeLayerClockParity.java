import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Standalone original-clock parity and transactional-cache regression checks. */
public final class NativeLayerClockParity {
    static int checks;
    static void equal(float actual,float expected,String label) {
        if(Float.floatToRawIntBits(actual)!=Float.floatToRawIntBits(expected))
            throw new AssertionError(label+": "+actual+" != "+expected);
        checks++;
    }
    static void failure(Runnable operation) {
        try { operation.run(); } catch (IllegalArgumentException expected) { checks++;return; }
        throw new AssertionError("Invalid parameter lookup was accepted");
    }
    public static void main(String[] args) throws Exception {
        JsonObject fixtures=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        for(JsonElement item:fixtures.getAsJsonArray("cases")) {
            JsonObject row=item.getAsJsonObject();
            var spec=new NativeAnimationLayerClock.Spec(row.get("mode").getAsInt(),1.1f,"1:0",true);
            equal(NativeAnimationLayerClock.advance(spec,.37f,row.get("duration").getAsFloat(),
                row.get("dt").getAsFloat(),row.get("new").getAsBoolean(),
                row.get("input").isJsonNull()?null:row.get("input").getAsFloat()),
                row.get("expected").getAsFloat(),"original clock mode "+spec.mode());
        }
        var parameters=new NativeAnimationParameters(JsonParser.parseString("""
            {"parameters":{"1:0":{"key":"1:0","namespace":1,"status":"property_input","property_hash":"clock"}}}
            """).getAsJsonObject());
        var clock=new NativeAnimationLayerClock();
        var valid=new NativeAnimationLayerClock.Spec(2,1,"1:0",true);
        var bad=new NativeAnimationLayerClock.Spec(2,1,"unknown",true);
        parameters.begin(.1f,Map.of("clock",new float[]{.25f,.25f,.25f,.25f}),Map.of(),Map.of());
        clock.begin();
        failure(()->clock.sample("new",bad,2,.1f,parameters,null));
        equal(clock.sample("new",valid,2,.1f,parameters,null),.5f,"retry new after lookup failure");
        parameters.begin(.1f,Map.of("clock",new float[]{.75f,.75f,.75f,.75f}),Map.of(),Map.of());
        equal(clock.sample("new",valid,2,.1f,parameters,null),.5f,"only once per clock update");
        clock.begin();
        failure(()->clock.sample("new",bad,2,.1f,parameters,null));
        equal(clock.sample("new",valid,2,.1f,parameters,null),1.5f,"retry existing after lookup failure");
        clock.begin();
        failure(()->clock.sample("new",valid,0,.1f,parameters,null));
        equal(clock.sample("new",valid,2,.1f,parameters,null),1.5f,"retry invalid advancement");
        parameters.begin(.1f,Map.of(),Map.of(),Map.of());clock.begin();
        equal(clock.sample("new",valid,2,.1f,parameters,null),1.5f,"missing input retains time");
        clock.release("new");
        equal(clock.sample("new",valid,2,.1f,parameters,null),0,"released missing input initializes zero");
        var fixed=new NativeAnimationLayerClock.Spec(1,1.1f,null,true);
        clock.begin();equal(clock.sample("fixed",fixed,2,.1f,null,null),0,"fixed first sample");
        clock.begin();equal(clock.sample("fixed",fixed,2,.1f,null,null),.1f*1.1f,"fixed advancement");
        JsonObject result=new JsonObject();result.addProperty("checks",checks);
        result.addProperty("original_clock_cases",fixtures.getAsJsonArray("cases").size());
        result.addProperty("float32_bit_exact",true);result.addProperty("exception_cache_retry_verified",true);
        System.out.println(result);
    }
}
