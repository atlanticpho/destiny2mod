package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions;
import com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.player.AbstractClientPlayer;

/** MC accepted187 lifecycle -> original weapon_firing port. The subsequent
 * *12 program and mode4(0,60) interpolation are the held actor's source math.
 * A key press or rejected shot never enters this producer. */
final class NativeHunterGoldenFxInputs {
    private record Program(NativeParameterInterpolation.Spec interpolation,float[] value,float[] velocity,float[] off,float[] on){}
    private static Program installed;
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var source=assets.parameter("hunter_golden_fx_graph").getAsJsonObject("channels").getAsJsonObject("7BD4DFE7");
        if(!source.get("bytecode").getAsString().equals("4a004200034c00")||!source.getAsJsonArray("inputs").toString().equals("[\"59E4FF8D\"]"))throw new IOException("Changed Golden firing expression");
        var spec=source.getAsJsonObject("interpolation").getAsJsonObject("spec");
        if(spec.get("mode").getAsInt()!=4||!spec.getAsJsonArray("accelerations").toString().equals("[0.0,60.0]"))throw new IOException("Changed Golden firing interpolation");
    var code=HexFormat.of().parseHex(source.get("bytecode").getAsString());
        var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
        float[] value=new float[4],velocity=new float[4];
        for(var item:source.getAsJsonArray("constants")){var row=item.getAsJsonArray();constants.add(new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(row.get(0).getAsFloat()),Float.floatToRawIntBits(row.get(1).getAsFloat()),Float.floatToRawIntBits(row.get(2).getAsFloat()),Float.floatToRawIntBits(row.get(3).getAsFloat())));}
        for(int i=0;i<4;i++){value[i]=Float.intBitsToFloat(source.getAsJsonArray("original_value_initial_bits").get(i).getAsInt());velocity[i]=source.getAsJsonObject("interpolation").getAsJsonArray("initial").get(i).getAsFloat();}
        installed=new Program(new NativeParameterInterpolation.Spec(spec),value,velocity,
                NativeSolarGraphExpressions.evaluate(code,constants,index->new float[4]),
                NativeSolarGraphExpressions.evaluate(code,constants,index->new float[]{1,1,1,1}));
    }
    private final Program program=Objects.requireNonNull(installed);
    private float[] value=program.value().clone(),velocity=program.velocity().clone();
    private boolean firing;
    private double actionStartSeconds,actionEndSeconds;
    void capture(AbstractClientPlayer owner,long parent,int capturedAction,float partial,double now){
        var active=NativeRoamingSuperClient.state(owner);float time=GuardianActionClient.actionTime(owner,partial);
        firing=capturedAction==NativeHunterGoldenActions.FIRE&&GuardianActionClient.actionKind(owner)==NativeHunterGoldenActions.FIRE
            &&active!=null&&active.castId()==parent&&NativeHunterGoldenActions.owns(active.inventoryHash())&&Float.isFinite(time)&&time>=0;
        if(firing){
            actionStartSeconds=now-time/20.;
            actionEndSeconds=actionStartSeconds+NativeSequenceAnimations.action(capturedAction).duration()/20.;
        }
    }
    void advance(float dt,double now,boolean stopped){
        float[] target=!stopped&&firing&&now>=actionStartSeconds&&now<actionEndSeconds?program.on():program.off();
        var next=NativeParameterInterpolation.step(program.interpolation(),value,target,dt,velocity);value=next.value();velocity=next.velocity();
    }
    float[] current(){return value.clone();}
}
