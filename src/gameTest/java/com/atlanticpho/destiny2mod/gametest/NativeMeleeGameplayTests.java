package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual collision/status/runtime boundaries. These are server tests only;
 * they do not verify native animation, original VFX or multiplayer rendering. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class NativeMeleeGameplayTests {
    @GameTest(template="empty") public static void shieldCannotCrossBarrierAndSkipsAlliedBodies(GameTestHelper h){
        var owner=player(h,GuardianClass.TITAN,GuardianElement.VOID);
        var enemy=target(h,owner.position().add(0,0,6));var friend=target(h,owner.position().add(0,0,3));
        var team=owner.getScoreboard().addPlayerTeam("sk_"+UUID.randomUUID().toString().substring(0,8));
        owner.getScoreboard().addPlayerToTeam(owner.getScoreboardName(),team);owner.getScoreboard().addPlayerToTeam(friend.getScoreboardName(),team);
        var wall=new BarricadeEntity(ModRegistry.BARRICADE.get(),h.getLevel());wall.owner=owner.getUUID();wall.setPos(owner.position().add(0,0,4));wall.setYRot(0);h.getLevel().addFreshEntity(wall);
        try{
            float wallBefore=wall.health(),enemyBefore=enemy.getHealth(),friendBefore=friend.getHealth();
            var first=launch(owner,enemy,4220332374L,101);for(int i=0;i<12&&!first.isRemoved();i++)first.tick();
            check(wall.health()<wallBefore&&enemy.getHealth()==enemyBefore,"real shield sweep must hit barrier before enemy");
            wall.discard();var second=launch(owner,enemy,4220332374L,102);for(int i=0;i<12&&!second.isRemoved();i++)second.tick();
            check(enemy.getHealth()<enemyBefore,"positive control: removing barrier permits a shield hit");
            check(friend.getHealth()==friendBefore,"allied body is never damaged or selected as rebound target");
            check(SourcePerkBridge.overshieldAmount(owner)>0,"accepted enemy hit grants source-described overshield");
        }finally{NativeMeleeGameplay.clear(owner);SourcePerkBridge.clear(owner);owner.getScoreboard().removePlayerTeam(team);owner.discard();wall.discard();enemy.discard();friend.discard();}
        h.succeed();
    }
    @GameTest(template="empty") public static void recoverableHammerCannotRefundTwice(GameTestHelper h){
        var owner=player(h,GuardianClass.TITAN,GuardianElement.SOLAR);owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),600);
        var landing=BlockPos.containing(owner.position().add(0,1,2));h.getLevel().setBlockAndUpdate(landing,Blocks.STONE.defaultBlockState());
        var p=NativeMeleeGameplay.profile(852252789L);
        var hammer=GuardianSkillProjectileEntity.spawn(owner,p.inventoryHash(),owner.position().add(0,1.1,0),new Vec3(0,0,1),p.payload(),103);
        try{
            for(int i=0;i<5&&hammer.getDeltaMovement().z>0;i++)hammer.tick();
            check(hammer.isAlive()&&hammer.getDeltaMovement().z<0,"wall reflects the same recoverable hammer");
            check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==600,"contact alone cannot refund");
            owner.setPos(hammer.position().add(0,-1,0));
            for(int i=0;i<6&&!hammer.isRemoved();i++){
                owner.setPos(hammer.position().add(0,-1,0));hammer.tick();
            }
            int after=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());check(hammer.isRemoved()&&after<600,"owner pickup refunds configured melee energy");
            // Re-ticking a removed transport must not mint another refund.
            hammer.tick();check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==after,"one physical hammer can be picked up only once");
        }finally{NativeMeleeGameplay.clear(owner);owner.discard();hammer.discard();h.getLevel().setBlockAndUpdate(landing,Blocks.AIR.defaultBlockState());}
        h.succeed();
    }
    @GameTest(template="empty") public static void clearingOneSkillOwnerKeepsLegacyFreezeAndAnotherOwner(GameTestHelper h){
        var first=player(h,GuardianClass.WARLOCK,GuardianElement.STASIS);
        var second=player(h,GuardianClass.WARLOCK,GuardianElement.STASIS);
        var target=target(h,first.position().add(0,0,3));
        try{
            SkillElementCombat.freeze(first,target,60);SkillElementCombat.freeze(second,target,40);
            SkillElementCombat.slow(first,target,50);SkillElementCombat.slow(second,target,30);
            check(StasisCrystalCombat.frozen(target)&&StasisStatusEffects.slowed(target),"skill states expose existing Stasis keyword identities");
            SkillElementCombat.clear(first);check(StasisCrystalCombat.frozen(target)&&StasisStatusEffects.slowed(target),"clearing one owner keeps another owner's active state");
            SkillElementCombat.clear(second);check(!StasisCrystalCombat.frozen(target)&&!StasisStatusEffects.slowed(target),"last skill owner clears its own movement effects");
            StasisCrystalCombat.freeze(target,80);SkillElementCombat.freeze(first,target,60);SkillElementCombat.clear(first);
            check(StasisCrystalCombat.frozen(target),"legacy weapon freeze is not removed by skill-owner cleanup");
            check(StasisCrystalCombat.breakFreeze(target)&&!StasisCrystalCombat.frozen(target),"accepted shatter can consume tracked Stasis freeze");
            target.setTicksFrozen(200);check(!StasisCrystalCombat.breakFreeze(target),"powder-snow freezing alone is never a Stasis shatter binding");
        }finally{SkillElementCombat.clear(first);SkillElementCombat.clear(second);target.discard();first.discard();second.discard();}
        h.succeed();
    }
    @GameTest(template="empty") public static void cleanupDiscardsFlightWithoutLateDamageOrStatus(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,GuardianElement.SOLAR);var target=target(h,owner.position().add(0,0,5));
        var projectile=launch(owner,target,1470370539L,104);float before=target.getHealth();
        try{
            SkillElementCombat.scorch(owner,target,20,ArmorStat.MELEE);check(new SourcePerkBridge().scorched(target),"shared consumers recognize independent skill scorch");
            NativeMeleeGameplay.clear(owner);check(projectile.isRemoved()&&!new SourcePerkBridge().scorched(target),"cleanup removes in-flight skill and attributed status");
            projectile.tick();check(target.getHealth()==before,"cleanup must never detonate a discarded projectile");
            var wrongClass=launch(owner,target,1470370539L,105);
            owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.SOLAR));
            wrongClass.tick();check(wrongClass.isRemoved()&&target.getHealth()==before,"same-element class switch must invalidate an already released old-class projectile");
        }finally{NativeMeleeGameplay.clear(owner);target.discard();owner.discard();}
        h.succeed();
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,GuardianElement element){
        var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SkillBoundary")){
            @Override public boolean hasDisconnected(){return false;}
        };
        player.setGameMode(GameType.SURVIVAL);player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,10,1))));
        player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        player.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,element));h.getLevel().addNewPlayer(player);return player;
    }
    private static LivingEntity target(GameTestHelper h,Vec3 pos){
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(pos);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);h.getLevel().addFreshEntity(target);return target;
    }
    private static GuardianSkillProjectileEntity launch(ServerPlayer owner,LivingEntity target,long hash,long identity){
        var profile=NativeMeleeGameplay.profile(hash);var direction=target.getBoundingBox().getCenter().subtract(owner.getEyePosition()).normalize();
        var projectile=GuardianSkillProjectileEntity.spawn(owner,hash,owner.getEyePosition().add(direction.scale(.35)),direction.scale(profile.speed()),profile.payload(),identity);
        check(projectile!=null,"positive control: server projectile exists");return projectile;
    }
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private NativeMeleeGameplayTests(){}
}
