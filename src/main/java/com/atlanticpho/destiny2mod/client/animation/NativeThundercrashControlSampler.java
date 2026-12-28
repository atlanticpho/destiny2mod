package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Original Work29 row1667 controls. The caller supplies real selected activity
 * time, independent layer times, and original parameter outputs. This class
 * does not fabricate the protected actor stage or a collision prediction. */
public final class NativeThundercrashControlSampler {
    private record Curve(NativeControlClip clip,int accepted) {}
    public record Completed(float[][] controls,double[][] primary,Map<String,float[]> values,
                            Map<String,Float> layerPhases,Map<Integer,Float> layerWeights) {}
    private final Map<String,Curve> curves=new HashMap<>();
    private final Map<Integer,NativeAnimationLayerClock.Spec> clocks=new HashMap<>();
    private final NativeAnimationParameters.Program program;
    private final com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec predictionFilter;
    private final float predictionSeconds;
    private final float[][] rest;
    private final int weaponParent;
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;

    public NativeThundercrashControlSampler(JsonObject source){
        var raw=source.getAsJsonObject("curves");
        for(var e:raw.entrySet()){
            var c=e.getValue().getAsJsonObject();curves.put(e.getKey(),new Curve(new NativeControlClip(c),c.get("accepted_controls").getAsInt()));
        }
        var definition=source.getAsJsonObject("parameter_program");
        program=NativeAnimationParameters.compileProgram(definition);
        var prediction=source.getAsJsonObject("prediction_input");
        predictionSeconds=prediction.get("seconds").getAsFloat();
        predictionFilter=new com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec(prediction.getAsJsonObject("interpolation"));
        for(var row:source.getAsJsonObject("source_route").getAsJsonArray("layers")){
            var r=row.getAsJsonObject();clocks.put(r.get("id").getAsInt(),NativeAnimationLayerClock.Spec.read(r.getAsJsonObject("clock")));
        }
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();var locator=source.getAsJsonArray("weapon_locator");double[] srt=new double[8];
        for(int i=0;i<8;i++)srt[i]=locator.get(i).getAsDouble();retarget=new NativeCurrentBodyRetarget(schema,weaponParent,srt);
    }
    public NativeAnimationParameters newParameters(){return program.newState();}
    public float predictionSeconds(){return predictionSeconds;}
    public float[] prediction(float[] previous,float target,float dt){
        return com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.step(predictionFilter,previous,new float[]{target,target,target,target},dt,null).value();
    }
    public float duration(String clip){return curves.get(clip).clip().duration();}

    /** MC flight owns the primary repeat interval. Independent layers use
     * their own recovered source speed and duration, not the primary period. */
    public Completed sampleElapsed(float seconds,NativeAnimationParameters parameters){
        float d27=duration("80A8AAD7"),d48=duration("80A8AB01"),primary=duration("80A8AAE6");
        return sample((seconds%primary)/primary,
                NativeAnimationLayerClock.advance(clocks.get(27),0,d27,seconds,false,null)/d27,
                NativeAnimationLayerClock.advance(clocks.get(48),0,d48,seconds,false,null)/d48,parameters);
    }

    /** Global activity fade is explicitly one. Layers55/56 retain their source
     * exemption from global fade in the source profile. */
    public Completed sample(float primaryPhase,float layer27Phase,float layer48Phase,NativeAnimationParameters parameters){
        float collision=unit(parameters.read("1:127")[0]);
        float vertical=unit(parameters.read("1:122")[0]);
        float movingWeight=unit(parameters.read("1:128")[0]);
        float complementaryWeight=unit(parameters.read("1:129")[0]);
        Map<String,Float> phases=Map.of("80A8AAE6",unit(primaryPhase),"80A8AAD7",unit(layer27Phase),
            "80A8AB01",unit(layer48Phase),"80A8AB05",collision,"80A8AB1C",vertical,"80A8AB17",vertical);
        Map<Integer,Float> weights=Map.of(0,1f,27,1f,48,1f,53,movingWeight,55,complementaryWeight,56,movingWeight);
        var layers=new ArrayList<NativeControlCompositor.Layer>();
        add(layers,0,"80A8AAE6",phases,weights);add(layers,27,"80A8AAD7",phases,weights);add(layers,48,"80A8AB01",phases,weights);
        add(layers,53,"80A8AB05",phases,weights);add(layers,55,"80A8AB1C",phases,weights);add(layers,56,"80A8AB17",phases,weights);
        var controls=NativeControlCompositor.composeCurrent(rest,layers);
        var primary=rig.evaluate(controls,new float[]{1,0,0,0},new float[]{1,0,0,0});
        return new Completed(controls,primary,Map.copyOf(retarget.map(auxiliary.evaluate(primary,weaponParent),true)),phases,weights);
    }
    private void add(List<NativeControlCompositor.Layer> layers,int id,String tag,Map<String,Float> phases,Map<Integer,Float> weights){
        if(weights.get(id)==0)return;
        var curve=curves.get(tag);layers.add(new NativeControlCompositor.Layer(id,weights.get(id),List.of(new NativeControlCompositor.Source(curve.clip().sample(phases.get(tag),curve.accepted()),1))));
    }
    private static float unit(float value){
        if(!Float.isFinite(value)||value<0||value>1)throw new IllegalArgumentException("Actual normalized source input required");return value;
    }
}
