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

/** Server production Cast/energy, actual flight/impact and deployed-field cleanup.
 * These tests establish no first-person, third-person or multiplayer rendering,
 * native event timing, original VFX, or complete super/aspect functionality. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class NativeSuperGameplayTests {
    private static final long VORTEX=1656118681L;
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    @GameTest(template="empty",timeoutTicks=50)
    public static void superNeedsFullChargeSpendsOnceAndCanceledWindupNeverReleases(GameTestHelper h){
        var owner=player(h,140);var entry=select(owner,VORTEX);var profile=NativeSuperGameplay.profile(VORTEX);
        try{
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE-1);
            NativeMeleeAnimations.requestAction(owner,entry);
            check(GuardianActionAuthority.tracking(owner,CHANNEL)==null&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE-1,
                "undercharged production super is rejected without action or consumption");
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);NativeMeleeAnimations.requestAction(owner,entry);
            var packet=GuardianActionAuthority.tracking(owner,CHANNEL);
            check(packet!=null&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"accepted full-charge super consumes the existing 7200-point resource");
            NativeMeleeAnimations.requestAction(owner,entry);
            check(GuardianActionAuthority.tracking(owner,CHANNEL)==packet&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,
                "same-tick repeated super request neither restarts packet nor spends again");
            NativeMeleeAnimations.cancel(owner);
        }catch(Throwable error){cleanup(owner);throw error;}
        h.runAfterDelay(profile.releaseTick()+2,()->{
            try{
                for(int i=0;i<8;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(projectiles(owner).isEmpty(),"canceled production windup has no late projectile after the configured release clock");
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE/2,"cancellation does not refund the consumed super charge");h.succeed();
            }finally{cleanup(owner);}
        });
    }
    @GameTest(template="empty",timeoutTicks=70)
    public static void superPreviewPreservesChargeAndNormalRepeatedTickReleasesOnce(GameTestHelper h){
        var owner=player(h,160);var entry=select(owner,VORTEX);var profile=NativeSuperGameplay.profile(VORTEX);
        try{
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);NativeMeleeAnimations.requestPreview(owner,entry);
            check(GuardianActionAuthority.tracking(owner,CHANNEL)!=null,"positive control: preview plays the same configured native body clip");
        }catch(Throwable error){cleanup(owner);throw error;}
        h.runAfterDelay(profile.releaseTick()+1,()->{
            try{
                for(int i=0;i<8;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE&&projectiles(owner).isEmpty(),
                    "preview crosses release time with full charge and no gameplay");
                NativeMeleeAnimations.cancel(owner);NativeMeleeAnimations.requestAction(owner,entry);
                check(GuardianActionAuthority.tracking(owner,CHANNEL)!=null&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,
                    "positive control: the following normal super cast is accepted and spends");
                h.runAfterDelay(profile.releaseTick()+1,()->{
                    try{
                        for(int i=0;i<8;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                        var active=projectiles(owner);check(active.size()==1&&active.getFirst().inventoryHash()==VORTEX&&active.getFirst().payload().kind().equals("super"),
                            "production release emits exactly one primary super projectile");
                        for(int i=0;i<8;i++)NativeMeleeAnimations.tick(new PlayerTickEvent.Post(owner));
                        check(projectiles(owner).size()==1,"repeated production release tick cannot create a second super projectile");h.succeed();
                    }finally{cleanup(owner);}
                });
            }catch(Throwable error){cleanup(owner);throw error;}
        });
    }
    @GameTest(template="empty",timeoutTicks=80)
    public static void vortexRealImpactCreatesDamageOverTimeAndCleanupStopsIt(GameTestHelper h){
        var owner=player(h,180);select(owner,VORTEX);var target=target(h,owner.position().add(0,0,6));aim(owner,target.getBoundingBox().getCenter());
        var profile=NativeSuperGameplay.profile(VORTEX);float before=target.getHealth();
        final float impactHealth;
        try{
            NativeSuperGameplay.release(owner,VORTEX,301);var first=projectiles(owner).getFirst();
            for(int i=0;i<20&&!first.isRemoved();i++)first.tick();
            check(first.isRemoved()&&target.getHealth()<before,"actual server flight collides and commits a primary Nova explosion");impactHealth=target.getHealth();
        }catch(Throwable error){cleanup(owner);target.discard();throw error;}
        h.runAfterDelay(profile.intervalTicks()+2,()->{
            try{
                check(target.getHealth()<impactHealth,"positive control: the impact-created Vortex applies later damage on the real server clock");
                NativeSuperGameplay.clear(owner);SkillElementCombat.clear(owner);float clearedHealth=target.getHealth();
                check(projectiles(owner).isEmpty(),"clear removes all owner primary and derived super transports");
                h.runAfterDelay(profile.intervalTicks()*2+2,()->{
                    try{check(target.getHealth()==clearedHealth,"cleared deployed Vortex causes no further damage");h.succeed();}
                    finally{cleanup(owner);target.discard();}
                });
            }catch(Throwable error){cleanup(owner);target.discard();throw error;}
        });
    }
    private static ServerPlayer player(GameTestHelper h,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"NativeSuper")){
            @Override public boolean hasDisconnected(){return false;}
        };
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));owner.setYRot(0);owner.setXRot(0);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.VOID));h.getLevel().addNewPlayer(owner);return owner;
    }
    private static NativeMeleeAnimations.Entry select(ServerPlayer owner,long hash){
        var entries=NativeSuperAnimations.options(GuardianClass.WARLOCK,GuardianElement.VOID);
        for(int i=0;i<entries.size();i++)if(entries.get(i).inventoryHash()==hash){NativeSuperAnimations.select(owner,i);return entries.get(i);}
        throw new GameTestAssertException("Expected configured native super "+hash);
    }
    private static LivingEntity target(GameTestHelper h,Vec3 pos){
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(pos);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);h.getLevel().addFreshEntity(target);return target;
    }
    private static void aim(ServerPlayer owner,Vec3 point){var d=point.subtract(owner.getEyePosition());owner.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));owner.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer owner){
        var result=new ArrayList<GuardianSkillProjectileEntity>();for(var entity:owner.serverLevel().getAllEntities())
            if(entity instanceof GuardianSkillProjectileEntity p&&p.getOwner()==owner&&!p.isRemoved()&&p.payload()!=null&&p.payload().kind().startsWith("super"))result.add(p);return result;
    }
    private static void cleanup(ServerPlayer owner){GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private NativeSuperGameplayTests(){}
}
