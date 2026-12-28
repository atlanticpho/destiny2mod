package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.WeaponPerkSlot;
import java.util.Map;

/** 武器 perk 定义（weapon_perks.json 条目）。 */
public record WeaponPerk(String id, String name, WeaponPerkSlot slot, String type, Map<String, Double> params,
                         String description, Long inventory_hash, String icon, int icon_width, int icon_height, String source_icon_url) {
    public WeaponPerk(String id,String name,WeaponPerkSlot slot,String type,Map<String,Double> params,String description,Long inventory_hash,String icon,int width,int height) {
        this(id,name,slot,type,params,description,inventory_hash,icon,width,height,null);
    }
    WeaponPerk withIcon(WeaponPerk binding) {
        return new WeaponPerk(id,name,slot,type,params,description,inventory_hash,
                binding.icon,binding.icon_width,binding.icon_height,source_icon_url);
    }
    public WeaponPerk(String id,String name,WeaponPerkSlot slot,String type,Map<String,Double> params,String description,Long inventory_hash) {
        this(id,name,slot,type,params,description,inventory_hash,null,0,0);
    }
}
