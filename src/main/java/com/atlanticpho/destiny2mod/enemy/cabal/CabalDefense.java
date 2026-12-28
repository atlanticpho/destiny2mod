package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenPlacement;
import com.atlanticpho.destiny2mod.patrol.PatrolData;
import com.atlanticpho.destiny2mod.world.quarry.CabalPosts;
import java.util.*;
import com.atlanticpho.destiny2mod.world.quarry.MineSector;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import static com.atlanticpho.destiny2mod.enemy.cabal.CabalDuty.Role.*;

/** One watch per regular site or quarry sector, independent of the four terrain pieces. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class CabalDefense extends SavedData {
    static final class Watch {
        final Set<UUID> members=new HashSet<>();
        int deployed, waves;
        long due,reset,retry;
        UUID enemy;
    }
    final Map<UUID,Watch> watches=new HashMap<>();
    final Map<Long,CabalPosts> loaded=new HashMap<>();
    static CabalDefense get(ServerLevel l){
        return l.getDataStorage().computeIfAbsent(new Factory<>(CabalDefense::new,CabalDefense::load),"d2_cabal_sites");
    }
    @SubscribeEvent public static void mineLoad(ChunkEvent.Load event){
        if(event.getLevel() instanceof ServerLevel l&&l.dimension()==Level.OVERWORLD
                &&event.getChunk() instanceof LevelChunk chunk&&MineSector.owner(chunk))
            get(l).loaded.put(chunk.getPos().toLong(),MineSector.read(chunk));
    }
    @SubscribeEvent public static void mineUnload(ChunkEvent.Unload event){
        if(event.getLevel() instanceof ServerLevel l&&l.dimension()==Level.OVERWORLD
                &&event.getChunk() instanceof LevelChunk chunk&&MineSector.owner(chunk))
            forget(l,chunk.getPos().toLong());
    }
    public static void bind(ServerLevel l,long chunk,PatrolData.Site site){
        var posts=CabalPosts.resolve(site);
        if(posts!=null)get(l).loaded.put(chunk,posts);
    }
    public static void forget(ServerLevel l,long chunk){get(l).loaded.remove(chunk);}
    private static final String[][] TEAMS={
        {"legionary","phalanx","legionary","psion","war_beast"},
        {"centurion","legionary","phalanx","incendior","psion"},
        {"colossus","legionary","phalanx","gladiator","psion"},
        {"centurion","legionary","legionary","war_beast","war_beast"}
    };
    private static final String[] SCOUTS={"legionary","war_beast","legionary","psion","war_beast"};
    private static final String[] CLOSE={"legionary","legionary","phalanx","incendior","psion"};
    private static String mineKind(MineSector.Group group,int i){
        return switch(group.team()){
            case "sentry" -> TEAMS[0][i];
            case "assault" -> TEAMS[1][i];
            case "heavy" -> TEAMS[2][i];
            default -> CLOSE[i];
        };
    }
    static CabalEntity unit(ServerLevel l,String kind){
        return CabalRegistry.ALL.get("cabal_"+kind+"_base").get().create(l);
    }
    private boolean team(ServerLevel l,CabalPosts plan,Watch w,int lane,CabalDuty.Role role){
        int bit=1<<(lane+(role==GUARD?0:role==GUN?4:6));
        if((w.deployed&bit)!=0)return true;
        var route=role==PATROL?plan.routes().get(lane):List.<BlockPos>of();
        var point=switch(role){
            case GUN -> plan.guns().get(lane);
            case GUARD -> plan.posts().get(lane);
            default -> route.getFirst();
        };
        if(!l.isPositionEntityTicking(point)||!FallenPlacement.allowed(l,point)||FallenPlacement.nearby(l,point,8))return false;
        int count=role==GUN?1:role==PATROL&&plan.sector()==null&&plan.size()==0?2:5;
        var batch=new ArrayList<Mob>(count);
        for(int i=0;i<count;i++){
            String kind=switch(role){
                case GUN -> "scorpius";
                case PATROL -> SCOUTS[i];
                default -> plan.sector()!=null?mineKind(plan.sector().groups().get(lane),i):TEAMS[plan.size()==0?0:(lane+1)%TEAMS.length][i];
            };
            var mob=unit(l,kind);
            if(mob==null)return false;
            if(plan.sector()!=null&&role!=GUN){
                var feet=role==GUARD?plan.sector().groups().get(lane).feet().get(i):route.get(i*4);
                if(mob.getBbWidth()>1)feet=plan.sector().pivot(feet);
                if(FallenPlacement.nearby(l,feet,8)||!FallenPlacement.room(l,mob,feet,plan.site()))return false;
                for(var prev:batch)if(prev.getBoundingBox().intersects(mob.getBoundingBox()))return false;
            }else if(role==GUN){
                if(!FallenPlacement.room(l,mob,point,plan.site()))return false;
            }else{
                var anchor=point;
                // Narrow upper decks get a marksman. Heavy infantry cover the lower approach.
                if(role==GUARD&&plan.size()==0&&i!=3){
                    anchor=switch(plan.site().variant()){
                        case "A2" -> plan.site().targets().getFirst();
                        case "B2" -> plan.site().entrances().getLast();
                        default -> point;
                    };
                }
                if(!FallenPlacement.position(l,mob,anchor,plan.site(),i,batch))return false;
            }
            if(!l.isPositionEntityTicking(mob.blockPosition()))return false;
            float yaw=plan.yaw()+(role==GUN&&plan.size()==2&&lane==0?-90:0);
            if(plan.sector()!=null&&role==GUN){
                var focus=plan.posts().get(Math.min(lane,plan.posts().size()-1));
                yaw=(float)Math.toDegrees(Math.atan2(point.getX()-focus.getX(),focus.getZ()-point.getZ()));
            }
            mob.setYRot(yaw);mob.setYHeadRot(yaw);mob.setYBodyRot(yaw);
            new CabalDuty(plan.watchId(),role,role==PATROL?point:mob.blockPosition(),route,0,i).assign(mob);
            batch.add(mob);
        }
        for(var mob:batch){
            if(!l.addFreshEntity(mob)){
                for(var m:batch)if(m.isAddedToLevel())m.discard();
                return false;
            }
        }
        for(var mob:batch)w.members.add(mob.getUUID());
        w.deployed|=bit;w.reset=0;setDirty();return true;
    }
    void alarm(UUID site,LivingEntity target){
        var w=watches.get(site);
        if(w==null||w.enemy!=null||target==null||MineSector.isWatch(site)&&w.waves>0)return;
        w.enemy=target.getUUID();w.due=target.level().getGameTime()+100;setDirty();
    }
    void trackRelief(CabalEntity unit){
        var w=watches.get(unit.duty.site);
        if(w!=null){w.members.add(unit.getUUID());w.reset=0;setDirty();}
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event){
        if(!(event.getEntity() instanceof CabalEntity mob)||mob.duty==null||!(event.getLevel() instanceof ServerLevel l))return;
        var reason=mob.getRemovalReason();
        if(reason==null||!reason.shouldDestroy()&&reason!=Entity.RemovalReason.CHANGED_DIMENSION)return;
        var data=get(l);
        var w=data.watches.get(mob.duty.site);
        if(w!=null&&w.members.remove(mob.getUUID())){
            if(w.members.isEmpty())w.reset=l.getGameTime()+2400;
            data.setDirty();
        }
    }
    private static boolean near(ServerLevel l,CabalPosts p){
        if(p.sector()==null&&FallenPlacement.nearby(l,p.site().beacon(),64))return true;
        if(p.sector()!=null){
            for(var route:p.routes())for(int i=0;i<route.size();i+=8)
                if(FallenPlacement.nearby(l,route.get(i),64))return true;
        }
        for(var post:p.posts())if(FallenPlacement.nearby(l,post,64))return true;
        for(var drop:p.drops())if(FallenPlacement.nearby(l,drop,64))return true;
        return false;
    }
    void populate(ServerLevel l,CabalPosts p,long now){
        if(l.getDifficulty()==Difficulty.PEACEFUL||!l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        UUID id=p.site().id(),key=p.watchId();
        var w=watches.get(key);
        if(w!=null&&w.reset==0&&now<w.retry&&(w.enemy==null||w.waves>=p.waves()||now<w.due))return;
        boolean near=near(l,p);
        if(p.sector()!=null&&w!=null&&w.reset!=0){
            if(w.reset>0&&now>=w.reset){watches.remove(key);setDirty();w=null;}
            else{
                // Remember the last occupied tick even when the owner chunk next unloads.
                if(near){w.reset=now+2400;setDirty();}
                return;
            }
        }
        if(!near)return;
        var ledger=PatrolData.get(l);
        if(ledger.events.at(id)!=null||ledger.tasks.values().stream().anyMatch(t->id.equals(t.site)&&!t.complete))return;
        if(w!=null&&w.enemy!=null&&w.waves<p.waves()&&now>=w.due&&(w.reset==0||now<w.reset)){
            var target=l.getEntity(w.enemy);
            if(p.sector()!=null&&(target==null||!target.isAlive()||target.isSpectator()||
                    w.members.stream().map(l::getEntity).noneMatch(e->e instanceof CabalEntity m&&m.isAlive()&&m.getTarget()==target))){
                w.enemy=null;setDirty();
            }else if(CabalDelivery.dispatch(l,p,w.waves,target instanceof LivingEntity living?living:null)){
                w.waves++;w.due=now+300;
            }else w.due=now+100;
            setDirty();
        }
        if(w!=null&&w.reset!=0){
            if(now<w.reset)return;
            watches.remove(key);setDirty();w=null;
        }
        if(w==null){
            if(p.sector()==null&&FallenPlacement.nearby(l,p.site().beacon(),20))return;
            w=new Watch();watches.put(key,w);
        }
        if(now<w.retry)return;
        boolean complete=true;
        for(int i=0;i<p.guns().size();i++)complete&=team(l,p,w,i,GUN);
        for(int i=0;i<p.posts().size();i++)complete&=team(l,p,w,i,GUARD);
        for(int i=0;i<p.routes().size();i++)complete&=team(l,p,w,i,PATROL);
        w.retry=complete?Long.MAX_VALUE:now+200;
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel l)||l.dimension()!=Level.OVERWORLD||l.players().isEmpty())return;
        long now=l.getGameTime();
        if(now%10!=0)return;
        var data=get(l);
        for(var e:data.loaded.entrySet())if((e.getKey().hashCode()&1)==(now/10&1))data.populate(l,e.getValue(),now);
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        var rows=new ListTag();
        watches.forEach((id,w)->{
            if(w.deployed==0)return;
            var t=new CompoundTag();
            t.putUUID("Id",id);t.putInt("Deployed",w.deployed);t.putInt("Waves",w.waves);
            t.putLong("Due",w.due);t.putLong("Reset",w.reset);
            if(w.enemy!=null)t.putUUID("Enemy",w.enemy);
            var members=new ListTag();w.members.forEach(m->members.add(NbtUtils.createUUID(m)));
            t.put("Members",members);rows.add(t);
        });
        tag.put("Watches",rows);return tag;
    }
    static CabalDefense load(CompoundTag tag,HolderLookup.Provider lookup){
        var data=new CabalDefense();
        for(var row:tag.getList("Watches",Tag.TAG_COMPOUND)){
            var t=(CompoundTag)row;var w=new Watch();
            w.deployed=t.getInt("Deployed");w.waves=t.getInt("Waves");w.due=t.getLong("Due");w.reset=t.getLong("Reset");
            if(t.hasUUID("Enemy"))w.enemy=t.getUUID("Enemy");
            for(var id:t.getList("Members",Tag.TAG_INT_ARRAY))w.members.add(NbtUtils.loadUUID(id));
            data.watches.put(t.getUUID("Id"),w);
        }
        return data;
    }
}
