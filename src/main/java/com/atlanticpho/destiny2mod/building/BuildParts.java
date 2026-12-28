package com.atlanticpho.destiny2mod.building;

import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class BuildParts {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "destiny2mod");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "destiny2mod");
    private static final DeferredRegister<AttachmentType<?>> SETTINGS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "destiny2mod");
    static final Supplier<AttachmentType<BuildMode>> MODE = SETTINGS.register("building_mode",
            () -> AttachmentType.builder(() -> BuildMode.DEFAULT).build());
    public static final Supplier<PlateBlock> PLATE = BLOCKS.register("red_armor_plate", () -> new PlateBlock());
    public static final EnumMap<DyeColor,Supplier<WoolLayerBlock>> WOOL = new EnumMap<>(DyeColor.class);

    public static void register(IEventBus bus) {
        com.atlanticpho.destiny2mod.building.door.DoorRegistry.register(bus);
        ITEMS.register("red_armor_plate", () -> new PartItem(PLATE.get()));
        for (DyeColor color : DyeColor.values()) {
            String id = color.getName() + "_wool_layer";
            var block = BLOCKS.register(id, () -> new WoolLayerBlock(color));
            WOOL.put(color, block);
            ITEMS.register(id, () -> new PartItem(block.get()));
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        SETTINGS.register(bus);
        bus.addListener(BuildMode::register);
        bus.addListener(BuildParts::creative);
    }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS)) event.accept(PLATE.get().asItem());
        if (event.getTabKey().equals(CreativeModeTabs.COLORED_BLOCKS))
            WOOL.values().forEach(b -> event.accept(b.get().asItem()));
    }
}
