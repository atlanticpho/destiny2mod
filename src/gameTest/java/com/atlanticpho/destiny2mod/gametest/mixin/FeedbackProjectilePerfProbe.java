package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianProjectileFeedbackSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=NativeProjectileEffects.class,remap=false)
public abstract class FeedbackProjectilePerfProbe {
    @Inject(method="render",at=@At("HEAD"),require=1)
    private static void feedbackBegin(CallbackInfo ignored){GuardianProjectileFeedbackSegment.renderBegin();}
    @Inject(method="render",at=@At("RETURN"),require=1)
    private static void feedbackEnd(CallbackInfo ignored){GuardianProjectileFeedbackSegment.renderEnd();}
    /** Call the real gate exactly once and retain its result unchanged. The
     * local is its actual pre-angular visibility, not a reconstructed age gate. */
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/ProjectileVisualGeometry;angularFade(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;FF)F"),require=1)
    private static float feedbackAngular(Vec3 eye,Vec3 point,Vec3 axis,float start,float span,Operation<Float> original,
                                        @Local NativeProjectileEffects.Layer layer,@Local(name="visible") float visible){
        float returned=original.call(eye,point,axis,start,span);
        GuardianProjectileFeedbackSegment.angularFade(layer,eye,point,axis,start,span,visible,returned);
        return returned;
    }
}
