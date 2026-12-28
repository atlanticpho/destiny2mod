package com.atlanticpho.destiny2mod.menu;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ArmoryPacket(CompoundTag data) implements CustomPacketPayload {
    public static final Type<ArmoryPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armory"));
    public static final StreamCodec<ByteBuf,ArmoryPacket> CODEC=StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG,ArmoryPacket::data,ArmoryPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ArmoryPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.gui.ArmoryClient.receive(p.data);}
    public record Action(String token,String operation,String source) implements CustomPacketPayload {
        public static final Type<Action> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armory_action"));
        public static final StreamCodec<ByteBuf,Action> CODEC=StreamCodec.composite(ByteBufCodecs.stringUtf8(64),Action::token,ByteBufCodecs.stringUtf8(16),Action::operation,ByteBufCodecs.stringUtf8(16),Action::source,Action::new);
        public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(Action p,IPayloadContext c){if(c.player() instanceof net.minecraft.server.level.ServerPlayer player)ArmoryService.action(player,p);}
    }
}
