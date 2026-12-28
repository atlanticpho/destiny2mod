package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.gui.GunHud;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianThermalHudFeedbackSegment;
import com.atlanticpho.destiny2mod.client.render.SourceHudReticleRenderer;
import com.atlanticpho.destiny2mod.client.event.RenderCrosshairEvent;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** This overload has exactly one blit and no early return. RETURN therefore
 * observes the actual native-icon draw branch, not the selector lookup. */
@Mixin(value=GunHud.class,remap=false)
public abstract class FeedbackNativeHudProbe {
    @Inject(method="sourceIcon(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/gui/NativeWeaponHudIcons$Icon;IIIZ)V",at=@At("RETURN"),require=1,remap=false)
    private static void drawn(GuiGraphics graphics,@Coerce Object icon,int x,int y,int height,boolean selected,CallbackInfo ignored){
        GuardianThermalHudFeedbackSegment.hud(icon,selected);
    }

    /** Observes the existing source evaluation and completed primitive uploads;
     * never evaluates the program or advances an animation a second time. */
    @Mixin(value=SourceHudReticleRenderer.class,remap=false)
    public abstract static class Reticle {
        @Inject(method="draw(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;FFLcom/atlanticpho/destiny2mod/client/render/SourceHudReticleRenderer$Submitted;)V",at=@At("HEAD"),require=1,remap=false)
        private static void begin(GuiGraphics graphics,ReticleProgram program,float bloom,float fov,@Coerce Object receipt,CallbackInfo ignored){
            GuardianThermalHudFeedbackSegment.reticleBegin(graphics,program,bloom,fov);
        }
        @WrapOperation(method="draw(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;FFLcom/atlanticpho/destiny2mod/client/render/SourceHudReticleRenderer$Submitted;)V",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;evaluate(FFF)[F",remap=false),require=1,remap=false)
        private static float[] evaluated(ReticleProgram program,float height,float bloom,float fov,Operation<float[]> original){
            float[] values=original.call(program,height,bloom,fov);
            GuardianThermalHudFeedbackSegment.reticleEvaluated(values);return values;
        }
        @Inject(method="line(Lorg/joml/Matrix4f;FFFFFI)Z",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V",shift=At.Shift.AFTER,remap=false),require=1,remap=false)
        private static void lineSubmitted(CallbackInfoReturnable<Boolean> ignored){GuardianThermalHudFeedbackSegment.reticleSubmitted();}
        @Inject(method="radial",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V",shift=At.Shift.AFTER,remap=false),require=1,remap=false)
        private static void radialSubmitted(CallbackInfo ignored){GuardianThermalHudFeedbackSegment.reticleSubmitted();}
        @Inject(method="draw(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;FFLcom/atlanticpho/destiny2mod/client/render/SourceHudReticleRenderer$Submitted;)V",at=@At("RETURN"),require=1,remap=false)
        private static void end(CallbackInfo ignored){GuardianThermalHudFeedbackSegment.reticleEnd();}
    }

    @Mixin(value=RenderCrosshairEvent.class,remap=false)
    public abstract static class LegacyReticle {
        /** Hip branch has one unconditional blit before RETURN. An ADS attempt
         * can skip it, so it must not be counted by this observer. */
        @Inject(method="renderCrosshair",at=@At("RETURN"),require=1,remap=false)
        private static void drawn(GuiGraphics graphics,ResourceLocation texture,boolean followSight,CallbackInfo ignored){
            if(!followSight)GuardianThermalHudFeedbackSegment.legacyHipReticle(graphics,texture);
        }
    }
}
