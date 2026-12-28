package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;

/** Exact selected C3B4AC constructor-default W2 -> C2F31F data.
 * The native template-copy default is distinct from later external live writes.
 * Movement on the MC terrain remains an explicit host adaptation. */
public final class NativeBurningMaulWaveSource {
    public static final String SHA256="c597ca6ffa19cc482cebd88fe06fb7f402633385ceb11429462b0846d376cc65";
    public record DistanceEvent(float distanceSource,float forwardOffsetSource,String actor) {}
    public record Offset(float x,float y,float z) {}
    record Source(float delay,float speed,float distance,Offset offset,List<DistanceEvent> events) {}
    private static Source source(){return GuardianSkillDefinitions.additionalComponents().maul().get(NativeBurningMaulAttackSource.INVENTORY_HASH).wave();}
    public static String contractSHA256(){return SHA256;}
    public static float delaySeconds(){return source().delay();}
    public static float speedSource(){return source().speed();}
    public static float maxDistanceSource(){return source().distance();}
    public static List<DistanceEvent> events(){return source().events();}
    public static Offset creationOffsetSource(){return source().offset();}
    public static String actor(){return "80C2F31F";}
    public static String sequence(){return "80C3B41E";}
    public static int creationKind(){return 2;}
    public static int constructorDefaultWork(){return 2;}
    public static float constructorDefaultCCD(){return 0f;}
    static Source loadDefinitions(JsonObject root){
        try{
            var creation=root.getAsJsonObject("advancing_creation");
            var offset=creation.getAsJsonArray("actual_branches").get(0).getAsJsonObject().getAsJsonArray("local_offset");
            float delay=root.getAsJsonObject("heavy_direct").get("pre_wait_seconds").getAsFloat();
            JsonObject motion=root.getAsJsonObject("advancing_motion");
            float speed=motion.get("speed_source_units_per_second").getAsFloat();
            float distance=motion.get("distance_limit").getAsFloat();
            JsonArray events=motion.getAsJsonArray("distance_events");
            DistanceEvent[] out=new DistanceEvent[events.size()];
            for(int i=0;i<out.length;i++){
                JsonObject row=events.get(i).getAsJsonObject();
                float at=row.get("distance").getAsFloat(),forward=row.get("forward_axis_placement_offset").getAsFloat();
                String tag=row.getAsJsonObject("actor").get("target").getAsString();
                out[i]=new DistanceEvent(at,forward,tag);
            }
            return new Source(delay,speed,distance,new Offset(offset.get(0).getAsFloat(),offset.get(1).getAsFloat(),offset.get(2).getAsFloat()),List.of(out));
        }catch(Exception error){throw new IllegalStateException("Cannot load actual Maul wave source",error);}
    }
    private NativeBurningMaulWaveSource(){}
}
