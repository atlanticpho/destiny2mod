package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.AmmoType;
import com.atlanticpho.destiny2mod.perk.WeaponStats;
import net.minecraft.world.item.ItemStack;
import java.util.Locale;

/** MOD balance defaults, overridden per gun by reserve_ammo / ammo_per_pickup. */
public final class WeaponReserveRules {
    public record Profile(int capacity, int pickup) {}
    public static Profile defaults(AmmoType ammo, String family, int magazine) {
        String key=family.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        if(ammo==AmmoType.PRIMARY)return new Profile(Integer.MAX_VALUE,0);
        if(ammo==AmmoType.SPECIAL)return switch(key){
            case "shotgun", "sniper", "sniperrifle" -> new Profile(18,4);
            case "fusion", "fusionrifle" -> new Profile(24,6);
            case "trace", "tracerifle" -> new Profile(200,50);
            case "grenadelauncher", "gl" -> new Profile(20,4);
            case "sidearm", "pistol" -> new Profile(60,12);
            default -> new Profile(Math.max(4,magazine*4),Math.max(1,magazine));
        };
        return switch(key){
            case "rocketlauncher", "rpg", "rocket" -> new Profile(7,2);
            case "grenadelauncher", "gl" -> new Profile(24,6);
            case "linearfusionrifle", "linearfusion" -> new Profile(20,5);
            case "machinegun", "mg", "lmg" -> new Profile(300,75);
            case "sword" -> new Profile(60,15);
            default -> new Profile(Math.max(3,magazine*3),Math.max(1,(magazine+1)/2));
        };
    }
    public static Profile forWeapon(ItemStack stack){
        var gun=IGun.getIGunOrNull(stack);
        var index=gun==null?null:TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        if(index==null)return new Profile(Integer.MAX_VALUE,0);
        var data=index.getGunData();
        var ammo=GunDataAccess.ammoIdToType(data.getAmmoId());
        if(ammo==AmmoType.PRIMARY)return new Profile(Integer.MAX_VALUE,0);
        int cap=data.getReserveAmmo(),pickup=data.getAmmoPerPickup();
        if(cap<0||pickup<0){
            String family=data.getAmmoProfile().isBlank()?index.getType():data.getAmmoProfile();
            var fallback=defaults(ammo,family,data.getAmmoAmount());
            if(cap<0)cap=fallback.capacity();
            if(pickup<0)pickup=fallback.pickup();
        }
        float nativeCapacity=stack.getItem() instanceof SourceSwordItem
            ? com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(stack,"sword_capacity"):1;
        return new Profile(Math.clamp(Math.round(cap*com.atlanticpho.destiny2mod.perk.WeaponModEffects.capacity(stack)*WeaponStats.multiplier(stack,"reserves")*nativeCapacity*com.atlanticpho.destiny2mod.perk.RollEffects.reserveScale(stack)),0,100000),
            Math.clamp(Math.round(pickup*WeaponStats.multiplier(stack,"ammo_pickup")*(com.atlanticpho.destiny2mod.perk.RollTrait.AIR_TRIGGER.value(stack,25,40)*.01f+1)),0,100000));
    }
    private WeaponReserveRules(){}
}
