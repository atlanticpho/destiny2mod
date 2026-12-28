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

/** 与 TACZ com.tacz.guns.network.message.ServerMessageGunDraw 一致（NeoForge Payload 适配）。 */
public record ServerMessageGunDraw(int entityId, ItemStack currentGunItem) implements CustomPacketPayload {
    public static final Type<ServerMessageGunDraw> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_gun_draw"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunDraw> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerMessageGunDraw::entityId,

            ItemStack.OPTIONAL_STREAM_CODEC, ServerMessageGunDraw::currentGunItem,
            ServerMessageGunDraw::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageGunDraw message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(message.entityId);
            if (entity instanceof LivingEntity living) {
                if(living!=Minecraft.getInstance().player)
                    com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.draw(living,message.currentGunItem,0);
                com.atlanticpho.destiny2mod.client.render.NativeSpinUpInput.clear(living);
                com.atlanticpho.destiny2mod.client.sound.NativeWeaponSequenceAudio.stop(living);
                TimelessAPI.getGunDisplay(message.currentGunItem).ifPresent(display -> {
                    AnimationStateMachine stateMachine = display.getAnimationStateMachine();
                    // Display state machines belong to the local FP view;
                    // tracked players use their independent native body state.
                    if (stateMachine != null && living==Minecraft.getInstance().player) {
                        stateMachine.trigger("draw");
                    }
                    SoundPlayManager.playDrawSound(living, display);
                });
            }
        }
    }
}
