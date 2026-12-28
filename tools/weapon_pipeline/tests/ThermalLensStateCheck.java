import com.atlanticpho.destiny2mod.client.render.NativeMaterialTime;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Evaluate production TFX over four seconds, including the source PS gate.
 * Static textures do not change whether cold/normal colour pulses in time. */
public class ThermalLensStateCheck {
    static final Gson G=new Gson();
    static float[] splat(float n){return new float[]{n,n,n,n};}
    public static void main(String[] a)throws Exception {
        var results=new JsonArray();int count=0;
        try(var paths=Files.list(Path.of(a[0]))) {
            for(var path:paths.filter(p->p.toString().endsWith("_lens.json")).toList()) {
                var profile=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                for(var value:profile.getAsJsonArray("layers")) {
                    var l=value.getAsJsonObject();if(!l.has("gear_variant"))continue;
                    int mode=l.get("gear_variant").getAsInt();if(mode!=71&&mode!=72)continue;
                    var expressions=new HashMap<Integer,NativeMaterialTime.Expression>();
                    for(var e:l.getAsJsonObject("time_constants").entrySet())expressions.put(Integer.parseInt(e.getKey()),G.fromJson(e.getValue(),NativeMaterialTime.Expression.class));
                    var row=new JsonObject();row.addProperty("weapon",path.getFileName().toString());row.addProperty("material",l.get("material").getAsString());
                    for(int state=0;state<4;state++) {
                        float heat=state==0?0:state==1?.5f:1;
                        var inputs=Map.of("MC_RENEGADES_HEAT",splat(heat),"MC_RENEGADES_OVERHEATED",splat(state==2?1:0),"MC_RENEGADES_VENTING",splat(state==3?1:0),"79FD498A",splat(1));
                        float[] low={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY},high={Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
                        for(int frame=0;frame<=240;frame++) {
                            var cb=G.fromJson(l.get("cbuffer"),float[][].class);
                            for(var e:expressions.entrySet())cb[e.getKey()]=e.getValue().evaluate(frame/60d,1,inputs);
                            int gate=mode==71?11:9,colour=mode==71?9:7;
                            var selected=cb[Math.abs(cb[gate][0]-cb[gate+1][0])<1e-5?colour:colour+1];
                            for(int k=0;k<3;k++) {float v=selected[k]*(mode==71?cb[8][k]*cb[15][0]:cb[6][k]*cb[11][0]*cb[12][0]);
                                if(!Float.isFinite(v))throw new AssertionError("Nonfinite lens colour");low[k]=Math.min(low[k],v);high[k]=Math.max(high[k],v);}
                        }
                        float range=0;for(int k=0;k<3;k++)range=Math.max(range,high[k]-low[k]);
                        row.addProperty(new String[]{"cold_range","warm_range","overheated_range","venting_range"}[state],range);
                        if(state<2&&range>1e-5)throw new AssertionError("Continuous lens pulse while cold/normal: "+row);
                    }
                    results.add(row);count++;
                }
            }
        }
        if(count==0)throw new AssertionError("No thermal optical profiles checked");
        Files.writeString(Path.of(a[1]),new GsonBuilder().setPrettyPrinting().create().toJson(results));
        System.out.println("THERMAL_LENS_TFX_CHECK "+count+" profiles; cold/warm stable; visual depth/temporal pass still requires client");
    }
}
