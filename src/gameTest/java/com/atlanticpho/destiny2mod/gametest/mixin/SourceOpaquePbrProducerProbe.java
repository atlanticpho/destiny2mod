package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas;
import com.atlanticpho.destiny2mod.gametest.SourceOpaquePbrStateWitness;
import com.atlanticpho.destiny2mod.gametest.SourceOpaquePbrRuntimeWitness;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=SourceOpaquePbrAtlas.class,remap=false)
public abstract class SourceOpaquePbrProducerProbe {
    @Inject(method="update",at=@At("HEAD"),require=1)
    private static void before(ItemStack stack,String bone,NativeLensRenderer.Layer layer,float[] vertices,int[] indices,float[][] tangents,
                              Matrix4f pose,Matrix3f normal,Matrix4f projection,double seconds,float aim,int rounds,Map<String,float[]> objects,
                              CallbackInfoReturnable<Boolean> callback){SourceOpaquePbrStateWitness.before(layer.material);}
    @Inject(method="update",at=@At("RETURN"),require=1)
    private static void after(CallbackInfoReturnable<Boolean> callback){SourceOpaquePbrStateWitness.after(callback.getReturnValue());}
    @Inject(method="clear",at=@At("RETURN"),require=1)
    private static void afterClear(CallbackInfo callback){SourceOpaquePbrRuntimeWitness.afterProducerClear();}
}
