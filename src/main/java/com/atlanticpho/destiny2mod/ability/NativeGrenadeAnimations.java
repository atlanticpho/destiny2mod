package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Shared native throw choices. Existing Arc simulation retains its own release
 * event; additional gameplay uses independently configured MC release profiles. */
public final class NativeGrenadeAnimations {
    // The four body clips and both first-person throws end at source frame 29 (19 1/3 ticks).
    public static final int THROW_POSE_TICKS=20;
    private static final List<Long> ARC_ORDER=List.of(1713935764L,2909720723L,2994412667L,2481624867L,146194908L);
    public static long inventory(ArcLoadout.Grenade kind){return ARC_ORDER.get(kind.ordinal());}
    public static boolean isArcGrenade(long inventory){
        for(var kind:GuardianClass.values())
            if(GuardianSkillDefinitions.find(kind,GuardianElement.ARC,"grenade",inventory).isPresent())return true;
        return false;
    }
    public static boolean nativeAction(int action){return action>=NATIVE_GRENADE_THROW&&action<=NATIVE_GRENADE_WARLOCK_CROUCH;}
    public static String clip(int action){return switch(action){
        case NATIVE_GRENADE_THROW->"native_245048_grenade_cast_a67c";
        case NATIVE_GRENADE_CROUCH->"native_245048_grenade_cast_a663";
        case NATIVE_GRENADE_WARLOCK->"native_245048_grenade_cast_a6ad";
        case NATIVE_GRENADE_WARLOCK_CROUCH->"native_245048_grenade_cast_a764";
        default->null;
    };}
    public static List<GuardianSkillDefinitions.Entry> options(GuardianClass kind,GuardianElement element){
        return GuardianSkillDefinitions.grenadeOptions(kind,element);
    }
    // Freeze the legacy selection order once for HUD, server casts and field ownership.
    static List<GuardianSkillDefinitions.Entry> ordered(List<GuardianSkillDefinitions.Entry> entries){
        return entries.stream()
            .sorted(Comparator.comparingInt((GuardianSkillDefinitions.Entry e)->ARC_ORDER.contains(e.inventoryHash())?ARC_ORDER.indexOf(e.inventoryHash()):100)
                .thenComparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).toList();
    }
    public static boolean available(GuardianClass kind,GuardianElement element){return !options(kind,element).isEmpty();}
    public static boolean available(ServerPlayer p){var l=GuardianLoadouts.current(p);return available(l.guardianClass(),l.element());}
    private static String key(GuardianLoadout l){return "d2_native_grenade_"+l.guardianClass().name()+"_"+l.element().getSerializedName();}
    private static String key(ServerPlayer p){return key(GuardianLoadouts.current(p));}
    static void copySelection(net.minecraft.nbt.CompoundTag from,net.minecraft.nbt.CompoundTag to,GuardianLoadout l){String key=key(l);if(from.contains(key,net.minecraft.nbt.Tag.TAG_INT))to.putInt(key,from.getInt(key));}
    public static int choice(ServerPlayer p){return choice(p,GuardianLoadouts.current(p));}
    static int choice(ServerPlayer p,GuardianLoadout l){
        int fallback=l.element()==GuardianElement.ARC?ArcLoadout.grenade(p).ordinal():0;
        return Math.clamp(p.getPersistentData().contains(key(l))?p.getPersistentData().getInt(key(l)):fallback,0,Math.max(0,options(l.guardianClass(),l.element()).size()-1));
    }
    public static GuardianSkillDefinitions.Entry selected(ServerPlayer p){var l=GuardianLoadouts.current(p);var rows=options(l.guardianClass(),l.element());return rows.isEmpty()?null:rows.get(choice(p,l));}
    static boolean existingGameplay(GuardianSkillDefinitions.Entry entry){int index=ARC_ORDER.indexOf(entry.inventoryHash());
        return entry.element()==GuardianElement.ARC&&index>=0&&(index<4||entry.guardianClass()==GuardianClass.HUNTER);}
    public static void select(ServerPlayer p,int index){
        var l=GuardianLoadouts.current(p);var rows=options(l.guardianClass(),l.element());if(index<0||index>=rows.size())return;
        int arc=ARC_ORDER.indexOf(rows.get(index).inventoryHash());
        if(existingGameplay(rows.get(index)))ArcLoadout.select(p,true,arc);
        else p.getPersistentData().putInt(key(p),index);
    }
    static void selectedArc(ServerPlayer p,int arc){
        var l=GuardianLoadouts.current(p);
        var rows=options(l.guardianClass(),l.element());
        long hash=ARC_ORDER.get(arc);
        for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()==hash){
            p.getPersistentData().putInt(key(l),i);
            return;
        }
        p.getPersistentData().remove(key(l));
    }
    public static int action(ServerPlayer p){boolean warlock=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.WARLOCK;
        return warlock?(p.isCrouching()?NATIVE_GRENADE_WARLOCK_CROUCH:NATIVE_GRENADE_WARLOCK):(p.isCrouching()?NATIVE_GRENADE_CROUCH:NATIVE_GRENADE_THROW);}
    public static boolean matches(ServerPlayer p,NativeMeleeAnimations.Entry entry){var selected=selected(p);
        return selected!=null&&selected.inventoryHash()==entry.inventoryHash()&&selected.guardianClass()==entry.kind()&&selected.element()==entry.element();}
    public static boolean request(ServerPlayer p,int slot){
        if(slot!=AbilitySlot.GRENADE.ordinal()||!available(p))return false;
        var selected=selected(p);
        if(existingGameplay(selected))return false;
        throwSelected(p,null);
        return true;
    }
    static void throwSelected(ServerPlayer p,VoidGrenadeCharge.Mode mode){
        var selected=selected(p);
        int action=action(p);
        NativeMeleeAnimations.requestAction(p,new NativeMeleeAnimations.Entry(selected.inventoryHash(),selected.guardianClass(),
            selected.element(),selected.nameZh(),clip(action),action,THROW_POSE_TICKS),false,mode);
    }
    private NativeGrenadeAnimations(){}
}
