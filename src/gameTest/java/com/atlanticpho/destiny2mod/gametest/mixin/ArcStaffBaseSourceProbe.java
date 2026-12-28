package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcStaffSurfacePixelObserver;
import java.util.Map;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Passive actual accepted Held -> sourceModel call scope. No helper invokes
 * the renderer, source sampler, frame collector or actual submission again. */
@Pseudo
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcStaffHeldSource",remap=false)
public abstract class ArcStaffBaseSourceProbe {
    @Inject(method="render",at=@At("HEAD"),require=1,remap=false)
    private static void begin(@Coerce Object held,@Coerce Object space,@Coerce Object meshes,@Coerce Object shared,
            @Coerce Object targets,@Coerce Object scene,boolean transparent,CallbackInfo ci){ArcStaffSurfacePixelObserver.heldBegin(held,transparent);}
    @Inject(method="render",at=@At("RETURN"),require=1,remap=false)
    private static void end(CallbackInfo ci){ArcStaffSurfacePixelObserver.heldEnd();}

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshRenderer",remap=false)
    public abstract static class Model {
        private static final String SOURCE_MODEL="sourceModel(Ljava/lang/String;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarWork33$Pose;Ljava/util/Map;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;ZLjava/lang/String;[FZLjava/util/Set;Lcom/atlanticpho/destiny2mod/client/render/NativeHunterGoldenPalette;FLjava/util/Map;)I";
        @Inject(method=SOURCE_MODEL,at=@At("HEAD"),require=1,remap=false)
        private void begin(String model,@Coerce Object pose,Map<?,?> inputs,Map<?,?> additions,@Coerce Object shared,
                @Coerce Object targets,@Coerce Object scene,boolean transparent,String name,float[] matrix,boolean firstPerson,
                Set<?> admitted,@Coerce Object golden,float sourceTime,Map<?,?> replacements,
                CallbackInfoReturnable<Integer> cir){ArcStaffSurfacePixelObserver.modelBegin(this,model,shared,targets,transparent,matrix,firstPerson);}
        @Inject(method=SOURCE_MODEL,at=@At("RETURN"),require=1,remap=false)
        private void end(CallbackInfoReturnable<Integer> cir){ArcStaffSurfacePixelObserver.modelEnd(cir.getReturnValueI());}
    }
}
