package com.atlanticpho.destiny2mod.entity;

import com.atlanticpho.destiny2mod.component.AmmoType;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** A supply brick, never an inventory item or a hopper input. One eligible pickup benefits
 * every matching carried weapon and consumes the brick once on the server. */
public final class AmmoPickupEntity extends Entity {
    private static final EntityDataAccessor<Boolean> HEAVY=SynchedEntityData.defineId(AmmoPickupEntity.class,EntityDataSerializers.BOOLEAN);
    private int age,delay=10;
    private float strength=1;
    private java.util.UUID recipient;
    public static boolean personal(ServerPlayer ally,Vec3 position,AmmoType type,float strength){
        if(type==AmmoType.PRIMARY)return false;
        var brick=new AmmoPickupEntity(EnemyEntities.AMMO_PICKUP.get(),ally.level());
        brick.configure(type,strength);
        if(strength==1.5f)brick.strength=strength;
        brick.recipient=ally.getUUID();
        brick.setPos(position.add(0,.2,0));
        return ally.level().addFreshEntity(brick);
    }
    @Override public boolean broadcastToPlayer(ServerPlayer p){
        return (recipient==null||recipient.equals(p.getUUID()))&&super.broadcastToPlayer(p);
    }
    public AmmoPickupEntity(EntityType<? extends AmmoPickupEntity> type,Level level){super(type,level);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){builder.define(HEAVY,false);}
    public AmmoType ammoType(){return entityData.get(HEAVY)?AmmoType.HEAVY:AmmoType.SPECIAL;}
    public void configure(AmmoType type,float strength){
        entityData.set(HEAVY,type==AmmoType.HEAVY);
        this.strength=Float.isFinite(strength)?Math.clamp(strength,.01f,1f):1f;
    }
    public static boolean spawn(Level level,Vec3 position,AmmoType type,float strength){
        if(level.isClientSide()||type==AmmoType.PRIMARY)return false;
        var entity=new AmmoPickupEntity(EnemyEntities.AMMO_PICKUP.get(),level);entity.configure(type,strength);
        entity.setPos(position);entity.setDeltaMovement((level.random.nextDouble()-.5)*.1,.12,(level.random.nextDouble()-.5)*.1);
        return level.addFreshEntity(entity);
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide())return;
        age++;if(delay>0)delay--;
        if(age>=6000||getY()<level().getMinBuildHeight()-64){discard();return;}
        if(!isNoGravity())setDeltaMovement(getDeltaMovement().add(0,-.04,0));
        move(MoverType.SELF,getDeltaMovement());
        setDeltaMovement(getDeltaMovement().multiply(onGround()?.6:.98,onGround()?0:.98,onGround()?.6:.98));
        if(delay==0)for(var player:level().getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(.5,.25,.5))){
            if(collect(player))break;
        }
    }
    public boolean tryPickup(ServerPlayer player){
        if(isRemoved()||delay>0||level()!=player.level()||!getBoundingBox().inflate(.5,.25,.5).intersects(player.getBoundingBox()))return false;
        return collect(player);
    }
    /** Ability range keeps delay, visibility, reserve/perk processing and single consumption. */
    public boolean tryAbilityPickup(ServerPlayer player,double radius){
        if(!Double.isFinite(radius)||radius<=0||radius>3||isRemoved()||delay>0||level()!=player.level()
            ||position().distanceToSqr(player.position())>radius*radius)return false;
        return collect(player);
    }
    public boolean tryShotPickup(ServerPlayer player){return !isRemoved()&&delay<=0&&level()==player.level()&&collect(player);}
    private boolean collect(ServerPlayer player){
        if(recipient!=null&&!recipient.equals(player.getUUID()))return false;
        // Do not pull supplies through the other side of a wall.
        if(level().clip(new ClipContext(player.getEyePosition(),position().add(0,.15,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player)).getType()!=HitResult.Type.MISS)return false;
        if(!AmmoEconomy.pickup(player,ammoType(),strength))return false;
        com.atlanticpho.destiny2mod.ability.ArcPassives.pickedAmmo(player);
        discard();level().playSound(null,player.blockPosition(),SoundEvents.ITEM_PICKUP,SoundSource.PLAYERS,.3f,1.1f);
        return true;
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag){if(recipient!=null)tag.putUUID("Recipient",recipient);tag.putBoolean("Heavy",ammoType()==AmmoType.HEAVY);tag.putInt("Age",age);tag.putInt("PickupDelay",delay);tag.putFloat("Strength",strength);}
    @Override protected void readAdditionalSaveData(CompoundTag tag){recipient=tag.hasUUID("Recipient")?tag.getUUID("Recipient"):null;configure(tag.getBoolean("Heavy")?AmmoType.HEAVY:AmmoType.SPECIAL,tag.contains("Strength")?tag.getFloat("Strength"):1);if(recipient!=null&&tag.getFloat("Strength")==1.5f)strength=1.5f;age=Math.clamp(tag.getInt("Age"),0,6000);delay=Math.clamp(tag.getInt("PickupDelay"),0,32767);}
    @Override public boolean isPickable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
}
