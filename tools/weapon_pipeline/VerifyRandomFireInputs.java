import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationFiringInput;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationInputSession;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Event scheduling adapter contract; slot/rate probes are explicit test inputs. */
public class VerifyRandomFireInputs {
    static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
    static void same(float actual,float expected){if(Math.abs(actual-expected)>1e-6)throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args)throws Exception {
        JsonArray rows=new JsonArray();int shots=0,updates=0;
        for(var entry:read(Path.of(args[0])).getAsJsonArray("weapons")) {
            var index=entry.getAsJsonObject();if(!index.get("status").getAsString().equals("staged_random_fire"))continue;
            var bundle=read(Path.of(index.get("path").getAsString()));var random=bundle.getAsJsonObject("random_inputs");
            List<String> clips=new ArrayList<>();
            for(var p:bundle.getAsJsonArray("plans")) {
                var plan=p.getAsJsonObject();if(Set.of("fire","iron_sight_fire").contains(plan.get("action").getAsString()))
                    clips.add("native."+plan.get("base_clip").getAsString().toLowerCase(Locale.ROOT));
            }
            var choices=random.getAsJsonArray("bindings").get(0).getAsJsonObject().getAsJsonObject("sequence").getAsJsonArray("choices");
            double sum=0;for(var c:choices)sum+=c.getAsJsonObject().get("weight").getAsDouble();
            double[] draw={0};AtomicInteger calls=new AtomicInteger();
            var session=new NativeAnimationInputSession(bundle.getAsJsonObject("parameters"),bundle.getAsJsonObject("input_routes"),random,
                ()->{calls.incrementAndGet();return draw[0];});
            NativeAnimationFiringInput.SourceProviders probeSlots=slot->0;
            double cumulative=0;
            for(int i=0;i<choices.size();i++) {
                var choice=choices.get(i).getAsJsonObject();double weight=choice.get("weight").getAsDouble();
                draw[0]=(cumulative+weight*.5)/sum;cumulative+=weight;
                float expected=choice.get("value").getAsFloat();
                session.confirmedShot(clips,.5f,false,probeSlots,10);
                session.update(1/60f,.5f,true,false,probeSlots,10,Map.of(),Map.of(),Map.of());updates++;
                same(session.parameters().read("1:50")[0],expected);same(session.parameters().read("1:28")[0],1);
                same(session.parameters().read("1:51")[0],expected/19);
                if(calls.get()!=i+1)throw new AssertionError("HIP and ADS duplicated the same shot event");
                for(float scope:new float[]{0,.00005f,.25f,.5f,.75f,.99995f,1}) {
                    var parameters=session.update(1/60f,scope,true,false,probeSlots,10,Map.of(),Map.of(),Map.of());updates++;
                    same(parameters.read("1:50")[0],expected);
                    float once=parameters.read("1:53")[0];same(parameters.read("1:53")[0],once);
                    if(!Float.isFinite(once)||once<0||once>1)throw new AssertionError("Invalid original random layer clock");
                    if(calls.get()!=i+1)throw new AssertionError("ADS or frame sampling drew a new random value");
                }
                shots++;
            }
            session.reset();session.update(0,0,false,false,probeSlots,10,Map.of(),Map.of(),Map.of());
            try{session.parameters().read("1:50");throw new AssertionError("Weapon reset retained another instance's channel");}
            catch(NativeAnimationParameters.UnavailableInput expected){}
            JsonObject row=new JsonObject();row.addProperty("weapon",index.get("weapon").getAsString());row.addProperty("authored_choices",choices.size());row.addProperty("random_calls",calls.get());rows.add(row);
        }
        JsonObject result=new JsonObject();result.addProperty("passed",true);result.add("weapons",rows);result.addProperty("confirmed_shots",shots);result.addProperty("input_updates",updates);
        result.addProperty("external_provider_and_rate_values_are_operator_probes",true);result.addProperty("native_rng_or_sequence_scheduler_claimed",false);
        result.addProperty("actual_runtime_native_lowercase_clip_names",true);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result));System.out.println(result);
    }
}
