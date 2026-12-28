package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Real server collision/status/energy tests. No native pose, VFX, FP or
 * remote-player visual acceptance is implied by a passing server test. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class RemainingMeleeGameplayTests {
    @GameTest(template="empty",timeoutTicks=60) public static void disorientingFallbackCastSpendsOnceAndGrantsOnlyOnHit(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,GuardianElement.ARC,240);var target=target(h,owner.position().add(0,0,2));
        var entry=NativeMeleeAnimations.options(GuardianClass.HUNTER,GuardianElement.ARC).stream().filter(e->e.inventoryHash()==2716335210L).findFirst().orElseThrow();
        NativeMeleeAnimations.select(owner,NativeMeleeAnimations.options(GuardianClass.HUNTER,GuardianElement.ARC).indexOf(entry));
        NativeMeleeAnimations.requestAction(owner,entry);int spent=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        check(spent>0,"real selected fallback route spends its melee charge");NativeMeleeAnimations.requestAction(owner,entry);
        check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==spent,"duplicate request cannot spend a second charge");
        h.runAfterDelay(6,()->{
            try{
                NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(target.getHealth()<100&&target.getData(ModAttachmentTypes.ARC_BLIND.get())>0,"accepted cast hits and uses the shared Arc blind identity");
                check(owner.getData(ModAttachmentTypes.AMPLIFIED.get())>0&&new SourcePerkBridge().boltCharges(owner)==3,"accepted hit grants amplification and configured medium bolt charge");
                float after=target.getHealth();NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(target.getHealth()==after&&new SourcePerkBridge().boltCharges(owner)==3,"same server tick does not re-release or duplicate the on-hit resource");
                target.setData(ModAttachmentTypes.ARC_BLIND.get(),300);NativeMeleeGameplay.clear(owner);
                check(target.getData(ModAttachmentTypes.ARC_BLIND.get())==300,"later external blind survives this skill owner's cleanup");
                var miss=player(h,GuardianClass.HUNTER,GuardianElement.ARC,244);
                try{NativeMeleeGameplay.release(miss,2716335210L,801);check(miss.getData(ModAttachmentTypes.AMPLIFIED.get())==0&&new SourcePerkBridge().boltCharges(miss)==0,"a real miss never grants on-hit resources");}
                finally{cleanup(miss);}
            }finally{cleanup(owner);target.discard();}h.succeed();
        });
    }
    @GameTest(template="empty") public static void lightweightPrecisionUsesRealCollisionAndCleanupRemovesRadiant(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,GuardianElement.SOLAR,248);var target=target(h,owner.position().add(0,0,4));
        try{
            launch(owner,target,4016776974L,802,.35);check(target.getHealth()<100&&!NativeMeleeStatuses.radiant(owner),"body collision deals damage without precision radiant");
            target.invulnerableTime=0;launch(owner,target,4016776974L,803,.95);
            check(NativeMeleeStatuses.radiant(owner),"actual top-quarter knife collision grants the short owned radiant buff");
            NativeMeleeGameplay.clear(owner);check(!NativeMeleeStatuses.radiant(owner),"cleanup removes this melee's radiant grant");
        }finally{cleanup(owner);target.discard();}h.succeed();
    }
    @GameTest(template="empty") public static void witheringReserveCannotBeRefilledBySelectionCleanup(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,GuardianElement.STASIS,252);var profile=NativeMeleeGameplay.profile(1341767667L);
        try{
            int action=com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_WITHERING_BLADE;
            var motion=com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.action(action);
            check(motion!=null&&motion.inventoryHash()==1341767667L&&motion.clip().endsWith("_ab7c")
                &&com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.upperBodyOnly(action),
                "blade cast resolves to its own upper body and leaves locomotion independent");
            check(NativeMeleeGameplay.ready(owner,profile)&&NativeMeleeGameplay.charges(owner,profile)==2,"initial configured reserve contains two charges");
            NativeMeleeGameplay.spend(owner,profile);NativeMeleeGameplay.clear(owner);
            check(NativeMeleeGameplay.charges(owner,profile)==1&&NativeMeleeGameplay.ready(owner,profile),"cancel/selection cleanup preserves the unspent second reserve");
            NativeMeleeGameplay.spend(owner,profile);int cooldown=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());NativeMeleeGameplay.clear(owner);
            check(cooldown>0&&NativeMeleeGameplay.charges(owner,profile)==0&&!NativeMeleeGameplay.ready(owner,profile),"spent reserves remain spent through cleanup");
            NativeMeleeGameplay.spend(owner,profile);check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==cooldown,"a third request cannot spend or reset recharge");
        }finally{cleanup(owner);}h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=40) public static void witheringSecondActualHitFreezesWithoutFirstHitFreeze(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,GuardianElement.STASIS,256);
        // Only the structure's own chunk is guaranteed to tick. Keep the distance and
        // the real immunity window even when the fixture straddles a chunk boundary.
        int dz=(owner.getBlockZ()&15)<8?4:-4;
        var target=target(h,owner.position().add(0,0,dz));
        launch(owner,target,1341767667L,804,.5);
        check(StasisStatusEffects.slowed(target)&&!StasisCrystalCombat.frozen(target),"first real shuriken hit slows instead of accidentally applying freeze payload");
        h.runAfterDelay(12,()->{
            try{
                float before=target.getHealth();
                String state=" at "+target.position()+" from "+owner.position()+" immunity="+target.invulnerableTime+" age="+target.tickCount;
                check(target.tickCount>=10&&target.invulnerableTime<=10,"target did not tick through damage immunity"+state);
                launch(owner,target,1341767667L,805,.5);
                check(target.getHealth()<before,"second shuriken must actually damage the intended target"+state);
                check(StasisCrystalCombat.frozen(target),"second accepted hit in the configured window freezes via existing Stasis keyword"+state);
                NativeMeleeGameplay.clear(owner);check(!StasisCrystalCombat.frozen(target),"owned freeze is cleaned with the emitting melee owner");}
            finally{cleanup(owner);target.discard();}h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=70) public static void proximityKnifeRespectsCoverAlliesAndCannotExplodeAfterClear(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,GuardianElement.SOLAR,260);var enemy=target(h,owner.position().add(0,0,3));var friend=target(h,owner.position().add(0,0,1));
        var team=owner.getScoreboard().addPlayerTeam("prox_"+UUID.randomUUID().toString().substring(0,8));
        owner.getScoreboard().addPlayerToTeam(owner.getScoreboardName(),team);owner.getScoreboard().addPlayerToTeam(friend.getScoreboardName(),team);
        var wall=BlockPos.containing(owner.position().add(0,1,2));h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
        var profile=NativeMeleeGameplay.profile(4016776973L);
        var knife=GuardianSkillProjectileEntity.spawn(owner,profile.inventoryHash(),owner.getEyePosition(),new Vec3(0,0,profile.speed()),profile.payload(),806);
        for(int i=0;i<5&&!knife.isRemoved();i++)knife.tick();check(knife.isRemoved(),"surface collision consumes the transport into a server trap");
        h.runAfterDelay(10,()->{
            try{
                NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));check(enemy.getHealth()==100&&friend.getHealth()==100,"cover prevents proximity trigger and allied body cannot trigger or take damage");
                h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());enemy.setPos(owner.position().add(0,0,1.5));
                h.runAfterDelay(1,()->check(enemy.getHealth()==100,"triggered trap waits for its own delayed damage event"));
                h.runAfterDelay(2+(int)Math.ceil(NativeProximityKnifeSourcePolicy.TRIGGER_DELAY_SECONDS*20),()->{
                    try{
                        NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));check(enemy.getHealth()<100&&friend.getHealth()==100,"positive control: an exposed enemy triggers the armed trap once");
                        float after=enemy.getHealth();h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());enemy.setPos(owner.position().add(0,0,6));
                        var next=GuardianSkillProjectileEntity.spawn(owner,profile.inventoryHash(),owner.getEyePosition(),new Vec3(0,0,profile.speed()),profile.payload(),807);
                        for(int i=0;i<5&&!next.isRemoved();i++)next.tick();NativeMeleeGameplay.clear(owner);
                        enemy.setPos(owner.position().add(0,0,1.5));h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
                        h.runAfterDelay(10,()->{
                            try{NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));check(enemy.getHealth()==after,"cleared trap produces no late damage even when an enemy enters its trigger radius");}
                            finally{cleanup(owner);enemy.discard();friend.discard();owner.getScoreboard().removePlayerTeam(team);h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());}h.succeed();
                        });
                    }catch(RuntimeException|Error failure){cleanup(owner);enemy.discard();friend.discard();owner.getScoreboard().removePlayerTeam(team);h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());throw failure;}
                });
            }catch(RuntimeException|Error failure){cleanup(owner);enemy.discard();friend.discard();owner.getScoreboard().removePlayerTeam(team);h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());throw failure;}
        });
    }
    @GameTest(template="empty",timeoutTicks=70) public static void sprintGateAndShieldBashRealHitSuppressWithoutLethalShield(GameTestHelper h){
        var owner=player(h,GuardianClass.TITAN,GuardianElement.VOID,264);var profile=NativeMeleeGameplay.profile(4220332375L);var target=target(h,owner.position().add(0,0,1.5));
        check(!NativeMeleeGameplay.ready(owner,profile),"stationary Shield Bash fails its prerequisite");NativeMeleeGameplay.spend(owner,profile);
        check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0,"failed sprint prerequisite never spends energy");
        owner.setSprinting(true);NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));
        for(int tick=1;tick<=13;tick++){final int elapsed=tick;h.runAfterDelay(tick,()->{
            owner.setPos(owner.position().add(0,0,.04));owner.setSprinting(true);NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));
            if(elapsed==13){
                check(NativeMeleeGameplay.ready(owner,profile),"a continuous real server sprint satisfies the explicit MC warmup");
                NativeMeleeGameplay.spend(owner,profile);NativeMeleeGameplay.release(owner,profile.inventoryHash(),808);
                h.runAfterDelay(1,()->{
                    try{NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));check(target.getHealth()<100&&SourcePerkBridge.suppressed(target),"server swept dash really hits and applies owned suppression");
                        check(SourcePerkBridge.overshieldAmount(owner)==0,"nonlethal Shield Bash cannot grant the final-blow overshield");
                        NativeMeleeGameplay.clear(owner);check(!SourcePerkBridge.suppressed(target),"cleanup removes this melee's suppression");}
                    finally{cleanup(owner);target.discard();}h.succeed();
                });
            }
        });}
    }
    @GameTest(template="empty",timeoutTicks=70) public static void phantomPassesTwoEnemiesSkipsFriendAndRefundsOnlyOnce(GameTestHelper h){
        var owner=player(h,GuardianClass.HUNTER,GuardianElement.VOID,268);var profile=NativeMeleeGameplay.profile(1139822080L);
        var first=target(h,owner.position().add(0,0,1.2));var second=target(h,owner.position().add(0,0,3));var friend=target(h,owner.position().add(0,0,2));
        first.setHealth(1);second.setHealth(1);var team=owner.getScoreboard().addPlayerTeam("surge_"+UUID.randomUUID().toString().substring(0,8));
        owner.getScoreboard().addPlayerToTeam(owner.getScoreboardName(),team);owner.getScoreboard().addPlayerToTeam(friend.getScoreboardName(),team);
        NativeMeleeGameplay.spend(owner,profile);int before=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());NativeMeleeGameplay.release(owner,profile.inventoryHash(),809);
        for(int tick=1;tick<=7;tick++){final int elapsed=tick;h.runAfterDelay(tick,()->{
            NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));
            if(elapsed==7){try{
                check(!first.isAlive()&&!second.isAlive()&&friend.getHealth()==100,"Phantom's swept path hits both enemies and passes its allied body");
                int actual=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());int refund=(int)Math.round(profile.cooldownTicks()*profile.mechanics().killEnergyFraction());
                check(actual<=before-refund&&actual>before-refund*2-20,"one cast refunds its first-kill reward once despite two final blows");
                check(SourcePerkBridge.overshieldAmount(owner)>0,"accepted per-target and final-blow shield rewards reach the shared overshield service");
            }finally{cleanup(owner);first.discard();second.discard();friend.discard();owner.getScoreboard().removePlayerTeam(team);}h.succeed();}
        });}
    }
    @GameTest(template="empty",timeoutTicks=70) public static void hammerStrikeConeUsesBehindTargetDirectionAndActualSolarStatus(GameTestHelper h){
        var owner=player(h,GuardianClass.TITAN,GuardianElement.SOLAR,272);var profile=NativeMeleeGameplay.profile(852252788L);
        var primary=target(h,owner.position().add(0,0,1.5));var behind=target(h,owner.position().add(0,0,3.5));var side=target(h,owner.position().add(2.5,0,2));
        owner.setSprinting(true);NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));
        for(int tick=1;tick<=13;tick++){final int elapsed=tick;h.runAfterDelay(tick,()->{
            owner.setPos(owner.position().add(0,0,.04));owner.setSprinting(true);NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));
            if(elapsed==13){check(NativeMeleeGameplay.ready(owner,profile),"Hammer Strike shares the real sprint warmup prerequisite");NativeMeleeGameplay.spend(owner,profile);long id=NativeRoamingSuperTests.actionIdentity(owner);
                NativeHammerStrikeEvents.accepted(owner,id,owner.level().getGameTime(),30);
                NativeMeleeGameplay.release(owner,profile.inventoryHash(),id);
                h.runAfterDelay(1,()->{try{
                    NativeMeleeGameplay.tick(new PlayerTickEvent.Post(owner));
                    check(primary.getHealth()<100&&behind.getHealth()<100&&side.getHealth()==100,"actual nonlethal hammer hit damages the rear cone and excludes a side target");
                    check(new SourcePerkBridge().scorched(primary)&&new SourcePerkBridge().scorched(behind),"both primary and rear cone use the shared Solar scorch identity");
                }finally{cleanup(owner);primary.discard();behind.discard();side.discard();}h.succeed();});
            }
        });}
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,GuardianElement element,int height){
        var id=UUID.randomUUID();var p=new FakePlayer(h.getLevel(),new GameProfile(id,"Rem"+id.toString().substring(0,8))){@Override public boolean hasDisconnected(){return false;}};
        p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));p.setYRot(0);p.setXRot(0);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,element));h.getLevel().addNewPlayer(p);return p;
    }
    private static LivingEntity target(GameTestHelper h,Vec3 point){
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(point);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);h.getLevel().addFreshEntity(target);return target;
    }
    private static void launch(ServerPlayer owner,LivingEntity target,long hash,long identity,double height){
        var profile=NativeMeleeGameplay.profile(hash);Vec3 direction=target.position().add(0,target.getBbHeight()*height,0).subtract(owner.getEyePosition()).normalize();
        var projectile=GuardianSkillProjectileEntity.spawn(owner,hash,owner.getEyePosition(),direction.scale(profile.speed()),profile.payload(),identity);check(projectile!=null,"server projectile created");
        for(int i=0;i<12&&!projectile.isRemoved();i++)projectile.tick();
    }
    private static void cleanup(ServerPlayer owner){NativeMeleeAnimations.cancel(owner);NativeMeleeGameplay.clear(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private RemainingMeleeGameplayTests(){}
}
