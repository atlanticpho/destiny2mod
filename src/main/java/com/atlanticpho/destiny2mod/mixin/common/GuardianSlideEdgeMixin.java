package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.armor.GuardianSlideEvents;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class GuardianSlideEdgeMixin {
    @Inject(method="maybeBackOffFromEdge",at=@At("HEAD"),cancellable=true)
    private void allowSlideOffEdge(Vec3 movement, MoverType type, CallbackInfoReturnable<Vec3> result) {
        if(com.atlanticpho.destiny2mod.config.sync.SyncConfig.SLIDE_OFF_EDGES.get()
            &&GuardianSlideEvents.isSliding((Player)(Object)this))result.setReturnValue(movement);
    }
}
