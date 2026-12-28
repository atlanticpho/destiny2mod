package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_perks")
@PrefixGameTestTemplate(false)
public final class SourceConditionalPerkTests {
    @GameTest(template="empty") public static void hipFireGripUsesSharedHipOnlyRulesAndShotSnapshot(GameTestHelper h) {
        try(var perk=new Definition(1866048759L)) {
            var p=player(h);var gun=equip(p,perk.id(),perk.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.BOW);
            com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,0f);
            var state=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();SourceConditionalPerks.tick(p,gun,state,now,true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            near(SourceConditionalPerks.stat(gun,state,"155624089"),25,"hip fire grants source stability points once");
            near(SourceConditionalPerks.stat(gun,state,"1345609583"),15,"hip fire grants source aim-assist points once");
            near(SharedPerkEffects.accuracy(p,gun),.7,"hip-fire accuracy cone contracts thirty percent");
            near(SourceConditionalPerks.rangeScalar(gun),1.2,"bow hip-fire damage falloff distance grows twenty percent");
            double hipDistance=GunDataAccess.falloffDistance(gun,24);var captured=shot(p,gun);
            check(captured.weaponSnapshot().get(ModDataComponents.PERK_ACTIVE.get())!=state,"shot owns a distinct mutable perk component");
            var nested=new net.minecraft.nbt.CompoundTag();nested.putInt("value",7);state.put("snapshot_nested",nested);
            var direct=new ShotContext(p.getUUID(),ShotContext.weaponId(gun),gun,1,0);
            nested.putInt("value",9);
            check(direct.weaponSnapshot().get(ModDataComponents.PERK_ACTIVE.get()).getCompound("snapshot_nested").getInt("value")==7,"direct shot constructor deep-copies nested perk state");
            com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,1f);
            SourceConditionalPerks.tick(p,gun,state,now,true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            near(SharedPerkEffects.accuracy(p,gun),1,"ADS removes hip-fire accuracy benefit");
            near(SourceConditionalPerks.stat(gun,state,"155624089"),0,"ADS removes stability benefit");
            near(SourceConditionalPerks.stat(gun,state,"1345609583"),0,"ADS removes aim assistance benefit");
            near(GunDataAccess.falloffDistance(gun,24),hipDistance*1.2,"shared actual damage distance consumes the modifier");
            near(SourceConditionalPerks.rangeScalar(captured.weaponSnapshot()),1.2,"in-flight shot retains hip state after ADS transition");
            com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,0f);
            SharedPerkEffects.fired(p,gun);
            near(SharedPerkEffects.stat(gun,"155624089"),25,"accepted discharge refreshes stale ADS tick to live hip stats");
            near(SharedPerkEffects.stat(gun,"1345609583"),15,"accepted discharge applies known aim-assist points through shared curves");
            near(SourceConditionalPerks.rangeScalar(gun),1.2,"accepted discharge refreshes damage distance before shot snapshot");
            SourceConditionalPerks.tick(p,gun,state,now,false);check(!state.getBoolean("batch_hip_firing"),"stowing clears conditional hip-fire state");h.succeed();
        }
    }
    @GameTest(template="empty") public static void hipFireGripRespectsSourceFalloffExclusions(GameTestHelper h) {
        try(var perk=new Definition(3118144663L);var fan=new Definition(2770223582L)) {
            var p=player(h);var gun=equip(p,perk.id());var state=SourcePerkEffects.selected(gun);state.putBoolean("batch_hip_firing",true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            for(var type:List.of(WeaponType.SHOTGUN,WeaponType.SNIPER_RIFLE,WeaponType.FUSION_RIFLE)) {
                gun.set(ModDataComponents.WEAPON_TYPE.get(),type);near(SourceConditionalPerks.rangeScalar(gun),1,"native excluded class has no damage falloff increase "+type);
                near(SourceConditionalPerks.stat(gun,state,"155624089"),25,"excluded falloff does not remove known stability points");
            }
            gun=equip(p,perk.id(),fan.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.HAND_CANNON);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            near(SourceConditionalPerks.rangeScalar(gun),1,"Fan Fire intrinsic excludes The Last Word from damage falloff boost");h.succeed();
        }
    }
    @GameTest(template="empty") public static void fourthTimeCreatesAmmoWithoutConsumingReserve(GameTestHelper h) {
        try(var perk=new Definition(1354429876L)) {
            var p=player(h);var gun=equip(p,perk.id());int cap=GunDataAccess.magazineSize(gun);
            gun.set(ModDataComponents.GUN_AMMO.get(),cap-3);gun.set(ModDataComponents.GUN_RESERVE.get(),0);
            for(int i=0;i<3;i++)SourceConditionalPerks.hit(p,shot(p,gun),true);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==cap-3,"requires four precision hits");
            var state=SharedPerkEffects.state(gun);SourceConditionalPerks.tick(p,gun,state,p.level().getGameTime(),false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            SourceConditionalPerks.hit(p,shot(p,gun),true);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==cap-1&&gun.get(ModDataComponents.GUN_RESERVE.get())==0,"fourth hit generates two ammo, retains counter through stow");
            for(int i=0;i<4;i++)SourceConditionalPerks.hit(p,shot(p,gun),true);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==cap,"never overfills native magazine capacity");h.succeed();
        }
    }
    @GameTest(template="empty") public static void fourthTimeWindowExpiryAndBodyHits(GameTestHelper h) {
        try(var perk=new Definition(848860060L)) {
            var p=player(h);var gun=equip(p,perk.id());gun.set(ModDataComponents.GUN_AMMO.get(),0);long now=p.level().getGameTime();
            var state=SourcePerkEffects.selected(gun);state.putInt("batch_fourth_hits",3);state.putLong("batch_fourth_last",now-61);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            SourceConditionalPerks.hit(p,shot(p,gun),false);check(gun.get(ModDataComponents.GUN_AMMO.get())==0,"body hit cannot generate precision ammo");
            SourceConditionalPerks.hit(p,shot(p,gun),true);check(SharedPerkEffects.state(gun).getInt("batch_fourth_hits")==1,"enhanced three-second gap expired");
            state=SharedPerkEffects.state(gun);state.putInt("batch_fourth_hits",3);state.putLong("batch_fourth_last",now-60);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            SourceConditionalPerks.hit(p,shot(p,gun),true);check(gun.get(ModDataComponents.GUN_AMMO.get())==2,"three-second inclusive boundary generates exact two ammo");h.succeed();
        }
    }
    @GameTest(template="empty") public static void killingTallyTargetUnitsAndLiveReloadReset(GameTestHelper h) {
        try(var perk=new Definition(557221067L)) {
            var p=player(h);var gun=equip(p,perk.id(),perk.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();
            for(int i=0;i<5;i++)SourceConditionalPerks.kill(p,shot(p,gun));var captured=shot(p,gun);
            near(SourceConditionalPerks.damage(captured,target,false,now),1.3,"caps at three stacks without duplicate-plug stacking");
            near(SourceConditionalPerks.damage(captured,player(h),false,now),1.15,"PvP uses five percent per stack");
            SharedPerkEffects.reloaded(p,gun);near(SourceConditionalPerks.damage(shot(p,gun),target,false,now),1,"completed reload clears live stacks");
            near(SourceConditionalPerks.damage(captured,target,false,now),1.3,"already-fired shot retains its original perk snapshot");h.succeed();
        }
    }
    @GameTest(template="empty") public static void focusedFuryLatestThresholdExpiryAndSecondaryExclusion(GameTestHelper h) {
        try(var perk=new Definition(2896038713L)) {
            var p=player(h);var gun=equip(p,perk.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();
            int required=(int)Math.ceil(GunDataAccess.magazineSize(gun)*.35);
            for(int i=0;i<required-1;i++)SourceConditionalPerks.hit(p,shot(p,gun),true);
            near(SourceConditionalPerks.damage(shot(p,gun),target,false,now),1,"less than thirty-five percent cannot trigger");
            SourceConditionalPerks.hit(p,shot(p,gun),true);var captured=shot(p,gun);
            near(SourceConditionalPerks.damage(captured,target,false,now),1.25,"latest normal perk grants twenty-five percent");
            near(SourceConditionalPerks.damage(captured,target,false,now+220),1,"normal duration expires at eleven seconds");
            near(SourceConditionalPerks.damage(ExoticWeaponEffects.asSecondary(captured),target,false,now),1,"perk-only explosions do not receive impact buff");
            var state=SharedPerkEffects.state(gun);state.putInt("batch_fury_precision",1);SourceConditionalPerks.tick(p,gun,state,now,false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            check(!state.contains("batch_fury_precision"),"stowing clears progress");near(SourceConditionalPerks.damage(shot(p,gun),target,false,now),1.25,"stowing retains activated duration");h.succeed();
        }
    }
    @GameTest(template="empty") public static void threshUsesExistingSuperChargeOnceAndCaps(GameTestHelper h) {
        try(var perk=new Definition(1172413778L)) {
            var p=player(h);var gun=equip(p,perk.id(),perk.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SNIPER_RIFLE);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),0);
            SourceConditionalPerks.kill(p,shot(p,gun));check(p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==144,"enhanced sniper returns two percent of actual 7200 charge once");
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),7199);SourceConditionalPerks.kill(p,shot(p,gun));check(p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==7200,"super cannot exceed full charge");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sympatheticReloadTransfersOnlyStowedFiniteReserves(GameTestHelper h) {
        try(var perk=new Definition(3350417888L)) {
            var p=player(h);var gun=equip(p,perk.id());var other=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());ShotContext.ensureWeaponId(other);
            p.getInventory().setItem(1,other);other.set(ModDataComponents.GUN_AMMO.get(),0);other.set(ModDataComponents.GUN_RESERVE.get(),3);
            int cap=GunDataAccess.magazineSize(other);SourceConditionalPerks.kill(p,shot(p,gun));
            check(other.get(ModDataComponents.GUN_AMMO.get())==0,"kill alone does not reload another weapon");SharedPerkEffects.reloaded(p,gun);
            check(other.get(ModDataComponents.GUN_AMMO.get())==Math.min(3,cap)&&AmmoEconomy.count(other)==3-Math.min(3,cap),"real completed reload transfers other weapon's finite reserve");
            other.set(ModDataComponents.GUN_AMMO.get(),0);SharedPerkEffects.reloaded(p,gun);check(other.get(ModDataComponents.GUN_AMMO.get())==0,"kill opportunity consumed once");h.succeed();
        }
    }
    @GameTest(template="empty") public static void firmlyPlantedUsesNativePointsAndFusionHalving(GameTestHelper h) {
        try(var perk=new Definition(3920370755L)) {
            var p=player(h);var gun=equip(p,perk.id());p.setPose(Pose.CROUCHING);var state=SourcePerkEffects.selected(gun);
            SourceConditionalPerks.tick(p,gun,state,p.level().getGameTime(),true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            near(SourceConditionalPerks.stat(gun,state,"943549884"),35,"enhanced native handling points");near(SourceConditionalPerks.accuracy(p,gun),.6,"crouched cone multiplier");
            gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.FUSION_RIFLE);
            near(SourceConditionalPerks.stat(gun,state,"943549884"),18,"fusion handling halves and rounds up");near(SourceConditionalPerks.stat(gun,state,"155624089"),13,"fusion stability halves and rounds up");
            near(SourceConditionalPerks.accuracy(p,gun),.8,"fusion cone benefit halved");near(SourceConditionalPerks.horizontalRecoil(gun),.6,"fusion horizontal recoil benefit halved");h.succeed();
        }
    }
    @GameTest(template="empty") public static void firingLineOnlyAddsPrecisionAndEnhancedHandling(GameTestHelper h) {
        try(var perk=new Definition(395388285L)) {
            var p=player(h);var gun=equip(p,perk.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));var state=SourcePerkEffects.selected(gun);
            state.putBoolean("batch_firing_line",true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);var shot=shot(p,gun);long now=p.level().getGameTime();
            near(SourceConditionalPerks.damage(shot,target,true,now),1.2,"two-ally condition grants precise damage");near(SourceConditionalPerks.damage(shot,target,false,now),1,"body damage stays unmodified");
            near(SourceConditionalPerks.stat(gun,state,"943549884"),10,"enhanced adds native handling points");
            SourceConditionalPerks.tick(p,gun,state,now,false);check(!state.getBoolean("batch_firing_line"),"stowed weapon has no active nearby-allies condition");h.succeed();
        }
    }
    @GameTest(template="empty") public static void duelistSwordKillFeedsGuardCurvesUntilStow(GameTestHelper h) {
        try(var perk=new Definition(1646437399L)) {
            var p=player(h);var gun=equip(p,perk.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SWORD);
            SourceConditionalPerks.kill(p,shot(p,gun));var state=SharedPerkEffects.state(gun);
            for(var key:List.of("155624089","1931675084","2961396640"))near(SourceConditionalPerks.stat(gun,state,key),65,"enhanced guard stat points feed original curve "+key);
            SourceConditionalPerks.tick(p,gun,state,p.level().getGameTime(),false);
            for(var key:List.of("155624089","1931675084","2961396640"))near(SourceConditionalPerks.stat(gun,state,key),0,"stow removes all three guard stat buffs");h.succeed();
        }
    }
    @GameTest(template="empty") public static void firingLineDiscoversTwoActualNearbyTeammates(GameTestHelper h) {
        try(var perk=new Definition(1771339417L)) {
            var p=player(h);var gun=equip(p,perk.id());var board=h.getLevel().getScoreboard();
            var team=board.addPlayerTeam("perk"+UUID.randomUUID().toString().substring(0,8));team.setAllowFriendlyFire(false);
            var a=worldPlayer(h);var b=worldPlayer(h);var origin=net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,3,2)));
            p.setPos(origin);a.setPos(origin.add(1,0,0));b.setPos(origin.add(30,0,0));
            board.addPlayerToTeam(p.getScoreboardName(),team);board.addPlayerToTeam(a.getScoreboardName(),team);board.addPlayerToTeam(b.getScoreboardName(),team);
            try {
                var state=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();SourceConditionalPerks.tick(p,gun,state,now,true);
                check(!state.getBoolean("batch_firing_line"),"one nearby teammate cannot trigger");b.setPos(origin.add(0,0,2));SourceConditionalPerks.tick(p,gun,state,now,true);
                check(state.getBoolean("batch_firing_line"),"two actual nearby teammate entities trigger");a.setPos(origin.add(16,0,0));SourceConditionalPerks.tick(p,gun,state,now,true);
                check(!state.getBoolean("batch_firing_line"),"teammate beyond fifteen meters no longer counts");h.succeed();
            } finally {a.discard();b.discard();board.removePlayerTeam(team);}
        }
    }
    private static ServerPlayer worldPlayer(GameTestHelper h) {
        var id=UUID.randomUUID();var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(id,"Perk"+id.toString().substring(0,8)),net.minecraft.server.level.ClientInformation.createDefault());
        p.connection=new FakePlayer(h.getLevel(),p.getGameProfile()).connection;h.getLevel().addNewPlayer(p);return p;
    }
    private static ServerPlayer player(GameTestHelper h){return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SharedCondition"));}
    private static ItemStack equip(ServerPlayer p,String... ids){
        var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,List.of(ResourceLocation.parse(ids[0])),0,ids.length>1?List.of(ResourceLocation.parse(ids[1])):List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of()));
        ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;return gun;
    }
    private static ShotContext shot(ServerPlayer p,ItemStack gun){return ShotContext.capture(p,gun);}
    private static void check(boolean condition,String why){if(!condition)throw new AssertionError(why);}
    private static void near(double actual,double expected,String why){check(Math.abs(actual-expected)<1e-5,why+": "+actual+" != "+expected);}
    private static final class Definition implements AutoCloseable {
        final String name="source_followup_test_"+UUID.randomUUID().toString().replace("-","");final Map<String,WeaponPerk> registry;
        @SuppressWarnings("unchecked") Definition(long hash){try{var f=WeaponPerkRegistry.class.getDeclaredField("PERKS");f.setAccessible(true);registry=(Map<String,WeaponPerk>)f.get(null);registry.put(name,new WeaponPerk(name,name,WeaponPerkSlot.PERK3,"SOURCE_METADATA",Map.of(),"test",hash));}catch(ReflectiveOperationException error){throw new AssertionError(error);}}
        String id(){return "destiny2mod:"+name;}public void close(){registry.remove(name);}
    }
}
