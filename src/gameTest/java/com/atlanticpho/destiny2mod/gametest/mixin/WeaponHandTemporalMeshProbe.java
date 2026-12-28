package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh;
import com.atlanticpho.destiny2mod.gametest.WeaponHandTemporalWitness;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=BedrockPolyMesh.class,remap=false)
public abstract class WeaponHandTemporalMeshProbe {
    @Inject(method="compile",at=@At("HEAD"),require=1) private void source(CallbackInfo ci) { WeaponHandTemporalWitness.sourceMesh(); }
    @Mixin(value=com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.class,remap=false)
    public abstract static class Batch {
        @Inject(method="defer",at=@At("RETURN"),require=1) private static void defer(CallbackInfo ci) { WeaponHandTemporalWitness.deferQueued(); }
        @Inject(method="flushModel",at=@At("HEAD"),require=1) private static void flush(RenderType type,CallbackInfo ci) { WeaponHandTemporalWitness.flushStart(type); }
        @Inject(method="flushModel",at=@At("RETURN"),require=1) private static void end(CallbackInfo ci) { WeaponHandTemporalWitness.flushEnd(); }
    }
}
