package com.atlanticpho.destiny2mod.world.vex;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Static patrol objectives, registered by the mod entry point. */
public final class VexDevices {
    private VexDevices() {}
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("destiny2mod");
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "destiny2mod");

    private static BlockBehaviour.Properties fixed() {
        return BlockBehaviour.Properties.of().strength(-1F, 3600000F).noLootTable()
                .pushReaction(PushReaction.BLOCK).noOcclusion();
    }
    public static final DeferredBlock<Conflux> CONFLUX =
            BLOCKS.registerBlock("vex_conflux", Conflux::new, fixed());
    public static final DeferredBlock<Node> NODE =
            BLOCKS.registerBlock("vex_node", Node::new, fixed());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VexConfluxBlockEntity>> CONFLUX_TYPE =
            TYPES.register("vex_conflux", () -> BlockEntityType.Builder.of(VexConfluxBlockEntity::new, CONFLUX.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VexNodeBlockEntity>> NODE_TYPE =
            TYPES.register("vex_node", () -> BlockEntityType.Builder.of(VexNodeBlockEntity::new, NODE.get()).build(null));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        TYPES.register(modBus);
    }

    public static final class Conflux extends BaseEntityBlock {
        private static final MapCodec<Conflux> CODEC = simpleCodec(Conflux::new);
        private Conflux(Properties props) { super(props); }
        @Override protected MapCodec<Conflux> codec() { return CODEC; }
        @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
        @Override public VexConfluxBlockEntity newBlockEntity(BlockPos p, BlockState s) {
            return new VexConfluxBlockEntity(p, s);
        }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level world, BlockPos pos,
                                                             Player player, BlockHitResult hit) {
            if (player.isSpectator()) return InteractionResult.PASS;
            if (world.isClientSide) return InteractionResult.SUCCESS;
            if (world.getBlockEntity(pos) instanceof VexConfluxBlockEntity device && !device.charged()) {
                // Default interaction. Event progress can instead be set by the encounter.
                device.setCharge(100);
            }
            return InteractionResult.CONSUME;
        }
    }

    public static final class Node extends BaseEntityBlock {
        private static final MapCodec<Node> CODEC = simpleCodec(Node::new);
        private Node(Properties props) { super(props); }
        @Override protected MapCodec<Node> codec() { return CODEC; }
        @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
        @Override public VexNodeBlockEntity newBlockEntity(BlockPos p, BlockState s) {
            return new VexNodeBlockEntity(p, s);
        }
        @Override protected void onProjectileHit(Level world, BlockState state, BlockHitResult hit, Projectile shot) {
            if (world instanceof ServerLevel server && shot.getOwner() instanceof Player player)
                VexNodeBlockEntity.tryHit(server, hit.getBlockPos(), player);
        }
    }
}
