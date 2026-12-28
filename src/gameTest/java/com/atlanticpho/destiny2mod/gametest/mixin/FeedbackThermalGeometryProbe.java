package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianThermalHudFeedbackSegment;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads only the result requested by the ordinary Bedrock mesh consumer. */
@Mixin(value=NativeThermalWeaponParts.class,remap=false)
public abstract class FeedbackThermalGeometryProbe {
    @Inject(method="vertices(Ljava/lang/String;[FLcom/atlanticpho/destiny2mod/client/render/NativeMechanicalDeformation$Binding;)[F",at=@At("RETURN"),require=1,remap=false)
    private static void observed(String bone,float[] original,com.atlanticpho.destiny2mod.client.render.NativeMechanicalDeformation.Binding binding,CallbackInfoReturnable<float[]> result){
        var vertices=result.getReturnValue();
        if(vertices!=original){
            for(int i=0;i<vertices.length;i+=8)for(int k=0;k<3;k++)
                NativeThermalWeaponParts.lastDisplacement=Math.max(NativeThermalWeaponParts.lastDisplacement,
                    Math.abs(vertices[i+k]-original[i+k]));
        }
        GuardianThermalHudFeedbackSegment.geometry(bone,original,vertices);
    }

    /** Read only the partial actually passed to the original hand renderer. */
    @Mixin(value=FirstPersonRenderGunEvent.class,remap=false)
    public abstract static class HandInput {
        @Inject(method="onRenderHand(Lnet/neoforged/neoforge/client/event/RenderHandEvent;)V",at=@At("HEAD"),require=1,remap=false)
        private static void input(RenderHandEvent event,CallbackInfo callback){
            if(event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND)
                GuardianThermalHudFeedbackSegment.renderInput(event.getPartialTick(),event.getItemStack());
        }
    }
}
