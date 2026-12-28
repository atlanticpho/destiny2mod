package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Resolve only a shader stage actually being submitted, from its own actual
 * source allocation. Existing fixed Solar snapshots keep their original path. */
final class NativeFistsParticleMaterialInputs {
    private final NativeSolarSourceInputs.OriginalLength length;
    NativeFistsParticleMaterialInputs(NativeSolarFloatMath actualMath){Objects.requireNonNull(actualMath);length=(x,y,z)->NativeFistsWholeParticleInputs.sourceLength(actualMath,x,y,z);}
    Map<String,float[]> supply(NativeSolarSourceAssets.Stage actualStage,
            NativeSolarMcParticleScene.Collected actual,
            NativeSolarMcFrameBindings.Frame actualFrame,Map<String,float[]> supplied){
        var channels=actual.channels();if(!channels.strictLazy())return supplied;
        var required=actualStage.prepared().objectChannels();
        if(required.isEmpty())return supplied;
        var result=new HashMap<String,float[]>();
        for(var input:required){
            String key=input.providerKey();
            if(key.equals("3557489A")){
                var view=actualFrame.camera().cameraSource();
                var camera=new NativeSolarSourceInputs.View(view[0],view[1],view[2],1);
                var distance=NativeFistsNamedSemanticInputs.systemCameraDistance(actual.cpuSource().distanceProgram(),
                        actual.bounds(),camera,actual.effect().flagsAC,length);
                float value=distance.sourceDistance().scaledSurfaceDistance();result.put(key,new float[]{value,value,value,value});
            }else{
                var value=channels.query(input.hash()).orElse(null);
                if(value==null)throw new IllegalStateException(
                        "Unbound actual Fists shader channel "+key+" particle="+actual.source().tag()+" material="+actualStage.material()+" stage="+actualStage.stage());
                result.put(key,new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())});
            }
        }
        return NativeRenderBindings.overlay(supplied,result);
    }
}
