package com.atlanticpho.destiny2mod.gametest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Use the actual vanilla wide renderer in this fixture only. */
@Mixin(AbstractClientPlayer.class)
public abstract class CollectionSmokeSkin {
    @Inject(method="getSkin", at=@At("HEAD"), cancellable=true)
    private void collectionSmoke$skin(CallbackInfoReturnable<PlayerSkin> result) {
        if ((Object)this == Minecraft.getInstance().player
                && com.atlanticpho.destiny2mod.gametest.CollectionBatchSmoke.wideArms) {
            result.setReturnValue(DefaultPlayerSkin.get(new java.util.UUID(0,9)));
        }
    }
}
