import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.GuardianNamedOutputs;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

public final class GuardianNamedOutputsChecks {
    static final String KEY="49F1B2CB";
    static int checks;
    static void need(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    static GuardianMotionClips.Clip clip(float[] values){
        return new GuardianMotionClips.Clip(20,Map.of(),false,0,0,GuardianMotionClips.Interpolation.LINEAR,false,0,0,0,
                values==null?Map.of():Map.of(KEY,values));
    }
    public static void main(String[] args)throws Exception{
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        for(var element:root.getAsJsonArray("cases")){
            var row=element.getAsJsonObject();var state=new GuardianNamedOutputs();state.begin();
            for(var entry:row.getAsJsonArray("rows")){
                var e=entry.getAsJsonObject();if(e.get("value").isJsonNull())continue;
                var values=new float[5];for(int j=0;j<4;j++)values[j+1]=e.getAsJsonArray("value").get(j).getAsFloat();
                state.add(clip(values),0,e.get("weight").getAsFloat(),e.get("group").getAsInt()==2);
            }
            state.finish(row.get("transition").getAsFloat());var actual=new float[]{7,8,9,10};
            need(state.copy(KEY,actual)==row.get("available").getAsBoolean(),"Native availability");
            for(int j=0;j<4;j++)need(Math.abs(actual[j]-row.getAsJsonArray("expected").get(j).getAsFloat())<0.000002f,"Native mixed lane"+j);
        }
        var state=new GuardianNamedOutputs();var v=new float[]{11,12,13,14};
        need(!state.copy(KEY,v)&&v[0]==11,"Missing output preserves authored initial");
        var curve=clip(new float[]{0,0,2,4,6,10,1,3,5,7});
        state.begin();state.add(curve,5,1,true);state.finish(1);state.copy(KEY,v);
        need(v[0]==.5f&&v[3]==6.5f,"Own source clock");
        state.begin();state.add(clip(null),0,1,true);state.finish(1);state.copy(KEY,v);
        need(v[0]==.5f,"Missing successor retains history");
        state.begin();state.finish(1);state.copy(KEY,v);need(v[0]==.5f,"Cast retirement retains actor value");
        state=new GuardianNamedOutputs();need(!state.copy(KEY,v),"New actor/resource state has no history");
        var assets=Path.of(args[1]);int found=0;
        try(var files=Files.list(assets)){
            for(var p:files.filter(p->p.toString().endsWith(".json")).toList()){
                var json=JsonParser.parseString(Files.readString(p)).getAsJsonObject();if(!json.has("source_named_outputs"))continue;
                var c=GuardianMotionClips.parse(json);need(c.namedOutput(KEY,0,v),"Actual source output prepared");
                need(v[0]==.9750548005104065f&&v[3]==v[0],"Actual scalar native result");found++;
            }
        }
        need(found==3,"Three current selected primary producers");
        System.out.println("GuardianNamedOutputsChecks PASS "+checks+" checks;100 current native mixer cases");
    }
}
