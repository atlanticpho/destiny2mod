package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.*;

/** Actual server learning, persistence and selection transactions, without visual claims. */
@GameTestHolder("destiny2mod_ikora_learning")
@PrefixGameTestTemplate(false)
public final class IkoraLearningGameTests {
    @GameTest(template="empty")
    public static void paidLearningUnlocksSelectionWithoutEquippingOrChargingTwice(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);
        var choices=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC);
        var target=choices.get(1);
        IkoraLearning.initialize(p);PlayerWallet.setGlimmer(p,9000);
        check(IkoraLearning.canSelect(p,4,0),"the real first grenade is a free starter");
        var solarStarter=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR).getFirst();
        check(row(IkoraLearning.snapshot(p),IkoraLearning.id(solarStarter)).getBoolean("learned")
                &&!IkoraLearning.learn(p,IkoraLearning.id(solarStarter)).accepted()&&PlayerWallet.glimmer(p)==9000,
            "unvisited branch starters are already owned and cannot be sold before a free branch switch");
        check(!IkoraLearning.canSelect(p,4,1),"new characters do not own every grenade");
        GuardianSkillSelection.select(p,4,1);
        check(NativeGrenadeAnimations.choice(p)==0,"actual selection request cannot equip an unlearned grenade");
        // Even a forged saved index cannot release a currently unlearned active ability.
        p.getPersistentData().putInt("d2_native_grenade_TITAN_arc",1);
        check(!IkoraLearning.allowAbilityRequest(p,1),"server cast authorization resolves the actual selected hash");
        GuardianAbilities.request(p,1);
        check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0,
            "unlearned cast cannot spend a grenade or enter its action");
        p.getPersistentData().putInt("d2_native_grenade_TITAN_arc",0);
        var offer=row(IkoraLearning.snapshot(p),IkoraLearning.id(target));
        check(offer.getBoolean("available")&&!offer.getBoolean("learned")&&offer.getInt("price")==3000,
            "NPC snapshot publishes actual entitlement and the agreed active-skill price");
        check(IkoraLearning.learn(p,IkoraLearning.id(target)).accepted(),"valid paid learning succeeds");
        check(PlayerWallet.glimmer(p)==6000&&NativeGrenadeAnimations.choice(p)==0,
            "learning charges exactly 3000 without switching the equipped skill");
        check(IkoraLearning.canSelect(p,4,1),"purchase changes actual selection authorization");
        GuardianSkillSelection.select(p,4,1);
        check(NativeGrenadeAnimations.choice(p)==1&&IkoraLearning.allowAbilityRequest(p,1),
            "same server request equips and authorizes the learned grenade");
        check(!IkoraLearning.learn(p,IkoraLearning.id(target)).accepted()&&PlayerWallet.glimmer(p)==6000,
            "replayed learning cannot charge twice");
        GuardianAbilities.request(p,1);
        check(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0,
            "the learned grenade reaches the actual server cast and budget path");
        check(GuardianLoadouts.selectElement(p,GuardianElement.SOLAR).accepted()
                &&GuardianLoadouts.selectElement(p,GuardianElement.ARC).accepted()&&IkoraLearning.canSelect(p,4,1),
            "paid entitlement survives branch switching");
        GuardianAbilities.cancel(p);h.succeed();
    }

    @GameTest(template="empty")
    public static void unavailableForeignAndUnaffordableOffersNeverDebit(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK);IkoraLearning.initialize(p);PlayerWallet.setGlimmer(p,2999);
        var target=NativeGrenadeAnimations.options(GuardianClass.WARLOCK,GuardianElement.ARC).get(1);
        check(!IkoraLearning.learn(p,IkoraLearning.id(target)).accepted()&&PlayerWallet.glimmer(p)==2999
                &&!IkoraLearning.learned(p,GuardianClass.WARLOCK,GuardianElement.ARC,"grenade",target.inventoryHash()),
            "insufficient funds grants nothing and deducts nothing");
        PlayerWallet.setGlimmer(p,9000);
        var foreign=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC).get(1);
        var unavailable=definition(GuardianClass.WARLOCK,GuardianElement.ARC,"fragment");
        var frozen=NativeGrenadeAnimations.options(GuardianClass.WARLOCK,GuardianElement.STASIS).get(1);
        check(!IkoraLearning.learn(p,"forged/offer").accepted()&&!IkoraLearning.learn(p,IkoraLearning.id(foreign)).accepted(),
            "unknown and foreign class identifiers are rejected");
        check(!IkoraLearning.learn(p,IkoraLearning.id(unavailable)).accepted()
                &&!IkoraLearning.learn(p,IkoraLearning.id(frozen)).accepted(),
            "unimplemented passive and missing Stasis source quest cannot sell ineffective unlocks");
        var unavailableRow=row(IkoraLearning.snapshot(p),IkoraLearning.id(unavailable));
        check(!unavailableRow.getBoolean("available")&&unavailableRow.getInt("price")==1500
                &&!unavailableRow.getString("condition").isEmpty()&&PlayerWallet.glimmer(p)==9000,
            "blocked source publishes its condition and the passive price without charging");
        // Icarus Dash is the currently implemented passive, so its 1500 purchase has a real consumer.
        var dash=GuardianSkillDefinitions.find(GuardianClass.WARLOCK,GuardianElement.SOLAR,"aspect",NativeIcarusDashProfile.INVENTORY).orElseThrow();
        GuardianLoadouts.selectElement(p,GuardianElement.SOLAR);
        check(!GuardianLoadouts.selectAspect(p,0,dash.inventoryHash()).accepted(),"implemented passive still requires learning");
        check(IkoraLearning.learn(p,IkoraLearning.id(dash)).accepted()&&PlayerWallet.glimmer(p)==7500,
            "implemented passive uses the agreed 1500 price");
        check(GuardianLoadouts.current(p).aspects().equals(List.of(0L,0L)),"passive learning does not auto-configure");
        check(GuardianLoadouts.selectAspect(p,0,dash.inventoryHash()).accepted()
                &&GuardianSkillDefinitions.runtimeAvailable(GuardianLoadouts.current(p),"aspect",dash.inventoryHash()),
            "learned passive reaches the real equipped runtime binding");
        GuardianAbilities.cancel(p);h.succeed();
    }

    @GameTest(template="empty")
    public static void migrationPreservesConfiguredSkillsAcrossSaveAndDeathWithoutUnlockingCatalogue(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);
        var aspect=definition(GuardianClass.TITAN,GuardianElement.ARC,"aspect");
        var fragment=definition(GuardianClass.TITAN,GuardianElement.ARC,"fragment");
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),new GuardianLoadout(GuardianClass.TITAN,GuardianElement.ARC,
            List.of(aspect.inventoryHash(),0L),List.of(fragment.inventoryHash())));
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),2);
        p.getPersistentData().putInt("d2_native_grenade_TITAN_solar",1);
        var active=GuardianLoadouts.current(p);IkoraLearning.initialize(p);
        check(active.equals(GuardianLoadouts.current(p)),"migration never resets old configured passives");
        check(IkoraLearning.canSelect(p,4,2)&&IkoraLearning.canSelect(p,4,0)&&!IkoraLearning.canSelect(p,4,1),
            "migration preserves the selected legacy grenade and starter, without granting unrelated alternatives");
        check(IkoraLearning.learned(p,GuardianClass.TITAN,GuardianElement.ARC,"aspect",aspect.inventoryHash())
                &&IkoraLearning.learned(p,GuardianClass.TITAN,GuardianElement.ARC,"fragment",fragment.inventoryHash()),
            "old configured passives are retained even where runtime implementation is pending");
        var solar=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR).get(1);
        check(IkoraLearning.learned(p,GuardianClass.TITAN,GuardianElement.SOLAR,"grenade",solar.inventoryHash()),
            "explicitly saved off-branch native choice also survives migration");
        var saved=new CompoundTag();p.saveWithoutId(saved);
        var restored=player(h,GuardianClass.TITAN);restored.load(saved);
        check(IkoraLearning.canSelect(restored,4,2)&&!IkoraLearning.canSelect(restored,4,1)
                &&active.equals(GuardianLoadouts.current(restored)),"actual player save restores entitlement and configured skill separately");
        var replacement=player(h,GuardianClass.TITAN);
        IkoraLearning.cloned(new PlayerEvent.Clone(replacement,p,true));
        check(IkoraLearning.learned(replacement,GuardianClass.TITAN,GuardianElement.SOLAR,"grenade",solar.inventoryHash())
                &&!IkoraLearning.canSelect(replacement,4,1),"death replacement retains learned choices without blanket unlock");
        replacement.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);
        GuardianLoadouts.current(replacement);
        check(IkoraLearning.learned(replacement,GuardianClass.HUNTER,GuardianElement.ARC,"fragment",fragment.inventoryHash()),
            "same elemental fragment ownership is shared across classes");
        replacement.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);GuardianLoadouts.current(replacement);
        check(IkoraLearning.learned(replacement,GuardianClass.TITAN,GuardianElement.SOLAR,"grenade",solar.inventoryHash()),
            "changing classes never erases previously learned class skills");
        GuardianAbilities.cancel(p);GuardianAbilities.cancel(restored);GuardianAbilities.cancel(replacement);h.succeed();
    }

    private static CompoundTag row(CompoundTag snapshot,String id){
        for(var value:snapshot.getList("entries",Tag.TAG_COMPOUND)){
            var row=(CompoundTag)value;if(row.getString("id").equals(id))return row;
        }throw new GameTestAssertException("Missing learning snapshot row: "+id);
    }
    private static GuardianSkillDefinitions.Entry definition(GuardianClass kind,GuardianElement element,String category){
        return GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals(category))
            .findFirst().orElseThrow();
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"IkoraLearning"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setHealth(20);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.ARC));
        return p;
    }
    private static void check(boolean condition,String message){if(!condition)throw new GameTestAssertException(message);}
}
