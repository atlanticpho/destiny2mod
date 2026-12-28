package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppress only vanilla's mount-key prompt for the Sparrow; preserve other actionbar messages. */
@Mixin(Gui.class)
public abstract class SparrowMountHintMixin {
    @Inject(method="setOverlayMessage",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$mountHint(Component message,boolean animateColor,CallbackInfo ci){
        var player=Minecraft.getInstance().player;
        if(player!=null&&player.getVehicle() instanceof SparrowEntity
                &&message.getContents() instanceof TranslatableContents text&&text.getKey().equals("mount.onboard"))ci.cancel();
    }
}
