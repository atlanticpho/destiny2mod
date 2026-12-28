package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
/** Held super attack: the press reuses AbilityRequestPacket, releasing the key ends the attack. */
public record AttackReleasePacket(int slot,long press) implements CustomPacketPayload {
    public static final Type<AttackReleasePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:attack_release"));
    public static final StreamCodec<ByteBuf,AttackReleasePacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,AttackReleasePacket::slot,ByteBufCodecs.VAR_LONG,AttackReleasePacket::press,AttackReleasePacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(AttackReleasePacket p,IPayloadContext c){if(c.player() instanceof ServerPlayer player){if(p.press<=0)return;
            if(com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.owns(player)){
                if(com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.acceptsPress(player,p.slot,p.press,true))
                    com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.releaseInput(player,p.slot);
            }else if(com.atlanticpho.destiny2mod.ability.ArcClassAbilities.acceptsPress(player,p.slot,p.press,true))
                com.atlanticpho.destiny2mod.ability.ArcClassAbilities.release(player,p.slot);}}
}
