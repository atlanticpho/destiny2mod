package com.atlanticpho.destiny2mod.enemy.walker;

import javax.annotation.Nullable;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler.Socket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** Server-only, interruptible weapon scheduler. Lifecycle owns stagger/death/landing durations.
 * This is deliberately a small encounter AI, not a claim to reproduce the game's retail AI.
 */
public final class WalkerCombatAI {
    public static final int EMP_WARNING_TICKS = 30;
    public static final int EMP_RECOVERY_TICKS = 30;
    public static final double EMP_RADIUS = 7.0;
    public static final float MAX_YAW = 100, MIN_PITCH = -25, MAX_PITCH = 35;
    public static final float YAW_SPEED = 3, PITCH_SPEED = 2;
    private final FallenWalkerEntity walker;
    private int cannonCooldown = FallenWalkerEntity.CANNON_WARNING_TICKS;
    private int empCooldown = 60, burstCooldown = 35;
    private boolean deployed;
    private int burstAge = -1;
    private int recoilTicks;
    private boolean machineGunRecoil;
    @Nullable private Vec3 lockedAim;
    @Nullable private WalkerPoseSampler.Pose decodedSourcePose;
    @Nullable private byte[] decodedSourceBytes;
    @Nullable private PoseKey cachedPoseKey;
    @Nullable private WalkerPoseSampler.WorldPose cachedWorldPose;
    private boolean skipNextTransition;
    private record PoseKey(long gameTime, long serial, byte[] transition, String body, double bodyTime,
                           String weapon, double weaponTime, Vec3 position, float bodyYaw, float scale,
                           float turretYaw, float turretPitch) {}

    public WalkerCombatAI(FallenWalkerEntity walker) { this.walker = walker; }
    private static final class Geometry { private static final WalkerPoseSampler SAMPLER = WalkerPoseSampler.loadDefault(); }

    /** Exact current source pose plus explicit lifecycle transition, used for muzzle FK. */
    public WalkerPoseSampler.WorldPose worldPose() {
        PoseKey key = new PoseKey(walker.level().getGameTime(), walker.actionSerial(), walker.transitionSnapshot(),
                walker.getAnimationClip(), walker.getBodyAnimationSeconds(0), walker.getWeaponAnimationClip(),
                walker.getWeaponAnimationSeconds(0), walker.position(), walker.yBodyRot, walker.getScale(),
                walker.getTurretYaw(1), walker.getTurretPitch(1));
        if (key.equals(cachedPoseKey)) return cachedWorldPose;
        var sampler = Geometry.SAMPLER;
        var pose = localPose(0);
        cachedWorldPose = sampler.world(pose, key.position(), key.bodyYaw(), key.scale());
        cachedPoseKey = key;
        return cachedWorldPose;
    }

    /** Shared renderer/server pose: synced clip clocks and source snapshot, then current mechanical aim. */
    public WalkerPoseSampler.Pose localPose(float partialTick) {
        float partial = Mth.clamp(partialTick, 0, 1);
        // At an exact server tick use latest aim; renderer may interpolate between the two synced samples.
        float yaw = walker.level().isClientSide ? walker.getTurretYaw(partial) : walker.getTurretYaw(1);
        float pitch = walker.level().isClientSide ? walker.getTurretPitch(partial) : walker.getTurretPitch(1);
        return Geometry.SAMPLER.withAim(nativeLocalPose(partial), new WalkerPoseSampler.Aim(yaw, pitch));
    }

    private WalkerPoseSampler.Pose nativeLocalPose(float partial) {
        var sampler = Geometry.SAMPLER;
        var action = walker.getWalkerAction();
        boolean loop = action == null || switch (action) {
            case IDLE, MOVE_FRONT, MOVE_BACK, MOVE_LEFT, MOVE_RIGHT, TURN_LEFT, TURN_RIGHT, EXPOSE_LOOP, AIRBORNE -> true;
            default -> false;
        };
        var body = new WalkerPoseSampler.Clip(walker.getAnimationClip(), walker.getBodyAnimationSeconds(partial),
                loop ? WalkerPoseSampler.Playback.LOOP : WalkerPoseSampler.Playback.HOLD);
        String weaponClip = walker.getWeaponAnimationClip();
        var weapons = weaponClip == null ? java.util.List.<WalkerPoseSampler.Clip>of()
                : java.util.List.of(new WalkerPoseSampler.Clip(weaponClip, walker.getWeaponAnimationSeconds(partial), WalkerPoseSampler.Playback.HOLD));
        var target = sampler.sample(body, weapons, WalkerPoseSampler.Aim.ZERO);
        byte[] source = walker.transitionSnapshot();
        if (decodedSourceBytes != source) {
            decodedSourceBytes = source; decodedSourcePose = null;
            if (source.length != 0) {
                try { decodedSourcePose = sampler.decodeNativePose(source); }
                catch (java.io.IOException invalidSnapshot) {
                    // Resource revisions or malformed old NBT must not crash an entity tick.
                    if (!walker.level().isClientSide) walker.setTransitionSnapshot(new byte[0]);
                }
            }
        }
        return decodedSourcePose != null && walker.getAnimationElapsedTicks() < 15
                ? sampler.sampleBlend(decodedSourcePose, target, (walker.getAnimationElapsedTicks() + partial) / 15.0) : target;
    }

    /** Called exactly once before entity sync replaces the old action/clock. Reads never mutate transition state. */
    void onLifecycleChange() {
        if (!skipNextTransition) walker.setTransitionSnapshot(Geometry.SAMPLER.encodeNativePose(nativeLocalPose(0)));
        skipNextTransition = false;
        cachedPoseKey = null;
    }

    public boolean validTarget(@Nullable LivingEntity target) {
        return target != null && target.level() == walker.level() && walker.distanceToSqr(target) <= 40 * 40
                && WalkerCombatRules.canDamage(walker, walker.getUUID(), team(), target);
    }
    private String team() { return walker.getTeam() == null ? "" : walker.getTeam().getName(); }

    /** Called immediately on damage/transport/death; a cancelled charge never resumes. */
    public void interrupt() {
        setLockedAim(null); burstAge = -1; recoilTicks = 0;
        cannonCooldown = Math.max(cannonCooldown, FallenWalkerEntity.CANNON_WARNING_TICKS);
        burstCooldown = Math.max(burstCooldown, 25);
        empCooldown = Math.max(empCooldown, 40);
        walker.setWeaponVisual(0, 0);
        // NoAI suppresses customServerAiStep, but the entity's lifecycle clock still advances.
        // Exit ACTIVE weapon actions now so thawing can never inherit an old EMP firing boundary.
        // Lifecycle rejects this request in carried/stagger/death phases, preserving their timers.
        walker.requestCombatAction(WalkerAction.IDLE);
    }

    public int cannonCooldown() { return cannonCooldown; }

    public void tick() {
        if (!walker.weaponsEnabled() || !walker.isAlive() || walker.isNoAi()) {
            interrupt(); walker.stopCombatMovement(); walker.setTarget(null); return;
        }
        if (cannonCooldown > 0) --cannonCooldown;
        if (empCooldown > 0) --empCooldown;
        if (burstCooldown > 0) --burstCooldown;
        if (recoilTicks > 0) {
            --recoilTicks;
            walker.setWeaponVisual(recoilTicks == 0 ? 0 : machineGunRecoil ? 2 : 1,
                    (machineGunRecoil ? 6 : 18) - recoilTicks);
        }
        LivingEntity target = walker.getTarget();
        if (!validTarget(target)) {
            target = walker.level().getNearestPlayer(walker.getX(), walker.getY(), walker.getZ(), 40,
                    entity -> entity instanceof LivingEntity living && validTarget(living));
            walker.setTarget(target);
        }
        WalkerAction action = walker.getWalkerAction();
        if(target==null){
            if(action!=WalkerAction.IDLE||lockedAim!=null||burstAge>=0||recoilTicks>0)cancelToIdle();
            else {
                cannonCooldown=Math.max(cannonCooldown,FallenWalkerEntity.CANNON_WARNING_TICKS);
                burstCooldown=Math.max(burstCooldown,25);
                empCooldown=Math.max(empCooldown,40);
            }
            return;
        }
        // Turn the heavy chassis slowly if the target is outside the turret traverse envelope.
        Vec3 delta = target.position().subtract(walker.position());
        float bodyGoal = yaw(delta);
        float error=Mth.wrapDegrees(bodyGoal-walker.yBodyRot);
        boolean turning=Math.abs(error)>MAX_YAW-10;
        if (turning && action != WalkerAction.EMP) {
            float body = Mth.approachDegrees(walker.yBodyRot, bodyGoal, 1.5F);
            walker.setYRot(body); walker.yBodyRot = body; walker.yHeadRot = body;
        }
        Vec3 aim = lockedAim != null ? lockedAim : target.getBoundingBox().getCenter();
        aimTurret(aim);

        if(action==WalkerAction.SPAWN_SHANK_ENTER||action==WalkerAction.SPAWN_SHANK_LOOP||action==WalkerAction.SPAWN_SHANK_EXIT){
            walker.stopCombatMovement();
            int age=walker.getAnimationElapsedTicks();
            if(action==WalkerAction.SPAWN_SHANK_ENTER&&age>=32){
                deployWing(target);
                walker.requestCombatAction(WalkerAction.SPAWN_SHANK_LOOP);
            }else if(action==WalkerAction.SPAWN_SHANK_LOOP&&age>=11)walker.requestCombatAction(WalkerAction.SPAWN_SHANK_EXIT);
            else if(action==WalkerAction.SPAWN_SHANK_EXIT&&age>=19)walker.requestCombatAction(WalkerAction.IDLE);
            return;
        }
        if (action == WalkerAction.EMP) {
            walker.stopCombatMovement();
            int age = walker.getAnimationElapsedTicks();
            if (age == EMP_WARNING_TICKS) pulseEmp();
            if (age >= EMP_WARNING_TICKS + EMP_RECOVERY_TICKS) walker.requestCombatAction(WalkerAction.IDLE);
            return;
        }
        if (action == WalkerAction.FIRE_ENTER) {
            walker.stopCombatMovement();
            if (lockedAim == null || !walker.hasLineOfSight(target)) { cancelToIdle(); return; }
            int age = walker.getAnimationElapsedTicks();
            if (age >= FallenWalkerEntity.CANNON_WARNING_TICKS) {
                var muzzle = worldPose().socket(Socket.CANNON_MUZZLE);
                Vec3 solution = ballisticVelocity(muzzle.position(), lockedAim);
                if (solution != null && aligned(muzzle.forward(), solution, 4)
                        && WalkerCombatRules.clearRay(walker.level(), walker, muzzle.position(), lockedAim)) {
                    // Launch follows the barrel's actual transformed forward axis, not a teleport-to-target vector.
                    launch(WalkerProjectileEntity.Kind.CANNON, muzzle.position(), muzzle.forward().normalize().scale(solution.length()),
                            (float) walker.getAttributeValue(Attributes.ATTACK_DAMAGE));
                    recoil(false);
                }
                setLockedAim(null);
                cannonCooldown = FallenWalkerEntity.CANNON_COOLDOWN_TICKS;
                walker.requestCombatAction(WalkerAction.FIRE_LOOP);
            }
            return;
        }
        if (action == WalkerAction.FIRE_LOOP || action == WalkerAction.FIRE_EXIT) {
            walker.stopCombatMovement();
            if (walker.getAnimationElapsedTicks() >= (action == WalkerAction.FIRE_LOOP ? 18 : 37))
                walker.requestCombatAction(action == WalkerAction.FIRE_LOOP ? WalkerAction.FIRE_EXIT : WalkerAction.IDLE);
            return;
        }
        double distance = walker.distanceToSqr(target);
        double empRadius = walker.effectiveEmpRadius();
        if (empCooldown == 0 && distance <= empRadius * empRadius && walker.hasLineOfSight(target)) {
            burstAge = -1;
            walker.stopCombatMovement();
            walker.requestCombatAction(WalkerAction.EMP);
            empCooldown = 180;
            warningSound(0.6F);
            return;
        }
        if (burstAge >= 0) { tickBurst(target); return; }
        if(!deployed&&walker.getHealth()<walker.getMaxHealth()*.55f&&walker.hasLineOfSight(target)){
            walker.stopCombatMovement();
            walker.requestCombatAction(WalkerAction.SPAWN_SHANK_ENTER);
            return;
        }
        // A ready close-range burst gets a turn before another full cannon charge/recovery cycle.
        // Preserve the sampled muzzle and cone; this changes scheduling, not authored arm geometry.
        if (distance <= walker.combatStopDistance() * walker.combatStopDistance() && tryStartBurst(target, distance)) return;
        if (cannonCooldown == 0 && distance > empRadius * empRadius && walker.hasLineOfSight(target)) {
            walker.stopCombatMovement();
            setLockedAim(target.getBoundingBox().getCenter());
            walker.requestCombatAction(WalkerAction.FIRE_ENTER);
            warningSound(0.5F);
            return;
        }
        if (tryStartBurst(target, distance)) return;
        if(turning){
            walker.stopCombatMovement();
            walker.requestCombatAction(error>0?WalkerAction.TURN_RIGHT:WalkerAction.TURN_LEFT);
            return;
        }
        if (distance > walker.combatStopDistance() * walker.combatStopDistance()) {
            if (walker.tickCount % 20 == 0 || walker.getNavigation().isDone()) walker.getNavigation().moveTo(target, 1.0);
            walker.requestCombatAction(walker.getNavigation().isDone() ? WalkerAction.IDLE : WalkerAction.MOVE_FRONT);
        } else { walker.stopCombatMovement(); walker.requestCombatAction(WalkerAction.IDLE); }
    }

    private void deployWing(LivingEntity target){
        if(deployed)return;
        deployed=true;
        for(int side=-1;side<=1;side+=2){
            var drone=com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SHANKS
                    .get(com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity.Kind.STANDARD).get().create(walker.level());
            if(drone==null)continue;
            Vec3 point=walker.position().add(new Vec3(side*(walker.getBbWidth()*.5+1),walker.getBbHeight()*.7,0)
                    .yRot(-walker.yBodyRot*Mth.DEG_TO_RAD));
            drone.setPos(point);
            if(!walker.level().hasChunkAt(drone.blockPosition())||!walker.level().getWorldBorder().isWithinBounds(drone.getBoundingBox())
                    ||!walker.level().noCollision(drone,drone.getBoundingBox())||!WalkerCombatRules.clearRay(walker.level(),walker,walker.getBoundingBox().getCenter(),point))continue;
            drone.setTarget(target);
            walker.level().addFreshEntity(drone);
        }
    }
    private boolean tryStartBurst(LivingEntity target, double distance) {
        if (burstCooldown != 0 || distance > 24 * 24) return false;
        var chin = worldPose().socket(Socket.MACHINE_GUN_MUZZLE);
        Vec3 chinAim = target.getBoundingBox().getCenter().subtract(chin.position());
        if (aligned(chin.forward(), chinAim, 30)
                && WalkerCombatRules.clearRay(walker.level(), walker, chin.position(), target.getBoundingBox().getCenter())) {
            walker.stopCombatMovement(); walker.requestCombatAction(WalkerAction.IDLE);
            burstAge = 0; burstCooldown = 70; warningSound(1.3F);
            return true;
        }
        return false;
    }

    private void tickBurst(LivingEntity target) {
        walker.stopCombatMovement();
        int age = ++burstAge;
        if (age >= 10 && (age - 10) % 6 == 0 && age <= 28) {
            var muzzle = worldPose().socket(Socket.MACHINE_GUN_MUZZLE);
            Vec3 direction = target.getBoundingBox().getCenter().subtract(muzzle.position());
            // A head-facing cone, not an independently rotating/head-snapping aimbot.
            if (!aligned(muzzle.forward(), direction, 30)
                    || !WalkerCombatRules.clearRay(walker.level(), walker, muzzle.position(), target.getBoundingBox().getCenter())) {
                burstAge = -1; return;
            }
            Vec3 spread = direction.normalize().add(walker.getRandom().triangle(0, 0.018),
                    walker.getRandom().triangle(0, 0.018), walker.getRandom().triangle(0, 0.018)).normalize();
            launch(WalkerProjectileEntity.Kind.MACHINE_GUN, muzzle.position(), spread.scale(WalkerProjectileEntity.Kind.MACHINE_GUN.speed), 3);
            recoil(true);
        }
        if (age >= 29) burstAge = -1;
    }

    private void recoil(boolean machineGun) {
        machineGunRecoil = machineGun; recoilTicks = machineGun ? 6 : 18;
        walker.setWeaponVisual(machineGun ? 2 : 1, 0);
    }

    private void launch(WalkerProjectileEntity.Kind kind, Vec3 muzzle, Vec3 velocity, float damage) {
        if (!walker.weaponsEnabled() || !walker.isAlive()) return;
        Vec3 root = kind == WalkerProjectileEntity.Kind.CANNON ? worldPose().socket(Socket.TURRET_PIVOT).position()
                : walker.position().add(0, walker.getBbHeight() * 0.4, 0);
        if (!WalkerCombatRules.clearRay(walker.level(), walker, root, muzzle)) return;
        WalkerProjectileEntity projectile = EnemyEntities.WALKER_PROJECTILE.get().create(walker.level());
        if (projectile == null) return;
        projectile.launch(walker, kind, muzzle, velocity, damage);
        walker.level().addFreshEntity(projectile);
    }

    private void aimTurret(Vec3 point) {
        var muzzle = worldPose().socket(Socket.CANNON_MUZZLE);
        Vec3 direction = ballisticVelocity(muzzle.position(), point);
        if (direction == null) direction = point.subtract(muzzle.position());
        AimAngles angles = stepAim(walker.getTurretYaw(1), walker.getTurretPitch(1), muzzle.forward(), direction);
        walker.setTurretAim(angles.yaw(), angles.pitch());
    }

    public record AimAngles(float yaw, float pitch) {}
    /** Servo update uses actual FK forward, including the source barrel's built-in cant. */
    public static AimAngles stepAim(float yaw, float pitch, Vec3 actualForward, Vec3 desiredForward) {
        float desiredYaw = Mth.clamp(yaw + Mth.wrapDegrees(yaw(desiredForward) - yaw(actualForward)), -MAX_YAW, MAX_YAW);
        float desiredPitch = Mth.clamp(pitch + pitch(desiredForward) - pitch(actualForward), MIN_PITCH, MAX_PITCH);
        return new AimAngles(Mth.approach(yaw, desiredYaw, YAW_SPEED), Mth.approach(pitch, desiredPitch, PITCH_SPEED));
    }

    /** Low ballistic arc; gravity is applied after motion by the projectile's discrete integrator. */
    @Nullable public static Vec3 ballisticVelocity(Vec3 origin, Vec3 target) {
        Vec3 d = target.subtract(origin);
        double horizontal = d.horizontalDistance(), speed = WalkerProjectileEntity.Kind.CANNON.speed;
        double gravity = WalkerProjectileEntity.Kind.CANNON.gravity, speedSq = speed * speed;
        if (horizontal < 0.01) return null;
        double discriminant = speedSq * speedSq - gravity * (gravity * horizontal * horizontal + 2 * d.y * speedSq);
        if (discriminant < 0) return null;
        double elevation = Math.atan((speedSq - Math.sqrt(discriminant)) / (gravity * horizontal));
        double vx = Math.cos(elevation) * speed;
        return new Vec3(d.x / horizontal * vx, Math.sin(elevation) * speed - gravity * 0.5, d.z / horizontal * vx);
    }

    private static float yaw(Vec3 direction) { return (float) Math.toDegrees(Math.atan2(-direction.x, direction.z)); }
    private static float pitch(Vec3 direction) { return (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance())); }
    private static boolean aligned(Vec3 forward, Vec3 desired, double degrees) {
        return forward.lengthSqr() > 1.0E-8 && desired.lengthSqr() > 1.0E-8
                && forward.normalize().dot(desired.normalize()) >= Math.cos(Math.toRadians(degrees));
    }

    private void cancelToIdle() {
        interrupt(); walker.stopCombatMovement();
    }
    private void warningSound(float pitch) {
        walker.level().playSound(null, walker.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 2, pitch);
    }
    private void setLockedAim(@Nullable Vec3 point) {
        if(lockedAim==null&&point==null)return;
        lockedAim = point;
        walker.setCannonTarget(point);
    }
    private void pulseEmp() {
        Vec3 origin = walker.position().add(0, walker.getScale(), 0);
        double radius = walker.effectiveEmpRadius();
        for (LivingEntity target : walker.level().getEntitiesOfClass(LivingEntity.class, walker.getBoundingBox().inflate(radius))) {
            if (!validTarget(target) || target.getBoundingBox().getCenter().distanceToSqr(origin) > radius * radius
                    || !WalkerCombatRules.exposedTo(walker.level(), walker, origin, target)) continue;
            if (target.hurt(walker.damageSources().mobAttack(walker), 8)) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                Vec3 away = target.position().subtract(walker.position()).normalize();
                target.knockback(0.8, -away.x, -away.z);
            }
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("ShanksDeployed",deployed);
        tag.putInt("CannonCooldown", cannonCooldown); tag.putInt("EmpCooldown", empCooldown); tag.putInt("BurstCooldown", burstCooldown);
        // No target/charge/burst continuation: reload must always warn again before new damage.
        return tag;
    }
    public void load(CompoundTag tag) {
        interrupt();
        deployed=tag.getBoolean("ShanksDeployed");
        cannonCooldown = Mth.clamp(tag.getInt("CannonCooldown"), FallenWalkerEntity.CANNON_WARNING_TICKS, FallenWalkerEntity.CANNON_COOLDOWN_TICKS);
        empCooldown = Mth.clamp(tag.getInt("EmpCooldown"), 40, 180);
        burstCooldown = Mth.clamp(tag.getInt("BurstCooldown"), 25, 70);
        decodedSourcePose = null; decodedSourceBytes = null; cachedPoseKey = null; cachedWorldPose = null;
        skipNextTransition = true;
    }
    void finishLoading() { skipNextTransition = false; }
}
