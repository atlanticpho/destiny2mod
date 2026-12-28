package com.atlanticpho.destiny2mod.entity;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Synced transient precision volume. No health, loot, XP, persistence or
 * movement collision. The creation and penance clocks belong to this entity. */
public final class DivinityCageEntity extends Entity {
    private static final EntityDataAccessor<Integer> TARGET=SynchedEntityData.defineId(DivinityCageEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> UNTIL=SynchedEntityData.defineId(DivinityCageEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> BORN=SynchedEntityData.defineId(DivinityCageEntity.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> CASTER=SynchedEntityData.defineId(DivinityCageEntity.class,EntityDataSerializers.INT);
    public int casterId(){return entityData.get(CASTER);}
    public void penance(long now,int caster){entityData.set(CASTER,caster);penance(now);}
    public long born(){return entityData.get(BORN);}
    private static final EntityDataAccessor<Long> PULSE=SynchedEntityData.defineId(DivinityCageEntity.class,EntityDataSerializers.LONG);
    public DivinityCageEntity(EntityType<? extends DivinityCageEntity> type,Level level){super(type,level);setNoGravity(true);noPhysics=true;}
    public static DivinityCageEntity create(LivingEntity target){
        var cage=new DivinityCageEntity(ModRegistry.DIVINITY_CAGE.get(),target.level());cage.entityData.set(TARGET,target.getId());cage.entityData.set(BORN,target.level().getGameTime());cage.attach();return cage;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(TARGET,-1);b.define(BORN,0L);b.define(CASTER,-1);b.define(UNTIL,0L);b.define(PULSE,Long.MIN_VALUE);}
    public LivingEntity target(){var entity=level().getEntity(entityData.get(TARGET));return entity instanceof LivingEntity living?living:null;}
    public int targetId(){return entityData.get(TARGET);}
    public long until(){return entityData.get(UNTIL);}
    public long pulse(){return entityData.get(PULSE);}
    public float radius(){return SourceDivinityProfile.CAGE_RADIUS;}
    public void refresh(long until){entityData.set(UNTIL,until);attach();}
    public void penance(long now){entityData.set(PULSE,now);}
    public Vec3 center(){var target=target();return target==null?position().add(0,radius(),0):target.getBoundingBox().getCenter();}
    public Vec3 center(float partial){var target=target();return target==null?getPosition(partial).add(0,radius(),0):target.getPosition(partial).add(0,target.getBbHeight()*.5,0);}
    private void attach(){var target=target();if(target!=null)setPos(target.getBoundingBox().getCenter().add(0,-radius(),0));}
    @Override public boolean isPickable(){return isAlive()&&until()>level().getGameTime();}
    @Override public boolean isPushable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public boolean hurt(DamageSource source,float amount){return !level().isClientSide&&SourceDivinityCombat.hurtCage(this,source,amount);}
    @Override public void tick(){super.tick();var target=target();if(target==null||!target.isAlive()||target.isRemoved()||until()<=level().getGameTime()){if(!level().isClientSide)discard();return;}attach();}
    @Override protected void readAdditionalSaveData(CompoundTag tag){discard();}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
}
