import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Standalone parity harness: compiled separately, never included in the MOD. */
public final class NativeParameterParity {
    static int checks;
    static double maxError;
    static float[] vec(JsonArray a) { float[] v=new float[a.size()];for(int i=0;i<v.length;i++)v[i]=a.get(i).getAsFloat();return v; }
    static void equal(float[] actual, JsonArray values, String name) {
        float[] expected=vec(values);if(actual.length!=expected.length)throw new AssertionError(name+" length");
        for(int i=0;i<actual.length;i++) {
            double error=Math.abs((double)actual[i]-expected[i]);maxError=Math.max(maxError,error);
            if(!Float.isFinite(actual[i])||error>3e-6*Math.max(1,Math.abs(expected[i])))
                throw new AssertionError(name+" lane "+i+": "+actual[i]+" != "+expected[i]);
        }
    }
    static Map<String,float[]> vectors(JsonObject data) {
        Map<String,float[]> result=new HashMap<>();if(data!=null)data.entrySet().forEach(e->result.put(e.getKey(),vec(e.getValue().getAsJsonArray())));return result;
    }
    public static void main(String[] args) throws Exception {
        JsonObject data=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        for(JsonElement element:data.getAsJsonArray("interpolation")) {
            JsonObject c=element.getAsJsonObject(),expected=c.getAsJsonObject("expected");
            var state=NativeParameterInterpolation.step(new NativeParameterInterpolation.Spec(c.getAsJsonObject("spec")),
                    vec(c.getAsJsonArray("before")),vec(c.getAsJsonArray("target")),c.get("dt").getAsFloat(),vec(c.getAsJsonArray("velocity")));
            equal(state.value(),expected.getAsJsonArray("value"),"interpolation value");
            equal(state.velocity(),expected.getAsJsonArray("velocity"),"interpolation velocity");
            if(state.active()!=expected.get("active").getAsBoolean())throw new AssertionError("Completion predicate");checks++;
        }
        for(JsonElement scenario:data.getAsJsonArray("runtime")) {
            JsonObject s=scenario.getAsJsonObject();var runtime=new NativeAnimationParameters(s.getAsJsonObject("program"));
            for(JsonElement element:s.getAsJsonArray("frames")) {
                JsonObject frame=element.getAsJsonObject();Map<Integer,float[]> engine=new HashMap<>();
                vectors(frame.getAsJsonObject("engine")).forEach((key,value)->engine.put(Integer.valueOf(key),value));
                Map<String,Map<String,float[]>> actions=new HashMap<>();
                if(frame.has("actions"))frame.getAsJsonObject("actions").entrySet().forEach(e->actions.put(e.getKey(),vectors(e.getValue().getAsJsonObject())));
                if(frame.has("release_actions"))for(JsonElement name:frame.getAsJsonArray("release_actions"))runtime.releaseAction(name.getAsString());
                runtime.begin(frame.get("dt").getAsFloat(),vectors(frame.getAsJsonObject("properties")),engine,actions);
                for(JsonElement reading:frame.getAsJsonArray("reads")) {
                    JsonObject r=reading.getAsJsonObject();String key=r.get("key").getAsString(),action=r.has("action")?r.get("action").getAsString():null;
                    if(r.has("unavailable")) {
                        try{runtime.read(key,action);throw new AssertionError("Missing input was accepted: "+key);}
                        catch(NativeAnimationParameters.UnavailableInput expected){}checks++;continue;
                    }
                    float[] value=runtime.read(key,action);equal(value,r.getAsJsonArray("value"),key);
                    equal(runtime.velocity(key,action),r.getAsJsonArray("velocity"),key+" velocity");
                    value[0]=9999;equal(runtime.read(key,action),r.getAsJsonArray("value"),key+" cached defensive copy");
                    if(runtime.evaluations(key,action)!=1)throw new AssertionError("Duplicate parameter update "+key);checks++;
                }
                if(frame.has("evaluations"))for(JsonElement reading:frame.getAsJsonArray("evaluations")) {
                    JsonObject r=reading.getAsJsonObject();String action=r.has("action")?r.get("action").getAsString():null;
                    if(runtime.evaluations(r.get("key").getAsString(),action)!=r.get("count").getAsInt())throw new AssertionError("Dependency evaluated twice");
                }
            }
        }
        JsonObject report=new JsonObject();report.addProperty("checks",checks);report.addProperty("maximum_absolute_error",maxError);
        report.addProperty("java_parity_passed",true);System.out.println(report);
    }
}
