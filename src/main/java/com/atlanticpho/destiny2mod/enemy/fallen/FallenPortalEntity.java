package com.atlanticpho.destiny2mod.enemy.fallen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

/** A temporary 3x3 Nether-portal block display, with an exactly-once server spawn queue. */
public final class FallenPortalEntity extends Entity {
    private String variant="dreg_80a6db7c";
    private int requested,spawned,age,failedAttempts;
    public FallenPortalEntity(EntityType<? extends FallenPortalEntity> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
    public void configure(FallenVariant v,int count){variant=v.id();requested=Math.clamp(count,1,12);}
    public int spawnedCount(){return spawned;}
    public int remainingCount(){return requested-spawned;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel server))return;age++;
        if(com.atlanticpho.destiny2mod.patrol.PatrolService.managed(this)&&!com.atlanticpho.destiny2mod.patrol.PatrolService.active(server,getPersistentData().getUUID(com.atlanticpho.destiny2mod.patrol.PatrolService.TASK_TAG))){discard();return;}
        if(age>=30&&age%12==0&&spawned<requested){
            var v=FallenVariant.ALL.get(variant);var unit=FallenRegistry.type(v.species()).get().create(server);
            if(unit!=null){
                Vec3 p=FallenDeployment.findLanding(server,unit,position().add(new Vec3(0,0,2).yRot((float)-Math.toRadians(getYRot()))),spawned);
                if(p!=null){unit.moveTo(p.x,p.y,p.z,getYRot(),0);unit.setVariant(v);unit.setPersistenceRequired();
                    if(com.atlanticpho.destiny2mod.patrol.PatrolService.managed(this)){unit.getPersistentData().putUUID(com.atlanticpho.destiny2mod.patrol.PatrolService.TASK_TAG,getPersistentData().getUUID(com.atlanticpho.destiny2mod.patrol.PatrolService.TASK_TAG));unit.getPersistentData().putUUID("D2PatrolOwner",getPersistentData().getUUID("D2PatrolOwner"));}
                    FallenSquads.assign(unit,getUUID(),com.atlanticpho.destiny2mod.patrol.PatrolService.managed(this)?FallenSquads.Order.EVENT:FallenSquads.Order.REINFORCEMENT,position(),spawned,0);
                    if(server.addFreshEntity(unit)){spawned++;com.atlanticpho.destiny2mod.patrol.PatrolService.spawned(server,unit);}else failedAttempts++;}
                else failedAttempts++;
            }else failedAttempts++;
        }
        if((spawned>=requested&&age>55+requested*12)||age>600||failedAttempts>30)discard();
    }
    @Override protected void addAdditionalSaveData(CompoundTag t){t.putString("Variant",variant);t.putInt("Requested",requested);t.putInt("Spawned",spawned);t.putInt("Age",age);t.putInt("FailedAttempts",failedAttempts);}
    @Override protected void readAdditionalSaveData(CompoundTag t){variant=FallenVariant.ALL.containsKey(t.getString("Variant"))?t.getString("Variant"):"dreg_80a6db7c";requested=Math.clamp(t.getInt("Requested"),0,12);spawned=Math.clamp(t.getInt("Spawned"),0,requested);age=Math.clamp(t.getInt("Age"),0,600);failedAttempts=Math.clamp(t.getInt("FailedAttempts"),0,31);}
    @Override public boolean isPickable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(1);}
}
