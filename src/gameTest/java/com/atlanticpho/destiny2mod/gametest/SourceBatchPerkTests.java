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
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_perks")
@PrefixGameTestTemplate(false)
public final class SourceBatchPerkTests {
    @GameTest(template="empty") public static void sourceBatchPoolsAndFixedExotics(GameTestHelper h) {
        for(long id:new long[]{1594120904L,370712896L,3487253372L,2399110176L,4248569242L,2990047042L,3281285075L,1392919471L,4230965989L,3366545721L,1270948323L}) {
            var rarity=id==1270948323L?Rarity.UNCOMMON:id==1594120904L||id==370712896L||id==3487253372L||id==2399110176L?Rarity.EXOTIC:Rarity.LEGENDARY;
            var data=WeaponPerkRegistry.firstSlots(ResourceLocation.parse("destiny2_gunpack:weapon_"+id),rarity);
            check(data!=null&&data.archetype()!=null,"actual source pool exists "+id);
            for(var perk:TraitEffects.selected(data))check(WeaponPerkRegistry.getPerk(perk.getPath())!=null,"selected definition registered "+perk);
            if(id==1594120904L)check(TraitEffects.identity(data,"",3837077246L)&&TraitEffects.identity(data,"",3556949035L)&&TraitEffects.identity(data,"",2779035018L),"NTTE fixed intrinsic and both fixed traits");
        }
        for(var binding:new long[][]{{1345867570L,3755070117L,1853177948L},{4103414242L,1797707170L,1185480639L},
                {1363238943L,1657401727L,798520364L},{814876685L,1573888036L,200829441L},
                {3260753130L,3239299468L,3298446480L}}) {
            var gunId=ResourceLocation.parse("destiny2_gunpack:weapon_"+binding[0]);
            var data=WeaponPerkRegistry.firstSlots(gunId,Rarity.EXOTIC);
            check(data!=null&&TraitEffects.identity(data,"",binding[1])&&TraitEffects.identity(data,"",binding[2]),
                "installed exotic has both original fixed main plugs "+gunId);
            check(TraitEffects.selected(data).size()==new HashSet<>(TraitEffects.selected(data)).size(),"selected shared definitions are deduplicated");
        }
        var recluse=WeaponPerkRegistry.firstSlots(ResourceLocation.parse("destiny2_gunpack:weapon_3354242550"),Rarity.LEGENDARY);
        check(recluse!=null&&TraitEffects.identity(recluse,"",2779035018L)&&TraitEffects.identity(recluse,"",3081867624L),"classic Recluse carries shared Feeding Frenzy and Master of Arms");
        var noTurning=ResourceLocation.parse("destiny2_gunpack:weapon_720351794");
        check(WeaponPerkRegistry.firstSlots(noTurning,Rarity.LEGENDARY)!=null
            &&WeaponPerkRegistry.traitCandidates(noTurning,1).contains(ResourceLocation.parse("destiny2mod:source_3365897133"))
            &&WeaponPerkRegistry.traitCandidates(noTurning,2).contains(ResourceLocation.parse("destiny2mod:source_1866048759")),
            "actual No Turning Back pool has selectable Explosive Head and Hip-Fire Grip; availability is not effect completion");
        h.succeed();
    }
    @GameTest(template="empty") public static void sourceReconstructionReserveAndShotReset(GameTestHelper h) {
        try(var perk=new Definition(1523832109L)) {
            var p=player(h);var source=equip(p,perk.id());var gun=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),source.get(ModDataComponents.WEAPON_PERK_DATA.get()));ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);
            gun.set(ModDataComponents.GUN_RESERVE.get(),3);gun.set(ModDataComponents.GUN_AMMO.get(),0);
            long now=p.level().getGameTime();var state=SharedPerkEffects.state(gun);
            SourcePerkEffects.tick(p,gun,state,now,true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            SourcePerkEffects.tick(p,gun,state,now+119,true);check(gun.get(ModDataComponents.GUN_AMMO.get())==0,"no early reconstruction");
            int transferred=Math.min(3,(int)Math.ceil(GunDataAccess.magazineSize(gun)*.25));
            SourcePerkEffects.tick(p,gun,state,now+120,true);check(gun.get(ModDataComponents.GUN_AMMO.get())==transferred&&AmmoEconomy.count(gun)==3-transferred,"reconstruction conserves finite reserves");
            gun.set(ModDataComponents.PERK_ACTIVE.get(),state);SourcePerkEffects.fired(p,gun);
            check(SharedPerkEffects.state(gun).getLong("batch_reconstruction_next")==now+120,"accepted shot restarts inactivity delay");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceAutoLoadingStowAndNoReloadTrait(GameTestHelper h) {
        try(var perk=new Definition(3528046508L)) {
            var p=player(h);var gun=equip(p,perk.id());gun.set(ModDataComponents.GUN_AMMO.get(),0);
            long now=p.level().getGameTime();var state=SharedPerkEffects.state(gun);
            SourcePerkEffects.tick(p,gun,state,now,false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            SourcePerkEffects.tick(p,gun,state,now+65,false);check(gun.get(ModDataComponents.GUN_AMMO.get())==0,"enhanced holster waits 3.3 seconds");
            SourcePerkEffects.tick(p,gun,state,now+66,false);check(gun.get(ModDataComponents.GUN_AMMO.get())==GunDataAccess.magazineSize(gun),"actual reserve transfer on stow");
            check(p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==0,"holster does not start a reload action");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceFeedingFrenzyStatsDurationAndDuplicate(GameTestHelper h) {
        try(var perk=new Definition(2779035018L)) {
            var p=player(h);var gun=equip(p,perk.id(),perk.id());
            for(int i=0;i<5;i++)SourcePerkEffects.kill(p,shot(p,gun));
            var state=SharedPerkEffects.state(gun);long now=p.level().getGameTime();
            near(SourcePerkEffects.stat(gun,state,now,"4188031367"),100,"five stacks stat points once");
            near(SourcePerkEffects.reloadScalar(gun,state,now),.8,"five stacks native animation scalar");
            near(SourcePerkEffects.reloadScalar(gun,state,now+70),1,"3.5 second exact expiry");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceSurplusCountsActualCharges(GameTestHelper h) {
        try(var perk=new Definition(3436462433L)) {
            var p=player(h);var gun=equip(p,perk.id());var state=SharedPerkEffects.state(gun);long now=p.level().getGameTime();
            SourcePerkEffects.tick(p,gun,state,now,true);near(SourcePerkEffects.stat(gun,state,now,"943549884"),60,"three charged abilities");
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),10);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),10);
            gun.set(ModDataComponents.PERK_ACTIVE.get(),state);SourcePerkEffects.tick(p,gun,state,now,true);
            near(SourcePerkEffects.stat(gun,state,now,"943549884"),5,"one charged ability");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceFrenzyCombatGapsAndStowedState(GameTestHelper h) {
        try(var perk=new Definition(4104185692L)) {
            var p=player(h);var gun=equip(p,perk.id());var state=SharedPerkEffects.state(gun);long now=p.level().getGameTime();
            p.getPersistentData().putLong("d2_perk_combat_last",now);SourcePerkEffects.tick(p,gun,state,now,false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            p.getPersistentData().putLong("d2_perk_combat_last",now+240);SourcePerkEffects.tick(p,gun,state,now+240,false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            near(SourcePerkEffects.damage(gun,now+240),1.15,"activates while stowed after twelve seconds");
            near(SourcePerkEffects.stat(gun,state,now+240,"4188031367"),100,"frenzy reload points");
            SourcePerkEffects.tick(p,gun,state,now+400,false);check(!state.contains("batch_combat_since"),"combat gap resets warmup");
            near(SourcePerkEffects.damage(gun,now+400),1,"7.2 seconds effect expires");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceRecombinationElementalOwnershipAndMissConsumes(GameTestHelper h) {
        try(var perk=new Definition(469285294L)) {
            var p=player(h);var gun=equip(p,perk.id());var elemental=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
            elemental.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.ARC);ShotContext.ensureWeaponId(elemental);
            for(int i=0;i<12;i++)SourcePerkEffects.kill(p,ShotContext.capture(p,elemental));
            check(SharedPerkEffects.state(gun).getInt("batch_recombination")==10,"elemental kills charge stowed owned gun and cap at ten");
            SourcePerkEffects.fired(p,gun);var shot=ShotContext.capture(p,gun);
            check(SharedPerkEffects.state(shot.weaponSnapshot()).getInt("batch_recombination_shot")==10,"shot retains consumed buff");
            check(SharedPerkEffects.state(gun).getInt("batch_recombination")==0,"accepted shot consumes charge even on a miss");
            SourcePerkEffects.fired(p,gun);check(SharedPerkEffects.state(gun).getInt("batch_recombination_shot")==0,"second shot cannot reuse charge");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceBrayEnergyPreservesFractionAndSwordMelee(GameTestHelper h) {
        try(var perk=new Definition(766321425L)) {
            var p=player(h);var gun=equip(p,perk.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SCOUT_RIFLE);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),900);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),600);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),600);
            for(int i=0;i<20;i++)SourcePerkEffects.hit(p,shot(p,gun));
            check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==861,"20 scout hits recover original seven percent times Pulse's .625 chunk scalar, with fractional carry");
            gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SWORD);int melee=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
            SourcePerkEffects.hit(p,shot(p,gun));check(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==melee,"sword origin does not restore replaced melee slot");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceDivinityThresholdAndCagePrecision(GameTestHelper h) {
        try(var judgment=new Definition(1797707170L)) {
            var p=player(h);var gun=equip(p,judgment.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            var shot=new ShotContext(p.getUUID(),ShotContext.weaponId(gun),gun.copy(),1.8f,0);
            for(int i=0;i<9;i++)ExoticWeaponEffects.hit(p,shot,target,false);
            check(!ExoticWeaponEffects.caged(target),"cage requires all ten PvE accepted hits");
            ExoticWeaponEffects.hit(p,shot,target,false);check(ExoticWeaponEffects.caged(target),"tenth accepted hit creates cage");
            check(ExoticWeaponEffects.precision(shot,target,false),"caged body hit counts as precision for compatible source");
            check(!ExoticWeaponEffects.precision(new ShotContext(p.getUUID(),shot.weaponId(),gun.copy(),1,0),target,false),"nonprecision payload does not become precision");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceLightningChargesNextShotAndMissConsumes(GameTestHelper h) {
        try(var rod=new Definition(200829441L)) {
            var p=player(h);var gun=equip(p,rod.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            ExoticWeaponEffects.kill(p,shot(p,gun),target,false);check(!SharedPerkEffects.state(gun).getBoolean("batch_lightning_ready"),"body kill cannot charge Lightning Rod");
            ExoticWeaponEffects.kill(p,shot(p,gun),target,true);check(SharedPerkEffects.state(gun).getBoolean("batch_lightning_ready"),"precision kill charges carried original");
            ExoticWeaponEffects.fired(p,gun);var snapshot=shot(p,gun);
            check(SharedPerkEffects.state(snapshot.weaponSnapshot()).getBoolean("batch_lightning_shot"),"all arrows retain this charged shot");
            ExoticWeaponEffects.fired(p,gun);check(!SharedPerkEffects.state(gun).getBoolean("batch_lightning_shot"),"charge consumed by accepted shot even on miss");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceMasterOfArmsAnyGunKillAndTwoTierExpiry(GameTestHelper h) {
        try(var arms=new Definition(3081867624L)) {
            var p=player(h);var gun=equip(p,arms.id());var other=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());ShotContext.ensureWeaponId(other);
            var dead=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();
            ExoticWeaponEffects.kill(p,shot(p,other),dead,false);near(ExoticWeaponEffects.damage(gun,now),1.15,"other weapon kill grants stowed perk tier one");
            ExoticWeaponEffects.kill(p,shot(p,other),dead,false);near(ExoticWeaponEffects.damage(gun,now),1.25,"kill during active buff grants tier two");
            near(ExoticWeaponEffects.damage(gun,now+80),1.15,"tier two expires after four seconds and reverts");
            near(ExoticWeaponEffects.damage(gun,now+220),1,"tier one subsequently expires");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceLamentIndependentInstancesAndHealing(GameTestHelper h) {
        try(var wail=new Definition(2179914730L);var heal=new Definition(290014589L)) {
            var p=player(h);var gun=equip(p,wail.id(),heal.id());p.setHealth(p.getMaxHealth()/2);
            ExoticSwordEffects.started(gun,true,false,false,true);var hit=shot(p,gun);float before=p.getHealth();
            for(int instance=0;instance<3;instance++) {
                ExoticSwordEffects.hit(p,hit);check(SharedPerkEffects.state(gun).getInt("batch_lament_stacks")==2+instance,"one stack per accepted independent instance");
                near(p.getHealth()-before,p.getMaxHealth()*7f/200*(instance+1),"one reference seven-HP heal per accepted instance in MC health units");
            }
            ExoticSwordEffects.started(gun,true,true,true,true);near(ExoticSwordEffects.damage(gun),1.54,"four stack heavy uses native tier two scalar");
            check(SharedPerkEffects.state(gun).getInt("batch_lament_stacks")==0,"heavy consumes live stacks");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceTimeSlipThresholdAndStowClearsOriginal(GameTestHelper h) {
        try(var rewind=new Definition(3837077246L);var slip=new Definition(3556949035L)) {
            var p=player(h);var gun=equip(p,rewind.id(),slip.id());gun.set(ModDataComponents.GUN_AMMO.get(),0);
            var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            for(int i=0;i<9;i++)NoTimeToExplainEffects.hit(p,shot(p,gun),target,true);
            check(NoTimeToExplainEffects.stacks(gun)==9&&!NoTimeToExplainEffects.active(p),"nine precision hits cannot open Time Slip");
            NoTimeToExplainEffects.hit(p,shot(p,gun),target,true);check(NoTimeToExplainEffects.active(p),"tenth hit opens portal");
            check(gun.get(ModDataComponents.GUN_AMMO.get())==10,"Rewind Again refunds actual original instance magazine");
            p.getInventory().selected=1;NoTimeToExplainEffects.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            check(!NoTimeToExplainEffects.active(p)&&NoTimeToExplainEffects.stacks(gun)==0,"stow removes portal and original gun stacks");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceTicuuHipMarkAndAimDetonation(GameTestHelper h) {
        try(var flame=new Definition(3239299468L);var causal=new Definition(3298446480L)) {
            var p=player(h);var gun=equip(p,flame.id(),causal.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            var state=SharedPerkEffects.state(gun);state.putBoolean("aim",false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            ExoticWeaponEffects.hit(p,shot(p,gun),target,false);check(ExoticWeaponEffects.marked(target),"hip hit applies Sacred Flame");
            state.putBoolean("aim",true);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            ExoticWeaponEffects.hit(p,shot(p,gun),target,false);check(!ExoticWeaponEffects.marked(target),"ADS hit consumes and detonates existing mark");
            ExoticWeaponEffects.clear(p);h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceEffigyRelicEnergyGuardAndStowLifecycle(GameTestHelper h) {
        var p=player(h);var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());ShotContext.ensureWeaponId(gun);
        var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.spawn(p,shot(p,gun),target);
        check(!target.getPersistentData().getBoolean("effigy_sphere_spawned"),"unrelated gun cannot create a relic");
        var effigy=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_1363238943").value());
        ((com.atlanticpho.destiny2mod.item.GunItem)effigy.getItem()).initializeStoredComponents(effigy);
        ShotContext.ensureWeaponId(effigy);
        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.spawn(p,ShotContext.capture(p,effigy),target);
        check(!target.getPersistentData().getBoolean("effigy_sphere_spawned"),"live victims never create relics");
        target.setHealth(0);
        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.spawn(p,shot(p,gun),target);
        check(!target.getPersistentData().getBoolean("effigy_sphere_spawned"),"unrelated final blow rejected");
        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.spawn(p,ShotContext.capture(p,effigy),target);
        var dropped=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,target.getBoundingBox().inflate(2),
            e->e.getItem().getItem() instanceof SourceEffigyOrbItem).stream().findFirst().orElseThrow();
        var orb=dropped.getItem().copy();dropped.discard();p.getInventory().setItem(0,orb);
        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.input(p,2);
        check(com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.guarding(p),"held relic C guard is accepted");
        check(orb.get(ModDataComponents.GUN_AMMO.get())==30,"pickup begins with thirty energy");
        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.input(p,3);
        check(!com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.guarding(p),"releasing C ends relic guard");
        p.getInventory().selected=1;com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        check(orb.isEmpty(),"relic cannot be banked by switching weapons");h.succeed();
    }
    @GameTest(template="empty") public static void sourceOneForAllDistinctTargetsAndNoRefresh(GameTestHelper h) {
        try(var all=new Definition(859780267L)) {
            var p=player(h);var gun=equip(p,all.id());var a=h.spawn(EntityType.COW,new BlockPos(1,2,1));
            var b=h.spawn(EntityType.COW,new BlockPos(2,2,1));var c=h.spawn(EntityType.COW,new BlockPos(3,2,1));long now=p.level().getGameTime();
            SourcePerkEffects.hit(p,shot(p,gun),a);SourcePerkEffects.hit(p,shot(p,gun),a);SourcePerkEffects.hit(p,shot(p,gun),b);
            near(SourcePerkEffects.damage(gun,now),1,"repeated targets cannot trigger a three-enemy perk");
            SourcePerkEffects.hit(p,shot(p,gun),c);near(SourcePerkEffects.damage(gun,now),1.35,"third distinct target triggers enhanced native value");
            long until=SharedPerkEffects.state(gun).getLong("batch_one_for_all_until");check(until==now+220,"enhanced lasts eleven seconds");
            for(int i=0;i<3;i++)SourcePerkEffects.hit(p,shot(p,gun),a);
            check(SharedPerkEffects.state(gun).getLong("batch_one_for_all_until")==until,"active duration cannot refresh");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceExplosiveHeadSharesSinglePayloadSplit(GameTestHelper h) {
        try(var head=new Definition(3365897133L)) {
            var p=player(h);var gun=equip(p,head.id(),head.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.BOW);
            var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));var shot=shot(p,gun);
            check(PerkBallistics.payload(gun),"No Turning Back fixed source plug activates shared arrow payload");
            float body=10,full=shot.impactDamage(target,body,false);
            near(PerkBallistics.direct(shot,target,body,false),full*.5,"duplicated source plug still splits direct body damage only once");
            near(PerkBallistics.direct(shot,target,body,true),shot.impactDamage(target,body,true)-full*.5,"existing precision share is preserved without inventing compensation");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceSelectionChangeDropsStoredCharges(GameTestHelper h) {
        try(var recombination=new Definition(469285294L);var lightning=new Definition(200829441L)) {
            var p=player(h);var gun=equip(p,recombination.id());var state=SourcePerkEffects.selected(gun);
            state.putInt("batch_recombination",10);state.putBoolean("batch_lightning_ready",true);
            gun.set(ModDataComponents.PERK_ACTIVE.get(),state);var before=shot(p,gun);
            var replacement=new WeaponPerkData(null,null,null,List.of(ResourceLocation.parse(lightning.id())),0,List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of());
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),replacement);state=SourcePerkEffects.selected(gun);
            check(!state.contains("batch_recombination")&&!state.contains("batch_lightning_ready"),"selected plug change clears accumulated native charges");
            gun.set(ModDataComponents.PERK_ACTIVE.get(),state);SourcePerkEffects.kill(p,before);
            check(!SharedPerkEffects.state(gun).contains("batch_recombination"),"delayed previous-selection kill cannot restore old selected charge");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceLogoutRemovesCageAndMarkOwnership(GameTestHelper h) {
        try(var judgment=new Definition(1797707170L);var flame=new Definition(3239299468L)) {
            var p=player(h);var gun=equip(p,judgment.id(),flame.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            for(int i=0;i<10;i++)ExoticWeaponEffects.hit(p,shot(p,gun),target,false);
            check(ExoticWeaponEffects.caged(target)&&ExoticWeaponEffects.marked(target),"owned target effects exist before logout");
            p.getPersistentData().putLong("d2_perk_combat_last",p.level().getGameTime());
            WeaponPerkEvents.onLogout(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));
            check(!ExoticWeaponEffects.caged(target)&&!ExoticWeaponEffects.marked(target),"logout clears owned cage and Sacred Flame");
            check(!gun.has(ModDataComponents.PERK_ACTIVE.get())&&!p.getPersistentData().contains("d2_perk_combat_last"),"logout clears carried buffs and combat warmup");h.succeed();
        }
    }
    private static ServerPlayer player(GameTestHelper h) {return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SourceBatchPerk"));}
    private static ItemStack equip(ServerPlayer p,String... ids) {
        var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        var t1=List.of(ResourceLocation.parse(ids[0]));var t2=ids.length>1?List.of(ResourceLocation.parse(ids[1])):List.<ResourceLocation>of();
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,t1,0,t2,0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of()));
        ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;return gun;
    }
    private static ShotContext shot(ServerPlayer p,ItemStack gun) {return ShotContext.capture(p,gun);}
    private static void check(boolean condition,String message) {if(!condition)throw new AssertionError(message);}
    private static void near(double a,double b,String why) {check(Math.abs(a-b)<1e-5,why+": "+a+" != "+b);}
    private static final class Definition implements AutoCloseable {
        final String name="source_batch_test_"+UUID.randomUUID().toString().replace("-","");final Map<String,WeaponPerk> registry;
        @SuppressWarnings("unchecked") Definition(long hash) {
            try {var field=WeaponPerkRegistry.class.getDeclaredField("PERKS");field.setAccessible(true);registry=(Map<String,WeaponPerk>)field.get(null);
                registry.put(name,new WeaponPerk(name,name,WeaponPerkSlot.PERK3,"SOURCE_METADATA",Map.of(),"test",hash));
            }catch(ReflectiveOperationException error){throw new AssertionError(error);}
        }
        String id(){return "destiny2mod:"+name;}public void close(){registry.remove(name);}
    }
}
