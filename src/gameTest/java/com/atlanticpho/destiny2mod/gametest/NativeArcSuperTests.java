package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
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

/** Real scheduled Arc casts and projectile sweeps. Native VFX/pose acceptance is separate. */
@GameTestHolder("destiny2mod_arc_integration") @PrefixGameTestTemplate(false)
public final class NativeArcSuperTests {
    /** NeoForge FakePlayer's own connection deliberately no-ops teleport.
     * Keep Minecraft's real teleport implementation and suppress only transport. */
    private static final class LocalConnection extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        LocalConnection(ServerPlayer owner){super(owner.server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),owner,
            net.minecraft.server.network.CommonListenerCookie.createInitial(owner.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void stormsEdgeRejectsUnpaidPreviewAndCancelledRelease(GameTestHelper h){
        var owner=player(h,20);try{
            var profile=NativeSuperGameplay.profile(NativeStormsEdge.INVENTORY);owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            NativeSuperGameplay.spend(owner,profile);NativeSuperGameplay.release(owner,profile.inventoryHash(),41);
            check(!NativeStormsEdge.owns(owner)&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE&&projectiles(owner).isEmpty(),"unbound calls cannot spend or launch");
            NativeMeleeAnimations.requestPreview(owner,NativeSuperAnimations.selected(owner));var preview=cast(owner);
            check(preview!=null&&!NativeStormsEdge.owns(owner),"preview has no paid session");
            NativeMeleeAnimations.cancel(owner);start(owner);var paid=cast(owner);GuardianAbilities.cancel(owner);
            NativeSuperGameplay.release(owner,profile.inventoryHash(),paid.instance());
            h.runAfterDelay(12,()->{try{check(!NativeStormsEdge.owns(owner)&&projectiles(owner).isEmpty(),"cancelled paid identity cannot release later");h.succeed();}finally{cleanup(owner);}});
        }catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=140)
    public static void stormsEdgeThreeNormalFThrowsPayOnceAndMissFuseTeleports(GameTestHelper h){
        var owner=player(h,10);owner.setXRot(-90);var origin=owner.position();
        var profile=NativeSuperGameplay.profile(NativeStormsEdge.INVENTORY);
        // A miss arrives after release + flight, then owns the configured
        // recovery lock. The former fixed 40-tick check ran inside that lock.
        int reactivationTick=profile.releaseTick()+profile.flightTicks()+NativeStormsEdge.config().arrivalLockTicks()+2;
        try{start(owner);var first=cast(owner);h.runAfterDelay(12,()->{try{
            check(projectiles(owner).size()==1,"first scheduled cast creates one actual knife");
            NativeSuperGameplay.release(owner,NativeStormsEdge.INVENTORY,first.instance());
            check(projectiles(owner).size()==1,"duplicate first release cannot create another knife");
        }catch(Throwable ex){cleanup(owner);throw ex;}});
        h.runAfterDelay(reactivationTick,()->{try{
            check(owner.getY()>origin.y+40&&owner.getY()<origin.y+65,"unhit bounded fuse teleports to actual flight endpoint");
            check(projectiles(owner).isEmpty()&&NativeStormsEdge.state(owner).ready()&&NativeStormsEdge.state(owner).throwsRemaining()==2,"first arrival exposes two legal reactivations");
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),77);GuardianAbilities.request(owner,3);var second=cast(owner);
            check(second!=null&&second.instance()!=first.instance()&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==77,"second normal F uses new identity without another payment");
            h.runAfterDelay(reactivationTick,()->{try{
                check(NativeStormsEdge.state(owner).ready()&&NativeStormsEdge.state(owner).throwsRemaining()==1,"second arrival leaves one activation");
                GuardianAbilities.request(owner,3);var third=cast(owner);
                check(third!=null&&third.instance()!=second.instance(),"third F owns a distinct action");
                h.runAfterDelay(reactivationTick,()->{try{
                    check(!NativeStormsEdge.owns(owner)&&projectiles(owner).isEmpty(),"third arrival exhausts and closes paid session");
                    GuardianAbilities.request(owner,3);check(cast(owner)==null&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==77,"fourth F cannot reuse old budget");h.succeed();
                }finally{cleanup(owner);}});
            }catch(Throwable ex){cleanup(owner);throw ex;}});
        }catch(Throwable ex){cleanup(owner);throw ex;}});}catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=45)
    public static void stormsEdgeRealCollisionMovesOwnerAndArrivalDamageCannotCrossWall(GameTestHelper h){
        var owner=player(h,40);var origin=owner.position();var target=target(h,origin.add(0,0,7));var hidden=target(h,origin.add(0,0,11));
        var wall=new ArrayList<BlockPos>();for(int x=-3;x<=3;x++)for(int y=-1;y<=5;y++){
            var at=BlockPos.containing(origin.add(x,y,9));wall.add(at);h.getLevel().setBlockAndUpdate(at,Blocks.STONE.defaultBlockState());}
        aim(owner,target.getBoundingBox().getCenter());float before=target.getHealth(),behind=hidden.getHealth();
        try{start(owner);h.runAfterDelay(20,()->{try{
            check(owner.position().distanceTo(origin)>3&&h.getLevel().noCollision(owner,owner.getBoundingBox()),"real swept contact moves player to unobstructed arrival");
            check(target.getHealth()<before&&hidden.getHealth()==behind,"arrival whirlwind damages exposed enemy but not enemy behind real wall");
            check(projectiles(owner).isEmpty(),"contact consumes actual knife");h.succeed();
        }finally{cleanup(owner);target.discard();hidden.discard();wall.forEach(at->h.getLevel().setBlockAndUpdate(at,Blocks.AIR.defaultBlockState()));}});
        }catch(Throwable ex){cleanup(owner);target.discard();hidden.discard();wall.forEach(at->h.getLevel().setBlockAndUpdate(at,Blocks.AIR.defaultBlockState()));throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=85)
    public static void stormsEdgeGroundedShoulderGolemContactArrives(GameTestHelper h){
        var owner=player(h,40);var origin=owner.position();var target=target(h,origin.add(0,0,8));var floor=new ArrayList<BlockPos>();
        for(int x=-6;x<=6;x++)for(int z=-4;z<=16;z++){var at=BlockPos.containing(origin.add(x,-1,z));floor.add(at);h.getLevel().setBlockAndUpdate(at,Blocks.STONE.defaultBlockState());}
        owner.setYRot(0);owner.setXRot(0);owner.setNoGravity(false);owner.setInvulnerable(true);NativeThirdPersonView.receive(owner,true);
        try{start(owner);h.runAfterDelay(36,()->{try{
            check(owner.position().distanceTo(origin)>3&&h.getLevel().noCollision(owner,owner.getBoundingBox()),"grounded shoulder-view knife must arrive beside its real golem contact; position="+owner.position()+", state="+NativeStormsEdge.state(owner));
            check(target.getHealth()<1000,"grounded shoulder-view arrival must damage its real contact target");
            owner.connection.teleport(origin.x,origin.y,origin.z,0,0);target.setHealth(1000);
            // Aim the same low contact directly so the new roof cannot become
            // an earlier shoulder-camera sight target before the knife flies.
            NativeThirdPersonView.receive(owner,false);aim(owner,target.position());
            for(int x=-3;x<=3;x++)for(int z=4;z<=7;z++){var at=BlockPos.containing(origin.add(x,1,z));floor.add(at);h.getLevel().setBlockAndUpdate(at,Blocks.STONE.defaultBlockState());}
            GuardianAbilities.request(owner,3);check(cast(owner)!=null,"second normal F owns the low-roof negative case");
            h.runAfterDelay(36,()->{try{
                check(owner.position().distanceTo(origin)<.01&&target.getHealth()==1000,"support correction cannot place the body through a low roof or apply failed-arrival damage");
                check(projectiles(owner).isEmpty()&&NativeStormsEdge.state(owner)!=null&&NativeStormsEdge.state(owner).ready()&&NativeStormsEdge.state(owner).throwsRemaining()==1,"blocked real contact still consumes exactly one throw");h.succeed();
            }finally{NativeThirdPersonView.receive(owner,false);cleanup(owner);target.discard();floor.forEach(at->h.getLevel().setBlockAndUpdate(at,Blocks.AIR.defaultBlockState()));}});
        }catch(Throwable ex){NativeThirdPersonView.receive(owner,false);cleanup(owner);target.discard();floor.forEach(at->h.getLevel().setBlockAndUpdate(at,Blocks.AIR.defaultBlockState()));throw ex;}});
        }catch(Throwable ex){NativeThirdPersonView.receive(owner,false);cleanup(owner);target.discard();floor.forEach(at->h.getLevel().setBlockAndUpdate(at,Blocks.AIR.defaultBlockState()));throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=230)
    public static void stormsEdgeWindowExpiryRemovesFreeReactivation(GameTestHelper h){
        var owner=player(h,15);owner.setXRot(-90);try{start(owner);
            h.runAfterDelay(NativeStormsEdge.config().windowTicks()+3,()->{try{
                check(!NativeStormsEdge.owns(owner)&&projectiles(owner).isEmpty(),"paid window expires on real server clock");
                GuardianAbilities.request(owner,3);check(cast(owner)==null,"expired zero-charge F cannot reactivate");h.succeed();
            }finally{cleanup(owner);}});
        }catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=35)
    public static void stormsEdgeChangedSelectionAndLifecycleClearRetireLiveKnives(GameTestHelper h){
        var owner=player(h,25);owner.setXRot(-90);try{start(owner);h.runAfterDelay(12,()->{try{
            var old=projectiles(owner);check(old.size()==1,"live knife before selection change");
            NativeSuperAnimations.select(owner,1); // Hunter Arc offset 1: Gathering Storm.
            h.runAfterDelay(2,()->{try{
                check(!NativeStormsEdge.owns(owner)&&old.getFirst().isRemoved(),"source branch change discards flight and reactivation budget");
                select(owner);owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);GuardianAbilities.request(owner,3);
                var pending=cast(owner);check(pending!=null,"replacement paid cast exists");GuardianAbilities.cancel(owner);
                NativeSuperGameplay.release(owner,NativeStormsEdge.INVENTORY,pending.instance());
                check(!NativeStormsEdge.owns(owner)&&projectiles(owner).isEmpty(),"common death/dimension/logout cleanup invalidates pending identity");h.succeed();
            }finally{cleanup(owner);}});
        }catch(Throwable ex){cleanup(owner);throw ex;}});}catch(Throwable ex){cleanup(owner);throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=275)
    public static void gatheringStormPaidThrowLodgesFollowsAndExpires(GameTestHelper h){
        var owner=player(h,35);
        var victim=target(h,owner.position().add(0,0,7));
        long inventory=NativeHunterSuperAuthority.GATHERING_STORM;
        var profile=NativeSuperGameplay.profile(inventory);
        select(owner,inventory);aim(owner,victim.getBoundingBox().getCenter());
        try{
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            NativeSuperGameplay.spend(owner,profile);
            NativeSuperGameplay.release(owner,inventory,41);
            check(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE&&projectiles(owner,inventory).isEmpty(),
                "no payment or projectile without an accepted windup");
            NativeMeleeAnimations.requestPreview(owner,NativeSuperAnimations.selected(owner));
            NativeSuperGameplay.release(owner,inventory,cast(owner).instance());
            check(projectiles(owner,inventory).isEmpty(),"preview cannot release");
            NativeMeleeAnimations.cancel(owner);
            GuardianAbilities.request(owner,3);
            var paid=cast(owner);
            check(paid!=null&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"normal slot3 pays for the windup");
            NativeSuperGameplay.release(owner,inventory,paid.instance());
            check(projectiles(owner,inventory).isEmpty(),"paid windup cannot release early");
            h.runAfterDelay(profile.releaseTick()+10,()->{
                var active=projectiles(owner,inventory);
                check(active.size()==1&&active.getFirst().isResting()&&active.getFirst().castIdentity()==paid.instance(),
                    "the projectile survives real living contact as the same deployed model");
                var staff=active.getFirst();var old=staff.position();var shift=new Vec3(3,0,0);
                check(!staff.restingOnBlock(),"an entity attachment must not enter the block-contact phase");
                check(new SourcePerkBridge().debuffCount(victim)>0,"actual Gathering Storm impact applies shared jolt");
                long contactTick=staff.restStartTick();
                victim.setPos(victim.position().add(shift));float healthAfterImpact=victim.getHealth();
                h.runAfterDelay(2,()->check(staff.position().distanceTo(old.add(shift))<.01&&staff.restStartTick()==contactTick,
                    "contact offset follows the target without restarting its clock"));
                h.runAfterDelay(profile.delayTicks()+2,()->check(victim.getHealth()<healthAfterImpact&&!staff.isRemoved(),
                    "delayed damage still runs with the deployed model"));
                h.runAfterDelay(profile.durationTicks()+2,()->{
                    try{
                        check(staff.isRemoved()&&projectiles(owner,inventory).isEmpty(),"field expiry retires its tracked model");
                        h.succeed();
                    }finally{cleanup(owner);victim.discard();}
                });
            });
        }catch(Throwable ex){cleanup(owner);victim.discard();throw ex;}
    }
    @GameTest(template="empty",timeoutTicks=90)
    public static void cancelledSweepsAndTrackedBlockContact(GameTestHelper h){
        var owner=player(h,45);
        var level=owner.serverLevel();
        long inventory=NativeHunterSuperAuthority.GATHERING_STORM;
        var eye=owner.getEyePosition();
        var near=BlockPos.containing(eye).south();
        var far=near.south(2);
        var nearState=level.getBlockState(near);
        var farState=level.getBlockState(far);
        var hits=new ArrayList<BlockPos>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.ProjectileImpactEvent> cancel=e->{
            if(e.getProjectile() instanceof GuardianSkillProjectileEntity p&&p.getOwner()==owner
                    &&p.castIdentity()==17&&e.getRayTraceResult() instanceof net.minecraft.world.phys.BlockHitResult block){
                hits.add(block.getBlockPos());
                e.setCanceled(true);
            }
        };
        Runnable restore=()->{
            level.setBlockAndUpdate(near,nearState);
            level.setBlockAndUpdate(far,farState);
            cleanup(owner);
        };
        try{
            level.setBlockAndUpdate(near,Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(far,Blocks.STONE.defaultBlockState());
            var bus=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
            bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,false,
                    net.neoforged.neoforge.event.entity.ProjectileImpactEvent.class,cancel);
            try{
                var payload=new GuardianSkillProjectileEntity.Payload("super",GuardianElement.ARC,0,0,0,20,0,1,0,0,0,0,0,false,0,false,0,0,0);
                var p=GuardianSkillProjectileEntity.spawn(owner,inventory,eye.add(0,0,2),new Vec3(0,0,1),payload,17);
                check(p!=null&&!p.isRemoved()&&!p.isResting()&&hits.equals(List.of(near)),
                        "cancelling the eye-to-spawn impact preserves flight");
                p.tick();
                check(!p.isRemoved()&&!p.isResting()&&hits.equals(List.of(near,far)),
                        "cancelling a subsequent flight impact also preserves flight");
                p.discard();
            }finally{bus.unregister(cancel);}
            level.setBlockAndUpdate(near,nearState);
            select(owner,inventory);
            aim(owner,Vec3.atCenterOf(far));
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            GuardianAbilities.request(owner,3);
            var paid=cast(owner);
            check(paid!=null,"a normal paid throw was accepted");
            h.runAfterDelay(NativeSuperGameplay.profile(inventory).releaseTick()+9,()->{
                try{
                    var active=projectiles(owner,inventory);
                    check(active.size()==1&&active.getFirst().restingOnBlock(),"the paid carrier lodges on the solid block");
                    var staff=active.getFirst();
                    var joined=new GuardianSkillProjectileEntity(com.atlanticpho.destiny2mod.registry.ModRegistry.GUARDIAN_SKILL_PROJECTILE.get(),level);
                    joined.getEntityData().assignValues(staff.getEntityData().getNonDefaultValues());
                    check(joined.restingOnBlock()&&joined.castIdentity()==paid.instance()&&joined.restStartTick()==staff.restStartTick()
                                    &&joined.restStartTick()>=joined.birthGameTime()&&joined.restStartTick()<level.getGameTime(),
                            "new trackers receive the actual contact tick and paid owner identity");
                    GuardianAbilities.cancel(owner);
                    check(staff.isRemoved()&&projectiles(owner,inventory).isEmpty(),"cancelling the field removes the attached carrier");
                    h.succeed();
                }finally{restore.run();}
            });
        }catch(Throwable e){restore.run();throw e;}
    }
    @GameTest(template="empty",timeoutTicks=55)
    public static void chaosReachFollowsExposedHitboxAndStopsAtCover(GameTestHelper h){
        var owner=player(h,52);
        var level=h.getLevel();
        var victim=target(h,owner.position().add(0,0,6));
        victim.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        var lower=BlockPos.containing(owner.position().add(0,1,4));
        var upper=lower.above();
        var previousLower=level.getBlockState(lower);
        var previousUpper=level.getBlockState(upper);
        var exposed=victim.position().add(0,victim.getBbHeight()-.15,0);
        float initial=victim.getHealth();
        Runnable restore=()->{
            level.setBlockAndUpdate(lower,previousLower);
            level.setBlockAndUpdate(upper,previousUpper);
            NativeRoamingSupers.clear(owner);
            cleanup(owner);
            victim.discard();
        };
        try{
            level.setBlockAndUpdate(lower,Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(upper,Blocks.AIR.defaultBlockState());
            check(!MeleeCombat.visible(owner,owner.getEyePosition(),victim.getBoundingBox().getCenter())
                &&MeleeCombat.visible(owner,owner.getEyePosition(),exposed),"center behind cover, upper hitbox exposed");
            NativeRoamingSuperTests.configure(owner,1081893461L);
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            aim(owner,exposed);
            GuardianAbilities.request(owner,3);
            h.runAfterDelay(24,()->{
                float exposedHealth=victim.getHealth();
                level.setBlockAndUpdate(upper,Blocks.STONE.defaultBlockState());
                h.runAfterDelay(10,()->{
                    float coveredHealth=victim.getHealth();
                    level.setBlockAndUpdate(upper,Blocks.AIR.defaultBlockState());
                    h.runAfterDelay(10,()->{
                        try{
                            var active=NativeRoamingSupers.trackingState(owner);
                            check(active!=null&&active.inventoryHash()==1081893461L,"normal paid Chaos beam remained active");
                            check(exposedHealth<initial,"beam hit the exposed upper body while the center was hidden");
                            check(coveredHealth==exposedHealth,"beam stopped at full cover");
                            check(victim.getHealth()<coveredHealth,"beam reacquired the exposed target during the same cast");
                            h.succeed();
                        }finally{restore.run();}
                    });
                });
            });
        }catch(Throwable ex){restore.run();throw ex;}
    }
    // GameTest force-loads only chunks touched by its template. Keep targets and the swept lane inside.
    static void learn(ServerPlayer owner,String category,long hash){
        var kind=owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        if(com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.learned(owner,kind,GuardianElement.ARC,category,hash))return;
        var definition=GuardianSkillDefinitions.find(kind,GuardianElement.ARC,category,hash).orElseThrow();
        com.atlanticpho.destiny2mod.light.PlayerWallet.setGlimmer(owner,30000);
        var id=com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.id(definition);
        check(com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.learn(owner,id).accepted(),"learn "+hash);
    }
    private static ServerPlayer activeArc(GameTestHelper h,GuardianClass kind,int height){
        var owner=player(h,height);
        owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.ARC));
        NativeSuperAnimations.select(owner,0);
        owner.setOnGround(true);owner.setXRot(0);owner.setYRot(0);
        owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        return owner;
    }
    private static void classTicks(ServerPlayer owner,int count){
        for(int i=0;i<count;i++)ArcClassAbilities.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(owner));
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void arcStaffOnlyIncomingGuardContactsChargeOnce(GameTestHelper h){
        var owner=activeArc(h,GuardianClass.HUNTER,87);
        var arrow=EntityType.ARROW.create(h.getLevel());
        try{
            GuardianAbilities.request(owner,3);classTicks(owner,HunterActionRules.STAFF_CAST+1);
            GuardianAbilities.request(owner,6);
            check(ArcClassAbilities.trackingAction(owner).action()==GuardianActionPacket.ARC_STAFF_GUARD,"actual paid guard");
            var bridge=new SourcePerkBridge();
            var impact=new net.minecraft.world.phys.EntityHitResult(owner);
            arrow.setPos(owner.getEyePosition().add(0,0,1));arrow.setDeltaMovement(0,0,2);
            check(!net.neoforged.neoforge.event.EventHooks.onProjectileImpact(arrow,impact)&&bridge.boltCharges(owner)==0,"outgoing arrow is not blocked");
            arrow.setDeltaMovement(0,0,-2);
            check(net.neoforged.neoforge.event.EventHooks.onProjectileImpact(arrow,impact)
                &&arrow.getOwner()==owner&&arrow.getDeltaMovement().z>1.99&&bridge.boltCharges(owner)==1,"front deflection changes ownership and charges once");
            check(!net.neoforged.neoforge.event.EventHooks.onProjectileImpact(arrow,impact)&&bridge.boltCharges(owner)==1,"deflected carrier cannot count twice");
            ArcClassAbilities.release(owner,6);arrow.setOwner(null);arrow.setDeltaMovement(0,0,-1);
            check(!net.neoforged.neoforge.event.EventHooks.onProjectileImpact(arrow,impact),"released guard no longer deflects");
        }finally{arrow.discard();cleanup(owner);}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void arcStaffUsesEquippedJumpAndAirSlamBlinds(GameTestHelper h){
        var owner=activeArc(h,GuardianClass.HUNTER,96);
        var victim=target(h,owner.position().add(0,0,2));
        try{
            learn(owner,"movement",95544328L);
            GuardianSkillSelection.select(owner,2,2);
            check(GuardianMobility.choice(owner)==2,"triple jump selected through the loadout");
            GuardianAbilities.request(owner,3);classTicks(owner,HunterActionRules.STAFF_CAST+1);
            owner.setOnGround(false);owner.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),owner.level().getGameTime()-6);
            GuardianMovementEvents.requestJump(owner);
            check(Math.abs(owner.getDeltaMovement().y-.52)<.001,"triple jump was not replaced by default high jump");
            classTicks(owner,HunterActionRules.JUMP_TICKS+2);
            GuardianAbilities.request(owner,4);
            check(ArcClassAbilities.trackingAction(owner).action()==GuardianActionPacket.ARC_STAFF_AIR_SLAM,"accepted air slam");
            owner.setOnGround(true);classTicks(owner,HunterActionRules.STAFF_AIR_HIT);
            check(victim.getHealth()<1000&&victim.getData(ModAttachmentTypes.ARC_BLIND.get())>0,"slam blinds on actual landing");
        }finally{victim.discard();cleanup(owner);}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void stormtranceLandfallBlinkAndDischargeBudget(GameTestHelper h){
        var owner=activeArc(h,GuardianClass.WARLOCK,108);
        var from=owner.position();var victim=target(h,from.add(2,0,0));
        var wall=BlockPos.containing(from.add(0,1,3));var previous=h.getLevel().getBlockState(wall);
        try{
            GuardianAbilities.request(owner,3);
            check(victim.getHealth()<1000&&new SourcePerkBridge().debuffCount(victim)>0,"paid entry jolts nearby enemy");
            GuardianAbilities.request(owner,ArcClassAbilities.STORM_BLINK);
            check(owner.position().equals(from),"cannot blink during activation");
            classTicks(owner,ArcSuperSelection.stormtranceEntry().duration()+1);
            h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
            int energy=owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
            GuardianAbilities.request(owner,ArcClassAbilities.STORM_BLINK);
            var end=owner.position();int paid=owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
            check(end.z>from.z+.5&&end.z<wall.getZ()&&paid<energy,"server blink pays and stops at cover");
            GuardianAbilities.request(owner,ArcClassAbilities.STORM_BLINK);
            check(paid==owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),"same tick duplicate cannot pay or move again");
            GuardianAbilities.request(owner,6);
            check(owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==paid-5,"secondary input uses identical discharge budget");
        }finally{h.getLevel().setBlockAndUpdate(wall,previous);victim.discard();cleanup(owner);}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void fistsShoulderHitsEveryContactOnlyOnce(GameTestHelper h){
        var owner=activeArc(h,GuardianClass.TITAN,117);
        var tick=new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(owner);
        var first=target(h,owner.position().add(0,0,1.2));
        var second=target(h,owner.position().add(0,0,2.9));
        try{
            GuardianAbilities.request(owner,3);
            for(int i=0;i<=FistsRules.CAST;i++)FistsAbilities.tick(tick);
            first.invulnerableTime=second.invulnerableTime=0;
            float a=first.getHealth(),b=second.getHealth();
            GuardianAbilities.request(owner,5);FistsAbilities.tick(tick);
            check(first.getHealth()<a&&second.getHealth()<b,"both shoulder contacts received damage");
            a=first.getHealth();b=second.getHealth();
            first.invulnerableTime=second.invulnerableTime=0;
            FistsAbilities.tick(tick);
            check(first.getHealth()==a&&second.getHealth()==b,"same shoulder never re-hits");
        }finally{first.discard();second.discard();cleanup(owner);}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void fistsSlamKeepsLaunchSprintBonusThroughLanding(GameTestHelper h){
        float baseline=0;
        for(boolean sprint:new boolean[]{false,true}){
            var owner=activeArc(h,GuardianClass.TITAN,129);
            var tick=new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(owner);
            var victim=target(h,owner.position().add(0,0,2));
            try{
                GuardianAbilities.request(owner,3);
                for(int i=0;i<=FistsRules.CAST;i++)FistsAbilities.tick(tick);
                victim.invulnerableTime=0;float initial=victim.getHealth();
                owner.setOnGround(true);owner.setSprinting(sprint);GuardianAbilities.request(owner,6);
                owner.setSprinting(false);
                for(int i=0;i<6;i++){if(i>=3)owner.setOnGround(true);FistsAbilities.tick(tick);}
                float dealt=initial-victim.getHealth();
                check(dealt>0&&victim.getData(ModAttachmentTypes.ARC_BLIND.get())>0,"slam landed with blindness");
                if(sprint)check(dealt>baseline,"ground sprint snapshot survives launch and landing");
                else baseline=dealt;
            }finally{victim.discard();cleanup(owner);}
        }
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void arcStaffGroundHeavyOnlyBlindsInCombo(GameTestHelper h){
        for(boolean combo:new boolean[]{false,true}){
            var owner=activeArc(h,GuardianClass.HUNTER,138);
            var support=BlockPos.containing(owner.position().add(0,-1,0));
            var previous=h.getLevel().getBlockState(support);
            var victim=target(h,owner.position().add(0,0,2));
            try{
                h.getLevel().setBlockAndUpdate(support,Blocks.STONE.defaultBlockState());
                GuardianAbilities.request(owner,3);classTicks(owner,HunterActionRules.STAFF_CAST+1);
                owner.setOnGround(true);
                if(combo){GuardianAbilities.request(owner,5);classTicks(owner,7);}
                GuardianAbilities.request(owner,4);
                if(combo)classTicks(owner,4);
                check(ArcClassAbilities.trackingAction(owner).action()==30,"both routes use action 30");
                victim.invulnerableTime=0;float initial=victim.getHealth();
                classTicks(owner,HunterActionRules.STAFF_HEAVY_HIT);
                check(victim.getHealth()<initial,"actual heavy hit");
                check((victim.getData(ModAttachmentTypes.ARC_BLIND.get())>0)==combo,"combo predicate distinguishes shared body action");
            }finally{h.getLevel().setBlockAndUpdate(support,previous);victim.discard();cleanup(owner);}
        }
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=60)
    public static void staffRedirectsRealArrowAndAwardsExactlyOneStack(GameTestHelper h){
        var owner=activeArc(h,GuardianClass.HUNTER,151);
        var arrow=EntityType.ARROW.create(h.getLevel());
        GuardianAbilities.request(owner,3);classTicks(owner,HunterActionRules.STAFF_CAST+1);
        GuardianAbilities.request(owner,6);
        arrow.setNoGravity(true);arrow.setPos(owner.getEyePosition().add(0,0,4));
        arrow.setDeltaMovement(0,0,-1);
        h.getLevel().addFreshEntity(arrow);
        h.runAfterDelay(8,()->{
            try{
                check(arrow.isAlive()&&arrow.getOwner()==owner&&arrow.getDeltaMovement().z>0,"real arrow exits away from caster");
                check(new SourcePerkBridge().boltCharges(owner)==1,"one flying arrow, one stack");
            }finally{arrow.discard();cleanup(owner);}
            h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=70)
    public static void arcboltJumpsOutsideInitialSphereAndStopsAfterThree(GameTestHelper h){
        var owner=activeArc(h,GuardianClass.HUNTER,163);
        var targets=new ArrayList<LivingEntity>();
        for(int i=0;i<4;i++)targets.add(target(h,owner.position().add(i*4,0,3)));
        learn(owner,"grenade",1582574009L);
        var options=NativeGrenadeAnimations.options(GuardianClass.HUNTER,GuardianElement.ARC);
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==1582574009L)GuardianSkillSelection.select(owner,4,i);
        GuardianAbilities.request(owner,1);
        h.runAfterDelay(21,()->{
            try{
                for(int i=0;i<3;i++)check(targets.get(i).getHealth()<1000,"chain hop "+i+" not damaged");
                check(targets.get(3).getHealth()==1000,"fourth target must remain outside the budget");
            }finally{targets.forEach(Entity::discard);cleanup(owner);}
            h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void gamblersDodgeRefundsOnceAndNearbyEnemyIncreasesIt(GameTestHelper h){
        var far=activeArc(h,GuardianClass.HUNTER,175);
        var near=activeArc(h,GuardianClass.HUNTER,188);
        var victim=target(h,near.position().add(2,0,0));
        for(var owner:List.of(far,near)){
            learn(owner,"class",426473317L);
            GuardianSkillSelection.select(owner,1,1);
            owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.MELEE_COOLDOWN);
            GuardianAbilities.request(owner,0);
        }
        h.runAfterDelay(HunterActionRules.dodgeRewardTick(true)+1,()->{
            try{
                classTicks(far,1);classTicks(near,1);
                int a=far.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
                int b=near.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
                check(a<ArcAbilityRules.MELEE_COOLDOWN&&b<a,"base and nearby refunds "+a+" "+b);
                classTicks(far,1);classTicks(near,1);
                check(far.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==a&&near.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==b,"no repeated reward");
            }finally{victim.discard();cleanup(near);cleanup(far);}
            h.succeed();
        });
    }
    private static ServerPlayer player(GameTestHelper h,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ArcSuper")){
            @Override public boolean hasDisconnected(){return false;}
            @Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source){return false;}
        };
        owner.connection=new LocalConnection(owner);
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(18,height,8))));
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.ARC));h.getLevel().addNewPlayer(owner);
        select(owner);pump(h,owner);return owner;
    }
    private static void select(ServerPlayer owner){select(owner,NativeStormsEdge.INVENTORY);}
    private static void select(ServerPlayer owner,long inventory){
        var options=NativeSuperAnimations.options(GuardianClass.HUNTER,GuardianElement.ARC);
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==inventory){NativeSuperAnimations.select(owner,i+NativeSuperAnimations.offset(GuardianClass.HUNTER,GuardianElement.ARC));return;}
        throw new GameTestAssertException("Missing Arc selection "+inventory);
    }
    private static void pump(GameTestHelper h,ServerPlayer owner){h.runAfterDelay(1,()->{if(owner.isRemoved())return;
        NativeMeleeAnimations.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(owner));pump(h,owner);});}
    private static void start(ServerPlayer owner){owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);GuardianAbilities.request(owner,3);
        check(cast(owner)!=null&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0&&NativeStormsEdge.owns(owner),"normal F reserves exact paid action once");}
    private static GuardianActionPacket cast(ServerPlayer owner){return GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);}
    private static LivingEntity target(GameTestHelper h,Vec3 at){var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(at);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);h.getLevel().addFreshEntity(target);return target;}
    private static void aim(ServerPlayer owner,Vec3 at){var d=at.subtract(owner.getEyePosition());owner.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));owner.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer owner){return projectiles(owner,NativeStormsEdge.INVENTORY);}
    private static List<GuardianSkillProjectileEntity> projectiles(ServerPlayer owner,long inventory){var out=new ArrayList<GuardianSkillProjectileEntity>();for(var entity:owner.serverLevel().getAllEntities())
        if(entity instanceof GuardianSkillProjectileEntity p&&p.getOwner()==owner&&!p.isRemoved()&&p.inventoryHash()==inventory)out.add(p);return out;}
    private static void cleanup(ServerPlayer owner){GuardianAbilities.cancel(owner);SkillElementCombat.clear(owner);SourcePerkBridge.clear(owner);owner.discard();}
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}
    private NativeArcSuperTests(){}
}
