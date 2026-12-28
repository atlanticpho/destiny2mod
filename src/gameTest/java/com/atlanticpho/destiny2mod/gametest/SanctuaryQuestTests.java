package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.sanctuary.quest.*;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_quests")
@PrefixGameTestTemplate(false)
public final class SanctuaryQuestTests {
    private static ServerPlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"QuestTest"));p.setGameMode(GameType.SURVIVAL);
        p.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(2,3,2))));return p;
    }
    private static QuestSavedData.Task task(ServerPlayer p,String definition){
        return QuestSavedData.get(p.serverLevel()).account(p.getUUID()).tasks.values().stream().filter(t->t.definition.id().equals(definition)).findFirst().orElseThrow();
    }
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static void cleanup(ServerPlayer p){QuestSavedData.get(p.serverLevel()).accounts.remove(p.getUUID());}
    private record CalendarCopy(long day,long week,long ticks,long raw,long remainder,long seconds,long start,String mode,int days){
        CalendarCopy(QuestSavedData d){this(d.day,d.week,d.calendarTicks,d.clockRaw,d.clockRemainder,d.clockRealSeconds,d.cycleStartTick,d.clockMode,d.cycleDays);}
        void restore(QuestSavedData d){d.day=day;d.week=week;d.calendarTicks=ticks;d.clockRaw=raw;d.clockRemainder=remainder;d.clockRealSeconds=seconds;d.cycleStartTick=start;d.clockMode=mode;d.cycleDays=days;}
    }
    private static void nextWeek(QuestSavedData d){long ticks=QuestCatalog.current().settings().weekDays()*24000L;d.calendarTicks+=ticks;d.day=d.calendarTicks/24000L;d.week++;d.cycleStartTick+=ticks;}

    @GameTest(template="empty",timeoutTicks=30)
    public static void completedRewardSurvivesFullInventoryAndReplay(GameTestHelper h){
        var p=player(h);var data=QuestSavedData.get(h.getLevel());
        try {
            check(QuestCatalog.current().definitions().size()>=35,"Data pack supplies actual task definitions");
            QuestService.snapshot(p,"zavala");check(!QuestService.hasMet(p,"zavala"),"Remote query cannot meet a vendor");
            QuestService.meet(p,"zavala");QuestService.action(p,"zavala","zavala_clear","accept");
            var t=task(p,"zavala_clear");
            QuestService.record(p,"kill",20,Set.of("hostile","minecraft:zombie"),"minecraft:zombie",0,60);
            QuestService.record(p,"kill",10,Set.of("hostile","minecraft:skeleton"),"minecraft:skeleton",0,60);
            check(t.complete&&t.pending.size()==1,"Completion seals the physical reward");
            for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
            int before=PlayerWallet.glimmer(p);QuestService.action(p,"zavala",t.id.toString(),"claim");
            check(PlayerWallet.glimmer(p)==before+150&&t.currencyPaid&&t.pending.getFirst().getCount()==4,"Currency paid once, full-bag reward stays pending");
            QuestService.action(p,"zavala",t.id.toString(),"claim");check(PlayerWallet.glimmer(p)==before+150,"Repeated claim cannot pay twice");
            var saved=QuestSavedData.load(data.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());
            data.accounts.put(p.getUUID(),saved.account(p.getUUID()));t=task(p,"zavala_clear");
            check(t.complete&&t.currencyPaid&&t.pending.getFirst().is(Items.COOKED_BEEF),"Save round trip preserves exact pending reward and paid receipt");
            p.getInventory().setItem(8,ItemStack.EMPTY);String id=t.id.toString();QuestService.action(p,"zavala",id,"claim");
            check(p.getInventory().getItem(8).is(Items.COOKED_BEEF)&&p.getInventory().getItem(8).getCount()==4,"Only the original pending stack is delivered");
            QuestService.action(p,"zavala",id,"claim");check(PlayerWallet.glimmer(p)==before+150,"Stale receipt is harmless");
        } finally {cleanup(p);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void weeklyRolloverKeepsEarnedAndDailyProgress(GameTestHelper h){
        var p=player(h);var d=QuestSavedData.get(h.getLevel());var calendar=new CalendarCopy(d);
        try {
            QuestService.meet(p,"shaxx");QuestService.meet(p,"zavala");QuestService.action(p,"shaxx","shaxx_shield","accept");
            QuestService.record(p,"shield",5,Set.of("hostile"),"",0,60);
            UUID receipt=UUID.randomUUID();QuestService.activityCompleted(p,"shaxx_assessment",receipt);
            QuestService.activityCompleted(p,"shaxx_assessment",receipt);check(task(p,"shaxx_weekly").progress[0]==1,"Same activity receipt advances once");
            QuestService.activityCompleted(p,"shaxx_assessment",UUID.randomUUID());QuestService.activityCompleted(p,"shaxx_assessment",UUID.randomUUID());
            UUID earned=task(p,"shaxx_weekly").id,expired=task(p,"zavala_weekly").id;
            nextWeek(d);QuestService.snapshot(p,"zavala");
            var a=d.account(p.getUUID());check(a.tasks.get(earned).complete,"Earned previous-week reward survives refresh");
            check(!a.tasks.containsKey(expired)&&task(p,"zavala_weekly").acceptedWeek==d.week,"Incomplete weekly replaced with new cycle");
            check(task(p,"shaxx_shield").progress[0]==5,"Accepted daily progress survives the week");
        } finally {calendar.restore(d);cleanup(p);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void rankRewardsStayWithTheirVendorAndHawthorneHasSixLevels(GameTestHelper h){
        var p=player(h);var d=QuestSavedData.get(h.getLevel());
        try {
            QuestService.meet(p,"shaxx");QuestService.meet(p,"zavala");QuestService.meet(p,"hawthorne");
            var a=d.account(p.getUUID());a.reputation.put("shaxx",299);
            QuestService.action(p,"shaxx","shaxx_shield","accept");QuestService.record(p,"shield",12,Set.of("hostile"),"",0,60);
            QuestService.action(p,"shaxx",task(p,"shaxx_shield").id.toString(),"claim");
            check(a.rankRewards.get("shaxx").size()==1,"One crossed rank creates one sealed reward");
            QuestService.action(p,"zavala","rank_rewards","claim");check(a.rankRewards.get("shaxx").size()==1,"Another vendor cannot claim this reward");
            var saved=QuestSavedData.load(d.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());
            check(saved.account(p.getUUID()).rankRewards.get("shaxx").size()==1,"Vendor source persists");
            a.reputation.put("hawthorne",5000);var view=QuestService.snapshot(p,"hawthorne");
            check(view.getInt("Rank")==6&&view.getInt("MaxRank")==6&&view.getBoolean("PermanentReputation"),"Hawthorne uses permanent six-level contribution");
        } finally {cleanup(p);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void constructionInspectionSharesProgressButCannotReuseProject(GameTestHelper h){
        var p=player(h);var level=h.getLevel();var d=QuestSavedData.get(level);var calendar=new CalendarCopy(d);
        var center=h.absolutePos(new BlockPos(2,3,2));
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            level.setBlock(center.offset(x,-1,z),Blocks.STONE_BRICKS.defaultBlockState(),2);
            level.setBlock(center.offset(x,2,z),Blocks.STONE_BRICKS.defaultBlockState(),2);
            for(int y=0;y<2;y++)level.setBlock(center.offset(x,y,z),(Math.abs(x)==2||Math.abs(z)==2)?Blocks.STONE_BRICKS.defaultBlockState():Blocks.AIR.defaultBlockState(),2);
        }
        level.setBlock(center.offset(0,0,-2),Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER),2);
        level.setBlock(center.offset(0,1,-2),Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),2);
        level.setBlock(center.offset(-1,0,-1),Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.SOUTH).setValue(BedBlock.PART,BedPart.FOOT),2);
        level.setBlock(center.offset(-1,0,0),Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING,Direction.SOUTH).setValue(BedBlock.PART,BedPart.HEAD),2);
        level.setBlock(center.offset(1,0,-1),Blocks.CHEST.defaultBlockState(),2);level.setBlock(center.offset(1,0,1),Blocks.CRAFTING_TABLE.defaultBlockState(),2);
        level.setBlock(center.offset(-2,1,-1),Blocks.GLOWSTONE.defaultBlockState(),2);level.setBlock(center.offset(2,1,1),Blocks.GLOWSTONE.defaultBlockState(),2);
        try {
            QuestService.meet(p,"hawthorne");QuestService.action(p,"hawthorne","hawthorne_room","accept");
            var direct=QuestInspection.inspect(p,center,"inspect_room");
            check(direct.success(),"Functional fixture direct scan: "+direct.message()+" at "+center+", occupied="+direct.footprint().size());
            var daily=task(p,"hawthorne_room");String inspected=QuestService.action(p,"hawthorne",daily.id.toString(),"inspect");
            check(daily.complete,"Existing functional house can be inspected: "+inspected+", player="+p.position()+", ray="+p.pick(6,1,false).getLocation());
            check(task(p,"hawthorne_weekly").progress[2]==1,"One inspection also advances the held weekly");
            nextWeek(d);QuestService.snapshot(p,"hawthorne");
            var weekly=task(p,"hawthorne_weekly");String result=QuestService.action(p,"hawthorne",weekly.id.toString(),"inspect");
            check(!weekly.complete&&weekly.progress[2]==0&&result.contains("已经验收"),"Same unchanged building cannot pay again next cycle");
        } finally {calendar.restore(d);cleanup(p);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void mixedPreyRequiresSixOfEachAndPersistsPartialCounts(GameTestHelper h){
        var p=player(h);var d=QuestSavedData.get(h.getLevel());
        try {
            QuestService.meet(p,"drifter");QuestService.action(p,"drifter","drifter_mixed","accept");
            QuestService.record(p,"kill",16,Set.of("hostile"),"minecraft:zombie",0,60);
            QuestService.record(p,"kill",1,Set.of("hostile"),"minecraft:skeleton",0,60);
            QuestService.record(p,"kill",1,Set.of("hostile"),"minecraft:creeper",0,60);
            check(!task(p,"drifter_mixed").complete&&task(p,"drifter_mixed").progress[1]==1,"16+1+1 is not three species with six kills each");
            var saved=QuestSavedData.load(d.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());d.accounts.put(p.getUUID(),saved.account(p.getUUID()));
            QuestService.record(p,"kill",5,Set.of("hostile"),"minecraft:skeleton",0,60);
            QuestService.record(p,"kill",5,Set.of("hostile"),"minecraft:creeper",0,60);
            check(task(p,"drifter_mixed").complete,"Per-species partial progress survives save and reaches six each");
        }finally {cleanup(p);}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void calendarRebasesSettingsWithoutFreezingOrRewardJumps(GameTestHelper h){
        var d=new QuestSavedData();var game=new QuestCatalog.Settings(7,"game_days",86400);
        QuestCalendar.advance(d,game,24000L*20);long day=d.day,week=d.week;
        var real=new QuestCatalog.Settings(7,"real_time",60);QuestCalendar.advance(d,real,500000);
        check(d.day==day&&d.week==week,"Switching clock sources grants no extra days or cycles");
        QuestCalendar.advance(d,real,560000);check(d.day==day+1,"Real time advances immediately from its saved basis");
        var saved=QuestSavedData.load(d.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());
        QuestCalendar.advance(saved,real,620000);check(saved.day==day+2,"Calendar basis survives restart");
        var shorter=new QuestCatalog.Settings(2,"real_time",60);QuestCalendar.advance(saved,shorter,620000);
        check(saved.week==d.week,"Changing cycle length keeps the current reward cycle");
        QuestCalendar.advance(saved,shorter,740000);check(saved.week==d.week+1,"New length counts forward from configuration change");
        QuestCalendar.advance(saved,game,24000L*2);long before=saved.day;
        QuestCalendar.advance(saved,game,24000L*3);check(saved.day==before+1,"Returning to a smaller source value never freezes the calendar");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void inspectionRejectsMovedMarkerAndAcceptsRealExpansion(GameTestHelper h){
        var old=new HashSet<Long>();for(int i=0;i<24;i++)old.add(new BlockPos(i,64,0).asLong());
        var previous=List.of(Set.copyOf(old));var moved=new HashSet<>(old);moved.remove(new BlockPos(0,64,0).asLong());moved.add(new BlockPos(0,65,0).asLong());
        check(!QuestInspection.newProject(previous,moved),"Moving one occupied block cannot create another defense project");
        var expanded=new HashSet<>(old);for(int i=24;i<36;i++)expanded.add(new BlockPos(i,64,0).asLong());
        check(QuestInspection.newProject(previous,expanded),"Retaining the defense and adding twelve barriers is a substantial expansion");
        check(!QuestInspection.newProject(previous,old),"Moving a light leaves exactly the same defense footprint and cannot pay again");
        var west=new HashSet<Long>();var east=new HashSet<Long>();for(int z=-3;z<=3;z+=2){west.add(new BlockPos(-6,65,z).asLong());east.add(new BlockPos(6,65,z).asLong());}
        var center=new BlockPos(0,65,0);
        check(!QuestInspection.newProject(List.of(west),east,List.of(center.asLong()),center),"Moving all four lights across the same courtyard is not a new lighting project");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=30)
    public static void patrolCompletionPaysConfiguredReputationOnce(GameTestHelper h){
        var p=player(h);var d=QuestSavedData.get(h.getLevel());
        try {
            QuestService.meet(p,"zavala");var id=UUID.randomUUID();int glimmer=PlayerWallet.glimmer(p);
            QuestService.activityCompleted(p,"patrol",id);QuestService.activityCompleted(p,"patrol",id);
            check(d.account(p.getUUID()).reputation.getOrDefault("zavala",0)==100,"Completed patrol grants configured base reputation exactly once");
            check(PlayerWallet.glimmer(p)==glimmer,"Patrol keeps sole ownership of its own microcurrency payout");
        }finally {cleanup(p);}
        h.succeed();
    }
}

