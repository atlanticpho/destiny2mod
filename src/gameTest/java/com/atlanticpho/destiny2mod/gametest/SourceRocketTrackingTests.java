package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("destiny2mod_rocket")
@PrefixGameTestTemplate(false)
public final class SourceRocketTrackingTests {
    @GameTest(template="empty") public static void sourceTargetPacketCodecAndBounds(GameTestHelper h){
        var a=UUID.randomUUID();var b=UUID.randomUUID();
        var packet=new com.atlanticpho.destiny2mod.network.SourceRocketPackets.State(1,"eyes",9,1,List.of(2),false,
            List.of(new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(2,a,1,true),
                    new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(3,b,.25f,false)));
        var buffer=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),h.getLevel().registryAccess());
        try{com.atlanticpho.destiny2mod.network.SourceRocketPackets.State.CODEC.encode(buffer,packet);
            check(packet.equals(com.atlanticpho.destiny2mod.network.SourceRocketPackets.State.CODEC.decode(buffer)),"actual codec retains independent UUID/progress and acquired order");
            check(buffer.readableBytes()==0,"codec consumes exact payload");}finally{buffer.release();}
        boolean rejected=false;try{new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(2,a,Float.NaN,false);}catch(IllegalArgumentException e){rejected=true;}
        check(rejected,"reject NaN target progress");rejected=false;
        try{new com.atlanticpho.destiny2mod.network.SourceRocketPackets.State(1,"eyes",9,1,List.of(2),false,List.of());}catch(IllegalArgumentException e){rejected=true;}
        check(rejected,"acquired IDs require matching UUID rows");rejected=false;
        try{new com.atlanticpho.destiny2mod.network.SourceRocketPackets.State(1,"eyes",9,1,List.of(2),false,
            List.of(new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(2,a,1,true),new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(3,a,.5f,false)));}catch(IllegalArgumentException e){rejected=true;}
        check(rejected,"reject duplicate UUID identities");h.succeed();
    }
    @GameTest(template="empty") public static void sourceAdaptiveAwardsOnceAndSnapshotsNextVolley(GameTestHelper h){
        var p=player(h);var stack=equip(p);var profile=SourceRocketTrackingProfile.of(stack);
        check(profile!=null,"Eyes tracking profile is actually installed");
        check(profile.adaptiveKillThreshold==4&&profile.adaptiveDamageMultiplier==1.5f,"API threshold and versioned supplement loaded");
        var volley=SourceRocketTracking.begin(p,stack,ShotContext.capture(p,stack));
        check(volley.damageMultiplier()==1,"unearned volley damage");
        stack.set(ModDataComponents.GUN_RESERVE.get(),0);
        var training=EntityType.ZOMBIE.create(h.getLevel());training.addTag("D2RangeTarget");training.setHealth(0);
        for(int i=0;i<8;i++)volley.killed(training);
        check(!SourceRocketTracking.adaptiveReady(stack),"training produces no perk progression");
        var first=EntityType.ZOMBIE.create(h.getLevel());first.setHealth(0);volley.killed(first);volley.killed(first);
        for(int i=0;i<2;i++){var target=EntityType.ZOMBIE.create(h.getLevel());target.setHealth(0);volley.killed(target);}
        check(!SourceRocketTracking.adaptiveReady(stack),"duplicate target does not count as fourth kill");
        var fourth=EntityType.ZOMBIE.create(h.getLevel());fourth.setHealth(0);volley.killed(fourth);volley.killed(fourth);
        check(SourceRocketTracking.adaptiveReady(stack)&&stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0)==1,"four unique kills return one round and arm next volley once");
        var buffed=SourceRocketTracking.begin(p,stack,ShotContext.capture(p,stack));
        check(buffed.damageMultiplier()==1.5f&&!SourceRocketTracking.adaptiveReady(stack),"accepted trigger consumes one next-volley buff");
        var next=SourceRocketTracking.begin(p,stack,ShotContext.capture(p,stack));
        check(next.damageMultiplier()==1&&buffed.damageMultiplier()==1.5f,"later triggers cannot change in-flight volley damage snapshot");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30) public static void sourceLockAcquisitionAndWeaponSwitchReset(GameTestHelper h){
        var p=player(h);var stack=equip(p);var profile=SourceRocketTrackingProfile.of(stack);check(profile!=null,"tracking profile");
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,12,2))));p.setYRot(0);p.setXRot(0);
        ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,1f);
        var target=EntityType.ZOMBIE.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);
        target.setPos(p.position().add(0,.7,8));h.getLevel().addFreshEntity(target);
        SourceRocketTracking.scan(p);check(SourceRocketTracking.lockedTargets(p).isEmpty(),"no instant target acquisition");
        for(int i=1;i<=profile.lockTicks;i++)h.runAtTickTime(i,()->SourceRocketTracking.scan(p));
        h.runAtTickTime(profile.lockTicks+1,()->{
            SourceRocketTracking.scan(p);check(SourceRocketTracking.lockedTargets(p).contains(target.getUUID()),"visible target acquired after configured dwell");
            var volley=SourceRocketTracking.begin(p,stack,ShotContext.capture(p,stack));check(volley.targetCount()==1,"volley snapshots acquired target");
            volley.finished();check(SourceRocketTracking.lockedTargets(p).isEmpty()&&volley.targetCount()==1,"finished salvo clears displayed locks and preserves in-flight immutable selection");
            p.getPersistentData().putLong("d2_native_auto_reload_at",p.level().getGameTime()+50);
            p.getPersistentData().putString("d2_native_auto_reload_weapon",ShotContext.weaponId(stack));
            SourceRocketTracking.scan(p);check(SourceRocketTracking.lockedTargets(p).isEmpty(),"original fire recovery waiting for automatic reload cannot reacquire locks");
            p.getPersistentData().remove("d2_native_auto_reload_at");p.getPersistentData().remove("d2_native_auto_reload_weapon");
            p.getInventory().selected=1;SourceRocketTracking.scan(p);check(SourceRocketTracking.lockedTargets(p).isEmpty(),"switch clears old weapon locks");
            p.getInventory().selected=0;SourceRocketTracking.scan(p);check(SourceRocketTracking.lockedTargets(p).isEmpty(),"re-equip cannot reuse old acquisition");
            var turn=SourceRocketTracking.turn(new Vec3(0,0,3),new Vec3(1,0,0),Math.toRadians(10));
            check(Math.abs(turn.length()-3)<1e-8&&turn.x>0&&turn.z>2.9,"guidance preserves speed and clamps angle");
            target.discard();h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sourceLockRetainsThenLosesOccludedTarget(GameTestHelper h){
        var p=player(h);var stack=equip(p);var profile=SourceRocketTrackingProfile.of(stack);
        check(profile!=null,"current tracking profile");p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,12,2))));
        p.setYRot(0);p.setXRot(0);ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,1f);
        var target=EntityType.ZOMBIE.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.addTag("D2RangeTarget");
        target.setPos(p.position().add(0,.7,8));h.getLevel().addFreshEntity(target);
        int occlude=profile.lockTicks+2,last=occlude+profile.retainTicks+3;
        for(int tick=0;tick<=last;tick++)h.runAtTickTime(tick,()->SourceRocketTracking.scan(p));
        h.runAtTickTime(occlude,()->{
            check(SourceRocketTracking.lockedTargets(p).contains(target.getUUID()),"actual server acquires visible target");
            for(int x=0;x<=4;x++)for(int y=12;y<=16;y++)h.getLevel().setBlockAndUpdate(
                h.absolutePos(new net.minecraft.core.BlockPos(x,y,6)),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        });
        h.runAtTickTime(occlude+10,()->check(SourceRocketTracking.lockedTargets(p).contains(target.getUUID()),"LOS occlusion retains acquired target during source profile grace"));
        h.runAtTickTime(occlude+60,()->check(SourceRocketTracking.lockedTargets(p).contains(target.getUUID()),"lock survives beyond the old two-second grace"));
        h.runAtTickTime(last,()->{check(SourceRocketTracking.lockedTargets(p).isEmpty(),"solid collider expires actual acquired target after retain deadline");target.discard();h.succeed();});
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sourceLockRetainsAfterLookingAway(GameTestHelper h){
        var p=player(h);var profile=SourceRocketTrackingProfile.of(equip(p));
        check(profile!=null&&profile.retainTicks==80,"Eyes now retains acquired targets for four seconds");
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,12,2))));
        p.setYRot(0);p.setXRot(0);ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(p,1f);
        var target=EntityType.ZOMBIE.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.addTag("D2RangeTarget");
        target.setPos(p.position().add(0,.7,8));h.getLevel().addFreshEntity(target);
        int turn=profile.lockTicks+2,last=turn+profile.retainTicks+3;
        for(int tick=0;tick<=last;tick++)h.runAtTickTime(tick,()->SourceRocketTracking.scan(p));
        h.runAtTickTime(turn,()->{
            check(SourceRocketTracking.lockedTargets(p).contains(target.getUUID()),"target acquired before looking away");
            p.setYRot(180);
        });
        h.runAtTickTime(turn+60,()->check(SourceRocketTracking.lockedTargets(p).contains(target.getUUID()),"target outside aim cone remains locked after three seconds"));
        h.runAtTickTime(last,()->{check(SourceRocketTracking.lockedTargets(p).isEmpty(),"offscreen lock expires after four-second deadline");target.discard();h.succeed();});
    }
    private static FakePlayer player(GameTestHelper h){return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SourceRocket"));}
    private static ItemStack equip(FakePlayer p){
        var item=ModRegistry.GENERATED_GUNS.get("weapon_2399110176");check(item!=null,"Eyes ITEM installed");
        var stack=new ItemStack(item.value());ShotContext.ensureWeaponId(stack);p.getInventory().setItem(0,stack);p.getInventory().selected=0;return stack;
    }
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
}
