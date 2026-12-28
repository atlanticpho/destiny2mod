package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.enemy.fallen.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("destiny2mod_fallen_combat")
@PrefixGameTestTemplate(false)
public final class FallenCombatTests {
    @GameTest(template="empty",timeoutTicks=20)
    public static void firingTransitionsPreserveDisplayedPoseAndLatePackets(GameTestHelper h) {
        var mixer=new FallenPoseMixer();
        float[][] idle={{0,0,0,0,0,0}},shot={{8,0,0,0,1.2F,0}},hurt={{-5,0,0,0,-1,0}};
        mixer.sample("idle",0,100,idle,6);
        // The packet's source start is old; transition starts when observed.
        var first=mixer.sample("shot",50,105,shot,4);
        h.assertTrue(Math.abs(first[0][0])<1e-6,"Late shot starts from displayed idle");
        var half=mixer.sample("shot",50,107,shot,4);float displayed=half[0][0];
        h.assertTrue(displayed>0&&displayed<8,"Actual intermediate firing pose exists");
        var interrupted=mixer.sample("hurt",107,107,hurt,4);
        h.assertTrue(Math.abs(interrupted[0][0]-displayed)<1e-6,"Interruption starts from blended pose, not raw firing clip");
        var end=mixer.sample("hurt",107,111,hurt,4);
        h.assertTrue(Math.abs(end[0][0]+5)<1e-6,"Transition reaches source target");
        var returnStart=mixer.sample("idle",111,111,idle,6);
        h.assertTrue(Math.abs(returnStart[0][0]+5)<1e-6,"Return to idle begins continuously");
        var returnMid=mixer.sample("idle",111,114,idle,6);
        h.assertTrue(returnMid[0][0]>-5&&returnMid[0][0]<0,"Return to idle has intermediate poses");
        var random=new Random(1947);
        for(int i=0;i<1000;i++) {
            float x=(random.nextFloat()-.5F)*6.28F,y=(random.nextFloat()-.5F)*3.14F,z=(random.nextFloat()-.5F)*6.28F;
            var same=new float[][]{{0,0,0,x,y,z}};var identityMixer=new FallenPoseMixer();
            identityMixer.sample("a",0,0,same,4);var result=identityMixer.sample("b",1,1,same,4)[0];
            var expected=new org.joml.Quaternionf().rotationZYX(z,y,x);
            var actual=new org.joml.Quaternionf().rotationZYX(result[5],result[4],result[3]);
            h.assertTrue(Math.abs(expected.dot(actual))>.999999F,"Equal source rotations must not twist during transition");
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=20)
    public static void muzzleUsesTheRenderedBoneChain(GameTestHelper h) {
        for(var v:FallenVariant.ALL.values()) {
            var u=FallenRegistry.type(v.species()).get().create(h.getLevel());u.setVariant(v);
            var expected=FallenAssets.socket(v,u.poseClip(),0);
            h.assertTrue(u.muzzleWorld().subtract(u.position()).distanceTo(expected)<.00001,"FK socket matches the source locator: "+v.id());
        }
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20)
    public static void allLoadoutsHaveOriginalCombatAndDirectionalGaits(GameTestHelper h) {
        for(var v:FallenVariant.ALL.values()) {
            var data=FallenAssets.variant(v);
            h.assertTrue(!data.walk().equals(data.idle()),"Moving cannot play the idle: "+v.id());
            for(String direction:List.of("front","back","left","right"))for(String speed:List.of("slow","fast")) {
                String role="move_"+direction+"_"+speed;
                var name=FallenAssets.choose(v,role,0,"");h.assertTrue(!name.isEmpty(),v.id()+" "+role);
                var clip=FallenAssets.clip(v,name);h.assertTrue(clip.frames().length>2&&clip.loop(),"Full looping source gait "+name);
            }
            for(String role:List.of(v.melee()?"melee":"fire_1","flinch")) {
                String clip=FallenAssets.choose(v,role,0,"");h.assertTrue(!clip.isEmpty(),v.id()+" "+role);
                var a=FallenAssets.clip(v,clip);h.assertTrue(a.frames().length>2&&!a.loop(),"Full one-shot action "+clip);
                h.assertTrue(data.sockets().get(clip).length==a.frames().length,"Muzzle follows the action");
                for(var frame:a.frames())for(var bone:frame)for(float value:bone)h.assertTrue(Float.isFinite(value),"Finite original IK pose");
            }
        }
        h.assertTrue(FallenAssets.locomotionRole(0,-.2,.2).equals("move_back_fast"),"Retreat is not a forward run");
        h.assertTrue(FallenAssets.locomotionRole(.1,0,.1).equals("move_left_slow"),"Left strafe sign");
        h.assertTrue(FallenAssets.locomotionRole(-.1,0,.1).equals("move_right_slow"),"Right strafe sign");
        h.succeed();
    }

    // These firing lanes extend far beyond the empty template. Keep simultaneous
    // arena teardown and block edits away from the actors for all 240 ticks.
    @GameTest(template="empty",batch="fallen_firing_lanes",timeoutTicks=260)
    public static void allLoadoutsPlayAndDamageInServerWorld(GameTestHelper h) {
        var mobs=new ArrayList<FallenInfantryEntity>();var targets=new ArrayList<IronGolem>();
        var forced=new HashSet<net.minecraft.world.level.ChunkPos>();
        var acted=new HashSet<String>();var moved=new HashSet<String>();
        int i=0;
        for(var v:FallenVariant.ALL.values()) {
            BlockPos origin=h.absolutePos(new BlockPos((i%6)*16+10,80,(i/6)*24+10));i++;
            var chunk=new net.minecraft.world.level.ChunkPos(origin);
            for(int cx=-1;cx<=1;cx++)for(int cz=-1;cz<=2;cz++) {
                var active=new net.minecraft.world.level.ChunkPos(chunk.x+cx,chunk.z+cz);
                if(forced.add(active))h.getLevel().setChunkForced(active.x,active.z,true);
            }
            for(int x=-4;x<=4;x++)for(int z=-4;z<=15;z++)h.getLevel().setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
            var u=FallenRegistry.type(v.species()).get().create(h.getLevel());u.setVariant(v);u.moveTo(origin.getX()+.5,origin.getY(),origin.getZ()+.5,0,0);u.setPersistenceRequired();
            var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);target.setHealth(1000);
            // Start sword Captains outside the far-strike band so the lane also exercises approach.
            int start=v.melee()&&!v.species().equals("captain")?6:11;
            target.moveTo(origin.getX()+.5,origin.getY(),origin.getZ()+start,0,0);
            h.getLevel().addFreshEntity(u);h.getLevel().addFreshEntity(target);u.setTarget(target);mobs.add(u);targets.add(target);
        }
        for(int tick=1;tick<240;tick++)h.runAfterDelay(tick,()->{
            for(int k=0;k<mobs.size();k++) {
                var u=mobs.get(k);
                // Isolate each firing lane from the faction alert goal; target
                // selection itself is covered by the ordinary AI client scene.
                u.setTarget(targets.get(k));
                if(u.combatAction()==(u.variant().melee()?1:2)) {
                    String role=u.variant().melee()?"melee":"fire_1";
                    if(u.variant().species().equals("captain")&&u.variant().melee()
                            &&FallenAssets.hasRole(u.variant(),"melee_far",u.poseClip()))role="melee_far";
                    h.assertTrue(FallenAssets.hasRole(u.variant(),role,u.poseClip()),"Combat event selects source role: "+u.variant().id());acted.add(u.variant().id());
                }
                if(u.poseClip().contains(".move_"))moved.add(u.variant().id());
            }
        });
        h.runAfterDelay(240,()->{
            try {
                for(int k=0;k<mobs.size();k++) {
                    var u=mobs.get(k);System.out.println("FALLEN_COMBAT "+u.variant().id()+" acted="+acted.contains(u.variant().id())+" moved="+moved.contains(u.variant().id())+" hp="+targets.get(k).getHealth()+" distance="+u.distanceTo(targets.get(k))+" action="+u.combatAction()+" clip="+u.poseClip()+" age="+u.tickCount+" target="+(u.getTarget()==targets.get(k)));
                }
                for(int k=0;k<mobs.size();k++) {
                    var u=mobs.get(k);String id=u.variant().id();
                    h.assertTrue(acted.contains(id),"Played combat action: "+id);
                    h.assertTrue(targets.get(k).getHealth()<1000,"Damaged target: "+id);
                    if(u.variant().melee())h.assertTrue(moved.contains(id),"Played approach gait: "+id);
                    var saved=u.saveWithoutId(new CompoundTag());var resumed=FallenRegistry.type(u.species()).get().create(h.getLevel());resumed.load(saved);
                    h.assertTrue(resumed.combatAction()==0,"Reload cannot duplicate pending combat events: "+id);
                }
                h.succeed();
            } finally {mobs.forEach(FallenInfantryEntity::discard);targets.forEach(IronGolem::discard);forced.forEach(c->h.getLevel().setChunkForced(c.x,c.z,false));}
        });
    }

    @GameTest(template="empty",timeoutTicks=20)
    public static void acceptedHitInterruptsAndDeliveryCancelsCombat(GameTestHelper h) {
        var attacker=EntityType.IRON_GOLEM.create(h.getLevel());
        for(var v:FallenVariant.ALL.values()) {
            var u=FallenRegistry.type(v.species()).get().create(h.getLevel());u.setVariant(v);
            h.assertTrue(u.hurt(h.getLevel().damageSources().mobAttack(attacker),1),"Hit accepted");
            h.assertTrue(u.combatAction()==3&&FallenAssets.hasRole(v,"flinch",u.poseClip()),"Accepted hit plays original flinch: "+v.id());
            u.beginDelivery(UUID.randomUUID(),1);
            h.assertTrue(u.combatAction()==0&&!u.combatReady(),"Mounted cargo cancels pending combat");
        }
        h.succeed();
    }
}

