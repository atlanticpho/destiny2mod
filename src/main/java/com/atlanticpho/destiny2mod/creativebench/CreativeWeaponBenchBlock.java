package com.atlanticpho.destiny2mod.creativebench;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CreativeWeaponBenchBlock extends Block {
    public CreativeWeaponBenchBlock(){super(Properties.of().strength(2.5f).noOcclusion());}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!player.isCreative()||player.isSpectator()){
            if(!level.isClientSide)player.displayClientMessage(Component.translatable("creative_bench.destiny2mod.creative_only"),true);
            return InteractionResult.FAIL;
        }
        if(!level.isClientSide)player.openMenu(new SimpleMenuProvider(
            (id,inv,p)->new CreativeWeaponBenchMenu(id,inv,pos.immutable()),Component.translatable("container.destiny2mod.creative_weapon_bench")));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
