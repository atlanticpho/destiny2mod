package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.world.quarry.QuarryFinish;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkStatusTasks.class)
abstract class QuarryLightingMixin {
    // LIGHT is the first generation step that requires INITIALIZE_LIGHT on all eight neighbours.
    @Inject(method="light",at=@At("HEAD"))
    private static void destiny2mod$finishQuarry(WorldGenContext context,ChunkStep step,
            StaticCache2D<GenerationChunkHolder> cache,ChunkAccess chunk,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> callback) {
        QuarryFinish.finish(chunk);
    }
}