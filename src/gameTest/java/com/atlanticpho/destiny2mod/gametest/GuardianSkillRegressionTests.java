package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Server regressions; these tests do not establish original-animation or visual equivalence. */
@GameTestHolder("destiny2mod_guardian_skills")
@PrefixGameTestTemplate(false)
public final class GuardianSkillRegressionTests {
    @GameTest(template="empty")
    public static void legitimateLoadoutAndRiftCooldownSurviveSave(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER);
        GuardianSkillSelection.select(p,4,4);
        check(p.getData(ModAttachmentTypes.ARC_GRENADE.get())==4,"Hunter skip grenade is selectable");
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),900);
        var tag=new CompoundTag();p.saveWithoutId(tag);
        var restored=player(h,GuardianClass.HUNTER);restored.load(tag);
        check(restored.getData(ModAttachmentTypes.ARC_GRENADE.get())==4,"actual player save retains grenade value 4");
        check(restored.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==900,"actual player save retains legitimate 900-tick cooldown");
        GuardianAbilities.cancel(p);GuardianAbilities.cancel(restored);h.succeed();
    }
    @GameTest(template="empty")
    public static void undefinedChoicesAndSuperLoadoutChangesRejected(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),311);
        GuardianSkillSelection.select(p,3,1);
        check(ArcClassAbilities.choice(p,"melee")==0,"undefined Disorienting Blow cannot alias Combination Blow");
        GuardianSkillSelection.select(p,4,5);
        check(p.getData(ModAttachmentTypes.ARC_GRENADE.get())==0,"out-of-range grenade request rejected");
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),100);
        GuardianSkillSelection.select(p,4,4);ArcLoadout.select(p,true,4);
        check(p.getData(ModAttachmentTypes.ARC_GRENADE.get())==0,"GUI and command selections both reject switching during super");
        check(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==311,"rejected selections never refill energy");
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);GuardianAbilities.cancel(p);h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=60)
    public static void stormReleaseAndLostHeartbeatStopPendingDamage(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK);
        var target=h.spawn(EntityType.ZOMBIE,new BlockPos(2,22,4));target.setNoAi(true);target.setNoGravity(true);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);target.setHealth(1024);
        var d=target.getBoundingBox().getCenter().subtract(p.getEyePosition());
        p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));p.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),200);
        ArcClassAbilities.request(p,5);float before=target.getHealth();ArcClassAbilities.release(p,5);
        for(int i=0;i<12;i++)tick(p);
        check(target.getHealth()==before,"release before damage event cancels the pending strike");
        ArcClassAbilities.request(p,5);for(int i=0;i<4;i++)tick(p);
        check(target.getHealth()<before,"positive control: fresh held attack really damages the target");
        // Start a new attack but deliver no heartbeat or key-up. Server time must expire it.
        ArcClassAbilities.release(p,5);for(int i=0;i<12;i++)tick(p);
        ArcClassAbilities.request(p,5);float after=target.getHealth();long attackAt=p.level().getGameTime();
        // GameTest's helper clock can still be negative during initial setup;
        // wait on the same real world clock used by the server heartbeat rule.
        h.startSequence().thenWaitUntil(()->check(p.level().getGameTime()-attackAt>15,"waiting for the real heartbeat deadline"))
        .thenExecute(()->{
            for(int i=0;i<5;i++)tick(p);
            check(target.getHealth()==after,"lost heartbeat cancels before the next pending damage event");
            GuardianAbilities.cancel(p);target.discard();
        }).thenSucceed();
    }
    @GameTest(template="empty")
    public static void changedClassAndDeathClearActiveState(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),100);
        ArcClassAbilities.request(p,5);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);tick(p);
        check(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"old-class timers cannot run on the new class");
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),100);ArcClassAbilities.request(p,5);
        GuardianAbilities.death(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p,p.damageSources().generic()));
        check(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"death clears pending ability/super state immediately");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void pendingGrenadeCannotTransferToAnotherClassOrPlayerInstance(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);
        int before=grenades(p);
        ArcAbilities.request(p,AbilitySlot.GRENADE.ordinal());
        for(int i=0;i<ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(p));
        check(grenades(p)>before,"positive control: the original player's grenade release creates a server entity");
        GuardianAbilities.cancel(p);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        ArcAbilities.request(p,AbilitySlot.GRENADE.ordinal());
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);
        before=grenades(p);
        for(int i=0;i<=ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(p));
        check(grenades(p)==before&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"changing class cancels the old pending grenade before its release");
        GuardianAbilities.cancel(p);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        ArcAbilities.request(p,AbilitySlot.GRENADE.ordinal());
        var replacement=player(h,GuardianClass.TITAN,p.getUUID());
        before=grenades(replacement);
        for(int i=0;i<=ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(replacement));
        check(grenades(replacement)==before&&replacement.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"same UUID on a new player instance cannot resume the old grenade release");
        GuardianAbilities.cancel(p);GuardianAbilities.cancel(replacement);h.succeed();
    }
    @GameTest(template="empty")
    public static void titanMobilityCannotMoveAReplacementPlayer(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);p.setOnGround(true);p.setData(ModAttachmentTypes.THRUSTER.get(),true);
        ArcMobility.thrust(p,1,0);ArcMobility.tick(new PlayerTickEvent.Post(p));
        check(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0&&p.getDeltaMovement().horizontalDistanceSqr()>0,"positive control: original player's thruster produces server movement");
        var replacement=player(h,GuardianClass.TITAN,p.getUUID());replacement.setDeltaMovement(Vec3.ZERO);
        ArcMobility.tick(new PlayerTickEvent.Post(replacement));
        check(replacement.getDeltaMovement().equals(Vec3.ZERO)&&replacement.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"old thruster state cannot move a new instance with the same UUID");
        GuardianAbilities.cancel(p);GuardianAbilities.cancel(replacement);h.succeed();
    }
    @GameTest(template="empty")
    public static void titanSuperCannotResumeOnAReplacementPlayer(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN);
        double baseline=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue();
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);FistsAbilities.request(p,3);
        int energy=p.getData(ModAttachmentTypes.SUPER_ACTIVE.get());FistsAbilities.tick(new PlayerTickEvent.Post(p));
        check(energy>0&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==energy-1,"positive control: original player's super advances");
        check(p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue()>baseline,"positive control: super installs its mobility modifier");
        var replacement=player(h,GuardianClass.TITAN,p.getUUID());
        replacement.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),energy);replacement.setData(ModAttachmentTypes.ARC_BUSY.get(),energy);
        FistsAbilities.tick(new PlayerTickEvent.Post(replacement));
        check(replacement.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&replacement.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"copied attachment values cannot resume another instance's super state");
        check(Math.abs(p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue()-baseline)<1e-6,"cancellation also removes the previous owner's transient mobility modifier");
        GuardianAbilities.cancel(p);GuardianAbilities.cancel(replacement);h.succeed();
    }
    private static int grenades(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(PulseGrenadeEntity.class,p.getBoundingBox().inflate(16)).size();}
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind){
        return player(h,kind,UUID.randomUUID());
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,UUID id){
        var p=new FakePlayer(h.getLevel(),new GameProfile(id,"GuardianSkill"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setXRot(0);p.setYRot(0);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);return p;
    }
    private static void tick(ServerPlayer p){ArcClassAbilities.tick(new PlayerTickEvent.Post(p));}
    private static void check(boolean condition,String why){if(!condition)throw new GameTestAssertException(why);}
}
