package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 与 TACZ com.tacz.guns.network.message.ServerMessageGunReload 一致（NeoForge Payload 适配）。 */
public record ServerMessageGunReload(int entityId, ItemStack gunItemStack, int durationMs, boolean cancelled,
                                     double nativeLoopSeconds, long sessionTick, long revision,String intent,String supersedes) implements CustomPacketPayload {
    public ServerMessageGunReload(int entityId,ItemStack stack,int durationMs,boolean cancelled,double nativeLoopSeconds,long sessionTick,long revision,String intent) {
        this(entityId,stack,durationMs,cancelled,nativeLoopSeconds,sessionTick,revision,intent,"");
    }
    public ServerMessageGunReload(int entityId,ItemStack stack,int durationMs,boolean cancelled) {
        this(entityId,stack,durationMs,cancelled,0,0,0,"");
    }
    public ServerMessageGunReload(int entityId,ItemStack stack,int durationMs,boolean cancelled,double nativeLoopSeconds) {
        this(entityId,stack,durationMs,cancelled,nativeLoopSeconds,0,0,"");
    }
    public ServerMessageGunReload(int entityId,ItemStack stack,int durationMs,boolean cancelled,double nativeLoopSeconds,long sessionTick) {
        this(entityId,stack,durationMs,cancelled,nativeLoopSeconds,sessionTick,0,"");
    }
    public ServerMessageGunReload(int entityId,ItemStack stack,int durationMs,boolean cancelled,double nativeLoopSeconds,long sessionTick,long revision) {
        this(entityId,stack,durationMs,cancelled,nativeLoopSeconds,sessionTick,revision,"");
    }
    public static ServerMessageGunReload notification(LivingEntity owner,ItemStack stack,int durationMs,
            boolean cancelled,double nativeLoopSeconds,long sessionTick) {
        return notification(owner,stack,durationMs,cancelled,nativeLoopSeconds,sessionTick,
            com.atlanticpho.destiny2mod.combat.ReloadIntent.active(owner));
    }
    public static ServerMessageGunReload notification(LivingEntity owner,ItemStack stack,int durationMs,
            boolean cancelled,double nativeLoopSeconds,long sessionTick,String intent) {
        return new ServerMessageGunReload(owner.getId(),stack.copy(),durationMs,cancelled,nativeLoopSeconds,sessionTick,
            com.atlanticpho.destiny2mod.combat.ReloadNotificationOrder.next(owner),intent);
    }
    public static ServerMessageGunReload replacement(LivingEntity owner,ItemStack stack,int durationMs,
            double nativeLoopSeconds,long sessionTick,String rejectedPrediction) {
        return new ServerMessageGunReload(owner.getId(),stack.copy(),durationMs,false,nativeLoopSeconds,sessionTick,
            com.atlanticpho.destiny2mod.combat.ReloadNotificationOrder.next(owner),
            com.atlanticpho.destiny2mod.combat.ReloadIntent.active(owner),rejectedPrediction);
    }
    public static final Type<ServerMessageGunReload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_gun_reload"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunReload> STREAM_CODEC = new StreamCodec<>() {
        @Override public ServerMessageGunReload decode(RegistryFriendlyByteBuf b) {
            return new ServerMessageGunReload(b.readVarInt(),ItemStack.OPTIONAL_STREAM_CODEC.decode(b),
                b.readVarInt(),b.readBoolean(),b.readDouble(),b.readVarLong(),b.readVarLong(),b.readUtf(64),b.readUtf(64));
        }
        @Override public void encode(RegistryFriendlyByteBuf b,ServerMessageGunReload value) {
            b.writeVarInt(value.entityId);ItemStack.OPTIONAL_STREAM_CODEC.encode(b,value.gunItemStack);
            b.writeVarInt(value.durationMs);b.writeBoolean(value.cancelled);b.writeDouble(value.nativeLoopSeconds);
            b.writeVarLong(value.sessionTick);b.writeVarLong(value.revision);
            b.writeUtf(value.intent,64);
            b.writeUtf(value.supersedes,64);
        }
    };
    private static ClientLevel orderWorld;
    private static final com.atlanticpho.destiny2mod.combat.ReloadNotificationOrder.Owners noticeOrder=
        new com.atlanticpho.destiny2mod.combat.ReloadNotificationOrder.Owners();
    private static boolean ordered(ClientLevel level,LivingEntity owner,long revision) {
        if(orderWorld!=level){noticeOrder.clear();orderWorld=level;}
        return noticeOrder.accept(owner,revision);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** A delayed reply for another instance must not retime the held gun,
     * even when both instances share the same source model/state machine. */
    public static boolean matchesHeldInstance(ItemStack held, ItemStack announced) {
        return !held.isEmpty() && ItemStack.isSameItem(held, announced)
            && com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held)
                .equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(announced));
    }

    public static void handle(ServerMessageGunReload message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(message.entityId);
            if (entity instanceof LivingEntity living) {
                if (!ordered(level,living,message.revision)) return;
                if (living != Minecraft.getInstance().player) {
                    if (!matchesHeldInstance(living.getMainHandItem(), message.gunItemStack)) return;
                    com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.reload(living,message.gunItemStack,
                        message.durationMs,message.cancelled,message.nativeLoopSeconds,message.sessionTick);
                    if (message.cancelled) {
                        com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.stopReload(living);
                    } else if (!com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.reload(living, message.durationMs, message.gunItemStack,message.nativeLoopSeconds,message.sessionTick)) {
                        TimelessAPI.getGunDisplay(message.gunItemStack).ifPresent(display -> SoundPlayManager.playReloadSound(living, display, false));
                    }
                    return; // A remote action must never animate the local first-person gun.
                }
                var held = living.getMainHandItem();
                if (!matchesHeldInstance(held, message.gunItemStack)) return;
                var local = (net.minecraft.client.player.LocalPlayer)living;
                var holder = com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator
                    .fromLocalPlayer(local).getDataHolder();
                boolean replacement=!message.supersedes.isEmpty();
                if(replacement?!holder.reloadIntent.replace(message.supersedes,message.intent)
                        :!holder.reloadIntent.accept(message.intent,message.cancelled))return;
                com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.reload(living,message.gunItemStack,
                    message.durationMs,message.cancelled,message.nativeLoopSeconds,message.sessionTick);
                if (message.cancelled) {
                    com.atlanticpho.destiny2mod.client.input.ShootInputHandler.cancelBufferedReloadAttack();
                    holder.clientReloading = false;
                    holder.clientReloadReadyTimestamp = 0L;
                    TimelessAPI.getGunDisplay(held).ifPresent(display -> {
                        if (display.getAnimationStateMachine() != null) display.getAnimationStateMachine().trigger("cancel_reload");
                    });
                    return;
                }
                // 本地玩家：记录换弹意图（synReloading 同步不可靠，换弹中左键取消判定用本地标记）
                long nowMs = System.currentTimeMillis();
                long elapsedMs = message.sessionTick > 0
                    ? Math.max(0, level.getGameTime() - message.sessionTick) * 50L : 0L;
                // A matching ACK adjusts the frozen source clock. It must
                // not restart readiness at the packet-arrival timestamp.
                if (!holder.clientReloading || replacement || message.sessionTick > 0)
                    holder.clientReloadingSinceMs = nowMs - elapsedMs;
                holder.clientReloading = true;
                holder.clientReloadReadyTimestamp = com.atlanticpho.destiny2mod.item.GunDataAccess.hasNativeMagazineCompletion(held)
                    ? holder.clientReloadingSinceMs + 50L * com.atlanticpho.destiny2mod.item.GunDataAccess.magazineReadyTicks(
                        held, Math.max(1, message.durationMs / 50)) : 0L;
                TimelessAPI.getGunDisplay(message.gunItemStack).ifPresent(display -> {
                    AnimationStateMachine stateMachine = display.getAnimationStateMachine();
                    if (stateMachine != null) {
                        if (stateMachine.getContext() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext gunContext)
                            gunContext.setCurrentGunItem(message.gunItemStack);
                        if (stateMachine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine nativeMachine) {
                            // Acknowledging a predicted reload must not replay its opening sound/pose.
                            if (!nativeMachine.synchronizeReloadDuration(message.durationMs,message.nativeLoopSeconds,message.sessionTick)) {
                                nativeMachine.trigger("reload");
                                nativeMachine.synchronizeReloadDuration(message.durationMs,message.nativeLoopSeconds,message.sessionTick);
                            }
                            if(replacement)nativeMachine.seekReloadSnapshot(message.sessionTick);
                        } else stateMachine.trigger("reload");
                    }
                    SoundPlayManager.playReloadSound(living, display, false);
                });
            }
        }
    }
    public static void releaseWorld(Object world){if(orderWorld==world){orderWorld=null;noticeOrder.clear();}}
}
