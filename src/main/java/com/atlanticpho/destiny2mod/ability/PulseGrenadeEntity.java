package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;

/** Tracked visual carrier; ArcAbilities alone owns its trajectory and damage. */
public final class PulseGrenadeEntity extends Entity {
    private static final EntityDataAccessor<Long> DETONATED=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> INVENTORY=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> CHILD=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> GUIDANCE_TARGET=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> FIRST_GUIDANCE=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> FIRST_SUPPORT=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.LONG);
    public long firstSupportTick(){return entityData.get(FIRST_SUPPORT);}
    void supportedContact(){if(firstSupportTick()<0)entityData.set(FIRST_SUPPORT,level().getGameTime());}
    public long firstGuidanceTick(){return entityData.get(FIRST_GUIDANCE);}
    public int guidanceTargetId(){return entityData.get(GUIDANCE_TARGET);}
    void guidanceTarget(Entity target){if(target!=null&&firstGuidanceTick()<0)entityData.set(FIRST_GUIDANCE,level().getGameTime());entityData.set(GUIDANCE_TARGET,target==null?-1:target.getId());}
    public boolean isDerivedProjectile(){return entityData.get(CHILD);}
    void setDerivedProjectile(){entityData.set(CHILD,true);}
    public long inventoryHash(){return entityData.get(INVENTORY);}
    private static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> CAST=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> BIRTH=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.LONG);
    public int ownerId(){return entityData.get(OWNER);}
    public long paidCast(){return entityData.get(CAST);}
    public long birthTick(){return entityData.get(BIRTH);}
    void setGrenade(ArcLoadout.Grenade kind,Entity owner,long paid){
        setFlight(NativeGrenadeAnimations.inventory(kind),owner,paid);
        setStyle(kind.style());
    }
    void setFlight(long inventory,Entity owner,long paid){
        entityData.set(INVENTORY,inventory);
        entityData.set(OWNER,owner.getId());
        entityData.set(CAST,paid);
        entityData.set(BIRTH,level().getGameTime());
    }
    private static final EntityDataAccessor<Boolean> IMPACT=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> STYLE=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> EFFECT_SCALE=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<org.joml.Vector3f> NORMAL=SynchedEntityData.defineId(PulseGrenadeEntity.class,EntityDataSerializers.VECTOR3);
    private double targetX,targetY,targetZ;
    private int lerpSteps;
    public PulseGrenadeEntity(EntityType<? extends PulseGrenadeEntity> type,Level level){super(type,level);setNoGravity(true);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(DETONATED,-1L);b.define(FIRST_SUPPORT,-1L);b.define(INVENTORY,0L);b.define(CHILD,false);b.define(GUIDANCE_TARGET,-1);b.define(FIRST_GUIDANCE,-1L);b.define(OWNER,-1);b.define(CAST,0L);b.define(BIRTH,-1L);b.define(IMPACT,false);b.define(STYLE,0);b.define(EFFECT_SCALE,1f);b.define(NORMAL,new org.joml.Vector3f(0,1,0));}
    public void setEffectScale(float scale){entityData.set(EFFECT_SCALE,Math.clamp(scale,.1f,1f));}
    public float effectScale(){return entityData.get(EFFECT_SCALE);}
    public void setStyle(int style){entityData.set(STYLE,style);}
    public int style(){return entityData.get(STYLE);}
    public void setEmissionDirection(net.minecraft.world.phys.Vec3 normal){entityData.set(NORMAL,new org.joml.Vector3f((float)normal.x,(float)normal.y,(float)normal.z));}
    public net.minecraft.world.phys.Vec3 emissionDirection(){var v=entityData.get(NORMAL);return new net.minecraft.world.phys.Vec3(v.x,v.y,v.z);}
    public void setImpact(){entityData.set(IMPACT,true);}
    public boolean impact(){return entityData.get(IMPACT);}
    public void detonate(){if(entityData.get(DETONATED)<0)entityData.set(DETONATED,level().getGameTime());}
    public boolean detonated(){return entityData.get(DETONATED)>=0;}
    public float pulseAge(float partial){return detonated()?level().getGameTime()-entityData.get(DETONATED)+partial:-1;}
    @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(detonated()?(style()==7?7:style()==4?6:style()==3?7:impact()?5:style()>0?4:ArcAbilityRules.PULSE_RADIUS):0.5);}
    @Override public boolean isPickable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps){
        targetX=x;targetY=y;targetZ=z;
        if(detonated()){setPos(x,y,z);lerpSteps=0;}else lerpSteps=Math.max(1,Math.min(steps,2));
    }
    @Override public void tick(){
        super.tick();
        if(!level().isClientSide&&impact()&&pulseAge(0)>=16){discard();return;}
        if(level().isClientSide&&lerpSteps>0){setPos(getX()+(targetX-getX())/lerpSteps,getY()+(targetY-getY())/lerpSteps,getZ()+(targetZ-getZ())/lerpSteps);lerpSteps--;}
        // Orphan protection if the owner disconnects during a tick/chunk transition.
        if(!level().isClientSide&&tickCount>230)discard();
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
}
