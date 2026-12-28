import com.atlanticpho.destiny2mod.client.animation.NativeArcStaffTravelControlSampler;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Independent original compositor + rig + auxiliary outputs, including
 * mixtures that own only a fraction of the layer32 contribution. */
public final class NativeArcStaffTravelChecks {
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
        var source=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/destiny2mod/arc/arc_staff_travel_controls.json"))).getAsJsonObject();
        var sampler=new NativeArcStaffTravelControlSampler(source);
        var profiles=new HashMap<Integer,NativeArcStaffTravelControlSampler.Profile>();
        sampler.profiles().forEach(p->profiles.put(p.bankRow(),p));
        int cases=0;
        for(String fixture:List.of("native_staff_travel_old.json","native_staff_sprint.json","native_staff_remaining_travel.json")){
            var root=JsonParser.parseString(Files.readString(Path.of("tools/tests/fixtures",fixture))).getAsJsonObject();
            for(var item:root.getAsJsonArray("cases")){
                var row=item.getAsJsonObject();var selected=new ArrayList<NativeArcStaffTravelControlSampler.Weighted>();
                for(var s:row.getAsJsonArray("selected")){
                    var v=s.getAsJsonObject();selected.add(new NativeArcStaffTravelControlSampler.Weighted(profiles.get(v.get("row").getAsInt()),v.get("weight").getAsFloat()));
                }
                var result=sampler.sample(selected,row.get("phase").getAsFloat(),row.has("aim_coordinate")?row.get("aim_coordinate").getAsFloat():0);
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
        }
        System.out.println("PASS "+cases+" original complete Staff stack cases, "+checks+" values; max control/rig="+maxControlError+", angle degrees="+maxAngleError+", position="+maxPositionError);
    }
}
