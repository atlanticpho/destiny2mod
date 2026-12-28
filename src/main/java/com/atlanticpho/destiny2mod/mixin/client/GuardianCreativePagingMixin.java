package com.atlanticpho.destiny2mod.mixin.client;
import com.atlanticpho.destiny2mod.client.gui.GuardianCreativeInventoryScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(CreativeModeInventoryScreen.class)
public abstract class GuardianCreativePagingMixin {
    @ModifyArgs(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"))
    private void destiny2mod$pageLabel(Args args){if((Object)this instanceof GuardianCreativeInventoryScreen screen){args.set(2,8+(96-Minecraft.getInstance().font.width((FormattedCharSequence)args.get(1)))/2);args.set(3,-10000);}}
}
