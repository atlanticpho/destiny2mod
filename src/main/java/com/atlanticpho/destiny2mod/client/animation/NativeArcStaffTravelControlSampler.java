package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.JsonObject;
import java.util.*;

/** Resource-admitted Staff travel rows and their route-owned source layers. Direction/speed weights come from the
 * explicitly separate MC distance host, before the original rig/auxiliary. */
public final class NativeArcStaffTravelControlSampler {
    public record Profile(int bankRow,String clip,int group,float duration,float distance,float forward,float left) {}
    public record Weighted(Profile profile,float weight) {}
    public record Completed(float[][] controls,double[][] primary,Map<String,float[]> values) {}
    private final List<Profile> profiles;
    private final List<List<Profile>> directions;
    private final Set<Integer> unresolvedParentRows;
    private final List<Integer> excludedRows;
    private final Map<String,NativeControlClip> clips=new HashMap<>();
    private final Map<String,Integer> accepted=new HashMap<>();
    private final float[][] rest;
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;
    private final int weaponParent;
    private final Set<Integer> aimRows=new HashSet<>();
    private String aimClip;
    private float[] aimCoordinates;
    private NativeAnimationParameters.Program aimProgram;
    public NativeArcStaffTravelControlSampler(JsonObject source) {
        var list=new ArrayList<Profile>();var unresolved=new TreeSet<Integer>();
        for(var value:source.getAsJsonArray("profiles")) {
            var row=value.getAsJsonObject();int bank=row.get("bank_row").getAsInt();
            var route=row.getAsJsonObject("source_route");
            for(var raw:route.getAsJsonArray("secondary_layers")){
                var secondary=raw.getAsJsonObject();
                // Preserve the source unavailable-property query's disabled result.
                // This is a declared missing host producer, not a supplied zero.
                if(secondary.get("status").getAsString().equals("disabled_by_original_unavailable_weight_query")){
                    unresolved.add(bank);
                    continue;
                }
                var aim=row.getAsJsonObject("dynamic_aim");
                String tag=aim.get("aim_tag").getAsString();
                aimRows.add(bank);
                if(aimClip==null){
                aimClip=tag;aimProgram=NativeAnimationParameters.compileProgram(aim.getAsJsonObject("parameter_program"));
                var axis=aim.getAsJsonArray("aim_coordinates");aimCoordinates=new float[axis.size()];
                for(int i=0;i<axis.size();i++){
                    aimCoordinates[i]=axis.get(i).getAsFloat();
                }
                }
            }
            var direction=row.getAsJsonArray("source_direction");
            var p=new Profile(bank,row.get("clip").getAsString(),row.get("group_index").getAsInt(),
                row.get("duration_seconds").getAsFloat(),row.get("source_distance").getAsFloat(),
                direction.get(0).getAsFloat(),direction.get(1).getAsFloat());
            list.add(p);
        }
        profiles=List.copyOf(list);
        unresolvedParentRows=Collections.unmodifiableSet(unresolved);
        excludedRows=source.getAsJsonObject("admission").getAsJsonArray("excluded_rows").asList().stream().map(v->v.getAsInt()).toList();
        // Direction and speed domains belong to this resource version, not each render sample.
        var groups=new TreeMap<Integer,List<Profile>>();
        for(var p:profiles)groups.computeIfAbsent(p.group(),k->new ArrayList<>()).add(p);
        var ordered=new ArrayList<List<Profile>>();
        for(var group:groups.values()){
            group.sort(Comparator.comparingDouble(NativeArcStaffTravelControlSampler::speed));
            ordered.add(List.copyOf(group));
        }
        ordered.sort(Comparator.comparingDouble(g->Math.atan2(g.getFirst().left(),g.getFirst().forward())));
        directions=List.copyOf(ordered);
        var expected=new HashSet<String>();for(var p:profiles)expected.add(p.clip());expected.add("80A8A961");if(aimClip!=null)expected.add(aimClip);
        var curves=source.getAsJsonObject("curves");
        for(var key:expected){var curve=curves.getAsJsonObject(key);clips.put(key,new NativeControlClip(curve));accepted.put(key,curve.get("accepted_controls").getAsInt());}
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();var loc=source.getAsJsonArray("weapon_locator");double[] srt=new double[8];
        for(int i=0;i<8;i++)srt[i]=loc.get(i).getAsDouble();retarget=new NativeCurrentBodyRetarget(schema,weaponParent,srt);
    }
    public List<Profile> profiles(){return profiles;}
    List<List<Profile>> directions(){return directions;}
    Set<Integer> unresolvedParentRows(){return unresolvedParentRows;}
    List<Integer> excludedRows(){return excludedRows;}
    static double speed(Profile p){return p.distance()/(20*p.duration());}
    NativeAnimationParameters.Program aimProgram(){return aimProgram;}
    public Completed sample(List<Weighted> actual,float phase){return sample(actual,phase,0);}
    public Completed sample(List<Weighted> actual,float phase,float aimCoordinate) {
        return complete(controls(actual,phase,aimCoordinate));
    }
    float[][] controls(List<Weighted> actual,float phase,float aimCoordinate) {
        return compose(controlPose(actual,phase,aimCoordinate));
    }
    float[][] compose(NativeControlCompositor.Pose pose){return NativeControlCompositor.composeCurrent(rest,pose.layers());}
    com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor.Pose controlPose(List<Weighted> actual,float phase,float aimCoordinate) {
        if(actual.isEmpty()||actual.size()>4||!Float.isFinite(phase)||phase<0||phase>1)throw new IllegalArgumentException("Actual MC travel phase/weights required");
        var main=new ArrayList<NativeControlCompositor.Source>();float cumulative=0;
        for(var entry:actual){
            if(!profiles.contains(entry.profile())||!Float.isFinite(entry.weight())||entry.weight()<=0)throw new IllegalArgumentException("Unowned Staff activity contribution");
            cumulative+=entry.weight();String tag=entry.profile().clip();
            //51AD70 grouped current-body sources consume successive fractions.
            //The MC host supplies independent direction/speed weights, so their
            //conversion happens here, before original control composition.
            main.add(new NativeControlCompositor.Source(clips.get(tag).sample(phase,accepted.get(tag)),entry.weight()/cumulative));
        }
        if(Math.abs(cumulative-1)>1e-5)throw new IllegalArgumentException("Staff MC contributions do not cover the pose");
        var layers=new ArrayList<>(List.of(new NativeControlCompositor.Layer(0,1,main),new NativeControlCompositor.Layer(10,1,
            List.of(new NativeControlCompositor.Source(clips.get("80A8A961").sample(phase,accepted.get("80A8A961")),1)))));
        float aimWeight=0;for(var entry:actual)if(aimRows.contains(entry.profile().bankRow()))aimWeight+=entry.weight();
        if(aimWeight>0){
            if(!Float.isFinite(aimCoordinate))throw new IllegalArgumentException("Actual Staff aim input required");
            float coordinate=Math.clamp(aimCoordinate,aimCoordinates[0],aimCoordinates[aimCoordinates.length-1]);
            int found=Arrays.binarySearch(aimCoordinates,coordinate),lo=found>=0?found:Math.max(0,-found-2);
            int hi=found>=0?found:Math.min(aimCoordinates.length-1,lo+1);
            float blend=lo==hi?0:(coordinate-aimCoordinates[lo])/(aimCoordinates[hi]-aimCoordinates[lo]);
            var sources=new ArrayList<NativeControlCompositor.Source>();
            sources.add(new NativeControlCompositor.Source(clips.get(aimClip).sample((float)lo/(aimCoordinates.length-1),accepted.get(aimClip)),1));
            if(blend>0)sources.add(new NativeControlCompositor.Source(clips.get(aimClip).sample((float)hi/(aimCoordinates.length-1),accepted.get(aimClip)),blend));
            layers.add(new NativeControlCompositor.Layer(32,aimWeight,sources));
        }
        return new NativeControlCompositor.Pose(layers);
    }
    Completed complete(float[][] controls){
        var primary=rig.evaluate(controls,new float[]{1,0,0,0},new float[]{1,0,0,0});
        return new Completed(controls,primary,Map.copyOf(retarget.map(auxiliary.evaluate(primary,weaponParent),true)));
    }
}
