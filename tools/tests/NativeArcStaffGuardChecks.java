import com.atlanticpho.destiny2mod.client.animation.NativeArcStaffStandingControlSampler;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Original guard compositor/rig outputs at full and fractional layer20 weight. */
public final class NativeArcStaffGuardChecks {
    private static int checks;
    private static double maxControlError,maxAngleError,maxPositionError;
    private static void equal(double actual,double expected,String where){
        double error=Math.abs(actual-expected);
        boolean angle=where.startsWith("completed")&&(where.contains(".rotation")||where.contains(".joint")||where.contains(".bend"));
        if(angle)maxAngleError=Math.max(maxAngleError,error);
        else if(where.startsWith("completed"))maxPositionError=Math.max(maxPositionError,error);
        else maxControlError=Math.max(maxControlError,error);
        checks++;if(!Double.isFinite(actual)||error>(angle?.01:.0008))
            throw new AssertionError(where+" actual="+actual+" native="+expected);
    }
    public static void main(String[] args)throws Exception{
        var source=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/destiny2mod/arc/arc_staff_standing_controls.json"))).getAsJsonObject();
        var sampler=new NativeArcStaffStandingControlSampler(source);
        int cases=0;
        var root=JsonParser.parseString(Files.readString(Path.of("tools/tests/fixtures/native_staff_guard.json"))).getAsJsonObject();
        for(var item:root.getAsJsonArray("cases")){
            var row=item.getAsJsonObject();var initial=row.getAsJsonArray("initial");
            float[][] base=new float[initial.size()][8];
            for(int i=0;i<base.length;i++)for(int k=0;k<8;k++)base[i][k]=initial.get(i).getAsJsonArray().get(k).getAsFloat();
            var result=sampler.guard(row.get("phase").getAsFloat(),base,row.get("weight").getAsFloat());
                var controls=row.getAsJsonArray("controls");
                for(int i=0;i<controls.size();i++)for(int k=0;k<8;k++)equal(result.controls()[i][k],controls.get(i).getAsJsonArray().get(k).getAsDouble(),"control "+cases+"/"+i+"/"+k);
                var primary=row.getAsJsonArray("primary");
                for(int i=0;i<primary.size();i++){
                    double dot=0;for(int k=0;k<4;k++)dot+=result.primary()[i][k]*primary.get(i).getAsJsonArray().get(k).getAsDouble();
                    for(int k=0;k<8;k++)equal(result.primary()[i][k]*(k<4&&dot<0?-1:1),primary.get(i).getAsJsonArray().get(k).getAsDouble(),"rig "+cases+"/"+i+"/"+k);
                }
                var tracks=row.getAsJsonObject("tracks");
                if(!result.values().keySet().equals(tracks.keySet()))throw new AssertionError("Retargeted channel coverage changed");
                for(var entry:tracks.entrySet())for(int k=0;k<3;k++)equal(result.values().get(entry.getKey())[k],entry.getValue().getAsJsonArray().get(k).getAsDouble(),"completed "+cases+"/"+entry.getKey()+"/"+k);
                cases++;
        }
        var parameters=com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters.compileProgram(
            source.getAsJsonObject("guard_request").getAsJsonObject("parameter_program")).newState();
        float[][] inputs={{0,0,0,1},{.05f,.1f,0,0},{.1f,0,1,.5f},{.1f,0,0,1}};
        for(var input:inputs){
            float speed=input[1],crouch=input[2];
            parameters.begin(input[0],Map.of("B2EBA402",new float[]{crouch,crouch,crouch,crouch}),
                Map.of(16,new float[]{speed,speed,speed,speed}),Map.of());
            equal(parameters.read("1:126")[0],input[3],"guard actual speed/crouch weight");
        }
        var airborne=JsonParser.parseString(Files.readString(Path.of("tools/tests/fixtures/native_staff_air_controls.json"))).getAsJsonObject();
        for(var value:airborne.getAsJsonArray("cases")){
            var row=value.getAsJsonObject();var direction=row.getAsJsonArray("direction");
            var actual=sampler.airborneControls(row.get("phase").getAsFloat(),direction.get(0).getAsFloat(),direction.get(1).getAsFloat(),row.get("weight").getAsFloat());
            var expected=row.getAsJsonArray("controls");
            for(int i=0;i<actual.length;i++)for(int k=0;k<8;k++)equal(actual[i][k],expected.get(i).getAsJsonArray().get(k).getAsDouble(),"air control "+i+"/"+k);
            cases++;
        }
        System.out.println("PASS "+cases+" original guard stack cases, "+checks+" values; max control/rig="+maxControlError+", angle degrees="+maxAngleError+", position="+maxPositionError);
    }
}
