package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Shares the imported mesh, inventory, perk and ammo APIs, but never fires a
 * bullet, reloads a magazine, or delegates a sword hit to gun-butt melee. */
public final class SourceSwordItem extends GunItem {
    public SourceSwordItem(ResourceLocation id, Rarity rarity, Properties properties) {
        super(id, rarity, properties);
    }
    @Override public void initializeStoredComponents(ItemStack stack) {
        super.initializeStoredComponents(stack);
        if (!stack.has(ModDataComponents.GUN_RESERVE.get()) && GunDataAccess.gunData(stack).isPresent())
            stack.set(ModDataComponents.GUN_RESERVE.get(), WeaponReserveRules.forWeapon(stack).capacity());
    }
    @Override public int getCurrentAmmoCount(ItemStack stack) { return AmmoEconomy.count(stack); }
    @Override public void setCurrentAmmoCount(ItemStack stack, int value) {
        stack.set(ModDataComponents.GUN_RESERVE.get(), Math.max(0, value));
    }
    @Override public void reduceCurrentAmmoCount(ItemStack stack) { AmmoEconomy.consume(stack, 1); }
    @Override public boolean canReload(LivingEntity entity, ItemStack stack) { return false; }
    @Override public boolean startReload(ShooterDataHolder data, ItemStack stack, LivingEntity shooter) { return false; }
    @Override public ReloadState tickReload(ShooterDataHolder data, ItemStack stack, LivingEntity shooter) { return new ReloadState(); }
    @Override public boolean startBolt(ShooterDataHolder data, ItemStack stack, LivingEntity shooter) { return false; }
    @Override public void fireSelect(ShooterDataHolder data, ItemStack stack) { }
    public static float damageFor(ItemStack stack) {
        return GunDataAccess.damage(stack)*com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(stack,"sword_damage");
    }
    public static float blockFor(ItemStack stack) {
        var profile=SourceSwordCombat.profile(stack);if(profile==null||profile.guard==null)return 0;
        var source=GunDataAccess.gunData(stack).map(d->d.getNativePerkStats()).orElse(null);
        double value=source==null?Double.NaN:source.valueFor(stack,"sword_block",false);
        return Double.isFinite(value)?(float)Math.clamp(value,0,1):1-profile.guard.damageRetained;
    }
    public static float rechargeFor(ItemStack stack) {
        var profile=SourceSwordCombat.profile(stack);return profile==null||profile.guard==null?0:
            (float)profile.guard.rechargePerSecond*com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(stack,"sword_regen");
    }
    public static float decayFor(ItemStack stack) {
        var profile=SourceSwordCombat.profile(stack);return profile==null||profile.guard==null?0:
            (float)profile.guard.energyPerSecond*com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(stack,"sword_decay");
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,
            java.util.List<net.minecraft.network.chat.Component> tooltip,net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(net.minecraft.network.chat.Component.literal("刀剑弹药="+AmmoEconomy.count(stack)+"/"+AmmoEconomy.cap(stack)));
        if(com.atlanticpho.destiny2mod.combat.RenegadesExotics.is(stack,com.atlanticpho.destiny2mod.combat.RenegadesExotics.PRAXIC)){
            tooltip.add(net.minecraft.network.chat.Component.literal("左键轻击 · 连续三次轻击后右键终结"));
            tooltip.add(net.minecraft.network.chat.Component.literal("右键点按跟踪投掷 · 长按直投，松开召回"));
            tooltip.add(net.minecraft.network.chat.Component.literal("光刃离手时左键召回 · 近战键格挡并朝准星反射"));
        }else tooltip.add(net.minecraft.network.chat.Component.literal("左键轻击 · 右键重击 · 按住近战键格挡"));
    }
    @Override public void shoot(ShooterDataHolder data, ItemStack stack, java.util.function.Supplier<Float> pitch,
            java.util.function.Supplier<Float> yaw, LivingEntity shooter) { }
    @Override public void melee(ShooterDataHolder data, LivingEntity attacker, ItemStack stack) {
        if (attacker instanceof ServerPlayer player) SourceSwordCombat.attack(player, true);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // Dedicated input packets keep block, light and heavy as independent inputs.
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    @Override public boolean onLeftClickEntity(ItemStack stack, Player player, net.minecraft.world.entity.Entity entity) {
        return true; // The server contact deadline owns damage, never vanilla click time.
    }
    @Override public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState state, Level level,
            net.minecraft.core.BlockPos pos, Player player) { return false; }
}
