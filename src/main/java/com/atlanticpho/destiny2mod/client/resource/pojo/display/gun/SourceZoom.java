package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.Map;

/** Source base stat plus currently equipped socket plugs; divisor is an MC policy. */
public final class SourceZoom {
    public static final class Slot { public String column,initial; public Map<String,Float> values; }
    public float base,divisor;
    public List<Slot> slots;
    public float resolve(ItemStack stack) {
        var data=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        float value=base;
        for(var s:slots){
            // Empty weapon mod socket. Its alternatives are separate from the perk columns.
            if ("2323986101".equals(s.initial)) {
                var mod = com.atlanticpho.destiny2mod.workshop.WeaponMods.current(stack);
                String key = mod == null ? s.initial : Long.toString(mod.hash());
                value += s.values.getOrDefault(key, s.values.get(s.initial));
                continue;
            }
            ResourceLocation id=data==null||s.column==null?null:switch(s.column){
                case "archetypes" -> data.archetype(); case "barrels" -> data.barrel();
                case "magazines" -> data.magazine(); case "trait1" -> data.selectedTrait1();
                case "trait2" -> data.selectedTrait2(); case "origin" -> data.selectedOrigin(); default -> null;
            };
            var perk=id==null||!id.getNamespace().equals("destiny2mod")?null:WeaponPerkRegistry.getPerk(id.getPath());
            String key=perk==null||perk.inventory_hash()==null?s.initial:Long.toUnsignedString(perk.inventory_hash());
            value+=s.values.getOrDefault(key,s.values.get(s.initial));
        }
        return Math.clamp(value/divisor,1f,20f);
    }
}
