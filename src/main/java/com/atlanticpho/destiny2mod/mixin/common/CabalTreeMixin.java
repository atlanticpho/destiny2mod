package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.world.quarry.QuarryFinish;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TreeFeature.class)
abstract class CabalTreeMixin {
    // Reject only trunk origins inside the local earthworks. Preventing the tree here
    // avoids cutting its trunk out from under a crown written into another chunk.
    @Inject(method="place",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$siteTree(FeaturePlaceContext<TreeConfiguration> context,CallbackInfoReturnable<Boolean> callback) {
        if (context.level() instanceof WorldGenRegion region && QuarryFinish.reservedTree(region,context.origin()))
            callback.setReturnValue(false);
    }
}
