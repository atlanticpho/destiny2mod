package com.atlanticpho.destiny2mod.entity;
import com.atlanticpho.destiny2mod.ability.StasisPassives;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.EventHooks;

/** Shared, server-owned skill projectile. Native meshes are presentation only;
 * payload numbers, collision radius and steering are explicit MC adapters. */
public final class GuardianSkillProjectileEntity extends Projectile {
    public record Payload(String kind,GuardianElement element,float directDamage,float splashDamage,double splashRadius,
        int lifetimeTicks,double gravity,double drag,int freezeTicks,int slowTicks,int scorchStacks,int volatileTicks,
        int bounces,boolean recoverable,double knockback,boolean igniteScorched,double trackingRadius,double trackingTurn,int fuseTicks){
        public Payload {
            if((switch(kind){case "melee","grenade","grenade_child","super","super_child"->false;default->true;})||element==null
                ||!(directDamage>=0&&directDamage<=256)||!(splashDamage>=0&&splashDamage<=256)||!(splashRadius>=0&&splashRadius<=16)
                ||lifetimeTicks<1||lifetimeTicks>1200||!(gravity>=0&&gravity<=.5)||!(drag>=.5&&drag<=1)||freezeTicks<0||freezeTicks>400
                ||slowTicks<0||slowTicks>1200||scorchStacks<0||scorchStacks>100||volatileTicks<0||volatileTicks>1200
                ||bounces<0||bounces>8||!(knockback>=0&&knockback<=3)||!(trackingRadius>=0&&trackingRadius<=16)||!(trackingTurn>=0&&trackingTurn<=1)
                ||fuseTicks<0||fuseTicks>lifetimeTicks)throw new IllegalArgumentException("Invalid MC skill projectile payload");
        }
    }
    private static final EntityDataAccessor<Long> HASH=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> REST_START=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> GROUND_CONTACT=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> GRAVITY=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DRAG=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> GRENADE_BOUNCES=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> BIRTH=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.LONG);
    // Only the second Work16 entity owns 80C31FD3. Replicate it before tracking starts.
    private static final EntityDataAccessor<Boolean> SECOND_SOURCE=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.BOOLEAN);
    public boolean wrathVoice(){return inventoryHash()==3683904166L&&entityData.get(SECOND_SOURCE);}
    @Override public void onSyncedDataUpdated(java.util.List<SynchedEntityData.DataValue<?>> changes){
        super.onSyncedDataUpdated(changes);
        // The per-key callback can see HASH before SECOND_SOURCE. Only observe
        // the complete packet, including the throw ordinal, owner and birth.
        if(level().isClientSide&&inventoryHash()==2625980631L)
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.sickleSynced(this);
    }
    public boolean stormSickle(){return inventoryHash()==2625980631L&&entityData.get(SECOND_SOURCE);}
    private static final EntityDataAccessor<Boolean> DERIVED=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SWARM_TRACKING=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SWARM_ACTIVE_SECONDS=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Long> CAST_IDENTITY=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> GUIDANCE_TURN=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> GUIDANCE_TARGET=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.INT);
    private NativeSwarmMcMotion swarmMotion;
    private NativeSwarmTargeting<LivingEntity> swarmTargets;
    private Set<UUID> swarmBirthOverlaps;
    private BallLightning ballLightning;
    private Payload payload;
    private WeakReference<ServerPlayer> sourceOwner;
    private GuardianClass sourceClass;
    private long castIdentity;
    // Server-only state of this transient projectile, fixed when the cast releases.
    private boolean overcharged;
    public boolean overcharged(){return overcharged;}
    private Vec3 launchDirection=Vec3.ZERO;
    private Vec3 surfaceNormal=new Vec3(0,1,0);
    private int age,bounces,restAge;
    // MC collision response, not recovered D2 restitution/friction constants.
    private static final double HAMMER_RESTITUTION=.45,HAMMER_TANGENTIAL_RETAIN=.68,HAMMER_SETTLE_SPEED=.075;
    private int hammerContactAge=-1;
    private boolean armed,hitTarget;
    // A local visual prediction only. It never writes RESTING or publishes
    // an impact/lifecycle event; the server still owns every actual contact.
    private Vec3 clientSolarContact,clientSolarResumeVelocity;
    private WeakReference<LivingEntity> fireboltTarget;
    private final Set<UUID> hitTargets=new HashSet<>();
    public GuardianSkillProjectileEntity(EntityType<? extends GuardianSkillProjectileEntity> type,Level level){super(type,level);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){builder.define(HASH,0L);builder.define(REST_START,-1L);builder.define(GROUND_CONTACT,false);builder.define(GRAVITY,0f);builder.define(DRAG,1f);builder.define(BIRTH,-1L);builder.define(GRENADE_BOUNCES,0);builder.define(DERIVED,false);builder.define(SECOND_SOURCE,false);builder.define(SWARM_TRACKING,false);builder.define(SWARM_ACTIVE_SECONDS,0f);builder.define(CAST_IDENTITY,0L);builder.define(GUIDANCE_TARGET,-1);builder.define(GUIDANCE_TURN,0f);builder.define(FIRST_GUIDANCE,-1L);
    }
    public boolean swarmTracking(){return entityData.get(SWARM_TRACKING);}
    public float swarmActiveSeconds(){return entityData.get(SWARM_ACTIVE_SECONDS);}
    public int swarmTargetId(){return swarmTargets==null||swarmTargets.target()==null?-1:swarmTargets.target().getId();}
    public long swarmQueryCount(){return swarmTargets==null?0:swarmTargets.queries();}
    public String swarmTargetDecision(){return swarmTargets==null?"unqueried":swarmTargets.decision();}
    public long inventoryHash(){return entityData.get(HASH);}
    /** Published with the real entity, before tracking and any immediate sweep. */
    public long castIdentity(){return entityData.get(CAST_IDENTITY);}
    /** Only the real server steering choice is synchronized for Song VFX. */
    private static final EntityDataAccessor<Long> FIRST_GUIDANCE=SynchedEntityData.defineId(GuardianSkillProjectileEntity.class,EntityDataSerializers.LONG);
    public long firstGuidanceTick(){return entityData.get(FIRST_GUIDANCE);}
    public int guidanceTargetId(){return entityData.get(GUIDANCE_TARGET);}
    public int songTargetId(){return guidanceTargetId();}
    public boolean songSecondaryCarrier(){return inventoryHash()==2274196884L&&payload!=null
        &&payload.kind().equals("super_child")&&payload.trackingRadius()>0;}
    public Payload payload(){return payload;}
    public long restStartTick(){return entityData.get(REST_START);}
    public boolean restingOnBlock(){return isResting()&&entityData.get(GROUND_CONTACT);}
    public boolean isResting(){return restStartTick()>=0;}
    /** Gathering Storm keeps its original world mesh through the deployed field. */
    public void lodgeGatheringStorm(Vec3 point){
        var direction=getDeltaMovement().normalize();
        setYRot((float)Math.toDegrees(Math.atan2(-direction.x,direction.z)));
        setXRot((float)Math.toDegrees(Math.atan2(-direction.y,direction.horizontalDistance())));
        setPos(point);
        rest();
    }
    /** Server world time, including for clients that start tracking mid-flight. */
    public long birthGameTime(){return entityData.get(BIRTH);}
    public Vec3 launchDirection(){return launchDirection;}
    public Vec3 surfaceNormal(){return surfaceNormal;}
    // Server cast state, captured at collision before rest() clears the velocity.
    private int classifiedContacts;
    public int classifiedContacts(){return classifiedContacts;}
    public int grenadeBounceCount(){return entityData.get(GRENADE_BOUNCES);}
    public boolean isDerivedProjectile(){return entityData.get(DERIVED);}
    public boolean clientKnifePredictionHeld(){return level().isClientSide&&clientSolarContact!=null;}
    public Vec3 clientKnifePredictionPoint(){return clientSolarContact;}
    /** A Firebolt child keeps the actual target selected by the server query. */
    public void fireboltTarget(LivingEntity target){
        if(inventoryHash()!=2202441959L||payload==null||!payload.kind().equals("grenade_child")||target.level()!=level())throw new IllegalStateException("Invalid Firebolt target binding");
        fireboltTarget=new WeakReference<>(target);
    }
    public static GuardianSkillProjectileEntity spawn(ServerPlayer owner,long hash,Vec3 position,Vec3 velocity,Payload payload,long castIdentity){
        return spawn(owner,hash,position,velocity,payload,castIdentity,true,0);
    }
    public static GuardianSkillProjectileEntity spawnGrenade(ServerPlayer owner,long hash,Vec3 position,Vec3 velocity,Payload payload,long castIdentity,boolean overcharged){
        return spawn(owner,hash,position,velocity,payload,castIdentity,true,0,overcharged);
    }
    /** The actual finite melee ordinal is published before the initial eye sweep. */
    public static GuardianSkillProjectileEntity spawn(ServerPlayer owner,long hash,Vec3 position,Vec3 velocity,Payload payload,long castIdentity,int meleeOrdinal){
        if(meleeOrdinal<0||meleeOrdinal>=5)throw new IllegalArgumentException("Invalid finite melee projectile ordinal");
        return spawn(owner,hash,position,velocity,payload,castIdentity,true,meleeOrdinal);
    }
    public static GuardianSkillProjectileEntity spawnWrath(ServerPlayer owner,Vec3 origin,Vec3 velocity,Payload payload,long cast,int work){
        if(work<0||work>1||!payload.kind().equals("super_child"))throw new IllegalArgumentException("Winter Work16");
        return spawn(owner,3683904166L,origin,velocity,payload,cast,true,work);
    }
    /** MC attack ordinal, published before an immediate real eye sweep. */
    public static GuardianSkillProjectileEntity spawnHammerOfSol(ServerPlayer owner,Vec3 position,Vec3 velocity,Payload payload,long castIdentity,int attackOrdinal){
        if(attackOrdinal<0||attackOrdinal>=128||!payload.kind().equals("super_child"))throw new IllegalArgumentException("Invalid actual MC Hammer of Sol throw");
        return spawn(owner,2747500761L,position,velocity,payload,castIdentity,true,attackOrdinal);
    }
    /** Server-derived children originate at an already swept impact point. */
    public static GuardianSkillProjectileEntity spawnChild(ServerPlayer owner,long hash,Vec3 position,Vec3 velocity,Payload payload,long castIdentity){
        if(!payload.kind().endsWith("_child"))throw new IllegalArgumentException("Derived projectile requires child payload");
        return spawn(owner,hash,position,velocity,payload,castIdentity,false,0);
    }
    private static GuardianSkillProjectileEntity spawn(ServerPlayer owner,long hash,Vec3 position,Vec3 velocity,Payload payload,long castIdentity,boolean sweepEye,int meleeOrdinal){
        return spawn(owner,hash,position,velocity,payload,castIdentity,sweepEye,meleeOrdinal,false);
    }
    private static GuardianSkillProjectileEntity spawn(ServerPlayer owner,long hash,Vec3 position,Vec3 velocity,Payload payload,long castIdentity,boolean sweepEye,int meleeOrdinal,boolean overcharged){
        if(hash<=0||hash>0xffffffffL||castIdentity<=0||!owner.isAlive()||owner.isRemoved()||!Double.isFinite(position.lengthSqr())
            ||!Double.isFinite(velocity.lengthSqr())||velocity.lengthSqr()>14.45||!owner.serverLevel().hasChunkAt(BlockPos.containing(position)))return null;
        var projectile=new GuardianSkillProjectileEntity(ModRegistry.GUARDIAN_SKILL_PROJECTILE.get(),owner.level());
        projectile.setOwner(owner);projectile.sourceOwner=new WeakReference<>(owner);projectile.sourceClass=owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());projectile.payload=Objects.requireNonNull(payload);
        projectile.overcharged=overcharged;
        if((hash==3683904166L&&meleeOrdinal==1)||(hash==2625980631L&&payload.freezeTicks()==0))projectile.entityData.set(SECOND_SOURCE,true);
        // Snapshot before the initial eye sweep. A point-blank hit may resolve inside spawn().
        projectile.winterGrenade=sweepEye&&payload.element()==GuardianElement.STASIS
                &&NativeGrenadeGameplay.profile(hash)!=null&&StasisPassives.has(owner,StasisPassives.WINTER);
        projectile.castIdentity=castIdentity;projectile.entityData.set(CAST_IDENTITY,castIdentity);projectile.launchDirection=velocity.normalize();projectile.bounces=payload.bounces();projectile.armed=true;
        projectile.entityData.set(HASH,hash);projectile.entityData.set(GRAVITY,(float)payload.gravity());
        projectile.entityData.set(GUIDANCE_TURN,(float)payload.trackingTurn());projectile.entityData.set(DRAG,(float)payload.drag());projectile.entityData.set(BIRTH,owner.level().getGameTime());
        projectile.entityData.set(DERIVED,payload.kind().endsWith("_child"));
        projectile.setPos(position);projectile.setDeltaMovement(velocity);projectile.updateRotation();
        if(hash==1232050830L)projectile.ballLightning=projectile.new BallLightning(owner);
        if(hash==3199702642L&&payload.kind().equals("grenade_child")){
            projectile.swarmMotion=new NativeSwarmMcMotion();
            projectile.swarmTargets=new NativeSwarmTargeting<>();
            projectile.swarmBirthOverlaps=new HashSet<>();
            for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,projectile.getBoundingBox().inflate(.18),t->MeleeCombat.enemy(owner,t)&&t.getBoundingBox().inflate(.18).contains(position)))projectile.swarmBirthOverlaps.add(target.getUUID());
        }
        if(!owner.level().addFreshEntity(projectile))return null;
        if(!projectile.isRemoved()&&"melee".equals(payload.kind()))NativeMeleeGameplay.launched(owner,projectile);
        if(!projectile.isRemoved()&&payload.kind().startsWith("super"))NativeSuperGameplay.launched(owner,projectile);
        //Publish the accepted association before an immediate eye-sweep impact can create its field.
        NativeSolarGrenadeEvents.released(projectile);
        if(hash==852252789L)NativeThrowingHammerEvents.released(projectile);
        if(hash==4016776973L)NativeProximityKnifeEvents.released(projectile);
        if(hash==4016776974L||hash==4016776975L||hash==4016776972L)NativeHunterSolarKnifeEvents.released(projectile,meleeOrdinal);
        if(hash==2747500761L)NativeHammerOfSolEvents.released(projectile,meleeOrdinal);
        if(hash==375052471L){NativeBladeBarrageFlight.released(projectile);NativeBladeBarrageEvents.released(projectile);}
        if(hash==NativeStormsEdge.INVENTORY)NativeStormsEdge.projectileReleased(projectile);
        if(projectile.songSecondaryCarrier())com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.carrier(projectile,
            com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.SECONDARY_RELEASE,position,velocity);
        if(hash==2274196886L)NativeDaybreakFxEvents.released(projectile);
        // Animated/adapter spawn positions may be in front of cover. Sweep from
        // the eye once so throwing cannot put a projectile through that cover.
        if(!sweepEye)return projectile;
        Vec3 eye=owner.getEyePosition();
        var block=owner.level().clip(new ClipContext(eye,position,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,projectile));
        Vec3 stop=block.getType()==HitResult.Type.MISS?position:block.getLocation();
        var barrier=BarricadeEntity.trace(owner.level(),eye,stop);
        projectile.commitCollision(barrier!=null?barrier:block);
        return projectile;
    }
    private boolean validOwner(){
        var owner=sourceOwner==null?null:sourceOwner.get();
        return owner!=null&&getOwner()==owner&&owner.isAlive()&&!owner.isRemoved()&&owner.serverLevel()==level()
            &&!owner.hasDisconnected()&&(owner.server.getPlayerList().getPlayer(owner.getUUID())==null||owner.server.getPlayerList().getPlayer(owner.getUUID())==owner)
            &&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==sourceClass
            &&owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).guardianClass()==sourceClass
            &&owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()==payload.element();
    }
    @Override public boolean isPickable(){return inventoryHash()==SolarPassives.GAMBLE&&!isRemoved();}
    @Override public boolean canBeHitByProjectile(){return isPickable();}
    public boolean shootGamble(Entity shooter){
        if(!(shooter instanceof ServerPlayer)||!armed||inventoryHash()!=SolarPassives.GAMBLE||!validOwner())return false;
        detonateGamble((ServerPlayer)getOwner(),position(),true);return true;
    }
    private void detonateGamble(ServerPlayer p,Vec3 point,boolean shot){
        armed=false;discard();
        GuardianElementFx.send(p,SolarPassives.GAMBLE,GuardianElement.SOLAR,shot?"impact_child":"impact",
                point,Vec3.ZERO,0,1,GuardianElementFx.nextId());
        SolarPassives.gamble(p,point);
    }
    private boolean winterGrenade;
    public boolean winterGrenade(){return winterGrenade;}
    public void shatterVariant(boolean winter){winterGrenade=winter;}
    private LivingEntity coldTarget;
    private int coldRemaining;
    private boolean coldWinter;
    public void excludeStasisTarget(LivingEntity target){hitTargets.add(target.getUUID());}
    public void coldTarget(LivingEntity target,int remaining,boolean winter){
        if(inventoryHash()!=1399219L||!isDerivedProjectile()||target.level()!=level()||remaining<0)
            throw new IllegalArgumentException("Invalid Coldsnap child");
        coldTarget=target;coldRemaining=remaining;coldWinter=winter;
    }
    @Override protected boolean canHitEntity(Entity target){
        if(coldTarget!=null&&target!=coldTarget)return false;
        if(swarmBirthOverlaps!=null&&swarmBirthOverlaps.contains(target.getUUID()))return false;
        // The exact BarricadeEntity.trace below owns this pane. Admitting it
        // to the expanded living sweep hits an inflated box before the real
        // plane and also fills the rally opening.
        if(target instanceof StasisCrystalEntity crystal)
            return inventoryHash()==1399218L&&payload!=null&&payload.kind().equals("grenade")&&!isDerivedProjectile()&&crystal.isPickable();
        if(target instanceof BarricadeEntity)return false;
        if(inventoryHash()==2202441959L&&isDerivedProjectile())
            return fireboltTarget!=null&&target==fireboltTarget.get()&&getOwner() instanceof ServerPlayer owner
                &&target instanceof LivingEntity living&&MeleeCombat.enemy(owner,living)&&target.canBeHitByProjectile();
        if(payload!=null&&payload.kind().equals("grenade")&&inventoryHash()==1841016428L&&getOwner() instanceof ServerPlayer owner&&target instanceof LivingEntity living)
            return living!=owner&&NativeGrenadeGameplay.healingAlly(owner,living);
        return getOwner() instanceof ServerPlayer owner&&target instanceof LivingEntity living&&!hitTargets.contains(target.getUUID())
            &&MeleeCombat.enemy(owner,living)&&target.canBeHitByProjectile();
    }
    @Override public void tick(){
        if(isRemoved())return;
        super.tick();
        if(level().isClientSide){
            if(!isResting()){
                if(inventoryHash()==852252789L)predictClientHammer();
                else if(clientSweptSolarCarrier())predictSweptSolarFlight();
                else{setPos(position().add(flightStep()));finishFlightStep();updateRotation();}
            }return;
        }
        if(!armed&&isResting()&&inventoryHash()==NativeHunterSuperAuthority.GATHERING_STORM)return;
        if(!armed&&isResting()&&payload!=null&&payload.kind().equals("grenade")) {if(!validOwner()||!level().hasChunkAt(blockPosition()))discard();return;}
        if(!armed||payload==null||!validOwner()){discard();return;}
        var owner=(ServerPlayer)getOwner();age++;
        if(!level().hasChunkAt(blockPosition())){discard();return;}
        if(ballLightning!=null&&isResting()){
            if(++restAge%10==0)ballLightning.strike(owner,ballLightning.below(owner));
            return;
        }
        if(hammerContactAge>=0)hammerContactAge++;
        boolean hammerContactClock=inventoryHash()==852252789L&&NativeThrowingHammerEvents.ownsRestingLifetime(this);
        if(ballLightning==null&&!hammerContactClock&&age>=payload.lifetimeTicks()||payload.fuseTicks()>0&&age>=payload.fuseTicks()){
            // A Tripmine that never contacted a surface expires in flight;
            // elapsed lifetime does not manufacture a floating deployed mine.
            if(inventoryHash()==2946990961L){discard();return;}
            publishSkipTerminal(position());
            if(payload.kind().equals("grenade")){
                var grenade=NativeGrenadeGameplay.profile(inventoryHash());
                if(grenade!=null&&(grenade.behaviour().equals("scatter")||grenade.behaviour().equals("axion")))discard();
                else finishGrenade(null,position());
            }
            else if(payload.kind().equals("super")&&payload.fuseTicks()>0)finishSuper(null,position());else discard();return;
        }
        if(isResting()){
            // A recoverable hammer rests on supporting ground, never on the
            // wall/entity it last touched. Removing that support resumes gravity.
            if(inventoryHash()==852252789L&&level().clip(new ClipContext(position(),position().add(0,-.10,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS){
                entityData.set(REST_START,-1L);restAge=0;hasImpulse=true;
            }
        }
        if(isResting()){
            restAge++;
            if(payload.recoverable()&&restAge>=5&&owner.distanceToSqr(this)<=1.8&&MeleeCombat.visible(owner,owner.getEyePosition(),position())){
                NativeMeleeGameplay.recoverHammer(owner,hitTarget);
                if(inventoryHash()==852252789L)NativeThrowingHammerEvents.recovered(this);
                discard();
            }
            return;
        }
        if(inventoryHash()==852252789L&&hammerContactAge>=5&&payload.recoverable()
            &&owner.distanceToSqr(this)<=1.8&&MeleeCombat.visible(owner,owner.getEyePosition(),position())){
            NativeMeleeGameplay.recoverHammer(owner,hitTarget);NativeThrowingHammerEvents.recovered(this);discard();return;
        }
        guide(owner);
        if(isRemoved())return;
        Vec3 from=position(),motion=flightStep(),to=from.add(motion);
        if(!Double.isFinite(to.lengthSqr())||motion.lengthSqr()>14.45||!loadedSegment(from,to)){discard();return;}
        HitResult result=traceMovement(from,to,this::canHitEntity);
        if(commitCollision(result))return;
        setPos(to);finishFlightStep();updateRotation();
        if(ballLightning!=null){
            var recipients=ballLightning.below(owner);
            if(!recipients.isEmpty()||age>=payload.lifetimeTicks())ballLightning.strike(owner,recipients);
        }
        if(payload.trackingRadius()>0&&inventoryHash()==2299867342L){
            var near=level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(.75),t->MeleeCombat.enemy(owner,t)&&MeleeCombat.visible(owner,position(),t.getBoundingBox().getCenter()));
            if(!near.isEmpty()){impact(new EntityHitResult(near.getFirst(),position()));return;}
        }

    }
    /** The same nearest solid/body/pane reader used by the server movement.
     * A client prediction supplies only a side-appropriate target predicate. */
    private HitResult traceMovement(Vec3 from,Vec3 to,java.util.function.Predicate<net.minecraft.world.entity.Entity> predicate){
        var block=level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        var stop=block.getType()==HitResult.Type.MISS?to:block.getLocation();
        var hit=GrenadeCollision.trace(this,from,stop,ballLightning==null?.18f:.4f,predicate);
        return hit==null?block:hit;
    }
    private boolean clientSweptSolarCarrier(){
        return inventoryHash()==NativeWarlockSuperMovement.DAYBREAK||inventoryHash()==2747500761L||inventoryHash()==4016776973L||com.atlanticpho.destiny2mod.network.HunterSolarKnifeLifecyclePacket.owns(inventoryHash());
    }
    /** Predict only solid contacts; damage, entity contacts, lifetime and pickup
     * remain server owned. Both sides use the same explicit MC bounce response. */
    private void predictClientHammer(){
        Vec3 from=position(),motion=flightStep(),to=from.add(motion);
        if(!Double.isFinite(to.lengthSqr())||motion.lengthSqr()>14.45||!loadedSegment(from,to))return;
        var hit=traceMovement(from,to,target->false);
        if(hit.getType()==HitResult.Type.MISS){setPos(to);updateRotation();return;}
        Vec3 normal=contactNormal(hit,motion),point=hit.getLocation().add(normal.scale(.025));
        setPos(point);setDeltaMovement(hammerBounce(getDeltaMovement(),normal));updateRotation();
    }
    private static Vec3 contactNormal(HitResult hit,Vec3 incoming){
        if(hit instanceof BlockHitResult block)return Vec3.atLowerCornerOf(block.getDirection().getNormal());
        if(hit instanceof EntityHitResult entity&&entity.getEntity() instanceof BarricadeEntity barrier){
            double yaw=Math.toRadians(barrier.getYRot());var normal=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
            return normal.dot(incoming)>0?normal.reverse():normal;
        }
        return incoming.lengthSqr()>1e-12?incoming.normalize().reverse():new Vec3(0,1,0);
    }
    private static Vec3 hammerBounce(Vec3 incoming,Vec3 normal){
        double into=incoming.dot(normal);
        if(into>=0)return incoming;
        return incoming.subtract(normal.scale(into)).scale(HAMMER_TANGENTIAL_RETAIN).subtract(normal.scale(into*HAMMER_RESTITUTION));
    }
    private void bounceHammer(){
        if(hammerContactAge<0)hammerContactAge=0;
        Vec3 outgoing=hammerBounce(getDeltaMovement(),surfaceNormal);
        if(surfaceNormal.y>.5&&outgoing.lengthSqr()<HAMMER_SETTLE_SPEED*HAMMER_SETTLE_SPEED)rest();
        else{setDeltaMovement(outgoing);hasImpulse=true;updateRotation();}
    }
    /** MeleeCombat.enemy's current MC relationship rules, without requiring
     * the client owner to be a ServerPlayer. The exact pane has its own reader. */
    private boolean clientSolarCanHit(Entity target){
        return !(target instanceof BarricadeEntity)&&getOwner() instanceof net.minecraft.world.entity.player.Player owner
            &&target instanceof LivingEntity living&&!hitTargets.contains(target.getUUID())&&living!=owner
            &&living.isAlive()&&!living.isSpectator()&&!owner.isAlliedTo(living)
            &&(!(living instanceof net.minecraft.world.entity.player.Player other)||owner.canHarmPlayer(other))
            &&target.canBeHitByProjectile();
    }
    private void holdPredictedSolarContact(Vec3 point){
        if(clientSolarContact==null)clientSolarResumeVelocity=getDeltaMovement();
        clientSolarContact=point;setPos(point);setDeltaMovement(Vec3.ZERO);
        // getPosition(partial) must not interpolate an older predicted point
        // through the collision surface after this local clamp/correction.
        setOldPosAndRot();
    }
    private void predictSweptSolarFlight(){
        if(clientSolarContact!=null){holdPredictedSolarContact(clientSolarContact);return;}
        if(inventoryHash()==NativeWarlockSuperMovement.DAYBREAK&&level().getEntity(guidanceTargetId()) instanceof LivingEntity target)
            steerTowards(target,entityData.get(GUIDANCE_TURN));
        Vec3 from=position(),motion=flightStep(),to=from.add(motion);
        if(!Double.isFinite(to.lengthSqr())||motion.lengthSqr()>14.45||!loadedSegment(from,to)){holdPredictedSolarContact(from);return;}
        var result=traceMovement(from,to,this::clientSolarCanHit);
        if(result.getType()!=HitResult.Type.MISS){
            Vec3 point=result.getLocation();
            if(result instanceof BlockHitResult block)point=point.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(.025));
            else if(result instanceof EntityHitResult entity&&entity.getEntity() instanceof BarricadeEntity barrier){
                // Same MC placement offset as the authoritative impact path.
                double yaw=Math.toRadians(barrier.getYRot());var normal=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
                if(normal.dot(motion)>0)normal=normal.reverse();point=point.add(normal.scale(.025));
            }
            holdPredictedSolarContact(point);return;
        }
        setPos(to);finishFlightStep();updateRotation();
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps){
        if(level().isClientSide&&clientSweptSolarCarrier()){
            var resume=clientSolarContact==null?null:clientSolarResumeVelocity;clientSolarContact=null;clientSolarResumeVelocity=null;
            super.lerpTo(x,y,z,yaw,pitch,steps);
            if(resume!=null)setDeltaMovement(resume);
            setOldPosAndRot();return;
        }
        super.lerpTo(x,y,z,yaw,pitch,steps);
    }
    @Override public void lerpMotion(double x,double y,double z){
        super.lerpMotion(x,y,z);
        if(level().isClientSide&&clientSweptSolarCarrier()&&clientSolarContact!=null){
            // Keep the newest server velocity for a later position correction.
            // A motion packet alone cannot push an already clipped visual
            // through a solid surface before the authoritative position arrives.
            clientSolarResumeVelocity=getDeltaMovement();setDeltaMovement(Vec3.ZERO);
        }
    }
    private boolean loadedSegment(Vec3 from,Vec3 to){
        int minX=BlockPos.containing(Math.min(from.x,to.x),0,0).getX()>>4,maxX=BlockPos.containing(Math.max(from.x,to.x),0,0).getX()>>4;
        int minZ=BlockPos.containing(0,0,Math.min(from.z,to.z)).getZ()>>4,maxZ=BlockPos.containing(0,0,Math.max(from.z,to.z)).getZ()>>4;
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!level().hasChunk(x,z))return false;
        return true;
    }
    /** BD9444/BD9448 averages the two velocities before BD9548 applies dt. */
    static final class Flight {
        static boolean usesMidpoint(long item) {
            return item==852252789L || item==NativeSolarSuperMovement.HAMMER_OF_SOL || item==NativeWarlockSuperMovement.DAYBREAK;
        }
        static Vec3 accelerate(Vec3 initial,float drag,float gravity) {
            return initial.scale(drag).add(0,-gravity,0);
        }
        static Vec3 midpoint(Vec3 initial,Vec3 accelerated) {
            return initial.add(accelerated).scale(.5);
        }
        private Flight() {}
    }
    private void integrate(){
        setDeltaMovement(Flight.accelerate(getDeltaMovement(),entityData.get(DRAG),entityData.get(GRAVITY)));
    }
    private Vec3 flightStep(){
        var initial=getDeltaMovement();
        if(!Flight.usesMidpoint(inventoryHash()))return initial;
        integrate();
        return Flight.midpoint(initial,getDeltaMovement());
    }
    private void finishFlightStep(){if(!Flight.usesMidpoint(inventoryHash()))integrate();}
    private void guide(ServerPlayer owner){
        if(inventoryHash()==2202441959L&&payload.kind().equals("grenade_child")){
            var target=fireboltTarget==null?null:fireboltTarget.get();
            if(target==null||target.level()!=level()||!MeleeCombat.enemy(owner,target)){discard();return;}
            Vec3 heading=target.getBoundingBox().getCenter().subtract(position()).normalize();
            setDeltaMovement(heading.scale(getDeltaMovement().length()));return;
        }
        if(inventoryHash()==3199702642L&&payload.kind().equals("grenade_child")){
            // MC's expanded AABB sweep reports a hit immediately when born
            // inside an actor. Re-enable that actor after physically exiting;
            // no timer or permanent exclusion of the deployment target.
            swarmBirthOverlaps.removeIf(id->{var entity=((ServerLevel)level()).getEntity(id);return entity==null||!entity.getBoundingBox().inflate(.18).contains(position());});
            var target=swarmTargets.step((level().getGameTime()+1)*33660L,new NativeSwarmMcTargets(owner,position()));
            entityData.set(SWARM_TRACKING,target!=null);
            setDeltaMovement(swarmMotion.step(position(),getDeltaMovement(),launchDirection,target==null?null:NativeSwarmMcTargets.sample(target),level().getGameTime()));
            entityData.set(SWARM_ACTIVE_SECONDS,swarmMotion.activeSeconds());hasImpulse=true;return;
        }
        if(coldTarget!=null){
            if(coldTarget.level()!=level()||!MeleeCombat.enemy(owner,coldTarget)||StasisCrystalCombat.frozen(coldTarget)){discard();return;}
            steerTowards(coldTarget,payload.trackingTurn());return;
        }
        if(payload.trackingRadius()<=0||payload.trackingTurn()<=0)return;
        LivingEntity best=null;double distance=payload.trackingRadius()*payload.trackingRadius();
        for(var target:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(payload.trackingRadius()),t->MeleeCombat.enemy(owner,t)&&!hitTargets.contains(t.getUUID()))){
            double d=distanceToSqr(target);if(d<distance&&MeleeCombat.visible(owner,position(),target.getBoundingBox().getCenter())){best=target;distance=d;}
        }
        if(best!=null&&payload.element()==GuardianElement.ARC&&payload.kind().equals("grenade_child")&&firstGuidanceTick()<0)
            entityData.set(FIRST_GUIDANCE,level().getGameTime());
        if(songSecondaryCarrier()||inventoryHash()==2299867342L||inventoryHash()==NativeWarlockSuperMovement.DAYBREAK
                ||inventoryHash()==1656118682L||payload.element()==GuardianElement.ARC&&payload.kind().equals("grenade_child"))
            entityData.set(GUIDANCE_TARGET,best==null?-1:best.getId());
        if(inventoryHash()==2274196886L)NativeDaybreakFxEvents.trackingTarget(this,best);
        if(best!=null)steerTowards(best,payload.trackingTurn());
    }
    private void steerTowards(LivingEntity target,double turn){
        var motion=getDeltaMovement();
        var desired=target.getBoundingBox().getCenter().subtract(position()).normalize().scale(motion.length());
        setDeltaMovement(motion.lerp(desired,turn));
    }
    private void publishSkipTerminal(Vec3 point){
        if(inventoryHash()==146194908L&&payload.kind().equals("grenade_child")&&getOwner() instanceof ServerPlayer owner)
            com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.childEnded(owner,inventoryHash(),castIdentity(),getUUID(),point,getDeltaMovement());
    }
    private boolean commitCollision(HitResult hit){
        if(hit.getType()==HitResult.Type.MISS||EventHooks.onProjectileImpact(this,hit))return false;
        impact(hit);
        return true;
    }
    private void impact(HitResult hit){
        if(!armed||!validOwner())return;
        var owner=(ServerPlayer)getOwner();Vec3 point=hit.getLocation();
        if(inventoryHash()==3683904166L&&isDerivedProjectile())
            GuardianElementFx.send(owner,inventoryHash(),GuardianElement.STASIS,"wrath_hit",point,
                hit instanceof BlockHitResult surface?Vec3.atLowerCornerOf(surface.getDirection().getNormal()):getDeltaMovement().normalize().reverse(),0,0,GuardianElementFx.nextId());
        if((inventoryHash()==StasisPassives.BOLTS||inventoryHash()==StasisPassives.LANCE||inventoryHash()==1399218L)&&isDerivedProjectile())
            GuardianElementFx.send(owner,inventoryHash(),GuardianElement.STASIS,inventoryHash()==1399218L?"impact_child":"impact",point,
                hit instanceof BlockHitResult surface?Vec3.atLowerCornerOf(surface.getDirection().getNormal()):getDeltaMovement().normalize().reverse(),0,20,GuardianElementFx.nextId());
        if(inventoryHash()==SolarPassives.GAMBLE){detonateGamble(owner,point,false);return;}
        if(hit instanceof BlockHitResult block){surfaceNormal=Vec3.atLowerCornerOf(block.getDirection().getNormal());point=point.add(surfaceNormal.scale(.025));}
        else if(hit instanceof EntityHitResult entity&&entity.getEntity() instanceof BarricadeEntity barrier){
            // A swept pane supplies its real surface normal, including at
            // oblique incidence. Reversing the incoming velocity tilts a
            // planted mine away from the physical barrier plane.
            double yaw=Math.toRadians(barrier.getYRot());surfaceNormal=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
            if(surfaceNormal.dot(getDeltaMovement())>0)surfaceNormal=surfaceNormal.reverse();
            point=point.add(surfaceNormal.scale(.025));
        }
        else if((inventoryHash()==1013086087L||inventoryHash()==1841016428L||inventoryHash()==3199702642L||inventoryHash()==852252789L||inventoryHash()==2747500761L||inventoryHash()==2274196886L)&&hit instanceof EntityHitResult)surfaceNormal=getDeltaMovement().normalize().reverse(); //MC swept living contact normal.
        setPos(point);
        Entity direct=hit instanceof EntityHitResult entity?entity.getEntity():null;
        if(inventoryHash()==1399218L&&payload.kind().equals("grenade")){
            // The writer compares Z of the source contact vector (+10..+1c),
            // before normal adjustment. MC up is Y. Terrain -> type 1; no
            // verified static subshape classification for an MC entity.
            if(hit instanceof EntityHitResult body&&!(direct instanceof BarricadeEntity)){
                var box=body.getEntity().getBoundingBox();
                Vec3 nearest=new Vec3(Math.clamp(point.x,box.minX,box.maxX),
                        Math.clamp(point.y,box.minY,box.maxY),Math.clamp(point.z,box.minZ,box.maxZ));
                surfaceNormal=point.subtract(nearest).normalize();
            }
            classifiedContacts=NativeGrenadeGameplay.classifiedContacts(classifiedContacts,
                    (float)surfaceNormal.y,hit instanceof BlockHitResult?1:0,-1);
        }
        if(ballLightning!=null){
            var recipients=ballLightning.below(owner);
            if(direct instanceof LivingEntity target&&MeleeCombat.enemy(owner,target)&&!recipients.contains(target))recipients.add(target);
            ballLightning.strike(owner,recipients);
            return;
        }
        publishSkipTerminal(point);
        if(inventoryHash()==4260353952L&&payload.kind().equals("super_child"))
        {
            boolean modified=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.modifiedShield(owner,castIdentity());
            // Modified contact group 2 owns Work2 for .25s. Work5 starts at .033s,
            // after the initial frame and before the original group retires.
            GuardianElementFx.send(owner,inventoryHash(),payload.element(),modified?"void_shield_modified":"void_contact",
                    point,surfaceNormal,0,modified?5:1,GuardianElementFx.nextId());
        }
        if(inventoryHash()==3232422679L&&payload.kind().equals("grenade_child")){
            Vec3 normal=hit instanceof BlockHitResult||direct instanceof BarricadeEntity?surfaceNormal:getDeltaMovement().normalize().reverse();
            GuardianElementFx.send(owner,inventoryHash(),payload.element(),"impact_child",point,normal,0,1,GuardianElementFx.nextId());
        }
        if(songSecondaryCarrier()&&direct instanceof LivingEntity)surfaceNormal=getDeltaMovement().normalize().reverse();
        if(inventoryHash()==2274196886L&&payload.kind().equals("super_child"))NativeDaybreakFxEvents.contact(this);
        if(payload.kind().equals("grenade")&&inventoryHash()==2581086849L){
            //Explicit MC reflection/restitution, not original physics constants.
            Vec3 normal=hit instanceof BlockHitResult||direct instanceof BarricadeEntity?surfaceNormal:getDeltaMovement().normalize().reverse();
            surfaceNormal=normal;setPos(point.add(normal.scale(.025)));
            Vec3 reflected=getDeltaMovement().subtract(normal.scale(2*getDeltaMovement().dot(normal))).scale(.55);
            entityData.set(GRENADE_BOUNCES,grenadeBounceCount()+1);
            if(direct!=null)hitTargets.add(direct.getUUID());
            if(normal.y>.5&&reflected.lengthSqr()<.01)rest();else{setDeltaMovement(reflected);hasImpulse=true;updateRotation();}
            return;
        }
        if(inventoryHash()==2747500761L){
            NativeHammerOfSolEvents.contact(this,direct==null?-1:direct.getId(),point,surfaceNormal);
            NativeHammerOfSolDamage.impact(this,direct,point,surfaceNormal);
            NativeHammerOfSolEvents.regionCompleted(this);
            discard();return;
        }
        NativeSwarmGrenadeEvents.droneContact(this);
        NativeMeleeGameplay.projectileVisualImpact(this,point);
        if(inventoryHash()==1470370539L||inventoryHash()==1470370538L)NativeSolarWarlockMeleeEvents.contact(this,point);
        if(inventoryHash()==3199702642L&&payload.kind().equals("grenade_child")){
            // C30450 contact -> C3111E/C3B0F0 Work29. The native live
            // 25A3FBC0 scale producer remains unresolved. This explicit
            // base-size MC query scale is not a recovered native constant.
            NativeSwarmGrenadeDamage.contact(owner,NativeGrenadeGameplay.profile(inventoryHash()),castIdentity,point,surfaceNormal,this,direct,1.0);
            discard();return;
        }
        // The attached knife owns its contact before the generic construct
        // path can add direct+splash health damage. MC constructs are surfaces
        // for this adapter; native construct damage categories remain open.
        if(inventoryHash()==4016776973L&&NativeMeleeGameplay.projectileImpact(this,direct,point)){discard();return;}
        if(direct instanceof BarricadeEntity barrier){
            if(inventoryHash()==NativeStormsEdge.INVENTORY&&payload.kind().equals("super")){finishSuper(barrier,point);return;}
            if(inventoryHash()==852252789L&&payload.recoverable()){
                // One health event per real construct, while the physical
                // hammer can bounce from the same pane more than once.
                if(hitTargets.add(barrier.getUUID()))hitTarget|=barrier.hurt(new ArmorEffects.AbilityDamageSource(damageSources().indirectMagic(this,owner),ArmorStat.MELEE,true,
                    NativeThrowingHammerDamage.contact(castIdentity(),level().getGameTime())),payload.directDamage());
                NativeThrowingHammerEvents.contact(this,barrier,point,surfaceNormal);
                bounceHammer();return;
            }
            if(payload.kind().equals("grenade")&&Set.of(1013086087L,2581086849L,2946990961L).contains(inventoryHash())){
                // These independent grenade events own their fuse, convex or
                // sphere and construct receiver. Parent contact is not an
                // extra generic direct-damage event.
                finishGrenade(barrier,point);return;
            }
            if(com.atlanticpho.destiny2mod.network.HunterSolarKnifeLifecyclePacket.owns(inventoryHash())){
                // Keep the existing MC construct health policy, but carry the
                // selected knife's own event and actual collision lifecycle.
                // Native construct category/multiplier inputs remain unknown.
                barrier.hurt(new ArmorEffects.AbilityDamageSource(damageSources().indirectMagic(this,owner),ArmorStat.MELEE,true,
                    NativeHunterSolarKnifeDamage.event(inventoryHash(),castIdentity(),level().getGameTime(),false)),payload.directDamage()+payload.splashDamage());
                NativeHunterSolarKnifeEvents.contact(this,point);discard();return;
            }
            barrier.hurt(damageSources().indirectMagic(this,owner),payload.directDamage()+payload.splashDamage());
            publishSongContact(point);
            if(inventoryHash()==2274196886L&&payload.kind().equals("super_child"))NativeDaybreakFxEvents.regionCompleted(this);
            if(payload.kind().equals("grenade"))finishGrenade(barrier,point);else if(payload.kind().equals("super"))finishSuper(barrier,point);else discard();return;
        }
        if(payload.kind().equals("super")){
            if(inventoryHash()==NativeHunterSuperAuthority.GATHERING_STORM&&hit instanceof BlockHitResult)
                entityData.set(GROUND_CONTACT,true);
            finishSuper(direct,point);return;
        }
        if(payload.kind().equals("grenade")){
            if(hit instanceof BlockHitResult&&payload.fuseTicks()>0){rest();return;}
            finishGrenade(direct,point);return;
        }
        if(payload.kind().equals("grenade_child")&&payload.splashDamage()>0){
            armed=false;
            NativeGrenadeGameplay.detonateChild(owner,this,point);
            discard();return;
        }
        if(NativeMeleeGameplay.projectileImpact(this,direct,point)){discard();return;}
        LivingEntity living=direct instanceof LivingEntity target?target:null;
        if(living!=null&&MeleeCombat.enemy(owner,living)){
            hitTargets.add(living.getUUID());hitTarget=true;
            boolean precise=inventoryHash()==4016776975L&&point.y>=living.getY()+living.getBbHeight()*.75;
            float damage=payload.directDamage()*(precise?1.5f:1);
            var grenade=payload.kind().equals("grenade_child")?NativeGrenadeGameplay.profile(inventoryHash()):null;
            // Explicit MC shatter bonus, selected from the configured named
            // grenade behaviour. Powder-snow freezing is not a Stasis binding.
            if(payload.kind().equals("grenade_child")&&payload.element()==GuardianElement.STASIS&&damage==0
                    &&(payload.freezeTicks()>0||payload.slowTicks()>0)){
                boolean frozen=StasisCrystalCombat.frozen(living);
                SkillElementCombat.apply(owner,living,payload,point);
                if(coldTarget==living&&!frozen&&StasisCrystalCombat.frozen(living)){
                    NativeGrenadeGameplay.coldSeekers(owner,living.getBoundingBox().getCenter(),living,coldRemaining,coldWinter?2:1,coldWinter,castIdentity());
                }
                discard();return;
            }
            boolean shatter=grenade!=null&&grenade.behaviour().equals("shatter")&&StasisCrystalCombat.frozen(living);
            if(shatter)damage*=2;
            ArmorStat stat=damageStat();
            // A source-described multi-projectile cast must not lose its second
            // and third hits to vanilla's shared ten-tick hurt cooldown. Only
            // these finite, server-created casts bypass that MC limitation.
            boolean multi=inventoryHash()==3199702642L&&payload.kind().equals("grenade_child")||inventoryHash()==4016776972L||inventoryHash()==1470370539L||inventoryHash()==1470370538L||inventoryHash()==2274196884L||inventoryHash()==3683904166L;
            int priorInvulnerability=living.invulnerableTime;if(multi)living.invulnerableTime=0;
            boolean accepted=inventoryHash()==2202441959L&&payload.kind().equals("grenade_child")
                ?NativeFireboltGrenadeDamage.hit(owner,living,this,damage)
                :inventoryHash()==852252789L
                ?SkillElementCombat.hurt(owner,living,stat,payload.element(),damage,this,NativeThrowingHammerDamage.contact(castIdentity(),level().getGameTime()))
                :grenade!=null&&payload.element()==GuardianElement.SOLAR
                ?NativeSolarGrenadeDamage.hit(owner,living,inventoryHash(),castIdentity(),damage,this)
                :SkillElementCombat.hurt(owner,living,stat,payload.element(),damage,this);
            if(accepted){
                if((grenade!=null&&grenade.behaviour().equals("axion"))||(inventoryHash()==1656118682L&&isDerivedProjectile()))
                    com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.selectedRecipient(owner,inventoryHash(),castIdentity(),living,point,-1);
                if(shatter){
                    StasisPassives.shatter(owner,living,false);
                    if(winterGrenade)StasisPassives.shatterRefund(owner);
                }
                SkillElementCombat.apply(owner,living,payload,point.subtract(getDeltaMovement().normalize().scale(.2)));
                NativeMeleeGameplay.projectileHit(this,living,point);
                if(precise&&!living.isAlive()){owner.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);GuardianAbilities.sync(owner);}
                if(inventoryHash()==4220332374L)SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.MELEE,15,120);
            }else if(multi)living.invulnerableTime=priorInvulnerability;
        }
        if(payload.splashRadius()>0&&payload.splashDamage()>0){
            double diameter=2d*payload.splashRadius();
            for(var target:level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,diameter,diameter,diameter),t->t!=living&&MeleeCombat.enemy(owner,t))){
                if(target.getBoundingBox().distanceToSqr(point)<=payload.splashRadius()*payload.splashRadius()&&MeleeCombat.visible(owner,point,target.getBoundingBox().getCenter())
                    &&SkillElementCombat.hurt(owner,target,damageStat(),payload.element(),payload.splashDamage(),this))SkillElementCombat.apply(owner,target,payload,point);
            }
        }
        if(inventoryHash()==2274196886L&&payload.kind().equals("super_child"))NativeDaybreakFxEvents.regionCompleted(this);
        publishSongContact(point);
        if(songSecondaryCarrier()&&living!=null)continueSong(owner,point);
        if(payload.recoverable()){
            if(inventoryHash()==852252789L){NativeThrowingHammerEvents.contact(this,direct,point,surfaceNormal);bounceHammer();return;}
            rest();return;
        }
        if(bounces>0){
            bounces--;
            if(hit instanceof BlockHitResult block){Vec3 normal=Vec3.atLowerCornerOf(block.getDirection().getNormal());setDeltaMovement(getDeltaMovement().subtract(normal.scale(2*getDeltaMovement().dot(normal))).scale(.85));}
            else {
                LivingEntity next=null;double nearest=64;
                for(var target:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(8),t->MeleeCombat.enemy(owner,t)&&!hitTargets.contains(t.getUUID())))
                    if(distanceToSqr(target)<nearest&&MeleeCombat.visible(owner,point,target.getBoundingBox().getCenter())){next=target;nearest=distanceToSqr(target);}
                if(next==null){discard();return;}
                setDeltaMovement(next.getBoundingBox().getCenter().subtract(point).normalize().scale(Math.max(.6,getDeltaMovement().length())));
            }
            hasImpulse=true;updateRotation();
            if(inventoryHash()==4220332374L){
                // Keep the original entity, its Work4 emitters and ribbon. A velocity-only
                // packet turns a client extrapolation beyond the actual contact point.
                entityData.set(GRENADE_BOUNCES,grenadeBounceCount()+1);
                var viewers=owner.serverLevel().getChunkSource();
                viewers.broadcast(this,new net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket(this));
                viewers.broadcast(this,new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(this));
            }
            return;
        }
        discard();
    }
    /** Amplification is captured at paid release. Each strike resolves its current targets
     * below this carrier. Radius, depth and damage cadence are Minecraft host units. */
    private final class BallLightning {
        private static final double RADIUS=2.5,DEPTH=4;
        private final ServerPlayer caster;
        private final java.util.Set<UUID> fieldViewers = new java.util.HashSet<>();
        private int strikes;
        private int wave;
        BallLightning(ServerPlayer owner){
            caster=owner;
            strikes=owner.getData(ModAttachmentTypes.AMPLIFIED.get())>0?3:1;
        }
        private List<LivingEntity> below(ServerPlayer caster){
            Vec3 position=position();
            var volume=new AABB(position.x-RADIUS,position.y-DEPTH,position.z-RADIUS,
                position.x+RADIUS,position.y+.4,position.z+RADIUS);
            return caster.level().getEntitiesOfClass(LivingEntity.class,volume,target->{
                if(!MeleeCombat.enemy(caster,target))return false;
                var box=target.getBoundingBox();
                var closest=new Vec3(Math.clamp(position.x,box.minX,box.maxX),
                    Math.clamp(position.y,box.minY,box.maxY),Math.clamp(position.z,box.minZ,box.maxZ));
                double dx=position.x-closest.x,dz=position.z-closest.z;
                return dx*dx+dz*dz<=RADIUS*RADIUS&&MeleeCombat.visible(caster,position,closest);
            });
        }

        private void strike(ServerPlayer owner,List<LivingEntity> recipients){
            if(!isResting())rest();
            com.atlanticpho.destiny2mod.network.BallLightningWavePacket.publish(owner,GuardianSkillProjectileEntity.this,++wave,strikes==1,fieldViewers);
            for(var target:recipients)
                SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,GuardianElement.ARC,payload.directDamage(),null);
            if(--strikes==0)discard();
        }
    }
    private void rest(){setDeltaMovement(Vec3.ZERO);if(!isResting())entityData.set(REST_START,level().getGameTime());restAge=0;hasImpulse=true;}
    private void finishGrenade(Entity direct,Vec3 point){
        if(!armed)return;armed=false;
        var profile=NativeGrenadeGameplay.profile(inventoryHash());
        boolean retained=profile!=null&&profile.holdsProjectileAtContact();
        if(retained)rest();
        boolean fieldStarted=NativeGrenadeGameplay.impact(this,direct,point);
        if(!fieldStarted||!retained)discard();
    }
    @Override public void remove(RemovalReason reason) {
        if(sourceOwner!=null&&payload!=null&&"melee".equals(payload.kind()))NativeMeleeGameplay.removed(sourceOwner.get(),this);
        if(sourceOwner!=null&&payload!=null&&payload.kind().startsWith("super"))NativeSuperGameplay.removed(sourceOwner.get(),this);
        if(!level().isClientSide&&inventoryHash()==2274196886L)NativeDaybreakFxEvents.removed(this);
        if(!level().isClientSide&&songSecondaryCarrier())com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.carrier(this,
            com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.SECONDARY_REMOVED,position(),getDeltaMovement());
        if(!level().isClientSide&&inventoryHash()==375052471L){NativeBladeBarrageFlight.removed(this);NativeBladeBarrageEvents.removed(this);}
        if(!level().isClientSide&&inventoryHash()==2747500761L)NativeHammerOfSolEvents.removed(this);
        if(!level().isClientSide&&inventoryHash()==852252789L)NativeThrowingHammerEvents.removed(this,reason.name());
        if(!level().isClientSide&&(inventoryHash()==1470370539L||inventoryHash()==1470370538L))NativeSolarWarlockMeleeEvents.removed(this,reason.name());
        if(!level().isClientSide)NativeFireboltGrenadeEvents.boltRemoved(this);
        if(!level().isClientSide)NativeSolarGrenadeEvents.projectileRemoved(this);
        if(!level().isClientSide&&inventoryHash()==4016776973L)NativeProximityKnifeEvents.removed(this);
        if(!level().isClientSide&&(inventoryHash()==4016776974L||inventoryHash()==4016776975L||inventoryHash()==4016776972L))NativeHunterSolarKnifeEvents.removed(this,reason.name());
        if(ballLightning!=null&&!ballLightning.fieldViewers.isEmpty())
            com.atlanticpho.destiny2mod.network.BallLightningWavePacket.publish(ballLightning.caster,this,
                    com.atlanticpho.destiny2mod.network.BallLightningWavePacket.FIELD_CANCELLED,true,ballLightning.fieldViewers);
        super.remove(reason);
    }
    // Each contact terminates one client carrier. Give the next leg a fresh
    // entity identity under the same paid cast, never a second damage on a visited target.
    private void continueSong(ServerPlayer owner,Vec3 point){
        if(hitTargets.size()>=3||!NativeRoamingSupers.ownsSong(owner,castIdentity))return;
        LivingEntity next=null;
        double radius=payload.trackingRadius(),nearest=radius*radius;
        double diameter=2d*radius;
        for(var mob:level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,diameter,diameter,diameter),
            t->MeleeCombat.enemy(owner,t)&&!hitTargets.contains(t.getUUID()))){
            double d=mob.getBoundingBox().getCenter().distanceToSqr(point);
            if(d>1e-8&&d<nearest&&MeleeCombat.visible(owner,point,mob.getBoundingBox().getCenter())){
                next=mob;nearest=d;
            }
        }
        if(next==null)return;
        Vec3 velocity=next.getBoundingBox().getCenter().subtract(point).normalize().scale(Math.max(.6,getDeltaMovement().length()));
        var child=spawnChild(owner,inventoryHash(),point,velocity,payload,castIdentity);
        if(child!=null){
            child.hitTargets.addAll(hitTargets);
            child.entityData.set(GUIDANCE_TARGET,next.getId());
            NativeRoamingSupers.attachSong(owner,castIdentity,child);
        }
    }
    private void publishSongContact(Vec3 point){
        if(songSecondaryCarrier())com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.carrier(this,
            com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.SECONDARY_CONTACT,point,surfaceNormal);
    }
    private ArmorStat damageStat(){return payload.kind().startsWith("super")?ArmorStat.SUPER:payload.kind().startsWith("grenade")?ArmorStat.GRENADE:ArmorStat.MELEE;}
    private void finishSuper(Entity direct,Vec3 point){
        if(!armed)return;armed=false;
        if(!NativeSuperGameplay.impact(this,direct,point))discard();
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
}
