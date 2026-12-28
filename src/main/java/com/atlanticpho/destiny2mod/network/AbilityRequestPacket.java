package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record AbilityRequestPacket(int slot,long press) implements CustomPacketPayload {
    public AbilityRequestPacket(int slot){this(slot,0);}
    private static long nextPress;
    public static long sendPress(int slot){
        long id=++nextPress;
        NetworkHandler.sendToServer(new AbilityRequestPacket(slot,id));
        return id;
    }
    public static final Type<AbilityRequestPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:ability_request"));
    public static final StreamCodec<ByteBuf,AbilityRequestPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,AbilityRequestPacket::slot,ByteBufCodecs.VAR_LONG,AbilityRequestPacket::press,AbilityRequestPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(AbilityRequestPacket p,IPayloadContext c){if(c.player() instanceof ServerPlayer player){
            com.atlanticpho.destiny2mod.ability.GuardianAbilities.request(player,p.slot);
            if(p.press>0&&(p.slot==5||p.slot==6)){
                if(com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.owns(player))
                    com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.bindPress(player,p.slot,p.press);
                else com.atlanticpho.destiny2mod.ability.ArcClassAbilities.bindPress(player,p.slot,p.press);
            }
        }}
}
