package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.LensProgramSources;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.Program;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Program.class)
public abstract class LensProgramImportsMixin {
    @WrapOperation(method = "compileShaderInternal", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/preprocessor/GlslPreprocessor;process(Ljava/lang/String;)Ljava/util/List;"))
    private static List<String> destiny2mod$expandLensImports(GlslPreprocessor processor, String source,
            Operation<List<String>> original) {
        return LensProgramSources.process(processor, source, () -> original.call(processor, source));
    }
}
