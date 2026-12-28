package com.atlanticpho.destiny2mod.creativebench;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CreativeWeaponBenchRequest(CompoundTag data) implements CustomPacketPayload {
    public static final Type<CreativeWeaponBenchRequest> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:creative_weapon_bench_request"));
    public static final StreamCodec<ByteBuf,CreativeWeaponBenchRequest> CODEC=StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG,CreativeWeaponBenchRequest::data,CreativeWeaponBenchRequest::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(CreativeWeaponBenchRequest packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player){
            String notice=CreativeWeaponBenchService.execute(player,packet.data());
            if(player.containerMenu instanceof CreativeWeaponBenchMenu menu&&menu.stillValid(player))CreativeWeaponBenchService.sendState(player,menu,notice);
            else player.displayClientMessage(Component.translatable(notice.isEmpty()?"creative_bench.destiny2mod.invalid_session":notice),true);
        }
}
}
