package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.enemy.*;
import com.atlanticpho.destiny2mod.enemy.fallen.*;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class PatrolTests {
    private static void check(boolean v,String message){if(!v)throw new AssertionError(message);}
    private record Fixture(ServerPlayer player,PatrolData data,PatrolData.Site site,PatrolData.Task task,PatrolStationEntity beacon){
        void close(){data.tasks.remove(player.getUUID());data.sites.remove(site.id());data.cooldowns.remove(player.getUUID());beacon.discard();}
    }
    private static Fixture fixture(GameTestHelper h,int kind){
        var l=h.getLevel();var p=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"PatrolTest")){@Override public boolean hasDisconnected(){return false;}};
        p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();var pos=h.absolutePos(new BlockPos(1,4,1));p.setPos(Vec3.atBottomCenterOf(pos));
        var d=PatrolData.get(l);var s=new PatrolData.Site(UUID.randomUUID(),pos,pos.offset(8,0,0),pos.offset(0,0,8),pos.offset(3,0,0),pos.offset(0,0,-4));d.sites.put(s.id(),s);
        for(var point:java.util.List.of(s.beacon(),s.first(),s.second(),s.chest())){
            l.setBlock(point.below(),Blocks.STONE.defaultBlockState(),2);
            l.setBlock(point,Blocks.AIR.defaultBlockState(),2);l.setBlock(point.above(),Blocks.AIR.defaultBlockState(),2);
        }
        var b=new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(),l);b.configure(s.id(),0,0,null);b.setPos(Vec3.atBottomCenterOf(pos));l.addFreshEntity(b);
        var t=new PatrolData.Task(p.getUUID(),s.id(),kind);d.tasks.put(p.getUUID(),t);return new Fixture(p,d,s,t,b);
    }
    @GameTest(template="empty") public static void markedKillsOwnerAndDuplicateIsolation(GameTestHelper h){
        var f=fixture(h,0);var mob=FallenRegistry.type("dreg").get().create(h.getLevel());mob.setPos(f.player.position());
        check(!PatrolService.countKill(h.getLevel(),mob,f.player),"ordinary/spawn egg mobs cannot advance patrol");PatrolService.tag(mob,f.task);
        var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Other"));check(!PatrolService.countKill(h.getLevel(),mob,other),"another player's kill does not steal/advance task");
        check(PatrolService.countKill(h.getLevel(),mob,f.player),"marked owned kill counts");check(!PatrolService.countKill(h.getLevel(),mob,f.player)&&f.task.progress==1,"repeat death counted once");f.close();h.succeed();
    }
    @GameTest(template="empty") public static void scanPauseStageAndServerDistance(GameTestHelper h){
        var f=fixture(h,1);f.task.scanning=true;PatrolService.advanceScan(f.player,f.task,f.site,100);check(f.task.scanTicks==0,"outside radius cannot scan");
        f.player.setPos(Vec3.atCenterOf(f.site.first()));PatrolService.advanceScan(f.player,f.task,f.site,140);check(f.task.scanTicks==140,"near scan progresses");
        f.player.setPos(Vec3.atCenterOf(f.site.beacon()));PatrolService.advanceScan(f.player,f.task,f.site,100);check(f.task.scanTicks==140,"leaving pauses without reset");
        f.player.setPos(Vec3.atCenterOf(f.site.first()));PatrolService.advanceScan(f.player,f.task,f.site,160);check(f.task.progress==1&&!f.task.scanning&&f.task.scanTicks==0,"next point requires its own interaction");
        f.player.setPos(Vec3.atCenterOf(f.site.second()));f.task.scanning=true;PatrolService.advanceScan(f.player,f.task,f.site,300);check(f.task.complete&&f.task.glimmer==120,"second scan completes once");f.close();h.succeed();
    }
    @GameTest(template="empty") public static void rewardsEjectBeforePickupAndExactlyOnce(GameTestHelper h){
        var f=fixture(h,0);PatrolService.complete(f.player,f.task,f.site);int before=Workshop.balance(f.player);int count=f.task.rewards.size();
        for(int i=0;i<36;i++)f.player.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        PatrolService.claim(f.player,f.task);check(Workshop.balance(f.player)==before,"ejection does not credit wallet");
        var items=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.LootItemEntity.class,f.player.getBoundingBox().inflate(10),e->f.player.getUUID().equals(e.getTarget()));
        var currency=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,f.player.getBoundingBox().inflate(10),e->f.player.getUUID().equals(e.owner()));
        check(items.size()==count&&currency.size()==1&&currency.getFirst().amount()==150,"all rewards emitted as owned pickups");
        check(items.stream().allMatch(e->e.hasPickUpDelay()&&e.getDeltaMovement().y>0),"rewards spray upward before pickup");
        check(!f.data.tasks.containsKey(f.player.getUUID()),"dispatch closes task even with full bag");
        PatrolService.claim(f.player,f.task);check(Workshop.balance(f.player)==before&&f.task.rewards.isEmpty(),"stale claim cannot duplicate rewards");
        var copper=items.stream().filter(e->e.getItem().is(Items.COPPER_INGOT)).findFirst().orElseThrow();copper.setNoPickUpDelay();copper.playerTouch(f.player);
        check(!copper.isRemoved()&&copper.getItem().getCount()==2,"full bag keeps ground payload");
        f.player.getInventory().setItem(8,ItemStack.EMPTY);copper.playerTouch(f.player);
        check(copper.isRemoved()&&f.player.getInventory().getItem(8).getCount()==2,"touch delivers exact original material");
        items.forEach(e->e.discard());currency.forEach(e->e.discard());f.close();h.succeed();
    }
    @GameTest(template="empty") public static void saveRestoresTasksMembersAndLockedRewards(GameTestHelper h){
        var f=fixture(h,1);f.task.scanTicks=160;f.task.scanning=true;f.task.members.add(UUID.randomUUID());f.task.counted.add(UUID.randomUUID());f.task.portal=UUID.randomUUID();f.task.elapsed=220;
        var restored=PatrolData.load(f.data.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());var t=restored.tasks.get(f.player.getUUID());
        check(t.id.equals(f.task.id)&&t.members.equals(f.task.members)&&t.portal.equals(f.task.portal)&&t.scanTicks==160&&t.elapsed==220,"progress, portal and unloaded members persist");
        PatrolService.complete(f.player,f.task,f.site);f.task.currencyPaid=true;f.task.chestUntil=0;restored=PatrolData.load(f.data.save(new CompoundTag(),h.getLevel().registryAccess()),h.getLevel().registryAccess());t=restored.tasks.get(f.player.getUUID());
        check(t.complete&&t.currencyPaid&&t.rewards.getFirst().is(Items.COPPER_INGOT)&&t.chestUntil==0,"expired chest still retains locked unclaimed items after reload");f.close();h.succeed();
    }
    @GameTest(template="empty") public static void actionDistanceAndConcurrentOwners(GameTestHelper h){
        var f=fixture(h,0);f.data.tasks.remove(f.player.getUUID());f.player.setPos(f.player.position().add(30,0,0));PatrolService.action(f.player,f.site.id(),1);check(!f.data.tasks.containsKey(f.player.getUUID()),"remote request rejected");
        f.player.setPos(Vec3.atCenterOf(f.site.beacon()));PatrolService.action(f.player,f.site.id(),1);check(f.data.tasks.containsKey(f.player.getUUID()),"valid beacon starts task");
        UUID started=f.data.tasks.get(f.player.getUUID()).id;PatrolService.action(f.player,f.site.id(),1);check(f.data.tasks.get(f.player.getUUID()).id.equals(started),"duplicate start cannot replace active task");
        var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Other"));other.setPos(f.player.position());PatrolService.action(other,f.site.id(),0);
        check(!f.data.tasks.containsKey(other.getUUID()),"no combat offers");
        PatrolService.action(other,f.site.id(),5);check(f.data.tasks.remove(other.getUUID()).kind==5,"concurrent collecting");f.close();h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30) public static void portalPropagatesTaskAndReloadDoesNotDuplicate(GameTestHelper h){
        var f=fixture(h,0);var l=h.getLevel();var p=f.site.beacon().above(12);for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)l.setBlock(p.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
        var portal=FallenRegistry.PORTAL.get().create(l);portal.setPos(Vec3.atBottomCenterOf(p));portal.configure(FallenVariant.defaultFor("dreg"),2);PatrolService.tag(portal,f.task);
        for(int i=0;i<37;i++)portal.tick();check(portal.spawnedCount()==1&&f.task.members.size()==1,"spawn registers member before another wave");
        var resumed=FallenRegistry.PORTAL.get().create(l);resumed.load(portal.saveWithoutId(new CompoundTag()));for(int i=0;i<28;i++)resumed.tick();check(resumed.spawnedCount()==2&&f.task.members.size()==2,"saved portal spawns only remaining unit");
        for(var id:List.copyOf(f.task.members)){var mob=l.getEntity(id);check(mob!=null&&mob.getPersistentData().getUUID(PatrolService.TASK_TAG).equals(f.task.id),"correct owner task tag");mob.discard();}
        f.close();resumed.tick();check(resumed.isRemoved(),"expired task portal stops before spawning");h.succeed();
    }
    @GameTest(template="empty") public static void rejectContainerAndWater(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(1,6,1));l.setBlock(p.below(),Blocks.CHEST.defaultBlockState(),2);check(!PatrolService.clear(l,p),"never uses player container as foundation");
        l.setBlock(p.below(),Blocks.STONE.defaultBlockState(),2);l.setBlock(p,Blocks.WATER.defaultBlockState(),2);check(!PatrolService.clear(l,p),"reject liquid anchor");h.succeed();
    }

    @GameTest(template="empty") public static void collectionOrderReturnAndSurvey(GameTestHelper h){
        var f=fixture(h,5);var l=h.getLevel();
        var a=new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(),l);
        a.configure(f.site.id(),1,0,f.player.getUUID());a.setPos(Vec3.atBottomCenterOf(f.site.first()));
        var b=new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(),l);
        b.configure(f.site.id(),1,1,f.player.getUUID());b.setPos(Vec3.atBottomCenterOf(f.site.second()));
        f.player.setPos(b.position());PatrolService.interact(f.player,b);
        check(f.task.progress==0,"cannot collect out of order");
        f.player.setPos(a.position());PatrolService.interact(f.player,a);PatrolService.interact(f.player,a);
        check(f.task.progress==1,"sample collected once");
        f.player.setPos(b.position());PatrolService.interact(f.player,b);
        check(f.task.progress==2&&!f.task.complete,"must return samples");
        f.player.setPos(f.beacon.position());PatrolService.interact(f.player,f.beacon);
        check(f.task.complete&&f.task.members.isEmpty()&&f.task.glimmer==120,"delivery finishes without enemies");
        f.close();
        var g=fixture(h,4);g.player.setPos(a.position());PatrolService.advanceSurvey(g.player,g.task,g.site,40);
        check(g.task.scanTicks==40,"survey starts without interaction");
        g.player.setPos(g.beacon.position());PatrolService.advanceSurvey(g.player,g.task,g.site,20);
        check(g.task.scanTicks==0&&g.task.progress==0,"survey interrupted");
        g.player.setPos(a.position());PatrolService.advanceSurvey(g.player,g.task,g.site,60);
        g.player.setPos(b.position());PatrolService.advanceSurvey(g.player,g.task,g.site,60);
        check(g.task.complete&&g.task.members.isEmpty(),"survey completed");g.close();h.succeed();
    }
}
