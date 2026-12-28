package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual server ownership and prerequisite checks; no native timing/visual claim. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class NativeSkillOwnershipAndClassTests {
    @GameTest(template="empty") public static void nonArcSkillKillsNeverGrantArcAmplification(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,GuardianElement.SOLAR,200);
        try{
            for(int i=0;i<4;i++)kill(h,owner,GuardianElement.SOLAR);
            check(owner.getData(ModAttachmentTypes.AMPLIFIED.get())==0,"Solar ability damage carries its actual element through the death event");
            for(int i=0;i<4;i++)kill(h,owner,GuardianElement.ARC);
            check(owner.getData(ModAttachmentTypes.AMPLIFIED.get())>0,"positive control: the same damage type attributed to Arc still reaches Arc's kill consumer");
        }finally{cleanup(owner);}h.succeed();
    }
    @GameTest(template="empty") public static void skillSuppressionClearPreservesOtherKindOwnerAndLegacyWeapon(GameTestHelper h){
        var a=player(h,GuardianClass.WARLOCK,GuardianElement.VOID,140);
        var b=player(h,GuardianClass.WARLOCK,GuardianElement.VOID,140);
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(a.position().add(0,0,3));h.getLevel().addFreshEntity(target);
        try{
            SourcePerkBridge.suppress(a,target,ArmorStat.SUPER);SourcePerkBridge.suppress(a,target,ArmorStat.GRENADE);SourcePerkBridge.suppress(b,target,ArmorStat.SUPER);
            check(SourcePerkBridge.suppressed(target)&&new SourcePerkBridge().voidDebuffed(target),"owned suppression reaches the shared runtime consumers");
            SourcePerkBridge.clearAbilitySuppression(a,ArmorStat.SUPER);SourcePerkBridge.clearAbilitySuppression(b);
            check(SourcePerkBridge.suppressed(target),"clearing SUPER never erases the same owner's GRENADE suppression");
            SkillElementCombat.clear(a);check(!SourcePerkBridge.suppressed(target),"last owned source really clears instead of waiting for TTL");
            SourcePerkBridge.suppress(a,target,ArmorStat.SUPER);SourcePerkBridge.suppress(b,target,ArmorStat.SUPER);SkillElementCombat.clear(a);
            check(SourcePerkBridge.suppressed(target),"A cleanup preserves B's independent live skill source");
            SourcePerkBridge.suppress(a,target); // Real legacy/weapon API, not a fabricated ShotContext.
            SourcePerkBridge.clearAbilitySuppression(b);SourcePerkBridge.clear(a);
            check(SourcePerkBridge.suppressed(target),"skill and player-owner cleanup preserve the separate bounded legacy weapon suppression");
        }finally{SourcePerkBridge.clearAbilitySuppression(a);SourcePerkBridge.clearAbilitySuppression(b);target.discard();cleanup(a);cleanup(b);}
        h.succeed();
    }
    @GameTest(template="empty") public static void phoenixNeedsAirAndAcrobatNeedsGroundBeforeSpending(GameTestHelper h){
        var phoenix=NativeClassGameplay.profiles().stream().filter(p->p.mode()==NativeClassGameplay.Mode.PHOENIX).findFirst().orElseThrow();
        var acrobat=NativeClassGameplay.profiles().stream().filter(p->p.mode()==NativeClassGameplay.Mode.ACROBAT).findFirst().orElseThrow();
        var warlock=player(h,GuardianClass.WARLOCK,GuardianElement.SOLAR,160);
        var hunter=player(h,GuardianClass.HUNTER,GuardianElement.SOLAR,160);
        try{
            warlock.setOnGround(true);check(!NativeClassGameplay.ready(warlock,phoenix),"Phoenix Dive rejects a grounded request");
            NativeClassGameplay.spend(warlock,phoenix);check(warlock.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0,"rejected grounded Phoenix spends no energy");
            warlock.setOnGround(false);check(NativeClassGameplay.ready(warlock,phoenix),"positive control: airborne Phoenix is ready");
            hunter.setOnGround(false);check(!NativeClassGameplay.ready(hunter,acrobat),"Acrobat's Dodge rejects an airborne request");
            NativeClassGameplay.spend(hunter,acrobat);check(hunter.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0,"rejected airborne Acrobat spends no energy");
            hunter.setOnGround(true);check(NativeClassGameplay.ready(hunter,acrobat),"positive control: grounded Acrobat is ready");
            NativeClassGameplay.spend(hunter,acrobat);check(hunter.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==acrobat.cooldownTicks()&&!NativeClassGameplay.ready(hunter,acrobat),"accepted class charge is spent once and prevents another preflight");
        }finally{cleanup(warlock);cleanup(hunter);}h.succeed();
    }
    @GameTest(template="empty") public static void removingOneRiftOwnerPreservesAnotherRiftAndLongerExternalBuff(GameTestHelper h){
        var profile=NativeClassGameplay.profiles().stream().filter(p->p.mode()==NativeClassGameplay.Mode.EMPOWERING_RIFT&&p.element()==GuardianElement.VOID).findFirst().orElseThrow();
        var a=player(h,GuardianClass.WARLOCK,GuardianElement.VOID,180);
        var b=player(h,GuardianClass.WARLOCK,GuardianElement.VOID,180);
        var ally=player(h,GuardianClass.HUNTER,GuardianElement.SOLAR,180);
        a.setOnGround(true);b.setOnGround(true);b.setPos(a.position().add(.5,0,0));ally.setPos(a.position().add(0,0,.5));
        var team=a.getScoreboard().addPlayerTeam("rift_"+UUID.randomUUID().toString().substring(0,8));
        for(var player:new ServerPlayer[]{a,b,ally})a.getScoreboard().addPlayerToTeam(player.getScoreboardName(),team);
        try{
            NativeClassGameplay.release(a,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(a));NativeClassGameplay.release(b,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(b));
            long until=ally.getPersistentData().getLong("d2_empowered_until");check(until>ally.level().getGameTime(),"real released Rift pulses empower a nearby ally");
            NativeClassGameplay.clear(b);check(ally.getPersistentData().getLong("d2_empowered_until")==until,"clearing last writer B preserves the still-active A grant");
            NativeClassGameplay.clear(a);check(ally.getPersistentData().getLong("d2_empowered_until")==0,"removing the final source clears its actual shared damage buff immediately");
            NativeClassGameplay.release(a,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(a));NativeClassGameplay.release(a,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(a));NativeClassGameplay.clear(a);
            check(ally.getPersistentData().getLong("d2_empowered_until")==0,"same-owner refresh replaces its own grant instead of leaking an older copy");
            NativeClassGameplay.release(a,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(a));NativeClassGameplay.release(b,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(b));
            NativeClassGameplay.clear(a);check(ally.getPersistentData().getLong("d2_empowered_until")==until,"forward cleanup also preserves B's actual Rift-owned buff");
            long external=until+100;ally.getPersistentData().putLong("d2_empowered_until",external);NativeClassGameplay.clear(b);
            check(ally.getPersistentData().getLong("d2_empowered_until")==external,"source cleanup cannot shorten a later independent persistent buff");
            NativeClassGameplay.release(a,profile.inventoryHash(),NativeRoamingSuperTests.actionIdentity(a));NativeClassGameplay.clear(a);
            check(ally.getPersistentData().getLong("d2_empowered_until")==external,"an independent buff present before this service acquires the target also survives cleanup");
        }finally{a.getScoreboard().removePlayerTeam(team);ally.getPersistentData().remove("d2_empowered_until");cleanup(a);cleanup(b);cleanup(ally);}h.succeed();
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,GuardianElement element,int height){
        var id=UUID.randomUUID();var player=new FakePlayer(h.getLevel(),new GameProfile(id,"Own"+id.toString().substring(0,8))){@Override public boolean hasDisconnected(){return false;}};
        player.setGameMode(GameType.SURVIVAL);player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));
        player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        player.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,element));h.getLevel().addNewPlayer(player);return player;
    }
    private static void kill(GameTestHelper h,ServerPlayer owner,GuardianElement element){
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(owner.position().add(0,0,3));target.setHealth(1);h.getLevel().addFreshEntity(target);
        try{check(SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,element,20,null)&&!target.isAlive(),"positive control: this source really kills an actual living target");}
        finally{target.discard();}
    }
    private static void cleanup(ServerPlayer owner){GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private NativeSkillOwnershipAndClassTests(){}
}
