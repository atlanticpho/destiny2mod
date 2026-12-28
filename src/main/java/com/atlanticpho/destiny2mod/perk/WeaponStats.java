package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import net.minecraft.world.item.ItemStack;

/** Per-instance, uncached static modifiers. Conditional traits belong to WeaponPerkEvents. */
public final class WeaponStats {
    private WeaponStats() {}
    public static float sum(ItemStack stack, String parameter) {
        WeaponPerkData data = stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) return 0;
        float sum = 0;
        if((parameter.equals("aim_zoom")||parameter.equals("aim_velocity"))&&TraitEffects.identity(data,"rangefinder",2846385770L,509594246L)) {
            if(parameter.equals("aim_zoom"))sum+=.1f;
            if(parameter.equals("aim_velocity"))sum+=.05f;
        }
        for (int i=0;i<6;i++) {
            var id=TraitEffects.selectedAt(data,i);
            if(id==null)continue;
            var def = WeaponPerkRegistry.getPerk(id.getPath());
            if (def == null || def.params() == null || switch(def.type()){case "FRAME","RECOIL","RELOAD","MAGAZINE","UTILITY"->false;default->true;}) continue;
            double value = def.params().getOrDefault(parameter, 0.0);
            if (Double.isFinite(value)) sum += (float) value;
        }
        return Float.isFinite(sum) ? sum : 0;
    }
    public static float multiplier(ItemStack stack, String parameter) {
        String source=switch(parameter){case "magazine"->"magazine";case "range"->"range";case "recoil"->"recoil";default->null;};
        return Math.clamp((1 + sum(stack, parameter))*WeaponModEffects.projected(stack,parameter)*(source==null?1:NativePerkStats.ratio(stack,source))
                *(parameter.equals("range")?SourceConditionalPerks.rangeScalar(stack):1), .1f, 10f);
    }
    public static float handling(ItemStack stack) {
        return Math.clamp(1 - sum(stack, "handling"), .1f, 10f)
            * MasterworkBonus.multiplier(stack, WeaponPerkData.MasterworkStat.HANDLING);
    }
    public static float actionTime(ItemStack stack, String action) {
        return handling(stack) * NativePerkStats.ratio(stack,action) * SharedPerkEffects.time(stack,action);
    }
    public static float recoil(ItemStack stack) {
        return multiplier(stack, "recoil") * MasterworkBonus.multiplier(stack, WeaponPerkData.MasterworkStat.STABILITY) * SharedPerkEffects.visualShake(stack);
    }
}
