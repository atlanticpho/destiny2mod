package com.atlanticpho.destiny2mod.mixin.client;

import java.util.Collection;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreativeModeTab.class)
public interface CreativeTabContentsAccess {
    @Accessor("displayItems") Collection<ItemStack> destiny2$items();
    @Accessor("displayItems") void destiny2$items(Collection<ItemStack> value);
    @Accessor("displayItemsSearchTab") Set<ItemStack> destiny2$search();
    @Accessor("displayItemsSearchTab") void destiny2$search(Set<ItemStack> value);
}
