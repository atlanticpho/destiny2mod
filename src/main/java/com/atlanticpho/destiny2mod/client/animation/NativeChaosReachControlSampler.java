package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyPoseSpace;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The original slot13 entry/sustain control stack. Callers own actual paid
 * presentation admission and separately allocated source clocks. This sampler
 * neither manufactures native actor state1/2 nor stretches AAE3 to AAD8. */
public final class NativeChaosReachControlSampler {
    private record Curve(NativeControlClip source,int accepted) {}
    private record Layer(int id,String clip,String parameter,NativeCurrentBodyPoseSpace sampler) {}
    public record Completed(List<List<NativeCurrentBodyPoseSpace.Sample>> selected,float[][] controls,
                            double[][] primary,Map<String,float[]> values) {}
    private final NativeAnimationParameters.Program program;
    private final Map<String,Curve> curves=new HashMap<>();
    private final List<Layer> layers=new ArrayList<>();
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;
    private final float[][] rest;
    private final int weaponParent;
    final float firingYawOffset;
    private final float entryDuration,sustainDuration,overlayDuration;
    private final NativeAnimationLayerClock.Spec overlayClock;

    public NativeChaosReachControlSampler(JsonObject source) {
        var stages=source.getAsJsonObject("stages");
        var entry=stages.getAsJsonObject("entry");var sustain=stages.getAsJsonObject("sustain");
        entryDuration=entry.get("duration_seconds").getAsFloat();
        sustainDuration=sustain.get("duration_seconds").getAsFloat();
        var overlay=source.getAsJsonObject("overlay");
        overlayDuration=overlay.get("duration_seconds").getAsFloat();
        overlayClock=NativeAnimationLayerClock.Spec.read(overlay.getAsJsonObject("clock"));
        var definition=source.getAsJsonObject("parameter_program");
        program=NativeAnimationParameters.compileProgram(definition);
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);
        auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        var locator=source.getAsJsonArray("weapon_locator");double[] srt=new double[8];
        for(int i=0;i<8;i++)srt[i]=locator.get(i).getAsDouble();
        weaponParent=source.get("weapon_parent").getAsInt();
        retarget=new NativeCurrentBodyRetarget(schema,weaponParent,srt);
        for(var item:source.getAsJsonObject("curves").entrySet()){
            var row=item.getValue().getAsJsonObject();curves.put(item.getKey(),new Curve(new NativeControlClip(row),row.get("accepted_controls").getAsInt()));
        }
        for(var item:source.getAsJsonArray("secondary_layers")){
            var row=item.getAsJsonObject();layers.add(new Layer(row.get("layer_id").getAsInt(),row.get("clip").getAsString(),
                row.get("vector_parameter").getAsString(),new NativeCurrentBodyPoseSpace(row)));
        }

        // MC faces along model forward. The original sustained pose presents its
        // right shoulder sideways and fires through the right hand (BB30B1A8).
        // Register that neutral firing axis once per prepared control set.
        var hierarchy=schema.getAsJsonArray("hierarchy");
        int hand=hierarchy.get(weaponParent).getAsJsonObject().get("parent").getAsInt();
        int elbow=hierarchy.get(hand).getAsJsonObject().get("parent").getAsInt();
        int shoulder=hierarchy.get(elbow).getAsJsonObject().get("parent").getAsInt();
        var neutral=sampleInput(true,0,0,new float[3][2],new float[]{1,0,0,0}).primary();
        var wrist=neutral[hand];var upper=neutral[shoulder];
        firingYawOffset=(float)Math.toDegrees(Math.atan2(wrist[5]-upper[5],wrist[4]-upper[4]));
    }

    public float entryDuration(){return entryDuration;}
    public float primaryDuration(boolean sustain){return sustain?sustainDuration:entryDuration;}
    public float overlayDuration(){return overlayDuration;}
    public NativeAnimationLayerClock.Spec overlayClock(){return overlayClock;}
    public NativeAnimationParameters newParameters(){return program.newState();}

    /** Neutral-view sampling for independent control-stack comparisons. */
    public Completed sampleInput(boolean sustain,float primarySeconds,float overlaySeconds,float[][] directions){
        return sampleInput(sustain,primarySeconds,overlaySeconds,directions,new float[]{1,0,0,0});
    }

    /** Times are independently advanced source seconds supplied by the owner.
     * The three vectors are the sampled1:1,1:5,1:5 source outputs respectively. */
    public Completed sampleInput(boolean sustain,float primarySeconds,float overlaySeconds,float[][] directions,float[] aim) {
        finite(primarySeconds);finite(overlaySeconds);
        if(primarySeconds<0||overlaySeconds<0||directions.length!=3)
            throw new IllegalArgumentException("Invalid Chaos Reach source input");
        var stack=new ArrayList<NativeControlCompositor.Layer>();
        stack.add(layer(0,sustain?"80A8AAD8":"80A8AAE2",primarySeconds/primaryDuration(sustain)));
        stack.add(layer(14,"80A8AAE3",overlaySeconds/overlayDuration));
        var selected=new ArrayList<List<NativeCurrentBodyPoseSpace.Sample>>();
        for(int i=0;i<layers.size();i++){
            var layer=layers.get(i);var direction=directions[i];
            var samples=layer.sampler().sample(finite(direction[0]),finite(direction[1]));selected.add(samples);
            var curve=curves.get(layer.clip());var sources=new ArrayList<NativeControlCompositor.Source>(samples.size());
            float end=curve.source().duration()*30;
            for(var point:samples)sources.add(new NativeControlCompositor.Source(curve.source().sample(point.frame()/end,curve.accepted()),point.weight()));
            stack.add(new NativeControlCompositor.Layer(layer.id(),1,sources));
        }
        var controls=NativeControlCompositor.composeCurrent(rest,stack);
        // All seven direction references in this rig select B (kind 0).
        var primary=rig.evaluate(controls,aim,aim);
        return new Completed(List.copyOf(selected),controls,primary,Map.copyOf(retarget.map(auxiliary.evaluate(primary,weaponParent),true)));
    }

    private NativeControlCompositor.Layer layer(int id,String tag,float phase){
        var curve=curves.get(tag);return new NativeControlCompositor.Layer(id,1,List.of(new NativeControlCompositor.Source(curve.source().sample(phase,curve.accepted()),1)));
    }
    private static float finite(float value){if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite source control input");return value;}
}
