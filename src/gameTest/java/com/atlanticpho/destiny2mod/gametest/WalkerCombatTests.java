package com.atlanticpho.destiny2mod.gametest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatAI;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Leg;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Phase;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity.Kind;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Real world clipping, registered projectiles and real LivingEntity damage. No mocks or client classes.
 * Tick projectiles explicitly so tests can assert the exact pre-impact/post-impact boundary.
 */
@GameTestHolder("destiny2mod_walker")
@PrefixGameTestTemplate(false)
public final class WalkerCombatTests {
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static Vec3 origin(GameTestHelper h) { return Vec3.atCenterOf(h.absolutePos(new BlockPos(1, 20, 1))); }
    private static FallenWalkerEntity walker(GameTestHelper h) {
        FallenWalkerEntity walker = EnemyEntities.FALLEN_WALKER.get().create(h.getLevel());
        check(walker != null, "registered walker");
        walker.setPos(origin(h)); walker.setNoAi(true); return walker;
    }
    private static <T extends Mob> T mob(GameTestHelper h, EntityType<T> type, Vec3 position) {
        T mob = type.create(h.getLevel()); check(mob != null, "victim factory");
        mob.setPos(position); mob.setNoAi(true); mob.setNoGravity(true);
        check(h.getLevel().addFreshEntity(mob), "registered real victim in world"); return mob;
    }
    private static WalkerProjectileEntity shell(GameTestHelper h, FallenWalkerEntity shooter, Kind kind, Vec3 start, Vec3 velocity) {
        WalkerProjectileEntity shell = EnemyEntities.WALKER_PROJECTILE.get().create(h.getLevel());
        check(shell != null, "registered projectile factory");
        shell.launch(shooter, kind, start, velocity, kind == Kind.CANNON ? 12 : 3);
        return shell;
    }
    private static void tick(Entity entity, int ticks) { for (int i = 0; i < ticks && !entity.isRemoved(); ++i) entity.tick(); }
    private static void stationaryTick(FallenWalkerEntity walker, int ticks) {
        for (int i = 0; i < ticks; ++i) { walker.setNoGravity(true); walker.setDeltaMovement(Vec3.ZERO); walker.tick(); }
    }
    private static void phase(FallenWalkerEntity walker, Phase phase) {
        CompoundTag tag = walker.saveWithoutId(new CompoundTag());
        tag.getCompound("Walker").putString("Phase", phase.name());
        if (phase == Phase.CARRIED) tag.getCompound("Walker").putUUID("Carrier", UUID.randomUUID());
        walker.load(tag);
    }

    /** Restore every test block, including those above the small stock empty template. */
    private static Map<BlockPos, BlockState> wall(ServerLevel level, Vec3 base) {
        Map<BlockPos, BlockState> before = new LinkedHashMap<>();
        for (int y = -1; y <= 4; ++y) for (int z = -2; z <= 2; ++z) {
            BlockPos pos = BlockPos.containing(base.add(3, y, z));
            before.put(pos, level.getBlockState(pos)); level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }
        return before;
    }

    @GameTest(template = "empty")
    public static void cannonHitsWallAndSplashCannotCrossIt(GameTestHelper h) {
        Vec3 base = origin(h);
        FallenWalkerEntity shooter = walker(h); shooter.setPos(base.add(-8, 0, 0));
        var front = mob(h, EntityType.COW, base.add(1.5, 0, 1));
        var behind = mob(h, EntityType.COW, base.add(4.6, 0, 0));
        Map<BlockPos, BlockState> blocks = wall(h.getLevel(), base);
        try {
            WalkerProjectileEntity projectile = shell(h, shooter, Kind.CANNON, base.add(0, 1, 0), new Vec3(1.2, 0, 0));
            projectile.tick();
            check(!projectile.isRemoved() && front.getHealth() == front.getMaxHealth(), "Cannon travels before dealing damage");
            tick(projectile, 6);
            check(projectile.isRemoved(), "Swept wall collision consumes projectile");
            check(front.getHealth() < front.getMaxHealth(), "Visible victim receives explosion damage");
            check(behind.getHealth() == behind.getMaxHealth(), "Nearby victim behind wall is shielded from splash");
            check(blocks.keySet().stream().allMatch(p -> h.getLevel().getBlockState(p).is(Blocks.STONE)), "Explosion changes no terrain");
        } finally { front.discard(); behind.discard(); blocks.forEach(h.getLevel()::setBlockAndUpdate); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void machineGunSweepAndFlightSaveLoad(GameTestHelper h) {
        Vec3 base = origin(h);
        FallenWalkerEntity shooter = walker(h); shooter.setPos(base.add(-8, 0, 0));
        var victim = mob(h, EntityType.COW, base.add(4, 0, 0));
        try {
            var bullet = shell(h, shooter, Kind.MACHINE_GUN, base.add(0, 1, 0), new Vec3(2.4, 0, 0));
            bullet.tick();
            check(victim.getHealth() == victim.getMaxHealth(), "No hitscan shortcut before swept segment reaches victim");
            CompoundTag saved = bullet.saveWithoutId(new CompoundTag());
            var loaded = EnemyEntities.WALKER_PROJECTILE.get().create(h.getLevel());
            check(loaded != null, "reload projectile factory"); loaded.load(saved);
            check(loaded.getKind() == Kind.MACHINE_GUN && loaded.getFlightAge() == 1 && loaded.getDamage() == 3,
                    "Variant, age and damage survive NBT");
            check(saved.getUUID("Owner").equals(shooter.getUUID()), "Shooter UUID persists for attribution");
            loaded.tick();
            check(loaded.isRemoved() && victim.getHealth() == victim.getMaxHealth() - 3, "Reloaded fast bullet hits exactly once");
        } finally { victim.discard(); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void machineGunDoesNotTunnelThroughWall(GameTestHelper h) {
        Vec3 base = origin(h);
        FallenWalkerEntity shooter = walker(h);
        var victim = mob(h, EntityType.COW, base.add(4.6, 0, 0));
        Map<BlockPos, BlockState> blocks = wall(h.getLevel(), base);
        try {
            var bullet = shell(h, shooter, Kind.MACHINE_GUN, base.add(0, 1, 0), new Vec3(8, 0, 0));
            bullet.tick();
            check(bullet.isRemoved() && victim.getHealth() == victim.getMaxHealth(), "Block wins before entity on same fast swept segment");
        } finally { victim.discard(); blocks.forEach(h.getLevel()::setBlockAndUpdate); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void bodyNeverInheritsCoreMultiplierOrDirectionLegDamage(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h);
        entity.debugBreakLeg(Leg.LEFT_FRONT);
        stationaryTick(entity, FallenWalkerEntity.TIMINGS.collapse());
        check(entity.isCoreExposed(), "exposure fixture");
        check(entity.hurt(entity.damageSources().generic(), 10), "Ordinary body hurt accepted");
        check(entity.getHealth() == 598 && entity.getBrokenLegMask() == 1, "Ordinary hit is armored BODY even while core open");
        check(entity.getLegHealth(Leg.RIGHT_FRONT) == 80, "No source-direction guess consumes another leg");
        entity.invulnerableTime = 0;
        var core = new WalkerHitGeometry.Hit(WalkerHitGeometry.Zone.CORE, entity.position(), new Vec3(0, 1, 0), 1, 0.5, 0);
        var source = entity.damageSources().generic();
        check(entity.hurtGeometry(core, source, 10) && entity.getHealth() == 578, "Only explicit exposed CORE hit receives x2");
        check(entity.getLastDamageSource() == source, "DamageSource identity survives geometry adapter");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void exactLegHitAndClosedCoreFallback(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h);
        var core = new WalkerHitGeometry.Hit(WalkerHitGeometry.Zone.CORE, entity.position(), new Vec3(0, 1, 0), 1, 0.5, 0);
        check(entity.hurtGeometry(core, entity.damageSources().generic(), 10) && entity.getHealth() == 598,
                "A stale explicit CORE hit cannot bypass closed core gate");
        entity.invulnerableTime = 0;
        var leg = new WalkerHitGeometry.Hit(WalkerHitGeometry.Zone.LEG_4, entity.position(), new Vec3(0, 1, 0), 1, 0.5, 0);
        check(entity.hurtGeometry(leg, entity.damageSources().generic(), 80), "Exact leg damage accepted");
        check(entity.getBrokenLegMask() == 16 && entity.getLegHealth(Leg.RIGHT_MIDDLE) == 0, "Only selected leg loses armor");
        check(entity.getLegHealth(Leg.LEFT_FRONT) == 80, "Other legs untouched");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void phaseGatesPreventEveryWeaponAndInterruptCharge(GameTestHelper h) {
        for (Phase phase : Phase.values()) {
            if (phase == Phase.ACTIVE) continue;
            FallenWalkerEntity entity = walker(h); phase(entity, phase); entity.setNoAi(false);
            var target = mob(h, EntityType.COW, entity.position().add(0, 0, 15));
            AABB area = entity.getBoundingBox().inflate(50);
            int before = h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, area).size();
            try {
                entity.setTarget(target);
                for (int i = 0; i < 60; ++i) entity.getCombatAI().tick();
                check(h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, area).size() == before,
                        "No projectile launched in phase " + phase);
                check(target.getHealth() == target.getMaxHealth(), "No EMP/direct damage in phase " + phase);
            } finally { target.discard(); }
        }
        // Stage an in-progress charge, then damage armor before its firing boundary.
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var target = mob(h, EntityType.COW, entity.position().add(0, 0, 18));
        try {
            entity.setTarget(target);
            int waited = 0;
            while (entity.getWalkerAction() != com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.FIRE_ENTER && waited++ < 150)
                stationaryTick(entity, 1);
            check(entity.getWalkerAction() == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.FIRE_ENTER, "Real cannon warning started");
            stationaryTick(entity, 10);
            entity.debugBreakLeg(Leg.LEFT_REAR);
            int before = h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50)).size();
            stationaryTick(entity, 45);
            check(entity.getPhase() == Phase.COLLAPSING && h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class,
                    entity.getBoundingBox().inflate(50)).size() == before, "Break cancels pending fire, rather than delaying an invisible shot");
        } finally {
            target.discard();
            for (var projectile : h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50)))
                if (projectile.getOwner() == entity) projectile.discard();
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void teamFilterSurvivesOwnerUnload(GameTestHelper h) {
        FallenWalkerEntity shooter = walker(h);
        Vec3 base = origin(h);
        var ally = mob(h, EntityType.COW, base.add(3, 0, 0));
        var enemy = mob(h, EntityType.COW, base.add(6, 0, 0));
        var scoreboard = h.getLevel().getScoreboard();
        PlayerTeam team = scoreboard.addPlayerTeam("walker_" + UUID.randomUUID().toString().substring(0, 8));
        scoreboard.addPlayerToTeam(shooter.getScoreboardName(), team);
        scoreboard.addPlayerToTeam(ally.getScoreboardName(), team);
        try {
            check(!WalkerCombatRules.canDamage(shooter, shooter.getUUID(), team.getName(), ally), "Targeting rejects teammates");
            var bullet = shell(h, shooter, Kind.MACHINE_GUN, base.add(0, 1, 0), new Vec3(2.4, 0, 0));
            var loaded = EnemyEntities.WALKER_PROJECTILE.get().create(h.getLevel());
            check(loaded != null, "reload factory"); loaded.load(bullet.saveWithoutId(new CompoundTag()));
            check(loaded.getOwner() == null, "Owner intentionally not tracked in this test");
            tick(loaded, 4);
            check(ally.getHealth() == ally.getMaxHealth(), "Saved team protects ally even when owner cannot resolve");
            check(enemy.getHealth() == enemy.getMaxHealth() - 3, "Enemy beyond teammate remains hittable");
        } finally { ally.discard(); enemy.discard(); scoreboard.removePlayerTeam(team); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void turretIsRateLimitedAndSaved(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var target = mob(h, EntityType.COW, entity.position().add(-20, 8, 5));
        try {
            entity.setTarget(target);
            float yaw = entity.getTurretYaw(1), pitch = entity.getTurretPitch(1);
            entity.getCombatAI().tick();
            check(Math.abs(entity.getTurretYaw(1) - yaw) <= WalkerCombatAI.YAW_SPEED + 0.001, "Yaw slew limit");
            check(Math.abs(entity.getTurretPitch(1) - pitch) <= WalkerCombatAI.PITCH_SPEED + 0.001, "Pitch slew limit");
            for (int i = 0; i < 80; ++i) entity.getCombatAI().tick();
            check(Math.abs(entity.getTurretYaw(1)) <= WalkerCombatAI.MAX_YAW, "Mechanical yaw bounds");
            check(entity.getTurretPitch(1) >= WalkerCombatAI.MIN_PITCH && entity.getTurretPitch(1) <= WalkerCombatAI.MAX_PITCH,
                    "Mechanical pitch bounds");
            var loaded = walker(h); loaded.load(entity.saveWithoutId(new CompoundTag()));
            check(loaded.getTurretYaw(1) == entity.getTurretYaw(1) && loaded.getTurretPitch(1) == entity.getTurretPitch(1), "Aim survives NBT");
            check(loaded.getWalkerAction() == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.IDLE,
                    "Loading a weapon state requires a fresh warning");
        } finally { target.discard(); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void empWarnsThenRespectsWall(GameTestHelper h) {
        Vec3 base = origin(h);
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var front = mob(h, EntityType.COW, base.add(1.5, 0, 1));
        var behind = mob(h, EntityType.COW, base.add(4.6, 0, 0));
        Map<BlockPos, BlockState> blocks = wall(h.getLevel(), base);
        try {
            entity.setTarget(front);
            int waited = 0;
            while (entity.getWalkerAction() != com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP && waited++ < 100)
                stationaryTick(entity, 1);
            check(entity.getWalkerAction() == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP, "Close enemy triggers EMP warning");
            float frontHealth = front.getHealth();
            while (entity.getAnimationElapsedTicks() < WalkerCombatAI.EMP_WARNING_TICKS) stationaryTick(entity, 1);
            check(front.getHealth() == frontHealth, "EMP does not damage during warning");
            stationaryTick(entity, 1);
            check(front.getHealth() < frontHealth && front.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Pulse damages and slows visible nearby enemy");
            check(behind.getHealth() == behind.getMaxHealth(), "EMP cannot damage through solid wall");
        } finally {
            front.discard(); behind.discard(); blocks.forEach(h.getLevel()::setBlockAndUpdate);
            for (var projectile : h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50)))
                if (projectile.getOwner() == entity) projectile.discard();
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void cannonSchedulerLaunchesFromAnimatedMuzzle(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var target = mob(h, EntityType.COW, entity.position().add(0, 0, 25));
        try {
            entity.setTarget(target);
            int waited = 0;
            while (!(entity.getWalkerAction() == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.FIRE_ENTER
                    && entity.getAnimationElapsedTicks() == FallenWalkerEntity.CANNON_WARNING_TICKS) && waited++ < 180)
                stationaryTick(entity, 1);
            check(waited < 180, "Cannon charges on a valid target");
            var pose = entity.getCombatAI().worldPose();
            check(pose == entity.getCombatAI().worldPose(), "Repeated shotgun queries reuse identical pose/bounds object");
            var muzzle = pose.socket(com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler.Socket.CANNON_MUZZLE);
            float health = target.getHealth();
            stationaryTick(entity, 1);
            var shells = h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50),
                    p -> p.getOwner() == entity && p.getKind() == Kind.CANNON);
            check(shells.size() == 1, "One charge emits exactly one real shell");
            check(shells.getFirst().position().distanceTo(muzzle.position()) < 0.2, "Launch uses sampled animated barrel muzzle");
            check(target.getHealth() == health, "Emission itself does not apply teleport damage at target");
            check(shells.getFirst().getDeltaMovement().lengthSqr() > 1, "Shell carries travel velocity");
            var previous = entity.getCombatAI().worldPose();
            entity.setPos(entity.position().add(1, 0, 0));
            check(previous != entity.getCombatAI().worldPose(), "Position change invalidates cache within same game tick");
        } finally {
            target.discard();
            for (var projectile : h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50)))
                if (projectile.getOwner() == entity) projectile.discard();
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void cannonTelegraphSyncKeepsExactLockAndClearsOnCancellation(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var target = mob(h, EntityType.COW, entity.position().add(0.123456789, 0.234567891, 27.345678912));
        try {
            check(entity.getCannonTarget().isEmpty(), "No telegraph before a charge");
            entity.setTarget(target);
            int waited = 0;
            while (entity.getCannonTarget().isEmpty() && waited++ < 150) stationaryTick(entity, 1);
            Vec3 expected = target.getBoundingBox().getCenter();
            check(entity.getCannonTarget().orElseThrow().equals(expected), "Synced lock retains exact doubles, not block or float coordinates");
            var tracked = walker(h);
            tracked.getEntityData().assignValues(entity.getEntityData().getNonDefaultValues());
            check(tracked.getCannonTarget().orElseThrow().equals(expected), "Late tracker receives the exact pending warning target");
            target.setPos(target.position().add(2, 0, 0));
            stationaryTick(entity, 1);
            check(entity.getCannonTarget().orElseThrow().equals(expected), "Warning point remains locked instead of following the target");
            var loaded = walker(h); loaded.load(entity.saveWithoutId(new CompoundTag()));
            check(loaded.getCannonTarget().isEmpty(), "Reload cancels charge and never restores a stale telegraph");
            entity.setNoAi(true); stationaryTick(entity, 1);
            check(entity.getCannonTarget().isEmpty(), "Interruption clears telegraph along with pending charge");
            tracked.getEntityData().assignValues(entity.getEntityData().getNonDefaultValues());
            // A normal tracking update includes dirty reset-to-default entries, not only non-default values.
            var dirty = entity.getEntityData().packDirty();
            if (dirty != null) tracked.getEntityData().assignValues(dirty);
            check(tracked.getCannonTarget().isEmpty(), "Tracking clear removes a previously displayed warning");
        } finally { target.discard(); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void machineGunSchedulerHitsFrontGolemAtBothScales(GameTestHelper h) {
        for (double scale : new double[] {1, 2}) {
            FallenWalkerEntity entity = walker(h);
            entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(scale);
            entity.refreshDimensions(); entity.setNoAi(false); entity.setYRot(0); entity.yBodyRot = 0; entity.yHeadRot = 0;
            // Reproduce old z+9 smoke, then exercise the enlarged z+18 scenario.
            var target = mob(h, EntityType.IRON_GOLEM, entity.position().add(0, 0, 9 * scale));
            try {
                entity.setTarget(target);
                boolean emitted = false;
                for (int age = 0; age < 58; ++age) {
                    stationaryTick(entity, 1);
                    for (var projectile : h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class,
                            entity.getBoundingBox().inflate(50), p -> p.getOwner() == entity)) {
                        check(projectile.getKind() == Kind.MACHINE_GUN, "Close ready burst wins before cannon; scale=" + scale);
                        emitted = true;
                        projectile.tick();
                    }
                }
                var muzzle = entity.getCombatAI().worldPose().socket(
                        com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler.Socket.MACHINE_GUN_MUZZLE);
                check(emitted, "Real AI must emit MG at front: scale=" + scale + " action=" + entity.getWalkerAction()
                        + " bodyYaw=" + entity.yBodyRot + " muzzle=" + muzzle);
                check(target.getHealth() < target.getMaxHealth(), "Scheduled travelling MG must damage front golem before EMP; scale=" + scale);
            } finally {
                target.discard();
                for (var projectile : h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50)))
                    if (projectile.getOwner() == entity) projectile.discard();
            }
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void enlargedEmpHitsBeyondOldRadiusButNotOutsideNewRadius(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var inside = mob(h, EntityType.COW, entity.position().add(12, 0, 0));
        var outside = mob(h, EntityType.COW, entity.position().add(15, 0, 0));
        try {
            check(entity.effectiveEmpRadius() == 14, "Default world EMP radius is 14");
            entity.setTarget(inside);
            int waited = 0;
            while (entity.getWalkerAction() != com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP && waited++ < 100)
                stationaryTick(entity, 1);
            check(waited < 100, "Scaled trigger reaches target outside old radius");
            while (entity.getAnimationElapsedTicks() < WalkerCombatAI.EMP_WARNING_TICKS) stationaryTick(entity, 1);
            check(inside.getHealth() == inside.getMaxHealth(), "Scaled EMP still warns before damage");
            stationaryTick(entity, 1);
            check(inside.getHealth() < inside.getMaxHealth(), "Scaled pulse reaches visible target at 12");
            check(outside.getHealth() == outside.getMaxHealth(), "Scaled pulse stops before target at 15");
        } finally { inside.discard(); outside.discard(); }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void noAiCancelsEmpAndThawRequiresFreshWarning(GameTestHelper h) {
        FallenWalkerEntity entity = walker(h); entity.setNoAi(false);
        var target = mob(h, EntityType.COW, entity.position().add(4.5, 0, 1));
        try {
            entity.setTarget(target);
            int waited = 0;
            while (entity.getWalkerAction() != com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP && waited++ < 100)
                stationaryTick(entity, 1);
            check(entity.getWalkerAction() == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP, "EMP fixture starts");
            while (entity.getAnimationElapsedTicks() < 29) stationaryTick(entity, 1);
            float health = target.getHealth();
            entity.setNoAi(true);
            stationaryTick(entity, 1); // Old behavior left EMP at age 30, ready to pulse immediately on thaw.
            check(entity.getWalkerAction() == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.IDLE,
                    "NoAI immediately cancels active weapon action as well as internal charge");
            entity.setNoAi(false); entity.setTarget(target);
            stationaryTick(entity, 1);
            check(target.getHealth() == health, "Thaw cannot fire at old EMP boundary without fresh warning");
            waited = 0;
            while (entity.getWalkerAction() != com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP && waited++ < 250)
                stationaryTick(entity, 1);
            check(waited < 250, "EMP can recover after interruption and cooldown");
            while (entity.getAnimationElapsedTicks() < WalkerCombatAI.EMP_WARNING_TICKS) stationaryTick(entity, 1);
            check(target.getHealth() == health, "Recovered EMP honors entire new warning duration");
            stationaryTick(entity, 1);
            check(target.getHealth() < health, "Fresh fully warned EMP still works");
        } finally {
            target.discard();
            for (var projectile : h.getLevel().getEntitiesOfClass(WalkerProjectileEntity.class, entity.getBoundingBox().inflate(50)))
                if (projectile.getOwner() == entity) projectile.discard();
        }
        h.succeed();
    }
}
