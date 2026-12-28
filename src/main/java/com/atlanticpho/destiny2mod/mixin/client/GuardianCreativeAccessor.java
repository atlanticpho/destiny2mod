package com.atlanticpho.destiny2mod.mixin.client;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(CreativeModeInventoryScreen.class)
public interface GuardianCreativeAccessor {
    @Accessor("searchBox") EditBox destiny2mod$searchBox();
    @Accessor("selectedTab") static CreativeModeTab destiny2mod$selectedTab(){throw new AssertionError();}
    @Accessor("scrollOffs") float destiny2mod$scroll();
    @Accessor("scrollOffs") void destiny2mod$scroll(float value);
    @Invoker("selectTab") void destiny2mod$selectTab(CreativeModeTab tab);
}
