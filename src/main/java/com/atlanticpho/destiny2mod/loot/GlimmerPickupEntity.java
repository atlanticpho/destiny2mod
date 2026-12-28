package com.atlanticpho.destiny2mod.loot;

import com.atlanticpho.destiny2mod.workshop.Workshop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.HitResult;
import java.util.UUID;

/** Virtual currency: never occupies an inventory slot and cannot be fed into a hopper. */
public final class GlimmerPickupEntity extends Entity {
    private int amount,age,delay=20;
    private UUID owner;
    public GlimmerPickupEntity(EntityType<? extends GlimmerPickupEntity> type,Level level){super(type,level);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){}
    public void configure(int value,UUID recipient){amount=Math.max(0,value);owner=recipient;}
    public int amount(){return amount;}
    public UUID owner(){return owner;}
    @Override public void tick(){
        super.tick();if(level().isClientSide())return;
        if(++age>=6000 || amount<=0 || getY()<level().getMinBuildHeight()-64){discard();return;}
        if(delay>0)delay--;
        if(!isNoGravity())setDeltaMovement(getDeltaMovement().add(0,-.04,0));
        move(MoverType.SELF,getDeltaMovement());
        setDeltaMovement(getDeltaMovement().multiply(onGround()?.6:.98,onGround()?0:.98,onGround()?.6:.98));
        if(delay==0)for(var player:level().getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(.35,.15,.35)))if(collect(player))break;
    }
    public boolean tryPickup(ServerPlayer player){
        return !isRemoved()&&delay<=0&&level()==player.level()
            &&getBoundingBox().inflate(.35,.15,.35).intersects(player.getBoundingBox())&&collect(player);
    }
    private boolean collect(ServerPlayer player){
        if(!player.isAlive()||player.isSpectator()||owner!=null&&!owner.equals(player.getUUID()))return false;
        if(level().clip(new ClipContext(player.getEyePosition(),position().add(0,.1,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player)).getType()!=HitResult.Type.MISS)return false;
        int accepted=Math.min(amount,Integer.MAX_VALUE-Workshop.balance(player));if(accepted<=0)return false;
        Workshop.credit(player,com.atlanticpho.destiny2mod.ghost.GhostMods.glimmer(player,accepted));amount-=accepted;
        if(amount==0)discard();
        level().playSound(null,player.blockPosition(),SoundEvents.ITEM_PICKUP,SoundSource.PLAYERS,.3f,1.3f);return true;
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag){tag.putInt("Amount",amount);tag.putInt("Age",age);tag.putInt("PickupDelay",delay);if(owner!=null)tag.putUUID("Owner",owner);}
    @Override protected void readAdditionalSaveData(CompoundTag tag){configure(tag.getInt("Amount"),tag.hasUUID("Owner")?tag.getUUID("Owner"):null);age=Math.clamp(tag.getInt("Age"),0,6000);delay=Math.clamp(tag.getInt("PickupDelay"),0,32767);}
    @Override public boolean isPickable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
}
