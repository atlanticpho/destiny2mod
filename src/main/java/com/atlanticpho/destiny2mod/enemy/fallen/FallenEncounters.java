package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.world.quarry.FallenPosts;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import com.atlanticpho.destiny2mod.patrol.PatrolData.Site;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import java.util.*;
import static com.atlanticpho.destiny2mod.enemy.fallen.FallenSquads.Order.*;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenSquads.Order;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenFormations.Unit;

/** Per-level ownership. A sleeping member keeps its slot. Only confirmed deaths count. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class FallenEncounters extends SavedData {
    private record Venue(Site site,int scale,FallenPosts posts){}
    private final Map<Long,Venue> loaded=new HashMap<>();
    private final Map<UUID,Rotation> rotations=new HashMap<>();
    final Map<UUID,Fight> active=new LinkedHashMap<>();
    private static final class Rotation {
        long guardAt,waveAt;
        final long[] patrolAt=new long[2];
        int[] shanks=new int[2];
        long shankAt;
        int clears,waves,scale;
        BlockPos contact;
        boolean engaged;
    }
    static final class Fight {
        final UUID id,site;
        final Order order;
        final BlockPos home;
        BlockPos ingress;
        final Set<UUID> living=new HashSet<>();
        UUID leader,carrier;
        int initial,kills,lane;
        long end,next;
        boolean failed,leaderKilled;
        ServerBossEvent bar;
        Fight(UUID id,UUID site,Order order,BlockPos home,long end){
            this.id=id;this.site=site;this.order=order;this.home=home;this.end=end;
        }
    }
    static FallenEncounters get(ServerLevel l){
        return l.getDataStorage().computeIfAbsent(new Factory<>(FallenEncounters::new,FallenEncounters::load),"d2_fallen_scenes");
    }
    public static void watch(ServerLevel l,long chunk,Site site,int scale,FallenPosts posts){
        if(l.dimension()==Level.OVERWORLD)get(l).loaded.put(chunk,new Venue(site,scale,posts));
    }
    public static void forget(ServerLevel l,long chunk){
        if(l.dimension()==Level.OVERWORLD)get(l).loaded.remove(chunk);
    }
    static boolean enabled(ServerLevel l){
        return l.getDifficulty()!=Difficulty.PEACEFUL&&l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }
    static boolean admit(ServerLevel l,UUID group,UUID mob){
        var f=get(l).active.get(group);
        return f!=null&&f.living.contains(mob)&&(f.end==0||l.getGameTime()<f.end);
    }
    static void removed(ServerLevel l,UUID group,Mob mob){
        var data=get(l);
        var f=data.active.get(group);
        if(f==null||!f.living.remove(mob.getUUID()))return;
        if(mob.getRemovalReason()==Entity.RemovalReason.KILLED&&mob.isDeadOrDying()){
            if(mob.getKillCredit()!=null)engage(l,group,mob.blockPosition());
            f.kills++;
            if(mob.getUUID().equals(f.leader))f.leaderKilled=true;
            if(f.order==EVENT&&f.site!=null&&mob.getKillCredit() instanceof ServerPlayer p){
                var ledger=PatrolData.get(l);var session=ledger.events.at(f.site);
                if(session!=null&&session.id.equals(group))ledger.events.credit(ledger,p,session,1);
            }
        }else f.failed=true;
        if(f.living.isEmpty())f.next=l.getGameTime()+60;
        data.setDirty();
    }
    private Rotation rotation(UUID site){return rotations.computeIfAbsent(site,k->new Rotation());}
    Fight find(UUID site,Order order){
        for(var f:active.values())if(site.equals(f.site)&&f.order==order)return f;
        return null;
    }
    boolean occupied(UUID site){
        var r=rotations.get(site);
        if(r!=null&&r.waves>0)return true;
        for(var f:active.values())if(site.equals(f.site)&&f.order!=EVENT)return true;
        return false;
    }
    private static List<BlockPos> route(Site site,int lane,FallenPosts posts){
        if(posts.posts().size()==4){
            var a=posts.posts().get(lane*2);var b=posts.posts().get(lane*2+1);
            var edge=site.entrances().stream().min(Comparator.comparingDouble(e->e.distSqr(a))).orElseThrow();
            return List.of(edge,a,b,site.targets().get(1));
        }
        return List.of(site.entrances().getFirst(),site.first(),site.entrances().getLast(),site.second());
    }
    private boolean arrive(ServerLevel l,Fight f,Site site,List<Unit> units,List<BlockPos> route){
        var entries=new ArrayList<>(site.entrances());
        entries.sort(Comparator.comparingDouble((BlockPos p)->l.players().stream().filter(a->!a.isSpectator())
                .mapToDouble(a->a.distanceToSqr(Vec3.atCenterOf(p))).min().orElse(0)).reversed());
        if(f.order==REINFORCEMENT){
            if(f.lane==1)Collections.reverse(entries);
            return launch(l,f,site,entries,units);
        }
        if(f.order==PATROL&&!route.isEmpty()&&site.variant().startsWith("7")){
            entries.clear();entries.add(route.getFirst());
        }
        for(var at:entries){
            if(!PatrolService.clear(l,at)||!FallenPlacement.allowed(l,at))continue;
            if(deploy(l,f,site,at,units,route))return true;
        }
        return false;
    }
    private boolean launch(ServerLevel l,Fight f,Site s,List<BlockPos> entries,List<Unit> units){
        var flight=FallenAirSupport.plan(l,s,entries,units,f.lane);
        if(flight==null||!l.addFreshEntity(flight.ship()))return false;
        f.ingress=flight.entry();f.carrier=flight.ship().getUUID();
        if(commit(l,f,flight.cargo(),List.of()))return true;
        flight.ship().discard();
        return false;
    }
    // Reserve all slots before adding any of them. A failed leader or cancelled join
    // never downgrades a boss to its escorts or leaves a partial wave on the map.
    boolean deploy(ServerLevel l,Fight f,Site site,BlockPos anchor,List<Unit> units,List<BlockPos> route){
        var batch=plan(l,site,anchor,units);
        if(batch.isEmpty())return false;
        return commit(l,f,batch,route);
    }
    static List<Mob> plan(ServerLevel l,Site site,BlockPos anchor,List<Unit> units){
        if(anchor==null||!enabled(l)||!FallenPlacement.allowed(l,anchor))return List.of();
        var batch=new ArrayList<Mob>();
        for(var type:units){
            var mob=type.create(l);
            if(mob==null||!FallenPlacement.position(l,mob,anchor,site,batch.size(),batch))return List.of();
            batch.add(mob);
        }
        return batch;
    }
    static List<Mob> defenders(ServerLevel l,Site site,int scale,FallenPosts positions,Unit champion){
        var batch=new ArrayList<Mob>();
        for(var gun:positions.mounts()){
            var mob=(gun.rotary()?Unit.ROTARY_TURRET:Unit.TRIPOD_TURRET).create(l);
            if(mob==null||!FallenPlacement.room(l,mob,gun.anchor(),site))return List.of();
            var facing=Vec3.atCenterOf(gun.aim()).subtract(mob.position());
            float yaw=(float)Math.toDegrees(Math.atan2(-facing.x,facing.z));
            mob.setYRot(yaw);mob.setYHeadRot(yaw);mob.setYBodyRot(yaw);
            batch.add(mob);
        }
        for(int i=0;i<positions.posts().size();i++){
            var post=positions.posts().get(i);
            if(!FallenPlacement.allowed(l,post))return List.of();
            for(var unit:FallenFormations.post(scale,site.variant().charAt(0),i,champion)){
                var mob=unit.create(l);
                if(mob==null||!FallenPlacement.position(l,mob,post,site,batch.size(),batch))return List.of();
                batch.add(mob);
            }
        }
        // The lead is a mobile officer, never a turret.
        Collections.rotate(batch,positions.posts().size()*5-batch.size());
        return batch;
    }
    private boolean commit(ServerLevel l,Fight f,List<Mob> batch,List<BlockPos> route){
        boolean fresh=active.putIfAbsent(f.id,f)==null;
        if(!fresh&&active.get(f.id)!=f)return false;
        int slot=f.initial;
        for(var mob:batch){
            FallenSquads.attach(mob,f.id,f.order,f.home,slot++,f.end,f.ingress==null?route:List.of(f.ingress));
            f.living.add(mob.getUUID());
            if(!l.addFreshEntity(mob)){
                if(fresh)active.remove(f.id);
                for(var added:batch)f.living.remove(added.getUUID());
                for(var added:batch)if(added.isAddedToLevel())added.discard();
                return false;
            }
        }
        if(f.leader==null)f.leader=batch.getFirst().getUUID();
        f.initial+=batch.size();setDirty();return true;
    }
    void release(ServerLevel l,Fight f){
        if(!active.remove(f.id,f))return;
        if(f.bar!=null)f.bar.removeAllPlayers();
        if(f.carrier!=null&&l.getEntity(f.carrier) instanceof com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity ship
                &&!ship.hasReleasedCargo())ship.discard();
        for(var id:f.living)if(l.getEntity(id) instanceof Mob mob&&f.id.equals(FallenSquads.encounter(mob)))mob.discard();
        setDirty();
    }
    private void retire(ServerLevel l,Fight f,long now){
        if(f.site!=null){
            var r=rotation(f.site);
            switch(f.order){
                case GARRISON,ELITE -> {
                    if(!f.failed&&f.kills==f.initial)r.clears++;
                    r.guardAt=now+(f.order==ELITE?4800:2400);
                }
                case PATROL -> r.patrolAt[f.lane]=now+1800;
                default -> {}
            }
        }
        release(l,f);
    }
    void update(ServerLevel l,Fight f,long now){
        if(f.order==EVENT&&f.site!=null){
            var run=PatrolData.get(l).events.at(f.site);
            if(run==null||!run.id.equals(f.id))release(l,f);
            return;
        }
        if(!enabled(l)||f.living.isEmpty()||f.end>0&&now>=f.end||
                (f.order==BOSS||f.order==ELITE&&f.site==null)&&!f.living.contains(f.leader)){
            retire(l,f,now);return;
        }
        if(f.order==BOSS&&f.leader!=null){
            if(f.bar==null)f.bar=new ServerBossEvent(Component.literal("阿瓦洛克"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
            if(l.getEntity(f.leader) instanceof Mob boss){
                f.bar.setProgress(Math.clamp(boss.getHealth()/boss.getMaxHealth(),0f,1f));
                viewers(l,f);
            }else f.bar.removeAllPlayers();
        }
    }
    static void viewers(ServerLevel l,Fight f){
        for(var p:List.copyOf(f.bar.getPlayers()))if(p.isRemoved()||p.hasDisconnected()||l.getServer().getPlayerList().getPlayer(p.getUUID())!=p||p.level()!=l||p.isSpectator()||!f.home.closerToCenterThan(p.position(),80))f.bar.removePlayer(p);
        for(var p:l.players())if(!p.isRemoved()&&!p.hasDisconnected()&&!p.isSpectator()&&f.home.closerToCenterThan(p.position(),80))f.bar.addPlayer(p);
    }
    private static boolean personal(PatrolData d,Site site){
        for(var task:d.tasks.values())if(site.id().equals(task.site)&&!task.complete)return true;
        return false;
    }
    static boolean available(ServerLevel l,Site s){
        var d=PatrolData.get(l);
        return enabled(l)&&!personal(d,s)&&!get(l).occupied(s.id());
    }
    // After incoming damage validation, before LOW-priority elemental absorption:
    // an attack fully stopped by a captain's shield is still combat.
    @SubscribeEvent public static void hit(LivingDamageEvent.Pre e){
        if(e.getEntity() instanceof Mob mob&&mob.level() instanceof ServerLevel l
                &&e.getSource().getEntity() instanceof LivingEntity&&e.getNewDamage()>0){
            var id=FallenSquads.encounter(mob);
            if(id!=null)engage(l,id,mob.blockPosition());
        }
    }
    // One alarm per watch, including confirmed contact by either patrol. Death is not required.
    static void engage(ServerLevel l,UUID group,BlockPos contact){
        var data=get(l);var f=data.active.get(group);
        if(f==null||f.site==null||f.order!=GARRISON&&f.order!=ELITE&&f.order!=PATROL&&f.order!=EXPLODERS)return;
        var r=data.rotations.get(f.site);
        if(r==null||r.engaged||r.scale==0)return;
        r.engaged=true;r.contact=contact;r.waves=r.scale;r.waveAt=l.getGameTime()+100;data.setDirty();
    }
    private boolean scouting(UUID site,int lane){
        for(var f:active.values())if(site.equals(f.site)&&f.order==PATROL&&f.lane==lane)return true;
        return false;
    }
    static int[] rollShanks(net.minecraft.util.RandomSource random,int scale){
        if(scale==0)return new int[2];
        int min=scale==1?2:4,spread=scale==1?2:3;
        return new int[]{min+random.nextInt(spread),random.nextBoolean()?min+random.nextInt(spread):0};
    }
    private void sendShanks(ServerLevel l,Site s,FallenPosts posts,Rotation r,long now){
        if(now<r.shankAt||r.shanks[0]+r.shanks[1]==0)return;
        for(int lane=0;lane<2;lane++){
            if(r.shanks[lane]==0)continue;
            var positions=posts.posts();var entrances=s.entrances();
            int count=positions.size()+entrances.size();
            var units=Collections.nCopies(r.shanks[lane],Unit.EXPLODER);
            for(int i=0;i<count;i++){
                int index=lane==0?i:count-1-i;
                var anchor=index<positions.size()?positions.get(index):entrances.get(index-positions.size());
                var f=new Fight(UUID.randomUUID(),s.id(),EXPLODERS,anchor,0);
                f.lane=lane;
                if(deploy(l,f,s,anchor,units,List.of())){
                    r.shanks[lane]=0;break;
                }
            }
        }
        r.shankAt=now+200;setDirty();
    }
    void populate(ServerLevel l,Site s,int scale,FallenPosts posts,long now){
        var ledger=PatrolData.get(l);
        if(!enabled(l)||ledger.events.at(s.id())!=null||personal(ledger,s)
                ||!FallenPlacement.loaded(l,s.beacon())||!FallenPlacement.nearby(l,s.beacon(),64))return;
        var r=rotation(s.id());
        var guard=find(s.id(),GARRISON);
        if(guard==null)guard=find(s.id(),ELITE);
        if(guard!=null&&scale==0&&!r.engaged&&guard.kills*2>=guard.initial&&!guard.living.isEmpty()){
            r.engaged=true;r.waves=1;r.waveAt=now;setDirty();
        }
        if(r.waves>0&&now>=r.waveAt){
            var relief=new Fight(UUID.randomUUID(),s.id(),REINFORCEMENT,r.contact==null?s.first():r.contact,now+1800);
            relief.lane=scale==2?2-r.waves:0;
            if(arrive(l,relief,s,FallenFormations.relief(scale),List.of())){
                r.waves--;r.waveAt=now+300;
            }else r.waveAt=now+100;
            setDirty();
        }
        if(guard==null){
            if(r.waves>0||find(s.id(),REINFORCEMENT)!=null||find(s.id(),EXPLODERS)!=null||now<r.guardAt||FallenPlacement.nearby(l,s.beacon(),20))return;
            boolean elite=scale>0&&r.clears%3==2;
            var f=new Fight(UUID.randomUUID(),s.id(),elite?ELITE:GARRISON,s.first(),0);
            var champion=elite?(r.clears%2==0?Unit.BARRIER_SERVITOR:Unit.OVERLOAD_CAPTAIN_ELITE):null;
            var batch=defenders(l,s,scale,posts,champion);
            if(batch.isEmpty()||!commit(l,f,batch,List.of())){
                r.guardAt=now+400;setDirty();return;
            }
            r.engaged=false;r.contact=null;r.scale=scale;r.waves=0;
            r.shanks=rollShanks(l.random,scale);
            r.shankAt=now;setDirty();
        }
        for(int lane=0;lane<(scale==2?2:1);lane++){
            if(now<r.patrolAt[lane]||scouting(s.id(),lane)||r.engaged)continue;
            var patrol=new Fight(UUID.randomUUID(),s.id(),PATROL,s.first(),now+3600);
            patrol.lane=lane;
            if(!arrive(l,patrol,s,FallenFormations.patrol(scale),route(s,lane,posts)))r.patrolAt[lane]=now+400;
            setDirty();
        }
        if(scale>0)sendShanks(l,s,posts,r,now);
    }
    static void rally(ServerLevel l,UUID id,Mob boss){
        var data=get(l);var f=data.active.get(id);
        if(f==null||f.order!=BOSS||!boss.getUUID().equals(f.leader)||f.initial>=7)return;
        data.deploy(l,f,null,f.home.east(10),FallenFormations.RALLY,List.of());
    }
    static int start(ServerLevel l,Vec3 p,Order order){
        if(!enabled(l)||!FallenDeployment.valid(l,p))return 0;
        var home=BlockPos.containing(p);
        var data=get(l);
        if(order==EVENT){
            for(var v:data.loaded.values())if(v.site.beacon().closerThan(home,64))
                for(var player:l.players())if(PatrolData.get(l).events.request(l,PatrolData.get(l),player,v.site))return 1;
            return 0;
        }
        if(order==EXPLODERS)return 0;
        if(order==BOSS)for(var existing:data.active.values())if(existing.home.closerThan(home,96))return 0;
        var f=new Fight(UUID.randomUUID(),null,order,home,l.getGameTime()+(order==BOSS?12000:3600));
        var units=switch(order){
            case GARRISON -> FallenFormations.post(1,'5',0,null);
            case PATROL -> FallenFormations.patrol(1);
            case REINFORCEMENT -> FallenFormations.relief(1);
            case ELITE -> FallenFormations.elite(false);
            case BOSS -> FallenFormations.BOSS_PARTY;
            case EXPLODERS,EVENT -> throw new IllegalStateException();
        };
        if(order==REINFORCEMENT)return data.launch(l,f,null,List.of(home.east(16),home.west(16)),units)?units.size():0;
        var anchor=home.east(9);
        return data.deploy(l,f,null,anchor,units,List.of())?units.size():0;
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel l)||l.getGameTime()%20!=0)return;
        var data=get(l);long now=l.getGameTime();
        for(var f:List.copyOf(data.active.values()))data.update(l,f,now);
        if(l.players().isEmpty()||!enabled(l))return;
        for(var entry:data.loaded.entrySet())if(((entry.getKey().hashCode()+now/20)&3)==0){
            var v=entry.getValue();data.populate(l,v.site,v.scale,v.posts,now);
        }
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        var groups=new ListTag();
        for(var f:active.values()){
            var n=new CompoundTag();
            n.putUUID("Id",f.id);if(f.site!=null)n.putUUID("Site",f.site);
            n.putString("Order",f.order.name());n.putLong("Home",f.home.asLong());
            n.putLong("End",f.end);n.putLong("Next",f.next);
            n.putInt("Initial",f.initial);n.putInt("Kills",f.kills);
            n.putInt("Lane",f.lane);
            n.putBoolean("Failed",f.failed);n.putBoolean("LeaderKilled",f.leaderKilled);
            if(f.carrier!=null)n.putUUID("Carrier",f.carrier);
            if(f.leader!=null)n.putUUID("Leader",f.leader);
            var ids=new ListTag();for(var id:f.living)ids.add(NbtUtils.createUUID(id));
            n.put("Living",ids);groups.add(n);
        }
        var cycles=new ListTag();
        rotations.forEach((id,r)->{
            var n=new CompoundTag();n.putUUID("Site",id);n.putLong("Guard",r.guardAt);
            n.putLongArray("Patrols",r.patrolAt.clone());
            n.putIntArray("Shanks",r.shanks.clone());n.putLong("ShankAt",r.shankAt);
            if(r.contact!=null)n.putLong("Contact",r.contact.asLong());
            n.putInt("Scale",r.scale);n.putBoolean("Engaged",r.engaged);
            n.putInt("Waves",r.waves);n.putLong("WaveAt",r.waveAt);n.putInt("Clears",r.clears);
            cycles.add(n);
        });
        tag.put("Groups",groups);tag.put("Cycles",cycles);return tag;
    }
    static FallenEncounters load(CompoundTag tag,HolderLookup.Provider lookup){
        var data=new FallenEncounters();
        for(var row:tag.getList("Groups",Tag.TAG_COMPOUND)){
            var n=(CompoundTag)row;
            var f=new Fight(n.getUUID("Id"),n.hasUUID("Site")?n.getUUID("Site"):null,
                    Order.valueOf(n.getString("Order")),BlockPos.of(n.getLong("Home")),n.getLong("End"));
            if(n.hasUUID("Carrier"))f.carrier=n.getUUID("Carrier");
            if(n.hasUUID("Leader"))f.leader=n.getUUID("Leader");
            f.initial=n.getInt("Initial");f.kills=n.getInt("Kills");f.next=n.getLong("Next");
            f.lane=n.getInt("Lane");
            if(f.order==PATROL)f.lane=Math.clamp(f.lane,0,1);
            f.failed=n.getBoolean("Failed");f.leaderKilled=n.getBoolean("LeaderKilled");
            for(var id:n.getList("Living",Tag.TAG_INT_ARRAY))f.living.add(NbtUtils.loadUUID(id));
            data.active.put(f.id,f);
        }
        for(var row:tag.getList("Cycles",Tag.TAG_COMPOUND)){
            var n=(CompoundTag)row;var r=data.rotation(n.getUUID("Site"));
            r.guardAt=n.getLong("Guard");var times=n.getLongArray("Patrols");
            if(times.length==2)System.arraycopy(times,0,r.patrolAt,0,2);
            var waiting=n.getIntArray("Shanks");
            if(waiting.length==2)System.arraycopy(waiting,0,r.shanks,0,2);
            r.shankAt=n.getLong("ShankAt");
            if(n.contains("Contact"))r.contact=BlockPos.of(n.getLong("Contact"));
            r.scale=n.getInt("Scale");r.engaged=n.getBoolean("Engaged");
            r.waves=n.getInt("Waves");r.waveAt=n.getLong("WaveAt");r.clears=n.getInt("Clears");
        }
        return data;
    }
}

