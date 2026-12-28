package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.FeedbackDaybreakGeometryProbe;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleGeometry",remap=false)
public class FeedbackDaybreakGeometryAssembleProbe {
    @Inject(method="assemble(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRecords$Updated;Ljava/lang/String;IJLjava/lang/Integer;JLjava/util/List;)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleGeometry$Packed;",at=@At("RETURN"))
    private void completed(@Coerce Object actual,String material,int cpuBuffer,long cpuOffset,Integer prepared,long preparedOffset,List<Map<String,float[]>> scope,CallbackInfoReturnable<Object> ci){FeedbackDaybreakGeometryProbe.assembled(actual,material,ci.getReturnValue());}
}
