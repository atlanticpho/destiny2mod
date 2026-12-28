package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr;
import com.atlanticpho.destiny2mod.gametest.SourceDyePbrWitness;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Test-only real entry/exit observation; no production timing/readback path. */
@Mixin(value=NativeDynamicDyePbr.class,remap=false)
public abstract class SourceDyePbrProducerProbe {
    @Inject(method="update(Lnet/minecraft/resources/ResourceLocation;Lcom/atlanticpho/destiny2mod/client/render/NativeGearViewColor$InputSnapshot;)V",at=@At("HEAD"),require=1)
    private static void before(ResourceLocation color,com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.InputSnapshot inputs,CallbackInfo ci){SourceDyePbrWitness.before(color);}
    @Inject(method="update(Lnet/minecraft/resources/ResourceLocation;Lcom/atlanticpho/destiny2mod/client/render/NativeGearViewColor$InputSnapshot;)V",at=@At("RETURN"),require=1)
    private static void after(ResourceLocation color,com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.InputSnapshot inputs,CallbackInfo ci){SourceDyePbrWitness.after(color);}
}
