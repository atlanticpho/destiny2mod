package com.atlanticpho.destiny2mod.world.plasma;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class VexPlasma {
    private VexPlasma() {}
    public static final String MOD_ID = "destiny2mod";
    public static final String ID = "vex_plasma";
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "vex"));

    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, MOD_ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> TYPE = TYPES.register(ID, () ->
            new FluidType(FluidType.Properties.create()
                    .descriptionId("block." + MOD_ID + "." + ID)
                    .canConvertToSource(false).canDrown(false).canHydrate(false).canExtinguish(false)
                    .canSwim(true).supportsBoating(false)
                    .pathType(PathType.DAMAGE_OTHER).adjacentPathType(PathType.DANGER_OTHER)
                    .lightLevel(PlasmaContact.LIGHT)));
    public static final DeferredHolder<Fluid, Source> SOURCE = FLUIDS.register(ID, Source::new);
    public static final DeferredHolder<Fluid, Running> FLOWING = FLUIDS.register("flowing_" + ID, Running::new);
    public static final DeferredBlock<PoolBlock> BLOCK = BLOCKS.registerBlock(ID, PoolBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).noCollission().noOcclusion().replaceable()
                    .strength(100f).noLootTable().liquid().sound(SoundType.EMPTY).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .lightLevel(state -> PlasmaContact.LIGHT));
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<PlasmaContact>> CONTACT =
            ATTACHMENTS.register(ID + "_contact", () -> AttachmentType.builder(PlasmaContact::new).build());

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ATTACHMENTS.register(bus);
    }

    private static BaseFlowingFluid.Properties profile() {
        return new BaseFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK)
                .slopeFindDistance(PlasmaContact.SLOPE).levelDecreasePerBlock(PlasmaContact.DROP)
                .tickRate(PlasmaContact.DELAY).explosionResistance(100f);
    }

    // Guard ordinary spread, including vertical drops. Never overwrite a foreign
    // liquid or a block with its own entity, even when its motion shape is empty.
    private static boolean admissible(BlockState next, FluidState fluid) {
        return !next.hasBlockEntity() && (fluid.isEmpty() ? next.canBeReplaced() : fluid.getType().isSame(SOURCE.get()));
    }

    public static final class Source extends BaseFlowingFluid.Source {
        private Source() { super(profile()); }
        @Override protected boolean canSpreadTo(BlockGetter level, BlockPos from, BlockState state, Direction dir,
                                                BlockPos to, BlockState next, FluidState target, Fluid f) {
            return admissible(next, target) && super.canSpreadTo(level, from, state, dir, to, next, target, f);
        }
    }

    public static final class Running extends BaseFlowingFluid.Flowing {
        private Running() { super(profile()); }
        @Override protected boolean canSpreadTo(BlockGetter level, BlockPos from, BlockState state, Direction dir,
                                                BlockPos to, BlockState next, FluidState target, Fluid f) {
            return admissible(next, target) && super.canSpreadTo(level, from, state, dir, to, next, target, f);
        }
    }

    public static final class PoolBlock extends LiquidBlock {
        private PoolBlock(BlockBehaviour.Properties props) { super(SOURCE.get(), props); }

        // There is no bucket item for this fluid. Vanilla pickup would otherwise
        // erase the source before returning the empty stack.
        @Override public ItemStack pickupBlock(Player who, LevelAccessor level, BlockPos pos, BlockState state) {
            return ItemStack.EMPTY;
        }

        @Override protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (!(level instanceof ServerLevel) || !(entity instanceof LivingEntity living)
                    || !living.isAlive() || living.isSpectator() || living.getType().is(IMMUNE)
                    || living instanceof Player player && player.isCreative()) return;
            var box = living.getBoundingBox();
            if (!PlasmaContact.touches(box.minY, box.maxY, pos.getY(), state.getFluidState().getHeight(level, pos))) return;
            if (living.getData(CONTACT).tryPulse(living.tickCount))
                living.hurt(level.damageSources().magic(), PlasmaContact.DAMAGE);
        }
    }
}

