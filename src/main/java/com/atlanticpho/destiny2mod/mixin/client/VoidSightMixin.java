package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.ability.VoidStatusEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class VoidSightMixin {
    @Inject(method="shouldEntityAppearGlowing",at=@At("RETURN"),cancellable=true)
    private void destiny2mod$trueSight(Entity entity,CallbackInfoReturnable<Boolean> result){
        if(result.getReturnValue()||!(entity instanceof Mob||entity instanceof Player))return;
        var viewer=Minecraft.getInstance().player;
        if(viewer!=null&&viewer.isAlive()&&!viewer.isSpectator()&&entity.isAlive()
            &&com.atlanticpho.destiny2mod.client.VoidPriority.marked(entity)){
            result.setReturnValue(true);return;
        }
        if(viewer!=null&&viewer!=entity&&viewer.isAlive()&&!viewer.isSpectator()&&viewer.hasEffect(VoidStatusEffects.SIGHT)
            &&viewer.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY)&&entity.isAlive()&&!entity.isSpectator()
            &&viewer.distanceToSqr(entity)<=24*24&&!viewer.isAlliedTo(entity)
            &&(!(entity instanceof Player other)||viewer.canHarmPlayer(other)))result.setReturnValue(true);
    }
}
