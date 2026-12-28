package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Named-family source actions. Variant gameplay is an explicit MC adapter;
 * a shared body clip does not prove separate native variant selection. */
public final class NativeSuperAnimations {
    private static final List<NativeMeleeAnimations.Entry> BASE_ENTRIES=List.of(
        new NativeMeleeAnimations.Entry(2722573683L,GuardianClass.HUNTER,GuardianElement.VOID,"暗影箭矢（共享动作）","native_245048_shadowshot_shared_ad8a",NATIVE_SHADOWSHOT,26),
        new NativeMeleeAnimations.Entry(2722573681L,GuardianClass.HUNTER,GuardianElement.VOID,"暗影箭矢：莫比乌斯箭袋（MC变体）","native_245048_shadowshot_shared_ad8a",NATIVE_SHADOWSHOT,26),
        new NativeMeleeAnimations.Entry(1656118681L,GuardianClass.WARLOCK,GuardianElement.VOID,"新星炸弹（共享动作）","native_245048_nova_bomb_shared_ad81",NATIVE_NOVA_BOMB,26),
        new NativeMeleeAnimations.Entry(1656118682L,GuardianClass.WARLOCK,GuardianElement.VOID,"新星炸弹：灾变（MC变体）","native_245048_nova_bomb_shared_ad81",NATIVE_NOVA_BOMB,26),
        new NativeMeleeAnimations.Entry(3769507632L,GuardianClass.HUNTER,GuardianElement.ARC,"风起云涌","native_245048_gathering_storm_abf2",NATIVE_GATHERING_STORM,33),
        new NativeMeleeAnimations.Entry(3769507635L,GuardianClass.HUNTER,GuardianElement.ARC,"风暴边缘","native_245048_storms_edge_acce",NATIVE_STORMS_EDGE,34),
        new NativeMeleeAnimations.Entry(2625980631L,GuardianClass.HUNTER,GuardianElement.STASIS,"沉默狂啸","native_245048_silence_and_squall_ab62",NATIVE_SILENCE_AND_SQUALL,45),
        new NativeMeleeAnimations.Entry(4260353955L,GuardianClass.TITAN,GuardianElement.VOID,"暮光军火","native_245048_twilight_arsenal_ac96",NATIVE_TWILIGHT_ARSENAL,77)
    );
    private static final class Imported {
        static final List<NativeMeleeAnimations.Entry> ENTRIES=entries();
        static final java.util.Map<Integer,NativeMeleeAnimations.Entry> AIR=airEntries();
        private static java.util.Map<Integer,NativeMeleeAnimations.Entry> airEntries(){
            var entries=new java.util.HashMap<Integer,NativeMeleeAnimations.Entry>();
            for(var primary:ENTRIES){
                var pair=alternate(primary);
                if(pair==null)continue;
                for(var b:NativeSequenceAnimations.bindings(primary.kind(),primary.element(),"super",primary.inventoryHash())){
                    if(b.action()==pair.air()&&pair.key().equals(b.sourceKey()))
                        entries.put(b.action(),NativeSequenceAnimations.entry(b));
                }
            }
            return java.util.Map.copyOf(entries);
        }
        private static List<NativeMeleeAnimations.Entry> entries(){
            var result=new java.util.ArrayList<>(BASE_ENTRIES);
            // Existing Arc supers keep their simulation; Definitions replaces cast poses.
            var legacy=java.util.Set.of(119041299L,119041298L,3769507633L,1081893460L);
            var elements=GuardianElement.values();
            for(var kind:GuardianClass.values())for(var element:elements)
                for(var entry:NativeSequenceAnimations.entries(kind,element,"super"))if(!legacy.contains(entry.inventoryHash()))result.add(entry);
            return List.copyOf(result);
        }
    }
    public static List<NativeMeleeAnimations.Entry> options(GuardianClass kind,GuardianElement element){return Imported.ENTRIES.stream().filter(e->e.kind()==kind&&e.element()==element).toList();}
    public static boolean available(GuardianClass kind,GuardianElement element){return !options(kind,element).isEmpty();}
    public static boolean available(ServerPlayer p){return available(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element());}
    public static int offset(GuardianClass kind,GuardianElement element){return element==GuardianElement.ARC&&(kind==GuardianClass.HUNTER||kind==GuardianClass.WARLOCK)?1:0;}
    private static String key(GuardianClass kind,GuardianElement element){return "d2_native_super_"+kind.name()+"_"+element.getSerializedName();}
    private static String key(ServerPlayer p){var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());return key(l.guardianClass(),l.element());}
    /** Preserve configured choices only; paid casts and live sessions never cross player replacement. */
    static void copySelections(ServerPlayer previous,ServerPlayer replacement){
        var before=previous.getPersistentData();var after=replacement.getPersistentData();
        var elements=GuardianElement.values();
        for(var kind:GuardianClass.values())for(var element:elements){
            String name=key(kind,element);
            if(before.contains(name,net.minecraft.nbt.Tag.TAG_INT)){
                int choice=before.getInt(name);
                if(valid(kind,element,choice))after.putInt(name,choice);
            }
        }
    }
    public static int choice(ServerPlayer p){return choice(p,p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()));}
    static int choice(ServerPlayer p,GuardianLoadout l){return Math.clamp(p.getPersistentData().getInt(key(l.guardianClass(),l.element())),0,Math.max(0,options(l.guardianClass(),l.element()).size()+offset(l.guardianClass(),l.element())-1));}
    public static boolean valid(GuardianClass kind,GuardianElement element,int choice){return choice>=0&&choice<options(kind,element).size()+offset(kind,element);}
    public static void select(ServerPlayer p,int choice){var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());if(valid(l.guardianClass(),l.element(),choice))p.getPersistentData().putInt(key(p),choice);}
    public static NativeMeleeAnimations.Entry selected(GuardianClass kind,GuardianElement element,int choice){var entries=options(kind,element);int index=choice-offset(kind,element);return index>=0&&index<entries.size()?entries.get(index):null;}
    public static NativeMeleeAnimations.Entry selected(ServerPlayer p){
        var loadout=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        var kind=loadout.guardianClass();var element=loadout.element();
        if(kind!=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()))return null;
        var entries=options(kind,element);if(entries.isEmpty())return null;
        int offset=offset(kind,element);
        int index=Math.clamp(p.getPersistentData().getInt(key(kind,element)),0,entries.size()+offset-1)-offset;
        return index<0?null:entries.get(index);
    }
    // Each alternate is a second body request of the same inventory, never a loadout slot.
    // 35C7 +600/+9B0 (31602) and 369A +600/+A50 (31583) use the support
    // query 1034D90. Freeze the decision in the action accepted by the server.
    private record AirCast(int ground,int air,String key) {}
    private static final AirCast DAYBREAK=new AirCast(87,98,"714DAF2F");
    private static final AirCast QUAKE=new AirCast(122,126,"BCC952E0");
    private static final AirCast WRATH=new AirCast(123,124,"F328EF74");
    private static AirCast alternate(NativeMeleeAnimations.Entry selected){
        if(selected==null)return null;
        var pair=switch((int)selected.inventoryHash()){
            case (int)NativeWarlockSuperMovement.DAYBREAK -> DAYBREAK;
            case 2021620139 -> QUAKE;
            case (int)3683904166L -> WRATH;
            default -> null;
        };
        return pair!=null&&selected.action()==pair.ground()?pair:null;
    }
    public static NativeMeleeAnimations.Entry castEntry(ServerPlayer p){
        var selected=selected(p);
        var pair=alternate(selected);
        if(pair==null||p.onGround())return selected;
        if(pair!=DAYBREAK&&!unsupported(p,p.getKnownMovement()))return selected;
        return selectedAction(p,pair.air());
    }
    /** MC collision equivalent of the 100 ms support prediction. */
    static boolean unsupported(ServerPlayer owner,net.minecraft.world.phys.Vec3 velocity){
        if(owner.onGround())return false;
        var travel=velocity.scale(2).add(0,-2*owner.getGravity(),0);
        if(travel.y>=0)return true;
        var sweep=travel.add(0,-1e-6,0);
        var allowed=net.minecraft.world.entity.Entity.collideBoundingBox(owner,sweep,owner.getBoundingBox(),owner.level(),java.util.List.of());
        return allowed.y<=sweep.y;
    }
    public static NativeMeleeAnimations.Entry selectedAction(ServerPlayer p,int action){
        var selected=selected(p);
        if(selected==null||selected.action()==action)return selected;
        var pair=alternate(selected);
        if(pair==null||pair.air()!=action)return null;
        return Imported.AIR.get(action);
    }
    static boolean matchesAirCast(ServerPlayer p,NativeMeleeAnimations.Entry entry){
        return Imported.AIR.containsKey(entry.action())&&entry.equals(selectedAction(p,entry.action()));
    }
    public static NativeMeleeAnimations.Entry action(int action){for(var e:Imported.ENTRIES)if(e.action()==action)return e;return null;}
    public static boolean nativeAction(int action){
        return action>=NATIVE_SHADOWSHOT&&action<=NATIVE_STORMS_EDGE||action==NATIVE_SILENCE_AND_SQUALL||action==NATIVE_TWILIGHT_ARSENAL||action>=77&&action(action)!=null
            ||Imported.AIR.containsKey(action);
    }
    // AD81's accepted prefix includes pelvis and both upper legs. Missing tail
    // controls make its pose incomplete; they do not make it an upper-body action.
    public static boolean upperBodyOnly(int action){return false;}
    /** Explicit MC variants reuse their family's existing body/held prop.
     * This mapping is not evidence of a variant-specific native resource. */
    public static long heldPropFamily(long inventoryHash){return switch((int)inventoryHash){
        case (int)2722573681L->2722573683L;
        case 375052469->375052468L; // Both configured Golden branches own actor80C2E045.
        case (int)1656118682L->1656118681L;
        default->inventoryHash;
    };}
    private NativeSuperAnimations(){}
}
