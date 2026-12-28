package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.network.SkillLoadoutPacket;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

/** Display choices have their own item identities even where gameplay is still pending. */
public final class GuardianBranchPreview {
    public record Entry(long inventoryHash,String name,GuardianElement hudElement) {}
    private record Branch(GuardianClass kind,GuardianElement element) {}
    public static final List<String> SLOTS=List.of("super","class","movement","melee","grenade");
    private static final String SAVED="d2_guardian_display_choices";
    private static final Map<Branch,List<List<Entry>>> BRANCHES=load();

    private static Map<Branch,List<List<Entry>>> load(){
        var result=new HashMap<Branch,List<List<Entry>>>();
        try(var stream=GuardianBranchPreview.class.getResourceAsStream("/data/destiny2mod/guardian_branch_previews.json");
            var reader=new InputStreamReader(java.util.Objects.requireNonNull(stream),StandardCharsets.UTF_8)){
            for(var row:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("branches")){
                var branch=row.getAsJsonObject();
                var kind=GuardianClass.valueOf(branch.get("character_class").getAsString().toUpperCase(Locale.ROOT));
                var element=GuardianElement.byId(branch.get("element").getAsString()).orElseThrow();
                var slots=new ArrayList<List<Entry>>();
                for(String name:SLOTS){
                    var options=new ArrayList<Entry>();
                    for(var item:branch.getAsJsonObject("slots").getAsJsonArray(name)){
                        var data=item.getAsJsonObject();
                        var hudElement=data.has("hud_element")?GuardianElement.byId(data.get("hud_element").getAsString()).orElseThrow():null;
                        options.add(new Entry(data.get("inventory_hash").getAsLong(),data.get("name").getAsString(),hudElement));
                    }
                    slots.add(List.copyOf(options));
                }
                result.put(new Branch(kind,element),List.copyOf(slots));
            }
        }catch(IOException e){throw new IllegalStateException("Reading Guardian branch choices",e);}
        return Map.copyOf(result);
    }
    /** FML invokes this to initialize BRANCHES before requests arrive. */
    static void prepare(){}
    public static List<Entry> options(GuardianClass kind,GuardianElement element,int slot){
        var branch=BRANCHES.get(new Branch(kind,element));
        return branch==null||slot<0||slot>=SLOTS.size()?List.of():branch.get(slot);
    }
    private static String savedKey(GuardianLoadout loadout,int slot){
        return loadout.guardianClass().getSerializedName()+"/"+loadout.element().getSerializedName()+"/"+SLOTS.get(slot);
    }
    static boolean select(CompoundTag data,GuardianLoadout loadout,int slot,int index){
        var options=options(loadout.guardianClass(),loadout.element(),slot);
        if(index<0||index>=options.size())return false;
        var saved=data.getCompound(SAVED);
        saved.putLong(savedKey(loadout,slot),options.get(index).inventoryHash());
        data.put(SAVED,saved);
        return true;
    }
    static SkillLoadoutPacket snapshot(CompoundTag data,GuardianLoadout loadout){
        CompoundTag saved=data.getCompound(SAVED);
        int[] indices=new int[SLOTS.size()];
        for(int slot=0;slot<indices.length;slot++){
            var options=options(loadout.guardianClass(),loadout.element(),slot);
            long hash=saved.getLong(savedKey(loadout,slot));
            for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash){indices[slot]=i;break;}
        }
        return new SkillLoadoutPacket(loadout.guardianClass().ordinal(),indices[0],indices[1],indices[2],indices[3],indices[4]);
    }
    static void copySelections(ServerPlayer previous,ServerPlayer replacement){
        var saved=previous.getPersistentData();
        if(saved.contains(SAVED,Tag.TAG_COMPOUND))replacement.getPersistentData().put(SAVED,saved.getCompound(SAVED).copy());
    }
    private GuardianBranchPreview(){}
}
