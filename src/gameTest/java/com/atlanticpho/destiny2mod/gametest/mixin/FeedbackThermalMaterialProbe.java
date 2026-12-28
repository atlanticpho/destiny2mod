package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianThermalHudFeedbackSegment;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=SourceOpaquePbrAtlas.class,remap=false)
public abstract class FeedbackThermalMaterialProbe {
    @Inject(method="update(Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;Lcom/atlanticpho/destiny2mod/client/render/NativeLensRenderer$Layer;[F[I[[FLorg/joml/Matrix4f;Lorg/joml/Matrix3f;Lorg/joml/Matrix4f;DFILjava/util/Map;)Z",at=@At("HEAD"),require=1,remap=false)
    private static void begin(ItemStack stack,String bone,NativeLensRenderer.Layer layer,float[] vertices,int[] indices,float[][] tangents,
        Matrix4f pose,Matrix3f normal,Matrix4f projection,double seconds,float aim,int rounds,Map<String,float[]> objects,CallbackInfoReturnable<Boolean> result){
        GuardianThermalHudFeedbackSegment.materialBegin(stack,layer);
    }
    @Inject(method="constants(Lcom/atlanticpho/destiny2mod/client/render/NativeLensRenderer$Layer;DFILjava/util/Map;)[[F",at=@At("RETURN"),require=1,remap=false)
    private static void constants(NativeLensRenderer.Layer layer,double seconds,float aim,int rounds,Map<String,float[]> objects,CallbackInfoReturnable<float[][]> result){
        GuardianThermalHudFeedbackSegment.materialConstants(layer,result.getReturnValue());
    }
    @Inject(method="update(Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;Lcom/atlanticpho/destiny2mod/client/render/NativeLensRenderer$Layer;[F[I[[FLorg/joml/Matrix4f;Lorg/joml/Matrix3f;Lorg/joml/Matrix4f;DFILjava/util/Map;)Z",at=@At("RETURN"),require=1,remap=false)
    private static void end(CallbackInfoReturnable<Boolean> result){GuardianThermalHudFeedbackSegment.materialEnd(result.getReturnValueZ());}
}
