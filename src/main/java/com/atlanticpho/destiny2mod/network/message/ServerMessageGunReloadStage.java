package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One confirmed native loop. Session and index prevent delayed updates from
 * replaying an earlier loop or affecting another reload of the same weapon. */
public record ServerMessageGunReloadStage(int entityId, ItemStack weapon, long sessionTick,
        int loopIndex, double startSeconds, double loopSeconds, int remainingRounds,String intent) implements CustomPacketPayload {
    public ServerMessageGunReloadStage(int entityId,ItemStack weapon,long sessionTick,int loopIndex,
            double startSeconds,double loopSeconds,int remainingRounds) {
        this(entityId,weapon,sessionTick,loopIndex,startSeconds,loopSeconds,remainingRounds,"");
    }
    public static final Type<ServerMessageGunReloadStage> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_gun_reload_stage"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunReloadStage> STREAM_CODEC = new StreamCodec<>() {
        @Override public ServerMessageGunReloadStage decode(RegistryFriendlyByteBuf buf) {
            return new ServerMessageGunReloadStage(buf.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                buf.readVarLong(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readVarInt(),buf.readUtf(64));
        }
        @Override public void encode(RegistryFriendlyByteBuf buf, ServerMessageGunReloadStage value) {
            buf.writeVarInt(value.entityId); ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, value.weapon);
            buf.writeVarLong(value.sessionTick); buf.writeVarInt(value.loopIndex);
            buf.writeDouble(value.startSeconds); buf.writeDouble(value.loopSeconds); buf.writeVarInt(value.remainingRounds);
            buf.writeUtf(value.intent,64);
        }
    };
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(ServerMessageGunReloadStage message, IPayloadContext context) {
        var mc=Minecraft.getInstance();
        if(!context.flow().isClientbound() || mc.level==null
                || !(mc.level.getEntity(message.entityId) instanceof LivingEntity living)) return;
        if(living!=mc.player) {
            if(!ServerMessageGunReload.matchesHeldInstance(living.getMainHandItem(),message.weapon))return;
            if(message.remainingRounds>0)com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.reloadStage(living,message.weapon,
                message.sessionTick,message.loopIndex,message.startSeconds,message.loopSeconds);
            NativeWeaponAudio.reloadStage(living,message.weapon,message.sessionTick,message.loopIndex,
                message.startSeconds,message.loopSeconds,message.remainingRounds);
            return;
        }
        if(!ServerMessageGunReload.matchesHeldInstance(living.getMainHandItem(),message.weapon))return;
        if(!com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player)
                .getDataHolder().reloadIntent.owns(message.intent))return;
        if(message.remainingRounds>0)com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.reloadStage(living,message.weapon,
            message.sessionTick,message.loopIndex,message.startSeconds,message.loopSeconds);
        TimelessAPI.getGunDisplay(message.weapon).ifPresent(display -> {
            if(display.getAnimationStateMachine() instanceof NativeSourceStateMachine machine)
                machine.synchronizeReloadStage(message.weapon,message.sessionTick,message.loopIndex,
                    message.startSeconds,message.loopSeconds,message.remainingRounds);
        });
    }
}
