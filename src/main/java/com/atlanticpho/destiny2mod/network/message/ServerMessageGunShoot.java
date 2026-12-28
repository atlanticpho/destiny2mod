package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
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

/** 与 TACZ com.tacz.guns.network.message.ServerMessageGunShoot 一致（NeoForge Payload 适配）。 */
public record ServerMessageGunShoot(int entityId, ItemStack gunItemStack, long acceptedIntervalMs) implements CustomPacketPayload {
    public static final Type<ServerMessageGunShoot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_gun_shoot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunShoot> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerMessageGunShoot::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC, ServerMessageGunShoot::gunItemStack,
            ByteBufCodecs.VAR_LONG, ServerMessageGunShoot::acceptedIntervalMs,
            ServerMessageGunShoot::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageGunShoot message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(message.entityId);
            if (entity instanceof LivingEntity living) {
                // Source rockets announce each actual bolt to owner and
                // observers. This generic trigger echo is not a seventh shot.
                if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(message.gunItemStack)!=null)return;
                if(living==Minecraft.getInstance().player)return;
                com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput.acceptedShot(living,message.gunItemStack,message.acceptedIntervalMs);
                com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.onShot(living,message.gunItemStack);
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.fired(message.gunItemStack);
                TimelessAPI.getGunDisplay(message.gunItemStack).ifPresent(display -> {
                    SoundPlayManager.playShootSound(living, display, message.gunItemStack);
                });
            }
        }
    }
}
