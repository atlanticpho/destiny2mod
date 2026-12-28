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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual accepted server casts, payment, clocks, collision and lifecycle.
 * Native pose/VFX/audio and real-client visual acceptance are separate gates. */
@GameTestHolder("destiny2mod_hunter_solar") @PrefixGameTestTemplate(false)
public final class NativeHunterSolarSuperTests {
    private static final long MARKSMAN=375052468L,DEADSHOT=375052469L,BLADE=375052471L;
    @GameTest(template="empty",timeoutTicks=25)
    public static void unboundSpendAndUnpaidReleaseCannotCreateSolarSupers(GameTestHelper h){
        var owner=player(h,70);
        try{
            for(long hash:new long[]{MARKSMAN,DEADSHOT,BLADE}){
                configure(owner,hash);owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
                if(hash==BLADE){NativeSuperGameplay.spend(owner,NativeSuperGameplay.profile(hash));NativeSuperGameplay.release(owner,hash,7001);}
                else{NativeRoamingSupers.spend(owner,NativeRoamingSupers.profile(hash));NativeRoamingSupers.release(owner,hash,7001);}
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE,"unallocated cast cannot spend charge "+hash);
                check(!NativeRoamingSupers.owns(owner)&&projectiles(owner).isEmpty(),"unpaid/unallocated callback creates no gameplay "+hash);
                NativeMeleeAnimations.requestPreview(owner,NativeSuperAnimations.selected(owner));
                var packet=cast(owner);check(packet!=null,"real preview presentation exists");
                if(hash==BLADE)NativeSuperGameplay.release(owner,hash,packet.instance());else NativeRoamingSupers.release(owner,hash,packet.instance());
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE&&!NativeRoamingSupers.owns(owner)&&projectiles(owner).isEmpty(),"preview remains unpaid "+hash);
                GuardianAbilities.cancel(owner);
            }
            h.succeed();
        }finally{cleanup(owner);}
    }
    @GameTest(template="empty",timeoutTicks=35)
    public static void bothGoldenBranchesBindOnePaymentToActualScheduledCast(GameTestHelper h){
        var marksman=player(h,85);var deadshot=player(h,90);var owners=List.of(marksman,deadshot);
        try{
            start(marksman,MARKSMAN);start(deadshot,DEADSHOT);
            var first=cast(marksman);var second=cast(deadshot);
            for(var owner:owners){var p=NativeRoamingSupers.profile(NativeSuperAnimations.selected(owner).inventoryHash());
                owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
                NativeMeleeAnimations.requestAction(owner,NativeSuperAnimations.selected(owner));NativeRoamingSupers.spend(owner,p);
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE,"duplicate accepted-input/spend cannot pay twice");
                NativeRoamingSupers.release(owner,p.inventoryHash(),cast(owner).instance());
                check(!NativeRoamingSupers.owns(owner),"early release of exact paid identity is rejected");
            }
            check(cast(marksman)==first&&cast(deadshot)==second,"repeated input preserves both original packet objects");
            h.runAfterDelay(9,()->{try{
                var a=NativeRoamingSupers.trackingState(marksman);var b=NativeRoamingSupers.trackingState(deadshot);
                check(a!=null&&a.castIdentity()==first.instance()&&a.ammo()==3,"Marksman releases three rounds on the paid action");
                check(b!=null&&b.castIdentity()==second.instance()&&b.ammo()==6,"Deadshot releases six rounds on the paid action");
                NativeRoamingSupers.release(marksman,MARKSMAN,first.instance());
                check(NativeRoamingSupers.trackingState(marksman).eventId()==a.eventId(),"duplicate release cannot replace a live form");
                h.succeed();
            }finally{owners.forEach(NativeHunterSolarSuperTests::cleanup);}});
        }catch(Throwable ex){owners.forEach(NativeHunterSolarSuperTests::cleanup);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void allThreeCancelledWindupsRejectTheirOldPaidCallbacks(GameTestHelper h){
        var marksman=player(h,105);var deadshot=player(h,110);var blade=player(h,115);var owners=List.of(marksman,deadshot,blade);
        try{
            start(marksman,MARKSMAN);start(deadshot,DEADSHOT);start(blade,BLADE);
            var ids=owners.stream().map(owner->cast(owner).instance()).toList();
            for(var owner:owners){NativeMeleeAnimations.cancel(owner);check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"cancelled paid windup has no refund");}
            h.runAfterDelay(15,()->{try{
                for(int i=0;i<owners.size();i++){var owner=owners.get(i);long hash=NativeSuperAnimations.selected(owner).inventoryHash();
                    if(hash==BLADE)NativeSuperGameplay.release(owner,hash,ids.get(i));else NativeRoamingSupers.release(owner,hash,ids.get(i));
                    check(!NativeRoamingSupers.owns(owner)&&projectiles(owner).isEmpty(),"cancelled windup cannot release later "+hash);
                }h.succeed();
            }finally{owners.forEach(NativeHunterSolarSuperTests::cleanup);}});
        }catch(Throwable ex){owners.forEach(NativeHunterSolarSuperTests::cleanup);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void selectedBranchChangeInvalidatesPaidGoldenWindup(GameTestHelper h){
        var owner=player(h,125);
        try{
            start(owner,MARKSMAN);long identity=cast(owner).instance();configureSelection(owner,DEADSHOT);
            h.runAfterDelay(10,()->{try{
                NativeRoamingSupers.release(owner,MARKSMAN,identity);NativeRoamingSupers.release(owner,DEADSHOT,identity);
                check(!NativeRoamingSupers.owns(owner),"changing the selected branch invalidates both old and forged replacement callbacks");
                check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"selection invalidation cannot restore spent charge");h.succeed();
            }finally{cleanup(owner);}});
        }catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void actualDeathRetiresEverySolarHunterPaidWindup(GameTestHelper h){
        var marksman=player(h,200);var deadshot=player(h,205);var blade=player(h,210);var owners=List.of(marksman,deadshot,blade);
        try{
            start(marksman,MARKSMAN);start(deadshot,DEADSHOT);start(blade,BLADE);
            var identities=owners.stream().map(owner->cast(owner).instance()).toList();
            for(var owner:owners){check(owner.hurt(owner.damageSources().genericKill(),Float.MAX_VALUE),"real lethal damage is accepted");check(!owner.isAlive(),"positive death lifecycle control");}
            h.runAfterDelay(15,()->{try{
                for(int i=0;i<owners.size();i++){var owner=owners.get(i);long hash=NativeSuperAnimations.selected(owner).inventoryHash();
                    if(hash==BLADE)NativeSuperGameplay.release(owner,hash,identities.get(i));else NativeRoamingSupers.release(owner,hash,identities.get(i));
                    check(!NativeRoamingSupers.owns(owner)&&projectiles(owner).isEmpty()&&!NativeHunterSuperAuthority.pending(owner),"actual death retires paid authority and all late callbacks "+hash);
                }h.succeed();
            }finally{owners.forEach(NativeHunterSolarSuperTests::cleanup);}});
        }catch(Throwable ex){owners.forEach(NativeHunterSolarSuperTests::cleanup);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void goldenMovementBelongsToReleasedCastAndClearsImmediately(GameTestHelper h){
        var owner=player(h,220);double speed=owner.getAttributeValue(Attributes.MOVEMENT_SPEED),jump=owner.getAttributeValue(Attributes.JUMP_STRENGTH);
        try{start(owner,MARKSMAN);
            check(owner.getAttributeValue(Attributes.MOVEMENT_SPEED)==speed&&owner.getAttributeValue(Attributes.JUMP_STRENGTH)==jump,"unreleased Golden windup has no movement grant");
            h.runAfterDelay(9,()->{try{
                check(owner.getAttributeValue(Attributes.MOVEMENT_SPEED)>speed&&owner.getAttributeValue(Attributes.JUMP_STRENGTH)>jump,"released paid Golden cast grants configured movement attributes");
                check(NativeHunterSuperMovement.airJumpVelocity(owner,.52)>.52,"the existing air jump consumes the same released movement grant");
                NativeRoamingSupers.clear(owner);
                check(owner.getAttributeValue(Attributes.MOVEMENT_SPEED)==speed&&owner.getAttributeValue(Attributes.JUMP_STRENGTH)==jump&&NativeHunterSuperMovement.airJumpVelocity(owner,.52)==.52,"clear immediately retires both attributes and air-jump scale");h.succeed();
            }finally{cleanup(owner);}});
        }catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=135)
    public static void goldenWallCooldownAndExplicitCancelUseActualAcceptedCast(GameTestHelper h){
        var owner=player(h,135);var target=target(h,owner.position().add(0,0,6));aim(owner,target.getBoundingBox().getCenter());
        var wall=BlockPos.containing(owner.position().add(0,0,3));
        h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());h.getLevel().setBlockAndUpdate(wall.above(),Blocks.STONE.defaultBlockState());
        Runnable finish=()->{h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());h.getLevel().setBlockAndUpdate(wall.above(),Blocks.AIR.defaultBlockState());cleanup(owner);target.discard();};
        try{start(owner,MARKSMAN);
            long ready=readyDelay(owner);
            long firstShot=owner.level().getGameTime()+ready-1;
            h.runAfterDelay(ready-6,()->{
                try{
                    check(owner.level().getGameTime()<firstShot&&cast(owner)!=null&&cast(owner).action()==NativeHunterGoldenActions.READY,
                        "early input is exercised during the active draw");
                    NativeRoamingSupers.request(owner,5);
                    check(NativeRoamingSupers.trackingState(owner).ammo()==3,"input while drawing preserves the first available shot");
                    // Interrupted presentation must not unlock the paid cast's first shot.
                    NativeHunterGoldenActions.clear(owner);
                    NativeRoamingSupers.request(owner,5);
                    check(NativeRoamingSupers.trackingState(owner).ammo()==3,"clearing the draw action must not bypass first-shot timing");
                }catch(Throwable ex){finish.run();throw ex;}
            });
            h.runAfterDelay(ready,()->{try{
            float health=target.getHealth();NativeRoamingSupers.request(owner,5);int ammo=NativeRoamingSupers.trackingState(owner).ammo();
            check(health==target.getHealth()&&ammo==2,"a real collider wall stops damage while the shot consumes one round");
            NativeRoamingSupers.request(owner,5);check(NativeRoamingSupers.trackingState(owner).ammo()==ammo,"same-tick primary repeat consumes no second round");
            h.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());h.getLevel().setBlockAndUpdate(wall.above(),Blocks.AIR.defaultBlockState());
            h.runAfterDelay(13,()->{try{
                NativeRoamingSupers.request(owner,5);check(target.getHealth()<health,"after cooldown the exposed enemy takes actual damage");
                NativeRoamingSupers.request(owner,3);float after=target.getHealth();
                check(!NativeRoamingSupers.owns(owner)&&!NativeRoamingSupers.request(owner,5),"explicit cancel retires replacement controls");
                h.runAfterDelay(5,()->{try{check(target.getHealth()==after,"cancelled form has no later hit");h.succeed();}finally{finish.run();}});
            }catch(Throwable ex){finish.run();throw ex;}});
        }catch(Throwable ex){finish.run();throw ex;}});}catch(Throwable ex){finish.run();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=115)
    public static void deadshotFinalBlowRefundsOneRoundAndExtendsRemainingBudget(GameTestHelper h){
        var owner=player(h,145);var target=target(h,owner.position().add(0,0,5));target.setHealth(1);aim(owner,target.getBoundingBox().getCenter());
        try{start(owner,DEADSHOT);h.runAfterDelay(readyDelay(owner),()->{try{
            int remaining=NativeRoamingSupers.trackingState(owner).remainingTicks();NativeRoamingSupers.request(owner,5);
            var state=NativeRoamingSupers.trackingState(owner);check(!target.isAlive()&&state.ammo()==6,"one real final blow refunds exactly the consumed round");
            check(state.remainingTicks()>remaining&&state.remainingTicks()<=remaining+20,"real final blow extends the configured MC budget once");
            NativeRoamingSupers.request(owner,5);check(NativeRoamingSupers.trackingState(owner).ammo()==6,"same tick cannot mint a second refund");h.succeed();
        }finally{cleanup(owner);target.discard();}});}catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=160)
    public static void finalMarksmanRoundRetainsItsOwnAuthoredShotTail(GameTestHelper h){
        var owner=player(h,230);
        try{start(owner,MARKSMAN);h.runAfterDelay(readyDelay(owner),()->{try{
            drain(h,owner,3,()->{
                var last=cast(owner);long until=NativeHunterGoldenActions.shotEnd(owner,NativeRoamingSupers.trackingState(owner).castIdentity());
                check(last!=null&&last.action()==NativeHunterGoldenActions.FIRE&&last.duration()>2,"last actual accepted shot owns its original recoil action");
                long authoredTail=Math.max(last.duration(),16); // TP12 and actual FP80A8A57725frames/16ticks keep independent clocks.
                check(until==last.start()+authoredTail&&NativeRoamingSupers.trackingState(owner).remainingTicks()>=authoredTail,"zero rounds retain both original TP and FP final-shot tails");
                NativeRoamingSupers.request(owner,5);check(cast(owner)==last,"empty-ammo repeat cannot allocate another shot");
                h.runAfterDelay(2,()->{try{
                    check(NativeRoamingSupers.owns(owner)&&cast(owner)==last,"the old two-tick exhaustion point cannot truncate the final shot");
                    h.runAfterDelay(authoredTail-1,()->{try{check(!NativeRoamingSupers.owns(owner)&&cast(owner)!=last,"authored final-shot end retires the form and its exact action");h.succeed();}finally{cleanup(owner);}});
                }catch(Throwable ex){cleanup(owner);throw ex;}});
            });
        }catch(Throwable ex){cleanup(owner);throw ex;}});}catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=155)
    public static void marksmanPaidPrecisionPenetrationEmitsOneOrbPerShot(GameTestHelper h){
        var owner=player(h,155);var first=target(h,owner.position().add(0,-.9,3));var second=target(h,owner.position().add(0,-.9,6));var body=target(h,owner.position().add(5,0,4));
        Runnable finish=()->{cleanup(owner);first.discard();second.discard();body.discard();orbs(owner).forEach(Entity::discard);};
        try{start(owner,MARKSMAN);h.runAfterDelay(readyDelay(owner),()->{try{
            owner.setYRot(0);owner.setXRot(0);float a=first.getHealth(),b=second.getHealth();NativeRoamingSupers.request(owner,5);
            check(first.getHealth()<a&&second.getHealth()<b,"actual Marksman ray penetrates two precise hits");
            check(orbs(owner).size()==1,"one penetrating paid shot emits exactly one precision orb");
            int ammo=NativeRoamingSupers.trackingState(owner).ammo();NativeRoamingSupers.request(owner,5);
            check(orbs(owner).size()==1&&NativeRoamingSupers.trackingState(owner).ammo()==ammo,"primary repeat cannot duplicate an orb");
            h.runAfterDelay(13,()->{try{
                first.setHealth(1);first.invulnerableTime=0;second.invulnerableTime=0;NativeRoamingSupers.request(owner,5);
                check(!first.isAlive()&&orbs(owner).size()==2,"final-blow and precision-hit callbacks share one orb for this shot");
                h.runAfterDelay(13,()->{try{
                    aim(owner,body.getBoundingBox().getCenter());NativeRoamingSupers.request(owner,5);
                    check(body.getHealth()<1000&&orbs(owner).size()==2,"a paid body hit deals damage without a precision orb");
                    NativeRoamingSupers.clear(owner);NativeRoamingSupers.request(owner,5);check(orbs(owner).size()==2,"cancelled form emits no later orb");h.succeed();
                }finally{finish.run();}});
            }catch(Throwable ex){finish.run();throw ex;}});
        }catch(Throwable ex){finish.run();throw ex;}});}catch(Throwable ex){finish.run();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=45)
    public static void bladeTwoFansOwnTwelveIndependentCollisionsAndDuplicateCallbacksAreIgnored(GameTestHelper h){
        var owner=player(h,170);var target=target(h,owner.position().add(6,0,0));aim(owner,owner.getEyePosition().add(0,0,30));
        var first=new ArrayList<GuardianSkillProjectileEntity>();
        try{start(owner,BLADE);var paid=cast(owner);h.runAfterDelay(13,()->{try{
            first.addAll(projectiles(owner));check(first.size()==6,"scheduled first fan creates six real distinct server transports");
            check(first.stream().allMatch(p->p.castIdentity()==paid.instance()),"all first-fan transports carry the paid action identity");
            NativeSuperGameplay.release(owner,BLADE,paid.instance());check(projectiles(owner).size()==6,"duplicate release cannot create another fan");
            h.runAfterDelay(4,()->{try{
                var knives=projectiles(owner);check(knives.size()==12&&knives.containsAll(first),"scheduled second fan adds six new transports to the same cast");
                check(new HashSet<>(knives).size()==12,"all twelve projectile objects are distinct");
                float before=target.getHealth();
                // A controlled target position feeds every real swept transport through the same collider.
                // No direct health or impact callback supplies the positive damage control.
                for(var knife:knives){knife.setPos(target.getBoundingBox().getCenter().subtract(knife.launchDirection()));knife.tick();}
                check(knives.stream().allMatch(Entity::isRemoved),"all twelve actual transport sweeps collide and retire");
                var profile=NativeSuperGameplay.profile(BLADE);float expected=12*profile.damage()*ArmorStatRules.damage(ArmorStat.SUPER,ArmorEffects.value(owner,ArmorStat.SUPER));
                check(before-target.getHealth()>=expected-.01f,"each knife commits its configured burst despite vanilla shared hurt cooldown");
                float after=target.getHealth();NativeSuperGameplay.impact(knives.getFirst(),target,knives.getFirst().position());
                check(target.getHealth()==after,"duplicate consumed projectile callback cannot damage twice");
                check(!target.hurt(owner.damageSources().playerAttack(owner),1),"ordinary damage still respects vanilla invulnerability");
                NativeSuperGameplay.clear(owner);NativeSuperGameplay.impact(knives.getLast(),target,knives.getLast().position());
                check(target.getHealth()==after,"retired cast rejects a late collision");h.succeed();
            }finally{cleanup(owner);target.discard();}});
        }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}});}catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void bladeExplicitLifecycleCancelRemovesFlightAndSuppressesSecondFan(GameTestHelper h){
        var owner=player(h,185);var target=target(h,owner.position().add(6,0,0));aim(owner,owner.getEyePosition().add(0,0,30));
        try{start(owner,BLADE);h.runAfterDelay(13,()->{try{
            check(projectiles(owner).size()==6,"first fan exists before cancellation");var old=List.copyOf(projectiles(owner));float health=target.getHealth();
            GuardianAbilities.cancel(owner);check(projectiles(owner).isEmpty(),"lifecycle cancellation discards first-fan flight");
            old.forEach(p->NativeSuperGameplay.impact(p,target,target.position()));
            h.runAfterDelay(7,()->{try{check(projectiles(owner).isEmpty()&&target.getHealth()==health,"cancelled cast cannot launch its second fan or deal late damage");h.succeed();}finally{cleanup(owner);target.discard();}});
        }catch(Throwable ex){cleanup(owner);target.discard();throw ex;}});}catch(Throwable ex){cleanup(owner);target.discard();throw ex;}
    }
    private static ServerPlayer player(GameTestHelper h,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"HunterSolar")){
            @Override public boolean hasDisconnected(){return false;}
            @Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source){return false;}
        };
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.SOLAR));h.getLevel().addNewPlayer(owner);
        pump(h,owner);return owner;
    }
    /** FakePlayer does not publish PlayerTickEvent; feed this production handler
     * on actual GameTest server ticks, without advancing or editing world time. */
    static void pump(GameTestHelper h,ServerPlayer owner){h.runAfterDelay(1,()->{
        if(owner.isRemoved())return;
        var tick=new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(owner);
        NativeMeleeAnimations.tick(tick);
        NativeHunterGoldenActions.tick(tick);
        pump(h,owner);
    });}
    private static void configure(ServerPlayer owner,long hash){GuardianAbilities.cancel(owner);configureSelection(owner,hash);}
    private static void configureSelection(ServerPlayer owner,long hash){var options=NativeSuperAnimations.options(GuardianClass.HUNTER,GuardianElement.SOLAR);
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash){NativeSuperAnimations.select(owner,i);check(NativeSuperAnimations.selected(owner).inventoryHash()==hash,"selected exact Solar Hunter branch");return;}
        throw new GameTestAssertException("Missing Solar Hunter super "+hash);
    }
    private static void start(ServerPlayer owner,long hash){configure(owner,hash);owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        NativeMeleeAnimations.requestAction(owner,NativeSuperAnimations.selected(owner));check(cast(owner)!=null,"normal kernel accepted selected action "+hash);
        check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"normal kernel paid one full charge "+hash);
    }
    private static com.atlanticpho.destiny2mod.network.GuardianActionPacket cast(ServerPlayer owner){return GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);}
    static long readyDelay(ServerPlayer owner){
        var activation=cast(owner);
        return activation.start()+activation.duration()+NativeSequenceAnimations.action(NativeHunterGoldenActions.READY).duration()
            -owner.level().getGameTime()+1;
    }
    private static void drain(GameTestHelper h,ServerPlayer owner,int left,Runnable done){
        var before=NativeRoamingSupers.trackingState(owner);check(before!=null&&before.ammo()==left,"expected live ammunition before paid shot");
        NativeRoamingSupers.request(owner,5);check(NativeRoamingSupers.trackingState(owner).ammo()==left-1,"one accepted source shot consumes exactly one round");
        if(left==1)done.run();else h.runAfterDelay(NativeRoamingSupers.profile(before.inventoryHash()).primaryCooldown()+1,()->{try{drain(h,owner,left-1,done);}catch(Throwable ex){cleanup(owner);throw ex;}});
    }
    private static LivingEntity target(GameTestHelper h,Vec3 at){var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(at);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);h.getLevel().addFreshEntity(target);return target;}
    private static void aim(ServerPlayer owner,Vec3 at){var d=at.subtract(owner.getEyePosition());owner.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));owner.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer owner){var out=new ArrayList<GuardianSkillProjectileEntity>();for(var entity:owner.serverLevel().getAllEntities())
        if(entity instanceof GuardianSkillProjectileEntity p&&p.getOwner()==owner&&!p.isRemoved()&&p.payload()!=null&&p.payload().kind().equals("super"))out.add(p);return out;}
    private static List<OrbOfPower> orbs(ServerPlayer owner){return owner.serverLevel().getEntitiesOfClass(OrbOfPower.class,owner.getBoundingBox().inflate(90),orb->owner.getUUID().equals(orb.creator())&&!orb.isRemoved());}
    private static void cleanup(ServerPlayer owner){GuardianAbilities.cancel(owner);SkillElementCombat.clear(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean yes,String text){if(!yes)throw new GameTestAssertException(text);}
    private NativeHunterSolarSuperTests(){}
}
