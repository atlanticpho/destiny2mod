package com.atlanticpho.destiny2mod.enemy.fallen;

import java.util.*;

/** Explicit weapon selection; defaults are stable across save/load and spawn eggs. */
public record FallenVariant(String id, String species, String weapon, String family) {
    public static final Map<String,FallenVariant> ALL;
    static {
        var map=new LinkedHashMap<String,FallenVariant>();
        add(map,"captain","80A6D809:cannon 80A6DBF2:fork_rifle 80A6DEFD:tube_rifle 80A6DFB7:long_gun 80A6DFDC:sword");
        add(map,"dreg","80A6D81F:fork_rifle 80A6D859:drum_rifle 80A6DB6B:scope_rifle 80A6DB7C:pistol 80A6DD0B:knife 80A6DE7D:long_gun");
        add(map,"marauder","80A6DEFD:tube_rifle 80A6DFDC:sword 80A6D81F:fork_rifle 80A6DB65:sword");
        add(map,"vandal","80A6DEFD:tube_rifle 80A6DE7D:long_gun 80A6DB52:arc_launcher 80A6DDFD:scope_rifle");
        add(map,"wretch","80A6DD0B:knife 80A6DCED:staff 80A6DD72:charged_staff");
        ALL=Collections.unmodifiableMap(map);
    }
    private static void add(Map<String,FallenVariant> map,String species,String list) {
        for(String entry:list.split(" ")) {var pair=entry.split(":");String id=species+"_"+pair[0].toLowerCase(Locale.ROOT);map.put(id,new FallenVariant(id,species,pair[0],pair[1]));}
    }
    public static FallenVariant defaultFor(String species) {
        String tag=switch(species){case "captain"->"80a6d809";case "dreg"->"80a6db7c";case "marauder"->"80a6d81f";case "vandal"->"80a6ddfd";default->"80a6dced";};
        return ALL.get(species+"_"+tag);
    }
    public boolean melee() {return switch(family){case "sword","knife","staff","charged_staff" -> true;default -> false;};}
    public boolean heavy() {return switch(family){case "cannon","long_gun","arc_launcher" -> true;default -> false;};}
    public double range() {return melee()?(family.contains("staff")?3.6:2.8):heavy()?25:family.equals("scope_rifle")?34:family.equals("pistol")?15:22;}
    public int cooldown() {return melee()?34:heavy()?85:family.equals("scope_rifle")?60:family.equals("drum_rifle")?5:family.equals("pistol")?22:10;}
    public float damage() {return melee()?(family.equals("charged_staff")?10:family.equals("knife")?5:8):heavy()?14:family.equals("scope_rifle")?10:4;}
}
