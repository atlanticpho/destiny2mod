package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcNativePixelObserver;
import com.atlanticpho.destiny2mod.gametest.ArcStaffEnergyPixelObserver;
import com.atlanticpho.destiny2mod.gametest.ArcStaffSurfacePixelObserver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
public abstract class ArcNativeParticlePixelProbe {
    @Inject(method="draw",at=@At("HEAD"),require=1,remap=false)
    private void begin(@Coerce Object draw,CallbackInfo ci){ArcNativePixelObserver.begin(draw);ArcStaffEnergyPixelObserver.begin(draw);ArcStaffSurfacePixelObserver.particleBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelBegin(draw);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelBegin(draw);}
    @Inject(method="draw",at=@At("RETURN"),require=1,remap=false)
    private void end(@Coerce Object draw,CallbackInfo ci){ArcNativePixelObserver.end();ArcStaffEnergyPixelObserver.end();ArcStaffSurfacePixelObserver.particleEnd();com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelEnd();com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelEnd();com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelEnd();com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelEnd();com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelEnd();com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelEnd();com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelEnd();}

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMaterialGl",remap=false)
    public static class Device {
        @WrapOperation(method="drawArrays",at=@At(value="INVOKE",target="Lorg/lwjgl/opengl/GL31;glDrawArraysInstanced(IIII)V",remap=false),require=1,remap=false)
        private void arrays(int mode,int first,int count,int instances,Operation<Void> original){
            var before=ArcNativePixelObserver.before(this,false,mode,first,count,0,0,0,instances);
            var staff=ArcStaffEnergyPixelObserver.before(this,false,mode,first,count,0,0,0,instances);
            var flash=com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var lightning=com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var arcbolt=com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var pulse=com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var thunder=com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var fists=com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var hands=com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelBefore(this,false,mode,first,count,0,0,0,instances);
            var surface=ArcStaffSurfacePixelObserver.before(this,false,mode,first,count,0,0,0,instances);
            long glStarted=System.nanoTime();try{original.call(mode,first,count,instances);}catch(Throwable failure){ArcNativePixelObserver.discard(before);ArcStaffEnergyPixelObserver.discard(staff);ArcStaffSurfacePixelObserver.discard(surface);com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelDiscard(flash);com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelDiscard(lightning);com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelDiscard(arcbolt);com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelDiscard(pulse);com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelDiscard(thunder);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelDiscard(fists);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelDiscard(hands);throw failure;}
            ArcNativePixelObserver.originalReturned(before,System.nanoTime()-glStarted);
            ArcStaffSurfacePixelObserver.originalReturned(surface,System.nanoTime()-glStarted);
            ArcNativePixelObserver.after(before);ArcStaffEnergyPixelObserver.after(staff);ArcStaffSurfacePixelObserver.after(surface);com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelAfter(flash);com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelAfter(lightning);com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelAfter(arcbolt);com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelAfter(pulse);com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelAfter(thunder);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelAfter(fists);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelAfter(hands);
        }
        @WrapOperation(method="drawOriginalIndexed",at=@At(value="INVOKE",target="Lorg/lwjgl/opengl/GL32;glDrawElementsInstancedBaseVertex(IIIJII)V",remap=false),require=1,remap=false)
        private void indexed(int mode,int count,int type,long offset,int instances,int base,Operation<Void> original){
            var before=ArcNativePixelObserver.before(this,true,mode,0,count,type,offset,base,instances);
            var staff=ArcStaffEnergyPixelObserver.before(this,true,mode,0,count,type,offset,base,instances);
            var flash=com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var lightning=com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var arcbolt=com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var pulse=com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var thunder=com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var fists=com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var hands=com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelBefore(this,true,mode,0,count,type,offset,base,instances);
            var surface=ArcStaffSurfacePixelObserver.before(this,true,mode,0,count,type,offset,base,instances);
            long glStarted=System.nanoTime();try{original.call(mode,count,type,offset,instances,base);}catch(Throwable failure){ArcNativePixelObserver.discard(before);ArcStaffEnergyPixelObserver.discard(staff);ArcStaffSurfacePixelObserver.discard(surface);com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelDiscard(flash);com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelDiscard(lightning);com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelDiscard(arcbolt);com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelDiscard(pulse);com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelDiscard(thunder);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelDiscard(fists);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelDiscard(hands);throw failure;}
            ArcNativePixelObserver.originalReturned(before,System.nanoTime()-glStarted);
            ArcStaffSurfacePixelObserver.originalReturned(surface,System.nanoTime()-glStarted);
            ArcNativePixelObserver.after(before);ArcStaffEnergyPixelObserver.after(staff);ArcStaffSurfacePixelObserver.after(surface);com.atlanticpho.destiny2mod.gametest.ArcNativeFlashbangClientSegment.pixelAfter(flash);com.atlanticpho.destiny2mod.gametest.ArcNativeLightningClientSegment.pixelAfter(lightning);com.atlanticpho.destiny2mod.gametest.ArcNativeArcboltClientSegment.pixelAfter(arcbolt);com.atlanticpho.destiny2mod.gametest.ArcNativePulseClientSegment.pixelAfter(pulse);com.atlanticpho.destiny2mod.gametest.ArcNativeThundercrashStartObserver.pixelAfter(thunder);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.pixelAfter(fists);com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.pixelAfter(hands);
        }
    }
}
