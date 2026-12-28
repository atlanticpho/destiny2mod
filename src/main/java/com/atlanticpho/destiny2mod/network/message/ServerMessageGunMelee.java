package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.client.resource.ClientIndexManager;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.MeleeData;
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

/** 与 TACZ com.tacz.guns.network.message.ServerMessageGunMelee 一致（NeoForge Payload 适配）。 */
public record ServerMessageGunMelee(int entityId, ItemStack gunItemStack) implements CustomPacketPayload {
    public static final Type<ServerMessageGunMelee> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_gun_melee"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunMelee> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerMessageGunMelee::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC, ServerMessageGunMelee::gunItemStack,
            ServerMessageGunMelee::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageGunMelee message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(message.entityId);
            if (entity instanceof LivingEntity living) {
                ItemStack stack = message.gunItemStack;
                if (!(stack.getItem() instanceof IGun iGun)) {
                    return;
                }
                var display = TimelessAPI.getGunDisplay(stack).orElse(null);
                if (display == null) return;
                AnimationStateMachine stateMachine = display.getAnimationStateMachine();
                ResourceLocation muzzleId = iGun.getAttachmentId(stack, AttachmentType.MUZZLE);
                MeleeData muzzleMelee = getMeleeData(muzzleId);
                if (muzzleMelee != null) {
                    if (stateMachine != null) stateMachine.trigger("bayonet_muzzle");
                    SoundPlayManager.playMeleeBayonetSound(living, display);
                    return;
                }
                ResourceLocation stockId = iGun.getAttachmentId(stack, AttachmentType.STOCK);
                MeleeData stockMelee = getMeleeData(stockId);
                if (stockMelee != null) {
                    if (stateMachine != null) stateMachine.trigger("bayonet_stock");
                    SoundPlayManager.playMeleeStockSound(living, display);
                    return;
                }
                if (stateMachine != null) stateMachine.trigger("bayonet_push");
                SoundPlayManager.playMeleePushSound(living, display);
            }
        }
    }

    private static MeleeData getMeleeData(ResourceLocation attachmentId) {
        if (DefaultAssets.isEmptyAttachmentId(attachmentId)) {
            return null;
        }
        var index = ClientIndexManager.getAttachmentIndex(attachmentId);
        return index == null ? null : index.getData().getMeleeData();
    }
}
