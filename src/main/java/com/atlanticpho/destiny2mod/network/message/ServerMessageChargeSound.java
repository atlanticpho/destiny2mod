package com.atlanticpho.destiny2mod.network.message;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Tracking clients receive the authoritative start duration and matching stop token. */
public record ServerMessageChargeSound(int entity,ItemStack stack,String token,int duration) implements CustomPacketPayload {
    public static final Type<ServerMessageChargeSound> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","charge_sound"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ServerMessageChargeSound> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,ServerMessageChargeSound::entity,ItemStack.OPTIONAL_STREAM_CODEC,ServerMessageChargeSound::stack,
        ByteBufCodecs.STRING_UTF8,ServerMessageChargeSound::token,ByteBufCodecs.VAR_INT,ServerMessageChargeSound::duration,ServerMessageChargeSound::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ServerMessageChargeSound m,IPayloadContext c){
        var mc=net.minecraft.client.Minecraft.getInstance();if(!c.flow().isClientbound()||mc.level==null)return;
        if(mc.level.getEntity(m.entity) instanceof net.minecraft.world.entity.LivingEntity e && e!=mc.player){
            if(m.duration>0)com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.start(e,m.stack,m.token,m.duration);
            else com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.stop(e,m.token);
        }
}
}
