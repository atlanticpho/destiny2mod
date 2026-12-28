package com.atlanticpho.destiny2mod.sanctuary.quest;

import java.util.*;
import com.mojang.serialization.DynamicOps;
import com.atlanticpho.destiny2mod.armor.ArmorProgress;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** Save-owned player ledger survives logout, death, dimensions and NPC entity replacement. */
public final class QuestSavedData extends SavedData {
    public long day,week,calendarTicks,clockRaw,clockRemainder,clockRealSeconds,cycleStartTick;
    public String clockMode="";
    public int cycleDays;
    public final Map<UUID,Account> accounts=new LinkedHashMap<>();
    public final Map<String,Set<Long>> placedOres=new HashMap<>();
    public static QuestSavedData get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(
        new Factory<>(QuestSavedData::new,QuestSavedData::load),"destiny2_sanctuary_quests");}
    public Account account(UUID player){return accounts.computeIfAbsent(player,ignored->new Account(this,new CompoundTag()));}
    public static final class Account {
        public final ArmorProgress armor;
        public Account(QuestSavedData owner){this(owner,new CompoundTag());}
        private Account(QuestSavedData owner,CompoundTag progress){
            armor=ArmorProgress.load(progress,owner::setDirty);
        }
        // Persist the concrete result, including temporarily unavailable datapack items.
        public final Map<String,CompoundTag> focusOrders=new LinkedHashMap<>();
        public final Set<String> met=new LinkedHashSet<>(),inspected=new HashSet<>();
        public final Map<String,List<Set<Long>>> inspectedProjects=new HashMap<>();
        public final Map<String,List<Long>> inspectedAreas=new HashMap<>();
        public final Map<String,Integer> reputation=new HashMap<>(),prestige=new HashMap<>();
        public final Map<String,Long> dailyReceipts=new HashMap<>(),weeklyReceipts=new HashMap<>();
        public final Map<UUID,Task> tasks=new LinkedHashMap<>();
        public final Set<UUID> activityReceipts=new LinkedHashSet<>();
        // Each entry is one sealed engram. Milestones never fund a focus order.
        public final Map<String,List<ItemStack>> rankRewards=new HashMap<>();
        public final Map<String,List<ItemStack>> rankBonuses=new HashMap<>();
        // Unreadable rolls are not spendable engrams. Keep legacy mixed rolls separate until decoded.
        private CompoundTag unavailableRanks,unavailableBonuses,unavailableLegacy;
        public int engrams(String vendor){return rankRewards.getOrDefault(vendor,List.of()).size();}
        boolean spendEngram(String vendor){
            var queue=rankRewards.get(vendor);
            if(queue==null||queue.isEmpty())return false;
            queue.removeFirst();
            if(queue.isEmpty())rankRewards.remove(vendor);
            return true;
        }
        public final Map<UUID,Map<String,Integer>> reportKills=new HashMap<>();
        public long reportWeek=-1;
        public int reportsCompleted;
    }
    public static final class Task {
        public UUID id=UUID.randomUUID();
        public QuestDefinition definition;
        public long acceptedDay,acceptedWeek;
        long armorSeed;
        String armorClass="";
        public int[] progress;
        public final Map<Integer,Set<String>> distinct=new HashMap<>();
        public final Map<Integer,Map<String,Integer>> grouped=new HashMap<>();
        public boolean complete,currencyPaid;
        public final List<ItemStack> pending=new ArrayList<>();
        ListTag unavailablePending;
        // Index in this task's saved definition, never in the current catalogue.
        int nextReward=-1;
        Task(QuestDefinition definition,long day,long week){this.definition=definition;acceptedDay=day;acceptedWeek=week;progress=new int[definition.objectives().size()];}
        public boolean done(){for(int i=0;i<progress.length;i++)if(progress[i]<definition.objectives().get(i).target())return false;return true;}
        public CompoundTag save(HolderLookup.Provider lookup){
            var n=new CompoundTag();n.putUUID("Id",id);n.put("Definition",definition.save());n.putLong("Day",acceptedDay);n.putLong("Week",acceptedWeek);
            if(definition.reward().armor()){
                n.putLong("ArmorSeed",armorSeed);
                if(!armorClass.isEmpty())n.putString("ArmorClass",armorClass);
            }
            n.putIntArray("Progress",progress);n.putBoolean("Complete",complete);n.putBoolean("CurrencyPaid",currencyPaid);
            var seen=new CompoundTag();distinct.forEach((k,v)->seen.put(Integer.toString(k),QuestDefinition.strings(new TreeSet<>(v))));n.put("Distinct",seen);
            var groups=new CompoundTag();grouped.forEach((k,v)->groups.put(Integer.toString(k),writeInts(v)));n.put("Grouped",groups);
            var items=new ListTag();for(var s:pending)if(!s.isEmpty())items.add(s.save(lookup));
            if(unavailablePending!=null)items.addAll(unavailablePending);
            if(nextReward>=0)n.putInt("NextReward",nextReward);
            n.put("Pending",items);return n;
        }
        static Task load(CompoundTag n,DynamicOps<Tag> ops){
            var t=new Task(QuestDefinition.load(n.getCompound("Definition")),n.getLong("Day"),n.getLong("Week"));t.id=n.getUUID("Id");
            // Existing tasks used their UUID to choose the slot when completed.
            t.armorSeed=n.contains("ArmorSeed")?n.getLong("ArmorSeed"):t.id.getMostSignificantBits()^t.id.getLeastSignificantBits();
            t.armorClass=n.getString("ArmorClass");
            var p=n.getIntArray("Progress");System.arraycopy(p,0,t.progress,0,Math.min(p.length,t.progress.length));
            t.complete=n.getBoolean("Complete");t.currencyPaid=n.getBoolean("CurrencyPaid");
            var seen=n.getCompound("Distinct");for(String key:seen.getAllKeys())t.distinct.put(Integer.parseInt(key),QuestDefinition.readStrings(seen,key));
            var groups=n.getCompound("Grouped");for(String key:groups.getAllKeys()){var counts=new HashMap<String,Integer>();readInts(groups.getCompound(key),counts);t.grouped.put(Integer.parseInt(key),counts);}
            if(n.contains("NextReward"))t.nextReward=n.getInt("NextReward");
            for(var raw:n.getList("Pending",Tag.TAG_COMPOUND)){
                var stack=ItemStack.CODEC.parse(ops,raw).result();
                if(stack.isPresent())t.pending.add(stack.get());
                else{
                    if(t.unavailablePending==null)t.unavailablePending=new ListTag();
                    t.unavailablePending.add(raw);
                }
            }
            return t;
        }
    }
    public static QuestSavedData load(CompoundTag n,HolderLookup.Provider lookup){
        // A partial decode would discard components when saved again. Keep the original tag instead.
        var ops=lookup.createSerializationContext(NbtOps.INSTANCE);
        var d=new QuestSavedData();d.day=n.getLong("Day");d.week=n.getLong("Week");
        d.calendarTicks=n.getLong("CalendarTicks");d.clockRaw=n.getLong("ClockRaw");d.clockRemainder=n.getLong("ClockRemainder");
        d.clockRealSeconds=n.getLong("ClockRealSeconds");d.cycleStartTick=n.getLong("CycleStartTick");d.clockMode=n.getString("ClockMode");d.cycleDays=n.getInt("CycleDays");
        for(var raw:n.getList("Accounts",Tag.TAG_COMPOUND)){var a=(CompoundTag)raw;var s=new Account(d,a.getCompound("ArmorProgress"));
            var orders=a.getCompound("FocusOrders");
            for(String vendor:orders.getAllKeys())s.focusOrders.put(vendor,orders.getCompound(vendor).copy());
            s.met.addAll(QuestDefinition.readStrings(a,"Met"));s.inspected.addAll(QuestDefinition.readStrings(a,"Inspected"));
            var projects=a.getCompound("InspectedProjects");for(String key:projects.getAllKeys()){
                var footprints=new ArrayList<Set<Long>>();for(var footprint:projects.getList(key,Tag.TAG_LONG_ARRAY)){
                    var occupied=new HashSet<Long>();for(long pos:((LongArrayTag)footprint).getAsLongArray())occupied.add(pos);footprints.add(Set.copyOf(occupied));}
                s.inspectedProjects.put(key,footprints);}
            var areas=a.getCompound("InspectedAreas");for(String key:areas.getAllKeys()){
                var centers=new ArrayList<Long>();for(long pos:areas.getLongArray(key))centers.add(pos);s.inspectedAreas.put(key,centers);}
            readInts(a.getCompound("Reputation"),s.reputation);readInts(a.getCompound("Prestige"),s.prestige);
            readLongs(a.getCompound("Daily"),s.dailyReceipts);readLongs(a.getCompound("Weekly"),s.weeklyReceipts);
            for(var task:a.getList("Tasks",Tag.TAG_COMPOUND)){var t=Task.load((CompoundTag)task,ops);s.tasks.put(t.id,t);}
            for(var id:a.getList("Activities",Tag.TAG_COMPOUND))s.activityReceipts.add(((CompoundTag)id).getUUID("Id"));
            boolean legacy=!a.contains("RankBonuses",Tag.TAG_COMPOUND);
            if(legacy||a.contains("LegacyRankRewards")){
                s.unavailableLegacy=readRewards(a.getCompound(legacy?"RankRewards":"LegacyRankRewards"),ops,s.rankRewards);
                QuestService.splitLegacyMilestones(s);
            }
            if(!legacy){
                s.unavailableRanks=readRewards(a.getCompound("RankRewards"),ops,s.rankRewards);
                s.unavailableBonuses=readRewards(a.getCompound("RankBonuses"),ops,s.rankBonuses);
            }
            s.reportWeek=a.contains("ReportWeek")?a.getLong("ReportWeek"):-1;s.reportsCompleted=a.getInt("ReportsCompleted");
            var reports=a.getCompound("ReportKills");for(String id:reports.getAllKeys()){var counts=new HashMap<String,Integer>();readInts(reports.getCompound(id),counts);s.reportKills.put(UUID.fromString(id),counts);}
            d.accounts.put(a.getUUID("Player"),s);}
        var ores=n.getCompound("PlacedOres");for(String dimension:ores.getAllKeys()){
            var set=new HashSet<Long>();for(long pos:ores.getLongArray(dimension))set.add(pos);d.placedOres.put(dimension,set);}
        return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        n.putLong("Day",day);n.putLong("Week",week);n.putLong("CalendarTicks",calendarTicks);n.putLong("ClockRaw",clockRaw);n.putLong("ClockRemainder",clockRemainder);
        n.putLong("ClockRealSeconds",clockRealSeconds);n.putLong("CycleStartTick",cycleStartTick);n.putString("ClockMode",clockMode);n.putInt("CycleDays",cycleDays);var accountsTag=new ListTag();
        for(var entry:accounts.entrySet()){var a=new CompoundTag();var s=entry.getValue();a.putUUID("Player",entry.getKey());
            a.put("ArmorProgress",s.armor.save());
            var orders=new CompoundTag();
            for(var order:s.focusOrders.entrySet())orders.put(order.getKey(),order.getValue().copy());
            a.put("FocusOrders",orders);
            a.put("Met",QuestDefinition.strings(s.met));a.put("Inspected",QuestDefinition.strings(s.inspected));
            var projects=new CompoundTag();
            for(var project:s.inspectedProjects.entrySet()){
                var list=new ListTag();
                for(var footprint:project.getValue())list.add(new LongArrayTag(positions(footprint)));
                projects.put(project.getKey(),list);
            }
            a.put("InspectedProjects",projects);
            var areas=new CompoundTag();
            for(var area:s.inspectedAreas.entrySet())areas.putLongArray(area.getKey(),positions(area.getValue()));
            a.put("InspectedAreas",areas);
            a.put("Reputation",writeInts(s.reputation));a.put("Prestige",writeInts(s.prestige));
            a.put("Daily",writeLongs(s.dailyReceipts));a.put("Weekly",writeLongs(s.weeklyReceipts));
            var tasks=new ListTag();for(var t:s.tasks.values())tasks.add(t.save(lookup));a.put("Tasks",tasks);
            var activities=new ListTag();for(var id:s.activityReceipts){var t=new CompoundTag();t.putUUID("Id",id);activities.add(t);}a.put("Activities",activities);
            a.put("RankRewards",writeRewards(s.rankRewards,lookup,s.unavailableRanks));
            a.put("RankBonuses",writeRewards(s.rankBonuses,lookup,s.unavailableBonuses));
            if(s.unavailableLegacy!=null)a.put("LegacyRankRewards",s.unavailableLegacy);
            a.putLong("ReportWeek",s.reportWeek);a.putInt("ReportsCompleted",s.reportsCompleted);var reports=new CompoundTag();for(var report:s.reportKills.entrySet())reports.put(report.getKey().toString(),writeInts(report.getValue()));a.put("ReportKills",reports);
            accountsTag.add(a);}
        n.put("Accounts",accountsTag);var ores=new CompoundTag();placedOres.forEach((key,value)->ores.putLongArray(key,value.stream().mapToLong(Long::longValue).toArray()));n.put("PlacedOres",ores);return n;
    }
    private static long[] positions(Collection<Long> values){
        long[] result=new long[values.size()];int i=0;
        for(long value:values)result[i++]=value;
        return result;
    }
    private static void readInts(CompoundTag n,Map<String,Integer> out){for(String key:n.getAllKeys())out.put(key,n.getInt(key));}
    private static void readLongs(CompoundTag n,Map<String,Long> out){for(String key:n.getAllKeys())out.put(key,n.getLong(key));}
    private static CompoundTag writeInts(Map<String,Integer> values){var n=new CompoundTag();values.forEach(n::putInt);return n;}
    private static CompoundTag writeLongs(Map<String,Long> values){var n=new CompoundTag();values.forEach(n::putLong);return n;}
    private static CompoundTag readRewards(CompoundTag tag,DynamicOps<Tag> ops,Map<String,List<ItemStack>> queues){
        CompoundTag unavailable=null;
        for(String vendor:tag.getAllKeys()){
            ListTag missing=null;
            for(var item:tag.getList(vendor,Tag.TAG_COMPOUND)){
                var stack=ItemStack.CODEC.parse(ops,item).result();
                if(stack.isPresent())queues.computeIfAbsent(vendor,k->new ArrayList<>()).add(stack.get());
                else{
                    if(missing==null)missing=new ListTag();
                    missing.add(item);
                }
            }
            if(missing!=null){
                if(unavailable==null)unavailable=new CompoundTag();
                unavailable.put(vendor,missing);
            }
        }
        return unavailable;
    }
    private static CompoundTag writeRewards(Map<String,List<ItemStack>> queues,HolderLookup.Provider lookup,CompoundTag unavailable){
        var tag=new CompoundTag();
        queues.forEach((vendor,items)->{
            var list=new ListTag();
            for(var stack:items)if(!stack.isEmpty())list.add(stack.save(lookup));
            tag.put(vendor,list);
        });
        if(unavailable!=null)for(String vendor:unavailable.getAllKeys()){
            var missing=unavailable.getList(vendor,Tag.TAG_COMPOUND);
            if(tag.contains(vendor))tag.getList(vendor,Tag.TAG_COMPOUND).addAll(missing);
            else tag.put(vendor,missing);
        }
        return tag;
    }
}
