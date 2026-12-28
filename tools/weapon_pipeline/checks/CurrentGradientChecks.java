import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime;
import com.google.gson.*;
import java.nio.file.*;

public final class CurrentGradientChecks {
    public static void main(String[] args)throws Exception {
        var gson=new Gson();var cases=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();
        double maximum=0;
        for(var item:cases){var row=item.getAsJsonObject();
            var expression=gson.fromJson(row.get("expression"),NativeMaterialTime.Expression.class);
            var actual=expression.evaluate(0);
            var expected=row.getAsJsonArray("expected");
            for(int i=0;i<4;i++){
                double error=Math.abs(actual[i]-expected.get(i).getAsDouble());maximum=Math.max(maximum,error);
                if(!Float.isFinite(actual[i])||error>1e-5)throw new AssertionError(row+" actual="+java.util.Arrays.toString(actual));
            }
        }
        System.out.println("{\"cases\":"+cases.size()+",\"maximum_error\":"+maximum+",\"passed\":true}");
    }
}
