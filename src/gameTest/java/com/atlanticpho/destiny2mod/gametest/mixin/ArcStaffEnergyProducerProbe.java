package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcStaffEnergyPixelObserver;
import com.atlanticpho.destiny2mod.gametest.ArcStaffSurfacePixelObserver;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Actual source Work/particle/CPU -> returned raster geometry identity.
 * Does not call collector, source or renderer a second time. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
public abstract class ArcStaffEnergyProducerProbe {
    @Inject(method="rasters",at=@At("RETURN"),require=1,remap=false)
    private void produced(@Coerce Object work,Integer prepared,CallbackInfoReturnable<List<?>> cir){
        ArcStaffEnergyPixelObserver.produced(work,cir.getReturnValue());
        ArcStaffSurfacePixelObserver.produced(work,cir.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.produced(work,cir.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.produced(work,cir.getReturnValue());com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.produced(work,cir.getReturnValue());com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.produced(work,cir.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.produced(work,cir.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.produced(work,cir.getReturnValue());
        com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.produced(work,cir.getReturnValue());
    }
}
