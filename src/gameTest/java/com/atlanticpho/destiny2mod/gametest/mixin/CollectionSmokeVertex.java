package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeVertexDeformation;
import com.atlanticpho.destiny2mod.gametest.CollectionBatchSmoke;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=NativeVertexDeformation.class,remap=false)
public abstract class CollectionSmokeVertex {
    @Inject(method="apply",at=@At("RETURN"),remap=false)
    private void collectionSmoke$vertex(String bone,float[] old,Map<String,float[]> inputs,CallbackInfoReturnable<float[]> info){
        float[] channel=inputs.get("2B0592DB");
        if(channel!=null)CollectionBatchSmoke.vertexSample(bone,old,info.getReturnValue(),channel[0]);
    }
}
