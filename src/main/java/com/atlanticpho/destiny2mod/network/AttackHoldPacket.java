package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
/**
 * 超能攻击"仍按住"的心跳（每 5 tick 一次），与"按下"（AbilityRequestPacket）、
 * "松开"（AttackReleasePacket）分开：心跳**只能续期，永远不能开一次新攻击**，
 * 所以按键抖动/丢包都不会让 storm_attack 重播。
 */
public record AttackHoldPacket(int slot,long press) implements CustomPacketPayload {
    public static final Type<AttackHoldPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:attack_hold"));
    public static final StreamCodec<ByteBuf,AttackHoldPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,AttackHoldPacket::slot,ByteBufCodecs.VAR_LONG,AttackHoldPacket::press,AttackHoldPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(AttackHoldPacket p,IPayloadContext c){if(c.player() instanceof ServerPlayer player){if(p.press<=0)return;
            if(com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.owns(player)){
                if(com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.acceptsPress(player,p.slot,p.press,false))
                    com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.hold(player,p.slot);
            }else if(com.atlanticpho.destiny2mod.ability.ArcClassAbilities.acceptsPress(player,p.slot,p.press,false))
                com.atlanticpho.destiny2mod.ability.ArcClassAbilities.refreshHold(player,p.slot);}}
}
