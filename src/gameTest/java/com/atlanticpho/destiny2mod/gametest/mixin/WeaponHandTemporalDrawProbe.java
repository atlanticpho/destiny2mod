package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.WeaponHandTemporalWitness;
import com.mojang.blaze3d.vertex.VertexBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(VertexBuffer.class)
public abstract class WeaponHandTemporalDrawProbe {
    @Inject(method="draw",at=@At("HEAD"),require=1)
    private void actualDraw(CallbackInfo ci) { WeaponHandTemporalWitness.actualDraw(); }
}
