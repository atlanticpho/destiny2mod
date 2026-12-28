package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Authoritative adapter. Stowed heat belongs to its stack, including identical gun copies. */
public final class HeatWeapons {
    public static HeatWeaponProfile profile(ItemStack stack){
        return resolve(GunDataAccess.gunData(stack).orElse(null),stack);
    }
    static HeatWeaponProfile resolve(com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData data,ItemStack stack){
        if(data==null)return null;
        var p=data.getHeatWeapon();if(p==null||!p.useSourceHeatCurves)return p;
        var stats=data.getNativePerkStats();
        if(stats==null)throw new IllegalArgumentException("Heat weapon is missing its owned source stat curves");
        double heat=stats.valueFor(stack,"heat_per_shot",false),cooling=stats.valueFor(stack,"cooling_per_second",false);
        cooling*=com.atlanticpho.destiny2mod.perk.RollEffects.cooling(stack);
        var rates=p.useSourceVentCurve?p.withSourceRatesAndVent(heat,cooling,stats.valueFor(stack,"active_vent_seconds",false))
            :p.withSourceRates(heat,cooling);
        rates.ventPerTick*=com.atlanticpho.destiny2mod.perk.RollEffects.vent(stack);
        return rates;
    }
    static boolean configured(com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData data){
        return data!=null&&data.getHeatWeapon()!=null;
    }
    /** Weapon identity does not resolve current investment curves or allocate
     * a derived rate/vent profile. Actual heat operations still call profile. */
    public static boolean isHeat(ItemStack stack){return configured(GunDataAccess.gunData(stack).orElse(null));}
    public static HeatWeaponState state(ItemStack stack){
        var n=stack.get(ModDataComponents.GUN_HEAT.get());if(n==null)return HeatWeaponState.COLD;
        try{return new HeatWeaponState(n.getFloat("heat"),n.getInt("mode"),n.getInt("delay"),n.getInt("limiter"),n.getInt("phase_ticks"));}
        catch(IllegalArgumentException invalid){return new HeatWeaponState(1,HeatWeaponState.OVERHEATED,0,0);}
    }
    private static void set(ItemStack stack,HeatWeaponState state){
        var n=new CompoundTag();n.putFloat("heat",state.heat());n.putInt("mode",state.mode());
        n.putInt("delay",state.delay());n.putInt("limiter",state.limiter());n.putInt("phase_ticks",state.phaseTicks());stack.set(ModDataComponents.GUN_HEAT.get(),n);
    }
    /** Pickup cooling preserves the vent/overheat state machine. Only its tick
     * can complete a vent or release a blocked weapon. */
    public static boolean coolPickup(ItemStack stack,float amount){
        if(!isHeat(stack)||!(amount>0))return false;
        var before=state(stack);
        if(before.heat()==0)return false;
        set(stack,new HeatWeaponState(Math.max(0,before.heat()-amount),before.mode(),
                before.delay(),before.limiter(),before.phaseTicks()));
        return true;
    }
    public static int available(Player player,ItemStack stack){
        return player.getAbilities().instabuild?Integer.MAX_VALUE:AmmoEconomy.count(stack);
    }
    public static boolean canShoot(Player player,ItemStack stack){return available(player,stack)>0&&!state(stack).blocked();}
    /** Called only after normal shot admission, never by an aim or render event. */
    public static boolean accepted(ServerPlayer player,ItemStack stack){
        var p=profile(stack);if(p==null||!player.isAlive()||player.isSpectator()
            ||stack!=player.getMainHandItem()||!canShoot(player,stack))return false;
        if(!player.getAbilities().instabuild&&AmmoEconomy.consume(stack,1)!=1)return false;
        if(RenegadesExotics.is(stack,RenegadesExotics.HEIRLOOM)){
            // An admitted charged shot replaces the base cost. ADS heat is paid per tick.
            int tier=RenegadesExotics.heirloomTier(RenegadesExotics.aimCharge(stack));
            if(tier>0)p=p.withSourceRates(tier==1?.20:tier==2?.30:.34,p.passivePerTick*20);
        }
        var before=state(stack);var after=before.shot(p);set(stack,after);
        if(before.limiterWindow(p))completedVent(player,stack);
        sync(player);return true;
    }
    public static void reload(ServerPlayer player,ItemStack stack){
        var p=profile(stack);
        if(p==null||!player.isAlive()||player.isSpectator()||player.getMainHandItem()!=stack)return;
        var before=state(stack);var after=before.reload(p);if(after.equals(before))return;
        set(stack,after);if(before.venting()&&!after.venting())completedVent(player,stack);sync(player);
    }
    private static void completedVent(ServerPlayer player,ItemStack stack){
        com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onReloadFinished(player,stack);
    }
    private static void sync(ServerPlayer player){player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();}
    public static void tick(ServerPlayer player,java.util.List<ItemStack> carried){
        if(!player.isAlive()||player.isSpectator())return;
        boolean changed=false;
        for(var stack:carried){
            var data=GunDataAccess.gunData(stack).orElse(null);
            if(!configured(data))continue;
            var before=state(stack);boolean held=stack==player.getMainHandItem();
            boolean charging=held&&RenegadesExotics.is(stack,RenegadesExotics.HEIRLOOM)&&RenegadesExotics.charging(player,stack);
            if(!charging&&before.equals(HeatWeaponState.COLD))continue;
            var p=resolve(data,stack);
            var after=charging?before.aimHeat(p):before.tick(p,held);
            if(!after.equals(before)){set(stack,after);changed=true;
                if(held&&before.venting()&&!after.venting())completedVent(player,stack);}
        }
        if(changed)sync(player);
    }
    private HeatWeapons(){}
}
