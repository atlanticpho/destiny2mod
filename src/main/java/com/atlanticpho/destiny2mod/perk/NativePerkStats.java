package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/** One evaluator for all source barrel/magazine/sight versions and all weapons. */
public final class NativePerkStats {
    public int schema;
    public Map<String, Double> base;
    public List<Slot> slots;
    public Map<String, Curve> curves;
    /** Provenance already present in source_perk_stats; needed by owned expression consumers. */
    public Source source;
    public static final class Source {
        @com.google.gson.annotations.SerializedName("inventory_hash") public String inventoryHash;
        public String component, sha256, group;
    }
    public static final class Slot { public String column, initial; public Map<String,Map<String,Double>> values; }
    public static class Curve {
        public String stat; public double minimum, maximum; public List<Double> values;
        @com.google.gson.annotations.SerializedName("fixed_input") public Double fixedInput;
    }
    private double evaluate(ItemStack stack, Curve curve, boolean initial) {
        if(curve==null)return Double.NaN;
        double input=curve.fixedInput==null?base.getOrDefault(curve.stat,0d):curve.fixedInput;
        if(curve.fixedInput==null){
        var data=initial?null:stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        for(var slot:slots){
            String key=slot.initial;
            if(!initial&&data!=null&&slot.column!=null){
                var id=switch(slot.column){
                    case "archetypes"->data.archetype();case "barrels"->data.barrel();case "magazines"->data.magazine();
                    case "trait1"->data.selectedTrait1();case "trait2"->data.selectedTrait2();case "origin"->data.selectedOrigin();default->null;};
                var def=id==null||!id.getNamespace().equals("destiny2mod")?null:WeaponPerkRegistry.getPerk(id.getPath());
                if(def!=null&&def.inventory_hash()!=null){String hash=def.inventory_hash().toString();if(slot.values.containsKey(hash))key=hash;}
            }
            input+=slot.values.get(key).getOrDefault(curve.stat,0d);
        }
        if(!initial) input+=SharedPerkEffects.stat(stack,curve.stat);
        }
        if(!Double.isFinite(input))return Double.NaN;
        double p=Math.clamp((input-curve.minimum)/(curve.maximum-curve.minimum),0d,1d)*(curve.values.size()-1);
        int lo=(int)p,hi=Math.min(lo+1,curve.values.size()-1);
        return curve.values.get(lo)+(curve.values.get(hi)-curve.values.get(lo))*(p-lo);
    }
    public float ratioFor(ItemStack stack,String key){
        var curve=curves==null?null:curves.get(key);
        if(curve==null||curve.fixedInput!=null)return 1;
        double before=evaluate(stack,curve,true),after=evaluate(stack,curve,false);
        return Double.isFinite(before)&&Double.isFinite(after)&&before>0&&after>=0
            ?(float)Math.clamp(after/before,.05d,20d):1;
    }
    /** Signed angles need absolute evaluation: a ratio loses zero crossings. */
    public double valueFor(ItemStack stack,String key,boolean initial){
        return evaluate(stack,curves==null?null:curves.get(key),initial);
    }
    /** An owned translation expression can carry another curve of these same investment inputs.
     * Uses the identical selected socket and live SharedPerkEffects path; never caches an initial value. */
    public double ownedCurveValue(ItemStack stack,Curve curve,boolean initial){
        return evaluate(stack,curve,initial);
    }
    public static float ratio(ItemStack stack,String key){
        var source=GunDataAccess.gunData(stack).map(d->d.getNativePerkStats()).orElse(null);
        return source==null?1:source.ratioFor(stack,key);
    }
}
