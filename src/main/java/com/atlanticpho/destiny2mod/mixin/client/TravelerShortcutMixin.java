package com.atlanticpho.destiny2mod.mixin.client;
import com.atlanticpho.destiny2mod.client.gui.GuardianBackpacks;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Pseudo @Mixin(targets="com.tiviacz.travelersbackpack.handlers.NeoForgeClientEventHandler",remap=false)
public abstract class TravelerShortcutMixin {
    @Redirect(method="clientTickEvent",at=@At(value="INVOKE",target="Lnet/minecraft/client/KeyMapping;consumeClick()Z",remap=true))
    private static boolean destiny2mod$inventory(KeyMapping binding){
        boolean clicked=binding.consumeClick();
        if(clicked&&binding.getName().equals("key.travelersbackpack.inventory")&&GuardianBackpacks.openFromShortcut())return false;
        return clicked;
    }
}
