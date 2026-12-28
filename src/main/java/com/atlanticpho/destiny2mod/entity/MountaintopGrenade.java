package com.atlanticpho.destiny2mod.entity;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.MountaintopRules;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.atlanticpho.destiny2mod.perk.WeaponStats;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.EventHooks;
import java.util.LinkedHashSet;

/** Shared server-authoritative grenade runtime. Legacy class/registry ID retained for compatibility. */
public final class MountaintopGrenade extends Projectile {
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final EntityDataAccessor<Boolean> STUCK=SynchedEntityData.defineId(MountaintopGrenade.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> GUN=SynchedEntityData.defineId(MountaintopGrenade.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> GRAVITY=SynchedEntityData.defineId(MountaintopGrenade.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DRAG=SynchedEntityData.defineId(MountaintopGrenade.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HIT_RADIUS=SynchedEntityData.defineId(MountaintopGrenade.class,EntityDataSerializers.FLOAT);
    public float collisionRadius(){return entityData==null?com.atlanticpho.destiny2mod.combat.GrenadeCollision.DEFAULT_RADIUS:entityData.get(HIT_RADIUS);}
    @Override public EntityDimensions getDimensions(Pose pose){float diameter=collisionRadius()*2;return EntityDimensions.scalable(diameter,diameter);}
    @Override protected AABB makeBoundingBox(){double r=collisionRadius();return new AABB(getX()-r,getY()-r,getZ()-r,getX()+r,getY()+r,getZ()+r);}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(HIT_RADIUS.equals(key))refreshDimensions();}
    private com.atlanticpho.destiny2mod.combat.GrenadeProfile profile;
    private com.atlanticpho.destiny2mod.combat.SourceChargeGrenade chargeProfile;
    private boolean chargedCrystal;
    private com.atlanticpho.destiny2mod.combat.SourceRocketTracking.Volley rocketVolley;
    private java.util.UUID rocketTarget;
    private boolean releaseRequested;
    private String weaponInstance;
    public ResourceLocation gunId(){return ResourceLocation.parse(entityData.get(GUN));}
    public ResourceLocation projectileModel(){var id=gunId();return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"models/bedrock/"+id.getPath()+"_grenade.json");}
    public ResourceLocation projectileTexture(){var id=gunId();return com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(id)
        .map(i->i.getGunData().getGrenadeProfile()).map(p->p.texture(level().getGameTime()))
        .orElseGet(()->ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/gun/uv/"+id.getPath()+".png"));}
    public String flightSound(){
        if(gunId().toString().equals("destiny2_gunpack:mountaintop"))return "destiny2_gunpack:mountaintop.projectile_flight";
        return com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(gunId()).map(i->i.getGunData().getGrenadeProfile()).map(p->p.flightSound).orElse("");
    }
    private static final java.util.Map<ServerPlayer,java.util.Set<MountaintopGrenade>> REMOTE=new java.util.IdentityHashMap<>();
    private ServerPlayer releaseOwner;
    @Override public void onAddedToLevel(){
        super.onAddedToLevel();
        if(profile!=null&&profile.remoteRelease&&getOwner() instanceof ServerPlayer owner){
            releaseOwner=owner;
            REMOTE.computeIfAbsent(owner,ignored->new java.util.HashSet<>()).add(this);
        }
    }
    @Override public void onRemovedFromLevel(){
        if(releaseOwner!=null){
            var owned=REMOTE.get(releaseOwner);
            if(owned!=null&&owned.remove(this)&&owned.isEmpty())REMOTE.remove(releaseOwner);
            releaseOwner=null;
        }
        super.onRemovedFromLevel();
    }
    public static void release(ServerPlayer player,String instance){
        var owned=REMOTE.get(player);
        if(owned!=null)for(var grenade:owned)if(!grenade.isRemoved()&&grenade.level()==player.level()
            &&grenade.getOwner()==player&&instance.equals(grenade.weaponInstance))grenade.releaseRequested=true;
    }
    private ShotContext shot;
    /** Read-only values of the actual launched projectile, for range diagnostics. */
    public record Ballistics(int heirloomTier,float directDamage,float blastDamage,double radius){}
    public Ballistics ballistics(){return new Ballistics(shot==null?0:com.atlanticpho.destiny2mod.combat.RenegadesExotics.tier(shot),directDamage,blastDamage,radius);}
    private float directDamage, blastDamage;
    private double radius;
    private int age, lifetime=80;
    private boolean armed;
    private boolean knockback;
    private boolean sticky;
    private BlockHitResult stuckHit;
    private int stuckAge;
    // Lasting Impression owns a contact-relative fuse independent of the
    // flight lifetime and of sticky grenade proximity checks. MC timing.
    private static final int IMPRESSION_FUSE=60;
    private boolean lasting;
    private Entity carrier;
    private Vec3 carrierOffset;
    public MountaintopGrenade(EntityType<? extends MountaintopGrenade> type, Level level){super(type,level);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {builder.define(STUCK,false);builder.define(GUN,"destiny2_gunpack:mountaintop");builder.define(GRAVITY,0f);builder.define(DRAG,1f);builder.define(HIT_RADIUS,com.atlanticpho.destiny2mod.combat.GrenadeCollision.DEFAULT_RADIUS);}
    public boolean isStuck(){return entityData.get(STUCK);}
    public static boolean matches(ItemStack stack) {
        return com.atlanticpho.destiny2mod.item.GunDataAccess.isMountaintop(stack);
    }
    public static MountaintopGrenade launch(ServerPlayer shooter, ItemStack stack, ShotContext shot) {
        return launchTracked(shooter,stack,shot,null,null);
    }
    public static MountaintopGrenade launchTracked(ServerPlayer shooter,ItemStack stack,ShotContext shot,
            com.atlanticpho.destiny2mod.combat.SourceRocketTracking.Volley volley,java.util.UUID target) {
        var policy=com.atlanticpho.destiny2mod.combat.GrenadeProfile.of(stack);

        MountaintopGrenade first=null;
        int count=policy==null?1:policy.projectiles;
        for(int i=0;i<count;i++) {
            var entity=launchOne(shooter,stack,shot,policy,(i-(count-1)/2.0)*(policy==null?0:policy.spreadDegrees),volley,target);
            if(first==null)first=entity;
        }
        return first;
    }
    private static MountaintopGrenade launchOne(ServerPlayer shooter,ItemStack stack,ShotContext shot,com.atlanticpho.destiny2mod.combat.GrenadeProfile policy,double yawOffset,
            com.atlanticpho.destiny2mod.combat.SourceRocketTracking.Volley volley,java.util.UUID targetId) {
        var bullet=GunDataAccess.gunData(stack).orElseThrow().getBulletData();
        var explosion=bullet.getExplosionData();
        if(explosion==null || !explosion.isExplode())throw new IllegalStateException("Mountaintop explosion data missing");
        var entity=new MountaintopGrenade(ModRegistry.MOUNTAINTOP_GRENADE.get(),shooter.level());
        entity.setOwner(shooter);entity.shot=shot;entity.profile=policy;
        entity.rocketVolley=volley;entity.rocketTarget=targetId;
        entity.chargeProfile=com.atlanticpho.destiny2mod.combat.SourceChargeGrenade.of(stack);
        entity.chargedCrystal=entity.chargeProfile!=null&&com.atlanticpho.destiny2mod.combat.SourceChargeGrenade.charged(
            com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(shooter).getDataHolder().shotChargeFraction);
        if(policy!=null)entity.entityData.set(HIT_RADIUS,policy.collisionRadius);
        if(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(stack,"",409831596L))
            entity.entityData.set(HIT_RADIUS,entity.collisionRadius()+.35f);
        entity.refreshDimensions();
        entity.weaponInstance=ShotContext.ensureWeaponId(stack);
        entity.entityData.set(GUN,IGun.getIGunOrNull(stack).getGunId(stack).toString());
        if(policy!=null){entity.entityData.set(GRAVITY,(float)policy.gravity);entity.entityData.set(DRAG,(float)policy.drag);}
        float multiplier=GunDataAccess.perkDamageMultiplier(stack,shooter)*com.atlanticpho.destiny2mod.combat.RarityDamageConversion.ratio(stack);
        entity.directDamage=bullet.getDamageAmount()*multiplier*WeaponStats.multiplier(stack,"direct_damage")*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.grenadeImpact(stack);
        entity.blastDamage=explosion.getDamage()*multiplier*(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(stack,"sticky_grenades",3373736292L)?1.3f:1);
        entity.lasting=com.atlanticpho.destiny2mod.perk.RollTrait.LASTING.on(stack);
        if(entity.lasting)entity.blastDamage*=1.25f;
        if(com.atlanticpho.destiny2mod.perk.RollTrait.BIPOD.on(stack)){
            entity.directDamage*=.75f;entity.blastDamage*=.75f;
        }
        if(volley!=null){entity.directDamage*=volley.damageMultiplier();entity.blastDamage*=volley.damageMultiplier();}
        entity.radius=Math.clamp(explosion.getRadius()*WeaponStats.multiplier(stack,"blast_radius")
            +com.atlanticpho.destiny2mod.perk.MasterworkBonus.flat(stack,com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.BLAST_RADIUS),.1,16);
        if(com.atlanticpho.destiny2mod.combat.RenegadesExotics.is(stack,com.atlanticpho.destiny2mod.combat.RenegadesExotics.HEIRLOOM)){
            int tier=com.atlanticpho.destiny2mod.combat.RenegadesExotics.tier(shot);
            entity.directDamage*=com.atlanticpho.destiny2mod.combat.RenegadesExotics.heirloomDamage(tier);
            entity.blastDamage*=com.atlanticpho.destiny2mod.combat.RenegadesExotics.heirloomBlast(tier);
            entity.radius=com.atlanticpho.destiny2mod.combat.RenegadesExotics.heirloomRadius(tier,entity.radius);
        }
        entity.lifetime=Math.clamp(Math.round(bullet.getLifeSecond()*20),1,200);
        entity.armed=true;
        entity.knockback=explosion.isKnockback();
        entity.sticky=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(stack,"sticky_grenades",3373736292L);
        if(entity.sticky)entity.lifetime=200;
        var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(shooter);
        boolean aiming=operator.getSynAimingProgress()>.5;
        Vec3 eye=shooter.getEyePosition(),forward=Vec3.directionFromRotation(shooter.getXRot(),shooter.getYRot()).normalize();
        Vec3 muzzle=com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.origin(shooter,stack);
        // Camera determines the target; the projectile travels from the animated muzzle.
        if(shot!=null&&targetId==null)forward=shot.projectile().direct(forward);
        var sight=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.ray(shooter,forward,128);
        Vec3 far=sight.end();
        var aimBlock=shooter.level().clip(new ClipContext(sight.origin(),far,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,shooter));
        Vec3 target=aimBlock.getType()==HitResult.Type.MISS?far:aimBlock.getLocation();
        var aimEntity=ProjectileUtil.getEntityHitResult(shooter.level(),entity,sight.origin(),target,
            new AABB(sight.origin(),target).inflate(.2),entity::canHitEntity,.1f);
        if(aimEntity!=null)target=aimEntity.getLocation();
        entity.setPos(muzzle);

        float speed=Math.clamp(GunDataAccess.bulletSpeed(stack)*com.atlanticpho.destiny2mod.perk.RollEffects.projectileSpeed(stack)*WeaponStats.multiplier(stack,"velocity")
            *(aiming?WeaponStats.multiplier(stack,"aim_velocity"):1),.1f,3.8f); // vanilla spawn packet velocity range
        Vec3 direction=com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.direction(muzzle,target,sight.direction()).yRot((float)Math.toRadians(yawOffset));
        entity.setDeltaMovement(direction.scale(speed));
        if(volley==null)entity.rocketTarget=com.atlanticpho.destiny2mod.perk.RollWorld.lock(shooter,stack,aiming,direction);
        entity.radius*=com.atlanticpho.destiny2mod.perk.RollWorld.radius(shot);
        if(shot!=null&&com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_light_shot")){
            if(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.type(shot.weaponSnapshot())
                    ==com.atlanticpho.destiny2mod.component.WeaponType.ROCKET_LAUNCHER){
                entity.directDamage*=1.25f;
                entity.blastDamage*=1.25f;
            }else entity.blastDamage*=1.6f;
        }
        entity.setYRot((float)Math.toDegrees(Math.atan2(direction.x,direction.z)));
        entity.setXRot((float)Math.toDegrees(Math.atan2(direction.y,direction.horizontalDistance())));
        entity.yRotO=entity.getYRot();entity.xRotO=entity.getXRot();
        if(!shooter.level().addFreshEntity(entity))return null;
        // Do not teleport a barrel through nearby cover or a target inside its reach.
        var cover=shooter.level().clip(new ClipContext(eye,muzzle,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,entity));
        Vec3 stop=cover.getType()==HitResult.Type.MISS?muzzle:cover.getLocation();
        var closeEntity=com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(entity,eye,stop,entity.collisionRadius(),entity::canHitEntity);
        HitResult obstruction=closeEntity!=null?closeEntity:cover;
        if(obstruction.getType()!=HitResult.Type.MISS && !EventHooks.onProjectileImpact(entity,obstruction))entity.impact(obstruction);
        return entity;
    }
    @Override protected boolean canHitEntity(Entity target) {
        return target!=getOwner() && !target.isSpectator() && target.isAlive()
            && (target instanceof LivingEntity || target instanceof StasisCrystalEntity || target instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity)
            && target.canBeHitByProjectile();
    }
    @Override public void tick() {
        super.tick();
        if(level().isClientSide) {
            if(tickCount==1)com.atlanticpho.destiny2mod.client.sound.MountaintopProjectileSounds.start(this);
            if(isStuck())return;
            Vec3 motion=getDeltaMovement();setPos(position().add(motion));integrate();updateRotation();
            if(tickCount%2==0&&com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects.profile(gunId())==null)
                level().addParticle(ParticleTypes.SMOKE,getX(),getY(),getZ(),0,0,0);
            return;
        }
        if(!armed || getOwner()==null){discard();return;}
        if(lasting&&isStuck()){
            if(carrier!=null){
                if(carrier.level()!=level()||carrier.isRemoved()||!carrier.isAlive())carrier=null;
                else setPos(carrier.position().add(carrierOffset));
            }
            if(++stuckAge>=IMPRESSION_FUSE)detonate(stuckHit!=null?stuckHit:
                    new EntityHitResult(carrier!=null?carrier:this,position()));
            return;
        }
        if(++age>lifetime){if(isStuck() && stuckHit!=null)detonate(stuckHit);else if(profile!=null)detonate(new EntityHitResult(this,position()));else discard();return;}
        if(profile!=null && profile.remoteRelease && age>=profile.armingTicks && releaseRequested){detonate(new EntityHitResult(this,position()));return;}
        if(isStuck()) {
            // API specifies proximity detonation; radius/arming ticks are MC adaptation values.
            if(++stuckAge>=8)for(var target:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(1.5))) {
                if(canHitEntity(target) && !getOwner().isAlliedTo(target)
                    && (!(getOwner() instanceof Player player) || !(target instanceof Player other) || player.canHarmPlayer(other))
                    && target.getBoundingBox().getCenter().distanceToSqr(position())<=2.25 && exposed(position(),target)) {
                    detonate(stuckHit);return;
                }
            }
            return;
        }
        if(rocketVolley!=null)rocketVolley.guide(this,rocketTarget);
        else if(rocketTarget!=null)com.atlanticpho.destiny2mod.perk.RollWorld.steer(this,rocketTarget);
        Vec3 start=position(), motion=getDeltaMovement(), end=start.add(motion);
        if(!Double.isFinite(end.lengthSqr()) || motion.lengthSqr()>16 || !level().hasChunkAt(BlockPos.containing(end))) {
            discard();return;
        }
        BlockHitResult block=level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        Vec3 stop=block.getType()==HitResult.Type.MISS?end:block.getLocation();
        EntityHitResult entity=com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(this,start,stop,collisionRadius(),this::canHitEntity);
        HitResult hit=entity!=null?entity:block;
        if(hit.getType()!=HitResult.Type.MISS && !EventHooks.onProjectileImpact(this,hit)) {
            impact(hit);
            return;
        }
        setPos(end);integrate();updateRotation();
    }
    private void integrate(){setDeltaMovement(getDeltaMovement().scale(entityData.get(DRAG)).add(0,-entityData.get(GRAVITY),0));}
    private boolean summonedOnImpact;
    private void impact(HitResult hit) {
            // One accepted physical impact per projectile. Remote detonation and expiry never enter here.
            if(!summonedOnImpact && getOwner() instanceof ServerPlayer shooter){
                summonedOnImpact=true;
                com.atlanticpho.destiny2mod.perk.MiniScreeb.impact(shooter,shot,hit);
            }
            if(lasting){
                if(hit instanceof EntityHitResult contact){
                    carrier=contact.getEntity();
                    carrierOffset=contact.getLocation().subtract(carrier.position());
                    setPos(contact.getLocation());
                }else if(hit instanceof BlockHitResult block){
                    stuckHit=block;
                    setPos(block.getLocation().add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(.04)));
                }
                setDeltaMovement(Vec3.ZERO);hasImpulse=true;entityData.set(STUCK,true);
            } else if(sticky && hit instanceof BlockHitResult blockHit) {
                stuckHit=blockHit;
                setPos(blockHit.getLocation().add(Vec3.atLowerCornerOf(blockHit.getDirection().getNormal()).scale(.04)));
                setDeltaMovement(Vec3.ZERO);hasImpulse=true;entityData.set(STUCK,true);
            } else if(profile!=null && profile.mode.equals("bounce") && hit instanceof BlockHitResult blockHit) {
                Vec3 normal=Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
                setPos(blockHit.getLocation().add(normal.scale(.02)));
                setDeltaMovement(com.atlanticpho.destiny2mod.combat.GrenadeProfile.bounce(getDeltaMovement(),normal,profile.restitution));
                hasImpulse=true;updateRotation();
            } else detonate(hit);
    }
    private boolean exposed(Vec3 origin, LivingEntity target) {
        var box=target.getBoundingBox();
        return exposedAt(origin,box.getCenter())||exposedAt(origin,target.getEyePosition())
            ||exposedAt(origin,new Vec3(target.getX(),box.minY+.1,target.getZ()));
    }
    private boolean exposedAt(Vec3 origin,Vec3 point) {
        return level().clip(new ClipContext(origin,point,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this))
            .getType()==HitResult.Type.MISS && com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(level(),origin,point)==null;
    }
    private void detonate(HitResult hit) {
        if(!armed || !(level() instanceof ServerLevel server))return;
        armed=false;
        if(!isStuck()&&(hit instanceof BlockHitResult||hit instanceof EntityHitResult h&&h.getEntity()!=this)){
            Vec3 from=age==0&&getOwner()!=null?getOwner().getEyePosition():position();
            Vec3 end=hit.getLocation();
            if(from.distanceToSqr(end)>1e-10)
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(server,end,
                    new com.atlanticpho.destiny2mod.network.ServerProjectileEnd(getId(),gunId(),from,end));
        }
        Vec3 origin=hit.getLocation();
        if(hit instanceof BlockHitResult block)origin=origin.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(.04));
        setPos(origin);
        Entity direct=hit instanceof EntityHitResult entity?entity.getEntity():null;
        var owner=getOwner();
        if(owner instanceof ServerPlayer shooter&&com.atlanticpho.destiny2mod.perk.RollWorld.trap(shooter,shot,hit,origin)){
            discard();return;
        }
        if(shot!=null&&owner instanceof ServerPlayer shooter)com.atlanticpho.destiny2mod.perk.RollWorld.explosion(shooter,shot,origin,direct instanceof LivingEntity e?e:null);
        boolean blighted=shot!=null&&com.atlanticpho.destiny2mod.perk.RollTrait.BLIGHT.on(shot.weaponSnapshot());
        if(blighted){
            // Register infection before impact damage so even a lethal direct hit leaves a pool.
            if(direct instanceof LivingEntity target&&owner instanceof ServerPlayer shooter
                    &&target.isAlive()&&!target.isSpectator()&&!shooter.isAlliedTo(target)&&target!=shooter){
                float damage=shot.impactDamage(target,directDamage,false);
                if(damage>0&&target.hurt(shot.damageSource(damageSources().thrown(this,owner),false),damage))
                    com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onHit(shooter,shot,target);
            }
            discard();return;
        }
        var impactBounds=AABB.ofSize(origin,2.0*radius,2.0*radius,2.0*radius);
        if(chargedCrystal)com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.chargedImpact(server,this,owner,origin,chargeProfile);
        else {
            if(chargeProfile!=null&&direct instanceof LivingEntity living
                &&com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.canAffect(owner,living))
                com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.freeze(living,chargeProfile.freezeTicks);
            var crystalSource=damageSources().thrown(this,owner);
            if(shot!=null)crystalSource=shot.damageSource(crystalSource,false);
            for(var crystal:server.getEntitiesOfClass(StasisCrystalEntity.class,impactBounds)) {
                double distance=crystal.getBoundingBox().getCenter().distanceTo(origin);
                if(crystal!=direct&&(distance>=radius||!com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.exposed(server,origin,crystal,this)))continue;
                float amount=(crystal==direct?directDamage:0)+blastDamage*(float)MountaintopRules.falloff(distance,radius);
                crystal.hurt(crystalSource,amount*(chargeProfile==null?1:chargeProfile.unchargedCrystalMultiplier));
            }
        }
        var victims=new LinkedHashSet<>(server.getEntitiesOfClass(LivingEntity.class,impactBounds));
        if(direct instanceof LivingEntity living)victims.add(living);
        for(var target:victims) {
            if(chargedCrystal)break; // Crystal branch creates/freeze constructs; no invented ordinary blast damage.
            boolean self=target==owner, directHit=target==direct;
            if(!target.isAlive()||target.isSpectator() || (!self && owner!=null && owner.isAlliedTo(target)))continue;
            if(!self && owner instanceof Player p && target instanceof Player other && !p.canHarmPlayer(other))continue;
            var box=target.getBoundingBox();
            double distance=Math.sqrt(box.distanceToSqr(origin));
            if(!directHit && (distance>=radius || !exposed(origin,target)))continue;
            float amount=profile==null?MountaintopRules.damage(directDamage,blastDamage,directHit,self,target instanceof Player,distance,radius)
                :(self?blastDamage*(float)MountaintopRules.falloff(distance,radius)*profile.selfDamageScale
                   :(directHit?directDamage*(target instanceof Player?profile.playerDirectScale:1):0)+blastDamage*(float)MountaintopRules.falloff(distance,radius));
            if(shot!=null&&shot.targetDamage()!=null){
                float radial=(float)MountaintopRules.falloff(distance,radius);
                float splash=shot.blastDamage(target,blastDamage*radial);
                amount=self?splash*(profile==null?.1f:profile.selfDamageScale)
                    :(directHit?shot.impactDamage(target,directDamage,false):0)+splash;
            }
            boolean launch=self&&shot!=null&&com.atlanticpho.destiny2mod.workshop.WeaponMods.active(shot.weaponSnapshot(),2483028032L);
            if(launch)amount*=.5f;
            if(self&&com.atlanticpho.destiny2mod.perk.RollWorld.danger(shot))amount*=.25f;
            float directPortion=directHit?(shot!=null&&shot.targetDamage()!=null?shot.impactDamage(target,directDamage,false):directDamage*(target instanceof Player&&profile!=null?profile.playerDirectScale:1)):0;
            float explosiveFraction=amount>0?(float)Math.clamp((amount-directPortion)/amount,0,1):0;
            var source=damageSources().explosion(this,owner);
            if(shot!=null && !self)source=shot.damageSource(source,false,explosiveFraction);
            boolean hurt=amount>0 && target.hurt(source,amount); // direct + blast in one call; never two invulnerability resets
            if(hurt&&!self&&shot!=null&&target.isAlive()
                    &&com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(shot.weaponSnapshot(),"",1716000303L))
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,40,1,false,false,false),owner);
            if(hurt&&rocketVolley!=null&&!target.isAlive())rocketVolley.killed(target);
            if(hurt && !self && owner instanceof ServerPlayer player && shot!=null)
                com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onImpact(player,shot,target,false,-1,
                    directHit&&directDamage>0?ShotContext.Impact.GRENADE_DIRECT:ShotContext.Impact.SPLASH);
            if((knockback||launch) && (self || hurt)) {
                Vec3 away=target.getBoundingBox().getCenter().subtract(origin);
                if(away.lengthSqr()<1e-8)away=UP;
                double force=(launch?1.6:1)*(self?(profile==null?1.2:profile.selfKnockback):.35)*MountaintopRules.falloff(distance,radius);
                target.setDeltaMovement(target.getDeltaMovement().add(away.normalize().scale(force)));
                target.hurtMarked=true;
            }
        }
        if(!chargedCrystal&&direct instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity wall)
            wall.hurt(damageSources().thrown(this,owner),directDamage+blastDamage);
        if(!chargedCrystal) {
            server.sendParticles(ParticleTypes.EXPLOSION,origin.x,origin.y,origin.z,1,0,0,0,0);
            server.sendParticles(ParticleTypes.SMOKE,origin.x,origin.y,origin.z,16,.35,.35,.35,.08);
        }
        String[] impactSounds=profile==null?new String[]{"destiny2_gunpack:mountaintop.projectile_impact_0","destiny2_gunpack:mountaintop.projectile_impact_1"}:profile.impactSounds;
        if(impactSounds.length==0)server.playSound(null,origin.x,origin.y,origin.z,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,SoundSource.PLAYERS,2,1);
        for(String sound:impactSounds)server.playSound(null,origin.x,origin.y,origin.z,
            SoundEvent.createVariableRangeEvent(ResourceLocation.parse(sound)),SoundSource.PLAYERS,2,1);
        discard();
    }
    // noSave registry entry: an unloaded projectile may not restart with a lost ShotContext.
    @Override protected void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);}
    @Override protected void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);armed=false;}
}
