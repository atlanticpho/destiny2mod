import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceProfile;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.google.gson.JsonParser;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

/** Validate the actual Java consumer without pretending to launch a client. */
public final class VerifySourceProfile {
    public static void main(String[] args) throws Exception {
        for (String directory : args) {
            Path root=Path.of(directory);
            var item=JsonParser.parseString(Files.readString(root.resolve("api_inventory.json"))).getAsJsonObject();
            String slug="weapon_"+item.get("hash").getAsString();
            Path output=root.resolve("converted/first_person");
            String raw=Files.readString(output.resolve("native/"+slug+"_runtime.json"));
            new NativeSourceProfile(new StringReader(raw));
            var data=JsonParser.parseString(raw).getAsJsonObject();
            var clips=JsonParser.parseString(Files.readString(output.resolve("animations/"+slug+".animation.json")))
                .getAsJsonObject().getAsJsonObject("animations");
            for(var clip:data.getAsJsonArray("required_clips"))
                if(!clips.has(clip.getAsString()))throw new AssertionError("Missing "+clip);
            var selector=new NativeActionSelector(new StringReader(data.get("selectors").toString()));
            int checked=0;
            for(var row:data.getAsJsonObject("action_evidence").entrySet()) {
                var proof=row.getValue().getAsJsonObject();var inputs=new HashMap<Integer,String>();
                proof.getAsJsonObject("context").entrySet().forEach(e->inputs.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
                var actual=selector.choices(proof.get("action").getAsString(),inputs);
                var expected=proof.getAsJsonArray("candidates");
                if(actual.size()!=expected.size())throw new AssertionError("Candidate count "+row.getKey());
                for(int i=0;i<actual.size();i++) {
                    var entry=expected.get(i).getAsJsonObject();
                    if(!actual.get(i).clip().equals(entry.get("clip").getAsString())
                        || actual.get(i).weight()!=entry.get("weight").getAsDouble())
                        throw new AssertionError("Branch/weight mismatch "+row.getKey());
                }
                checked++;
            }
            System.out.println("PASS "+slug+": Java profile, "+checked+" original action branches and weights, required clips; no client playback claim");
        }
    }
}
