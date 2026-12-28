package com.atlanticpho.destiny2mod.patrol;

import com.atlanticpho.destiny2mod.loot.LootDrops;
import com.atlanticpho.destiny2mod.patrol.PatrolData.Site;
import java.util.*;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/** Server-thread, per-overworld event ledger. A layout alone never enables an encounter. */
public final class PublicEvents {
    public enum Result { RUNNING, WIN, LOSS, ABORT }
    public interface Driver {
        /** Verify all waves, routes, sizes, objectives and protection before any deployment. */
        boolean eligible(ServerLevel level, Site site, BiPredicate<ServerLevel,BlockPos> permitted);
        default boolean prepare(ServerLevel level,Site site,Session session){return true;}
        Result step(ServerLevel level, Site site, Session session);
        void cleanup(ServerLevel level, Site site, Session session);
        int glimmer(Session session, UUID player, int contribution);
    }
    public static final class Session {
        public final UUID id,site;
        public final int type;
        public final CompoundTag state;
        private int notice,remaining;
        private final Map<UUID,Integer> scores=new HashMap<>();
        Session(UUID id,UUID site,int type,int notice,int remaining,CompoundTag state){
            this.id=id;this.site=site;this.type=type;this.notice=notice;this.remaining=remaining;this.state=state;
        }
        public int noticeSeconds(){return notice;}
        public int remainingSeconds(){return remaining;}
        public int contribution(UUID player){return scores.getOrDefault(player,0);}
    }
    private record Award(UUID event,UUID player,int amount){}
    private final Map<Integer,Driver> drivers=new HashMap<>();
    private final Map<UUID,Session> sessions=new HashMap<>();
    private final Map<UUID,Integer> clocks=new HashMap<>();
    private final Map<UUID,Long> cooldowns=new HashMap<>();
    private final Map<Integer,Long> lastPlayed=new HashMap<>();
    private final List<Award> pending=new ArrayList<>();
    private final List<BiPredicate<ServerLevel,BlockPos>> exclusions=new ArrayList<>();
    private final Set<String> missingClaims=new HashSet<>();
    public PublicEvents(){
        for(String mod:List.of("ftbchunks","openpartiesandclaims"))
            if(ModList.get().isLoaded(mod))missingClaims.add(mod);
    }
    public void register(int type,Driver driver){
        if(type<1||type>10||drivers.putIfAbsent(type,Objects.requireNonNull(driver))!=null)
            throw new IllegalArgumentException("Duplicate or invalid event "+type);
    }
    public void exclude(String source,BiPredicate<ServerLevel,BlockPos> denied){
        exclusions.add(Objects.requireNonNull(denied));
        missingClaims.remove(source);
    }
    public Session at(UUID site){return sessions.get(site);}
    public boolean allowed(ServerLevel l,BlockPos pos){
        if(!PatrolService.loaded(l,pos)||!l.getWorldBorder().isWithinBounds(pos)||!missingClaims.isEmpty())return false;
        int r=l.getServer().getSpawnProtectionRadius();
        var spawn=l.getSharedSpawnPos();
        if(r>0&&Math.max(Math.abs(pos.getX()-spawn.getX()),Math.abs(pos.getZ()-spawn.getZ()))<=r)return false;
        for(var test:exclusions)if(test.test(l,pos))return false;
        return true;
    }
    private static boolean loaded(ServerLevel l,Site site){
        if(!PatrolService.loaded(l,site.beacon())||!PatrolService.loaded(l,site.chest()))return false;
        for(var p:site.targets())if(!PatrolService.loaded(l,p))return false;
        for(var p:site.entrances())if(!PatrolService.loaded(l,p))return false;
        return true;
    }
    private boolean eligible(ServerLevel l,Site site,Driver driver){
        if(driver==null||!allowed(l,site.beacon())||!allowed(l,site.chest()))return false;
        for(var p:site.targets())if(!allowed(l,p))return false;
        for(var p:site.entrances())if(!allowed(l,p)||!PatrolService.clear(l,p)||!l.getBlockState(p.above(2)).isAir())return false;
        return driver.eligible(l,site,this::allowed);
    }
    private static boolean nearby(ServerPlayer p,Site site){
        if(p.isSpectator()||!p.isAlive()||p.level().dimension()!=Level.OVERWORLD)return false;
        var pos=p.blockPosition();
        if(pos.closerThan(site.beacon(),96))return true;
        for(var t:site.targets())if(pos.closerThan(t,48))return true;
        return false;
    }
    private static int interval(ServerLevel l){return 720+l.random.nextInt(361);}
    private static int radius(Site s){
        double r=96;
        for(var p:s.targets())r=Math.max(r,Math.sqrt(p.distSqr(s.beacon()))+48);
        for(var p:s.entrances())r=Math.max(r,Math.sqrt(p.distSqr(s.beacon()))+16);
        return (int)Math.ceil(r);
    }
    public boolean request(ServerLevel l,PatrolData data,ServerPlayer p,Site site){
        if(p.level()!=l||!nearby(p,site)||!site.equals(data.sites.get(site.id()))
                ||!site.equals(data.loadedSites.get(new net.minecraft.world.level.ChunkPos(site.beacon()).toLong())))return false;
        if(sessions.containsKey(site.id()))return true;
        if(cooldowns.getOrDefault(site.id(),0L)>l.getGameTime()||!drivers.containsKey(site.event()))return false;
        for(var id:sessions.keySet()){
            var other=data.sites.get(id);
            if(other!=null&&site.beacon().closerThan(other.beacon(),radius(site)+radius(other)))return false;
        }
        if(!eligible(l,site,drivers.get(site.event())))return false;
        var run=new Session(UUID.randomUUID(),site.id(),site.event(),30,600,new CompoundTag());
        if(!drivers.get(site.event()).prepare(l,site,run)){
            // One terrain/formation check per opportunity, shared by all nearby players.
            cooldowns.put(site.id(),l.getGameTime()+100);
            data.setDirty();return false;
        }
        sessions.put(site.id(),run);
        lastPlayed.put(site.event(),l.getGameTime());
        int next=interval(l);
        String announcement="公共事件将在 30 秒后开始 · "+site.beacon().toShortString();
        for(var player:l.players())if(nearby(player,site)){
            clocks.put(player.getUUID(),next);
            player.sendSystemMessage(Component.literal(announcement));
        }
        data.setDirty();return true;
    }
    /** Only server-side, validated objective/kill handlers submit contributions. */
    public boolean credit(PatrolData data,ServerPlayer player,Session session,int points){
        if(points<=0||sessions.get(session.site)!=session||session.notice>0)return false;
        var site=data.sites.get(session.site);
        if(site==null||!loaded(player.serverLevel(),site)||!nearby(player,site)||!allowed(player.serverLevel(),player.blockPosition()))return false;
        session.scores.merge(player.getUUID(),points,(a,b)->(int)Math.min(Integer.MAX_VALUE,(long)a+b));
        data.setDirty();return true;
    }
    void tick(ServerLevel l,PatrolData data){
        if(drivers.isEmpty()&&sessions.isEmpty()&&pending.isEmpty()&&cooldowns.isEmpty())return;
        if(cooldowns.values().removeIf(until->until<=l.getGameTime()))data.setDirty();
        for(var session:List.copyOf(sessions.values())){
            var site=data.sites.get(session.site);
            var driver=drivers.get(session.type);
            // No forced chunk tickets. A partially restored arena must not count as a loss or a clear.
            if(site!=null&&!loaded(l,site))continue;
            data.setDirty();
            Result result=Result.ABORT;
            if(site!=null&&site.event()==session.type&&eligible(l,site,driver)){
                if(session.notice>0){session.notice--;continue;}
                result=session.remaining--<=0?Result.LOSS:driver.step(l,site,session);
                if(result==Result.RUNNING)continue;
            }
            sessions.remove(session.site);
            cooldowns.put(session.site,l.getGameTime()+1200);
            if(result==Result.WIN){
                session.scores.forEach((id,score)->{
                    int amount=driver.glimmer(session,id,score);
                    if(amount>0)pending.add(new Award(session.id,id,amount));
                });
            }
            if(driver!=null&&site!=null)driver.cleanup(l,site,session);
        }
        if(pending.removeIf(a->{
            var p=l.getServer().getPlayerList().getPlayer(a.player);
            return p!=null&&p.level()==l&&p.isAlive()&&!p.isSpectator()&&allowed(l,p.blockPosition())
                    &&LootDrops.glimmer(l,p.position(),a.amount,a.player);
        }))data.setDirty();
        if(drivers.isEmpty())return;
        opportunities(l,data,l.players());
    }
    void opportunities(ServerLevel l,PatrolData data,List<ServerPlayer> players){
        for(var p:players){
            if(!p.isAlive()||p.isSpectator())continue;
            boolean participating=false;
            for(var siteId:sessions.keySet()){
                var site=data.sites.get(siteId);
                if(site!=null&&nearby(p,site)){participating=true;break;}
            }
            if(participating)continue;
            var id=p.getUUID();
            Integer remaining=clocks.get(id);
            int left=remaining==null?interval(l):remaining;
            if(left>0){clocks.put(id,left-1);data.setDirty();continue;}
            if(l.getGameTime()%100!=0)continue;
            var options=new ArrayList<Site>();
            for(var s:data.loadedSites.values())if(drivers.containsKey(s.event())&&nearby(p,s))options.add(s);
            options.sort((a,b)->{
                int byTime=Long.compare(lastPlayed.getOrDefault(a.event(),-1L),lastPlayed.getOrDefault(b.event(),-1L));
                return byTime!=0?byTime:Double.compare(a.beacon().distSqr(p.blockPosition()),b.beacon().distSqr(p.blockPosition()));
            });
            for(var s:options)if(request(l,data,p,s)){
                clocks.computeIfPresent(id,(key,seconds)->seconds==0?interval(l):seconds);
                break;
            }
        }
    }
    private static CompoundTag numbers(Map<UUID,? extends Number> values){
        var tag=new CompoundTag();
        values.forEach((k,v)->tag.putLong(k.toString(),v.longValue()));
        return tag;
    }
    private static void integers(CompoundTag tag,Map<UUID,Integer> dst){
        for(var key:tag.getAllKeys())dst.put(UUID.fromString(key),tag.getInt(key));
    }
    CompoundTag save(){
        var n=new CompoundTag();n.put("Clocks",numbers(clocks));n.put("Cooldowns",numbers(cooldowns));
        lastPlayed.forEach((k,v)->n.putLong("Played"+k,v));
        var runs=new ListTag();
        for(var s:sessions.values()){
            var a=new CompoundTag();a.putUUID("Id",s.id);a.putUUID("Site",s.site);a.putInt("Type",s.type);
            a.putInt("Notice",s.notice);a.putInt("Time",s.remaining);a.put("State",s.state.copy());
            a.put("Scores",numbers(s.scores));runs.add(a);
        }
        n.put("Runs",runs);var awards=new ListTag();
        for(var a:pending){
            var t=new CompoundTag();t.putUUID("Event",a.event);t.putUUID("Player",a.player);
            t.putInt("Amount",a.amount);awards.add(t);
        }
        n.put("Awards",awards);return n;
    }
    void load(CompoundTag n){
        integers(n.getCompound("Clocks"),clocks);var cd=n.getCompound("Cooldowns");
        for(var key:cd.getAllKeys())cooldowns.put(UUID.fromString(key),cd.getLong(key));
        for(int i=1;i<=10;i++){String key="Played"+i;if(n.contains(key))lastPlayed.put(i,n.getLong(key));}
        for(var entry:n.getList("Runs",Tag.TAG_COMPOUND)){
            var a=(CompoundTag)entry;
            var s=new Session(a.getUUID("Id"),a.getUUID("Site"),a.getInt("Type"),a.getInt("Notice"),a.getInt("Time"),a.getCompound("State").copy());
            integers(a.getCompound("Scores"),s.scores);sessions.put(s.site,s);
        }
        for(var entry:n.getList("Awards",Tag.TAG_COMPOUND)){
            var a=(CompoundTag)entry;
            pending.add(new Award(a.getUUID("Event"),a.getUUID("Player"),a.getInt("Amount")));
        }
    }
}
