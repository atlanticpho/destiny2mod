package com.atlanticpho.destiny2mod.gametest.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Development only: records the exact strings passed to GL, without replacing or evaluating them. */
@Mixin(GlStateManager.class)
public abstract class OwnedMotionShaderDumpMixin {
    private static int destiny2mod$dumpIndex;
    @Inject(method="glShaderSource",at=@At("HEAD"))
    private static void destiny2mod$dumpOwnedSource(int shader,List<String> sources,CallbackInfo ci) {
        String directory=System.getProperty("destiny2mod.sourceShaderDump");
        if(directory==null || sources.stream().noneMatch(s->s.contains("d2OwnedSkinPrevious")))return;
        try{
            Path output=Path.of(directory);Files.createDirectories(output);
            String prefix=String.format(java.util.Locale.ROOT,"%03d-shader-%d",++destiny2mod$dumpIndex,shader);
            Files.writeString(output.resolve(prefix+".glsl"),String.join("",sources));
            for(int i=0;i<sources.size();i++)Files.writeString(output.resolve(prefix+"-part-"+i+".glsl"),sources.get(i));
        }catch(java.io.IOException ex){throw new java.io.UncheckedIOException(ex);}
    }
}
