package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** Selected effects only: unselected candidates and foreign namespaces are inert. */
public final class TraitEffects {
    private TraitEffects() {}

    private static ResourceLocation slot(WeaponPerkData data,int index){
        return switch(index){
            case 0->data.archetype();case 1->data.barrel();case 2->data.magazine();
            case 3->data.selectedTrait1();case 4->data.selectedTrait2();default->data.selectedOrigin();
        };
    }
    // Preserve first occurrence and slot order without materializing a list for
    // every stat query and every comparison with a captured shot.
    static ResourceLocation selectedAt(WeaponPerkData data,int i){
        var id=slot(data,i);
        if(id==null||!id.getNamespace().equals("destiny2mod"))return null;
        for(int earlier=0;earlier<i;earlier++)if(id.equals(slot(data,earlier)))return null;
        return id;
    }
    public static List<ResourceLocation> selected(WeaponPerkData data) {
        if(data==null)return List.of();
        var ids=new ArrayList<ResourceLocation>(6);
        for(int i=0;i<6;i++){
            var id=selectedAt(data,i);
            if(id!=null)ids.add(id);
        }
        return List.copyOf(ids);
    }

    static boolean sameSelection(WeaponPerkData a,WeaponPerkData b){
        int left=0,right=0;
        while(true){
            ResourceLocation first=null,second=null;
            while(a!=null&&left<6&&first==null)first=selectedAt(a,left++);
            while(b!=null&&right<6&&second==null)second=selectedAt(b,right++);
            if(first==null)return second==null;
            if(!first.equals(second))return false;
        }
    }

    /** Preserve the saved List.toString representation, including separators. */
    static String selectionText(WeaponPerkData data){
        if(data==null)return "[]";
        var out=new StringBuilder(128).append('[');
        for(int i=0;i<6;i++){
            var id=selectedAt(data,i);
            if(id==null)continue;
            if(out.length()>1)out.append(", ");
            out.append(id.getNamespace()).append(':').append(id.getPath());
        }
        return out.append(']').toString();
    }

    public static WeaponPerk find(WeaponPerkData data, String type) {
        if(data==null)return null;
        for(int i=0;i<6;i++){
            var id=slot(data,i);
            if(id==null||!id.getNamespace().equals("destiny2mod"))continue;
            var perk = WeaponPerkRegistry.getPerk(id.getPath());
            if (perk != null && type.equals(perk.type())) return perk;
        }
        return null;
    }

    public static boolean sourceSlot(ResourceLocation id,long hash){
        if(id==null||!id.getNamespace().equals("destiny2mod"))return false;
        var perk=WeaponPerkRegistry.getPerk(id.getPath());
        return perk!=null&&perk.inventory_hash()!=null&&perk.inventory_hash()==hash;
    }

    // Fixed arities cover the gameplay call sites. Repeat the last alternative
    // so every long remains a valid identity, including zero.
    public static boolean identity(WeaponPerkData data,String legacyId,long a){
        return identity(data,legacyId,a,a,a,a);
    }
    public static boolean identity(WeaponPerkData data,String legacyId,long a,long b){
        return identity(data,legacyId,a,b,b,b);
    }
    public static boolean identity(WeaponPerkData data,String legacyId,long a,long b,long c){
        return identity(data,legacyId,a,b,c,c);
    }
    public static boolean identity(WeaponPerkData data,String legacyId,long a,long b,long c,long d){
        if(data==null)return false;
        for(int i=0;i<6;i++){
            var id=slot(data,i);
            if(id==null||!id.getNamespace().equals("destiny2mod"))continue;
            if(id.getPath().equals(legacyId))return true;
            var perk=WeaponPerkRegistry.getPerk(id.getPath());
            if(perk==null||perk.inventory_hash()==null)continue;
            long hash=perk.inventory_hash();
            if(hash==a||hash==b||hash==c||hash==d)return true;
        }
        return false;
    }

    public static boolean identity(WeaponPerkData data,String legacyId,long... hashes){
        if(data==null)return false;
        for(int i=0;i<6;i++){
            var id=slot(data,i);
            if(id==null||!id.getNamespace().equals("destiny2mod"))continue;
            if(id.getPath().equals(legacyId))return true;
            var perk=WeaponPerkRegistry.getPerk(id.getPath());
            if(perk==null||perk.inventory_hash()==null)continue;
            for(long hash:hashes)if(perk.inventory_hash()==hash)return true;
        }
        return false;
    }

    public static double number(WeaponPerkData data, String type, String key, double fallback) {
        var perk = find(data, type);
        Double value = perk == null || perk.params() == null ? null : perk.params().get(key);
        return value != null && Double.isFinite(value) && value >= 0 && value <= Float.MAX_VALUE ? value : fallback;
    }

    public static int count(WeaponPerkData data, String type, String key, int fallback) {
        double value = number(data, type, key, fallback);
        return value >= 1 && value <= Integer.MAX_VALUE && value == Math.rint(value) ? (int)value : fallback;
    }

    public static float damageBonus(WeaponPerkData data, PlayerPerkState state, long now) {
        double bonus = 0;
        if (state.rampageUntil() > now && find(data, "DAMAGE") != null && !identity(data,"rampage",3425386926L)) {
            int stacks = Math.clamp(state.rampageStacks(), 0, count(data, "DAMAGE", "max_stacks", 3));
            bonus += stacks * number(data, "DAMAGE", "damage", .11);
        }
        if (state.killClipUntil() > now && find(data, "DAMAGE_RELOAD") != null && !identity(data,"kill_clip",1015611457L))
            bonus += number(data, "DAMAGE_RELOAD", "damage", .30);
        if (state.oneForAllUntil() > now && find(data, "DAMAGE_MULTI") != null)
            bonus += number(data, "DAMAGE_MULTI", "damage", .35);
        return (float)Math.min(Float.MAX_VALUE, bonus);
    }
}
