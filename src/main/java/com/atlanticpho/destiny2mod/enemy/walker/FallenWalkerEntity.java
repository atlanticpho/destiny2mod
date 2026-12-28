package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Leg;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Phase;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Server lifecycle/health adapter. Precise incoming hits use hurtPart; ordinary hurt is body-only.
 * Weapon scheduling and collision projectiles live in WalkerCombatAI/WalkerProjectileEntity.
 */
public class FallenWalkerEntity extends Monster implements GeoEntity {
    /** Publish the entity type only after its fixed common collision/pose data
     * has been decoded. Client models and textures keep their reload lifecycle. */
    public static EntityType<FallenWalkerEntity> createType(){
        WalkerPoseSampler.loadDefault();
        return EntityType.Builder.of(FallenWalkerEntity::new,MobCategory.MONSTER)
            .sized(6.0F,4.0F).clientTrackingRange(20).updateInterval(1).fireImmune().build("fallen_walker");
    }
    // Ceil(source clip seconds * 20): LAND 8.7333, EXPOSE_ENTER 3.9333, EXPOSE_EXIT 2.9667.
    public static final WalkerLifecycle.Timings TIMINGS = new WalkerLifecycle.Timings(175, 79, 160, 60, 132, 200);
    public static final int CANNON_WARNING_TICKS = 40;
    public static final int CANNON_COOLDOWN_TICKS = 100;
    /** Transient landing edge: the client event subscriber may shake cameras within 32 blocks for 24 ticks. */
    public static final byte LANDING_IMPACT_EVENT = 64;
    public static final float CORE_DAMAGE_MULTIPLIER = 2.0F;
    private static final EntityDataAccessor<Float> TURRET_YAW = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TURRET_PITCH = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> WEAPON_VISUAL = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WEAPON_AGE = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> WEAPON_SERIAL = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<CompoundTag> TRANSITION_SOURCE = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<CompoundTag> CANNON_TARGET = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ELAPSED = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SERIAL = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> BROKEN_LEGS = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> EXIT_START=SynchedEntityData.defineId(FallenWalkerEntity.class,EntityDataSerializers.LONG);
    public float exitAge(float partial){
        long start=entityData.get(EXIT_START);
        return start<0?-1:level().getGameTime()-start+partial;
    }
    public void syncSeatExit(int flightTick){
        int age=flightTick-com.atlanticpho.destiny2mod.enemy.skiff.SkiffFlightPlan.APPROACH_TICKS;
        entityData.set(EXIT_START,age<0?-1L:level().getGameTime()-age);
    }
    private static final EntityDataAccessor<Optional<UUID>> CARRIER = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> LEG_LF = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LEG_LM = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LEG_LR = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LEG_RF = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LEG_RM = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LEG_RR = SynchedEntityData.defineId(FallenWalkerEntity.class, EntityDataSerializers.FLOAT);
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private final WalkerArmor armor = new WalkerArmor();
    private WalkerLifecycle lifecycle = new WalkerLifecycle(TIMINGS, false, false);
    private final WalkerCombatAI combatAI = new WalkerCombatAI(this);
    private final WalkerEncounterSupport encounterSupport = new WalkerEncounterSupport();
    WalkerEncounterConfig encounterProfile;
    private boolean deathInProgress;
    private final WalkerAimSmoother clientAim = new WalkerAimSmoother();
    private int missingSkiffTicks;
    private long animationSerial = Long.MIN_VALUE;
    private long weaponAnimationSerial = Long.MIN_VALUE;

    public FallenWalkerEntity(EntityType<? extends FallenWalkerEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 0;
        // Entity initially caches the registered base dimensions before LivingEntity builds
        // its attributes. Apply the default SCALE now, before spawn queries or the first tick.
        refreshDimensions();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 600.0)
                .add(Attributes.MOVEMENT_SPEED, 0.12).add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ARMOR, 0.0).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.SCALE, 2.0);
    }

    @Override protected void registerGoals() { /* Deliberately only the scheduler below. */ }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, Phase.ACTIVE.ordinal());
        builder.define(ACTION, WalkerAction.IDLE.ordinal());
        builder.define(ELAPSED, 0);
        builder.define(SERIAL, 1L);
        builder.define(BROKEN_LEGS, 0);
        builder.define(CARRIER, Optional.empty());
        builder.define(EXIT_START,-1L);
        builder.define(TURRET_YAW, 0.0F); builder.define(TURRET_PITCH, 0.0F);
        builder.define(WEAPON_VISUAL, 0); builder.define(WEAPON_AGE, 0); builder.define(WEAPON_SERIAL, 0L);
        builder.define(TRANSITION_SOURCE, transitionTag(new byte[0]));
        builder.define(CANNON_TARGET, new CompoundTag());
        for (Leg leg : Leg.values()) builder.define(legData(leg), WalkerArmor.MAX_HP);
    }

    private static EntityDataAccessor<Float> legData(Leg leg) {
        return switch (leg) {
            case LEFT_FRONT -> LEG_LF; case LEFT_MIDDLE -> LEG_LM; case LEFT_REAR -> LEG_LR;
            case RIGHT_FRONT -> LEG_RF; case RIGHT_MIDDLE -> LEG_RM; case RIGHT_REAR -> LEG_RR;
        };
    }

    public Phase getWalkerPhase() { return Phase.values()[entityData.get(PHASE)]; }
    public Phase getPhase() { return getWalkerPhase(); }
    @Nullable public WalkerAction getWalkerAction() {
        int action = entityData.get(ACTION);
        return action < 0 ? null : WalkerAction.values()[action];
    }
    public int getBrokenLegMask() { return entityData.get(BROKEN_LEGS); }
    public float getLegHealth(Leg leg) { return entityData.get(legData(leg)); }
    public boolean isCoreExposed() { return getWalkerPhase() == Phase.EXPOSED; }
    public boolean isCarried() { return getWalkerPhase() == Phase.CARRIED; }
    public Optional<UUID> getTransportSkiffId() { return entityData.get(CARRIER); }
    public int getAnimationElapsedTicks() { return entityData.get(ELAPSED); }
    /** Exact world-space lock for the custom cannon telegraph; empty outside a pending charge. */
    public Optional<Vec3> getCannonTarget() {
        CompoundTag target = entityData.get(CANNON_TARGET);
        if (!target.contains("X", Tag.TAG_DOUBLE) || !target.contains("Y", Tag.TAG_DOUBLE) || !target.contains("Z", Tag.TAG_DOUBLE)) return Optional.empty();
        Vec3 point = new Vec3(target.getDouble("X"), target.getDouble("Y"), target.getDouble("Z"));
        return Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z) ? Optional.of(point) : Optional.empty();
    }
    void setCannonTarget(@Nullable Vec3 point) {
        if (level().isClientSide) return;
        CompoundTag target = new CompoundTag();
        if (point != null && Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z)) {
            target.putDouble("X", point.x); target.putDouble("Y", point.y); target.putDouble("Z", point.z);
        }
        entityData.set(CANNON_TARGET, target);
    }
    public double getBodyAnimationSeconds(float partial) { return (getAnimationElapsedTicks() + Mth.clamp(partial, 0, 1)) / 20.0; }
    public double getWeaponAnimationSeconds(float partial) { return (entityData.get(WEAPON_AGE) + Mth.clamp(partial, 0, 1)) / 20.0; }
    public float getTurretYaw(float partial) { return level().isClientSide ? clientAim.yaw(partial) : entityData.get(TURRET_YAW); }
    public float getTurretPitch(float partial) { return level().isClientSide ? clientAim.pitch(partial) : entityData.get(TURRET_PITCH); }
    /** World-space radius shared by damage, warnings and render effects. Do not scale it twice. */
    public double effectiveEmpRadius() { return WalkerCombatAI.EMP_RADIUS * getScale(); }
    public double combatStopDistance() { return 12.0 * getScale(); }
    public WalkerCombatAI getCombatAI() { return combatAI; }
    public boolean weaponsEnabled() { return isAlive() && getPhase() == Phase.ACTIVE; }
    long actionSerial() { return entityData.get(SERIAL); }
    private static CompoundTag transitionTag(byte[] snapshot) {
        CompoundTag tag = new CompoundTag(); tag.putByteArray("Pose", snapshot); return tag;
    }
    byte[] transitionSnapshot() { return entityData.get(TRANSITION_SOURCE).getByteArray("Pose"); }
    void setTransitionSnapshot(byte[] snapshot) {
        if (!level().isClientSide) entityData.set(TRANSITION_SOURCE, transitionTag(snapshot));
    }
    boolean requestCombatAction(WalkerAction action) {
        if (level().isClientSide || !lifecycle.requestCombatAction(action)) return false;
        syncLifecycle(); return true;
    }
    void setTurretAim(float yaw, float pitch) {
        if (level().isClientSide || !Float.isFinite(yaw) || !Float.isFinite(pitch)) return;
        entityData.set(TURRET_YAW, Mth.clamp(yaw, -WalkerCombatAI.MAX_YAW, WalkerCombatAI.MAX_YAW));
        entityData.set(TURRET_PITCH, Mth.clamp(pitch, WalkerCombatAI.MIN_PITCH, WalkerCombatAI.MAX_PITCH));
    }
    void setWeaponVisual(int kind, int age) {
        if (level().isClientSide) return;
        entityData.set(WEAPON_VISUAL, kind); entityData.set(WEAPON_AGE, age);
        if (kind != 0 && age == 0) entityData.set(WEAPON_SERIAL, entityData.get(WEAPON_SERIAL) + 1);
    }

    /** Compatibility hook in degrees. Source DD already hangs upside down; never rotate it twice. */
    public float getRoll(float partialTick) {
        return 0.0F;
    }

    /** Raw uppercase source hash; resource name is animation.fallen_walker.HASH. */
    public String getAnimationClip() {
        if (isCarried()) return "80BFB5DD";
        WalkerAction action = getWalkerAction();
        if (action == null) return WalkerAction.IDLE.baseClip();
        boolean locomotion = switch (action) {
            case IDLE, MOVE_FRONT, MOVE_BACK, MOVE_LEFT, MOVE_RIGHT, TURN_LEFT, TURN_RIGHT -> true;
            default -> false;
        };
        if (locomotion && getBrokenLegMask() != 0 && action.injuredClip() != null) return action.injuredClip();
        return action.baseClip();
    }

    /** Separate attachment controller: recoil only, with no body-bone tracks. */
    @Nullable public String getWeaponAnimationClip() {
        return switch (entityData.get(WEAPON_VISUAL)) { case 1 -> "80BFB91B"; case 2 -> "80BFB6D1"; default -> null; };
    }

    /** Records ownership; Skiff must position/mount cargo itself, then explicitly release it.
     * Same-owner retries are idempotent; another carrier cannot silently steal live cargo.
     */
    public boolean beginTransport(UUID skiff) {
        if (level().isClientSide || skiff == null || !isAlive()) return false;
        if (isCarried()) return getTransportSkiffId().filter(skiff::equals).isPresent();
        if (!lifecycle.beginTransport()) return false;
        entityData.set(CARRIER, Optional.of(skiff));
        missingSkiffTicks = 0;
        combatAI.interrupt();
        stopCombatMovement();
        setTarget(null);
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
        fallDistance = 0;
        syncLifecycle();
        return true;
    }

    public boolean releaseFromTransport() {
        if (level().isClientSide || !lifecycle.release()) return false;
        stopRiding();
        entityData.set(CARRIER, Optional.empty());
        entityData.set(EXIT_START,-1L);
        missingSkiffTicks = 0;
        setNoGravity(false);
        setDeltaMovement(Vec3.ZERO);
        setOnGround(false);
        fallDistance = 0;
        syncLifecycle();
        return true;
    }

    public boolean damageLeg(Leg leg, float amount) {
        if (level().isClientSide || !isAlive() || !armor.damage(lifecycle, leg, amount)) return false;
        if (!lifecycle.view().weaponsEnabled()) { combatAI.interrupt(); stopCombatMovement(); }
        syncLifecycle();
        return true;
    }

    public boolean debugBreakLeg(Leg leg) { return damageLeg(leg, WalkerArmor.MAX_HP); }

    public boolean damageCore(DamageSource source, float amount) {
        if (level().isClientSide || !isCoreExposed() || !Float.isFinite(amount) || amount <= 0) return false;
        return applyHealthDamage(source, (float) Math.min(Float.MAX_VALUE, (double) amount * CORE_DAMAGE_MULTIPLIER));
    }

    /** Preserve the caller's exact DamageSource (including gun/perk metadata), with one health hurt call.
     * Missing precision evidence is never inferred from the attacker's direction or an exposed flag.
     */
    public boolean hurtPart(WalkerHitGeometry.Hit hit, DamageSource source, float amount) {
        if (hit == null) return hurt(source, amount);
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return hurt(source, amount);
        if (!canReceiveCombatDamage(amount)) return false;
        if (hit.zone() == WalkerHitGeometry.Zone.CORE && isCoreExposed()) return damageCore(source, amount);
        float before=getHealth();
        boolean accepted=super.hurt(source,amount*.2F);
        double contribution=Math.max(0,before-getHealth());
        int leg = hit.legIndex();
        if (accepted && isAlive() && leg >= 0 && leg <= Leg.RIGHT_REAR.ordinal()) {
            Leg hitLeg = Leg.values()[leg];
            float previousArmor = armor.health(hitLeg);
            if (damageLeg(hitLeg, amount)) contribution+=Math.max(0,previousArmor-armor.health(hitLeg));
        }
        if(accepted)WalkerRewards.recordContribution(this,source,contribution);
        return accepted;
    }

    public boolean hurtGeometry(WalkerHitGeometry.Hit hit, DamageSource source, float amount) {
        return hurtPart(hit, source, amount);
    }

    private boolean canReceiveCombatDamage(float amount) {
        return !level().isClientSide && Float.isFinite(amount) && amount > 0 && isAlive()
                && !isCarried() && getPhase() != Phase.FALLING && getPhase() != Phase.LANDING;
    }

    private boolean applyHealthDamage(DamageSource source, float amount) {
        float previousHealth = getHealth();
        boolean accepted = super.hurt(source, amount);
        if (accepted) WalkerRewards.recordContribution(this, source, Math.max(0, previousHealth - getHealth()));
        return accepted;
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !Float.isFinite(amount) || amount <= 0) return false;
        // Preserve /kill and void damage. Transport armor must not make cleanup impossible.
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return applyHealthDamage(source, amount);
        if (canReceiveCombatDamage(amount) && !source.is(DamageTypeTags.IS_EXPLOSION)
                && source.getDirectEntity() instanceof Projectile projectile) {
            Vec3 from = projectile.position(), to = from.add(projectile.getDeltaMovement());
            var block = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
            if (block.getType() != HitResult.Type.MISS) to = block.getLocation();
            var hit = WalkerHitGeometry.intersect(combatAI.worldPose(), from, to, getBrokenLegMask(), isCoreExposed());
            if (hit.isPresent()) return hurtGeometry(hit.get(), source, amount);
        }
        return canReceiveCombatDamage(amount) && applyHealthDamage(source, amount * 0.2F);
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }

    @Override public void tick() {
        if (level().isClientSide) clientAim.tick(entityData.get(TURRET_YAW), entityData.get(TURRET_PITCH));
        if (level() instanceof ServerLevel server && isCarried()) {
            var carrier = getTransportSkiffId().map(server::getEntity).orElse(null);
            if (carrier instanceof FallenSkiffEntity skiff && !skiff.isRemoved()) {
                missingSkiffTicks = 0;
                if (skiff.hasReleasedCargo()) releaseFromTransport();
            } else if (++missingSkiffTicks >= 100) releaseFromTransport();
            if (isCarried()) { setDeltaMovement(Vec3.ZERO); fallDistance = 0; }
        }
        // Give the 15-tick DD -> D5 blend time while still relying on real ground collision.
        if (!level().isClientSide && getPhase() == Phase.FALLING && lifecycle.view().elapsed() < 15) {
            Vec3 velocity = getDeltaMovement();
            setDeltaMovement(0, Math.max(velocity.y, -0.10), 0);
        }
        super.tick();
        if (level().isClientSide || isRemoved()) return;
        if (isDeadOrDying()) lifecycle.kill();
        if (lifecycle.view().phase() == Phase.FALLING && onGround() && lifecycle.landed()) {
            broadcastLandingImpact();
        }
        lifecycle.tick();
        if (!lifecycle.view().weaponsEnabled() || isNoAi()) { combatAI.interrupt(); stopCombatMovement(); }
        setNoGravity(lifecycle.view().phase() == Phase.CARRIED);
        syncLifecycle();
        encounterSupport.tick(this, switch (getPhase()) {
            case ACTIVE, COLLAPSING, EXPOSED, RECOVERING -> true;
            default -> false;
        });
        // Events currently have no reward/effect consumer; drain to keep memory bounded.
        lifecycle.drainSignals();
        if (lifecycle.view().phase() == Phase.REMOVED) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    /** Death animation duration is owned by WalkerLifecycle, never a client animation callback. */
    @Override protected void tickDeath() { ++deathTime; }

    /** Called only on the authoritative falling-to-landing edge, never by NBT or tracking sync. */
    protected void broadcastLandingImpact() { level().broadcastEntityEvent(this, LANDING_IMPACT_EVENT); }

    @Override public void handleEntityEvent(byte id) {
        if (id == LANDING_IMPACT_EVENT && level().isClientSide) {
            NeoForge.EVENT_BUS.post(new WalkerLandingImpactEvent(this));
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override public void die(DamageSource source) {
        if (dead || deathInProgress || WalkerRewards.isDeathSettled(this)) return;
        deathInProgress = true;
        try {
            super.die(source);
            if (!level().isClientSide && dead) {
                WalkerRewards.finishDeath(this, true);
                encounterSupport.close();
                lifecycle.kill();
                combatAI.interrupt();
                stopCombatMovement();
                entityData.set(CARRIER, Optional.empty());
                setNoGravity(false);
                syncLifecycle();
            }
        } finally { deathInProgress = false; }
    }

    @Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        WalkerRewards.dropSalvage(this, source);
    }

    @Override public void remove(RemovalReason reason) { encounterSupport.close(); super.remove(reason); }
    @Override public void onRemovedFromLevel() { encounterSupport.close(); super.onRemovedFromLevel(); }

    void stopCombatMovement() {
        getNavigation().stop();
        setSpeed(0);
        setXxa(0);
        setZza(0);
    }

    @Override protected void customServerAiStep() { combatAI.tick(); }

    private void syncLifecycle() {
        WalkerLifecycle.View view = lifecycle.view();
        if (entityData.get(SERIAL) != view.serial()) combatAI.onLifecycleChange();
        entityData.set(PHASE, view.phase().ordinal());
        entityData.set(ACTION, view.action() == null ? -1 : view.action().ordinal());
        entityData.set(ELAPSED, view.elapsed());
        entityData.set(SERIAL, view.serial());
        entityData.set(BROKEN_LEGS, view.brokenLegs());
        for (Leg leg : Leg.values()) entityData.set(legData(leg), armor.health(leg));
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        WalkerLifecycle.Snapshot state = lifecycle.snapshot();
        CompoundTag walker = new CompoundTag();
        walker.putInt("Version", 2);
        walker.putString("Phase", state.phase().name());
        walker.putInt("Elapsed", state.elapsed());
        walker.putLong("Serial", state.serial());
        walker.putInt("BrokenLegs", state.brokenLegs());
        walker.putString("Action", state.combatAction().name());
        walker.putInt("CannonCooldown", combatAI.cannonCooldown());
        walker.put("Combat", combatAI.save());
        walker.putFloat("TurretYaw", entityData.get(TURRET_YAW));
        walker.putFloat("TurretPitch", entityData.get(TURRET_PITCH));
        walker.putByteArray("TransitionSource", transitionSnapshot());
        getTransportSkiffId().ifPresent(id -> walker.putUUID("Carrier", id));
        for (Leg leg : Leg.values()) walker.putFloat(leg.name(), armor.health(leg));
        tag.put("Walker", walker);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        encounterProfile=null;
        CompoundTag walker = tag.getCompound("Walker");
        Phase phase;
        try { phase = Phase.valueOf(walker.getString("Phase")); }
        catch (IllegalArgumentException ignored) { phase = Phase.ACTIVE; }
        var legs = Leg.values();
        float[] health = new float[legs.length];
        for (Leg leg : legs) health[leg.ordinal()] = walker.contains(leg.name(), Tag.TAG_ANY_NUMERIC)
                ? walker.getFloat(leg.name()) : WalkerArmor.MAX_HP;
        int mask = armor.restore(health, walker.getInt("BrokenLegs"));
        Optional<UUID> carrier = walker.hasUUID("Carrier") ? Optional.of(walker.getUUID("Carrier")) : Optional.empty();
        if (phase == Phase.CARRIED && carrier.isEmpty()) phase = Phase.FALLING;
        if (phase == Phase.DYING || phase == Phase.WRECK || phase == Phase.REMOVED) setHealth(0);
        else if (isDeadOrDying()) phase = Phase.DYING;
        // A saved warning never resumes into an unannounced shot. Target/aim are deliberately transient.
        lifecycle = WalkerLifecycle.restore(TIMINGS, false, new WalkerLifecycle.Snapshot(phase,
                phase == Phase.ACTIVE ? 0 : walker.getInt("Elapsed"), walker.getLong("Serial"), mask, WalkerAction.IDLE));
        missingSkiffTicks = 0; // Fresh grace period: carrier/cargo chunks may load in either order.
        combatAI.load(walker.contains("Combat", Tag.TAG_COMPOUND) ? walker.getCompound("Combat") : walker);
        setTransitionSnapshot(phase == Phase.ACTIVE ? new byte[0] : walker.getByteArray("TransitionSource"));
        setTurretAim(walker.getFloat("TurretYaw"), walker.getFloat("TurretPitch"));
        entityData.set(CARRIER, phase == Phase.CARRIED ? carrier : Optional.empty());
        setNoGravity(phase == Phase.CARRIED);
        syncLifecycle();
        combatAI.finishLoading();
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return animationCache; }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 15, state -> {
            long serial = entityData.get(SERIAL);
            if (serial != animationSerial) { state.getController().forceAnimationReset(); animationSerial = serial; }
            WalkerAction action = getWalkerAction();
            boolean loop = action == null || switch (action) {
                case IDLE, MOVE_FRONT, MOVE_BACK, MOVE_LEFT, MOVE_RIGHT, TURN_LEFT, TURN_RIGHT, EXPOSE_LOOP, AIRBORNE -> true;
                default -> false;
            };
            String clip = "animation.fallen_walker." + getAnimationClip();
            return state.setAndContinue(loop ? RawAnimation.begin().thenLoop(clip) : RawAnimation.begin().thenPlayAndHold(clip));
        }));
        controllers.add(new AnimationController<>(this, "weapon", 0, state -> {
            String clip = getWeaponAnimationClip();
            if (clip == null) { state.getController().forceAnimationReset(); return PlayState.STOP; }
            long serial = entityData.get(WEAPON_SERIAL);
            if (serial != weaponAnimationSerial) { state.getController().forceAnimationReset(); weaponAnimationSerial = serial; }
            return state.setAndContinue(RawAnimation.begin().thenPlay("animation.fallen_walker.weapon." + clip));
        }));
    }
}
