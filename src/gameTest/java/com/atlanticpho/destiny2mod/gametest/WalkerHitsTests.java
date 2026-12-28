package com.atlanticpho.destiny2mod.gametest;

import java.util.function.Predicate;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Calls the real Mixin-transformed ProjectileUtil overloads with entities registered in a
 * ServerLevel. Geometry trace is used only to establish ray fixtures and expected surfaces;
 * calling only that helper would never detect a missing wrapper/injector or broad-phase bug.
 * No test edits production geometry, substitutes boxes, or launches a separate Java process.
 */
@GameTestHolder("destiny2mod_walker")
@PrefixGameTestTemplate(false)
public final class WalkerHitsTests {
    private static final double EPSILON_SQUARED = 1.0e-8;
    private static final int GRID = 32;
    private record Ray(Vec3 from, Vec3 to) {
        Ray reverse() { return new Ray(to, from); }
        Vec3 direction() { return to.subtract(from).normalize(); }
        AABB narrowSearch() { return new AABB(from, to).inflate(0.025); }
    }
    private record Fixture(Ray ray, WalkerHitGeometry.Hit hit) {}

    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }

    private static FallenWalkerEntity walker(GameTestHelper helper, float yaw, boolean exposed) {
        FallenWalkerEntity walker = EnemyEntities.FALLEN_WALKER.get().create(helper.getLevel());
        check(walker != null, "Registered Walker factory");
        walker.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 20, 1))));
        walker.setNoAi(true);
        walker.setNoGravity(true);
        if (exposed) {
            CompoundTag saved = walker.saveWithoutId(new CompoundTag());
            saved.getCompound("Walker").putString("Phase", "EXPOSED");
            saved.getCompound("Walker").putInt("Elapsed", 80);
            walker.load(saved);
            check(walker.isCoreExposed(), "Exposed lifecycle fixture");
        }
        walker.setYRot(yaw);
        walker.yBodyRot = yaw;
        check(helper.getLevel().addFreshEntity(walker), "Walker is in the real broad-phase index");
        return walker;
    }

    private static Entity projectile(GameTestHelper helper, Ray ray) {
        var projectile = EntityType.SNOWBALL.create(helper.getLevel());
        check(projectile != null, "Vanilla projectile fixture");
        projectile.setPos(ray.from());
        return projectile; // Query source only; do not tick or spawn another networked projectile.
    }

    private static EntityHitResult levelHit(GameTestHelper helper, Entity projectile, Ray ray,
                                             AABB search, Predicate<Entity> candidates) {
        // Exact seven-argument overload targeted by WalkerProjectileTraceMixin.
        return ProjectileUtil.getEntityHitResult(helper.getLevel(), projectile, ray.from(), ray.to(), search, candidates, 0.0F);
    }

    private static EntityHitResult entityHit(Entity projectile, Ray ray, AABB search, Predicate<Entity> candidates) {
        // Exact overload with AABB.contains as well as AABB.clip WrapOperation sites.
        return ProjectileUtil.getEntityHitResult(projectile, ray.from(), ray.to(), search, candidates,
                ray.from().distanceToSqr(ray.to()) + 1);
    }

    /** Interior grid columns avoid sampling only AABB edges. Rays cross the full posed asset.
     * Search is bounded and a missing required fixture fails, rather than silently skipping.
     */
    private static Ray gridRay(AABB bounds, int axis, int u, int v) {
        double x = bounds.minX + (bounds.maxX - bounds.minX) * (u + 0.5) / GRID;
        double y = bounds.minY + (bounds.maxY - bounds.minY) * (v + 0.5) / GRID;
        if (axis == 2) return new Ray(new Vec3(x, y, bounds.minZ - 2), new Vec3(x, y, bounds.maxZ + 2));
        double z = bounds.minZ + (bounds.maxZ - bounds.minZ) * (u + 0.5) / GRID;
        if (axis == 0) return new Ray(new Vec3(bounds.minX - 2, y, z), new Vec3(bounds.maxX + 2, y, z));
        z = bounds.minZ + (bounds.maxZ - bounds.minZ) * (v + 0.5) / GRID;
        return new Ray(new Vec3(x, bounds.minY - 2, z), new Vec3(x, bounds.maxY + 2, z));
    }

    private static Fixture outsideLimb(FallenWalkerEntity walker) {
        AABB posed = walker.getCombatAI().worldPose().bounds();
        AABB movement = walker.getBoundingBox();
        // Horizontal rays make the ordinary-body occlusion fixture below unambiguous.
        // A complete ray may cross the movement box AFTER entering an external foot. Test
        // both directions and stop just inside the actual surface, as a moving projectile
        // would. Feet may be BODY: armor zone labels do not define geometric extension.
        for (int axis : new int[] { 2, 0 }) for (int u = 0; u < GRID; u++) for (int v = 0; v < GRID; v++) {
            Ray full = gridRay(posed, axis, u, v);
            for (Ray ray : new Ray[] { full, full.reverse() }) {
                var first = WalkerCombatHits.trace(walker, ray.from(), ray.to());
                if (first.isEmpty()) continue;
                Ray external = new Ray(ray.from(), first.get().point().add(ray.direction().scale(0.01)));
                if (external.narrowSearch().intersects(movement)) continue;
                var hit = WalkerCombatHits.trace(walker, external.from(), external.to());
                if (hit.isPresent()) return new Fixture(external, hit.get());
            }
        }
        throw new AssertionError("No real external surface: clip=" + walker.getAnimationClip()
                + " yaw=" + walker.yBodyRot + " posed=" + posed + " movement=" + movement);
    }

    private static Fixture solidSurface(FallenWalkerEntity walker) {
        AABB posed = walker.getCombatAI().worldPose().bounds();
        for (int u = 0; u < GRID; u++) for (int v = 0; v < GRID; v++) {
            Ray ray = gridRay(posed, 2, u, v);
            var coarse = walker.getBoundingBox().inflate(walker.getPickRadius()).clip(ray.from(), ray.to());
            var precise = WalkerCombatHits.trace(walker, ray.from(), ray.to());
            if (coarse.isPresent() && precise.isPresent() && coarse.get().distanceToSqr(precise.get().point()) > 0.01)
                return new Fixture(ray, precise.get());
        }
        throw new AssertionError("Need a real surface that differs from the vanilla movement-box entry");
    }

    private static Ray emptyGap(FallenWalkerEntity walker) {
        AABB movement = walker.getBoundingBox();
        for (int axis : new int[] { 2, 0, 1 }) for (int u = 0; u < GRID; u++) for (int v = 0; v < GRID; v++) {
            Ray ray = gridRay(movement, axis, u, v);
            if (WalkerCombatHits.trace(walker, ray.from(), ray.to()).isEmpty()) return ray;
        }
        throw new AssertionError("Need an actual empty ray through the movement AABB, not a ray missing the whole entity");
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void realClipWrapperUsesCubeSurface(GameTestHelper helper) {
        var walker = walker(helper, 23, false);
        try {
            Fixture fixture = solidSurface(walker);
            Ray ray = fixture.ray();
            Entity projectile = projectile(helper, ray);
            AABB search = ray.narrowSearch().minmax(walker.getBoundingBox());
            EntityHitResult hit = entityHit(projectile, ray, search, candidate -> candidate == walker);
            check(hit != null && hit.getEntity() == walker, "Actual ProjectileUtil wrapper finds indexed Walker");
            check(hit.getLocation().distanceToSqr(fixture.hit().point()) < EPSILON_SQUARED,
                    "Returned location is the actual cube surface, not the vanilla movement box or entity origin");
        } finally { walker.discard(); }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void dynamicOutsideLimbThroughRealProjectileUtil(GameTestHelper helper) {
        // Different orientations and exposed animation exercise the current world-pose path.
        for (boolean exposed : new boolean[] { false, true }) {
            var walker = walker(helper, exposed ? 37 : 45, exposed);
            try {
                check(Math.abs(walker.getScale() - 2.0F) < 1.0e-6,
                        "Registered Walker default SCALE must be 2; do not silently test the old unit-scale model");
                var base = walker.getType().getDimensions();
                var scaled = walker.getDimensions(walker.getPose());
                check(base.width() == 6.0F && base.height() == 4.0F,
                        "Registered unscaled Walker dimensions remain 6x4: " + base);
                check(scaled.width() == 12.0F && scaled.height() == 8.0F,
                        "Current pose dimensions resolve SCALE=2 to 12x8: " + scaled);
                // Do not tick or refreshDimensions in the fixture: immediate world queries
                // must see the same scale as server hit geometry and the rendered entity.
                check(Math.abs(walker.getBoundingBox().getXsize() - 12.0) < 1.0e-5
                                && Math.abs(walker.getBoundingBox().getZsize() - 12.0) < 1.0e-5
                                && Math.abs(walker.getBoundingBox().getYsize() - 8.0) < 1.0e-5,
                        "Freshly joined Walker must have 12x8x12 AABB before first tick; exposed=" + exposed
                                + " scale=" + walker.getScale() + " calculated=" + scaled
                                + " actual=" + walker.getBoundingBox());
                Fixture fixture = outsideLimb(walker);
                Ray ray = fixture.ray();
                Entity projectile = projectile(helper, ray);
                AABB search = ray.narrowSearch();
                check(!search.intersects(walker.getBoundingBox()), "The movement-box broad phase really misses this limb");
                check(helper.getLevel().getEntities(projectile, search, candidate -> candidate == walker).isEmpty(),
                        "A direct vanilla candidate lookup cannot find the Walker");
                EntityHitResult hit = levelHit(helper, projectile, ray, search, candidate -> candidate == walker);
                check(hit != null && hit.getEntity() == walker, "Return injector adds the animated external limb candidate");
                check(hit.getLocation().distanceToSqr(fixture.hit().point()) < EPSILON_SQUARED,
                        "External limb has the correct world-space entry point");
                check(levelHit(helper, projectile, ray, search, candidate -> false) == null, "Extension respects the original predicate");
                Vec3 beforeSurface = fixture.hit().point().subtract(ray.direction().scale(0.05));
                Ray clipped = new Ray(ray.from(), beforeSurface);
                check(levelHit(helper, projectile, clipped, search, candidate -> candidate == walker) == null,
                        "An earlier block-clipped endpoint cannot be extended through a wall by the injector");
            } finally { walker.discard(); }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void gapsAndInsideEmptySpaceDoNotBecomeHits(GameTestHelper helper) {
        var walker = walker(helper, 0, false);
        try {
            Ray gap = emptyGap(walker);
            Entity projectile = projectile(helper, gap);
            AABB search = gap.narrowSearch().minmax(walker.getBoundingBox());
            check(walker.getBoundingBox().clip(gap.from(), gap.to()).isPresent(), "Coarse movement box would be hit");
            check(entityHit(projectile, gap, search, candidate -> candidate == walker) == null,
                    "Real AABB.clip wrapper lets the ray pass through model gaps");
            check(levelHit(helper, projectile, gap, search, candidate -> candidate == walker) == null,
                    "Return injector must not reintroduce a coarse-box false positive");
            Ray fromInside = new Ray(gap.from().lerp(gap.to(), 0.5), gap.to());
            check(walker.getBoundingBox().contains(fromInside.from()), "Start is inside movement AABB");
            check(entityHit(projectile, fromInside, search, candidate -> candidate == walker) == null,
                    "Real AABB.contains wrapper rejects empty space inside the movement box");
        } finally { walker.discard(); }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void nearestOrdinaryBodyOccludesExtendedLimb(GameTestHelper helper) {
        var walker = walker(helper, 45, false);
        Mob blocker = EntityType.COW.create(helper.getLevel());
        check(blocker != null, "Ordinary body factory");
        try {
            Fixture fixture = outsideLimb(walker);
            Ray ray = fixture.ray();
            Entity projectile = projectile(helper, ray);
            // Its leading surface is nearer, but its origin is farther than the Walker hit.
            // Comparing EntityHitResult(entity).getLocation() would incorrectly choose Walker.
            Vec3 blockerOrigin = fixture.hit().point().add(ray.direction().scale(0.15)).add(0, -0.1, 0);
            blocker.setPos(blockerOrigin);
            blocker.setNoAi(true);
            blocker.setNoGravity(true);
            check(helper.getLevel().addFreshEntity(blocker), "Ordinary occluding body indexed");
            Vec3 entry = blocker.getBoundingBox().clip(ray.from(), ray.to()).orElseThrow();
            check(ray.from().distanceToSqr(entry) < ray.from().distanceToSqr(fixture.hit().point()), "Blocker surface really is nearer");
            check(ray.from().distanceToSqr(blocker.position()) > ray.from().distanceToSqr(fixture.hit().point()),
                    "Counterexample distinguishes surface distance from entity-origin distance");
            Predicate<Entity> candidates = candidate -> candidate == walker || candidate == blocker;
            EntityHitResult hit = levelHit(helper, projectile, ray, ray.narrowSearch(), candidates);
            check(hit != null && hit.getEntity() == blocker, "Nearest ordinary body must shield the extended Walker limb");
            blocker.setPos(blockerOrigin.add(ray.direction().scale(2)));
            hit = levelHit(helper, projectile, ray, ray.narrowSearch(), candidates);
            check(hit != null && hit.getEntity() == walker, "A farther body does not shield the Walker");
        } finally { blocker.discard(); walker.discard(); }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void nearestWalkerBodyShieldsExposedCore(GameTestHelper helper) {
        var walker = walker(helper, 0, true);
        try {
            AABB posed = walker.getCombatAI().worldPose().bounds();
            Fixture shielded = null;
            // Establish that this same segment can reach a core from its open side while the
            // opposite direction encounters BODY first. This is not an exposed=>headshot test.
            search:
            for (int axis : new int[] { 2, 0, 1 }) for (int u = 0; u < GRID; u++) for (int v = 0; v < GRID; v++) {
                Ray ray = gridRay(posed, axis, u, v);
                var first = WalkerCombatHits.trace(walker, ray.from(), ray.to());
                if (first.isEmpty()) continue;
                Ray reverse = ray.reverse();
                var frontBody = WalkerCombatHits.trace(walker, reverse.from(), reverse.to());
                if (frontBody.isEmpty()) continue;
                if (first.get().zone() == WalkerHitGeometry.Zone.CORE && frontBody.get().zone() == WalkerHitGeometry.Zone.BODY) {
                    shielded = new Fixture(reverse, frontBody.get());
                    break search;
                }
                if (first.get().zone() == WalkerHitGeometry.Zone.BODY && frontBody.get().zone() == WalkerHitGeometry.Zone.CORE) {
                    shielded = new Fixture(ray, first.get());
                    break search;
                }
            }
            check(shielded != null, "Need actual BODY/Core occlusion in the packaged exposed pose");
            Ray ray = shielded.ray();
            Entity projectile = projectile(helper, ray);
            AABB search = ray.narrowSearch().minmax(walker.getBoundingBox());
            EntityHitResult hit = entityHit(projectile, ray, search, candidate -> candidate == walker);
            check(hit != null && hit.getEntity() == walker && hit.getLocation().distanceToSqr(shielded.hit().point()) < EPSILON_SQUARED,
                    "Real wrapper stops on the nearer BODY surface, before the exposed core behind it");
            check(!WalkerCombatHits.precision(walker, hit.getLocation(), shielded.hit()), "BODY occlusion does not award core precision");
        } finally { walker.discard(); }
        helper.succeed();
    }
}
