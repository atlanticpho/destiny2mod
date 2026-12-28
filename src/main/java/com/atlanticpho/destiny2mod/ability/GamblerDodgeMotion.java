package com.atlanticpho.destiny2mod.ability;

import java.util.Map;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Each source-bound Gambler body clip owns its independent raw+60 displacement.
 * Source anatomical axes match the retained bind; time/scale are MC adaptations.
 */
public final class GamblerDodgeMotion {
    record Point(double tick,double distance){}
    static Map<Integer,Point[]> loadDefinitions(GuardianAdditionalComponents.Inputs inputs){return Map.of(
        NATIVE_GAMBLER_DODGE,load(inputs,"80A8A8D5"),NATIVE_GAMBLER_BACK,load(inputs,"80A8A8CA"),
        NATIVE_GAMBLER_LEFT,load(inputs,"80A8ADC4"),NATIVE_GAMBLER_RIGHT,load(inputs,"80A8ADC7"));}
    private GamblerDodgeMotion(){}

    public static int action(int forward,int left){
        var axis=HunterActionRules.dodgeAxis(forward,left);
        return axis.forward()>0?NATIVE_GAMBLER_DODGE:axis.forward()<0?NATIVE_GAMBLER_BACK:axis.left()>0?NATIVE_GAMBLER_LEFT:NATIVE_GAMBLER_RIGHT;
    }

    private static Point[] load(GuardianAdditionalComponents.Inputs inputs,String source){
        String path="/data/destiny2mod/abilities/native_245048_gambler_"+source.substring(4).toLowerCase(java.util.Locale.ROOT)+"_motion.json";
        try{
            var root=inputs.json(path);
            var samples=root.getAsJsonArray("samples");
            var result=new Point[samples.size()];
            for(int i=0;i<result.length;i++){
                var row=samples.get(i).getAsJsonObject();
                double tick=row.get("mc_tick").getAsDouble(),distance=row.get("displacement_blocks").getAsDouble();
                result[i]=new Point(tick,distance);
            }
            return result;
        }catch(Exception error){throw new IllegalStateException("Could not load source Gambler motion",error);}
    }

    public static double distance(int action,double tick){
        var points=GuardianSkillDefinitions.additionalComponents().gamblerMotion().get(action);
        if(points==null)throw new IllegalArgumentException("Unknown source Gambler action");
        if(!Double.isFinite(tick)||tick<=0)return 0;
        int low=1,high=points.length;
        while(low<high){
            int mid=(low+high)>>>1;
            if(points[mid].tick()<tick)low=mid+1;else high=mid;
        }
        if(low==points.length)return points[low-1].distance();
        var a=points[low-1];var b=points[low];
        return a.distance()+(b.distance()-a.distance())*(tick-a.tick())/(b.tick()-a.tick());
    }
}
