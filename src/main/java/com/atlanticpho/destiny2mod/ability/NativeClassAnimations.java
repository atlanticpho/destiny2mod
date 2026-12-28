package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;

/** Four-element class body casts. Existing Arc simulation keeps its own events. */
public final class NativeClassAnimations {
    public record Option(String title,NativeMeleeAnimations.Entry entry) {}
    private static final List<String> ORDER=List.of("巍峨屏障","集结屏障","推进器","射手闪身","赌徒闪身","特技闪身","治愈裂痕","强能裂痕","凤凰俯冲");
    public static List<Option> options(GuardianClass kind,GuardianElement element){
        var imported=NativeSequenceAnimations.entries(kind,element,"class");
        if(imported.isEmpty())return List.of();
        var result=new ArrayList<Option>();
        if(kind==GuardianClass.HUNTER){result.add(new Option("射手闪身",null));result.add(new Option("赌徒闪身",null));}
        imported.stream().sorted(Comparator.comparingInt(e->ORDER.indexOf(e.title()))).forEach(e->result.add(new Option(e.title(),e)));
        if(kind==GuardianClass.TITAN&&element==GuardianElement.ARC)result.add(new Option("推进器",null));
        return List.copyOf(result);
    }
    public static boolean available(GuardianClass kind,GuardianElement element){return !NativeSequenceAnimations.entries(kind,element,"class").isEmpty();}
    public static boolean available(ServerPlayer p){var l=GuardianLoadouts.current(p);return available(l.guardianClass(),l.element());}
    private static String key(GuardianLoadout l){return "d2_native_class_"+l.guardianClass().name()+"_"+l.element().getSerializedName();}
    private static String key(ServerPlayer p){return key(GuardianLoadouts.current(p));}
    static void copySelection(net.minecraft.nbt.CompoundTag from,net.minecraft.nbt.CompoundTag to,GuardianLoadout l){String key=key(l);if(from.contains(key,net.minecraft.nbt.Tag.TAG_INT))to.putInt(key,from.getInt(key));}
    public static int choice(ServerPlayer p){return choice(p,GuardianLoadouts.current(p));}
    static int choice(ServerPlayer p,GuardianLoadout l){
        return choice(p,l,options(l.guardianClass(),l.element()));
    }
    private static int choice(ServerPlayer p,GuardianLoadout l,List<Option> options){
        if(options.isEmpty())return 0;
        int fallback=l.guardianClass()==GuardianClass.TITAN?(l.element()==GuardianElement.ARC?(p.getData(ModAttachmentTypes.THRUSTER.get())?2:p.getData(ModAttachmentTypes.RALLY_BARRICADE.get())?1:0):0):ArcClassAbilities.choice(p,"class",l);
        return Math.clamp(p.getPersistentData().contains(key(l))?p.getPersistentData().getInt(key(l)):fallback,0,options.size()-1);
    }
    public static boolean valid(ServerPlayer p,int choice){var l=GuardianLoadouts.current(p);return choice>=0&&choice<options(l.guardianClass(),l.element()).size();}
    public static void select(ServerPlayer p,int choice){
        if(!valid(p,choice))return;p.getPersistentData().putInt(key(p),choice);var l=GuardianLoadouts.current(p);
        if(l.guardianClass()==GuardianClass.TITAN&&l.element()==GuardianElement.ARC){p.setData(ModAttachmentTypes.THRUSTER.get(),choice==2);p.setData(ModAttachmentTypes.RALLY_BARRICADE.get(),choice==1);}
        else if(choice<2)ArcClassAbilities.choose(p,"class",choice);
    }
    public static NativeMeleeAnimations.Entry selected(ServerPlayer p){
        var l=GuardianLoadouts.current(p);var options=options(l.guardianClass(),l.element());
        return options.isEmpty()?null:options.get(choice(p,l,options)).entry();
    }
    public static boolean request(ServerPlayer p,int slot){
        if(slot!=0)return false;
        // Arc barricade/rift continue to emit their existing real deployment events.
        if(GuardianLoadouts.isArc(p))return false;
        var selected=selected(p);if(selected==null)return false;
        NativeMeleeAnimations.requestAction(p,selected);return true;
    }
    private NativeClassAnimations(){}
}
