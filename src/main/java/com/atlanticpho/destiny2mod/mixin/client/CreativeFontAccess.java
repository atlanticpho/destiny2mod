package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Font.class)
public interface CreativeFontAccess {
    @Invoker("getFontSet") FontSet destiny2$fontSet(ResourceLocation font);
}
