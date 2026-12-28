package com.atlanticpho.destiny2mod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;

/** Dedicated relic item: it cannot invoke gun, sword or class-melee input. */
public final class SourceEffigyOrbItem extends Item {
    public SourceEffigyOrbItem(Properties properties){super(properties.stacksTo(1));}
    @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
    @Override public void initializeClient(java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.atlanticpho.destiny2mod.client.render.SourceEffigyOrbRenderer.instance();
            }
        });
    }
    @Override public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return net.minecraft.network.chat.Component.translatableWithFallback("item.destiny2mod.effigy_orb","蜕变球");
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    @Override public boolean onLeftClickEntity(ItemStack stack,Player player,net.minecraft.world.entity.Entity target){return true;}
    @Override public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState state,Level level,net.minecraft.core.BlockPos pos,Player player){return false;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,java.util.List<net.minecraft.network.chat.Component> tip,net.minecraft.world.item.TooltipFlag flag) {
        tip.add(net.minecraft.network.chat.Component.literal("蜕变球 · 能量 "+stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(),0)));
        tip.add(net.minecraft.network.chat.Component.literal("左键轻击 · 右键重击 · 按住 C 吸取"));
    }
}
