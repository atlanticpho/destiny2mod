package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.range.RangeService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class RangeStatsMixin {
    @Inject(method="awardStat",at=@At("HEAD"),cancellable=true)
    private void range$noStats(Stat<?> stat,int amount,CallbackInfo ci){if(RangeService.inRange((ServerPlayer)(Object)this))ci.cancel();}
}
