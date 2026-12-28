import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceActionLibrary;
import com.google.gson.*;
import java.io.StringReader;
import java.nio.file.*;
import java.util.*;

/** Cross-check actual Java selection against every exported Python branch. */
public final class VerifySourceActionLibrary {
    static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        int count=0,selectable=0;
        for(int file=0;file<args.length;file+=2) {
            var data=JsonParser.parseString(Files.readString(Path.of(args[file]))).getAsJsonObject();
            var library=new NativeSourceActionLibrary(new StringReader(data.toString()));
            var cases=JsonParser.parseString(Files.readString(Path.of(args[file+1]))).getAsJsonArray();
            for(var entry:cases) {
                var row=entry.getAsJsonObject();Map<Integer,String> context=new HashMap<>();
                row.getAsJsonObject("context").entrySet().forEach(e->context.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
                if(row.get("status").getAsString().equals("unresolved_condition")) {
                    try{library.resolveByHash(row.get("action_hash").getAsString(),context);throw new AssertionError("Unresolved branch accepted");}
                    catch(IllegalArgumentException expected){}
                    count++;continue;
                }
                var result=library.resolveByHash(row.get("action_hash").getAsString(),context);
                var choices=row.getAsJsonArray("choices");
                check(result.choices().size()==choices.size(),"Candidate count changed");
                for(int i=0;i<choices.size();i++) {
                    var expected=choices.get(i).getAsJsonObject();var actual=result.choices().get(i);
                    check(actual.clip().equals(expected.get("clip").getAsString()),"Wrong source clip");
                    check(actual.weight()==expected.get("weight").getAsDouble(),"Source weight changed");
                }
                List<String> missing=new ArrayList<>();row.getAsJsonArray("missing_clips").forEach(e->missing.add(e.getAsString()));
                check(missing.equals(result.missingClips()),"Missing group poses changed");
                boolean ready=row.get("status").getAsString().equals("selectable");
                check(ready==result.playable(),"Incomplete candidate group made playable");
                if(ready){result.requirePlayable();selectable++;}
                else try{result.requirePlayable();throw new AssertionError("Unavailable group accepted");}catch(IllegalStateException expected){}
                count++;
            }
            if(!data.getAsJsonObject("source_context").entrySet().isEmpty()) {
                int dim=Integer.parseInt(data.getAsJsonObject("source_context").keySet().iterator().next());
                try{library.resolve("fire",Map.of(dim,"FFFFFFFF"));throw new AssertionError("Wrong weapon type accepted");}
                catch(IllegalArgumentException expected){check(expected.getMessage().contains("source-owned"),expected.getMessage());}
            }
        }
        // The authored entry is a fallback even without a registered ancestry.
        String action="{\"action_hash\":\""+NativeActionSelector.hash("idle")+"\",\"type\":2,\"links\":[[12,0]],"
                +"\"conditions\":[{\"name_hash\":\"811C9DC5\",\"less\":-1,\"greater\":-1,\"result\":-1}],"
                +"\"choices\":[[{\"clip\":\"ABCDEF01\",\"weight\":1}]]}";
        var selector=new NativeActionSelector(new StringReader("{\"token_registry\":{},\"actions\":["+action+"]}"));
        check(selector.choices("idle",Map.of(12,"DEADBEEF")).size()==1,"Source entry fallback rejected");
        check(selector.choices("idle",Map.of(12,"811C9DC5")).size()==1,"Explicit source token rejected");
        try{selector.choices("idle",Map.of());throw new AssertionError("Invented runtime dimension");}
        catch(IllegalArgumentException expected){}
        System.out.println("Source action libraries: "+count+" branches agree; "+selectable+" have complete candidate poses; missing/default checks passed");
    }
}
