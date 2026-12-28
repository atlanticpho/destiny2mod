package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads the real D40D bindings after state selection, immediately before its
 * one original draw. It neither redirects nor repeats that draw. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcSourcePass",remap=false)
public class FeedbackSolarSixMrtProbe {
    @Inject(method="drawOriginal",at=@At(value="INVOKE",
        target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMaterialGl;drawArrays(ILcom/atlanticpho/destiny2mod/client/render/NativeSolarMaterialGl$Framebuffer;IIII)V"))
    private void beforeOriginalDraw(String material,@Coerce Object frame,@Coerce Object targets,
            @Coerce Object output,Map<String,float[]> scalarInputs,Map<String,Object> resourceInputs,
            int sourcePassDefaults,int sourcePassOverride,int originalGlTopology,int originalVertexCount,CallbackInfo ci) {
        NativeSolarSixFxClientObserver.mrtBeforeDraw(material,output,scalarInputs,resourceInputs);
    }
}
