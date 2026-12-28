package com.atlanticpho.destiny2mod.mixin.client;
import com.atlanticpho.destiny2mod.client.gui.GuardianBackpacks;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler",remap=false)
public abstract class SophisticatedShortcutMixin {
    @Inject(method="sendBackpackOpenOrCloseMessage",at=@At("HEAD"),cancellable=true)
    private static void destiny2mod$inventory(CallbackInfoReturnable<Boolean> ci){if(GuardianBackpacks.openFromShortcut())ci.setReturnValue(true);}
}
