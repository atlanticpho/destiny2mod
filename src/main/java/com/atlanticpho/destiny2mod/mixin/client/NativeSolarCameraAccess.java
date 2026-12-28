package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Applies only the accepted Solar presentation offset to this rendered camera. */
@Mixin(Camera.class)
public interface NativeSolarCameraAccess {
    @Invoker("setPosition")
    void destiny2mod$solarSetPosition(double x,double y,double z);
}
