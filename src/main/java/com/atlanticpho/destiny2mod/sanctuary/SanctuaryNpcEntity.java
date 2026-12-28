package com.atlanticpho.destiny2mod.sanctuary;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Entity rather than Mob: AI and gameplay cannot be inherited accidentally. */
public final class SanctuaryNpcEntity extends Entity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final String characterId;
    // Local presentation belongs to the viewing client's interaction session.
    // Other players continue to see the world idle; no server animation flag leaks.
    private boolean vendorPresentation;
    private static final byte INTERACTION_POSE = 75;
    private boolean interactionRequested;

    @Override public void handleEntityEvent(byte event) {
        if (event == INTERACTION_POSE) interactionRequested = true;
        else super.handleEntityEvent(event);
    }
    public boolean takeInteractionRequest() {
        boolean requested = interactionRequested;
        interactionRequested = false;
        return requested;
    }

    public SanctuaryNpcEntity(EntityType<? extends SanctuaryNpcEntity> type, Level level, String id) {
        super(type, level);
        characterId = id;
        noPhysics = true;
        setNoGravity(true);
    }
    public String characterId() { return characterId; }
    public void setVendorPresentation(boolean active) {
        if (level().isClientSide) vendorPresentation = active;
    }
    public boolean vendorPresentation() { return vendorPresentation; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) { setNoGravity(true); }
    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        // The quest catalog is server data; a remote client must not consult its own copy.
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            if (SanctuaryVendorService.supports(characterId)) SanctuaryVendorService.open(serverPlayer, this);
            else if (player.isAlive() && player.distanceToSqr(this) <= 64) {
                // Only the interacting viewer sees the presentation. No store, inventory or quest is created.
                serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundEntityEventPacket(this, INTERACTION_POSE));
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override public boolean isPickable() { return true; }
    @Override public boolean hurt(DamageSource source, float amount) { return false; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // The client samples the current action bank in SanctuaryNpcRenderer.
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
