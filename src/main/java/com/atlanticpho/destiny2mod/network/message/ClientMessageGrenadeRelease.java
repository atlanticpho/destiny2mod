package com.atlanticpho.destiny2mod.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Only requests release of the sender's live rounds for this weapon instance. */
public record ClientMessageGrenadeRelease(String instance) implements CustomPacketPayload {
    public static final Type<ClientMessageGrenadeRelease> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:grenade_release"));
    public static final StreamCodec<FriendlyByteBuf,ClientMessageGrenadeRelease> CODEC=StreamCodec.of(
        (buf,message)->buf.writeUtf(message.instance,64),buf->new ClientMessageGrenadeRelease(buf.readUtf(64)));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ClientMessageGrenadeRelease message,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player && !message.instance.isBlank())
            com.atlanticpho.destiny2mod.entity.MountaintopGrenade.release(player,message.instance);
    }
}
