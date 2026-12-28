package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.world.quarry.QuarryFinish;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MonsterRoomFeature.class)
abstract class QuarryRoomMixin {
    @Inject(method="place",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$reserveCut(FeaturePlaceContext<NoneFeatureConfiguration> context,CallbackInfoReturnable<Boolean> callback) {
        if (context.level() instanceof WorldGenRegion region && QuarryFinish.conflicts(region,context.origin()))
            callback.setReturnValue(false);
    }
}