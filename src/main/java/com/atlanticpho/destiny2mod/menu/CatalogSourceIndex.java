package com.atlanticpho.destiny2mod.menu;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.armor.ArmorCatalog;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;

/** Read-only possible-source index. Never rolls tables, awards progress, or executes functions. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class CatalogSourceIndex {
    public record Source(String kind,Component title,String detail,String reference) {}

    private static Map<Item,List<Source>> cached=Map.of();
    public static List<Source> describe(net.minecraft.server.level.ServerPlayer player,Item item){
        var rows=new ArrayList<>(describe(player.server,item));
        // Quest visibility and rewards can change without a resource reload. Read the live team view.
        rows.addAll(FtbQuestSources.describe(player,item));
        return List.copyOf(rows);
    }
    @SubscribeEvent public static void start(net.neoforged.neoforge.event.server.ServerStartedEvent e){cached=build(e.getServer());}
    @SubscribeEvent public static void reload(net.neoforged.neoforge.event.OnDatapackSyncEvent e){
        if(e.getPlayer()==null)cached=build(e.getPlayerList().getServer());
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){cached=Map.of();}
    public static List<Source> describe(MinecraftServer server,Item item){
        return cached.getOrDefault(item,List.of());
    }
    private static void add(Map<Item,List<Source>> index,Item item,Source row){
        if(item==net.minecraft.world.item.Items.AIR)return;
        var rows=index.computeIfAbsent(item,k->new ArrayList<>());if(!rows.contains(row))rows.add(row);
    }
    private static Source row(String kind,String title,String detail,String ref){return new Source(kind,Component.literal(title),detail,ref);}
    private static Map<Item,List<Source>> build(MinecraftServer server){
        var index=new HashMap<Item,List<Source>>();
        // Includes KubeJS additions/replacements under any namespace, after recipe scripts have run.
        for(var holder:server.getRecipeManager().getRecipes()){
            var recipe=holder.value();var result=recipe.getResultItem(server.registryAccess());if(result.isEmpty())continue;
            String type=BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()).toString();
            add(index,result.getItem(),row("recipe",recipeName(type),"产出 ×"+result.getCount(),holder.id().toString()));
        }
        var tables=new TreeMap<ResourceLocation,JsonElement>();
        var ops=RegistryOps.create(JsonOps.INSTANCE,server.reloadableRegistries().get());
        var registry=server.reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE);
        for(var id:registry.keySet()){
            var encoded=LootTable.DIRECT_CODEC.encodeStart(ops,registry.get(id));
            encoded.result().ifPresent(json->tables.put(id,json));
            encoded.error().ifPresent(error->Destiny2Mod.LOGGER.debug("Catalog cannot inspect loot table {}: {}",id,error.message()));
        }
        for(var entry:tables.entrySet()){
            var items=tableItems(entry.getKey(),tables,new HashSet<>(),0);
            Source source=tableSource(entry.getKey());for(var item:items)add(index,item,source);
        }
        for(var advance:server.getAdvancements().getAllAdvancements()){
            var display=advance.value().display();if(display.isEmpty()||display.get().isHidden())continue;
            for(var table:advance.value().rewards().loot())for(var item:tableItems(table.location(),tables,new HashSet<>(),0))
                add(index,item,new Source("advancement",display.get().getTitle(),"完成进度后抽取奖励",advance.id().toString()));
        }
        // These rewards are produced by event handlers, not data-pack loot tables.
        for(var gun:GunItem.randomDropPool())add(index,gun.get(),row("combat","敌对生物与首领","玩家击杀时有机会掉落；巡逻任务敌人除外","destiny2mod:monster_equipment"));
        for(var armor:ModRegistry.TECHSEC_ARMOR.values())add(index,armor.get(),row("combat","敌对生物与首领","随机装备奖励；职业跟随获奖玩家","destiny2mod:monster_equipment"));
        for(var set:ArmorCatalog.ALL)for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values()){
            var registered=ModRegistry.GUARDIAN_ARMOR.get(set.id()+"/"+slot.suffix);if(registered==null)continue;
            if(ArmorCatalog.collectionSet(set.id()))add(index,registered.get(),row("creative","创造模式","模组物品栏与护甲指令","destiny2mod:collection_armor"));
            else if(set.id().equals(ArmorCatalog.techsecStyle(set.clazz())))
                add(index,registered.get(),row("combat","敌对生物与首领","随机装备奖励；职业跟随获奖玩家","destiny2mod:monster_equipment"));
            else if(set.exotic())add(index,registered.get(),row("combat","凋零／末影龙","泰坦有机会获得异域胸甲","destiny2mod:boss_armor"));
            else {
                add(index,registered.get(),row("combat","敌对生物与首领","已选择"+set.clazz().label()+"职业时有机会掉落","destiny2mod:class_armor"));
                add(index,registered.get(),row("patrol","巡逻奖励箱","完成巡逻并领取；对应职业护甲随机奖励","destiny2mod:patrol"));
            }
        }
        add(index,ModRegistry.MINDBENDERS_GUN.get(),row("combat","凋零／末影龙","玩家击杀奖励：专家版本","destiny2mod:adept_reward"));
        add(index,com.atlanticpho.destiny2mod.workshop.Workshop.material("ascendant_alloy"),row("combat","凋零／末影龙","玩家击杀奖励","destiny2mod:boss_material"));
        add(index,net.minecraft.world.item.Items.COPPER_INGOT,row("patrol","巡逻奖励箱","完成巡逻并领取","destiny2mod:patrol"));
        index.replaceAll((item,rows)->rows.stream().sorted(Comparator.comparingInt((Source s)->switch(s.kind){case "patrol","combat"->0;case "advancement"->1;case "recipe"->2;default->3;}).thenComparing(Source::reference)).toList());
        return Map.copyOf(index);
    }
    public static String recipeName(String id){return switch(id){
        case "minecraft:crafting"->"工作台合成";case "minecraft:smelting"->"熔炉";case "minecraft:blasting"->"高炉";case "minecraft:smoking"->"烟熏炉";
        case "minecraft:campfire_cooking"->"营火烹饪";case "minecraft:stonecutting"->"切石机";case "minecraft:smithing"->"锻造台";default->"配方 · "+id;};}
    private static Source tableSource(ResourceLocation id){
        String path=id.getPath();
        if(id.toString().equals("destiny2mod:rewards/walker/standard"))return row("loot","地行者战利品","参与击败普通地行者；按奖励表抽取",id.toString());
        if(id.toString().equals("destiny2mod:rewards/walker/elite"))return row("loot","精英地行者战利品","参与击败精英地行者；按奖励表抽取",id.toString());
        if(path.startsWith("entities/")){
            var type=BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath(id.getNamespace(),path.substring(9)));
            if(type.isPresent())return new Source("loot",type.get().getDescription(),"可能掉落；需满足战利品表条件",id.toString());
        }
        if(path.startsWith("blocks/")){
            var block=BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(id.getNamespace(),path.substring(7)));
            if(block.isPresent())return new Source("loot",block.get().getName(),"方块掉落；需满足工具及战利品表条件",id.toString());
        }
        return row("loot","战利品表", "可能产出；具体入口及条件以该表为准",id.toString());
    }
    /** Traverses standard entry structure only; item IDs in conditions/functions are not outputs. */
    public static Set<Item> tableItems(ResourceLocation id,Map<ResourceLocation,JsonElement> tables,Set<ResourceLocation> path,int depth){
        var result=new LinkedHashSet<Item>();if(depth>64||!path.add(id))return result;
        try{var json=tables.get(id);if(json!=null&&json.isJsonObject())table(json.getAsJsonObject(),tables,path,depth,result);}finally{path.remove(id);}return result;
    }
    private static void table(JsonObject table,Map<ResourceLocation,JsonElement> tables,Set<ResourceLocation> path,int depth,Set<Item> out){
        if(depth>64)return;
        if(table.has("pools")&&table.get("pools").isJsonArray())for(var p:table.getAsJsonArray("pools"))if(p.isJsonObject()){
            var pool=p.getAsJsonObject();if(zero(pool,"rolls")&&!pool.has("bonus_rolls"))continue;
            if(pool.has("entries")&&pool.get("entries").isJsonArray())for(var e:pool.getAsJsonArray("entries"))entry(e,tables,path,depth+1,out);
        }
    }
    private static boolean zero(JsonObject object,String key){try{return object.has(key)&&object.get(key).isJsonPrimitive()&&object.get(key).getAsJsonPrimitive().isNumber()&&object.get(key).getAsDouble()<=0;}catch(RuntimeException ignored){return false;}}
    private static void entry(JsonElement json,Map<ResourceLocation,JsonElement> tables,Set<ResourceLocation> path,int depth,Set<Item> out){
        if(depth>64||!json.isJsonObject())return;var e=json.getAsJsonObject();if(zero(e,"weight"))return;
        String type=e.has("type")?e.get("type").getAsString():"";
        switch(type){
            case "minecraft:item"->{var id=identifier(e.get("name"));if(id!=null)BuiltInRegistries.ITEM.getOptional(id).ifPresent(out::add);}
            case "minecraft:tag"->{var id=identifier(e.get("name"));if(id!=null)BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM,id)).ifPresent(tag->tag.forEach(item->out.add(item.value())));}
            case "minecraft:loot_table"->{var value=e.has("value")?e.get("value"):e.get("name");var id=identifier(value);if(id!=null)out.addAll(tableItems(id,tables,path,depth+1));else if(value!=null&&value.isJsonObject())table(value.getAsJsonObject(),tables,path,depth+1,out);}
            case "minecraft:alternatives","minecraft:sequence","minecraft:group"->{if(e.has("children")&&e.get("children").isJsonArray())for(var child:e.getAsJsonArray("children"))entry(child,tables,path,depth+1,out);}
            default->{} // Dynamic/custom providers need an explicit adapter; never generate loot to guess.
        }
    }
    private static ResourceLocation identifier(JsonElement value){return value!=null&&value.isJsonPrimitive()&&value.getAsJsonPrimitive().isString()?ResourceLocation.tryParse(value.getAsString()):null;}
    private CatalogSourceIndex(){}
}
