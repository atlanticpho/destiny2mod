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

@GameTestHolder("destiny2mod_perks") @PrefixGameTestTemplate(false)
public final class SourceExpandedPerkTests {
    @GameTest(template="empty") public static void openingShotRefreshesActualDischargeAndImmutableSnapshot(GameTestHelper h){
        try(var perk=new Definition(47981717L)){
            var p=player(h);var gun=equip(p,false,perk.id());SharedPerkEffects.fired(p,gun);var first=shot(p,gun);
            near(SharedPerkEffects.stat(gun,"1240592695"),25,"first discharge captures original range investment");
            near(SharedPerkEffects.stat(gun,"1345609583"),20,"first discharge grants original aim assistance once");
            SharedPerkEffects.fired(p,gun);near(SharedPerkEffects.stat(gun,"1240592695"),0,"second immediate discharge cannot retain first-shot cached points");
            near(SourceExpandedPerks.accuracy(first.weaponSnapshot(),false),.95,"in-flight first shot retains original accuracy cone");
            near(SourceExpandedPerks.accuracy(gun,false),1,"second discharge has no opening-shot cone modifier");h.succeed();
        }
    }
    @GameTest(template="empty") public static void specialOpeningShotHalvesKnownBenefitsAndDeduplicatesPlug(GameTestHelper h){
        try(var perk=new Definition(1370847713L)){
            var p=player(h);var gun=equip(p,true,perk.id(),perk.id());SharedPerkEffects.fired(p,gun);
            near(SharedPerkEffects.stat(gun,"1240592695"),15,"enhanced special range points halve once");near(SharedPerkEffects.stat(gun,"1345609583"),13,"enhanced special AA halves and rounds up");
            near(SourceExpandedPerks.accuracy(gun,false),.975,"special original accuracy improvement halves");near(SharedPerkEffects.coneGrowth(p,gun),.95,"special original growth improvement halves");h.succeed();
        }
    }
    @GameTest(template="empty") public static void boxBreathingAndNoDistractionsUseIndependentPostShotTimers(GameTestHelper h){
        try(var box=new Definition(2551157718L);var nd=new Definition(2866798147L)){
            var p=player(h);var gun=equip(p,false,box.id(),nd.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SCOUT_RIFLE);aim(p,true);long now=p.level().getGameTime();
            var state=SourcePerkEffects.selected(gun);state.putLong("batch_x_ads_since",now-30);state.putLong("batch_x_box_since",now-30);tick(p,gun,state,now,true);
            near(SharedPerkEffects.flinch(p,gun),.65,"No Distractions reaches source flinch resistance");SharedPerkEffects.fired(p,gun);var first=shot(p,gun);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            near(SourceExpandedPerks.damage(first,target,true,now),1.35,"scout precision uses thirty-five percent box damage");
            SharedPerkEffects.fired(p,gun);near(SourceExpandedPerks.damage(shot(p,gun),target,true,now),1,"next discharge cannot reuse box charge");
            near(SharedPerkEffects.flinch(p,gun),.65,"firing does not remove already acquired No Distractions");state=SharedPerkEffects.state(gun);tick(p,gun,state,now+1,true);
            near(SharedPerkEffects.aimAssistFalloff(gun),1,"box must wait fresh one-and-half seconds despite active No Distractions");aim(p,false);tick(p,gun,SharedPerkEffects.state(gun),now+2,true);
            near(SharedPerkEffects.flinch(p,gun),1,"unscoping clears No Distractions");h.succeed();
        }
    }
    @GameTest(template="empty") public static void slideReloadUsesFiniteReserveAndCapturesOneShot(GameTestHelper h){
        try(var perk=new Definition(3161816588L)){
            var p=player(h);var gun=equip(p,true,perk.id());gun.set(ModDataComponents.GUN_AMMO.get(),0);gun.set(ModDataComponents.GUN_RESERVE.get(),1);p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active=true;
            long now=p.level().getGameTime();tick(p,gun,SourcePerkEffects.selected(gun),now,true);check(gun.get(ModDataComponents.GUN_AMMO.get())==1&&AmmoEconomy.count(gun)==0,"slide transfers only available finite ammo");
            SharedPerkEffects.fired(p,gun);near(SharedPerkEffects.stat(gun,"1240592695"),20,"first swing has source slide range");SharedPerkEffects.fired(p,gun);near(SharedPerkEffects.stat(gun,"1240592695"),0,"second accepted volley cannot reuse slide buff");
            try(var normal=new Definition(2039302152L);var enhanced=new Definition(2396422520L)){
                for(var variant:List.of(normal,enhanced)){
                    var slideways=equip(p,true,variant.id());slideways.set(ModDataComponents.GUN_AMMO.get(),0);slideways.set(ModDataComponents.GUN_RESERVE.get(),1);
                    tick(p,slideways,SourcePerkEffects.selected(slideways),now,true);var state=SharedPerkEffects.state(slideways);
                    near(SourceExpandedPerks.stat(slideways,state,now,"943549884"),variant==normal?30:33,"published ordinary/enhanced Slideways handling is consumed");
                    near(SourceExpandedPerks.stat(slideways,state,now,"155624089"),0,"question-mark stability endpoint is never invented");
                    check(slideways.get(ModDataComponents.GUN_AMMO.get())==1&&AmmoEconomy.count(slideways)==0,"both Slideways variants transfer finite reserve once");
                    tick(p,slideways,state,now+1,false);near(SourceExpandedPerks.stat(slideways,SharedPerkEffects.state(slideways),now+1,"943549884"),0,"stow removes both variants' handling");
                }
            }
            p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active=false;h.succeed();
        }
    }
    @GameTest(template="empty") public static void enviousArsenalRequiresTwoOtherInstancesAndFiniteReadyReload(GameTestHelper h){
        try(var perk=new Definition(3987942396L)){
            var p=player(h);var arsenal=equip(p,true,perk.id());arsenal.set(ModDataComponents.GUN_AMMO.get(),0);arsenal.set(ModDataComponents.GUN_RESERVE.get(),1);
            var a=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());var b=a.copy();ShotContext.ensureWeaponId(a);ShotContext.ensureWeaponId(b);p.getInventory().setItem(1,a);p.getInventory().setItem(2,b);
            var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();SourceExpandedPerks.hit(p,shot(p,a),target,false);
            tick(p,arsenal,SharedPerkEffects.state(arsenal),now,true);check(arsenal.get(ModDataComponents.GUN_AMMO.get())==0,"one other weapon cannot reload arsenal");
            tick(p,arsenal,SharedPerkEffects.state(arsenal),now,false);SourceExpandedPerks.hit(p,shot(p,b),target,false);tick(p,arsenal,SharedPerkEffects.state(arsenal),now,true);
            check(arsenal.get(ModDataComponents.GUN_AMMO.get())==1&&AmmoEconomy.count(arsenal)==0,"second different source weapon and actual ready edge consume finite reserve once");h.succeed();
        }
    }
    @GameTest(template="empty") public static void swashbucklerAndKillingWindExpireOnStowWithoutMutatingShot(GameTestHelper h){
        try(var swash=new Definition(4082225868L);var wind=new Definition(2450788523L)){
            var p=player(h);var gun=equip(p,false,swash.id(),wind.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();
            SourceExpandedPerks.meleeHit(p,WeaponElement.ARC,true);SourceExpandedPerks.kill(p,shot(p,gun),target,false);var before=shot(p,gun);
            near(SourceExpandedPerks.damage(before,target,false,now),1.333,"melee kill fills all five swash stacks");near(SourceExpandedPerks.range(gun),1.05,"killing wind has separate distance scalar");
            tick(p,gun,SharedPerkEffects.state(gun),now,false);near(SourceExpandedPerks.damage(shot(p,gun),target,false,now),1,"stow clears swash damage");near(SourceExpandedPerks.range(gun),1,"stow clears killing wind distance");
            near(SourceExpandedPerks.damage(before,target,false,now),1.333,"captured outgoing shot is unchanged by stow");h.succeed();
        }
    }
    @GameTest(template="empty") public static void discordRefundIsOncePerAcceptedVolleyIncludingMultipleKills(GameTestHelper h){
        try(var perk=new Definition(3978468247L)){
            var p=player(h);var gun=equip(p,true,perk.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();var state=SourcePerkEffects.selected(gun);state.putLong("batch_x_discord_until",now+140);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
            gun.set(ModDataComponents.GUN_AMMO.get(),0);gun.set(ModDataComponents.GUN_RESERVE.get(),0);SharedPerkEffects.fired(p,gun);var shot=shot(p,gun);
            SourceExpandedPerks.kill(p,shot,target,false);check(gun.get(ModDataComponents.GUN_AMMO.get())==1,"first kill creates one special round");gun.set(ModDataComponents.GUN_AMMO.get(),0);SourceExpandedPerks.kill(p,shot,target,false);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==0,"second kill of same volley cannot refund again");near(SharedPerkEffects.time(gun,"aim"),.75,"Discord uses ADS animation time scalar");h.succeed();
        }
    }
    @GameTest(template="empty") public static void elementalHoningCollectsUniqueElementsWhileStowedAndCapsLifetime(GameTestHelper h){
        try(var perk=new Definition(1089671869L)){
            var p=player(h);var gun=equip(p,false,perk.id());gun.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.KINETIC);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();
            for(var element:WeaponElement.values())SourceExpandedPerks.elementalDamage(p,element);
            near(SourceExpandedPerks.damage(shot(p,gun),target,false,now),1.4,"five distinct elements reach kinetic forty percent");long expires=SharedPerkEffects.state(gun).getLong("batch_x_honing_until");
            SourceExpandedPerks.elementalDamage(p,WeaponElement.ARC);check(SharedPerkEffects.state(gun).getLong("batch_x_honing_until")==expires,"max-stack timer cannot be extended with duplicate element");
            near(SourceExpandedPerks.damage(shot(p,gun),target,false,now+400),1,"source twenty-second expiry exact");gun.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.ARC);
            var s=SharedPerkEffects.state(gun);s.putInt("batch_x_honing_elements",(1<<WeaponElement.ARC.ordinal()));gun.set(ModDataComponents.PERK_ACTIVE.get(),s);
            near(SourceExpandedPerks.damage(shot(p,gun),player(h),false,now),1.0125,"elemental PvP first stack differs from PvE");h.succeed();
        }
    }
    @GameTest(template="empty") public static void wellRoundedAndOsmosisConsumeActualGrenadeHookAndResetOnStow(GameTestHelper h){
        try(var rounded=new Definition(744594675L);var osmosis=new Definition(1774574192L)){
            var p=player(h);var gun=equip(p,true,rounded.id(),osmosis.id());gun.set(ModDataComponents.GUN_AMMO.get(),0);gun.set(ModDataComponents.GUN_RESERVE.get(),1);long now=p.level().getGameTime();
            SharedPerkEffects.grenadeUsed(p);var s=SharedPerkEffects.state(gun);near(SourceExpandedPerks.stat(gun,s,now,"943549884"),10,"successful grenade usage grants one source stack");check(gun.get(ModDataComponents.GUN_AMMO.get())==1&&AmmoEconomy.count(gun)==0,"osmosis refill transfers finite source reserve");
            near(SourceExpandedPerks.element(gun,WeaponElement.KINETIC).ordinal(),WeaponElement.ARC.ordinal(),"actual grenade affinity becomes the temporary weapon element");
            SourceExpandedPerks.skillHit(p,WeaponElement.ARC,"melee",false);s=SharedPerkEffects.state(gun);near(SourceExpandedPerks.stat(gun,s,now,"943549884"),20,"elemental melee reaches two source stacks");
            tick(p,gun,s,now,false);check(SourceExpandedPerks.element(gun,WeaponElement.KINETIC)==WeaponElement.KINETIC,"stow restores intrinsic element rather than overwriting component");h.succeed();
        }
    }
    @GameTest(template="empty") public static void goldenTricornNeedsMatchingAbilityKillAndAdrenalineWorksStowed(GameTestHelper h){
        try(var tri=new Definition(2610012052L);var adrenaline=new Definition(11612903L)){
            var p=player(h);var gun=equip(p,false,tri.id(),adrenaline.id());gun.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.ARC);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();
            SourceExpandedPerks.skillHit(p,WeaponElement.ARC,"grenade",true);near(SourceExpandedPerks.damage(shot(p,gun),target,false,now),1.333,"grenade kills max adrenaline even before tricorn seed");
            SourceExpandedPerks.kill(p,shot(p,gun),target,false);near(SourceExpandedPerks.damage(shot(p,gun),target,false,now),1.333*1.15,"weapon kill seeds tricorn one");
            SourceExpandedPerks.skillHit(p,WeaponElement.SOLAR,"melee",true);near(SourceExpandedPerks.damage(shot(p,gun),target,false,now),1.333*1.15,"wrong-element ability cannot promote tricorn");
            SourceExpandedPerks.skillHit(p,WeaponElement.ARC,"melee",true);near(SourceExpandedPerks.damage(shot(p,gun),target,false,now),1.333*1.5,"matching ability kill grants tricorn two");h.succeed();
        }
    }
    @GameTest(template="empty") public static void relentlessRequiresPoweredOriginalSwingAndDoesNotSpendReserves(GameTestHelper h){
        try(var perk=new Definition(1749209109L)){
            var p=player(h);var gun=equip(p,true,perk.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SWORD);gun.set(ModDataComponents.GUN_AMMO.get(),0);gun.set(ModDataComponents.GUN_RESERVE.get(),0);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
            for(int i=0;i<3;i++)SourceExpandedPerks.hit(p,shot(p,gun),target,false);check(gun.get(ModDataComponents.GUN_AMMO.get())==0,"free swings cannot generate relentless ammo");
            var s=SourcePerkEffects.selected(gun);s.putBoolean("batch_x_powered_sword",true);gun.set(ModDataComponents.PERK_ACTIVE.get(),s);for(int i=0;i<3;i++)SourceExpandedPerks.hit(p,shot(p,gun),target,false);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==1&&AmmoEconomy.count(gun)==0,"third powered hit generates one round without reserve transfer");h.succeed();
        }
    }
    @GameTest(template="empty") public static void highImpactReservesUseCapturedMagazineTargetModeAndExcludeSecondary(GameTestHelper h){
        try(var perk=new Definition(2213355989L)){
            var p=player(h);var gun=equip(p,false,perk.id());gun.set(ModDataComponents.GUN_AMMO.get(),0);var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));long now=p.level().getGameTime();var shot=shot(p,gun);
            near(SourceExpandedPerks.damage(shot,target,false,now),1.256,"empty primary PvE endpoint uses source25.6percent");near(SourceExpandedPerks.damage(shot,player(h),false,now),1.06,"PvP endpoint remains independent six percent");
            gun.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(gun));near(SourceExpandedPerks.damage(shot,target,false,now),1.256,"live reload cannot change projectile magazine snapshot");
            near(SourceExpandedPerks.damage(ExoticWeaponEffects.asSecondary(shot),target,false,now),1,"secondary perk explosion cannot gain impact reserves");h.succeed();
        }
    }
    @GameTest(template="empty") public static void leadFromGoldUsesActualHeavyPickupAndAllCarriedSpecialWeapons(GameTestHelper h){
        try(var perk=new Definition(1556840489L)){
            var p=player(h);var gun=equip(p,true,perk.id());gun.set(ModDataComponents.GUN_RESERVE.get(),0);SourceExpandedPerks.ammoPickup(p,AmmoType.SPECIAL);check(AmmoEconomy.count(gun)==0,"ordinary special ammo does not trigger gold");
            SourceExpandedPerks.ammoPickup(p,AmmoType.HEAVY);check(AmmoEconomy.count(gun)==(int)Math.ceil(AmmoEconomy.cap(gun)*.25),"heavy pickup grants exactly quarter original special reserve");
            var other=gun.copy();ShotContext.ensureWeaponId(other);p.getInventory().setItem(1,other);gun.set(ModDataComponents.GUN_RESERVE.get(),0);other.set(ModDataComponents.GUN_RESERVE.get(),0);SourceExpandedPerks.ammoPickup(p,AmmoType.HEAVY);
            int expected=(int)Math.ceil(AmmoEconomy.cap(gun)*.25/2);check(AmmoEconomy.count(gun)==expected&&AmmoEconomy.count(other)==expected,"two carried special guns halve both independent reserve grants");h.succeed();
        }
    }
    @GameTest(template="empty") public static void cascadePointAndDualLoaderFeedSharedConsumers(GameTestHelper h){
        try(var cascade=new Definition(3751912585L);var dual=new Definition(25606670L)){
            var p=player(h);var gun=equip(p,false,cascade.id(),dual.id());long now=p.level().getGameTime();var s=SourcePerkEffects.selected(gun);s.putLong("batch_x_cascade_ready_until",now+100);tick(p,gun,s,now,true);
            near(SharedPerkEffects.fireInterval(gun),.6,"auto rifle original firing delay decreases40percent");gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SMG);near(SharedPerkEffects.fireInterval(gun),.7,"SMG has separate original30percent delay reduction");
            check(SharedPerkEffects.reloadRounds(gun,1)==2&&SharedPerkEffects.reloadRounds(gun,0)==0,"dual loader adds exactly one to actual single-round insertion");tick(p,gun,SharedPerkEffects.state(gun),now+50,true);near(SharedPerkEffects.fireInterval(gun),1,"cascade exact source2.5second expiry");h.succeed();
        }
    }
    @GameTest(template="empty") public static void plugSelectionChangeClearsExpandedCountersAndDamage(GameTestHelper h){
        try(var swash=new Definition(4082225868L);var opening=new Definition(47981717L)){
            var p=player(h);var gun=equip(p,false,swash.id());SourceExpandedPerks.meleeHit(p,WeaponElement.ARC,true);var replacement=data(opening.id());gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),replacement);SharedPerkEffects.fired(p,gun);
            check(!SharedPerkEffects.state(gun).contains("batch_x_swash_stacks"),"source selection invalidates prior expanded stack state");var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));near(SourceExpandedPerks.damage(shot(p,gun),target,false,p.level().getGameTime()),1,"new selection cannot inherit swash damage");h.succeed();
        }
    }
    @GameTest(template="empty") public static void sourceAbilityChunkScalarsFollowActualSelectedArcAbilities(GameTestHelper h){
        var p=player(h);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),0);near(SourceAbilityEnergy.scalar(p,"grenade"),.625,"Pulse original chunk scalar");p.setData(ModAttachmentTypes.ARC_GRENADE.get(),2);near(SourceAbilityEnergy.scalar(p,"grenade"),.5,"Lightning original chunk scalar");
        p.setData(ModAttachmentTypes.ARC_MELEE.get(),2);near(SourceAbilityEnergy.scalar(p,"melee"),.7,"Ballistic source chunk scalar");p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK);com.atlanticpho.destiny2mod.ability.ArcClassAbilities.choose(p,"melee",1);near(SourceAbilityEnergy.scalar(p,"melee"),.9,"Chain Lightning source chunk scalar");h.succeed();
    }
    @GameTest(template="empty") public static void killingWindChangesWalkMobilityButNeverSprintSpeed(GameTestHelper h){
        try(var wind=new Definition(2450788523L)){
            var p=player(h);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);var gun=equip(p,false,wind.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));SourceExpandedPerks.kill(p,shot(p,gun),target,false);
            near(SourceExpandedPerks.movementScalar(p,gun),6.6/5.6,"source50Mobility raises original walk curve fromT3toT8");p.setSprinting(true);near(SourceExpandedPerks.movementScalar(p,gun),1,"Mobility never increases source sprint speed");p.setSprinting(false);
            tick(p,gun,SharedPerkEffects.state(gun),p.level().getGameTime(),false);near(SourceExpandedPerks.movementScalar(p,gun),1,"stow clears walk mobility increase");h.succeed();
        }
    }
    @GameTest(template="empty") public static void assassinsBladeGlobalMovementSurvivesStowButClearRemovesIt(GameTestHelper h){
        try(var assassin=new Definition(354401740L)){
            var p=player(h);var gun=equip(p,false,assassin.id());var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));SourceExpandedPerks.kill(p,shot(p,gun),target,false);
            p.getInventory().selected=1;p.setSprinting(true);near(SourceExpandedPerks.movementScalar(p,p.getMainHandItem()),9d/8,"assassin original maximum sprint survives switching items");
            SourceExpandedPerks.clear(p);near(SourceExpandedPerks.movementScalar(p,p.getMainHandItem()),1,"death or logout clear removes player movement lifecycle");h.succeed();
        }
    }
    @GameTest(template="empty") public static void surroundedWeightsOnlyActualBlastShareAndKeepsSwordChannel(GameTestHelper h){
        try(var perk=new Definition(781192741L)){
            var p=player(h);var gun=equip(p,true,perk.id());long now=p.level().getGameTime();var s=SourcePerkEffects.selected(gun);s.putLong("batch_x_surrounded_until",now+30);gun.set(ModDataComponents.PERK_ACTIVE.get(),s);
            var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));var shot=shot(p,gun);
            near(SourceExpandedPerks.damage(shot,target,false,now,0),1.47,"direct channel retains enhanced forty-seven percent");
            near(SourceExpandedPerks.damage(shot,target,false,now,1),1.4175,"blast channel retains enhanced forty-one-point-seven-five percent");
            near(SourceExpandedPerks.damage(shot,target,false,now,.25f),1.47*.75+1.4175*.25,"mixed accepted hit uses its actual direct and blast proportions");
            near(SourceExpandedPerks.damage(ExoticWeaponEffects.asSecondary(shot),target,false,now),1.4175,"secondary explosions keep explosive default without changing impact shot");
            near(SourceExpandedPerks.damage(ExoticWeaponEffects.asSecondary(shot),target,false,now,0),1.4175,"event default-zero fraction cannot convert known secondary explosion into direct damage");
            gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SWORD);near(SourceExpandedPerks.damage(shot(p,gun),target,false,now,0),1.4175,"sword has its own lower original damage bonus");h.succeed();
        }
    }
    @GameTest(template="empty") public static void valiantRequiresBlockedHitWhileEnergyTransferAcceptsUnblockedDamage(GameTestHelper h){
        try(var valiant=new Definition(4274614370L);var transfer=new Definition(2030760728L)){
            var p=player(h);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);var gun=equip(p,true,valiant.id(),transfer.id());gun.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.SWORD);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),100);
            SourceExpandedPerks.guardDamage(p,10,false,false);near(SourceExpandedPerks.lunge(gun),1,"unblocked sword damage cannot grant Valiant lunge");
            check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())<100,"Energy Transfer still grants published half-percent-per-point on unblocked damage");
            SourceExpandedPerks.guardDamage(p,10,true,false);near(SourceExpandedPerks.lunge(gun),1.8,"actual blocked hit grants original eighty-percent lunge");h.succeed();
        }
    }
    private static ServerPlayer player(GameTestHelper h){var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ExpandedPerks"));p.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1,2,1))));return p;}
    private static ItemStack equip(ServerPlayer p,boolean special,String...ids){var gun=new ItemStack(special?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.SWEET_BUSINESS_GUN.get());gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data(ids));ShotContext.ensureWeaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;return gun;}
    private static WeaponPerkData data(String...ids){return new WeaponPerkData(null,null,null,List.of(ResourceLocation.parse(ids[0])),0,ids.length>1?List.of(ResourceLocation.parse(ids[1])):List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of());}
    private static ShotContext shot(ServerPlayer p,ItemStack gun){return ShotContext.capture(p,gun);}
    private static void aim(ServerPlayer p,boolean on){com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,on?1f:0f);com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.IS_AIMING_KEY.setValue(p,on);}
    private static void tick(ServerPlayer p,ItemStack gun,net.minecraft.nbt.CompoundTag s,long now,boolean held){SourceExpandedPerks.tick(p,gun,s,now,held);gun.set(ModDataComponents.PERK_ACTIVE.get(),s);}
    private static void check(boolean c,String why){if(!c)throw new AssertionError(why);}
    private static void near(double a,double b,String why){check(Math.abs(a-b)<1e-5,why+": "+a+" != "+b);}
    private static final class Definition implements AutoCloseable{
        final String name="expanded_perk_test_"+UUID.randomUUID().toString().replace("-","");final Map<String,WeaponPerk> registry;
        @SuppressWarnings("unchecked") Definition(long hash){try{var f=WeaponPerkRegistry.class.getDeclaredField("PERKS");f.setAccessible(true);registry=(Map<String,WeaponPerk>)f.get(null);registry.put(name,new WeaponPerk(name,name,WeaponPerkSlot.PERK3,"SOURCE_METADATA",Map.of(),"test",hash));}catch(ReflectiveOperationException e){throw new AssertionError(e);}}
        String id(){return "destiny2mod:"+name;}public void close(){registry.remove(name);}
    }
}
