package com.atlanticpho.destiny2mod.building.door;

import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DoorRegistry {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,"destiny2mod");
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,"destiny2mod");
    private static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"destiny2mod");
    public static final Supplier<DoorBlock> ROOT=BLOCKS.register("cabal_door",DoorBlock::new);
    static final Supplier<DoorPart> PART=BLOCKS.register("cabal_door_part",DoorPart::new);
    public static final Supplier<BlockEntityType<DoorController>> TYPE=TYPES.register("cabal_door",
            ()->BlockEntityType.Builder.of(DoorController::new,ROOT.get()).build(null));
    public static final EnumMap<DoorType,Supplier<DoorKit>> KITS=new EnumMap<>(DoorType.class);
    public static final Supplier<Item> DRIVE=ITEMS.register("cabal_door_drive",()->new Item(new Item.Properties()));
    public static void register(IEventBus bus) {
        for (DoorType kind:DoorType.values()) KITS.put(kind,ITEMS.register(kind.kit(),()->new DoorKit(kind)));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener(DoorRegistry::creative);
    }
    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey()==CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(DRIVE.get());
            KITS.values().forEach(k->event.accept(k.get()));
        }
    }
}
