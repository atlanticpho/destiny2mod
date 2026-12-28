import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.google.gson.JsonParser;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

/** Compare Java selection to independently executed native selector cases. */
public class VerifySelectorCases {
    public static void main(String[] args) throws Exception {
        var cases=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();
        for(var value:cases) {
            var c=value.getAsJsonObject();
            var selector=new NativeActionSelector(new StringReader(c.get("selectors").toString()));
            var context=new HashMap<Integer,String>();
            c.getAsJsonObject("context").entrySet().forEach(e->context.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
            var actual=selector.choicesByHash(c.get("action").getAsString(),context);
            var expected=c.getAsJsonArray("choices");
            if(actual.size()!=expected.size()) throw new AssertionError("Candidate count: "+c.get("action"));
            for(int i=0;i<actual.size();i++) {
                var e=expected.get(i).getAsJsonObject();
                if(!actual.get(i).clip().equals(e.get("clip").getAsString()) || actual.get(i).weight()!=e.get("weight").getAsDouble())
                    throw new AssertionError("Candidate value: "+c.get("action"));
            }
        }
        System.out.println("JAVA_NATIVE_SELECTOR_PASS "+cases.size());
    }
}
