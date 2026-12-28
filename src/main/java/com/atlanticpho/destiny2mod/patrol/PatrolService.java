package com.atlanticpho.destiny2mod.patrol;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.cabal.CabalDefense;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.light.*;

import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.core.Direction;
import com.atlanticpho.destiny2mod.world.quarry.PatrolVenues;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class PatrolService {
    public static final int SCAN_DURATION_TICKS = 300;
    public static final double SCAN_RADIUS = 4;
    public static boolean inScanRange(net.minecraft.world.entity.player.Player player, BlockPos target) {
        return player.level().dimension() == Level.OVERWORLD && player.distanceToSqr(Vec3.atCenterOf(target)) <= SCAN_RADIUS * SCAN_RADIUS;
    }
    public static final String TASK_TAG="D2PatrolTask";
    private static final String OWNER_TAG="D2PatrolOwner";
    public static final int SCAN=1, SURVEY=4, COLLECT=5, SURVEY_TICKS=60;
    private static final List<LivingDeathEvent> deaths=new ArrayList<>();
    public static boolean managed(Entity e){return e.getPersistentData().hasUUID(TASK_TAG);}
    public static void tag(Entity e,PatrolData.Task t){e.getPersistentData().putUUID(TASK_TAG,t.id);e.getPersistentData().putUUID(OWNER_TAG,t.owner);}
    public static boolean active(ServerLevel l,UUID task){return PatrolData.get(l).tasks.values().stream().anyMatch(t->t.id.equals(task)&&!t.complete);}
    private static PatrolData.Task task(PatrolData data,Entity entity){
        return task(data,entity.getPersistentData());
    }
    static PatrolData.Task task(PatrolData data,CompoundTag tag){
        if(!tag.hasUUID(TASK_TAG)||!tag.hasUUID(OWNER_TAG))return null;
        var task=data.tasks.get(tag.getUUID(OWNER_TAG));return task!=null&&task.id.equals(tag.getUUID(TASK_TAG))?task:null;
    }
    /** Permanent removal and confirmed death retire the same membership once.
     * Chunk unloads and dimension transfers retain the persisted member. */
    static boolean retireMember(PatrolData data,CompoundTag tag,UUID member,Entity.RemovalReason reason){
        if(reason==null||!reason.shouldDestroy())return false;
        var task=task(data,tag);
        if(task==null||!task.members.remove(member))return false;
        data.setDirty();return true;
    }
    public static void spawned(ServerLevel l,Entity mob){
        if(!managed(mob))return;
        var data=PatrolData.get(l);var task=task(data,mob);
        if(task!=null&&!task.complete&&task.members.add(mob.getUUID()))data.setDirty();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(!(event.getLevel() instanceof ServerLevel level)||level.dimension()!=Level.OVERWORLD)return;
        var entity=event.getEntity();if(!(entity instanceof PatrolStationEntity)&&!managed(entity))return;
        var data=PatrolData.get(level);
        if(entity instanceof PatrolStationEntity station){
            if(!validStation(data,station,level.getGameTime())){event.setCanceled(true);return;}
            data.loadedStations.add(station.getUUID());
        }
        if(managed(entity)){
            var task=task(data,entity);if(task==null||task.complete){event.setCanceled(true);return;}
            if(entity instanceof LivingEntity&&task.members.add(entity.getUUID()))data.setDirty();
        }
    }
    @SubscribeEvent public static void unloaded(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        var entity=event.getEntity();
        if(level.dimension()==Level.OVERWORLD&&entity instanceof PatrolStationEntity station)
            PatrolData.get(level).loadedStations.remove(station.getUUID());
        if(managed(entity))retireMember(PatrolData.get(level),entity.getPersistentData(),entity.getUUID(),entity.getRemovalReason());
    }
    private static boolean validStation(PatrolData data,PatrolStationEntity station,long now){
        if(!data.sites.containsKey(station.site))return false;
        if(station.kind()==0)return station.owner==null;
        var task=data.tasks.get(station.owner);
        if(station.kind()==1)return task!=null&&!task.complete&&task.site.equals(station.site)
                &&task.progress==station.index&&task.progress<2;
        return station.kind()==2&&task!=null&&task.complete&&task.site.equals(station.site)&&task.chestUntil>now;
    }
    @SubscribeEvent public static void chunk(ChunkEvent.Load e){
        if(!(e.getLevel() instanceof ServerLevel l)||l.dimension()!=Level.OVERWORLD||!(e.getChunk() instanceof LevelChunk chunk))return;
        var site=PatrolVenues.read(chunk);
        if(site==null)return;
        var data=PatrolData.get(l);
        data.loadedSites.put(chunk.getPos().toLong(),site);
        CabalDefense.bind(l,chunk.getPos().toLong(),site);
        if(!site.equals(data.sites.put(site.id(),site)))data.setDirty();
    }
    @SubscribeEvent public static void unload(ChunkEvent.Unload e){
        if(e.getLevel() instanceof ServerLevel l && l.dimension()==Level.OVERWORLD && e.getChunk() instanceof LevelChunk chunk
                && PatrolVenues.read(chunk)!=null){
            PatrolData.get(l).loadedSites.remove(chunk.getPos().toLong());
            CabalDefense.forget(l,chunk.getPos().toLong());
        }
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent e){deaths.clear();}
    static boolean loaded(ServerLevel l,BlockPos p){
        return l.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4)!=null;
    }
    public static boolean clear(ServerLevel l,BlockPos p){
        if(!loaded(l,p)||!l.getWorldBorder().isWithinBounds(p))return false;
        var floor=l.getBlockState(p.below());
        if(floor.hasBlockEntity()||!floor.isFaceSturdy(l,p.below(),Direction.UP)||!floor.getFluidState().isEmpty())return false;
        for(int i=0;i<2;i++){
            var pos=p.above(i);
            var state=l.getBlockState(pos);
            if(!state.getFluidState().isEmpty()||state.hasBlockEntity()||!state.getCollisionShape(l,pos).isEmpty())return false;
        }
        return true;
    }
    private static void station(ServerLevel l,PatrolData.Site s,BlockPos p,int kind,int index,UUID owner){
        if(!clear(l,p))return;
        if(l.getEntitiesOfClass(PatrolStationEntity.class,new AABB(p).inflate(2),e->s.id().equals(e.site)&&e.kind()==kind&&e.index==index&&Objects.equals(owner,e.owner)).isEmpty()){
            var e=new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(),l);e.configure(s.id(),kind,index,owner);e.setPos(Vec3.atBottomCenterOf(p));l.addFreshEntity(e);
        }
    }
    private static void ensureStations(ServerLevel l,PatrolData.Site s,PatrolData.Task t){
        if(t==null){station(l,s,s.beacon(),0,0,null);return;}
        if(!t.complete&&t.progress<2){
            station(l,s,t.progress==0?s.first():s.second(),1,t.progress,t.owner);
            return;
        }
        if(t!=null&&t.complete&&t.chestUntil>l.getGameTime()&&loaded(l,s.chest())){
            if(clear(l,s.chest()))station(l,s,s.chest(),2,0,t.owner);
            else {t.chestUntil=0;PatrolData.get(l).setDirty();}
        }
    }
    private static boolean near(ServerPlayer p,BlockPos b){return p.isAlive()&&!p.isSpectator()&&p.serverLevel().dimension()==Level.OVERWORLD&&p.distanceToSqr(Vec3.atCenterOf(b))<=36;}
    private static boolean hasBeacon(ServerPlayer p,PatrolData.Site s){return near(p,s.beacon())&&!p.serverLevel().getEntitiesOfClass(PatrolStationEntity.class,new AABB(s.beacon()).inflate(2),e->e.kind()==0&&s.id().equals(e.site)).isEmpty();}
    public static void interact(ServerPlayer p,PatrolStationEntity e){
        if(e.site==null||e.isRemoved()||p.level()!=e.level()||p.level().dimension()!=Level.OVERWORLD||p.distanceToSqr(e)>36||p.isSpectator()||!p.isAlive())return;var d=PatrolData.get(p.serverLevel());var s=d.sites.get(e.site);if(s==null)return;
        var t=d.tasks.get(p.getUUID());
        if(e.kind()==0&&t!=null&&t.complete&&!d.sites.containsKey(t.site)&&hasBeacon(p,s)){
            dispatch(p,t,d,Vec3.atBottomCenterOf(s.beacon()).add(0,.8,0));
            return;
        }
        if(e.kind()==0 && t!=null && !t.complete && t.site.equals(s.id()) && t.kind==COLLECT && t.progress==2){
            complete(p,t,s);
        } else if(e.kind()==0){var n=new CompoundTag();n.putBoolean("Offer",true);n.putUUID("Site",s.id());n.putBoolean("Active",t!=null);n.putBoolean("Reward",t!=null&&t.complete&&t.site.equals(s.id()));n.putBoolean("Elsewhere",t!=null&&t.complete&&!t.site.equals(s.id()));NetworkHandler.sendToClientPlayer(new PatrolPacket(n),p);}
        else if(e.kind()==1&&Objects.equals(e.owner,p.getUUID())&&t!=null&&!t.complete&&t.site.equals(s.id())&&t.progress==e.index&&t.progress<2){
            if(t.kind==COLLECT){t.progress++;d.setDirty();ensureStations(p.serverLevel(),s,t);sync(p,t,s);return;}
            if(t.kind!=SCAN)return;
            if(com.atlanticpho.destiny2mod.ghost.GhostService.summon(p)==null)return;
            t.scanning=true;d.setDirty();sync(p,t,s);
        }
        else if(e.kind()==2&&Objects.equals(e.owner,p.getUUID())&&t!=null&&t.site.equals(s.id()))claim(p,t);
    }
    public static void pauseScan(ServerPlayer p){
        var d=PatrolData.get(p.serverLevel());var t=d.tasks.get(p.getUUID());
        if(t==null||t.complete||!t.scanning)return;
        t.scanning=false;d.setDirty();var s=d.sites.get(t.site);if(s!=null)sync(p,t,s);
    }
    public static void action(ServerPlayer p,UUID site,int op){
        var d=PatrolData.get(p.serverLevel());var s=d.sites.get(site);if(s==null||!hasBeacon(p,s))return;var t=d.tasks.get(p.getUUID());
        if(op==2){if(t!=null&&t.complete&&t.site.equals(site))claim(p,t);return;}
        if(op==3){if(t!=null&&!t.complete)finish(p.serverLevel(),t,"巡逻已放弃");return;}
        if(op!=SCAN&&op!=SURVEY&&op!=COLLECT)return;
        if(d.events.at(site)!=null){
            tell(p,"本处正在交战，结束后可接取巡逻");return;
        }
        if(t!=null){tell(p,"请先完成当前巡逻或领取待领奖励");return;}
        if(d.cooldowns.getOrDefault(p.getUUID(),0L)>p.serverLevel().getGameTime()){tell(p,"信标正在重新校准，请稍后再试");return;}
        if(!clear(p.serverLevel(),s.beacon())||!clear(p.serverLevel(),s.first())||!clear(p.serverLevel(),s.second())){
            tell(p,"巡逻点被遮挡或尚未加载，暂时无法接取");return;
        }
        t=new PatrolData.Task(p.getUUID(),site,op);d.tasks.put(p.getUUID(),t);d.setDirty();ensureStations(p.serverLevel(),s,t);sync(p,t,s);
    }
    private static void tell(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){if(!e.isCanceled()&&e.getEntity().level() instanceof ServerLevel&&managed(e.getEntity()))deaths.add(e);}
    public static boolean countKill(ServerLevel l,LivingEntity victim,Entity killer){
        if(l.dimension()!=Level.OVERWORLD||!managed(victim)||!(killer instanceof ServerPlayer p)||p.level()!=l)return false;var d=PatrolData.get(l);var t=d.tasks.get(p.getUUID());
        if(t==null||t.complete||t.kind!=0||!t.id.equals(victim.getPersistentData().getUUID(TASK_TAG))||!t.counted.add(victim.getUUID()))return false;
        var s=d.sites.get(t.site);if(s==null||victim.distanceToSqr(Vec3.atCenterOf(s.beacon()))>112*112)return false;
        t.progress++;d.setDirty();if(t.progress>=12)complete(p,t,s);return true;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var server=e.getServer();var l=server.overworld();var d=PatrolData.get(l);
        for(var death:List.copyOf(deaths))if(!death.isCanceled()&&death.getEntity().isDeadOrDying()){
            retireMember(d,death.getEntity().getPersistentData(),death.getEntity().getUUID(),Entity.RemovalReason.KILLED);
            countKill((ServerLevel)death.getEntity().level(),death.getEntity(),death.getSource().getEntity());
        }deaths.clear();
        if(l.getGameTime()%20!=0)return;
        d.events.tick(l,d);
        if(l.getGameTime()%100==0){
            for(var site:d.loadedSites.values()){
                for(var player:l.players())if(!player.isSpectator()&&player.blockPosition().closerThan(site.beacon(),96)){
                    ensureStations(l,site,null);
                    break;
                }
            }
        }
        // Actual joins own membership. A closed task rejects its late loads;
        // loaded stations resolve by UUID without scanning unrelated entities.
        for(var id:List.copyOf(d.loadedStations)){
            var entity=l.getEntity(id);
            if(!(entity instanceof PatrolStationEntity station)||entity.isRemoved()){d.loadedStations.remove(id);continue;}
            if(!validStation(d,station,l.getGameTime()) || l.getGameTime()%100==0 && !clear(l,station.blockPosition()))station.discard();
        }
        for(var t:List.copyOf(d.tasks.values())){
            var p=server.getPlayerList().getPlayer(t.owner);var s=d.sites.get(t.site);
            if(t.complete){
                if(p!=null&&s!=null){
                    if(t.chestUntil>l.getGameTime()&&l.getGameTime()%100==0)ensureStations(l,s,t);
                    sync(p,t,s);
                }
                continue;
            }
            if(s==null){finish(l,t,"巡逻站点已移除");continue;}
            if(p==null){if(t.kind==SURVEY)t.scanTicks=0;t.offlineTicks+=20;d.setDirty();if(t.offlineTicks>6000)finish(l,t,"巡逻已过期");continue;}
            t.offlineTicks=0;t.elapsed+=20;if(t.elapsed>=7200){finish(l,t,"巡逻超时");continue;}
            if(p.serverLevel()==l&&p.isAlive()&&!p.isSpectator()){
                if(l.getGameTime()%100==0)ensureStations(l,s,t);
                if(t.kind==SCAN)advanceScan(p,t,s,20);
                if(t.kind==SURVEY)advanceSurvey(p,t,s,20);
            }else if(t.kind==SURVEY)t.scanTicks=0;
            sync(p,t,s);d.setDirty();
        }
        if(d.cooldowns.entrySet().removeIf(c->c.getValue()<l.getGameTime()))d.setDirty();
    }
    public static void advanceScan(ServerPlayer p,PatrolData.Task t,PatrolData.Site s,int ticks){
        if(!t.owner.equals(p.getUUID())||!t.site.equals(s.id())||t.complete||t.kind!=SCAN||!t.scanning||p.serverLevel().dimension()!=Level.OVERWORLD||!p.isAlive()||p.isSpectator())return;
        var target=t.progress==0?s.first():s.second();if(!inScanRange(p,target))return;
        t.scanTicks+=ticks;if(t.scanTicks>=SCAN_DURATION_TICKS){t.scanTicks=0;t.scanning=false;t.progress++;if(t.progress>=2)complete(p,t,s);else ensureStations(p.serverLevel(),s,t);}
        PatrolData.get(p.serverLevel()).setDirty();
    }
    public static void advanceSurvey(ServerPlayer p,PatrolData.Task t,PatrolData.Site s,int ticks){
        if(t.complete||t.kind!=SURVEY||!t.owner.equals(p.getUUID())||!t.site.equals(s.id()))return;
        var pos=t.progress==0?s.first():s.second();
        if(!inScanRange(p,pos)||!p.isAlive()||p.isSpectator()||!clear(p.serverLevel(),pos)
                ||p.serverLevel().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),Vec3.atCenterOf(pos),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p))
                    .getType()!=HitResult.Type.MISS){
            t.scanTicks=0;return;
        }
        t.scanTicks+=ticks;
        if(t.scanTicks>=SURVEY_TICKS){t.scanTicks=0;t.progress++;if(t.progress==2)complete(p,t,s);else ensureStations(p.serverLevel(),s,t);}
        PatrolData.get(p.serverLevel()).setDirty();
    }
    public static void complete(ServerPlayer p,PatrolData.Task t,PatrolData.Site s){
        if(t.complete)return;t.complete=true;t.scanning=false;t.glimmer=t.kind==0?150:120;t.chestUntil=p.serverLevel().getGameTime()+2400;
        t.rewards.add(new ItemStack(Items.COPPER_INGOT,2));var rng=new Random(t.id.getMostSignificantBits()^t.id.getLeastSignificantBits());
        if(p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&rng.nextInt(5)==0){var clazz=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());String set=switch(clazz){case TITAN->"brave_titan";case WARLOCK->"wise_warlock";case HUNTER->"daring_hunter";};t.rewards.add(ArmorItems.create(p,set,ArmorSlot.values()[rng.nextInt(5)],2,LightLevelCalculator.computeLightLevel(p),rng));}
        PatrolData.get(p.serverLevel()).setDirty();cleanup(p.serverLevel(),t);ensureStations(p.serverLevel(),s,t);sync(p,t,s);
        com.atlanticpho.destiny2mod.sanctuary.quest.QuestService.activityCompleted(p,"patrol",t.id);
    }
    public static void claim(ServerPlayer p,PatrolData.Task t){
        var d=PatrolData.get(p.serverLevel());var s=d.sites.get(t.site);
        if(!t.complete||!t.owner.equals(p.getUUID())||d.tasks.get(p.getUUID())!=t||s==null||!(hasBeacon(p,s)||near(p,s.chest())))return;
        var origin=Vec3.atBottomCenterOf(near(p,s.chest())?s.chest():s.beacon()).add(0,.8,0);
        dispatch(p,t,d,origin);
    }
    private static void dispatch(ServerPlayer p,PatrolData.Task t,PatrolData d,Vec3 origin){
        // currencyPaid now records dispatch, not wallet credit. A successful entity spawn owns the reward.
        if(!t.currencyPaid)t.currencyPaid=com.atlanticpho.destiny2mod.loot.LootDrops.glimmer(p.serverLevel(),origin,t.glimmer,t.owner);
        t.rewards.removeIf(stack->com.atlanticpho.destiny2mod.loot.LootDrops.item(p.serverLevel(),origin,stack,t.owner));
        d.setDirty();
        if(t.rewards.isEmpty()&&t.unavailableRewards==null&&t.currencyPaid){d.tasks.remove(t.owner);d.cooldowns.put(t.owner,p.serverLevel().getGameTime()+1200);sendClear(p,"奖励已喷出，触碰拾取；背包满时物品留在地面");}
        else tell(p,t.unavailableRewards!=null?"部分奖励物品暂不可用，已保留，恢复后可领取":"部分奖励尚未掉落，请再次领取");
    }
    private static void cleanup(ServerLevel level,PatrolData.Task task){
        for(var id:List.copyOf(task.members)){var entity=level.getEntity(id);if(entity!=null&&managed(entity)&&task.id.equals(entity.getPersistentData().getUUID(TASK_TAG)))entity.discard();}
        if(task.portal!=null){var portal=level.getEntity(task.portal);if(portal!=null&&managed(portal)&&task.id.equals(portal.getPersistentData().getUUID(TASK_TAG)))portal.discard();}
    }
    private static void finish(ServerLevel l,PatrolData.Task t,String reason){var d=PatrolData.get(l);d.tasks.remove(t.owner);d.cooldowns.put(t.owner,l.getGameTime()+200);cleanup(l,t);d.setDirty();var p=l.getServer().getPlayerList().getPlayer(t.owner);if(p!=null)sendClear(p,reason);}
    private static void sendClear(ServerPlayer p,String text){var n=new CompoundTag();n.putString("Notice",text);NetworkHandler.sendToClientPlayer(new PatrolPacket(n),p);}
    public static void sync(ServerPlayer p,PatrolData.Task t,PatrolData.Site s){
        var n=new CompoundTag();n.putUUID("Site",s.id());n.putBoolean("Active",true);n.putInt("Kind",t.kind);n.putInt("Progress",t.progress);n.putInt("ScanTicks",t.scanTicks);n.putBoolean("Scanning",t.scanning);n.putBoolean("Complete",t.complete);n.putInt("Seconds",Math.max(0,(7200-t.elapsed)/20));
        BlockPos target=t.complete?(t.chestUntil>p.serverLevel().getGameTime()?s.chest():s.beacon()):t.kind==0?s.battle():t.progress>=2?s.beacon():t.progress==0?s.first():s.second();n.putLong("Target",target.asLong());n.putBoolean("InDimension",p.serverLevel().dimension()==Level.OVERWORLD);NetworkHandler.sendToClientPlayer(new PatrolPacket(n),p);
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("d2patrol")
            .then(Commands.literal("locate").executes(c->{var p=c.getSource().getPlayerOrException();var s=PatrolData.get(p.serverLevel()).sites.values().stream().min(Comparator.comparingDouble(v->v.beacon().distSqr(p.blockPosition()))).orElse(null);c.getSource().sendSuccess(()->Component.literal(s==null?"尚未发现带信标的结构":"主世界巡逻信标："+s.beacon().toShortString()),false);return 1;}))
            .then(Commands.literal("abandon").executes(c->{var p=c.getSource().getPlayerOrException();var t=PatrolData.get(p.serverLevel()).tasks.get(p.getUUID());if(t!=null&&!t.complete)finish(p.serverLevel().getServer().overworld(),t,"巡逻已放弃");return 1;})));
    }
    private PatrolService(){}
}
