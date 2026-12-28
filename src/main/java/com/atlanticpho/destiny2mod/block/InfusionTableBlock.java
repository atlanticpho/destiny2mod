package com.atlanticpho.destiny2mod.block;

import com.atlanticpho.destiny2mod.menu.InfusionMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 灌注台方块（整合设计方案 Phase 4）。
 * 右键打开灌注界面。无 BlockEntity，直接通过 SimpleMenuProvider 打开容器。
 */
public class InfusionTableBlock extends Block {
    public InfusionTableBlock() {
        super(Properties.of().strength(2.5f));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new InfusionMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                Component.translatable("container.destiny2mod.infusion")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
