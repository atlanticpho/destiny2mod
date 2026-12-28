package com.atlanticpho.destiny2mod.gametest;

import java.util.UUID;
import com.mojang.authlib.GameProfile;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerArmor;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Leg;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Phase;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Real registered types, attributes, SynchedEntityData and vanilla save/load.
 * Entities are deliberately untracked: tick them explicitly, with no concurrent world AI.
 * These are server tests, not a visual/multiplayer transport acceptance test.
 */
@GameTestHolder("destiny2mod_walker")
@PrefixGameTestTemplate(false)
public final class WalkerIntegrationTests {
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static FallenWalkerEntity walker(GameTestHelper helper) {
        FallenWalkerEntity entity = EnemyEntities.FALLEN_WALKER.get().create(helper.getLevel());
        check(entity != null, "Registered walker factory constructs entity");
        entity.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 20, 1))));
        entity.setNoAi(true);
        return entity;
    }
    private static void ticks(FallenWalkerEntity entity, int ticks) {
        for (int i = 0; i < ticks; i++) {
            // Isolate lifecycle timing from terrain; landing is asserted separately below.
            entity.setNoGravity(true);
            entity.setDeltaMovement(Vec3.ZERO);
            entity.tick();
        }
    }
    private static FallenWalkerEntity reload(GameTestHelper helper, FallenWalkerEntity entity) {
        FallenWalkerEntity result = walker(helper);
        result.load(entity.saveWithoutId(new CompoundTag()));
        return result;
    }

    @GameTest(template = "empty")
    public static void attributesAndIndependentArmor(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        check(entity.getMaxHealth() == 600 && entity.getHealth() == 600, "Registered max/current HP");
        check(entity.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0.12, "Slow movement attribute");
        check(entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) == 1, "Heavy body resists knockback");
        check(entity.getScale() == 2, "Default scale attribute doubles Walker");
        check(entity.tickCount == 0, "Check constructor dimensions before any entity tick");
        check(entity.getBbWidth() == 12 && entity.getBbHeight() == 8, "New factory entity immediately scales base 6x4 exactly once");
        check(Math.abs(entity.getBoundingBox().getXsize() - 12) < 1.0e-5
                        && Math.abs(entity.getBoundingBox().getYsize() - 8) < 1.0e-5
                        && Math.abs(entity.getBoundingBox().getZsize() - 12) < 1.0e-5,
                "Initial physical AABB is 12x8x12 without test-side refresh or world insertion");
        check(entity.effectiveEmpRadius() == 14 && entity.combatStopDistance() == 24, "Combat distances share physical scale");
        check(entity.damageLeg(Leg.LEFT_FRONT, 20), "Partial hit accepted");
        check(entity.getLegHealth(Leg.LEFT_FRONT) == 60, "Left armor reduced");
        check(entity.getLegHealth(Leg.RIGHT_FRONT) == WalkerArmor.MAX_HP, "Other leg unaffected");
        check(entity.getPhase() == Phase.ACTIVE && entity.getBrokenLegMask() == 0, "Partial hit does not expose core");
        check(!entity.damageLeg(Leg.LEFT_FRONT, Float.NaN), "Non-finite damage rejected");
        check(entity.getHealth() == 600, "Direct armor damage does not silently damage body");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void legacyMissingScaleUsesDefaultAndExplicitScalePersists(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        CompoundTag legacy = entity.saveWithoutId(new CompoundTag());
        // 1.21 vanilla uses "attributes"; keep this fixture compatible with old capitalized saves too.
        for (String key : new String[] {"attributes", "Attributes"}) {
            var list = legacy.getList(key, 10);
            for (int i = list.size() - 1; i >= 0; --i) {
                var attribute = list.getCompound(i);
                if (attribute.getString("id").endsWith("scale") || attribute.getString("Name").endsWith("scale")) list.remove(i);
            }
        }
        var loaded = walker(helper); loaded.load(legacy); loaded.refreshDimensions();
        check(loaded.getScale() == 2 && loaded.getBbWidth() == 12, "Missing legacy scale uses registered default two");
        entity.getAttribute(Attributes.SCALE).setBaseValue(1.5);
        var custom = reload(helper, entity); custom.refreshDimensions();
        check(custom.getScale() == 1.5F && custom.getBbWidth() == 9, "Explicit saved scale is preserved, never multiplied again");
        check(custom.effectiveEmpRadius() == 10.5, "Saved scale drives EMP too");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void staggerReloadAndDuplicateBreak(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        check(entity.debugBreakLeg(Leg.LEFT_FRONT), "First break");
        ticks(entity, 11);
        entity = reload(helper, entity);
        check(entity.getBrokenLegMask() == 1 && entity.getLegHealth(Leg.LEFT_FRONT) == 0, "Broken armor survives NBT");
        check(entity.getPhase() == Phase.COLLAPSING && !entity.isCoreExposed(), "Collapse gate survives NBT");
        check(!entity.debugBreakLeg(Leg.LEFT_FRONT), "Duplicate does not reset phase");
        check(entity.debugBreakLeg(Leg.RIGHT_REAR), "Independent concurrent leg break");
        check(entity.getBrokenLegMask() == 33, "Six-leg bit order preserved");
        ticks(entity, FallenWalkerEntity.TIMINGS.collapse() - 12);
        check(!entity.isCoreExposed(), "Original exposure deadline not early");
        ticks(entity, 1);
        check(entity.isCoreExposed(), "Original deadline not extended by duplicate/concurrent break or reload");
        entity = reload(helper, entity);
        check(entity.isCoreExposed(), "Exposed phase itself survives NBT");
        ticks(entity, FallenWalkerEntity.TIMINGS.exposed());
        check(entity.getPhase() == Phase.RECOVERING && !entity.isCoreExposed(), "Damage gate closes immediately");
        ticks(entity, FallenWalkerEntity.TIMINGS.recovery());
        check(entity.getPhase() == Phase.ACTIVE && entity.getBrokenLegMask() == 33, "Recovery never repairs broken armor");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allSixLegsAndPartialArmorRoundTrip(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        entity.damageLeg(Leg.RIGHT_MIDDLE, 25);
        entity = reload(helper, entity);
        check(entity.getLegHealth(Leg.RIGHT_MIDDLE) == 55, "Partial armor persists independently");
        for (Leg leg : Leg.values()) check(entity.debugBreakLeg(leg), "Every leg can break exactly once");
        entity = reload(helper, entity);
        check(entity.getBrokenLegMask() == 63, "All six bits persist");
        for (Leg leg : Leg.values()) check(!entity.debugBreakLeg(leg) && entity.getLegHealth(leg) == 0, "No repaired or repeatable legs");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void exposedDamageGate(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        check(!entity.damageCore(entity.damageSources().generic(), 10), "Closed core rejects direct core damage");
        entity.debugBreakLeg(Leg.LEFT_MIDDLE);
        ticks(entity, FallenWalkerEntity.TIMINGS.collapse());
        check(entity.damageCore(entity.damageSources().generic(), 10), "Exposed core accepts damage");
        check(entity.getHealth() == 580, "Exposed multiplier changes authoritative LivingEntity HP");
        ticks(entity, FallenWalkerEntity.TIMINGS.exposed());
        check(!entity.damageCore(entity.damageSources().generic(), 10), "Recovering core rejects direct core damage");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void carriedReloadGraceAndLanding(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        UUID carrier = UUID.randomUUID();
        check(entity.beginTransport(carrier) && entity.beginTransport(carrier), "Idempotent ownership");
        check(!entity.beginTransport(UUID.randomUUID()), "Cannot silently steal cargo");
        entity = reload(helper, entity);
        check(entity.isCarried() && entity.getTransportSkiffId().orElseThrow().equals(carrier), "Carrier and phase persist");
        check(entity.getRoll(0) == 0 && entity.getAnimationClip().equals("80BFB5DD") && entity.isNoGravity(),
                "Carried pose restored with no duplicate model rotation");
        check(!entity.debugBreakLeg(Leg.LEFT_FRONT), "Carried damage cannot interrupt transport");
        ticks(entity, 99);
        check(entity.isCarried(), "Full 100-tick reload grace");
        ticks(entity, 1);
        check(entity.getPhase() == Phase.FALLING && entity.getTransportSkiffId().isEmpty(), "Orphan safely released at 100 ticks");
        check(!entity.releaseFromTransport(), "Release cannot replay");
        entity.setOnGround(true);
        ticks(entity, 1);
        check(entity.getPhase() == Phase.LANDING, "Ground collision starts landing");
        ticks(entity, FallenWalkerEntity.TIMINGS.landing() - 2);
        check(entity.getPhase() == Phase.LANDING, "Full source landing clip retained");
        ticks(entity, 1);
        check(entity.getPhase() == Phase.ACTIVE, "Landing eventually activates entity");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void landingImpactOnlyOnTouchdownNotReloadOrTracking(GameTestHelper helper) {
        var entity = new LandingEventWalker(helper);
        check(entity.beginTransport(UUID.randomUUID()) && entity.releaseFromTransport(), "Released falling fixture");
        ticks(entity, 3);
        check(entity.getPhase() == Phase.FALLING && entity.impacts == 0, "Airborne ticks never emit landing event");
        entity.setOnGround(true);
        ticks(entity, 1);
        check(entity.getPhase() == Phase.LANDING && entity.impacts == 1, "Touchdown emits exactly one landing event");
        ticks(entity, 4);
        check(entity.impacts == 1, "Remaining grounded cannot repeat landing event");

        var loaded = new LandingEventWalker(helper);
        loaded.load(entity.saveWithoutId(new CompoundTag()));
        loaded.setOnGround(true);
        ticks(loaded, 5);
        check(loaded.getPhase() == Phase.LANDING && loaded.impacts == 0, "Reloading landed phase cannot replay impact");

        var tracked = new LandingEventWalker(helper);
        tracked.getEntityData().assignValues(entity.getEntityData().getNonDefaultValues());
        check(tracked.getPhase() == Phase.LANDING && tracked.impacts == 0, "Late tracking metadata is not a landing event");
        ticks(loaded, FallenWalkerEntity.TIMINGS.landing());
        check(loaded.getPhase() == Phase.ACTIVE && loaded.impacts == 0, "Finishing saved landing is silent");
        check(loaded.beginTransport(UUID.randomUUID()) && loaded.releaseFromTransport(), "A later transport is independent");
        loaded.setOnGround(true);
        ticks(loaded, 1);
        check(loaded.impacts == 1, "A genuinely new touchdown still emits once after reload");
        helper.succeed();
    }

    /** Observe real production dispatch while still allowing the actual ServerLevel broadcast. */
    private static final class LandingEventWalker extends FallenWalkerEntity {
        private int impacts;
        private LandingEventWalker(GameTestHelper helper) {
            super(EnemyEntities.FALLEN_WALKER.get(), helper.getLevel());
            setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 20, 1))));
            setNoAi(true);
        }
        @Override protected void broadcastLandingImpact() {
            ++impacts;
            super.broadcastLandingImpact();
        }
    }

    @GameTest(template = "empty")
    public static void deathContinuesAfterReload(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        entity.hurt(entity.damageSources().fellOutOfWorld(), 10000);
        check(entity.getPhase() == Phase.DYING && !entity.isCoreExposed(), "Authoritative death begins lifecycle");
        ticks(entity, 10);
        entity = reload(helper, entity);
        check(entity.isDeadOrDying() && entity.getPhase() == Phase.DYING, "Dead HP and phase survive load");
        ticks(entity, FallenWalkerEntity.TIMINGS.death() - 11);
        check(!entity.isRemoved(), "No vanilla 20-tick early removal");
        ticks(entity, 1);
        check(entity.isRemoved(), "Normal death reliably removes entity on lifecycle deadline");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void carrierReturnsDuringGraceAndReleasedFlag(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        var skiff = EnemyEntities.FALLEN_SKIFF.get().create(helper.getLevel());
        check(skiff != null, "Skiff factory");
        skiff.setPos(entity.position().add(0, 5, 0));
        entity.beginTransport(skiff.getUUID());
        ticks(entity, 99);
        check(entity.isCarried(), "Carrier not loaded yet gets grace");
        check(helper.getLevel().addFreshEntity(skiff), "Carrier loads after cargo");
        try {
            ticks(entity, 2);
            check(entity.isCarried(), "Resolved carrier resets missing timer instead of releasing at old deadline");
            CompoundTag tag = skiff.saveWithoutId(new CompoundTag());
            tag.putBoolean("Released", true);
            skiff.load(tag);
            ticks(entity, 1);
            check(entity.getPhase() == Phase.FALLING, "Saved released flag immediately frees stale carried walker");
            check(!entity.isNoGravity() && entity.getTransportSkiffId().isEmpty(), "Release clears physics/ownership");
        } finally { skiff.discard(); }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void creativeTargetRejectedAndSavedChargeCancelled(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        var creative = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "WalkerCreative"));
        creative.setGameMode(GameType.CREATIVE);
        creative.setPos(entity.position().add(0, 0, 5));
        entity.setNoAi(false);
        entity.setTarget(creative);
        ticks(entity, 1);
        check(entity.getTarget() != creative, "Creative player cannot remain a combat target");
        entity.setNoAi(true);
        CompoundTag saved = entity.saveWithoutId(new CompoundTag());
        CompoundTag state = saved.getCompound("Walker");
        state.putString("Action", "FIRE_ENTER");
        state.putInt("Elapsed", FallenWalkerEntity.CANNON_WARNING_TICKS - 1);
        state.putInt("CannonCooldown", 0);
        FallenWalkerEntity restored = walker(helper);
        restored.load(saved);
        check(restored.getPhase() == Phase.ACTIVE && restored.getWalkerAction()
                == com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.IDLE, "Loaded charge requires a new warning");
        check(restored.saveWithoutId(new CompoundTag()).getCompound("Walker").getInt("CannonCooldown")
                >= FallenWalkerEntity.CANNON_WARNING_TICKS, "Reload cannot create an immediate untelegraphed shot");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void transitionPoseSurvivesSaveAndLateTracking(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        entity.debugBreakLeg(Leg.LEFT_FRONT);
        ticks(entity, 7);
        var expected = entity.getCombatAI().localPose(0);
        CompoundTag saved = entity.saveWithoutId(new CompoundTag());
        check(saved.getCompound("Walker").getByteArray("TransitionSource").length > 1500,
                "Interrupted source pose persists as a bounded native skeleton snapshot");
        FallenWalkerEntity loaded = reload(helper, entity);
        var restored = loaded.getCombatAI().localPose(0);
        FallenWalkerEntity tracked = walker(helper);
        // Simulate initial entity metadata delivery to an instance whose lifecycle has never ticked.
        var metadata = entity.getEntityData().getNonDefaultValues();
        check(metadata != null, "Metadata contains action, clock and source snapshot");
        tracked.getEntityData().assignValues(metadata);
        var joined = tracked.getCombatAI().localPose(0);
        check(!tracked.weaponsEnabled(), "Unticked replica reads phase gate from synced metadata");
        for (String bone : expected.boneNames()) {
            var a = expected.localPose(bone); var b = restored.localPose(bone); var c = joined.localPose(bone);
            check(a.translationBlocks().distanceTo(b.translationBlocks()) < 0.00001
                    && a.rotationRadians().distanceTo(b.rotationRadians()) < 0.00001,
                    "Saved blend source retains native pose: " + bone);
            check(a.translationBlocks().distanceTo(c.translationBlocks()) < 0.00001
                    && a.rotationRadians().distanceTo(c.rotationRadians()) < 0.00001,
                    "Late metadata has identical pose without server lifecycle history: " + bone);
        }
        check(entity.getCombatAI().worldPose() == entity.getCombatAI().worldPose(), "Pose read does not advance transition or rebuild geometry");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allSixBrokenRecoverWithoutRepairAndRemainKillable(GameTestHelper helper) {
        FallenWalkerEntity entity = walker(helper);
        for (Leg leg : Leg.values()) check(entity.debugBreakLeg(leg), "Unique break: " + leg);
        ticks(entity, FallenWalkerEntity.TIMINGS.collapse() + FallenWalkerEntity.TIMINGS.exposed()
                + FallenWalkerEntity.TIMINGS.recovery());
        check(entity.getPhase() == Phase.ACTIVE && !entity.isCoreExposed(), "All-broken does not invent a permanent exposed phase");
        entity = reload(helper, entity);
        check(entity.getBrokenLegMask() == 63 && entity.getPhase() == Phase.ACTIVE, "All-six state persists after recovery/reload");
        for (Leg leg : Leg.values()) check(entity.getLegHealth(leg) == 0 && !entity.debugBreakLeg(leg), "No armor repair or repeat stagger");
        float health = entity.getHealth();
        check(entity.hurt(entity.damageSources().generic(), 10) && entity.getHealth() == health - 2,
                "Armored body remains damageable with no remaining breakable legs");
        entity.invulnerableTime = 0;
        check(entity.hurt(entity.damageSources().generic(), 10000) && entity.isDeadOrDying(), "All-broken walker is not immortal");
        helper.succeed();
    }
}
