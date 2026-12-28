package com.atlanticpho.destiny2mod.sanctuary.quest;

import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.*;
import java.io.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/** Resource preparation owns IO, JSON parsing and invariant checks; gameplay reads the published snapshot. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class QuestCatalog extends SimplePreparableReloadListener<QuestCatalog.Snapshot> {
    public record Settings(int weekDays,String clock,long realDaySeconds){
        public Settings {if(weekDays<1||weekDays>365||realDaySeconds<60||!Set.of("game_days","played_time","real_time").contains(clock))
            throw new IllegalArgumentException("Invalid sanctuary calendar");}
    }
    public record ActivityReputation(String vendor,int amount){public ActivityReputation{if(vendor.isBlank()||amount<1)throw new IllegalArgumentException("Invalid activity reputation");}}
    public record Snapshot(Map<String,QuestDefinition> definitions,Map<String,List<QuestDefinition>> vendors,Settings settings,Map<String,List<GunItem>> rankWeapons,Map<String,ActivityReputation> activityReputation) {}
    private static volatile Snapshot current=new Snapshot(Map.of(),Map.of(),new Settings(7,"game_days",86400),Map.of(),Map.of());
    public static Snapshot current(){return current;}
    static void clear(){current=new Snapshot(Map.of(),Map.of(),new Settings(7,"game_days",86400),Map.of(),Map.of());}
    @SubscribeEvent public static void register(AddReloadListenerEvent event){event.addListener(new QuestCatalog());}
    @Override protected Snapshot prepare(ResourceManager manager,ProfilerFiller profiler){
        var definitions=new LinkedHashMap<String,QuestDefinition>();var settings=new Settings(7,"game_days",86400);var activityReputation=new HashMap<String,ActivityReputation>();
        var entries=new TreeMap<>(manager.listResources("sanctuary",id->id.getNamespace().equals(Destiny2Mod.MODID)&&id.getPath().endsWith(".json")));
        for(var entry:entries.entrySet()){
            try(var reader=entry.getValue().openAsReader()){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                if(root.has("calendar")){var c=root.getAsJsonObject("calendar");settings=new Settings(integer(c,"week_days",7),str(c,"clock","game_days"),integer(c,"real_day_seconds",86400));}
                if(root.has("activity_reputation"))for(var raw:root.getAsJsonArray("activity_reputation")){
                    var activity=raw.getAsJsonObject();String id=str(activity,"activity","");
                    if(id.isBlank()||activityReputation.putIfAbsent(id,new ActivityReputation(str(activity,"vendor",""),integer(activity,"amount",0)))!=null)
                        throw new IllegalArgumentException("Duplicate or empty activity reputation "+id);}
                if(!root.has("quests"))continue;
                for(var raw:root.getAsJsonArray("quests")){
                    var j=raw.getAsJsonObject();var os=new ArrayList<QuestDefinition.Objective>();
                    for(var value:j.getAsJsonArray("objectives")){var o=value.getAsJsonObject();
                        os.add(new QuestDefinition.Objective(str(o,"event",""),str(o,"text",""),integer(o,"target",1),
                            strings(o,"any_of"),strings(o,"all_of"),bool(o,"distinct",false),integer(o,"distinct_minimum",1),decimal(o,"min_distance",0),integer(o,"max_y",Integer.MAX_VALUE)));}
                    var r=j.getAsJsonObject("reward");var items=new ArrayList<QuestDefinition.ItemReward>();
                    if(r.has("items"))for(var value:r.getAsJsonArray("items")){var item=value.getAsJsonObject();String id=str(item,"item","");
                        var resolved=BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(()->new IllegalArgumentException("Unknown reward "+id));
                        if(resolved!=Items.AIR)items.add(new QuestDefinition.ItemReward(id,integer(item,"count",1),resolved));}
                    var definition=new QuestDefinition(str(j,"id",""),str(j,"vendor",""),str(j,"kind","daily"),str(j,"title",""),str(j,"description",""),
                        str(j,"icon","bounty"),str(j,"unavailable_reason",""),str(j,"completion_activity",""),os,
                        new QuestDefinition.Reward(integer(r,"reputation",0),integer(r,"glimmer",0),integer(r,"dust",0),items,bool(r,"armor",false)));
                    if(definitions.putIfAbsent(definition.id(),definition)!=null)throw new IllegalArgumentException("Duplicate quest "+definition.id());
                }
            }catch(Exception e){throw new IllegalStateException("Invalid sanctuary resource "+entry.getKey(),e);}
        }
        var vendors=new LinkedHashMap<String,List<QuestDefinition>>();
        for(var d:definitions.values())vendors.computeIfAbsent(d.vendor(),ignored->new ArrayList<>()).add(d);
        vendors.replaceAll((key,value)->List.copyOf(value));
        var rankWeapons=new HashMap<String,List<GunItem>>();
        for(var entry:vendors.entrySet()){
            var pool=new LinkedHashSet<GunItem>();
            for(var definition:entry.getValue())for(var reward:definition.reward().items())
                if(reward.resolved() instanceof GunItem gun)pool.add(gun);
            if(!pool.isEmpty())rankWeapons.put(entry.getKey(),List.copyOf(pool));
        }
        if(vendors.containsKey("banshee44")&&!rankWeapons.containsKey("banshee44"))throw new IllegalArgumentException("Banshee requires a registered weapon reward pool");
        for(var reward:activityReputation.values())if(!vendors.containsKey(reward.vendor()))throw new IllegalArgumentException("Unknown activity reputation vendor "+reward.vendor());
        return new Snapshot(Collections.unmodifiableMap(definitions),Collections.unmodifiableMap(vendors),settings,Map.copyOf(rankWeapons),Map.copyOf(activityReputation));
    }
    @Override protected void apply(Snapshot next,ResourceManager manager,ProfilerFiller profiler){current=next;}
    private static String str(JsonObject n,String key,String value){return n.has(key)?n.get(key).getAsString():value;}
    private static int integer(JsonObject n,String key,int value){return n.has(key)?n.get(key).getAsBigDecimal().intValueExact():value;}
    private static double decimal(JsonObject n,String key,double value){return n.has(key)?n.get(key).getAsDouble():value;}
    private static boolean bool(JsonObject n,String key,boolean value){return n.has(key)?n.get(key).getAsBoolean():value;}
    private static Set<String> strings(JsonObject n,String key){var values=new LinkedHashSet<String>();if(n.has(key))for(var value:n.getAsJsonArray(key))values.add(value.getAsString());return values;}
}

