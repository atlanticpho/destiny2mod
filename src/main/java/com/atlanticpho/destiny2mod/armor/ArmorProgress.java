package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.sanctuary.quest.QuestSavedData;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Owned by one world/account, never by an entity or the current class selection. */
public final class ArmorProgress {
    private final Set<String> acquired=new TreeSet<>(), collection=new TreeSet<>(),
            ornaments=new TreeSet<>(), achievements=new TreeSet<>(), focus=new TreeSet<>();
    private CompoundTag extra=new CompoundTag();
    private boolean future;
    private final Runnable changed;
    private ArmorProgress(Runnable changed){this.changed=Objects.requireNonNull(changed);}
    private boolean dirty(boolean modified){
        if(modified)changed.run();
        return modified;
    }

    /** Canonical registered item id. Old class-neutral Techsec stacks retain their original id on disk. */
    public static Optional<ResourceLocation> identity(ItemStack stack) {
        if (!(stack.getItem() instanceof D2ArmorPiece piece) || !ArmorEquipment.validIdentity(piece.armorSlot(),stack))
            return Optional.empty();
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());
        if(data.setId().equals("techsec"))
            return Optional.of(ResourceLocation.fromNamespaceAndPath("destiny2mod",
                    "armor_"+ArmorCatalog.techsecStyle(data.guardianClass())+"_"+piece.armorSlot().suffix));
        return Optional.of(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static void received(ServerPlayer player,ItemStack stack) {
        if(stack.isEmpty() || !(stack.getItem() instanceof D2ArmorPiece))return;
        identity(stack).ifPresent(id->{
            var save=QuestSavedData.get(player.serverLevel());
            save.account(player.getUUID()).armor.record(id);
        });
    }

    private boolean record(ResourceLocation id) {
        if(future)return false;
        String key=id.toString();
        boolean first=acquired.add(key);
        return dirty(collection.add(key)||first);
    }
    public boolean acquired(ResourceLocation id){return acquired.contains(id.toString());}
    public boolean collected(ResourceLocation id){return collection.contains(id.toString());}
    public boolean permanent(ResourceLocation id){return ornaments.contains(id.toString());}
    public boolean achievement(ResourceLocation id){return achievements.contains(id.toString());}
    public boolean canFocus(ResourceLocation source,ResourceLocation id){return focus.contains(source+"|"+id);}

    // Only server-validated rewards may grant source-specific eligibility.
    public boolean qualify(ResourceLocation source,ResourceLocation id){
        return dirty(acquired(id)&&focus.add(source+"|"+id));
    }
    public boolean award(ResourceLocation achievement){return dirty(!future&&achievements.add(achievement.toString()));}
    public boolean unlock(ResourceLocation id,BooleanSupplier consumeFibre) {
        if(!collected(id)||permanent(id))return false;
        var item=BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if(!(item instanceof D2ArmorPiece)||ArmorEquipment.exotic(item.getDefaultInstance()))return false;
        return dirty(consumeFibre.getAsBoolean()&&ornaments.add(id.toString()));
    }
    public CompoundTag save(){
        var n=extra.copy();
        if(future)return n;
        n.putInt("Version",1);
        write(n,"Acquired",acquired);write(n,"Collection",collection);write(n,"Permanent",ornaments);
        write(n,"Achievements",achievements);write(n,"Focus",focus);
        return n;
    }
    public static ArmorProgress load(CompoundTag n,Runnable changed){
        var p=new ArmorProgress(changed);
        p.extra=n.copy();
        p.future=n.getInt("Version")>1;
        if(!p.future){
            p.read("Acquired",p.acquired);p.read("Collection",p.collection);p.read("Permanent",p.ornaments);
            p.read("Achievements",p.achievements);p.read("Focus",p.focus);
        }
        return p;
    }
    private void read(String key,Set<String> into){
        for(var raw:extra.getList(key,Tag.TAG_STRING))into.add(raw.getAsString());
        extra.remove(key);
    }
    private static void write(CompoundTag n,String key,Set<String> from){
        var list=new ListTag();for(String value:from)list.add(StringTag.valueOf(value));n.put(key,list);
    }
}
