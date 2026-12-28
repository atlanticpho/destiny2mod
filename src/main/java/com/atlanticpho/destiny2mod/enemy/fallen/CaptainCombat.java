package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.combat.StasisCrystalCombat;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatRules;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Per server Captain. Navigation and cooldown policy belong to Minecraft.
 * 245298 80E1AEFE -> 80E1E4CC, captain_rifle_melee and captain_shock_blades.
 * The +0x28/+0x2c bands are interpreted at the same scale as the rig's root track.
 * No melee_leap or ultra_teleport substitution when the playable bank lacks a role. */
final class CaptainCombat {
    enum Decision { MOVE, HOLD, BLINK, FIRE, CLOSE, FAR }
    private int settleUntil, evadeReady, diveReady, blinkReady;
    // Distinct sources of accepted hits since the last free decision, including hits
    // during a flinch. Bounded per actor, no level scans or per-tick threat objects.
    private final LivingEntity[] attackers = new LivingEntity[4];
    private int attackersUsed, blasts;
    private boolean sheltered;
    private int entryReady = -1;
    private static final double SCALE = 1.5;
    private static final double RIFLE_CLOSE = 2.5 * SCALE, SWORD_CLOSE = 3 * SCALE, SWORD_FAR = 5 * SCALE;
    private int targetId = -1, nextPath, nextSight, nextStep, meleeReady, evadeUntil;
    private boolean sight, backing, pursuing;
    private double pathX, pathY, pathZ;
    private int side;

    void reset() {
        targetId = -1;
        nextPath = nextSight = nextStep = meleeReady = evadeUntil = 0;
        sight = backing = pursuing = false;
        clearThreats();
        sheltered = false;
        entryReady = -1;
        settleUntil = evadeReady = diveReady = blinkReady = 0;
    }

    void lostTarget(FallenInfantryEntity mob) {
        clearThreats();
        sheltered = false;
        if (targetId == -1) return;
        mob.getNavigation().stop();
        targetId = -1;
        backing = pursuing = false;
    }

    void shieldBroken(int readyTick) {
        evadeUntil = readyTick + 24;
        nextStep = 0;
    }

    boolean sameTarget(LivingEntity target) {
        return target != null && target.getId() == targetId;
    }

    boolean canRelease(FallenInfantryEntity mob, LivingEntity target, float yaw) {
        if (!sameTarget(target)) return false;
        double dx = target.getX() - mob.getX(), dz = target.getZ() - mob.getZ();
        double a = Math.toRadians(yaw);
        double forward = dz * Math.cos(a) - dx * Math.sin(a);
        // Don't turn a committed shot around or fire back through our own muzzle.
        var round = CaptainRound.forWeapon(mob.variant().weapon());
        return forward > 0 && forward * forward >= round.coneSq * (dx * dx + dz * dz)
                && round.inRange(mob.distanceToSqr(target));
    }

    Decision decide(FallenInfantryEntity mob, FallenVariant v, LivingEntity target, int cooldown) {
        int now = mob.tickCount;
        boolean sword = v.family().equals("sword");
        if (!sameTarget(target)) {
            mob.getNavigation().stop();
            targetId = target.getId();
            // Acquisition uses the same four-tick aim settle as braking after movement.
            // Give the tracker a facing update before committing the first ranged clip.
            entryReady = sword ? -1 : now + 4;
            settleUntil = 0;
            nextSight = nextPath = nextStep = now;
            pursuing = backing = false;
            side = (mob.getId() & 1) == 0 ? 1 : -1;
        }
        double dx = target.getX() - mob.getX(), dz = target.getZ() - mob.getZ();
        double d2 = mob.distanceToSqr(target);
        if (attackersUsed != 0) {
            boolean moved = blink(mob, target);
            clearThreats();
            if (moved) {
                nextPath = nextSight = nextStep = now + 1;
                pursuing = backing = sight = false;
                settleUntil = now + 4;
                return Decision.BLINK;
            }
        }
        double close = sword ? SWORD_CLOSE : RIFLE_CLOSE;
        boolean evade = now < evadeUntil;
        if (sheltered) {
            // Don't immediately strafe back into fire during the shield-break retreat.
            if ((evade || now < settleUntil) && !mob.getSensing().hasLineOfSight(target)) return Decision.HOLD;
            sheltered = false;
        }
        // Let a rifle finish separating after a shove, unless the opponent closes again.
        boolean strike = !evade && (sword || !backing || d2 <= 4) && now >= meleeReady && mob.onGround() &&
                d2 <= (sword ? SWORD_FAR * SWORD_FAR : close * close);
        var round = sword ? null : CaptainRound.forWeapon(v.weapon());
        boolean ready = !sword && !evade && cooldown <= 4 && round.inRange(d2);
        boolean shoot = ready && cooldown == 0 && now >= entryReady;
        // Only navigation uses cached visibility. Attack start, release and contact require a fresh ray.
        if (now >= nextSight || (strike || shoot) && sight) {
            sight = mob.getSensing().hasLineOfSight(target);
            nextSight = now + 3;
        }
        if (sight && strike) {
            boolean far = d2 > close * close;
            double dy = Math.abs(target.getY() - mob.getY());
            double verticalSlope = sword && !far ? .57735027 : 1.0;
            if (dy * dy <= (dx * dx + dz * dz) * verticalSlope * verticalSlope &&
                    (!far || supported(mob, dx, dz))) {
                meleeReady = now + 34;
                pursuing = backing = false;
                return far ? Decision.FAR : Decision.CLOSE;
            }
        }
        // The preferred band controls footwork between attacks, never a hard ban on
        // close-range fire. Keep separating after contact until clear of melee reach.
        backing = evade || (!sword && sight && (d2 < round.minSq ||
                d2 < (backing ? 25 : close * close) || !ready && d2 < round.nearSq));
        if (sight && ready && !backing) {
            if (settleUntil == 0 && (pursuing || mob.getDeltaMovement().horizontalDistanceSqr() > .0004))
                settleUntil = now + 4;
            pursuing = false;
            if (!shoot || now < settleUntil) return Decision.HOLD;
            settleUntil = 0;
            return Decision.FIRE;
        }
        settleUntil = 0;
        if (!backing && (!sight || d2 > (sword ? 2.8 * 2.8 : round.farSq))) {
            if (!pursuing || now >= nextPath) {
                double x = target.getX() - pathX, y = target.getY() - pathY, z = target.getZ() - pathZ;
                if (!pursuing || mob.getNavigation().isDone() || x*x + y*y + z*z >= 2.25) {
                    pathX = target.getX();
                    pathY = target.getY();
                    pathZ = target.getZ();
                    mob.getNavigation().moveTo(target, sword ? 1.15 : 1);
                }
                pursuing = true;
                nextPath = now + 7 + Math.floorMod(mob.getId(), 5);
            }
        } else {
            pursuing = false;
            mob.getNavigation().stop();
            if (now >= nextStep) {
                side = -side;
                nextStep = now + 15 + Math.floorMod(mob.getId(), 9);
            }
            if (mob.onGround() && (backing || !sword && cooldown > 3)) {
                float forward = backing ? -.85f : 0, lateral = side * (backing ? .38f : .75f);
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len > .001) {
                    double x = (dx * forward + dz * lateral) / len;
                    double z = (dz * forward - dx * lateral) / len;
                    if (safeStep(mob, x, z)) mob.getMoveControl().strafe(forward, lateral);
                    else {
                        side = -side;
                        if (shoot && sight && d2 > 4) {
                            backing = false;
                            return Decision.FIRE;
                        }
                    }
                }
            }
        }
        return Decision.MOVE;
    }

    // 80E13E53: 1347/1353 -> teleport.evade, 1320/1323 -> teleport.dive.
    // Minecraft adapter. One roll per decision, never one roll per shooter.
    void threat(FallenInfantryEntity mob, LivingEntity attacker, DamageSource source) {
        boolean blast = source.is(DamageTypeTags.IS_EXPLOSION);
        if ((!blast && !source.is(DamageTypeTags.IS_PROJECTILE)) || mob.tickCount < blinkReady
                || mob.tickCount < (blast ? diveReady : evadeReady) || !mob.canAttack(attacker)) return;
        int slot = 0;
        while (slot < attackersUsed && attackers[slot] != attacker) slot++;
        if (slot == attackers.length) {
            // Keep the first threats and reserve the last slot for the latest source.
            slot--;
            blasts &= ~(1 << slot);
        } else if (slot == attackersUsed) attackersUsed++;
        attackers[slot] = attacker;
        if (blast) blasts |= 1 << slot;
    }

    private void clearThreats() {
        while (attackersUsed > 0) attackers[--attackersUsed] = null;
        blasts = 0;
    }

    private boolean blink(FallenInfantryEntity mob, LivingEntity target) {
        if (!mob.onGround() || mob.isPassenger() || mob.isVehicle() || mob.isLeashed()
                || mob.isInLiquid() || mob.isFullyFrozen() || StasisCrystalCombat.frozen(mob)
                || SourcePerkBridge.suppressed(mob) || mob.hasEffect(MobEffects.BLINDNESS)) return false;
        LivingEntity primary = null;
        boolean explosive = false;
        for (int i = 0; i < attackersUsed; i++) {
            var attacker = attackers[i];
            if (attacker.level() != mob.level() || !attacker.isAlive() || !mob.canAttack(attacker)
                    || !mob.getSensing().hasLineOfSight(attacker)) {
                attackers[i] = null;
                continue;
            }
            boolean blast = (blasts & (1 << i)) != 0;
            if (primary == null || (blast && !explosive) || (blast == explosive && attacker == target)) {
                primary = attacker;
                explosive = blast;
            }
        }
        if (primary == null) return false;
        double dx = primary.getX() - mob.getX(), dz = primary.getZ() - mob.getZ();
        double distance = Math.sqrt(dx*dx + dz*dz);
        if (distance < .01) return false;
        int now = mob.tickCount;
        // Float slots 87/88 and 90/92. Seconds -> host ticks. No chain or script casts.
        if (explosive) diveReady = now + 500;
        else evadeReady = now + 80;
        var rng = mob.getRandom();
        if (rng.nextFloat() >= (explosive ? .4f : .55f)) return false;
        dx /= distance;
        dz /= distance;
        double lateral = (explosive ? 2 * SCALE : 4) * side;
        double retreat = mob.shield() == 0 ? 2 : 1;
        // The two normal strafes remain available in open terrain. Only take a
        // diagonal or an advance when it actually breaks a line of fire.
        landing = null;
        bestExposure = Integer.MAX_VALUE;
        retries = 2;
        double spareX = 0, spareZ = 0;
        boolean singleLine = attackersUsed == 1 && primary == target;
        int options = explosive ? 2 : distance >= 8 ? 8 : 4;
        double radiusSq = lateral*lateral + retreat*retreat;
        for (int i = 0; i < options && bestExposure != 0; i++, lateral = -lateral) {
            double across = switch (i / 2) {
                case 0 -> lateral;
                case 1 -> lateral * .5;
                case 2 -> lateral * .8;
                default -> lateral * .4;
            };
            double back = i < 2 ? retreat : Math.sqrt(radiusSq - across*across);
            if (i >= 4) back = -back;
            double x = across*dz - back*dx, z = -across*dx - back*dz;
            var status = consider(mob, target, x, z, i < 2);
            if (status != Landing.OCCUPIED || retries == 0) continue;
            // Try the other side and real cover before spending retries on an exposed flank.
            if (singleLine && i < 2 && candidateScore > 0) {
                spareX = x;
                spareZ = z;
                continue;
            }
            adjacent(mob, target, x, z, dx, dz, distance + back, i < 2);
        }
        if (landing == null && retries > 0 && (spareX != 0 || spareZ != 0))
            adjacent(mob, target, spareX, spareZ, dx, dz, distance + retreat, true);
        if (landing == null) return false;
        Vec3 choice = landing;
        landing = null;
        sheltered = bestExposure == 0;
        mob.getNavigation().stop();
        mob.teleportTo(choice.x, choice.y, choice.z);
        mob.yBodyRot = (float)Math.toDegrees(Math.atan2(target.getZ()-choice.z, target.getX()-choice.x)) - 90;
        mob.setYRot(mob.yBodyRot);
        // 80E10C09 44166D04/3C1660AA interpreted as shared recovery bounds in MC.
        blinkReady = now + 120 + rng.nextInt(81);
        return true;
    }

    private enum Landing { OPEN, OBSTRUCTED, OCCUPIED, SKIPPED }
    private Vec3 landing;
    private int bestExposure, candidateScore, retries;

    private void adjacent(FallenInfantryEntity mob, LivingEntity target, double x, double z,
                          double dx, double dz, double away, boolean flank) {
        // The previous mob is already at its authoritative position this tick.
        // Slide along the firing line to preserve cover without reserving stale cells.
        double gap = mob.getBbWidth() * Math.sqrt(2.0) + .05;
        for (int sign = -1; sign <= 1 && retries > 0 && bestExposure != 0; sign += 2) {
            double sx = x + sign*gap*dx, sz = z + sign*gap*dz;
            double lenSq = sx*sx + sz*sz;
            if (lenSq < 7 || lenSq > 25 || away - sign*gap < 4) continue;
            retries--;
            consider(mob, target, sx, sz, flank);
        }
    }

    private Landing consider(FallenInfantryEntity mob, LivingEntity target, double x, double z, boolean flank) {
        Vec3 candidate = mob.position().add(x, 0, z);
        if (!mob.level().hasChunkAt(BlockPos.containing(candidate))) return Landing.SKIPPED;
        int score = candidateScore = exposure(mob, target, candidate.add(0, mob.getEyeHeight(), 0), bestExposure);
        if (score >= bestExposure || (!flank && score > 0 && landing == null)) return Landing.SKIPPED;
        Landing status = inspectLanding(mob, x, z);
        if (status == Landing.OPEN) {
            landing = candidate;
            bestExposure = score;
        }
        return status;
    }

    private int exposure(FallenInfantryEntity mob, LivingEntity target, Vec3 eye, int best) {
        // One fewer open line wins. Prefer cover from the current target on ties.
        int score = WalkerCombatRules.clearRay(mob.level(), mob, target.getEyePosition(), eye) ? 3 : 0;
        for (int k = 0; k < attackersUsed && score < best; k++) {
            var other = attackers[k];
            if (other != null && other != target &&
                    WalkerCombatRules.clearRay(mob.level(), mob, other.getEyePosition(), eye)) score += 2;
        }
        return score;
    }

    private static Landing inspectLanding(FallenInfantryEntity mob, double x, double z) {
        var level = mob.level();
        var box = mob.getBoundingBox().move(x, 0, z);
        var sweep = mob.getBoundingBox().minmax(box);
        if (!level.hasChunksAt(BlockPos.containing(sweep.minX, sweep.minY, sweep.minZ),
                BlockPos.containing(sweep.maxX, sweep.maxY, sweep.maxZ))
                || !level.getWorldBorder().isWithinBounds(box)
                || !safeStep(mob, x, z) || level.containsAnyLiquid(box)
                || level.getBlockCollisions(mob, box).iterator().hasNext())
            return Landing.OBSTRUCTED;
        // Projectiles, dropped items and effects do not occupy a standing place.
        if (!level.getEntities(mob, box, e -> !e.isSpectator() &&
                (e.canBeCollidedWith() || e instanceof LivingEntity && e.isAlive())).isEmpty())
            return Landing.OCCUPIED;
        int steps = (int)Math.ceil(Math.sqrt(x*x + z*z) / mob.getBbWidth());
        for (int i = 1; i < steps; i++)
            if (level.getBlockCollisions(mob, mob.getBoundingBox().move(x*i/steps, 0, z*i/steps)).iterator().hasNext())
                return Landing.OBSTRUCTED;
        return Landing.OPEN;
    }

    private static boolean safeStep(FallenInfantryEntity mob, double x, double z) {
        var feet = BlockPos.containing(mob.getX() + x, mob.getY(), mob.getZ() + z);
        var world = mob.level();
        return world.hasChunkAt(feet) && world.getWorldBorder().isWithinBounds(feet)
                && world.getBlockState(feet.below()).entityCanStandOn(world, feet.below(), mob)
                && world.getFluidState(feet).isEmpty()
                && world.getBlockState(feet).getCollisionShape(world, feet).isEmpty();
    }

    private static boolean supported(FallenInfantryEntity mob, double dx, double dz) {
        int steps = (int)Math.ceil(Math.sqrt(dx * dx + dz * dz));
        for (int i = 1; i < steps; i++)
            if (!safeStep(mob, dx * i / steps, dz * i / steps)) return false;
        return true;
    }

    // MC collision limits only. The clip and its sampled root track stay immutable.
    Vec3 constrain(Vec3 delta, FallenInfantryEntity mob, LivingEntity target) {
        if (!sameTarget(target) || !target.isAlive()) return Vec3.ZERO;
        double x = target.getX() - mob.getX(), z = target.getZ() - mob.getZ();
        double len = Math.sqrt(x*x + z*z);
        if (len < .001) return Vec3.ZERO;
        double forward = (delta.x * x + delta.z * z) / len;
        double room = Math.max(0, len - (mob.getBbWidth() + target.getBbWidth()) * .5);
        if (forward > room) {
            double excess = (forward - room) / len;
            delta = delta.add(-excess * x, 0, -excess * z);
        }
        return !mob.onGround() || safeStep(mob, delta.x, delta.z) ? delta : Vec3.ZERO;
    }
}
