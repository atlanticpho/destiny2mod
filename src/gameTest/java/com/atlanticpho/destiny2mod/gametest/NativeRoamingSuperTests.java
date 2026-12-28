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
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.gametest.*;

/** Real server adapters, collider rays, projectile impacts and source cleanup.
 * No source animation, mesh, VFX or multiplayer rendering acceptance is claimed. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class NativeRoamingSuperTests {
    @GameTest(template="empty",timeoutTicks=30)
    public static void twelveOtherCatalogSupersRequirePaidReservationAndReleaseOnce(GameTestHelper h){
        var owner=player(h,70);var floor=BlockPos.containing(owner.position()).below();h.getLevel().setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
        try{
            check(NativeRoamingSupers.profiles().size()==14,"all fourteen requested catalog supers have profiles");
            for(var p:NativeRoamingSupers.profiles()){
                // Solar Hunter cases now require real allocated actions and server release ticks.
                // NativeHunterSolarSuperTests exercises both Golden branches through that kernel.
                if(NativeHunterSuperAuthority.owns(p.inventoryHash()))continue;
                configure(owner,p.inventoryHash());owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE-1);
                check(!NativeRoamingSupers.ready(owner,p),"undercharged "+p.behaviour()+" rejected");
                long id=actionIdentity(owner);
                NativeRoamingSupers.release(owner,p.inventoryHash(),id);check(!NativeRoamingSupers.owns(owner),"unpaid/preview release cannot create "+p.behaviour());
                owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);check(NativeRoamingSupers.ready(owner,p),"normal ready "+p.behaviour());
                NativeRoamingSupers.spend(owner,p);NativeRoamingSupers.spend(owner,p);
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"one full charge spent "+p.behaviour());
                NativeRoamingSupers.release(owner,p.inventoryHash(),id);var first=NativeRoamingSupers.trackingState(owner);
                check(first!=null&&first.inventoryHash()==p.inventoryHash(),"normal released state for "+p.behaviour());
                NativeRoamingSupers.release(owner,p.inventoryHash(),id);check(NativeRoamingSupers.trackingState(owner).eventId()==first.eventId(),"duplicate release is idempotent "+p.behaviour());
                NativeRoamingSupers.clear(owner);check(!NativeRoamingSupers.owns(owner)&&NativeRoamingSupers.trackingState(owner)==null,"explicit cleanup "+p.behaviour());
                check(owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0,"cleanup clears active budget "+p.behaviour());
                id=actionIdentity(owner);
                owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);NativeRoamingSupers.spend(owner,p);NativeRoamingSupers.cancelPending(owner);
                NativeRoamingSupers.release(owner,p.inventoryHash(),id);check(!NativeRoamingSupers.owns(owner),"canceled windup cannot late-release "+p.behaviour());
            }
            h.succeed();
        }finally{h.getLevel().setBlockAndUpdate(floor,Blocks.AIR.defaultBlockState());cleanup(owner);}
    }
    @GameTest(template="empty",timeoutTicks=135)
    public static void goldenGunRealWallStopsDamageAndRepeatedInputCannotSpendTwice(GameTestHelper h){
        NativeHunterSolarSuperTests.goldenWallCooldownAndExplicitCancelUseActualAcceptedCast(h);
    }
    @GameTest(template="empty",timeoutTicks=50)
    public static void winterActualProjectileFreezesThenSecondaryShattersAndCleanupRemovesFlight(GameTestHelper h){
        var owner=player(h,110);configure(owner,3683904166L);var target=target(h,owner.position().add(0,0,4));aim(owner,target.getBoundingBox().getCenter());
        try{
            activate(owner,3683904166L);NativeRoamingSupers.request(owner,5);
            check(projectiles(owner).isEmpty(),"Winter charges before the first pair");
            h.runAfterDelay(3,()->{
                try{
                    var pair=projectiles(owner);
                    check(pair.size()==2&&pair.stream().filter(GuardianSkillProjectileEntity::wrathVoice).count()==1,
                            "First Winter pair owns a single flight loop, got "+pair.size());
                    for(var projectile:pair)for(int tick=0;tick<12&&!projectile.isRemoved();tick++)projectile.tick();
                    check(StasisCrystalCombat.frozen(target),"actual flight/collision freezes an enemy");
                }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
            });
            h.runAfterDelay(6,()->{
                try{
                    var pair=projectiles(owner);
                    check(pair.size()==2&&pair.stream().filter(GuardianSkillProjectileEntity::wrathVoice).count()==1,
                            "Delayed Winter pair owns a single flight loop, got "+pair.size());
                }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
            });
            h.runAfterDelay(12,()->{
                try{
                    float health=target.getHealth();NativeRoamingSupers.request(owner,6);
                    check(target.getHealth()<health&&!StasisCrystalCombat.frozen(target),"secondary damages and consumes tracked Stasis freeze");
                    NativeRoamingSupers.request(owner,5);
                    h.runAfterDelay(3,()->{
                        try{
                            check(projectiles(owner).size()==2,"positive cleanup control: another live pair exists");
                            NativeRoamingSupers.clear(owner);check(projectiles(owner).isEmpty(),"cancel removes every owned roaming projectile");
                            float after=target.getHealth();
                            h.runAfterDelay(15,()->{try{
                                check(projectiles(owner).isEmpty()&&target.getHealth()==after,"cancel suppresses delayed pair and late damage");
                                h.succeed();
                            }finally{cleanup(owner);target.discard();}});
                        }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
                    });
                }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
            });
        }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=55)
    public static void wellRealHealingAndSourceChangeRemoveFieldAndImmunity(GameTestHelper h){
        var owner=player(h,130);configure(owner,2274196887L);var floor=BlockPos.containing(owner.position()).below();h.getLevel().setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
        owner.setHealth(4);owner.getFoodData().setFoodLevel(0);
        try{
            activate(owner,2274196887L);check(NativeRoamingSupers.owns(owner)&&!NativeRoamingSupers.consumesWeapons(owner),"deployed Well leaves ordinary weapon controls available");
            var field=NativeRoamingSupers.trackingWell(owner);
            check(field!=null&&field.phase()==com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket.DEPLOY
                &&field.fieldEvent()==NativeRoamingSupers.trackingState(owner).eventId(),"late tracking identifies the deployed field");
            check(owner.getHealth()>4&&NativeRoamingSupers.stasisImmune(owner),"Well commits healing and a source-owned immunity query");float first=owner.getHealth();
            h.runAfterDelay(12,()->{
                try{
                    check(owner.getHealth()>first,"real server clock continues Well healing");
                    var later=NativeRoamingSupers.trackingWell(owner);
                    check(later!=null&&later.cast()==field.cast()&&later.fieldEvent()==field.fieldEvent()
                        &&later.publishedTick()>field.publishedTick(),"late tracking preserves the cast and original field event");
                    owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.VOID));
                    check(NativeRoamingSupers.trackingWell(owner)==null&&!NativeRoamingSupers.stasisImmune(owner),"element switch immediately invalidates the Well grant");float health=owner.getHealth();
                    h.runAfterDelay(16,()->{try{check(!NativeRoamingSupers.owns(owner)&&owner.getHealth()==health,"source switch clears deployed Well and stops later healing");h.succeed();}
                        finally{h.getLevel().setBlockAndUpdate(floor,Blocks.AIR.defaultBlockState());cleanup(owner);}});
                }catch(Throwable ex){h.getLevel().setBlockAndUpdate(floor,Blocks.AIR.defaultBlockState());cleanup(owner);throw ex;}
            });
        }catch(Throwable ex){h.getLevel().setBlockAndUpdate(floor,Blocks.AIR.defaultBlockState());cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void wardCrossingProtectionAndOwnerClearDoNotLeaveAnInvisibleBarrier(GameTestHelper h){
        var owner=player(h,150);configure(owner,4260353953L);var floor=BlockPos.containing(owner.position()).below();h.getLevel().setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
        var attacker=target(h,owner.position().add(0,0,8));
        try{
            activate(owner,4260353953L);var event=new LivingIncomingDamageEvent(owner,new DamageContainer(owner.damageSources().mobAttack((net.minecraft.world.entity.Mob)attacker),8));
            NativeRoamingSupers.incoming(event);check(event.getAmount()==0,"Ward blocks real incoming damage whose source crosses the dome");
            check(!NativeRoamingSupers.consumesWeapons(owner)&&owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0,"deployed Ward has no roaming weapon replacement");
            NativeRoamingSupers.clear(owner);var after=new LivingIncomingDamageEvent(owner,new DamageContainer(owner.damageSources().mobAttack((net.minecraft.world.entity.Mob)attacker),8));
            NativeRoamingSupers.incoming(after);check(after.getAmount()==8,"owner clear removes dome protection and its independent overshield pool");h.succeed();
        }finally{h.getLevel().setBlockAndUpdate(floor,Blocks.AIR.defaultBlockState());cleanup(owner);attacker.discard();}
    }
    private static ServerPlayer player(GameTestHelper h,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"RoamingSuper")){@Override public boolean hasDisconnected(){return false;}};
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));owner.setYRot(0);owner.setXRot(0);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);h.getLevel().addNewPlayer(owner);return owner;
    }
    static void configure(ServerPlayer owner,long hash){
        NativeRoamingSupers.clear(owner);var p=NativeRoamingSupers.profile(hash);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),p.kind());
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(p.kind(),p.element()));
        var options=NativeSuperAnimations.options(p.kind(),p.element());for(int n=0;n<options.size();n++)if(options.get(n).inventoryHash()==hash){
            // Arc Hunter/Warlock retain their existing super at slot0. The
            // imported list is zero-based, while the production selection is not.
            NativeSuperAnimations.select(owner,n+NativeSuperAnimations.offset(p.kind(),p.element()));
            var selected=NativeSuperAnimations.selected(owner);
            check(selected!=null&&selected.inventoryHash()==hash,"configured exact source super "+hash);
            return;
        }
        throw new GameTestAssertException("Missing configured source cast "+hash);
    }
    static long actionIdentity(ServerPlayer owner){
        var action=NativeSuperAnimations.castEntry(owner);
        return GuardianActionAuthority.begin(owner,GuardianActionAuthority.Channel.HUNTER_THROW,
            action.action(),owner.level().getGameTime(),action.duration(),0,0).instance();
    }
    private static void activate(ServerPlayer owner,long hash){long id=actionIdentity(owner);var p=NativeRoamingSupers.profile(hash);owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        check(NativeRoamingSupers.ready(owner,p),"ready positive control "+hash);NativeRoamingSupers.spend(owner,p);NativeRoamingSupers.release(owner,hash,id);check(NativeRoamingSupers.owns(owner),"released positive control "+hash);}
    private static LivingEntity target(GameTestHelper h,Vec3 at){var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(at);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);h.getLevel().addFreshEntity(target);return target;}
    private static void aim(ServerPlayer owner,Vec3 at){var d=at.subtract(owner.getEyePosition());owner.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));owner.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer owner){var out=new ArrayList<GuardianSkillProjectileEntity>();for(var e:owner.serverLevel().getAllEntities())
        if(e instanceof GuardianSkillProjectileEntity p&&p.getOwner()==owner&&!p.isRemoved()&&p.payload()!=null&&p.payload().kind().equals("super_child"))out.add(p);return out;}
    private static void cleanup(ServerPlayer owner){NativeRoamingSupers.clear(owner);GuardianAbilities.cancel(owner);SkillElementCombat.clear(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}
    private NativeRoamingSuperTests(){}
}
