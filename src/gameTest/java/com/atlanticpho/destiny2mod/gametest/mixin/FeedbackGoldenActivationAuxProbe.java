package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.GoldenActivationAuxiliaryObserver;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Three real renderer targets. Receipt deltas are read after the actual
 * calls; none of the hooks samples poses or repeats rendering. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcLightRenderer",remap=false)
public class FeedbackGoldenActivationAuxProbe {
    @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",at=@At("HEAD"))
    private void beforeLight(@Coerce Object prepared,@Coerce Object shared,@Coerce Object targets,boolean legacy,CallbackInfoReturnable<Object> ci){GoldenActivationAuxiliaryObserver.lightBegin(this,prepared);NativeSolarSixFxClientObserver.daybreakLights(this,prepared);}
    @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",at=@At("RETURN"))
    private void afterLight(@Coerce Object prepared,@Coerce Object shared,@Coerce Object targets,boolean legacy,CallbackInfoReturnable<Object> ci){GoldenActivationAuxiliaryObserver.lightEnd(this);NativeSolarSixFxClientObserver.daybreakAuxCompleted(this);}
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback$Pcm",remap=false)
    public static class DaybreakAudio {
        @Inject(method="read(I)Ljava/nio/ByteBuffer;",at=@At("RETURN"))
        private void readReturned(int size,CallbackInfoReturnable<java.nio.ByteBuffer> result){
            NativeSolarSixFxClientObserver.daybreakPcm(this,result.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcScreenRenderer",remap=false)
    public static class Screens {
        @Inject(method="render",at=@At("HEAD"))
        private void beforeScreen(@Coerce Object effects,@Coerce Object frame,@Coerce Object targets,@Coerce Object scene,@Coerce Object distortion,@Coerce Object camera,CallbackInfoReturnable<Object> ci){GoldenActivationAuxiliaryObserver.screenBegin(this,effects);NativeSolarSixFxClientObserver.daybreakScreens(this,effects);}
        @Inject(method="render",at=@At("RETURN"))
        private void afterScreen(@Coerce Object effects,@Coerce Object frame,@Coerce Object targets,@Coerce Object scene,@Coerce Object distortion,@Coerce Object camera,CallbackInfoReturnable<Object> ci){GoldenActivationAuxiliaryObserver.screenEnd(this);NativeSolarSixFxClientObserver.daybreakAuxCompleted(this);}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcFlareRenderer",remap=false)
    public static class Flares {
        @Inject(method="frameRecords",at=@At("HEAD"))
        private void beforeFlare(@Coerce Object camera,float seconds,float exposure,@Coerce Object normal,@Coerce Object query,@Coerce Object auxiliary,List<?> records,CallbackInfo ci){GoldenActivationAuxiliaryObserver.flareBegin(this,records);NativeSolarSixFxClientObserver.daybreakFlare(this,records);}
        @Inject(method="frameRecords",at=@At("RETURN"))
        private void afterFlare(@Coerce Object camera,float seconds,float exposure,@Coerce Object normal,@Coerce Object query,@Coerce Object auxiliary,List<?> records,CallbackInfo ci){GoldenActivationAuxiliaryObserver.flareEnd(this);NativeSolarSixFxClientObserver.daybreakAuxCompleted(this);}
    }

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshRenderer",remap=false)
    public static class Bodies {
        @Inject(method="heldSource",at=@At("RETURN"))
        private void swordMaterial(String model,@Coerce Object pose,java.util.Map<String,float[]> inputs,
                java.util.Map<?,?> additions,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,
                boolean transparent,String name,float[] matrix,boolean firstPerson,CallbackInfoReturnable<Integer> ci){
            com.atlanticpho.destiny2mod.gametest.feedback.NativeDaybreakMotionFeedback.swordSubmitted(
                model,inputs,targets,name,transparent,firstPerson,ci.getReturnValueI());
        }
        private static final String COLOUR="posedSurfaceSource(Lnet/minecraft/world/entity/LivingEntity;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSpace;Ljava/lang/String;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Z)I";
        private static final String VECTOR="posedSurfaceSourceDistortion(Lnet/minecraft/world/entity/LivingEntity;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSpace;Ljava/lang/String;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Ljava/lang/String;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;";
        @Inject(method=COLOUR,at=@At("HEAD"))
        private void colour(net.minecraft.world.entity.LivingEntity actor,@Coerce Object space,String mat,java.util.Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object target,boolean hand,CallbackInfoReturnable<Integer> ci){NativeSolarSixFxClientObserver.daybreakBodyBegin(this,actor,space,mat,7);}
        @Inject(method=COLOUR,at=@At("RETURN"))
        private void colourDone(CallbackInfoReturnable<Integer> ci){NativeSolarSixFxClientObserver.daybreakBodyEnd(this);}
        @Inject(method=VECTOR,at=@At("HEAD"))
        private void vector(net.minecraft.world.entity.LivingEntity actor,@Coerce Object space,String mat,java.util.Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object target,String name,boolean hand,CallbackInfoReturnable<Object> ci){NativeSolarSixFxClientObserver.daybreakBodyBegin(this,actor,space,mat,8);}
        @Inject(method=VECTOR,at=@At("RETURN"))
        private void vectorDone(CallbackInfoReturnable<Object> ci){NativeSolarSixFxClientObserver.daybreakBodyEnd(this);}
    }

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsMcFeedback$Unit",remap=false)
    public static class ActorFeedback {
        @Inject(method="sample(J)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFeedback$Frame;",at=@At("RETURN"))
        private void sampled(long now,CallbackInfoReturnable<Object> ci){NativeSolarSixFxClientObserver.daybreakFeedback(this,now,ci.getReturnValue());}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarWork39Placement",remap=false)
    public static class FlarePlacement {
        @Inject(method="ownedRangeAndForwardAdmitted",at=@At("RETURN"))
        private static void admitted(@Coerce Object view,float[] main,@Coerce Object math,CallbackInfoReturnable<Boolean> ci){
            NativeSolarSixFxClientObserver.daybreakFlarePlacement(view,main,ci.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarOcclusionQueries",remap=false)
    public static class FlareReceipt {
        @Inject(method="visibilityReceipt",at=@At("RETURN"))
        private void result(int index,CallbackInfoReturnable<Object> ci){
            NativeSolarSixFxClientObserver.daybreakQueryReceipt(index,ci.getReturnValue());
        }
    }

}
