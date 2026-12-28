package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;

/** Current standing row1177 primary only. The omitted
 * B219A354 pose-space input is not replaced by a synthetic zero producer. */
public final class NativeFistsStandingControlSampler {
    public record Completed(float[][] controls,double[][] primary,Map<String,float[]> values) {}
    private final NativeControlClip body;
    private final int bodyAccepted,weaponParent;
    private final float duration;
    private final float[][] rest;
    private static final float[] FORWARD={1,0,0,0};
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;

    public NativeFistsStandingControlSampler(JsonObject source){
        var curves=source.getAsJsonObject("curves");
        var main=curves.getAsJsonObject("80A8A9AF");
        body=new NativeControlClip(main);
        bodyAccepted=main.get("accepted_controls").getAsInt();
        duration=source.get("duration_seconds").getAsFloat();
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();var locator=source.getAsJsonArray("weapon_locator");double[] srt=new double[8];
        for(int i=0;i<8;i++)srt[i]=locator.get(i).getAsDouble();retarget=new NativeCurrentBodyRetarget(schema,weaponParent,srt);
    }
    public float duration(){return duration;}
    /** Original primary activity sampled over its165-frame interval. */
    public Completed sample(float normalizedPhase){
        if(!Float.isFinite(normalizedPhase)||normalizedPhase<0||normalizedPhase>1)
            throw new IllegalArgumentException("Actual normalized standing activity time required");
        var stack=List.of(new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(body.sample(normalizedPhase,bodyAccepted),1))));
        var controls=NativeControlCompositor.composeCurrent(rest,stack);
        var primary=rig.evaluate(controls,FORWARD,FORWARD);
        return new Completed(controls,primary,Map.copyOf(retarget.map(auxiliary.evaluate(primary,weaponParent),true)));
    }
}
