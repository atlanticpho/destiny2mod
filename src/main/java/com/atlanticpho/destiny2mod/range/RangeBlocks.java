package com.atlanticpho.destiny2mod.range;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Reviewed 32px cube kit. Original IDs remain valid for old saves. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class RangeBlocks {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,"destiny2mod");
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,"destiny2mod");
    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"destiny2mod");
    public static final Map<String,Supplier<Block>> ALL=new LinkedHashMap<>();
    public static final Supplier<Block> METAL=add("range_metal",()->new RangeSurfaceBlock(props()));
    public static final Supplier<Block> WALL=add("range_wall",()->new RangeSurfaceBlock(props()));
    public static final Supplier<Block> SLAB=add("range_metal_slab",()->new SlabBlock(props()));
    public static final Supplier<Block> STAIRS=add("range_metal_stairs",()->new StairBlock(METAL.get().defaultBlockState(),props()));
    public static final Supplier<Block> LIGHT=decor("range_light","lamp",15);
    public static final Supplier<Block> GRATE=decor("range_grate","grate",0);
    public static final Supplier<Block> HAZARD=decor("range_hazard","hazard",0);
    public static final Supplier<Block> TRUSS=decor("range_truss","truss",0);
    public static final Supplier<Block> TRACK=decor("range_track","track",0);
    public static final Supplier<Block> TRACK_CORNER=decor("range_track_corner","track_corner",0);
    public static final Supplier<Block> TRACK_DIAGONAL=decor("range_track_diagonal","track_diagonal",0);
    public static final Supplier<Block> TRACK_FORK=decor("range_track_fork","track_fork",0);
    public static final Supplier<Block> TRACK_FORK_LEFT=decor("range_track_fork_left","track_fork_left",0);
    public static final Supplier<Block> TRACK_BEND=decor("range_track_bend","track_bend",0);
    public static final Supplier<Block> TRACK_BEND_LEFT=decor("range_track_bend_left","track_bend_left",0);
    public static final Supplier<Block> JOINT=decor("range_truss_joint","truss_joint",0);
    public static final Supplier<Block> BRACKET=decor("range_bracket","bracket",0);
    public static final Supplier<Block> TRUSS_BRACKET=decor("range_truss_bracket","truss_bracket",0);
    public static final Supplier<Block> COLUMN=decor("range_column","column",0);
    public static final Supplier<Block> EQUIPMENT=add("range_equipment",()->new RangeAssemblyBlock(detail()));
    public static final Supplier<Block> CONDUIT=decor("range_conduit","conduit",0);
    public static final Supplier<Block> HANGER=decor("range_hanger","hanger",0);
    public static final Supplier<Block> CRATE=decor("range_crate","crate",0);
    public static final Supplier<Block> CASE=decor("range_framed_case","framed_case",0);
    public static final Supplier<Block> SLOPE=decor("range_rail_slope","rail_slope",0);
    public static final Supplier<Block> RAIL_STAIRS=add("range_rail_stairs",()->new RangeStairRailBlock(detail()));
    public static final Supplier<Block> BEAM=add("range_ibeam",()->new RotatedPillarBlock(detail()) {
        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){return RangeShapes.get("ibeam_"+s.getValue(AXIS).getName(),0);}
    });
    public static final Supplier<Block> RAIL=add("range_rail",()->new RangeRailBlock(detail()));
    public static final Supplier<Block> GATE=add("range_gate",()->new FenceGateBlock(WoodType.OAK,detail()));
    public static final Supplier<Block> CONSOLE=fixture("range_console","terminal",0);
    public static final Supplier<Block> PANEL=fixture("range_damage_panel","damage_board",1);
    public static final Supplier<Block> PAD=fixture("range_spawn_pad","spawn_projector",2);
    public static final Supplier<Block> RALLY=fixture("range_rally","rally_banner",3);
    public static final Supplier<Block> EXIT=fixture("range_exit","return_beacon",4);
    public static final Supplier<Block> DISTANCE=fixture("range_distance_marker","distance_marker",5);
    public static final Supplier<net.minecraft.world.level.block.entity.BlockEntityType<RangeBoardEntity>> BOARD_ENTITY=ENTITIES.register("range_board",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(RangeBoardEntity::new,PANEL.get(),DISTANCE.get()).build(null));
    public static final Supplier<Block> PART=BLOCKS.register("range_fixture_part",()->new RangeFixtureBlock.Part(detail()));
    private static BlockBehaviour.Properties props(){return BlockBehaviour.Properties.of().strength(5,1200).sound(SoundType.METAL);}
    private static BlockBehaviour.Properties detail(){return props().noOcclusion().isViewBlocking((s,l,p)->false).isSuffocating((s,l,p)->false);}
    private static Supplier<Block> decor(String id,String model,int light){return add(id,()->new RangeModelBlock(model,detail().lightLevel(s->light)));}
    private static Supplier<Block> fixture(String id,String model,int kind){return add(id,()->new RangeFixtureBlock(model,kind,detail()));}
    private static Supplier<Block> add(String id,Supplier<Block> factory){var b=BLOCKS.register(id,factory);ALL.put(id,b);ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));return b;}
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);}
    // Prepare the bundled layout once after block registration, before any server tick.
    @net.neoforged.bus.api.SubscribeEvent
    public static void prepareLayout(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) {
        RangeArchitecture.prepareLayout();
    }

    @net.neoforged.bus.api.SubscribeEvent public static void creative(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e){if(e.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS))ALL.values().forEach(b->e.accept(b.get().asItem()));}
    private RangeBlocks(){}
}
