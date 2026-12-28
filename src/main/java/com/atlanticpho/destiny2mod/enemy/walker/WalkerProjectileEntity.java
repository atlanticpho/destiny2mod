package com.atlanticpho.destiny2mod.enemy.walker;

import javax.annotation.Nullable;
import com.atlanticpho.destiny2mod.network.WalkerImpactPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Swept server projectile. No vanilla explosion/block-hit callback can modify terrain.
 * Registry and renderer are supplied by the integration owner; constructor has no registry dependency.
 */
public final class WalkerProjectileEntity extends Projectile {
    public enum Kind {
        CANNON(1.2, 0.025, 3.5, 120), MACHINE_GUN(2.4, 0, 0, 50);
        public final double speed, gravity, radius;
        public final int lifetime;
        Kind(double speed, double gravity, double radius, int lifetime) {
            this.speed = speed; this.gravity = gravity; this.radius = radius; this.lifetime = lifetime;
        }
    }
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(WalkerProjectileEntity.class, EntityDataSerializers.INT);
    private float damage;
    private int age;
    private boolean armed;
    private String ownerTeam = "";
    @Nullable private java.util.UUID shooterId;

    public WalkerProjectileEntity(EntityType<? extends WalkerProjectileEntity> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(KIND, Kind.CANNON.ordinal()); }
    public Kind getKind() { return Kind.values()[entityData.get(KIND)]; }
    public int getFlightAge() { return age; }
    public float getDamage() { return damage; }

    /** Configure before addFreshEntity. Reject invalid state instead of spawning NaNs into the world. */
    public void launch(LivingEntity owner, Kind kind, Vec3 muzzle, Vec3 velocity, float damage) {
        if (level().isClientSide || owner == null || kind == null || !finite(muzzle) || !finite(velocity)
                || velocity.lengthSqr() < 1.0E-8 || velocity.lengthSqr() > 100 || !Float.isFinite(damage) || damage <= 0 || damage > 1000)
            throw new IllegalArgumentException("Invalid walker projectile launch");
        setOwner(owner);
        shooterId = owner.getUUID();
        ownerTeam = owner.getTeam() == null ? "" : owner.getTeam().getName();
        entityData.set(KIND, kind.ordinal());
        this.damage = damage;
        age = 0;
        armed = true;
        setPos(muzzle);
        setDeltaMovement(velocity);
        updateRotation();
        yRotO = getYRot(); xRotO = getXRot();
        hasImpulse = true;
    }

    private static boolean finite(Vec3 value) { return Double.isFinite(value.x) && Double.isFinite(value.y) && Double.isFinite(value.z); }

    @Override protected boolean canHitEntity(Entity target) {
        return target instanceof LivingEntity living && target.canBeHitByProjectile()
                && WalkerCombatRules.canDamage(getOwner(), shooterId, ownerTeam, living);
    }

    @Override public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        Kind kind = getKind();
        if (!level().isClientSide && (!armed || ++age > kind.lifetime || !finite(motion) || motion.lengthSqr() > 100)) { discard(); return; }
        Vec3 start = position(), end = start.add(motion);
        if (!level().isClientSide) {
            // Do not force chunks to load or resume an old shell indefinitely at a chunk boundary.
            if (!level().hasChunkAt(BlockPos.containing(end))) { discard(); return; }
            BlockHitResult block = level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 collisionEnd = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
            EntityHitResult entity = ProjectileUtil.getEntityHitResult(level(), this, start, collisionEnd,
                    getBoundingBox().expandTowards(motion).inflate(1), this::canHitEntity, 0.0F);
            HitResult hit = entity == null ? block : entity;
            if (hit.getType() != HitResult.Type.MISS && !EventHooks.onProjectileImpact(this, hit)) {
                impact(hit, kind);
                return;
            }
        }
        setPos(end);
        setDeltaMovement(motion.add(0, -kind.gravity, 0));
        updateRotation();
        if (level().isClientSide) ++age;
    }

    private void impact(HitResult hit, Kind kind) {
        if (!(level() instanceof ServerLevel server) || !armed) return;
        armed = false; // Clear before damage hooks; reentrancy must not detonate twice.
        // Carry the exact collision point independently of entity movement/removal packet ordering.
        WalkerImpactPayload.send(server, hit.getLocation(), kind);
        Vec3 origin = hit.getLocation();
        if (hit instanceof BlockHitResult block) origin = origin.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.03));
        setPos(origin);
        if (kind == Kind.CANNON) {
            server.playSound(null, origin.x, origin.y, origin.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2, 0.85F);
            double diameter=2d*kind.radius;
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(origin,diameter,diameter,diameter))) {
                if (!WalkerCombatRules.canDamage(getOwner(), shooterId, ownerTeam, target)) continue;
                double distance = target.getBoundingBox().getCenter().distanceTo(origin);
                if (distance > kind.radius || !WalkerCombatRules.exposedTo(server, this, origin, target)) continue;
                hurtTarget(target, damage * (float) (1.0 - 0.5 * distance / kind.radius));
            }
        } else {
            if (hit instanceof EntityHitResult entity && entity.getEntity() instanceof LivingEntity living
                    && WalkerCombatRules.canDamage(getOwner(), shooterId, ownerTeam, living)) hurtTarget(living, damage);
        }
        discard();
    }

    private void hurtTarget(LivingEntity target, float amount) {
        // Keep vanilla invulnerability frames; bursts do not erase another attack's protection.
        target.hurt(getOwner() instanceof LivingEntity owner ? damageSources().mobProjectile(this, owner)
                : damageSources().thrown(this, getOwner()), amount);
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("WalkerProjectileKind", getKind().name());
        tag.putFloat("Damage", damage);
        tag.putInt("FlightAge", age);
        tag.putBoolean("Armed", armed);
        tag.putString("OwnerTeam", ownerTeam);
        if (shooterId != null) tag.putUUID("WalkerShooter", shooterId);
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        Kind kind;
        try { kind = Kind.valueOf(tag.getString("WalkerProjectileKind")); }
        catch (IllegalArgumentException invalid) { armed = false; return; }
        entityData.set(KIND, kind.ordinal());
        damage = tag.getFloat("Damage");
        age = Mth.clamp(tag.getInt("FlightAge"), 0, kind.lifetime + 1);
        armed = tag.getBoolean("Armed") && Float.isFinite(damage) && damage > 0 && damage <= 1000;
        ownerTeam = tag.getString("OwnerTeam");
        shooterId = tag.hasUUID("WalkerShooter") ? tag.getUUID("WalkerShooter") : tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }
}
