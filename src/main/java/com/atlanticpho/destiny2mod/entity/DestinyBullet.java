package com.atlanticpho.destiny2mod.entity;

import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import net.minecraft.server.level.ServerPlayer;
import javax.annotation.Nullable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 实体子弹（Phase 6 扩展）：用于 PROJECTILE 类枪械（如土卫十三）。
 * 物理：初速 + 重力（getDefaultGravity 覆写）+ 生命周期；命中实体/方块后消失。
 */
public class DestinyBullet extends ThrowableProjectile {
    private static final EntityDataAccessor<String> AMMO_ID = SynchedEntityData.defineId(DestinyBullet.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> BOW_ARROW = SynchedEntityData.defineId(DestinyBullet.class, EntityDataSerializers.BOOLEAN);
    private net.minecraft.world.entity.projectile.Arrow arrowView;
    public void markBowArrow(){entityData.set(BOW_ARROW,true);}
    public boolean isBowArrow(){return entityData.get(BOW_ARROW);}
    /** Render-only model owner. Never inserted in the level or ticked.
     * The real projectile remains the sole owner of impacts and damage. */
    public net.minecraft.world.entity.projectile.Arrow arrowView(){
        if(!level().isClientSide||!isBowArrow())throw new IllegalStateException("Not a client arrow");
        if(arrowView==null)arrowView=new net.minecraft.world.entity.projectile.Arrow(net.minecraft.world.entity.EntityType.ARROW,level());
        return arrowView;
    }
    private double gravity;
    private int lifeTicks;
    private float damage;
    private boolean splitChild;
    private double splitRemaining=Double.POSITIVE_INFINITY;

    // 80C3DBF1 curve 23. MC has no matching writers for either port yet.
    private static float childFactor(float x,float y){
        return (.4f-.2f*x)*(1-y)+(1-.4f*x)*y;
    }
    private void splitArrow(ServerPlayer owner,Vec3 velocity,double remaining){
        Vec3 forward=velocity.normalize();
        Vec3 right=(Math.abs(forward.y)>.999?new Vec3(0,0,1):new Vec3(0,1,0)).cross(forward).normalize();
        Vec3 up=forward.cross(right);
        double speed=velocity.length();
        discard();
        for(int i=0;i<7;i++){
            // Unit-scale midpoints of the two source bands, starting at 90 degrees.
            double theta=Math.toRadians(i==0?0:i<=3?1.125:2.4);
            double phase=Math.toRadians(90+120*((i-1)%3));
            Vec3 radial=right.scale(Math.cos(phase)).add(up.scale(Math.sin(phase)));
            Vec3 dir=forward.scale(Math.cos(theta)).add(radial.scale(Math.sin(theta)));
            var child=new DestinyBullet(level(),owner,damage*childFactor(0,0),(float)speed,gravity,Math.max(1,lifeTicks-tickCount));
            child.splitChild=true;
            child.markBowArrow();child.setAmmoId(getAmmoId());child.setShotContext(shotContext.nextProjectile());
            child.setFalloff(spawnPos,baseDamage,spinupRatio,aiming,damageAdjust);
            child.setPos(position());
            child.setDeltaMovement(dir.scale(speed));
            child.updateRotation();
            // Sweep the residual fraction now. A full tick here would charge
            // gravity, elapsed lifetime and collision distance twice.
            if(remaining>1e-7){
                Vec3 step=dir.scale(remaining);
                child.setDeltaMovement(step);
                var shield=com.atlanticpho.destiny2mod.enemy.cabal.PhalanxField.intercept(child,position(),step,child::canHitEntity);
                var hit=shield!=null?shield:net.minecraft.world.entity.projectile.ProjectileUtil.getHitResultOnMoveVector(child,child::canHitEntity);
                if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)
                    child.resolveMuzzleObstruction(hit);
                if(child.isRemoved())continue;
                if(!child.bounced)child.setPos(position().add(step));
            }
            if(!child.bounced)child.setDeltaMovement(dir.scale(speed*(isInWater()?.8:.99)).add(0,-gravity,0));
            level().addFreshEntity(child);
        }
    }
    private final java.util.Set<Integer> perkHits=new java.util.HashSet<>();
    private boolean bounced;
    private java.util.Optional<Vec3> cageContact(DivinityCageEntity cage){
        var from=position();var to=from.add(getDeltaMovement());
        var point=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.clipSphere(from,to,cage.center(),cage.radius());
        if(point.isEmpty())return point;
        var hit=level().clip(new net.minecraft.world.level.ClipContext(from,point.get(),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS?point:java.util.Optional.empty();
    }
    @Override protected boolean canHitEntity(Entity entity){
        if(perkHits.contains(com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.projectileTargetId(entity))||!super.canHitEntity(entity))return false;
        return !(entity instanceof DivinityCageEntity cage)||cageContact(cage).isPresent();
    }
    private boolean looted,contacted,missChecked;
    private net.minecraft.resources.ResourceLocation surfaceGun;
    private void surfaceImpact(net.minecraft.server.level.ServerLevel level,Vec3 point,int category){
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(level,point,
                new com.atlanticpho.destiny2mod.network.ServerPelletImpact(surfaceGun,point,category,getId()&7));
    }
    public boolean sendsFlightSegments(){return surfaceGun!=null;}
    private Vec3 flightEnd;
    private void missed(){
        if(!missChecked&&!contacted&&shotContext!=null&&getOwner() instanceof net.minecraft.server.level.ServerPlayer p){
            missChecked=true;
            com.atlanticpho.destiny2mod.perk.RollWorld.missed(p,shotContext);
        }
    }
    private com.atlanticpho.destiny2mod.combat.ShotContext shotContext;
    private java.util.UUID homingTarget;
    private float homingTurnDegrees,homingRange;

    /** Optional perk-owned MC guidance. Snapshot ownership never follows a later held gun. */
    public void setHomingTarget(LivingEntity target,float turnDegrees,float range) {
        if(target.level()!=level()||!Float.isFinite(turnDegrees)||turnDegrees<=0||turnDegrees>45
            ||!Float.isFinite(range)||range<=0||range>128)throw new IllegalArgumentException("Invalid arrow guidance");
        homingTarget=target.getUUID();homingTurnDegrees=turnDegrees;homingRange=range;
    }
    private void steerArrow() {
        if(homingTarget==null||!(level() instanceof net.minecraft.server.level.ServerLevel server))return;
        var target=server.getEntity(homingTarget);
        if(!(target instanceof LivingEntity living)||!com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.canAffect(getOwner(),living)
            ||position().distanceToSqr(living.getBoundingBox().getCenter())>homingRange*homingRange
            ||!com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.exposed(server,position(),living,this)) {
            homingTarget=null;return;
        }
        Vec3 velocity=getDeltaMovement();double speed=velocity.length();
        if(speed<1e-8)return;
        Vec3 current=velocity.scale(1/speed),desired=living.getBoundingBox().getCenter().subtract(position()).normalize();
        double angle=Math.acos(Math.clamp(current.dot(desired),-1,1));
        double step=Math.min(angle,Math.toRadians(homingTurnDegrees));
        if(angle<1e-6)setDeltaMovement(desired.scale(speed));
        else if(Math.sin(angle)>1e-6)setDeltaMovement(current.scale(Math.sin(angle-step)/Math.sin(angle))
            .add(desired.scale(Math.sin(step)/Math.sin(angle))).normalize().scale(speed));
        // A target that crossed behind the arrow is released, never teleported through it.
        else homingTarget=null;
    }

    public void setShotContext(com.atlanticpho.destiny2mod.combat.ShotContext context) {
        this.shotContext = context;
        if(context!=null){
            var stack=context.weaponSnapshot();
            if(!splitChild&&isBowArrow()&&com.atlanticpho.destiny2mod.workshop.WeaponMods.active(stack,1285109627L))
                splitRemaining=10;
            var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            if(gun!=null&&com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack)
                    .map(d->d.getBulletData().usesSourceSurfaceImpact()).orElse(false))surfaceGun=gun.getGunId(stack);
        }
    }
    /** Resolve cover between the camera and barrel before the first flight tick. */
    public void resolveMuzzleObstruction(net.minecraft.world.phys.HitResult hit) {
        if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.MISS
                &&!net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this,hit)) {
            if(hit instanceof EntityHitResult entityHit)hit=locateContact(entityHit);
            setPos(hit.getLocation());onHit(hit);
        }
    }

    // 距离衰减（damage_adjust）+ Business Time 射程提升（发射时由 GunItem.fire 注入，服务端命中计算）
    private Vec3 spawnPos;
    private float baseDamage;
    private float spinupRatio;
    private boolean aiming;
    private java.util.LinkedList<com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage.DistanceDamagePair> damageAdjust;

    // TACZ EntityKineticBullet 渲染辅助字段（第一人称曳光渲染用，客户端）
    private transient Vec3 originCameraPosition;
    private transient Vec3 originRenderOffset;

    public DestinyBullet(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public DestinyBullet(Level level, LivingEntity shooter, float damage, float speed, double gravity, int lifeTicks) {
        this(level, shooter, damage, speed, gravity, lifeTicks, 0.0F);
    }

    /**
     * 实体子弹（PROJECTILE 弹道）。
     * @param inaccuracy 散布度数（越小越准）。shootFromRotation 的最后一个参数会以
     *                   MC 内置三角分布（triangle，TACZ 同源）扰动弹道；传 0 为直射。
     */
    public DestinyBullet(Level level, LivingEntity shooter, float damage, float speed, double gravity, int lifeTicks, float inaccuracy) {
        super(ModRegistry.DESTINY_BULLET.get(), shooter, level);
        this.damage = damage;
        this.gravity = gravity;
        this.lifeTicks = lifeTicks;
        this.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot(), 0.0F, speed, inaccuracy);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(AMMO_ID, "");
        builder.define(BOW_ARROW,false);
    }

    /** 设置弹药 id（用于客户端子弹实体渲染：弹头模型 + 曳光色）。 */
    public void setAmmoId(ResourceLocation ammoId) {
        this.entityData.set(AMMO_ID, ammoId != null ? ammoId.toString() : "");
    }

    /** 弹药 id；未设置返回 null。 */
    @Nullable
    public ResourceLocation getAmmoId() {
        String id = this.entityData.get(AMMO_ID);
        return id.isEmpty() ? null : ResourceLocation.tryParse(id);
    }

    @Override
    protected double getDefaultGravity() {
        return this.gravity;
    }

    /** 配置距离衰减与射程提升参数（发射时由 GunItem.fire 注入）。 */
    public void setFalloff(Vec3 spawnPos, float baseDamage, float spinupRatio, boolean aiming,
                           java.util.LinkedList<com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage.DistanceDamagePair> damageAdjust) {
        this.spawnPos = spawnPos;
        this.baseDamage = baseDamage;
        this.spinupRatio = spinupRatio;
        this.aiming = aiming;
        this.damageAdjust = damageAdjust;
    }

    // ThrowableProjectile's ProjectileUtil overload chooses the nearest entity
    // but discards its intersection. Preserve explicit muzzle/field coordinates.
    private EntityHitResult locateContact(EntityHitResult hit){
        var target=hit.getEntity();
        if(!(target instanceof LivingEntity)||!hit.getLocation().equals(target.position())
                ||hit instanceof com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.FieldHit)return hit;
        Vec3 start=position(),end=start.add(getDeltaMovement());
        var box=target.getBoundingBox();
        Vec3 point=box.contains(start)?start:box.clip(start,end)
                .or(()->box.inflate((double).3f).clip(start,end)).orElse(start);
        return new EntityHitResult(target,point);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if(level().isClientSide)return;
        result=locateContact(result);
        Entity target = result.getEntity();
        if (target == this.getOwner()) return;
        contacted=true;flightEnd=result.getLocation();
        if(result instanceof com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.FieldHit field&&getOwner() instanceof LivingEntity shooter){
            field.absorb(shooter,applyFalloff());discard();return;
        }
        if(target instanceof GuardianSkillProjectileEntity explosive&&explosive.inventoryHash()==com.atlanticpho.destiny2mod.ability.SolarPassives.GAMBLE){
            if(!level().isClientSide)explosive.shootGamble(getOwner());
            discard();return;
        }
        if(target instanceof DivinityCageEntity cage) {
            flightEnd=cageContact(cage).orElse(result.getLocation());
            if(surfaceGun!=null&&level() instanceof net.minecraft.server.level.ServerLevel server)surfaceImpact(server,flightEnd,1);
            if(!level().isClientSide)cage.hurt(shotContext==null?damageSources().thrown(this,getOwner()):shotContext.damageSource(damageSources().thrown(this,getOwner()),false),applyFalloff());
            if(shotContext!=null&&com.atlanticpho.destiny2mod.perk.PerkBallistics.piercing(shotContext.weaponSnapshot())&&perkHits.isEmpty()){
                perkHits.add(com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.projectileTargetId(cage));return;
            }
            discard();return;
        }
        if(target instanceof StasisCrystalEntity crystal) {
            if(!level().isClientSide)crystal.hurt(shotContext==null?damageSources().thrown(this,getOwner()):shotContext.damageSource(damageSources().thrown(this,getOwner()),false),applyFalloff());
            discard();return;
        }
        if(target instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity wall) {
            if(!level().isClientSide)wall.hurt(shotContext==null?damageSources().thrown(this,getOwner()):shotContext.damageSource(damageSources().thrown(this,getOwner()),false),applyFalloff());
            discard();return;
        }
        if (target instanceof LivingEntity living) {
            var walkerHit=living instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
                ?com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.trace(walker,position(),position().add(getDeltaMovement())).orElse(null):null;
            if (getOwner() instanceof net.minecraft.server.level.ServerPlayer p && com.atlanticpho.destiny2mod.combat.SunshotCombat.isSunshot(shotContext)) {
                boolean precision=com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.precision(living,result.getLocation(),walkerHit);
                com.atlanticpho.destiny2mod.combat.SunshotCombat.impact(p,shotContext,living,result.getLocation(),shotContext.impactDamage(living,applyFalloff(),precision),precision,walkerHit);
                discard();return;
            }
            float falloff = applyFalloff();
            float dmg = falloff;
            if (this.getOwner() instanceof LivingEntity owner) {
                // W4.2 爆头判定：命中点高于目标躯干中心（AABB 顶 30%）
                Vec3 hitPoint = result.getLocation();
                boolean precision = com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.precision(living,hitPoint,walkerHit)||(shotContext!=null&&shotContext.assistedPrecision(living,hitPoint));
                if (this.shotContext != null) dmg = com.atlanticpho.destiny2mod.perk.PerkBallistics.direct(this.shotContext,living,dmg,precision);
                // TACZ 同款：清零无敌帧，霰弹多弹丸同 tick 命中不互相吞伤害
                var source = this.damageSources().mobProjectile(this, owner);
                if (this.shotContext != null) source = this.shotContext.damageSource(source, precision);
                boolean hurt = com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(living,source,dmg,walkerHit);
                if (hurt && this.shotContext != null && owner instanceof net.minecraft.server.level.ServerPlayer sp) {
                    com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onImpact(sp,shotContext,living,precision,
                            walkerHit!=null?walkerHit.zone().ordinal():(hitPoint.y>=living.getY()+living.getBbHeight()*.7?-2:-1),
                            splitChild?ShotContext.Impact.ARROW_CHILD:ShotContext.Impact.DIRECT);
                    com.atlanticpho.destiny2mod.perk.PerkBallistics.impact(sp,shotContext,hitPoint,falloff,living);
                }
            } else {
                com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(living,this.damageSources().magic(),dmg,null);
            }
            // 命中生物：命中点火花（受击反馈）
            if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
                Vec3 hitPoint = result.getLocation();
                if(surfaceGun!=null)surfaceImpact(server,hitPoint,1);
                else server.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                    hitPoint.x, hitPoint.y, hitPoint.z, 5, 0.1, 0.1, 0.1, 0.08);
            }
        }
        if(shotContext!=null&&com.atlanticpho.destiny2mod.perk.PerkBallistics.piercing(shotContext.weaponSnapshot())&&perkHits.isEmpty()) {
            perkHits.add(target.getId());return;
        }
        this.discard();
    }

    /**
     * 按飞行距离应用 damage_adjust 分段线性衰减（与 GunItem.finalDamage 的 HITSCAN 分支一致）。
     * Business Time：连射加速期间衰减距离按 spinupRatio 提升最多 25%（射程渐升）；开镜 ×1.2（腰射 25/55 → 开镜 30/60）。
     */
    private float applyFalloff() {
        if (this.spawnPos == null || this.damageAdjust == null || this.damageAdjust.isEmpty()) {
            return this.damage;
        }
        double dist = this.spawnPos.distanceTo(flightEnd);
        double rangeMult = 1.0;
        if (shotContext!=null && com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(shotContext.weaponSnapshot(),"business_time",1853177948L))
            rangeMult += 0.20 * Math.max(0f, Math.min(1f, this.spinupRatio));
        if (this.aiming) {
            rangeMult *= 1.2;
        }
        double effDist = this.shotContext == null ? dist / rangeMult : com.atlanticpho.destiny2mod.item.GunDataAccess.falloffDistance(this.shotContext.weaponSnapshot(), dist / rangeMult);
        float baseDamage = this.baseDamage > 0 ? this.baseDamage : this.damage;
        double prevD = 0;
        double prevV = baseDamage;
        double value = this.damageAdjust.getLast().getDamage();
        for (var pair : this.damageAdjust) {
            if (effDist <= pair.getDistance()) {
                double t = pair.getDistance() > prevD ? (effDist - prevD) / (pair.getDistance() - prevD) : 1.0;
                value = prevV + (pair.getDamage() - prevV) * t;
                break;
            }
            prevD = pair.getDistance();
            prevV = pair.getDamage();
        }
        float falloffRatio = baseDamage > 0 ? (float) (value / baseDamage) : 1f;
        return this.damage * falloffRatio;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        flightEnd=result.getLocation();
        if (level() instanceof net.minecraft.server.level.ServerLevel server
                && getOwner() instanceof net.minecraft.server.level.ServerPlayer shooter
                && server.getBlockState(result.getBlockPos()).is(com.atlanticpho.destiny2mod.world.vex.VexDevices.NODE.get())) {
            com.atlanticpho.destiny2mod.world.vex.VexNodeBlockEntity.tryHit(server, result.getBlockPos(), shooter);
        }
        if(shotContext!=null&&getOwner() instanceof net.minecraft.server.level.ServerPlayer p)
            com.atlanticpho.destiny2mod.perk.PerkBallistics.impact(p,shotContext,result.getLocation().add(Vec3.atLowerCornerOf(result.getDirection().getNormal()).scale(.05)),applyFalloff(),null);
        if (getOwner() instanceof net.minecraft.server.level.ServerPlayer p && com.atlanticpho.destiny2mod.combat.SunshotCombat.isSunshot(shotContext))
            com.atlanticpho.destiny2mod.combat.SunshotCombat.blockImpact(p,shotContext,result.getLocation().add(net.minecraft.world.phys.Vec3.atLowerCornerOf(result.getDirection().getNormal()).scale(.05)));
        // 命中方块：撞击火花 + 烟尘（服务端粒子）+ 弹孔 decal（客户端贴面渲染）
        if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
            Vec3 hit = result.getLocation();
            Vec3 normal = Vec3.atLowerCornerOf(result.getDirection().getNormal());
            double nx = hit.x + normal.x * 0.05;
            double ny = hit.y + normal.y * 0.05;
            double nz = hit.z + normal.z * 0.05;
            if(surfaceGun!=null){
                var sound=server.getBlockState(result.getBlockPos()).getSoundType();
                int kind=sound==net.minecraft.world.level.block.SoundType.METAL?3:
                        sound==net.minecraft.world.level.block.SoundType.STONE?2:0;
                surfaceImpact(server,new Vec3(nx,ny,nz),kind);
            }else{
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, nx, ny, nz, 4, 0.08, 0.08, 0.08, 0.05);
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, nx, ny, nz, 2, 0.03, 0.03, 0.03, 0.005);
            }
            // 弹孔广播（子弹实体同 tick 消亡，客户端 onHitBlock 不可靠）
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(server, hit,
                new com.atlanticpho.destiny2mod.network.ServerMessageBulletHole(hit, normal));
        }
        // The server already broadcasts the accepted contact and decal.
        if(level().isClientSide)return;
        if(shotContext!=null&&!bounced&&com.atlanticpho.destiny2mod.perk.PerkBallistics.ricochet(shotContext.weaponSnapshot())) {
            bounced=true;var normal=Vec3.atLowerCornerOf(result.getDirection().getNormal());
            setDeltaMovement(getDeltaMovement().subtract(normal.scale(2*getDeltaMovement().dot(normal))));
            setPos(result.getLocation().add(normal.scale(.05)));return;
        }
        missed();
        this.discard();
    }

    @Override
    public void tick() {
        steerArrow();
        var before=position();flightEnd=null;
        var velocity=getDeltaMovement();
        double speed=surfaceGun!=null||Double.isFinite(splitRemaining)?velocity.length():0;
        boolean crossing=speed>=splitRemaining&&getOwner() instanceof ServerPlayer;
        if(crossing)setDeltaMovement(velocity.scale(splitRemaining/speed));
        if(!level().isClientSide&&getOwner() instanceof LivingEntity){
            var shield=com.atlanticpho.destiny2mod.enemy.cabal.PhalanxField.intercept(this,before,getDeltaMovement(),this::canHitEntity);
            if(shield!=null)resolveMuzzleObstruction(shield);
        }
        if(!isRemoved())super.tick();
        if(!isRemoved()&&Double.isFinite(splitRemaining)){
            if(flightEnd!=null)splitRemaining=Double.POSITIVE_INFINITY;
            else if(crossing)splitArrow((ServerPlayer)getOwner(),velocity,speed-splitRemaining);
            else splitRemaining-=speed;
        }
        // Broadcast actual travelled segments, including the terminal sub-tick
        // before a slug or pellet is discarded. No second raycast or damage.
        if(surfaceGun!=null&&level() instanceof net.minecraft.server.level.ServerLevel server&&getOwner() instanceof LivingEntity shooter){
            Vec3 displacement=(flightEnd==null?position():flightEnd).subtract(before);
            double distance=displacement.length();
            if(distance>1e-5&&speed>0)
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(server,before,
                    new com.atlanticpho.destiny2mod.network.ServerMessageTracer(before,displacement.scale(1/distance),
                        (float)speed,distance,shooter.getId(),surfaceGun));
        }
        if(!looted&&shotContext!=null&&getOwner() instanceof net.minecraft.server.level.ServerPlayer player)
            looted=com.atlanticpho.destiny2mod.perk.RollWorld.loot(player,shotContext,before,flightEnd==null?position():flightEnd);
        // Only the launching server receives lifeTicks. A tracked client copy
        // starts at zero and must live until the server removal packet.
        if (!level().isClientSide && this.tickCount > this.lifeTicks) {
            missed();
            this.discard();
        }
    }

    // ===== TACZ EntityKineticBullet 渲染辅助（第一人称曳光）=====

    /** 项目子弹为单一弹种，视为曳光弹。 */
    public boolean isTracerAmmo() {
        return true;
    }

    public float getTracerSizeOverride() {
        return 1.0f;
    }

    /** 项目子弹无曳光颜色覆盖，返回空（用弹药显示色）。 */
    public java.util.Optional<float[]> getTracerColorOverride() {
        return java.util.Optional.empty();
    }

    public Vec3 getOriginCameraPosition() {
        return this.originCameraPosition;
    }

    public void setOriginCameraPosition(Vec3 originCameraPosition) {
        this.originCameraPosition = originCameraPosition;
    }

    public Vec3 getOriginRenderOffset() {
        return this.originRenderOffset;
    }

    public void setOriginRenderOffset(Vec3 originRenderOffset) {
        this.originRenderOffset = originRenderOffset;
    }
}
