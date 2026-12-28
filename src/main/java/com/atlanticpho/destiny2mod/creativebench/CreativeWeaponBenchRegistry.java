package com.atlanticpho.destiny2mod.creativebench;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A separate creative tool; ordinary workshop permissions and economy stay independent. */
public final class CreativeWeaponBenchRegistry {
    private CreativeWeaponBenchRegistry() {}
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,Destiny2Mod.MODID);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,Destiny2Mod.MODID);
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,Destiny2Mod.MODID);
    public static final DeferredHolder<Block,CreativeWeaponBenchBlock> BLOCK=BLOCKS.register("creative_weapon_bench",CreativeWeaponBenchBlock::new);
    public static final DeferredHolder<Item,CreativeWeaponBenchItem> ITEM=ITEMS.register("creative_weapon_bench",()->new CreativeWeaponBenchItem(BLOCK.get()));
    public static final DeferredHolder<MenuType<?>,MenuType<CreativeWeaponBenchMenu>> MENU=MENUS.register("creative_weapon_bench",
        ()->new MenuType<>(CreativeWeaponBenchMenu::new,FeatureFlags.VANILLA_SET));
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);MENUS.register(bus);}
}
