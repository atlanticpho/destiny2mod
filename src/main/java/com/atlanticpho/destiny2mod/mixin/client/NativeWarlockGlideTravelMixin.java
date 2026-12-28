package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.NativeWarlockGlideClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The accepted native glide command replaces this local player's travel step,
 * including vanilla acceleration, gravity and drag. Other entities are untouched. */
@Mixin(LivingEntity.class)
public abstract class NativeWarlockGlideTravelMixin {
    @Inject(method="travel(Lnet/minecraft/world/phys/Vec3;)V",at=@At("HEAD"),cancellable=true)
    private void destiny2$nativeWarlockGlide(Vec3 input,CallbackInfo callback){
        if((Object)this instanceof LocalPlayer player&&NativeWarlockGlideClient.travel(player))callback.cancel();
    }
}
