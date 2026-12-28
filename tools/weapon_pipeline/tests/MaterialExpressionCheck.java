import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime.Expression;
import com.google.gson.Gson;
import java.nio.file.*;

/** Compare installed source time programs against Python decoder samples. */
public final class MaterialExpressionCheck {
    public static void main(String[] args)throws Exception {
        var root=com.google.gson.JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();int count=0;double maximum=0;
        for(var entry:root){var row=entry.getAsJsonObject();var expression=new Gson().fromJson(row.get("expression"),Expression.class);
            for(var value:row.getAsJsonArray("samples")){
                var sample=value.getAsJsonObject();var objects=new java.util.HashMap<String,float[]>();
                if(sample.has("objects"))sample.getAsJsonObject("objects").entrySet().forEach(e->objects.put(e.getKey(),new Gson().fromJson(e.getValue(),float[].class)));
                var actual=expression.evaluate(sample.get("time").getAsDouble(),sample.get("aim").getAsFloat(),objects);
                var expected=sample.getAsJsonArray("value");for(int i=0;i<4;i++){double error=Math.abs(actual[i]-expected.get(i).getAsDouble());maximum=Math.max(maximum,error);
                    if(!Float.isFinite(actual[i])||error>1e-4)throw new AssertionError(row.get("id")+" lane="+i+" actual="+actual[i]+" expected="+expected.get(i));}count++;
            }
        }
        System.out.println("MATERIAL_EXPRESSION_PASS samples="+count+" max_error="+maximum);
    }
}
