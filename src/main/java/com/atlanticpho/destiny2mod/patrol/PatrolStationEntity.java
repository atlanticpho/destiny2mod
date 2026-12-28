package com.atlanticpho.destiny2mod.patrol;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;

/** Fixed station; the reward chest has no item-handler capability or public inventory. */
public final class PatrolStationEntity extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(PatrolStationEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<java.util.Optional<UUID>> OWNER=SynchedEntityData.defineId(PatrolStationEntity.class,EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<java.util.Optional<UUID>> SITE=SynchedEntityData.defineId(PatrolStationEntity.class,EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> INDEX=SynchedEntityData.defineId(PatrolStationEntity.class,EntityDataSerializers.INT);
    public UUID site,owner;
    public int index;
    private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
    public PatrolStationEntity(EntityType<? extends PatrolStationEntity> type,Level level){super(type,level);noPhysics=true;setNoGravity(true);}
    public int kind(){return entityData.get(KIND);}
    public UUID ownerId(){return entityData.get(OWNER).orElse(null);}
    public UUID siteId(){return entityData.get(SITE).orElse(null);}
    public int scanIndex(){return entityData.get(INDEX);}
    public void configure(UUID site,int kind,int index,UUID owner){this.site=site;this.index=index;this.owner=owner;entityData.set(KIND,kind);entityData.set(OWNER,java.util.Optional.ofNullable(owner));entityData.set(SITE,java.util.Optional.ofNullable(site));entityData.set(INDEX,index);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(KIND,0);b.define(OWNER,java.util.Optional.empty());b.define(SITE,java.util.Optional.empty());b.define(INDEX,0);}
    @Override protected void addAdditionalSaveData(CompoundTag n){if(site!=null)n.putUUID("Site",site);if(owner!=null)n.putUUID("Owner",owner);n.putInt("Kind",kind());n.putInt("Index",index);}
    @Override protected void readAdditionalSaveData(CompoundTag n){configure(n.hasUUID("Site")?n.getUUID("Site"):null,n.getInt("Kind"),n.getInt("Index"),n.hasUUID("Owner")?n.getUUID("Owner"):null);}
    // Contextual E owns patrol interactions; right-click retains its normal MC meaning.
    @Override public InteractionResult interact(Player p,InteractionHand hand){return InteractionResult.PASS;}
    @Override public boolean isPickable(){return !level().isClientSide()||kind()==0||com.atlanticpho.destiny2mod.client.patrol.PatrolClient.owns(ownerId());}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource s){return true;}
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){}
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
