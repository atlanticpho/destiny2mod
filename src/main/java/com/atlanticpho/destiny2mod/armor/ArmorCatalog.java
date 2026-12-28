package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.component.Rarity;
import java.util.*;
public final class ArmorCatalog {
 public record SetDef(String id,String label,GuardianClass clazz,Rarity rarity,boolean exotic){}
 private static final List<SetDef> BASE=List.of(new SetDef("brave_titan","英勇泰坦",GuardianClass.TITAN,Rarity.COMMON,false),new SetDef("wise_warlock","睿智术士",GuardianClass.WARLOCK,Rarity.COMMON,false),new SetDef("daring_hunter","无畏猎人",GuardianClass.HUNTER,Rarity.COMMON,false),new SetDef("techsec_hunter","科技安保猎人",GuardianClass.HUNTER,Rarity.LEGENDARY,false),new SetDef("techsec_warlock","科技安保术士",GuardianClass.WARLOCK,Rarity.LEGENDARY,false),new SetDef("actium_war_rig","亚克兴战争钻机",GuardianClass.TITAN,Rarity.EXOTIC,true));
 public static final List<SetDef> ALL=registeredSets();
 private static final Map<String,SetDef> BY_ID;
 static {
     var byId = HashMap.<String,SetDef>newHashMap(ALL.size());
     for(var set:ALL) byId.put(set.id(),set);
     BY_ID=byId;
 }
 private static List<SetDef> registeredSets(){
     var sets=new ArrayList<>(BASE);
     for(var clazz:GuardianClass.values()){
         String suffix="_"+clazz.getSerializedName();
         sets.add(new SetDef("exile"+suffix,"流放者"+clazz.label(),clazz,Rarity.LEGENDARY,false));
         sets.add(new SetDef("iron_truage"+suffix,"钢铁祭礼"+clazz.label(),clazz,Rarity.LEGENDARY,false));
         sets.add(new SetDef("first_ascent"+suffix,"首次攀登"+clazz.label(),clazz,Rarity.LEGENDARY,false));
         sets.add(new SetDef("deep_explorer"+suffix,"深度探索者"+clazz.label(),clazz,Rarity.LEGENDARY,false));
         sets.add(new SetDef("moonfang_x7"+suffix,"月牙 X7"+clazz.label(),clazz,Rarity.LEGENDARY,false));
         sets.add(new SetDef("exile"+suffix+"_lit","流放者"+clazz.label()+"（发光）",clazz,Rarity.LEGENDARY,false));
     }
     return List.copyOf(sets);
 }
 public static boolean collectionSet(String id){
     if(get(id)==null)return false;for(var def:BASE)if(def.id().equals(id))return false;return true;
 }
 public static final Map<String,GuardianClass> APPEARANCES=appearances();
 private static Map<String,GuardianClass> appearances(){
     var styles=new LinkedHashMap<String,GuardianClass>();
     styles.put("techsec",GuardianClass.TITAN);
     for(var def:ALL)styles.put(def.id(),def.clazz());
     return Collections.unmodifiableMap(styles);
 }
 public static SetDef get(String id){return id==null?null:BY_ID.get(id);}
 public static String label(String id){var d=get(id);return d!=null?d.label():"techsec".equals(id)?"科技安保":id;}
 public static boolean hasSlot(String id,ArmorSlot slot){return slot!=null&&APPEARANCES.containsKey(id)&&(!"actium_war_rig".equals(id)||slot==ArmorSlot.CHEST);}
 public static java.util.stream.Stream<net.minecraft.world.item.Item> items(){return java.util.stream.Stream.concat(com.atlanticpho.destiny2mod.registry.ModRegistry.TECHSEC_ARMOR.values().stream(),com.atlanticpho.destiny2mod.registry.ModRegistry.GUARDIAN_ARMOR.values().stream()).map(java.util.function.Supplier::get);}
 public static String techsecStyle(GuardianClass clazz){
     return switch(clazz){case TITAN->"techsec";case HUNTER->"techsec_hunter";case WARLOCK->"techsec_warlock";};
 }
 private ArmorCatalog(){}
}
