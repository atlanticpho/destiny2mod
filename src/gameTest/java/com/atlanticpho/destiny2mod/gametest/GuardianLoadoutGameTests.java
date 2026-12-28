package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutRequest;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Real server configuration and legacy routing; no passive effect or native animation claim. */
@GameTestHolder("destiny2mod_guardian_loadout")
@PrefixGameTestTemplate(false)
public final class GuardianLoadoutGameTests {
    @GameTest(template="empty")
    public static void typedLoadoutAndBudgetsSurviveActualPlayerSave(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);check(GuardianLoadouts.current(p).element()==GuardianElement.ARC,"old saves default to Arc");
        check(GuardianLoadouts.selectElement(p,GuardianElement.STASIS).accepted(),"Stasis is unlocked under the approved temporary rule");
        var aspect=options(GuardianClass.TITAN,GuardianElement.STASIS,"aspect").getFirst();
        var fragment=options(GuardianClass.TITAN,GuardianElement.STASIS,"fragment").getFirst();
        check(GuardianLoadouts.selectAspect(p,0,aspect.inventoryHash()).accepted(),"positive control: valid Stasis aspect is configurable");
        check(GuardianLoadouts.selectFragment(p,fragment.inventoryHash(),true).accepted(),"positive control: valid Stasis fragment is configurable");
        check(!aspect.runtimeAvailable()&&!fragment.runtimeAvailable(),"saving selections never upgrades passive runtime availability");
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),173);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),311);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),719);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),1250);
        var expected=GuardianLoadouts.current(p);var tag=new CompoundTag();p.saveWithoutId(tag);
        var restored=player(h,GuardianClass.TITAN);restored.load(tag);
        check(expected.equals(GuardianLoadouts.current(restored)),"actual player NBT restores typed element/aspects/fragments");
        check(restored.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==173&&restored.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==311
            &&restored.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==719&&restored.getData(ModAttachmentTypes.SUPER_CHARGE.get())==1250,"actual save retains ability budgets");
        var encoded=GuardianLoadout.CODEC.encodeStart(JsonOps.INSTANCE,expected).getOrThrow();
        check(GuardianLoadout.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow().equals(expected),"typed codec round trip retains unsigned inventory hashes");
        var unsigned=new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,List.of(GuardianLoadout.MAX_INVENTORY_HASH,0L),List.of());
        check(GuardianLoadout.CODEC.parse(JsonOps.INSTANCE,GuardianLoadout.CODEC.encodeStart(JsonOps.INSTANCE,unsigned).getOrThrow()).getOrThrow().equals(unsigned),"codec retains the entire unsigned 32-bit identity domain");
        var duplicate=encoded.deepCopy().getAsJsonObject();duplicate.getAsJsonArray("aspects").set(1,duplicate.getAsJsonArray("aspects").get(0));
        check(GuardianLoadout.CODEC.parse(JsonOps.INSTANCE,duplicate).error().isPresent(),"saved duplicate aspect is rejected");
        duplicate=encoded.deepCopy().getAsJsonObject();duplicate.addProperty("element","unregistered");
        check(GuardianLoadout.CODEC.parse(JsonOps.INSTANCE,duplicate).error().isPresent(),"unsupported branch is rejected rather than aliased");
        GuardianAbilities.cancel(p);GuardianAbilities.cancel(restored);h.succeed();
    }

    @GameTest(template="empty")
    public static void passiveOwnershipCapacityAndShrinkingAreValidated(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);var aspects=options(GuardianClass.TITAN,GuardianElement.ARC,"aspect");
        var fragments=options(GuardianClass.TITAN,GuardianElement.ARC,"fragment");
        var foreign=options(GuardianClass.HUNTER,GuardianElement.ARC,"aspect").getFirst();
        check(!GuardianLoadouts.selectAspect(p,0,foreign.inventoryHash()).accepted(),"another class's aspect is rejected");
        var solar=options(GuardianClass.TITAN,GuardianElement.SOLAR,"aspect").getFirst();
        check(!GuardianLoadouts.selectAspect(p,0,solar.inventoryHash()).accepted(),"another element's aspect is rejected");
        check(!GuardianLoadouts.selectFragment(p,aspects.getFirst().inventoryHash(),true).accepted(),"aspect hash cannot fill fragment category");
        check(!GuardianLoadouts.selectFragment(p,aspects.getFirst().inventoryHash(),false).accepted(),"fragment removal also validates category");
        check(!GuardianLoadouts.selectFragment(p,options(GuardianClass.TITAN,GuardianElement.SOLAR,"fragment").getFirst().inventoryHash(),false).accepted(),"fragment removal also validates element ownership");
        check(!GuardianLoadouts.selectFragment(p,fragments.getFirst().inventoryHash(),true).accepted(),"no aspect provides no fragment capacity");
        check(GuardianLoadouts.selectAspect(p,0,aspects.get(0).inventoryHash()).accepted(),"first genuine aspect equips");
        check(!GuardianLoadouts.selectAspect(p,1,aspects.get(0).inventoryHash()).accepted(),"same aspect cannot occupy both slots");
        check(GuardianLoadouts.selectAspect(p,1,aspects.get(1).inventoryHash()).accepted(),"second distinct genuine aspect equips");
        int capacity=GuardianSkillDefinitions.capacity(GuardianLoadouts.current(p));check(capacity==aspects.get(0).aspectCapacity()+aspects.get(1).aspectCapacity(),"capacity is the sum of frozen definition values");
        for(int i=0;i<capacity;i++)check(GuardianLoadouts.selectFragment(p,fragments.get(i).inventoryHash(),true).accepted(),"fragment within actual capacity equips");
        var full=GuardianLoadouts.current(p);
        check(!GuardianLoadouts.selectFragment(p,fragments.get(capacity).inventoryHash(),true).accepted(),"fragment above actual capacity is rejected");
        check(!GuardianLoadouts.selectAspect(p,0,0).accepted(),"removing capacity while fragments exceed it is rejected");
        check(full.equals(GuardianLoadouts.current(p)),"rejected transactions leave the entire configuration intact");
        for(long hash:List.copyOf(full.fragments()))check(GuardianLoadouts.selectFragment(p,hash,false).accepted(),"explicit fragment removal succeeds");
        check(GuardianLoadouts.selectAspect(p,0,0).accepted(),"positive control: aspect can be removed after freeing capacity");
        GuardianAbilities.cancel(p);h.succeed();
    }

    @GameTest(template="empty")
    public static void branchSwitchCancelsPendingAndDeployedGrenadesWithoutRefill(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);ArcAbilities.request(p,AbilitySlot.GRENADE.ordinal());
        for(int i=0;i<ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(p));
        check(grenades(p)>0,"positive control: Arc really releases a server grenade");
        check(GuardianLoadouts.selectElement(p,GuardianElement.SOLAR).accepted(),"switch to Solar succeeds");
        check(grenades(p)==0,"switch discards the old branch's deployed grenade");
        GuardianLoadouts.selectElement(p,GuardianElement.ARC);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        ArcAbilities.request(p,AbilitySlot.GRENADE.ordinal());check(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0,"positive control: second real Arc cast is pending");
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),173);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),311);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),1250);
        int grenadeBudget=p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());
        check(GuardianLoadouts.selectElement(p,GuardianElement.VOID).accepted(),"switch during a pending cast cancels it");
        check(p.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,"switch clears transient action counters");
        check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==173&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==311
            &&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==grenadeBudget&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==1250,"branch switching retains all unspent budgets and charged cooldowns");
        for(int i=0;i<ArcAbilityRules.THROW_TICKS+2;i++)ArcAbilities.tick(new PlayerTickEvent.Post(p));
        check(grenades(p)==0,"cancelled pending Arc release cannot fire while Void is selected");
        GuardianAbilities.cancel(p);h.succeed();
    }

    @GameTest(template="empty")
    public static void nonArcCannotInvokeAnyLegacyAbilityRoute(GameTestHelper h){
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            if(element==GuardianElement.ARC)continue;
            var p=player(h,kind);p.setOnGround(true);p.setData(ModAttachmentTypes.THRUSTER.get(),true);
            check(GuardianLoadouts.selectElement(p,element).accepted(),"all non-Arc branches can be selected by every class");
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);p.setDeltaMovement(Vec3.ZERO);
            // GuardianAbilities and GuardianMovementEvents also dispatch the equipped branch's own skills.
            for(int slot=0;slot<=8;slot++){ArcClassAbilities.request(p,slot);FistsAbilities.request(p,slot);ArcAbilities.request(p,slot);}
            ArcAbilities.basicMelee(p);ArcAbilities.thunder(p,false);ArcMobility.thrust(p,1,0);ArcMobility.slam(p);HunterSkills.skip(p);HunterSkills.blink(p);
            check(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE
                &&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0
                &&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"non-Arc requests neither activate nor consume Arc ability budgets");
            check(p.getDeltaMovement().equals(Vec3.ZERO)&&p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get())==0,"non-Arc requests cannot launch old thrust, blink, or rocket lift");
            check(GuardianAbilities.trackingAction(p)==null&&ArcMobility.trackingAction(p)==null&&FistsAbilities.trackingAction(p)==null
                &&ArcClassAbilities.trackingAction(p)==null,"non-Arc requests never create legacy tracking actions");
            check(ArcLoadout.select(p,true,1)==0&&ArcSuperSelection.select(p,1)==0,"direct old commands are branch-gated");
            GuardianSkillSelection.select(p,4,1);check(p.getData(ModAttachmentTypes.ARC_GRENADE.get())==0,"legacy selection packet cannot edit Arc while another branch is active");
            for(int i=0;i<ArcAbilityRules.THROW_TICKS+2;i++)tick(p);
            check(grenades(p)==0,"non-Arc requests cannot release late Arc grenade entities");
            GuardianAbilities.cancel(p);
        }h.succeed();
    }

    @GameTest(template="empty")
    public static void busyPassiveEditsRejectButSwitchEndsSuperAndUnloadsConfiguration(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);var aspects=options(GuardianClass.TITAN,GuardianElement.ARC,"aspect");
        var fragment=options(GuardianClass.TITAN,GuardianElement.ARC,"fragment").getFirst();
        check(GuardianLoadouts.selectAspect(p,0,aspects.getFirst().inventoryHash()).accepted(),"genuine aspect equips before casting");
        check(GuardianLoadouts.selectFragment(p,fragment.inventoryHash(),true).accepted(),"genuine fragment equips before casting");
        var before=GuardianLoadouts.current(p);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);FistsAbilities.request(p,3);
        check(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0,"positive control: a real Arc super is active");
        check(!GuardianLoadouts.selectAspect(p,1,aspects.get(1).inventoryHash()).accepted()&&!GuardianLoadouts.selectFragment(p,fragment.inventoryHash(),false).accepted(),"passive edits are rejected during an active super");
        check(before.equals(GuardianLoadouts.current(p)),"busy edits do not alter passive configuration");
        check(GuardianLoadouts.selectElement(p,GuardianElement.STASIS).accepted(),"element switch explicitly cancels an ongoing super");
        var after=GuardianLoadouts.current(p);check(after.aspects().equals(List.of(0L,0L))&&after.fragments().isEmpty(),"switch unloads both aspect slots and fragments");
        check(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"switch does not refund the consumed super");
        check(p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getModifier(net.minecraft.resources.ResourceLocation.parse("destiny2mod:fists_mobility"))==null,"switch removes actual temporary super movement modifier");
        GuardianAbilities.cancel(p);h.succeed();
    }

    @GameTest(template="empty")
    public static void malformedAndIneligibleTransactionsCannotMutateState(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER);var before=GuardianLoadouts.current(p);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),173);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),311);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),1250);
        check(!GuardianLoadouts.selectElement(p,null).accepted(),"null branch rejected");
        for(int slot:new int[]{-1,2,Integer.MAX_VALUE})check(!GuardianLoadouts.selectAspect(p,slot,0).accepted(),"invalid slot is rejected");
        for(long hash:new long[]{-1,0x1_0000_0000L,Long.MAX_VALUE})check(!GuardianLoadouts.selectAspect(p,0,hash).accepted()
            &&!GuardianLoadouts.selectFragment(p,hash,true).accepted()&&!GuardianLoadouts.selectFragment(p,hash,false).accepted(),"invalid unsigned resource identity is rejected for equip and removal");
        for(int action:new int[]{-1,4,Integer.MAX_VALUE})GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(action,0,0));
        for(long value:new long[]{-1,GuardianElement.values().length,0x1_0000_0000L,Long.MAX_VALUE}){
            GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,value));
            GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(GuardianLoadoutRequest.ASPECT,0,value));
            for(int equip:new int[]{0,1})GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(GuardianLoadoutRequest.FRAGMENT,equip,value));
        }
        for(int slot:new int[]{-1,2,Integer.MAX_VALUE}){
            GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(GuardianLoadoutRequest.ASPECT,slot,0));
            GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(GuardianLoadoutRequest.FRAGMENT,slot,0));
        }
        check(before.equals(GuardianLoadouts.current(p)),"actual packet dispatcher rejects unknown operations, slots and hash domains");
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),false);check(!GuardianLoadouts.selectElement(p,GuardianElement.SOLAR).accepted(),"unchosen Guardian cannot switch branches");p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setHealth(0);check(!GuardianLoadouts.selectElement(p,GuardianElement.SOLAR).accepted(),"dead Guardian cannot switch branches");p.setHealth(20);
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);check(!GuardianLoadouts.selectElement(p,GuardianElement.SOLAR).accepted(),"spectator cannot switch branches");p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(before.equals(GuardianLoadouts.current(p))&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==173
            &&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==311&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==1250,"rejected untrusted request parameters leave loadout and budgets unchanged");
        check(GuardianLoadouts.selectElement(p,GuardianElement.SOLAR).accepted(),"positive control: same living eligible player can switch afterward");
        var validAspect=options(GuardianClass.HUNTER,GuardianElement.SOLAR,"aspect").getFirst();
        GuardianLoadoutRequest.apply(p,new GuardianLoadoutRequest(GuardianLoadoutRequest.ASPECT,0,validAspect.inventoryHash()));
        check(GuardianLoadouts.current(p).aspects().getFirst()==validAspect.inventoryHash(),"positive control: actual packet dispatcher accepts a valid owned aspect");
        GuardianAbilities.cancel(p);h.succeed();
    }

    @GameTest(template="empty")
    public static void changedClassAndInvalidStoredPassivesAreUnloaded(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);var aspect=options(GuardianClass.TITAN,GuardianElement.ARC,"aspect").getFirst();
        GuardianLoadouts.selectAspect(p,0,aspect.inventoryHash());p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);
        var next=GuardianLoadouts.current(p);check(next.guardianClass()==GuardianClass.WARLOCK&&next.element()==GuardianElement.ARC
            &&next.aspects().equals(List.of(0L,0L))&&next.fragments().isEmpty(),"class change preserves branch and unloads incompatible passives");
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),new GuardianLoadout(GuardianClass.WARLOCK,GuardianElement.VOID,List.of(1L,0L),List.of()));
        check(GuardianLoadouts.current(p).aspects().equals(List.of(0L,0L))&&GuardianLoadouts.current(p).element()==GuardianElement.VOID,"unknown saved hash is cleared without changing the branch");
        // The frozen manifest now includes the 132 Strand/Prismatic passives as well as
        // the original 433 four-element options. Check their actual owner/category split.
        var counts=java.util.Map.of(GuardianElement.ARC,112,GuardianElement.SOLAR,117,GuardianElement.VOID,111,
            GuardianElement.STASIS,93,GuardianElement.STRAND,54,GuardianElement.PRISMATIC,78);
        check(GuardianSkillDefinitions.entries().size()==565,"current bundled catalogue retains 433 original options plus 132 Strand/Prismatic passives");
        for(var count:counts.entrySet())check(GuardianSkillDefinitions.entries().stream().filter(e->e.element()==count.getKey()).count()==count.getValue(),
            "frozen manifest element identities retained: "+count.getKey());
        for(var kind:GuardianClass.values()){
            check(options(kind,GuardianElement.STRAND,"aspect").size()==4&&options(kind,GuardianElement.STRAND,"fragment").size()==14,
                "each class retains four Strand aspects and fourteen owned fragment identities");
            check(options(kind,GuardianElement.PRISMATIC,"aspect").size()==5&&options(kind,GuardianElement.PRISMATIC,"fragment").size()==21,
                "each class retains five Prismatic aspects and twenty-one owned fragment identities");
        }
        var passives=GuardianSkillDefinitions.entries().stream().filter(e->e.category().equals("aspect")||e.category().equals("fragment")).toList();
        for(var e:passives){
            boolean available=GuardianSkillDefinitions.runtimeAvailable(GuardianLoadout.empty(e.guardianClass(),e.element()),e.category(),e.inventoryHash());
            check(available==e.runtimeAvailable(),"Passive availability differs from its bundled implementation binding");
        }
        check(passives.stream().anyMatch(e->e.inventoryHash()==NativeIcarusDashProfile.INVENTORY&&e.runtimeAvailable())
                &&passives.stream().anyMatch(e->!e.runtimeAvailable()),"Expected implemented and unavailable passive controls");
        GuardianAbilities.cancel(p);h.succeed();
    }

    private static List<GuardianSkillDefinitions.Entry> options(GuardianClass kind,GuardianElement element,String category){
        return GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals(category))
            .sorted(java.util.Comparator.comparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).toList();
    }
    private static int grenades(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(PulseGrenadeEntity.class,p.getBoundingBox().inflate(64),e->true).size();}
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"GuardianLoadout"));p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));
        p.setXRot(0);p.setYRot(0);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        // These tests exercise passive configuration/category/capacity, with previously learned
        // passive choices. IkoraLearningGameTests independently checks the acquisition boundary.
        com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.initialize(p);
        var owned=p.getPersistentData().getCompound("d2_ikora_learning").getCompound("owned");
        for(var entry:GuardianSkillDefinitions.entries())if(entry.guardianClass()==kind
                &&(entry.category().equals("aspect")||entry.category().equals("fragment"))){
            String owner=entry.category().equals("fragment")?"shared":kind.getSerializedName();
            owned.putBoolean(owner+"/"+entry.element().getSerializedName()+"/"+entry.category()+"/"+entry.inventoryHash(),true);
        }
        return p;
    }
    private static void tick(ServerPlayer p){var event=new PlayerTickEvent.Post(p);GuardianAbilities.tick(event);ArcAbilities.tick(event);ArcMobility.tick(event);FistsAbilities.tick(event);ArcClassAbilities.tick(event);HunterSkills.tick(event);}
    private static void check(boolean condition,String message){if(!condition)throw new GameTestAssertException(message);}
}
