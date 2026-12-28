package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge;
import com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge;
import com.atlanticpho.destiny2mod.client.render.PhotonWeaponMotionPatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Alters only a recognized expanded TAA consumer in memory, before Iris's transform cache. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.transform.TransformPatcher", remap = false)
public abstract class IrisWeaponTemporalSourceMixin {
    @ModifyVariable(method = "patchComposite", at = @At("HEAD"), ordinal = 3, argsOnly = true, require = 0)
    private static String destiny2mod$handTemporalSource(String source) {
        return IrisWeaponTemporalBridge.patchCompositeSource(source);
    }

    @ModifyArgs(method="patchVanilla",at=@At(value="INVOKE",target="Lnet/irisshaders/iris/pipeline/transform/TransformPatcher;transform(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lnet/irisshaders/iris/pipeline/transform/parameter/Parameters;)Ljava/util/Map;"),require=0)
    private static void destiny2mod$ownedMotionPair(Args args) {
        var pair=PhotonWeaponMotionPatch.patch(args.get(1),args.get(2),args.get(3),args.get(4),args.get(5),
                ()->org.lwjgl.opengl.GL.getCapabilities().OpenGL43
                && org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL43.GL_MAX_VERTEX_SHADER_STORAGE_BLOCKS)>0);
        if(pair.patched()){
            args.set(1,pair.vertex());args.set(5,pair.fragment());IrisWeaponMotionBridge.recordPatchedProgram(args.get(0));
        }
    }

    @Inject(method="patchVanilla",at=@At("RETURN"),cancellable=true,require=0)
    private static void destiny2mod$ownedStorageVersion(CallbackInfoReturnable<java.util.Map<Object,String>> cir) {
        var stages=cir.getReturnValue();
        if(stages==null || stages.values().stream().noneMatch(source -> source!=null
            && source.contains(PhotonWeaponMotionPatch.SKIN_BLOCK)
            && source.contains(PhotonWeaponMotionPatch.SKIN_ENABLED)))return;
        var fixed=new java.util.LinkedHashMap<Object,String>();
        stages.forEach((stage,source)->fixed.put(stage,PhotonWeaponMotionPatch.finishStorageStage(source)));
        cir.setReturnValue(fixed);
    }
}
