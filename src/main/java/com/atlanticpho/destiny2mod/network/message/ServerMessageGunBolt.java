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

/** 与 TACZ com.tacz.guns.network.message.ServerMessageGunBolt 一致（NeoForge Payload 适配）。 */
public record ServerMessageGunBolt(int entityId, ItemStack gunItemStack) implements CustomPacketPayload {
    public static final Type<ServerMessageGunBolt> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_gun_bolt"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunBolt> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerMessageGunBolt::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC, ServerMessageGunBolt::gunItemStack,
            ServerMessageGunBolt::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageGunBolt message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(message.entityId);
            if (entity instanceof LivingEntity living) {
                if(living!=Minecraft.getInstance().player)
                    com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.chamber(living,message.gunItemStack);
                TimelessAPI.getGunDisplay(message.gunItemStack).ifPresent(display -> {
                    AnimationStateMachine stateMachine = display.getAnimationStateMachine();
                    // Remote chamber events must not restart the local FP gun.
                    if (stateMachine != null && living==Minecraft.getInstance().player) {
                        stateMachine.trigger("bolt");
                    }
                    SoundPlayManager.playBoltSound(living, display);
                });
            }
        }
    }
}
