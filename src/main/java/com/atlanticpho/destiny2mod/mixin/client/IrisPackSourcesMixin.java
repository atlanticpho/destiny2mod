package com.atlanticpho.destiny2mod.mixin.client;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.function.Function;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Iris can resolve both the default set and a named dimension to the
 * same AbsolutePackPath. The include graph and macros belong to this pack.
 * Share only its successful, immutable sources, never ProgramSet or GL state. */
@Pseudo
@Mixin(targets="net.irisshaders.iris.shaderpack.ShaderPack",remap=false)
abstract class IrisPackSourcesMixin {
    @Unique private Function<Object,String> destiny2mod$sources;

    @ModifyArg(method={"<init>(Ljava/nio/file/Path;Ljava/util/Map;Lcom/google/common/collect/ImmutableList;Z)V",
            "lambda$getProgramSet$16"},index=1,require=0,
            at=@At(value="INVOKE",target="Lnet/irisshaders/iris/shaderpack/programs/ProgramSet;<init>("
                    +"Lnet/irisshaders/iris/shaderpack/include/AbsolutePackPath;Ljava/util/function/Function;"
                    +"Lnet/irisshaders/iris/shaderpack/properties/ShaderProperties;"
                    +"Lnet/irisshaders/iris/shaderpack/ShaderPack;)V"))
    private synchronized Function<Object,String> destiny2mod$perPack(Function<Object,String> original){
        if(destiny2mod$sources==null){
            Map<Object,String> sources=new ConcurrentHashMap<>();
            destiny2mod$sources=path->sources.computeIfAbsent(path,original);
        }
        return destiny2mod$sources;
    }

    // This is only the include concatenation. Iris still performs its normal
    // line handling, preprocessing, validation and dimension-specific patches.
    @ModifyExpressionValue(method="lambda$new$8",require=0,at=@At(value="NEW",target="java/lang/StringBuilder"))
    private static StringBuilder destiny2mod$expandOnce(StringBuilder text,@Local ImmutableList<String> lines){
        int chars=lines.size();
        for(int i=0;i<lines.size();i++)chars=Math.addExact(chars,lines.get(i).length());
        text.ensureCapacity(chars);
        return text;
    }
}
