package com.atlanticpho.destiny2mod.world.vex;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class VexMasonry {
    private VexMasonry() {}
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("destiny2mod");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("destiny2mod");

    private static BlockBehaviour.Properties properties(String material) {
        var p = BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS);
        if (material.equals("metal") || material.equals("inlay")) p.sound(SoundType.METAL);
        if (material.equals("light")) p.lightLevel(state -> 12);
        return p;
    }

    public static void register(IEventBus bus) {
        for (String material : new String[]{"stone","etched","eroded","core","metal","inlay","light"}) {
            String id = "vex_" + material;
            var full = BLOCKS.register(id, () -> new Block(properties(material)));
            ITEMS.registerSimpleBlockItem(full);
            ITEMS.registerSimpleBlockItem(BLOCKS.register(id+"_slab", () -> new SlabBlock(properties(material))));
            ITEMS.registerSimpleBlockItem(BLOCKS.register(id+"_stairs",
                    () -> new StairBlock(full.get().defaultBlockState(), properties(material))));
            ITEMS.registerSimpleBlockItem(BLOCKS.register(id+"_wall", () -> new WallBlock(properties(material))));
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(VexMasonry::creative);
    }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS))
            ITEMS.getEntries().forEach(item -> event.accept(item.get()));
    }
}
