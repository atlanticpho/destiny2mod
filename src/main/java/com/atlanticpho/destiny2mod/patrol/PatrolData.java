package com.atlanticpho.destiny2mod.patrol;

import java.util.*;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** World-owned ledger. Rewards are rolled at completion, never when opening a chest. */
public final class PatrolData extends SavedData {
    public final Map<UUID,Site> sites=new LinkedHashMap<>();
    public final Map<UUID,Task> tasks=new LinkedHashMap<>();
    public final Map<UUID,Long> cooldowns=new HashMap<>();
    /** Actual loaded station identities; entity load reconstructs this transient index. */
    final Set<UUID> loadedStations=new HashSet<>();
    final Map<Long,Site> loadedSites=new HashMap<>();
    public final PublicEvents events=new PublicEvents();
    public static PatrolData get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(()->world(new PatrolData()),(n,r)->world(load(n,r))),"destiny2_venues");}
    private static PatrolData world(PatrolData data){
        com.atlanticpho.destiny2mod.enemy.fallen.FallenActivity.install(data.events);
        return data;
    }
    public record Site(UUID id,BlockPos beacon,BlockPos first,BlockPos second,BlockPos chest,BlockPos battle,
                       String variant,int event,List<BlockPos> targets,List<BlockPos> entrances) {
        public Site {
            targets=List.copyOf(targets);entrances=List.copyOf(entrances);
        }
        public Site(UUID id,BlockPos beacon,BlockPos first,BlockPos second,BlockPos chest,BlockPos battle) {
            this(id,beacon,first,second,chest,battle,"test",0,List.of(),List.of());
        }
        public CompoundTag save(){
            var n=new CompoundTag();n.putUUID("Id",id);n.putLong("Beacon",beacon.asLong());n.putLong("First",first.asLong());
            n.putLong("Second",second.asLong());n.putLong("Chest",chest.asLong());n.putLong("Battle",battle.asLong());
            n.putString("Variant",variant);n.putInt("Event",event);
            n.putLongArray("Targets",targets.stream().mapToLong(BlockPos::asLong).toArray());
            n.putLongArray("Entrances",entrances.stream().mapToLong(BlockPos::asLong).toArray());return n;
        }
        static Site load(CompoundTag n){
            return new Site(n.getUUID("Id"),BlockPos.of(n.getLong("Beacon")),BlockPos.of(n.getLong("First")),
                    BlockPos.of(n.getLong("Second")),BlockPos.of(n.getLong("Chest")),BlockPos.of(n.getLong("Battle")),
                    n.getString("Variant"),n.getInt("Event"),Arrays.stream(n.getLongArray("Targets")).mapToObj(BlockPos::of).toList(),
                    Arrays.stream(n.getLongArray("Entrances")).mapToObj(BlockPos::of).toList());
        }
    }
    public static final class Task {
        public UUID id=UUID.randomUUID(),owner,site,portal;
        public int kind,progress,scanTicks,elapsed,offlineTicks,spawnBudget,spawnFailures;
        public boolean scanning,complete,currencyPaid;
        public long chestUntil;
        public int glimmer;
        public final List<ItemStack> rewards=new ArrayList<>();
        // Only undecodable entries keep their original saved representation.
        ListTag unavailableRewards;
        public final Set<UUID> counted=new HashSet<>();
        public final Set<UUID> members=new HashSet<>();
        public Task(UUID owner,UUID site,int kind){this.owner=owner;this.site=site;this.kind=kind;}
        public CompoundTag save(HolderLookup.Provider lookup){
            var n=new CompoundTag();n.putUUID("Id",id);n.putUUID("Owner",owner);n.putUUID("Site",site);if(portal!=null)n.putUUID("Portal",portal);
            n.putInt("Kind",kind);n.putInt("Progress",progress);n.putInt("ScanTicks",scanTicks);n.putInt("Elapsed",elapsed);n.putInt("Offline",offlineTicks);n.putInt("Budget",spawnBudget);n.putInt("SpawnFailures",spawnFailures);
            n.putBoolean("Scanning",scanning);n.putBoolean("Complete",complete);n.putBoolean("CurrencyPaid",currencyPaid);n.putInt("Glimmer",glimmer);n.putLong("ChestUntil",chestUntil);
            var items=new ListTag();for(var stack:rewards)if(!stack.isEmpty())items.add(stack.save(lookup));
            if(unavailableRewards!=null)items.addAll(unavailableRewards);
            n.put("Rewards",items);
            var ids=new ListTag();for(var id:counted){var tag=new CompoundTag();tag.putUUID("Id",id);ids.add(tag);}n.put("Counted",ids);
            var mobs=new ListTag();for(var id:members){var tag=new CompoundTag();tag.putUUID("Id",id);mobs.add(tag);}n.put("Members",mobs);return n;
        }
        static Task load(CompoundTag n,DynamicOps<Tag> ops){
            var t=new Task(n.getUUID("Owner"),n.getUUID("Site"),n.getInt("Kind"));t.id=n.getUUID("Id");if(n.hasUUID("Portal"))t.portal=n.getUUID("Portal");
            t.progress=n.getInt("Progress");t.scanTicks=n.getInt("ScanTicks");t.elapsed=n.getInt("Elapsed");t.offlineTicks=n.getInt("Offline");t.spawnBudget=n.getInt("Budget");t.spawnFailures=n.getInt("SpawnFailures");
            t.scanning=n.getBoolean("Scanning");t.complete=n.getBoolean("Complete");t.currencyPaid=n.getBoolean("CurrencyPaid");t.glimmer=n.getInt("Glimmer");t.chestUntil=n.getLong("ChestUntil");
            for(var tag:n.getList("Rewards",Tag.TAG_COMPOUND)){
                var stack=ItemStack.CODEC.parse(ops,tag).result();
                if(stack.isPresent())t.rewards.add(stack.get());
                else{
                    if(t.unavailableRewards==null)t.unavailableRewards=new ListTag();
                    t.unavailableRewards.add(tag);
                }
            }
            for(var tag:n.getList("Counted",Tag.TAG_COMPOUND))t.counted.add(((CompoundTag)tag).getUUID("Id"));
            for(var tag:n.getList("Members",Tag.TAG_COMPOUND))t.members.add(((CompoundTag)tag).getUUID("Id"));return t;
        }
    }
    public static PatrolData load(CompoundTag n,HolderLookup.Provider lookup){
        // A partial decode would discard components when saved again. Keep the original tag instead.
        var ops=lookup.createSerializationContext(NbtOps.INSTANCE);
        var d=new PatrolData();for(var tag:n.getList("Sites",Tag.TAG_COMPOUND)){var s=Site.load((CompoundTag)tag);d.sites.put(s.id(),s);}
        for(var tag:n.getList("Tasks",Tag.TAG_COMPOUND)){var t=Task.load((CompoundTag)tag,ops);d.tasks.put(t.owner,t);}
        d.events.load(n.getCompound("PublicEvents"));
        for(var tag:n.getList("Cooldowns",Tag.TAG_COMPOUND)){var c=(CompoundTag)tag;d.cooldowns.put(c.getUUID("Player"),c.getLong("Until"));}return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var sitesTag=new ListTag();sites.values().forEach(s->sitesTag.add(s.save()));n.put("Sites",sitesTag);
        var tasksTag=new ListTag();tasks.values().forEach(t->tasksTag.add(t.save(lookup)));n.put("Tasks",tasksTag);
        n.put("PublicEvents",events.save());
        var cd=new ListTag();cooldowns.forEach((id,time)->{var c=new CompoundTag();c.putUUID("Player",id);c.putLong("Until",time);cd.add(c);});n.put("Cooldowns",cd);return n;
    }
}
