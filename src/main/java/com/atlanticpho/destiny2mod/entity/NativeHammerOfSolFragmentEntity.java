package com.atlanticpho.destiny2mod.entity;
import com.atlanticpho.destiny2mod.ability.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;

/** A real MC carrier for one original selected C310C8 child.
 * MC collision policy stops on first actual block/body contact; the original
 * bounce/contact-host response remains unknown. MC C304BF direct maximum4 is
 * an independently stated MC budget, not the authored vector's unit mapping.
 * The recovered source10s expiry stops heads; original CPU tails drain client-side. */
public final class NativeHammerOfSolFragmentEntity extends Entity {
 private static final EntityDataAccessor<Long> CAST=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> PARENT=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ORDINAL=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> PARENT_ORDINAL=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> WORK=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> PARENT_ELAPSED=SynchedEntityData.defineId(NativeHammerOfSolFragmentEntity.class,EntityDataSerializers.FLOAT);
 private UUID ownerUuid;private long bornTick;private boolean contacted,publishedRemoved;
 private Vec3 launchSource=Vec3.ZERO,perpendicularMc=Vec3.ZERO;
 private int interpolationSteps;private Vec3 interpolationTarget=Vec3.ZERO;
 public NativeHammerOfSolFragmentEntity(EntityType<? extends NativeHammerOfSolFragmentEntity> type,Level level){super(type,level);noPhysics=false;setNoGravity(true);}
 @SuppressWarnings("unchecked") public static EntityType<NativeHammerOfSolFragmentEntity> registeredType(){return(EntityType<NativeHammerOfSolFragmentEntity>)BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("destiny2mod:hammer_of_sol_fragment")).orElseThrow(()->new IllegalStateException("Actual HOS fragment EntityType must be registered"));}
 private static boolean validBranch(int work,float elapsed) {
        return Float.isFinite(elapsed)&&elapsed>=0
                &&(elapsed<NativeHammerOfSolFragmentSource.CONTACT_ELAPSED_THRESHOLD?7:8)==work;
    }
    public void initialize(ServerPlayer owner,long cast,int parentOrdinal,int parent,int work,float elapsed,int ordinal,Vec3 position,Vec3 velocitySource,Vec3 perpendicular){
  if(level().isClientSide||cast<=0||owner.level()!=level())throw new IllegalStateException("Actual paid server owner required");
  if(!validBranch(work,elapsed))throw new IllegalArgumentException("Exact basic elapsed branch required");
  ownerUuid=owner.getUUID();bornTick=level().getGameTime();launchSource=velocitySource;perpendicularMc=perpendicular;
  entityData.set(CAST,cast);entityData.set(OWNER,owner.getId());entityData.set(PARENT,parent);entityData.set(ORDINAL,ordinal);entityData.set(PARENT_ORDINAL,parentOrdinal);entityData.set(WORK,work);entityData.set(PARENT_ELAPSED,elapsed);setPos(position);setDeltaMovement(NativeHammerOfSolFragmentSource.mc(velocitySource).scale(1/(20.*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK)));
 }
 public long castIdentity(){return entityData.get(CAST);}public int ownerId(){return entityData.get(OWNER);}public int parentProjectile(){return entityData.get(PARENT);}public int fragmentOrdinal(){return entityData.get(ORDINAL);}public int parentOrdinal(){return entityData.get(PARENT_ORDINAL);}
 public UUID ownerUuid(){return ownerUuid;}public long bornTick(){return bornTick;}public Vec3 launchSource(){return launchSource;}public Vec3 perpendicularMc(){return perpendicularMc;}
 public int selectedWork(){return entityData.get(WORK);}public float parentElapsedSeconds(){return entityData.get(PARENT_ELAPSED);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(CAST,0L);b.define(OWNER,-1);b.define(PARENT,-1);b.define(ORDINAL,-1);b.define(PARENT_ORDINAL,-1);b.define(WORK,-1);b.define(PARENT_ELAPSED,-1f);}
 @Override public void tick(){super.tick();if(level().isClientSide){if(interpolationSteps>0){double f=1./interpolationSteps;setPos(position().lerp(interpolationTarget,f));interpolationSteps--;}return;}
  ServerPlayer owner=ownerUuid==null?null:((ServerLevel)level()).getServer().getPlayerList().getPlayer(ownerUuid);
  if(owner==null||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected()||owner.level()!=level()){retire("owner_invalid");return;}
  if(!NativeHammerOfSolFragmentEvents.active(owner,castIdentity())){retire("owner_stop");return;}
  if(level().getGameTime()-bornTick>=Math.ceil(NativeHammerOfSolFragmentSource.LIFETIME_SECONDS*20)){retire("source_expiry");return;}
  if(contacted)return;
  Vec3 old=position(),v=getDeltaMovement(),nextV=v.add(0,-NativeSkillMetric.blocks(NativeHammerOfSolFragmentSource.MC_HOST_GRAVITY*NativeHammerOfSolFragmentSource.GRAVITY_SCALE)/400.,0);
  Vec3 step=v.add(nextV).scale(.5),end=old.add(step);var block=level().clip(new ClipContext(old,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));Vec3 hit=block.getType()==HitResult.Type.MISS?null:block.getLocation();Entity direct=null;double best=hit==null?Double.POSITIVE_INFINITY:old.distanceToSqr(hit);
  // Explicit MC .05block swept body clearance, independent of source damage volumes.
  for(var e:level().getEntities(this,getBoundingBox().expandTowards(step).inflate(.05),e->e!=owner&&e.isAlive()&&(e instanceof LivingEntity living&&MeleeCombat.enemy(owner,living)||e instanceof BarricadeEntity))){var box=e.getBoundingBox().inflate(.05);var p=e instanceof BarricadeEntity wall?wall.clip(old,end):box.contains(old)?Optional.of(old):box.clip(old,end);if(p.isPresent()&&old.distanceToSqr(p.get())<best){hit=p.get();direct=e;best=old.distanceToSqr(hit);}}
  if(hit!=null){setPos(hit);setDeltaMovement(Vec3.ZERO);contacted=true;NativeHammerOfSolFragmentDamage.impact(this,owner,direct,old,hit);NativeHammerOfSolFragmentEvents.contact(this);}
  else{setPos(end);setDeltaMovement(nextV);}
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps){interpolationTarget=new Vec3(x,y,z);interpolationSteps=Math.max(1,steps);setYRot(yaw);setXRot(pitch);}
 public void retire(String reason){if(!level().isClientSide&&!publishedRemoved){publishedRemoved=true;NativeHammerOfSolFragmentEvents.removed(this,reason);}discard();}
 @Override public void remove(RemovalReason reason){if(!level().isClientSide&&!publishedRemoved){publishedRemoved=true;NativeHammerOfSolFragmentEvents.removed(this,"removed_"+reason.name().toLowerCase(java.util.Locale.ROOT));}super.remove(reason);}
 @Override protected void readAdditionalSaveData(CompoundTag t){
        if(!t.hasUUID("Owner")||t.getLong("Cast")<=0||!t.contains("ParentElapsed")||!t.contains("Born")
                ||t.getLong("Born")<0||t.getLong("Born")>level().getGameTime()
                ||!validBranch(t.getInt("SelectedWork"),t.getFloat("ParentElapsed"))) {
            ownerUuid=null;
            return;
        }
        ownerUuid=t.getUUID("Owner");entityData.set(CAST,t.getLong("Cast"));entityData.set(OWNER,t.getInt("OwnerId"));entityData.set(PARENT,t.getInt("Parent"));entityData.set(ORDINAL,t.getInt("Ordinal"));entityData.set(PARENT_ORDINAL,t.getInt("ParentOrdinal"));entityData.set(WORK,t.getInt("SelectedWork"));entityData.set(PARENT_ELAPSED,t.getFloat("ParentElapsed"));bornTick=t.getLong("Born");contacted=t.getBoolean("Contacted");launchSource=new Vec3(t.getDouble("LaunchX"),t.getDouble("LaunchY"),t.getDouble("LaunchZ"));perpendicularMc=new Vec3(t.getDouble("PerpX"),t.getDouble("PerpY"),t.getDouble("PerpZ"));}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(ownerUuid!=null)t.putUUID("Owner",ownerUuid);t.putLong("Cast",castIdentity());t.putInt("OwnerId",ownerId());t.putInt("Parent",parentProjectile());t.putInt("Ordinal",fragmentOrdinal());t.putInt("ParentOrdinal",parentOrdinal());t.putInt("SelectedWork",selectedWork());t.putFloat("ParentElapsed",parentElapsedSeconds());t.putLong("Born",bornTick);t.putBoolean("Contacted",contacted);t.putDouble("LaunchX",launchSource.x);t.putDouble("LaunchY",launchSource.y);t.putDouble("LaunchZ",launchSource.z);t.putDouble("PerpX",perpendicularMc.x);t.putDouble("PerpY",perpendicularMc.y);t.putDouble("PerpZ",perpendicularMc.z);}
}
