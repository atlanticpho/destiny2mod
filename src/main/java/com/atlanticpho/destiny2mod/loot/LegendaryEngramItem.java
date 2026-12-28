package com.atlanticpho.destiny2mod.loot;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.equipment.EquipmentGenerator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class LegendaryEngramItem extends Item {
    public LegendaryEngramItem(){
        super(new Properties().rarity(Rarity.EPIC).stacksTo(16)
                .component(ModDataComponents.RARITY.get(),com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer server){
            var loot=EquipmentGenerator.legendaryCache(server);
            if(loot.isEmpty()||loot.get(ModDataComponents.RARITY.get())!=com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY)
                return InteractionResultHolder.fail(stack);
            if(stack.getCount()==1)return InteractionResultHolder.consume(loot);
            if(!player.getInventory().add(loot))return InteractionResultHolder.fail(stack);
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
}
