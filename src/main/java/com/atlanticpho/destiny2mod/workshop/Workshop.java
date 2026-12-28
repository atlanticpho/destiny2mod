package com.atlanticpho.destiny2mod.workshop;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Server-thread transactions. Everything is validated before inventory/currency mutations. */
public final class Workshop {
    public static final int QUERY=0, INSTALL_MOD=1, REMOVE_MOD=2, RESHAPE=3, INSTALL_CATALYST=4, ACTIVATE_CATALYST=5;
    public static int balance(ServerPlayer player) { return PlayerWallet.glimmer(player); }
    public static void credit(ServerPlayer player, int amount) {
        PlayerWallet.credit(player,amount);
    }
    public static boolean nearStation(ServerPlayer player) {
        for (var pos : BlockPos.betweenClosed(player.blockPosition().offset(-4,-2,-4), player.blockPosition().offset(4,2,4)))
            if (player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5) <= 16
                && player.level().getBlockState(pos).is(Blocks.SMITHING_TABLE)) return true;
        return false;
    }
    private static ItemStack find(ServerPlayer player,String id){
        if(id.isEmpty())return ItemStack.EMPTY;
        ItemStack found=ItemStack.EMPTY;
        for(var item:player.getInventory().items){
            if(!(item.getItem() instanceof GunItem)||!id.equals(ShotContext.weaponId(item)))continue;
            if(!found.isEmpty())return ItemStack.EMPTY;
            found=item;
        }
        return found;
    }
    public static boolean owned(ServerPlayer player, String id) {
        if (!player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu || id.isEmpty()
            || !(player.getMainHandItem().getItem() instanceof GunItem) || !id.equals(ShotContext.weaponId(player.getMainHandItem()))) return false;
        int matches=0;
        for (int i=0;i<player.getInventory().getContainerSize();i++)
            if (id.equals(ShotContext.weaponId(player.getInventory().getItem(i)))) matches++;
        return matches==1;
    }
    public static String execute(ServerPlayer player, String id, int revision, int operation, int argument) {
        boolean socket=operation==INSTALL_MOD||operation==REMOVE_MOD||operation==QUERY;
        if(!player.isAlive()||player.isSpectator()||player.containerMenu!=player.inventoryMenu||!socket&&!owned(player,id))
            return "武器已变化，请重新打开";
        var stack=find(player,id);
        if(stack.isEmpty())return "武器已变化，请重新打开";
        if (operation==QUERY) return "";
        int current=stack.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0);
        if (current != revision || current < 0 || current == Integer.MAX_VALUE) return "操作已过期，请重试";
        if (player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()) > player.level().getGameTime()) return "换弹中无法改装";
        var data=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data==null) return "武器缺少词条数据";
        var rules=WorkshopRules.server;
        var costs=new HashMap<Item,Integer>();
        int glimmer=0;
        WeaponPerkData next=data;
        switch(operation) {
            case INSTALL_MOD,REMOVE_MOD -> {
                if(operation==INSTALL_MOD&&!WeaponMods.hasGeneralSlot(stack))return "此武器没有模组槽";
                var def=operation==INSTALL_MOD?WeaponMods.byHash(argument):null;
                if(operation==INSTALL_MOD&&!WeaponMods.allowed(stack,def))return "模组与武器或阶级不匹配";
                if(operation==REMOVE_MOD&&(argument!=0||data.mods().isEmpty()))return "槽位为空";
                if(def!=null&&def==WeaponMods.current(stack)&&data.mods().size()==1)return "已安装此模组";
                if(operation==INSTALL_MOD)glimmer=rules.installCost();
                next=withMods(data,def==null?List.of():List.of(def.id()));
            }
            case RESHAPE -> {
                if (!(stack.getItem() instanceof GunItem gun) || gun.getFixedRarity()!=Rarity.LEGENDARY) return "仅传说武器可重塑";
                if (!nearStation(player)) return "请站在锻造台 4 格内";
                if (argument<0 || argument>3) return "无效重塑列";
                glimmer=argument<2?rules.partCost():rules.traitCost();
                costs.put(material(argument<2?"enhancement_core":"enhancement_prism"),1);
                if (argument>=2 && stack.getOrDefault(ModDataComponents.TIER.get(),1)>=5) costs.put(material("ascendant_alloy"),1);
                // Do not draw RNG until payment eligibility is established.
                if (!canPay(player,glimmer,costs)) return "微光或材料不足";
                next=WeaponPerkRegistry.reshape(gun.getGunId(stack),data,stack.getOrDefault(ModDataComponents.TIER.get(),1),argument,com.atlanticpho.destiny2mod.light.LightConfig.random());
                if (next==null) return "没有可变更的结果，未扣费";
            }
            case INSTALL_CATALYST -> {
                if (!Catalyst.compatible(stack) || Catalyst.installed(stack)) return "无法安装此催化剂";
                costs.put(material(Catalyst.materialId(stack)),1);
            }
            case ACTIVATE_CATALYST -> {
                if (!Catalyst.installed(stack) || Catalyst.active(stack) || Catalyst.progress(stack)<Catalyst.goal(stack)) return "催化剂挑战尚未完成";
            }
            default -> {return "未知操作";}
        }
        if (operation!=RESHAPE && !canPay(player,glimmer,costs)) return "微光或材料不足";
        int ammo=((GunItem)stack.getItem()).getCurrentAmmoCount(stack);
        PlayerWallet.setGlimmer(player,balance(player)-glimmer);
        costs.forEach((item,count) -> consume(player,item,count));
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),next);
        if (operation==INSTALL_CATALYST) {
            stack.set(ModDataComponents.CATALYST_GOAL.get(),rules.catalystKills());
            stack.set(ModDataComponents.CATALYST_KILLS.get(),0);
            stack.set(ModDataComponents.CATALYST_FLINCH.get(),rules.flinchMultiplier());
            stack.set(ModDataComponents.CATALYST_ACTIVE.get(),false);
        } else if (operation==ACTIVATE_CATALYST) stack.set(ModDataComponents.CATALYST_ACTIVE.get(),true);
        // Capacity increases never create rounds; decreases refund overflow ammunition.
        int cap=GunDataAccess.magazineSize(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),Math.min(ammo,cap));
        if (ammo>cap) com.atlanticpho.destiny2mod.item.AmmoEconomy.refundReserve(stack,ammo-cap);
        stack.set(ModDataComponents.WORKSHOP_REVISION.get(),current+1);
        if(!socket)WeaponPerkEvents.clear(player);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        return "操作完成";
    }
    private static WeaponPerkData withMods(WeaponPerkData d,List<net.minecraft.resources.ResourceLocation> mods) {
        return new WeaponPerkData(d.archetype(),d.barrel(),d.magazine(),d.trait1(),d.trait1Selected(),d.trait2(),d.trait2Selected(),
            d.originTrait(),d.originSelected(),d.masterworkTier(),d.masterworkProgress(),d.masterworkKills(),d.masterworkStat(),List.copyOf(mods));
    }
    public static Item material(String name) {return ModRegistry.WORKSHOP_ITEMS.get(name).get();}
    public static int count(ServerPlayer player,Item item) {
        int total=0;
        for (int i=0;i<player.getInventory().getContainerSize();i++) if(player.getInventory().getItem(i).is(item)) total+=player.getInventory().getItem(i).getCount();
        return total;
    }
    private static boolean canPay(ServerPlayer p,int glimmer,Map<Item,Integer> items) {
        return balance(p)>=glimmer && items.entrySet().stream().allMatch(e -> count(p,e.getKey())>=e.getValue());
    }
    private static void consume(ServerPlayer p,Item item,int amount) {
        for(int i=0;i<p.getInventory().getContainerSize() && amount>0;i++) {
            var stack=p.getInventory().getItem(i); if(!stack.is(item)) continue;
            int take=Math.min(amount,stack.getCount());stack.shrink(take);amount-=take;
        }
    }
    public static void give(ServerPlayer p,ItemStack item) { p.getInventory().add(item); if(!item.isEmpty())p.drop(item,false); }
}
