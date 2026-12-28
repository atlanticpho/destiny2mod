package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.armor.GuardianSlideEvents;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class GuardianSprintStepMixin {
    @Inject(method="maxUpStep",at=@At("RETURN"),cancellable=true)
    private void sprintStep(CallbackInfoReturnable<Float> result) {
        if((Object)this instanceof Player player&&player.isSprinting()&&!player.isShiftKeyDown()
            &&!player.isPassenger()&&!player.isSpectator()&&!player.getAbilities().flying
            &&!GuardianSlideEvents.isSliding(player)&&SyncConfig.SPRINT_STEP_ONE_BLOCK.get())
            result.setReturnValue(Math.max(1f,result.getReturnValue()));
    }
}
