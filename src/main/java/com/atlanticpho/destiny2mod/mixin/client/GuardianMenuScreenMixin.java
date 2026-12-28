package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.gui.GuardianMenuSession;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opening skips null exits; the committed setScreen tail covers actual navigation and close. */
@Mixin(Minecraft.class)
public abstract class GuardianMenuScreenMixin {
    @Inject(method="setScreen",at=@At("TAIL"))
    private void destiny2$menuScreen(Screen requested,CallbackInfo ci){GuardianMenuSession.screenChanged(((Minecraft)(Object)this).screen);}
}
