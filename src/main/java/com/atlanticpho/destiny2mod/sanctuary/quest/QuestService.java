package com.atlanticpho.destiny2mod.sanctuary.quest;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.menu.GuardianMenuData;
import com.atlanticpho.destiny2mod.perk.*;
import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Server-thread task transactions. NPC proximity is checked by the interaction/network caller. */
public final class QuestService {
    public static final int[] RANKS={0,300,700,1200,1800,2600,3600,4800,6200,7800,9600,11600,13600,15600,17800,20000};
    private static final int[] CONTRIBUTION_RANKS={0,250,750,1500,3000,5000};
    private record RankMilestone(int level,String material,int count,int armorTier) {}
    private static final List<RankMilestone> RITUAL_MILESTONES=List.of(new RankMilestone(7,"enhancement_core",3,0),new RankMilestone(13,"",1,4),new RankMilestone(16,"ascendant_alloy",1,0));
    private static final List<RankMilestone> GUNSMITH_MILESTONES=List.of(new RankMilestone(7,"enhancement_core",3,0),new RankMilestone(13,"enhancement_prism",2,0),new RankMilestone(16,"ascendant_alloy",1,0));
    private static List<RankMilestone> milestones(String vendor){return vendor.equals("banshee44")?GUNSMITH_MILESTONES:RITUAL_MILESTONES;}
    private static BiConsumer<ServerPlayer,String> listener=(player,vendor)->{};
    public static void setChangeListener(BiConsumer<ServerPlayer,String> next){listener=Objects.requireNonNull(next);}
    public static boolean supports(String vendor){return QuestCatalog.current().vendors().containsKey(vendor);}
    public static boolean hasMet(ServerPlayer player,String vendor){return QuestSavedData.get(player.serverLevel()).account(player.getUUID()).met.contains(vendor);}
    public static void meet(ServerPlayer player,String vendor){
        if(!supports(vendor))return;var d=data(player);var a=d.account(player.getUUID());if(a.met.add(vendor))d.setDirty();ensureWeeklies(player,d,a);
    }
    private static QuestSavedData data(ServerPlayer player){var d=QuestSavedData.get(player.serverLevel());calendar(player,d);return d;}
    static void calendar(ServerPlayer player,QuestSavedData d){
        var world=player.serverLevel().getServer().overworld();var settings=QuestCatalog.current().settings();
        long raw=switch(settings.clock()){
            case "played_time" -> world.getGameTime();
            case "real_time" -> System.currentTimeMillis();
            default -> world.getDayTime();
        };
        long oldDay=d.day,oldWeek=d.week;boolean changedClock=!d.clockMode.equals(settings.clock())||d.cycleDays!=settings.weekDays();
        if(raw!=d.clockRaw||changedClock||d.clockRealSeconds!=settings.realDaySeconds()){
            QuestCalendar.advance(d,settings,raw);d.setDirty();
            if(oldDay!=d.day||oldWeek!=d.week||changedClock)for(var online:world.getServer().getPlayerList().getPlayers()){
                var account=d.accounts.get(online.getUUID());if(account!=null&&!account.met.isEmpty())changed(online,"");}
        }
    }
    private static void ensureWeeklies(ServerPlayer player,QuestSavedData d,QuestSavedData.Account a){
        boolean changed=a.tasks.values().removeIf(t->t.definition.kind().equals("weekly")&&!t.complete&&t.acceptedWeek<d.week);
        for(String vendor:a.met)for(var def:QuestCatalog.current().vendors().getOrDefault(vendor,List.of())){
            if(!def.kind().equals("weekly")||!def.available()||a.weeklyReceipts.getOrDefault(def.id(),-1L)>=d.week)continue;
            var t=newTask(player,d,def);a.tasks.put(t.id,t);a.weeklyReceipts.put(def.id(),d.week);changed=true;
        }
        if(changed)d.setDirty();
    }
    public static int rank(int reputation){int result=1;for(int i=1;i<RANKS.length&&reputation>=RANKS[i];i++)result=i+1;return result;}
    public static CompoundTag snapshot(ServerPlayer player,String vendor){
        var d=data(player);var a=d.account(player.getUUID());ensureWeeklies(player,d,a);
        var out=header(player,d,a,vendor);var entries=new ListTag();
        if(a.met.contains(vendor)){
            if(!vendor.equals("hawthorne")&&!vendor.equals("ikora"))fixedMilestones(a,vendor,entries);
            for(var task:a.tasks.values())if(task.definition.vendor().equals(vendor))entries.add(view(task.definition,task,true));
            for(var definition:QuestCatalog.current().vendors().getOrDefault(vendor,List.of())){
                boolean hasActive=false;
                for(var task:a.tasks.values())if(task.definition.id().equals(definition.id())&&!task.complete){hasActive=true;break;}
                boolean received=definition.kind().equals("daily")&&a.dailyReceipts.getOrDefault(definition.id(),-1L)>=d.day;
                boolean weekly=definition.kind().equals("weekly");
                if(!hasActive&&!received&&(!weekly||!definition.available()))entries.add(view(definition,null,true));
            }
        }
        out.put("Entries",entries);return out;
    }
    public static CompoundTag journal(ServerPlayer player){
        var d=data(player);var a=d.account(player.getUUID());ensureWeeklies(player,d,a);
        var out=header(player,d,a,"");var entries=new ListTag();for(var t:a.tasks.values())entries.add(view(t.definition,t,false));
        out.put("Entries",entries);return out;
    }
    private static CompoundTag header(ServerPlayer p,QuestSavedData d,QuestSavedData.Account a,String vendor){
        var n=new CompoundTag();int rep=a.reputation.getOrDefault(vendor,0);var thresholds=vendor.equals("hawthorne")?CONTRIBUTION_RANKS:RANKS;
        int rank=1;for(int i=1;i<thresholds.length&&rep>=thresholds[i];i++)rank=i+1;
        n.putString("Vendor",vendor);n.putLong("Day",d.day);n.putLong("Week",d.week);n.putInt("WeekDays",QuestCatalog.current().settings().weekDays());
        n.putString("Clock",QuestCatalog.current().settings().clock());
        n.putInt("Reputation",rep);n.putInt("Rank",rank);n.putInt("RankGoal",thresholds[Math.min(rank,thresholds.length-1)]);n.putInt("RankFloor",thresholds[rank-1]);
        n.putInt("MaxRank",thresholds.length);n.putBoolean("PermanentReputation",vendor.equals("hawthorne"));
        n.putInt("PendingRankItems",a.engrams(vendor));
        n.putInt("PendingRankBonuses",a.rankBonuses.getOrDefault(vendor,List.of()).size());
        n.putInt("ReportsCompleted",a.reportWeek==d.week?a.reportsCompleted:0);n.putInt("ReportsMax",6);
        n.putInt("Prestige",a.prestige.getOrDefault(vendor,0));n.putInt("Glimmer",PlayerWallet.glimmer(p));n.putInt("Dust",p.getData(ModAttachmentTypes.BRIGHT_DUST.get()));
        n.putBoolean("Met",a.met.contains(vendor));return n;
    }
    private static CompoundTag view(QuestDefinition def,QuestSavedData.Task task,boolean atVendor){
        var n=new CompoundTag();n.putString("Id",task==null?def.id():task.id.toString());n.putString("Definition",def.id());n.putString("Vendor",def.vendor());
        n.putString("Title",def.title());n.putString("Description",def.description());n.putString("Kind",def.kind());n.putString("Icon",def.icon());
        String status=task!=null?(task.complete?"complete":"active"):def.available()?"available":"locked";
        n.putString("Status",status);n.putBoolean("Available",task!=null||def.available());n.putString("UnavailableReason",task==null?def.unavailableReason():"");
        n.putBoolean("CanAccept",atVendor&&task==null&&def.available()&&!def.kind().equals("weekly"));
        n.putBoolean("CanClaim",atVendor&&task!=null&&task.complete);
        n.putBoolean("CanAbandon",task!=null&&!task.complete&&!def.kind().equals("weekly"));
        boolean canSubmit=false,canInspect=false;var objectives=new ListTag();
        for(int i=0;i<def.objectives().size();i++){var o=def.objectives().get(i);var tag=new CompoundTag();
            tag.putString("Text",o.text());tag.putInt("Target",o.target());int progress=task==null?0:task.progress[i];tag.putInt("Progress",progress);objectives.add(tag);
            if(progress<o.target()){canSubmit|=o.event().equals("deliver");canInspect|=o.event().startsWith("inspect_");}}
        n.put("Objectives",objectives);n.putBoolean("CanSubmit",atVendor&&task!=null&&!task.complete&&canSubmit);
        n.putBoolean("CanInspect",task!=null&&!task.complete&&canInspect);n.putInt("PendingItems",task==null?0:task.pending.size()
                +(task.unavailablePending==null?0:task.unavailablePending.size())
                +(task.nextReward<0?0:def.reward().items().size()-task.nextReward));
        var rewards=new ListTag();var r=def.reward();
        if(task==null||!task.currencyPaid){
            if(r.reputation()>0)rewards.add(rewardLine((def.vendor().equals("hawthorne")?"聚居地贡献":"声望")+" +"+r.reputation(),"",r.reputation()));
            if(r.glimmer()>0)rewards.add(currencyLine("微光",r.glimmer(),"currency_glimmer"));
            if(r.dust()>0)rewards.add(currencyLine("光尘",r.dust(),"currency_dust"));
        }
        if(task!=null&&task.complete){
            // Pending rolls stay on the server even after a partial claim.
            for(var stack:task.pending)rewards.add(r.armor()&&stack.getItem() instanceof D2ArmorPiece
                    ?randomArmorLine():stackLine(stack));
            if(task.unavailablePending!=null||task.nextReward>=0)rewards.add(rewardLine("待恢复的奖励已保留","",1));
        }else{
            for(var item:r.items())if(item.resolved()!=Items.AIR)
                rewards.add(rewardLine((item.resolved()==null?item.item():item.resolved().getDescription().getString())+" ×"+item.count(),item.item(),item.count()));
            if(r.armor())rewards.add(randomArmorLine());
        }
        n.put("Rewards",rewards);return n;
    }
    private static CompoundTag randomArmorLine(){return rewardLine("随机传奇护甲 ×1（阶级 3）","",1);}
    private static ItemStack rollArmor(ServerPlayer player,long seed,int tier,String promisedClass){
        String set=switch(promisedClass.isEmpty()?player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName():promisedClass){
            case "titan"->"brave_titan";case "hunter"->"daring_hunter";case "warlock"->"wise_warlock";
            default->throw new IllegalArgumentException("Unknown promised armor class "+promisedClass);
        };
        var slots=ArmorSlot.values();
        var slot=slots[new Random(seed).nextInt(slots.length)];
        int light=Math.min(PlayerLightData.getCap(player),LightLevelCalculator.computeLightLevel(player));
        return ArmorItems.create(player,set,slot,tier,light,new Random());
    }
    private static QuestSavedData.Task newTask(ServerPlayer p,QuestSavedData d,QuestDefinition def){
        var task=new QuestSavedData.Task(def,d.day,d.week);
        if(def.reward().armor()){
            task.armorSeed=p.getRandom().nextLong();
            task.armorClass=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName();
        }
        return task;
    }
    private static ItemStack fixedMaterial(RankMilestone milestone){
        return new ItemStack(com.atlanticpho.destiny2mod.workshop.Workshop.material(milestone.material()),milestone.count());
    }
    // Old saves mixed T3 base drops with extra materials and T4 armor in the same list.
    static void splitLegacyMilestones(QuestSavedData.Account a){
        a.rankRewards.forEach((vendor,items)->{
            var extras=milestones(vendor);
            items.removeIf(stack->{
                for(var extra:extras){
                    boolean matches=extra.armorTier()>0
                            ?stack.getItem() instanceof D2ArmorPiece&&stack.getOrDefault(ModDataComponents.TIER.get(),0)==extra.armorTier()
                            :stack.is(com.atlanticpho.destiny2mod.workshop.Workshop.material(extra.material()));
                    if(matches){
                        a.rankBonuses.computeIfAbsent(vendor,k->new ArrayList<>()).add(stack);
                        return true;
                    }
                }
                return false;
            });
        });
        a.rankRewards.values().removeIf(List::isEmpty);
    }
    private static void fixedMilestones(QuestSavedData.Account a,String vendor,ListTag entries){
        int current=rank(a.reputation.getOrDefault(vendor,0));
        for(var milestone:milestones(vendor)){
            if(milestone.armorTier()>0)continue;
            var n=new CompoundTag();n.putString("Id","rank_preview_"+milestone.level());n.putString("Vendor",vendor);n.putString("Kind","rank_preview");
            n.putString("Title","阶级 "+milestone.level()+" 额外奖励");n.putString("Description","达到该阶级后可单独领取额外奖励，不消耗光球。");
            boolean earned=current>=milestone.level();n.putString("Status",earned?"complete":"locked");n.putBoolean("Available",earned);
            n.putString("UnavailableReason",earned?"已解锁，奖励已加入待领取列表或已领取。":"需要声望阶级 "+milestone.level());
            var objectives=new ListTag();var objective=new CompoundTag();objective.putString("Text","达到声望阶级 "+milestone.level());objective.putInt("Progress",Math.min(current,milestone.level()));objective.putInt("Target",milestone.level());objectives.add(objective);n.put("Objectives",objectives);
            var rewards=new ListTag();
            rewards.add(stackLine(fixedMaterial(milestone)));
            n.put("Rewards",rewards);entries.add(n);
        }
    }
    private static CompoundTag stackLine(ItemStack stack){
        var row=rewardLine(stack.getHoverName().getString(),BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.getCount());
        var tier=stack.get(ModDataComponents.TIER.get());
        if(tier!=null)row.putInt("Tier",tier);
        return row;
    }
    private static CompoundTag currencyLine(String label,int count,String sprite){
        var row=rewardLine(label+" +"+count,"",count);row.putString("Icon",sprite);return row;
    }
    private static CompoundTag rewardLine(String text,String item,int count){var n=new CompoundTag();n.putString("Text",text);if(!item.isBlank())n.putString("Item",item);n.putInt("Count",count);return n;}
    public static String action(ServerPlayer player,String vendor,String id,String operation){
        if(!player.isAlive()||player.isSpectator()||!supports(vendor))return "当前无法执行此操作";
        var d=data(player);var a=d.account(player.getUUID());if(!a.met.contains(vendor))return "请先与这位商人交谈";ensureWeeklies(player,d,a);
        if(operation.equals("reset")){
            if(vendor.equals("hawthorne"))return "聚居地贡献是永久进度";
            if(a.reputation.getOrDefault(vendor,0)<20000)return "声望尚未达到最高等级";
            a.reputation.put(vendor,0);a.prestige.merge(vendor,1,Integer::sum);d.setDirty();changed(player,vendor);return "声望已重置，已取得奖励保留";
        }
        if(operation.equals("claim")&&(id.equals("rank_rewards")||id.equals("rank_bonus"))){
            boolean bonus=id.equals("rank_bonus");
            var queues=bonus?a.rankBonuses:a.rankRewards;
            var items=queues.get(vendor);
            if(items==null||items.isEmpty())return "暂无待领取的升级奖励";
            var first=items.getFirst();
            var inventory=player.getInventory();
            if(inventory.getFreeSlot()<0&&inventory.getSlotWithRemainingSpace(first)<0)return "背包已满，奖励继续保留";
            // Never skip a blocked reward or drain the rest of the vendor's balance.
            givePending(player,items.subList(0,1));
            if(items.isEmpty())queues.remove(vendor);
            d.setDirty();changed(player,vendor);
            if(!first.isEmpty())return "背包已满，剩余奖励继续保留";
            return bonus?"额外奖励已领取":"升级奖励已领取";
        }
        if(operation.equals("accept")){
            var def=QuestCatalog.current().definitions().get(id);
            if(def==null||!def.vendor().equals(vendor)||!def.available()||def.kind().equals("weekly"))return "这项任务当前不能接取";
            if(a.tasks.values().stream().anyMatch(t->!t.complete&&t.definition.id().equals(id)))return "已经接取这项任务";
            if(def.kind().equals("daily")){
                if(a.dailyReceipts.getOrDefault(id,-1L)>=d.day)return "今天已经接取过这项悬赏";
                long total=a.tasks.values().stream().filter(t->!t.complete&&t.definition.kind().equals("daily")).count();
                long own=a.tasks.values().stream().filter(t->!t.complete&&t.definition.kind().equals("daily")&&t.definition.vendor().equals(vendor)).count();
                if(total>=12||own>=4)return "悬赏持有数量已满";
                a.dailyReceipts.put(id,d.day);
            }else if(a.tasks.values().stream().anyMatch(t->!t.complete&&t.definition.kind().equals("activity")))return "请先完成当前正式委托";
            var task=newTask(player,d,def);a.tasks.put(task.id,task);d.setDirty();changed(player,vendor);return "已接取："+def.title();
        }
        QuestSavedData.Task task;try{task=a.tasks.get(UUID.fromString(id));}catch(IllegalArgumentException ex){return "任务不存在";}
        if(task==null||!task.definition.vendor().equals(vendor))return "任务不存在";
        if(operation.equals("claim"))return claim(player,d,a,task);
        if(operation.equals("abandon")){
            if(task.complete||task.definition.kind().equals("weekly"))return "这项任务不能放弃";
            a.tasks.remove(task.id);a.reportKills.remove(task.id);d.setDirty();changed(player,vendor);return "已放弃任务";
        }
        if(task.complete)return "任务已经完成，可以领取奖励";
        if(operation.equals("submit"))return submit(player,d,a,task);
        if(operation.equals("inspect"))return inspect(player,d,a,task);
        return "未知任务操作";
    }
    private static String claim(ServerPlayer p,QuestSavedData d,QuestSavedData.Account a,QuestSavedData.Task t){
        if(!t.complete)return "任务尚未完成";
        if(!t.currencyPaid){
            t.currencyPaid=true;var r=t.definition.reward();awardReputation(p,a,t.definition.vendor(),r.reputation());
            PlayerWallet.credit(p,com.atlanticpho.destiny2mod.ghost.GhostMods.glimmer(p,r.glimmer()));p.setData(ModAttachmentTypes.BRIGHT_DUST.get(),(int)Math.min(Integer.MAX_VALUE,(long)p.getData(ModAttachmentTypes.BRIGHT_DUST.get())+r.dust()));
            if(t.definition.kind().equals("weekly"))GuardianMenuData.claimedWeekly(p,t.definition.id());
            GuardianMenuData.walletChanged(p);
        }
        if(t.nextReward>=0)rollItems(p,t,t.nextReward);
        givePending(p,t.pending);
        boolean unavailable=t.unavailablePending!=null||t.nextReward>=0;
        boolean delivered=t.pending.isEmpty()&&!unavailable;
        if(delivered)a.tasks.remove(t.id);
        d.setDirty();changed(p,t.definition.vendor());
        if(unavailable)return "部分奖励物品暂不可用，已保留，恢复后可领取";
        return delivered?"奖励已领取":"背包已满，货币已到账，剩余物品保留待领取";
    }
    private static void givePending(ServerPlayer p,List<ItemStack> items){
        for(var it=items.iterator();it.hasNext();){var stack=it.next();var before=stack.copy();p.getInventory().add(stack);
            if(stack.getCount()!=before.getCount())GuardianMenuData.discover(p,before);if(stack.isEmpty())it.remove();}
        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
    }
    private static String submit(ServerPlayer p,QuestSavedData d,QuestSavedData.Account a,QuestSavedData.Task task){
        var requirements=new LinkedHashMap<Item,Integer>();var indexes=new ArrayList<Integer>();
        for(int i=0;i<task.progress.length;i++){var o=task.definition.objectives().get(i);
            if(!o.event().equals("deliver")||task.progress[i]>=o.target())continue;
            if(o.anyOf().size()!=1)return "交付清单无效";
            Item item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.anyOf().iterator().next()));
            requirements.merge(item,o.target()-task.progress[i],Integer::sum);indexes.add(i);}
        if(requirements.isEmpty())return "没有需要交付的物资";
        for(var e:requirements.entrySet())if(count(p,e.getKey())<e.getValue())return "交付物资不足："+e.getKey().getDescription().getString()+" ×"+e.getValue();
        requirements.forEach((item,amount)->consume(p,item,amount));
        for(int index:indexes)task.progress[index]=task.definition.objectives().get(index).target();
        d.setDirty();finishIfReady(p,d,a,task);p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();changed(p,task.definition.vendor());return "物资已交付";
    }
    private static int count(ServerPlayer p,Item item){int count=0;for(var stack:p.getInventory().items)if(stack.is(item))count+=stack.getCount();return count;}
    private static void consume(ServerPlayer p,Item item,int amount){for(var stack:p.getInventory().items){if(stack.is(item)){int take=Math.min(amount,stack.getCount());stack.shrink(take);amount-=take;if(amount==0)return;}}}
    public static void record(ServerPlayer p,String event,int amount,Set<String> tags,String distinctKey,double distance,int y){
        if(amount<=0||!p.isAlive()||p.isSpectator())return;var d=data(p);var a=d.account(p.getUUID());if(a.met.isEmpty())return;ensureWeeklies(p,d,a);
        var vendors=new LinkedHashSet<String>();for(var t:List.copyOf(a.tasks.values())){
            if(t.complete)continue;boolean progressed=false;
            for(int i=0;i<t.progress.length;i++){var o=t.definition.objectives().get(i);if(t.progress[i]>=o.target()||!o.matches(event,tags,distance,y))continue;
                if(o.distinct()){
                    var seen=t.distinct.computeIfAbsent(i,ignored->new HashSet<>());if(seen.contains(distinctKey))continue;
                    if(o.distinctMinimum()>1){var counts=t.grouped.computeIfAbsent(i,ignored->new HashMap<>());
                        int total=Math.min(o.distinctMinimum(),counts.getOrDefault(distinctKey,0)+amount);counts.put(distinctKey,total);progressed=true;
                        if(total<o.distinctMinimum())continue;}
                    seen.add(distinctKey);
                }
                t.progress[i]=Math.min(o.target(),t.progress[i]+(o.distinct()?1:amount));progressed=true;}
            if(progressed){d.setDirty();finishIfReady(p,d,a,t);vendors.add(t.definition.vendor());}}
        for(String vendor:vendors)changed(p,vendor);
    }
    public static void activityCompleted(ServerPlayer p,String activityId,UUID completionId){
        var d=data(p);var a=d.account(p.getUUID());if(!a.activityReceipts.add(completionId))return;d.setDirty();
        com.atlanticpho.destiny2mod.ghost.GhostMods.completed(p,activityId);
        var base=QuestCatalog.current().activityReputation().get(activityId);
        if(base!=null&&a.met.contains(base.vendor())){awardReputation(p,a,base.vendor(),base.amount());changed(p,base.vendor());}
        var report=a.reportKills.remove(completionId);if(a.reportWeek!=d.week){a.reportWeek=d.week;a.reportsCompleted=0;}
        if(a.met.contains("banshee44")&&a.reportsCompleted<6&&report!=null&&report.values().stream().anyMatch(count->count>=15)){
            a.reportsCompleted++;awardReputation(p,a,"banshee44",300);changed(p,"banshee44");}
        record(p,"activity",1,Set.of(activityId),completionId.toString(),0,p.getBlockY());
    }
    public static void noteWeaponKill(ServerPlayer p,String family,net.minecraft.world.entity.LivingEntity victim){
        if(family.isBlank()||family.equals("melee"))return;var d=data(p);var a=d.account(p.getUUID());if(!a.met.contains("banshee44"))return;
        for(var t:a.tasks.values())if(!t.complete&&t.definition.kind().equals("activity"))a.reportKills.computeIfAbsent(t.id,ignored->new HashMap<>()).merge(family,1,Integer::sum);
        var patrol=com.atlanticpho.destiny2mod.patrol.PatrolData.get(p.serverLevel()).tasks.get(p.getUUID());
        if(patrol!=null&&!patrol.complete&&victim.getPersistentData().hasUUID("D2PatrolTask")&&patrol.id.equals(victim.getPersistentData().getUUID("D2PatrolTask")))
            a.reportKills.computeIfAbsent(patrol.id,ignored->new HashMap<>()).merge(family,1,Integer::sum);
        d.setDirty();
    }
    private static void rollItems(ServerPlayer p,QuestSavedData.Task t,int first){
        var items=t.definition.reward().items();
        for(int index=first;index<items.size();index++){
            var spec=items.get(index);
            Item item=spec.resolved();
            if(item==null){t.nextReward=index;return;}
            if(item==Items.AIR)continue;
            int limit=Math.max(1,item.getDefaultMaxStackSize());
            for(int remaining=spec.count();remaining>0;remaining-=limit){
                var stack=new ItemStack(item,Math.min(remaining,limit));
                if(item instanceof GunItem gun)rollGun(p,t.definition.vendor(),stack,gun);
                t.pending.add(stack);
            }
        }
        t.nextReward=-1;
    }
    private static void finishIfReady(ServerPlayer p,QuestSavedData d,QuestSavedData.Account a,QuestSavedData.Task t){
        if(t.complete||!t.done())return;
        rollItems(p,t,0);
        if(t.definition.reward().armor())t.pending.add(rollArmor(p,t.armorSeed,3,t.armorClass));
        t.complete=true;
        d.setDirty();
        var tags=new HashSet<>(Set.of(t.definition.vendor(),t.definition.kind(),t.definition.id()));var families=new HashSet<String>();
        for(var o:t.definition.objectives())if(o.event().equals("kill"))for(String filter:o.allOf())if(filter.startsWith("family:"))families.add(filter.substring(7));
        if(t.definition.kind().equals("daily")&&!families.isEmpty())tags.add("weapon_bounty");
        record(p,"quest_complete",1,tags,t.definition.id(),0,p.getBlockY());
        if(t.definition.vendor().equals("banshee44")&&t.definition.kind().equals("daily"))for(String family:families)record(p,"bounty_family",1,Set.of(family),family,0,p.getBlockY());
        if(!t.definition.completionActivity().isBlank())activityCompleted(p,t.definition.completionActivity(),t.id);
    }
    private static final int WEAPON_TIER=3;
    private static void rollGun(ServerPlayer p,String vendor,ItemStack stack,GunItem gun){
        gun.initializeStoredComponents(stack);var source=ResourceLocation.fromNamespaceAndPath("destiny2mod","sanctuary/"+vendor);
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkRegistry.roll(gun.getGunId(stack),gun.getFixedRarity(),new WeaponRollContext(WEAPON_TIER,source,List.of(),new Random())));
        stack.set(ModDataComponents.LIGHT_LEVEL.get(),Math.min(PlayerLightData.getCap(p),LightLevelCalculator.computeLightLevel(p)));
        stack.set(ModDataComponents.WEAPON_SOURCE.get(),source.toString());stack.set(ModDataComponents.TIER.get(),WEAPON_TIER);
    }
    private static void awardReputation(ServerPlayer p,QuestSavedData.Account a,String vendor,int amount){
        int previous=a.reputation.getOrDefault(vendor,0),next=Math.min(vendor.equals("hawthorne")?5000:20000,previous+amount);a.reputation.put(vendor,next);
        if(vendor.equals("hawthorne"))return;
        for(int level=rank(previous)+1;level<=rank(next);level++){
            var rewards=a.rankRewards.computeIfAbsent(vendor,ignored->new ArrayList<>());
            if(vendor.equals("banshee44")){
                var pool=QuestCatalog.current().rankWeapons().get(vendor);
                var gun=pool.get(p.getRandom().nextInt(pool.size()));
                var stack=new ItemStack(gun);
                rollGun(p,vendor,stack,gun);
                rewards.add(stack);
            }else rewards.add(rollArmor(p,p.getRandom().nextLong(),3,""));
            for(var milestone:milestones(vendor))if(level==milestone.level()){
                a.rankBonuses.computeIfAbsent(vendor,k->new ArrayList<>())
                        .add(milestone.armorTier()>0?rollArmor(p,p.getRandom().nextLong(),milestone.armorTier(),""):fixedMaterial(milestone));
            }
        }
    }
    private static String inspect(ServerPlayer p,QuestSavedData d,QuestSavedData.Account a,QuestSavedData.Task task){
        var pos=p.blockPosition();var target=p.pick(6,1,false);if(target instanceof net.minecraft.world.phys.BlockHitResult hit)pos=hit.getBlockPos();
        boolean progressed=false;for(int i=0;i<task.progress.length;i++){
            var o=task.definition.objectives().get(i);if(!o.event().startsWith("inspect_")||task.progress[i]>=o.target())continue;
            var result=QuestInspection.inspect(p,pos,o.event());if(!result.success())return result.message();
            String site=o.event()+":"+p.level().dimension().location();
            var projects=a.inspectedProjects.computeIfAbsent(site,ignored->new ArrayList<>());
            var areas=a.inspectedAreas.computeIfAbsent(site,ignored->new ArrayList<>());
            if(!QuestInspection.newProject(projects,result.footprint(),areas,pos))return "这处项目已经验收，请选择新的设施或保留旧设施并实质扩建";
            if(o.event().equals("inspect_lighting"))areas.add(pos.asLong());
            projects.add(result.footprint());String key=site+":"+result.anchor().asLong();
            record(p,o.event(),1,Set.of(),key,0,p.getBlockY());progressed=true;
        }
        if(!progressed)return "这项任务没有待验收目标";d.setDirty();finishIfReady(p,d,a,task);changed(p,task.definition.vendor());return "项目验收完成";
    }
    private static void changed(ServerPlayer p,String vendor){listener.accept(p,vendor);}
    private QuestService(){}
}

