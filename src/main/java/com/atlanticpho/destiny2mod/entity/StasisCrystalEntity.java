package com.atlanticpho.destiny2mod.entity;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Temporary solid construct. No terrain replacement, persistence, drops or experience. */
public final class StasisCrystalEntity extends Entity {
    private static final EntityDataAccessor<Float> MAX_HP=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.FLOAT);
    public float damaged(){return 1-health()/Math.max(1,entityData.get(MAX_HP));}
    private static final EntityDataAccessor<Float> HP=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> SKILL=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.BOOLEAN);
    public boolean skillBlock(){return entityData.get(SKILL);}
    private static final EntityDataAccessor<Boolean> QUAKE=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WALL=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.BOOLEAN);
    // Signed travel duration: radial branches use the winter selector.
    private static final EntityDataAccessor<Integer> TRAVEL=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<org.joml.Vector3f> OFFSET=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.VECTOR3);
    public void connect(Vec3 origin,int ticks){
        entityData.set(OFFSET,origin.subtract(position()).toVector3f());
        entityData.set(TRAVEL,ticks);
    }
    public int travel(){return entityData.get(TRAVEL);}
    private static final EntityDataAccessor<Boolean> BLOOM=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.BOOLEAN);
    public boolean bloom(){return entityData.get(BLOOM);}
    public void connectBloom(Vec3 from,int ticks){entityData.set(BLOOM,true);connect(from,ticks);}
    public boolean site(){return wall()&&!bloom()&&entityData.get(OFFSET).lengthSquared()>0;}
    public Vec3 linkOrigin(){var delta=entityData.get(OFFSET);return position().add(delta.x,delta.y,delta.z);}
    public boolean quake(){return entityData.get(QUAKE);}
    public boolean wall(){return entityData.get(WALL);}
    public static StasisCrystalEntity quake(ServerLevel level,Vec3 point,SourceChargeGrenade profile){
        var block=create(level,point,profile);
        block.entityData.set(QUAKE,true);
        return block;
    }
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE=SynchedEntityData.defineId(StasisCrystalEntity.class,EntityDataSerializers.INT);
    private static final byte BREAK_EVENT=62;
    private boolean fractured;
    private SourceChargeGrenade profile;
    public void plant(net.minecraft.server.level.ServerPlayer player,int delay,float facing,boolean wall){
        // Parameter provenance is shared by guns and abilities. The actual
        // planter owns skill collision, travel and passive registration.
        entityData.set(SKILL,true);
        entityData.set(WALL,wall);
        entityData.set(OWNER,player.getId());
        entityData.set(START,level().getGameTime()+delay);
        entityData.set(LIFE,profile.crystalLifetimeTicks);
        getPersistentData().putBoolean("d2_skill_crystal",true);
        getPersistentData().putUUID("d2_skill_crystal_owner",player.getUUID());
        setYRot(facing);
        setYHeadRot(facing);
        setBoundingBox(makeBoundingBox());
    }
    /** Weapon crystals share the Stasis surface and phase clock. Their damage,
     * hit box, passives and ownership stay with the weapon profile. */
    public void plantWeapon(Entity shooter,float facing){
        entityData.set(OWNER,shooter==null?-1:shooter.getId());
        entityData.set(START,level().getGameTime());
        entityData.set(LIFE,profile.crystalLifetimeTicks);
        setYRot(facing);
    }
    public int planter(){return entityData.get(OWNER);}
    public int lifetime(){return entityData.get(LIFE);}
    public long age(){return level().getGameTime()-entityData.get(START);}
    public boolean formed(){return !skillBlock()||age()>=0;}
    private int growTicks(){return wall()?8:quake()?6:4;}
    public float growth(float partial){
        if(lifetime()<=0)return 1;
        float u=Math.clamp((age()+partial)/growTicks(),0,1);
        return u*u*(3-2*u);
    }
    // Source vertical bounds, MC axis-aligned solid core. The jagged skirt may
    // overlap adjacent meshes. During emergence the solid follows the visible tip.
    public float top(){return wall()?4.535715f:quake()?3.0797f:1.7391112f;}
    public float core(){return wall()||quake()?1.50f:1.28f;}
    @Override protected net.minecraft.world.phys.AABB makeBoundingBox(){
        if(entityData==null||!skillBlock())return super.makeBoundingBox();
        return box(top()*growth(0));
    }
    private net.minecraft.world.phys.AABB box(double h){
        double r=core()*.5;
        return new net.minecraft.world.phys.AABB(getX()-r,getY(),getZ()-r,getX()+r,getY()+h,getZ()+r);
    }
    public net.minecraft.world.phys.AABB footprint(){return box(top());}
    public boolean fractured(){return fractured;}
    @Override public void handleEntityEvent(byte event){
        if(event==BREAK_EVENT)fractured=true;
        else super.handleEntityEvent(event);
    }
    public void fracture(){
        if(isRemoved())return;
        if(!level().isClientSide)level().broadcastEntityEvent(this,BREAK_EVENT);
        discard();
    }
    public StasisCrystalEntity(EntityType<? extends StasisCrystalEntity> type,Level level) {
        super(type,level);setNoGravity(true);blocksBuilding=true;
    }
    public static StasisCrystalEntity create(ServerLevel level,Vec3 position,SourceChargeGrenade profile) {
        var crystal=new StasisCrystalEntity(ModRegistry.STASIS_CRYSTAL.get(),level);
        crystal.profile=profile;crystal.entityData.set(MAX_HP,profile.crystalHealth);crystal.entityData.set(HP,profile.crystalHealth);crystal.setPos(position);
        return crystal;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(MAX_HP,0f);b.define(HP,0f);b.define(SKILL,false);b.define(QUAKE,false);b.define(WALL,false);b.define(BLOOM,false);b.define(OWNER,-1);b.define(START,0L);b.define(LIFE,0);b.define(TRAVEL,0);b.define(OFFSET,new org.joml.Vector3f());}
    public float health(){return entityData.get(HP);}
    @Override public boolean isPickable(){return isAlive()&&formed();}
    @Override public boolean canBeCollidedWith(){return isAlive()&&formed();}
    @Override public boolean canCollideWith(Entity other){return isAlive()&&formed()&&other!=this;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean hurt(DamageSource source,float amount) {
        if(level().isClientSide||!isAlive()||!formed()||profile==null||!Float.isFinite(amount)||amount<=0)return false;
        amount=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.constructHit(source,this,amount);
        entityData.set(HP,Math.max(0,health()-amount*com.atlanticpho.destiny2mod.ability.StasisPassives.primary(source)));
        if(health()<=0) {
            fracture(); // Invalidate before area damage and perk callbacks to prevent recursion/replay.
            StasisCrystalCombat.shatter((ServerLevel)level(),position(),profile,source);
        }
        return true;
    }
    @Override public void tick() {
        super.tick();
        if(skillBlock()){long elapsed=age();if(tickCount==1||elapsed>=0&&elapsed<=growTicks())setBoundingBox(makeBoundingBox());}
        if(!level().isClientSide&&(profile==null||(skillBlock()&&lifetime()>0?age():tickCount)>=profile.crystalLifetimeTicks))discard();
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
}
