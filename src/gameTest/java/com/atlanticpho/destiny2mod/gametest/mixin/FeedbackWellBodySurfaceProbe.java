package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshRenderer",remap=false)
public final class FeedbackWellBodySurfaceProbe {
    @Inject(method="posedSurfaceSource(Lnet/minecraft/world/entity/LivingEntity;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSpace;Ljava/lang/String;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Z)I",at=@At("RETURN"))
    private void consumed(LivingEntity owner,@Coerce Object space,String material,Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object target,boolean firstPerson,CallbackInfoReturnable<Integer> cir){
        NativeWellAuxiliaryFeedback.bodySurface(owner,material,inputs,firstPerson,cir.getReturnValue());
    }
}
