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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Actual shared Cast request, world clock, projectile physics and impact.
 * All release points are configured MC adapters. No source event, FP view,
 * original VFX or real multiplayer rendering is established by these tests. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class NativeSkillCastGameplayTests {
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    @GameTest(template="empty",timeoutTicks=50)
    public static void sameTickRequestSpendsOnceAndCancelPreventsLateRelease(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,GuardianElement.STASIS,40);var entry=NativeMeleeAnimations.options(GuardianClass.WARLOCK,GuardianElement.STASIS).getFirst();
        var profile=NativeMeleeGameplay.profile(entry.inventoryHash());long started=owner.level().getGameTime();
        try{
            NativeMeleeAnimations.requestAction(owner,entry);var packet=GuardianActionAuthority.tracking(owner,CHANNEL);
            check(packet!=null&&packet.action()==entry.action(),"positive control: real request begins the configured source-bound action");
            int spent=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());check(spent==profile.cooldownTicks(),"accepted real request spends exactly one configured melee charge");
            NativeMeleeAnimations.requestAction(owner,entry);
            check(GuardianActionAuthority.tracking(owner,CHANNEL)==packet&&owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==spent,"same-tick duplicate cannot restart packet identity or spend again");
            check(projectiles(owner).isEmpty(),"windup does not release immediately");NativeMeleeAnimations.cancel(owner);
        }catch(Throwable error){cleanup(owner);throw error;}
        h.runAfterDelay(profile.releaseTick()+2,()->{
            try{
                check(owner.level().getGameTime()-started>=profile.releaseTick(),"negative control really reaches the configured release time");
                for(int i=0;i<4;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(projectiles(owner).isEmpty(),"canceling the real windup prevents all late projectiles after release time");
                h.succeed();
            }finally{cleanup(owner);}
        });
    }
    @GameTest(template="empty",timeoutTicks=50)
    public static void previewSameSourceClipNeverSpendsOrReleasesGameplay(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,GuardianElement.STASIS,60);var entry=NativeMeleeAnimations.options(GuardianClass.WARLOCK,GuardianElement.STASIS).getFirst();
        var profile=NativeMeleeGameplay.profile(entry.inventoryHash());
        try{
            NativeMeleeAnimations.requestPreview(owner,entry);var packet=GuardianActionAuthority.tracking(owner,CHANNEL);
            check(packet!=null&&packet.action()==entry.action(),"preview really plays the same source-bound action");
            check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0,"preview spends no melee charge");
        }catch(Throwable error){cleanup(owner);throw error;}
        h.runAfterDelay(profile.releaseTick()+2,()->{
            try{
                for(int i=0;i<4;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0&&projectiles(owner).isEmpty(),"preview passes the real release time without gameplay or cost");h.succeed();
            }finally{cleanup(owner);}
        });
    }
    @GameTest(template="empty",timeoutTicks=50)
    public static void repeatedRealTickReleasesOnlyOnePenumbralProjectile(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,GuardianElement.STASIS,80);var entry=NativeMeleeAnimations.options(GuardianClass.WARLOCK,GuardianElement.STASIS).getFirst();
        var profile=NativeMeleeGameplay.profile(entry.inventoryHash());long started=owner.level().getGameTime();
        try{NativeMeleeAnimations.requestAction(owner,entry);check(GuardianActionAuthority.tracking(owner,CHANNEL)!=null,"positive control: real cast accepted");}
        catch(Throwable error){cleanup(owner);throw error;}
        h.runAfterDelay(profile.releaseTick()+1,()->{
            try{
                check(owner.level().getGameTime()-started>=profile.releaseTick(),"real server clock reached release");
                for(int i=0;i<8;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                var projectiles=projectiles(owner);check(projectiles.size()==1&&projectiles.getFirst().inventoryHash()==entry.inventoryHash(),"same-tick repeated production tick emits precisely one projectile");
                for(int i=0;i<8;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(projectiles(owner).size()==1,"a second repeat batch cannot duplicate the accepted release");h.succeed();
            }finally{cleanup(owner);}
        });
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void realFusionFlightImpactsAndDelayedFieldHurtsButClearDoesNotBurst(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,GuardianElement.SOLAR,100);long hash=1013086087L;
        selectGrenade(owner,hash);var target=target(h,owner.position().add(0,0,6));aim(owner,target.getBoundingBox().getCenter());
        var profile=NativeGrenadeGameplay.profile(hash);float before=target.getHealth();
        try{
            NativeGrenadeGameplay.release(owner,hash,201);var first=projectiles(owner).getFirst();
            for(int i=0;i<20&&!first.isRemoved()&&!first.isResting();i++)first.tick();
            check(first.isResting()&&!first.isRemoved()&&target.getHealth()==before,"real fusion retains its attached projectile; no damage before the paid fuse");
        }catch(Throwable error){cleanup(owner);target.discard();throw error;}
        h.runAfterDelay(profile.delayTicks()+2,()->{
            try{
                check(target.getHealth()<before&&new SourcePerkBridge().scorched(target),"positive control: actual impact-created fusion field bursts and applies skill scorch on the real server clock");
                SkillElementCombat.clear(owner);target.invulnerableTime=0;float after=target.getHealth();
                NativeGrenadeGameplay.release(owner,hash,202);var canceled=projectiles(owner).getFirst();
                for(int i=0;i<20&&!canceled.isRemoved()&&!canceled.isResting();i++)canceled.tick();
                check(canceled.isResting()&&!canceled.isRemoved(),"negative control retains the actual attached fusion before cancellation");
                NativeGrenadeGameplay.clear(owner);
                h.runAfterDelay(profile.delayTicks()+2,()->{
                    try{check(target.getHealth()==after&&!new SourcePerkBridge().scorched(target),"clearing an impacted pending fusion field causes no late burst or status");h.succeed();}
                    finally{cleanup(owner);target.discard();}
                });
            }catch(Throwable error){cleanup(owner);target.discard();throw error;}
        });
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,GuardianElement element,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"NativeCast")){
            @Override public boolean hasDisconnected(){return false;}
        };
        owner.setGameMode(GameType.SURVIVAL);owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));owner.setYRot(0);owner.setXRot(0);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,element));h.getLevel().addNewPlayer(owner);return owner;
    }
    private static LivingEntity target(GameTestHelper h,Vec3 pos){
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(pos);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);h.getLevel().addFreshEntity(target);return target;
    }
    private static void aim(ServerPlayer owner,Vec3 point){var d=point.subtract(owner.getEyePosition());owner.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));owner.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static void selectGrenade(ServerPlayer owner,long hash){
        var l=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());var choices=NativeGrenadeAnimations.options(l.guardianClass(),l.element());
        for(int i=0;i<choices.size();i++)if(choices.get(i).inventoryHash()==hash){NativeGrenadeAnimations.select(owner,i);return;}
        throw new GameTestAssertException("Expected configured grenade option "+hash);
    }
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer owner){
        var result=new ArrayList<GuardianSkillProjectileEntity>();for(var entity:owner.serverLevel().getAllEntities())
            if(entity instanceof GuardianSkillProjectileEntity projectile&&projectile.getOwner()==owner&&!projectile.isRemoved())result.add(projectile);return result;
    }
    private static void cleanup(ServerPlayer owner){GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private NativeSkillCastGameplayTests(){}
}
