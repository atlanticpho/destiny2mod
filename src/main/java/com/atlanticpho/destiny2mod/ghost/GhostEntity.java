package com.atlanticpho.destiny2mod.ghost;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;

/** Transient projection, not an inventory item or a second quest ledger. Vanilla tracking
 * sends owner, phase and scan progress together to observers, including late joiners. */
public final class GhostEntity extends Entity {
    private static final EntityDataAccessor<String> COLLECTION = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.STRING);
    public String collectionId(){return com.atlanticpho.destiny2mod.collection.CollectionCatalogue.base(collectionAppearance());}
    public String collectionAppearance(){return entityData.get(COLLECTION);}
    public void collectionId(String id){entityData.set(COLLECTION,id);}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){
        super.onSyncedDataUpdated(key);
        if(level().isClientSide&&key.equals(COLLECTION))com.atlanticpho.destiny2mod.collection.CollectionPresentation.prepareClient.accept(this,collectionId());
    }
    public static final int IDLE = 0, SCANNING = 1, PAUSED = 2, RECALLING = 3;
    public static final int TRANSITION_TICKS = 8;
    public static final int RECALL_TICKS = 20;
    private static final EntityDataAccessor<Long> PHASE_SINCE = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> RESCUE = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PREVIOUS = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PROGRESS = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<BlockPos>> TARGET = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Long> TRANSITION = SynchedEntityData.defineId(GhostEntity.class, EntityDataSerializers.LONG);
    public GhostEntity(EntityType<? extends GhostEntity> type, Level level) {
        super(type, level); noPhysics = true; setNoGravity(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(COLLECTION, "");
        b.define(RESCUE, false);
        b.define(OWNER, Optional.empty()); b.define(PHASE, IDLE); b.define(PROGRESS, 0);
        b.define(TARGET, Optional.empty()); b.define(TRANSITION, 0L);
        b.define(PHASE_SINCE, 0L); b.define(PREVIOUS, IDLE);
    }
    public UUID ownerId() { return entityData.get(OWNER).orElse(null); }
    public int phase() { return entityData.get(PHASE); }
    public int scanTicks() { return entityData.get(PROGRESS); }
    public Optional<BlockPos> target() { return entityData.get(TARGET); }
    public long transitionStarted() { return entityData.get(TRANSITION); }
    public long phaseStarted() { return entityData.get(PHASE_SINCE); }
    public int previousPhase() { return entityData.get(PREVIOUS); }
    public void configure(UUID owner) {
        var player=level().getPlayerByUUID(owner);
        if(player!=null)collectionId(com.atlanticpho.destiny2mod.collection.CollectionCatalogue.appearance(player,"ghost"));
        entityData.set(OWNER, Optional.of(owner)); entityData.set(TRANSITION, level().getGameTime());
        entityData.set(PHASE_SINCE, level().getGameTime());
    }
    public void updateScan(int phase, BlockPos target, int ticks) {
        if (phase() == RECALLING) return;
        if (phase() != phase) {
            entityData.set(PREVIOUS, phase()); entityData.set(PHASE_SINCE, level().getGameTime());
        }
        entityData.set(PHASE, phase); entityData.set(TARGET, Optional.ofNullable(target));
        entityData.set(PROGRESS, Math.clamp(ticks, 0, com.atlanticpho.destiny2mod.patrol.PatrolService.SCAN_DURATION_TICKS));
    }
    public void recall() {
        if (phase() == RECALLING) return;
        entityData.set(PREVIOUS, phase());
        entityData.set(PHASE, RECALLING); entityData.set(TRANSITION, level().getGameTime());
        entityData.set(TARGET, Optional.empty());
    }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide() && phase() == RECALLING && level().getGameTime() - transitionStarted() >= RECALL_TICKS) discard();
    }
    public void configureRescue(UUID owner) {
        configure(owner);
        entityData.set(RESCUE, true);
    }
    public boolean rescue() { return entityData.get(RESCUE); }
    @Override public boolean isPickable() { return rescue(); }
    @Override public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!rescue()) return super.interact(player, hand);
        if (level().isClientSide()) return net.minecraft.world.InteractionResult.SUCCESS;
        if (player instanceof net.minecraft.server.level.ServerPlayer rescuer
                && com.atlanticpho.destiny2mod.ability.SolarRescue.assist(rescuer, this))
            return net.minecraft.world.InteractionResult.CONSUME;
        return net.minecraft.world.InteractionResult.FAIL;
    }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override public boolean isInvulnerableTo(DamageSource source) { return true; }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) { discard(); }
}
