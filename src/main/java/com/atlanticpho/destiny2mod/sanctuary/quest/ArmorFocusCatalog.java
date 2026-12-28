package com.atlanticpho.destiny2mod.sanctuary.quest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import java.util.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.*;

/** Project the resolved, enumerable loot table into immutable, source-specific item lists. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class ArmorFocusCatalog {
    private static final ResourceKey<LootTable> TABLE=ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.parse("destiny2mod:rewards/npc/armor"));
    public record Offer(ResourceLocation id,Item item,GuardianClass guardian,ArmorSlot slot,String style) {
        static Offer of(Item item){
            var id=BuiltInRegistries.ITEM.getKey(item);
            if(item==Items.AIR)return null;
            if(!(item instanceof D2ArmorPiece piece)){
                // Only an explicit external tag addition can opt an ordinary item into this pool.
                return id.getNamespace().equals(Destiny2Mod.MODID)?null:new Offer(id,item,null,null,null);
            }
            var stack=item.getDefaultInstance();
            if(!ArmorProgress.identity(stack).filter(id::equals).isPresent()||ArmorEquipment.exotic(stack))return null;
            var data=stack.get(ModDataComponents.ARMOR_DATA.get());
            String style=data.setId().equals("techsec")?ArmorCatalog.techsecStyle(data.guardianClass()):data.setId();
            return new Offer(id,item,data.guardianClass(),piece.armorSlot(),style);
        }
        ItemStack roll(net.minecraft.server.level.ServerPlayer p,int tier,int light,Random random){
            if(slot==null)return new ItemStack(item);
            if(style.equals("techsec"))return ArmorItems.create(slot,tier,guardian,
                    com.atlanticpho.destiny2mod.ghost.GhostMods.roll(p,random),light,random);
            return ArmorItems.create(p,style,slot,tier,light,random);
        }
    }
    public record Snapshot(Map<String,List<Offer>> sources) {
        public List<Offer> regular(String vendor,GuardianClass guardian){
            return sources.getOrDefault(vendor+"/regular",List.of()).stream()
                    .filter(o->o.guardian==null||o.guardian==guardian).toList();
        }
    }
    private static Snapshot current=new Snapshot(Map.of());
    public static Snapshot current(){return current;}
    @SubscribeEvent public static void start(ServerStartedEvent event){reload(event.getServer());}
    @SubscribeEvent public static void sync(OnDatapackSyncEvent event){
        if(event.getPlayer()==null)reload(event.getPlayerList().getServer());
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){current=new Snapshot(Map.of());}

    static void reload(MinecraftServer server){
        var registries=server.reloadableRegistries();
        var table=registries.getLootTable(TABLE);
        try{
            var json=LootTable.DIRECT_CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE,registries.get()),table)
                    .getOrThrow().getAsJsonObject();
            current=compile(json,tag->BuiltInRegistries.ITEM.getTag(tag)
                    .map(set->set.stream().map(holder->holder.value()).toList()).orElse(List.of()));
        }catch(RuntimeException ex){
            current=new Snapshot(Map.of());
            Destiny2Mod.LOGGER.error("Cannot enumerate NPC armor loot table {}",TABLE.location(),ex);
        }
    }

    // Reject weighted, conditional and function-modified entries instead of silently bypassing their rules.
    static Snapshot compile(JsonObject table,java.util.function.Function<TagKey<Item>,List<Item>> items){
        var result=new LinkedHashMap<String,List<Offer>>();
        if(nonempty(table,"functions"))throw new IllegalArgumentException("table functions");
        if(!table.has("pools"))return new Snapshot(Map.of());
        for(var raw:table.getAsJsonArray("pools")){
            var pool=raw.getAsJsonObject();
            if(nonempty(pool,"conditions")||nonempty(pool,"functions")||!number(pool,"rolls",1)
                    ||!number(pool,"bonus_rolls",0)||pool.getAsJsonArray("entries").size()!=1)
                throw new IllegalArgumentException("Expected one unmodified tag per source");
            var e=pool.getAsJsonArray("entries").get(0).getAsJsonObject();
            if(!"minecraft:tag".equals(e.get("type").getAsString())||!e.get("expand").getAsBoolean()
                    ||nonempty(e,"conditions")||nonempty(e,"functions")||!number(e,"weight",1)||!number(e,"quality",0))
                throw new IllegalArgumentException("Non-enumerable NPC armor entry");
            var name=ResourceLocation.parse(e.get("name").getAsString());
            if(!name.getNamespace().equals(Destiny2Mod.MODID)||!name.getPath().matches("rewards/npc/[a-z0-9_]+/[a-z0-9_]+"))
                throw new IllegalArgumentException("Invalid NPC armor tag "+name);
            String source=name.getPath().substring("rewards/npc/".length());
            var offers=items.apply(TagKey.create(Registries.ITEM,name)).stream().distinct().map(Offer::of)
                    .filter(Objects::nonNull).sorted(Comparator.comparing(o->o.id.toString())).toList();
            if(result.putIfAbsent(source,offers)!=null)throw new IllegalArgumentException("Duplicate source "+source);
        }
        return new Snapshot(Map.copyOf(result));
    }
    private static boolean nonempty(JsonObject o,String key){return o.has(key)&&!o.getAsJsonArray(key).isEmpty();}
    private static boolean number(JsonObject o,String key,int expected){return !o.has(key)||o.get(key).getAsDouble()==expected;}
    private ArmorFocusCatalog(){}
}
