package com.atlanticpho.destiny2mod.mixin.client;
import com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(AbstractContainerScreen.class)
public abstract class GuardianQuickMoveMixin {
    @Redirect(method={"mouseClicked","mouseReleased"},at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/platform/InputConstants;isKeyDown(JI)Z"))
    private boolean destiny2mod$quickMove(long window,int key){return GuardianMenuKeys.isInventory((Screen)(Object)this)?GuardianMenuKeys.quickMoveDown():InputConstants.isKeyDown(window,key);}
    @Redirect(method="mouseReleased",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hasShiftDown()Z"))
    private boolean destiny2mod$quickMoveAll(){return GuardianMenuKeys.isInventory((Screen)(Object)this)?GuardianMenuKeys.quickMoveDown():Screen.hasShiftDown();}
}
