package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.range.RangeService;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Block criteria BEFORE any partial advancement progress, rewards or listeners are changed. */
@Mixin(PlayerAdvancements.class)
public abstract class RangeAdvancementMixin {
    @Shadow private ServerPlayer player;
    @Inject(method="award",at=@At("HEAD"),cancellable=true)
    private void range$noProgress(AdvancementHolder advancement,String criterion,CallbackInfoReturnable<Boolean> ci){if(RangeService.inRange(player))ci.setReturnValue(false);}
}
