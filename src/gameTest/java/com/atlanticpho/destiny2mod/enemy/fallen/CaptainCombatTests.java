package com.atlanticpho.destiny2mod.enemy.fallen;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod_fallen_combat")
@PrefixGameTestTemplate(false)
public final class CaptainCombatTests {
    @GameTest(template="empty", timeoutTicks=20)
    public static void captainBlinkGatesAndRecovery(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(2, 16, 2));
        var actor = FallenRegistry.type("captain").get().create(level);
        var target = EntityType.IRON_GOLEM.create(level);
        var v = FallenVariant.defaultFor("captain");
        actor.setVariant(v);
        actor.moveTo(origin.getX()+.5, origin.getY(), origin.getZ()+.5, 0, 0);
        actor.setOnGround(true);
        target.setPos(actor.getX(), actor.getY(), actor.getZ()+10);
        var hit = level.damageSources().mobProjectile(target,target);
        var blast = level.damageSources().explosion(target,target);
        var ai = new CaptainCombat();
        var start = actor.position();
        int side = (actor.getId() & 1) == 0 ? 1 : -1;
        for (int x=-5;x<=5;x++) for(int z=-3;z<=1;z++)
            level.setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
        try {
            actor.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40));
            ai.threat(actor,target,hit);
            actor.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(actor,v,target,0)!=CaptainCombat.Decision.BLINK, "Blinded");
            actor.removeEffect(MobEffects.BLINDNESS);
            // Same random draw for each case. Obstruct both sides at head height only.
            for(int x : new int[]{-4,4}) level.setBlock(origin.offset(x,1,-1),Blocks.STONE.defaultBlockState(),2);
            actor.tickCount = 100;
            ai.threat(actor,target,hit);
            actor.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(actor,v,target,0)!=CaptainCombat.Decision.BLINK, "Both destinations obstructed");
            level.setBlock(origin.offset(-4*side,1,-1),Blocks.AIR.defaultBlockState(),2);
            actor.tickCount = 200;
            ai.threat(actor,target,hit);
            actor.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(actor,v,target,0)==CaptainCombat.Decision.BLINK, "Clear second side");
            h.assertTrue(actor.position().distanceToSqr(start.add(-4*side,0,-1))<1e-8,"Correct side");
            actor.setPos(start);
            actor.setOnGround(true);
            actor.tickCount = 300;
            ai.threat(actor,target,blast);
            actor.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(actor,v,target,0)!=CaptainCombat.Decision.BLINK, "Shared recovery blocks dive");
            actor.tickCount = 401;
            ai.threat(actor,target,blast);
            actor.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(actor,v,target,0)==CaptainCombat.Decision.BLINK, "Dive after recovery");
        } finally {
            actor.discard();
            for(int x : new int[]{-4,4}) level.setBlock(origin.offset(x,1,-1),Blocks.AIR.defaultBlockState(),2);
            for(int x=-5;x<=5;x++) for(int z=-3;z<=1;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.AIR.defaultBlockState(),2);
        }
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=20)
    public static void captainCrossfireCover(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(2, 25, 2));
        var mob = FallenRegistry.type("captain").get().create(level);
        var v = FallenVariant.defaultFor("captain");
        mob.setVariant(v);
        var main = EntityType.IRON_GOLEM.create(level);
        var flank = EntityType.IRON_GOLEM.create(level);
        int side = (mob.getId() & 1) == 0 ? -1 : 1; // opposite the default evade
        var start = origin.getBottomCenter();
        main.setPos(start.add(0,0,10));
        flank.setPos(start.add(side*8,0,10));
        try {
            for (int x=-6;x<=6;x++) for (int z=-4;z<=3;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
            // Both landings see main. Only the non-default side breaks the flank ray.
            for (int y=0;y<5;y++) level.setBlock(origin.offset(side*5,y,2),Blocks.STONE.defaultBlockState(),2);
            var a = level.damageSources().mobProjectile(main,main);
            var b = level.damageSources().mobProjectile(flank,flank);
            for (int order=0;order<3;order++) {
                mob.setPos(start);
                mob.setOnGround(true);
                mob.getSensing().tick();
                var ai = new CaptainCombat();
                if(order==0) ai.threat(mob,main,a);
                ai.threat(mob,flank,b);
                ai.threat(mob,flank,b);
                if(order==1) ai.threat(mob,main,a);
                mob.getRandom().setSeed(4096);
                h.assertTrue(ai.decide(mob,v,main,0)==CaptainCombat.Decision.BLINK,"Flank input lost "+order);
                if(order<2) h.assertTrue(mob.position().distanceToSqr(start.add(side*4,0,-1))<1e-8,"Flank line exposed "+order);
                h.assertTrue(ai.sameTarget(main),"Evade stole the attack target");
            }
            // A narrow wall only screens the diagonal. Both wider flanks are exposed.
            for (int y=0;y<5;y++) level.setBlock(origin.offset(1,y,2),Blocks.STONE.defaultBlockState(),2);
            mob.setPos(start);
            mob.setOnGround(true);
            mob.getSensing().tick();
            var ai = new CaptainCombat();
            ai.threat(mob,main,a);
            mob.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(mob,v,main,0)==CaptainCombat.Decision.BLINK,"No diagonal");
            h.assertTrue(mob.position().distanceToSqr(start.add(2,0,-Math.sqrt(13)))<1e-8,"Missed narrow cover");
        } finally {
            for (int y=0;y<5;y++) level.setBlock(origin.offset(1,y,2),Blocks.AIR.defaultBlockState(),2);
            mob.discard();
            for (int y=0;y<5;y++) level.setBlock(origin.offset(side*5,y,2),Blocks.AIR.defaultBlockState(),2);
            for (int x=-6;x<=6;x++) for (int z=-4;z<=3;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.AIR.defaultBlockState(),2);
        }
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=20)
    public static void captainSharedCover(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(2, 32, 2));
        var center = origin.getBottomCenter();
        var v = FallenVariant.defaultFor("captain");
        var left = FallenRegistry.type("captain").get().create(level);
        var right = FallenRegistry.type("captain").get().create(level);
        var arrow = EntityType.ARROW.create(level);
        try {
            for (int x=-9;x<=9;x++) for (int z=-5;z<=4;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
            for (int x=-2;x<=2;x++) for (int y=0;y<5;y++)
                level.setBlock(origin.offset(x,y,2),Blocks.STONE.defaultBlockState(),2);
            arrow.setPos(center.add(0,1,-1));
            h.assertTrue(level.addFreshEntity(arrow),"Projectile missing");
            for (int sign : new int[]{-1,1}) {
                var actor = sign < 0 ? left : right;
                var attacker = EntityType.IRON_GOLEM.create(level);
                actor.setVariant(v);
                actor.setPos(center.add(sign*4,0,0));
                attacker.setPos(center.add(sign*4,0,10));
                h.assertTrue(level.addFreshEntity(actor),"Captain missing");
                actor.setOnGround(true);
                var ai = new CaptainCombat();
                ai.threat(actor,attacker,level.damageSources().mobProjectile(attacker,attacker));
                actor.getRandom().setSeed(4096);
                h.assertTrue(ai.decide(actor,v,attacker,0)==CaptainCombat.Decision.BLINK,"Shared cover inaccessible");
                h.assertTrue(!actor.hasLineOfSight(attacker),"Shared cover lost");
            }
            h.assertTrue(left.position().distanceToSqr(center.add(0,0,-1))<1e-8,"Passing arrow occupied cover");
            h.assertTrue(!left.getBoundingBox().intersects(right.getBoundingBox()),"Same-tick landing collision");
            h.assertTrue(Math.abs(right.getX()-center.x)<1e-6 && right.getZ()<left.getZ(),"No adjacent free position");
        } finally {
            arrow.discard(); left.discard(); right.discard();
            for (int x=-2;x<=2;x++) for (int y=0;y<5;y++)
                level.setBlock(origin.offset(x,y,2),Blocks.AIR.defaultBlockState(),2);
            for (int x=-9;x<=9;x++) for (int z=-5;z<=4;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.AIR.defaultBlockState(),2);
        }
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=20)
    public static void captainHighAngleCover(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(2, 42, 2));
        var center = origin.getBottomCenter();
        var v = FallenVariant.defaultFor("captain");
        var actor = FallenRegistry.type("captain").get().create(level);
        var gunner = EntityType.IRON_GOLEM.create(level);
        try {
            for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
            for (int y=0;y<4;y++) level.setBlock(origin.offset(3,y,4),Blocks.STONE.defaultBlockState(),2);
            actor.setVariant(v); actor.setPos(center); actor.setOnGround(true);
            gunner.setPos(center.add(0,4,12));
            var ai = new CaptainCombat();
            ai.threat(actor,gunner,level.damageSources().mobProjectile(gunner,gunner));
            actor.getRandom().setSeed(4096);
            h.assertTrue(ai.decide(actor,v,gunner,0)==CaptainCombat.Decision.BLINK,"No cover against elevated gunner");
            h.assertTrue(actor.getZ()>center.z && !actor.hasLineOfSight(gunner),"Elevated ray still clear");
        } finally {
            actor.discard();
            for (int y=0;y<4;y++) level.setBlock(origin.offset(3,y,4),Blocks.AIR.defaultBlockState(),2);
            for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++)
                level.setBlock(origin.offset(x,-1,z),Blocks.AIR.defaultBlockState(),2);
        }
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=20)
    public static void captainRangeAndStopBeforeFire(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(2, 7, 2));
        var golem = EntityType.IRON_GOLEM.create(level);
        var actor = FallenRegistry.type("captain").get().create(level);
        for (var v : FallenVariant.ALL.values()) {
            if (!v.species().equals("captain") || v.melee()) continue;
            actor.setVariant(v);
            actor.moveTo(origin.getX()+.5, origin.getY(), origin.getZ()+.5, 0, 0);
            actor.setOnGround(true);
            actor.setDeltaMovement(.2, 0, 0);
            var ai = new CaptainCombat();
            var round = CaptainRound.forWeapon(v.weapon());
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()+12);
            actor.tickCount = 10;
            var first = new CaptainCombat();
            actor.setDeltaMovement(0,0,0);
            h.assertTrue(first.decide(actor,v,golem,0)==CaptainCombat.Decision.HOLD,"Standing acquisition "+v.id());
            // A target disappearing and returning during initial tracking must neither
            // cancel the remaining settle nor start a second one.
            first.lostTarget(actor);
            actor.tickCount = 13;
            h.assertTrue(first.decide(actor,v,golem,0)==CaptainCombat.Decision.HOLD,"Early shot "+v.id());
            actor.tickCount = 14;
            h.assertTrue(first.decide(actor,v,golem,0)==CaptainCombat.Decision.FIRE,"First shot "+v.id());
            actor.setDeltaMovement(.2,0,0);
            actor.tickCount = 10;
            h.assertTrue(ai.decide(actor,v,golem,0)==CaptainCombat.Decision.HOLD, "Brake before fire "+v.id());
            actor.setDeltaMovement(0, 0, 0);
            actor.tickCount = 14;
            h.assertTrue(ai.decide(actor,v,golem,0)==CaptainCombat.Decision.FIRE, "Aim settled "+v.id());
            h.assertTrue(ai.canRelease(actor,golem,14)==(round==CaptainRound.LONG), "Per-weapon cone "+v.id());
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()+5);
            h.assertTrue(ai.canRelease(actor,golem,0)==(round!=CaptainRound.LONG), "Minimum range "+v.id());
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()+Math.sqrt(round.maxSq)+1);
            h.assertTrue(!ai.canRelease(actor,golem,0), "Lost range while aiming "+v.id());
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()+12);
            ai.threat(actor,golem,level.damageSources().mobProjectile(golem,golem));
            ai.lostTarget(actor);
            h.assertTrue(ai.decide(actor,v,golem,0)==CaptainCombat.Decision.FIRE, "No stale threat "+v.id());
        }
        h.assertTrue(CaptainRound.FORK.salvo(144)==2 && CaptainRound.TUBE.salvo(576)==3, "Separate salvo decisions");
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=20)
    public static void captainRifleChoicesAndRelease(GameTestHelper h) {
        var level = h.getLevel();
        // Stand on the empty template's barrier roof, clear of its enclosing walls.
        var origin = h.absolutePos(new BlockPos(2, 7, 2));
        var golem = EntityType.IRON_GOLEM.create(level);
        var replacement = EntityType.IRON_GOLEM.create(level);
        for (var v : FallenVariant.ALL.values()) {
            if (!v.species().equals("captain") || v.melee()) continue;
            var actor = FallenRegistry.type("captain").get().create(level);
            actor.setVariant(v);
            actor.moveTo(origin.getX()+.5, origin.getY(), origin.getZ()+.5, 0, 0);
            actor.setOnGround(true);
            var ai = new CaptainCombat();
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()+3);
            h.assertTrue(ai.decide(actor, v, golem, 0) == CaptainCombat.Decision.CLOSE, v.id()+" rifle melee");
            actor.tickCount = 25;
            h.assertTrue(ai.decide(actor, v, golem, 9) == CaptainCombat.Decision.MOVE, v.id()+" recover");
            actor.tickCount = 35;
            var step = ai.decide(actor, v, golem, 0);
            h.assertTrue(step == CaptainCombat.Decision.MOVE, v.id()+" finish retreat, actual "+step);
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()+12);
            h.assertTrue(ai.decide(actor, v, golem, 0) == CaptainCombat.Decision.FIRE, v.id()+" ranged");
            h.assertTrue(ai.canRelease(actor, golem, 0), "Committed target in front");
            replacement.setPos(golem.position());
            h.assertTrue(!ai.canRelease(actor, replacement, 0), "Cannot transfer a committed shot");
            golem.setPos(actor.getX(), actor.getY(), actor.getZ()-12);
            h.assertTrue(!ai.canRelease(actor, golem, 0), "Cancel if target crossed behind actor");
            ai.shieldBroken(68);
            actor.tickCount = 91;
            h.assertTrue(ai.decide(actor, v, golem, 0) == CaptainCombat.Decision.MOVE, "Allow withdrawal after flinch");
            actor.tickCount = 92;
            h.assertTrue(ai.decide(actor, v, golem, 0) == CaptainCombat.Decision.FIRE, "Resume after withdrawal");
            ai.lostTarget(actor);
            h.assertTrue(!ai.sameTarget(golem), "Forget old target on disengagement");
        }
        h.succeed();
    }
}
