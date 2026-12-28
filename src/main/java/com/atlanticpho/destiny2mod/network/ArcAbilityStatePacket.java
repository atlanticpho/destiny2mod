package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ArcAbilityStatePacket(int grenade,int melee,int busy,boolean charged,int grenadeType,int meleeType,int sprintTicks) implements CustomPacketPayload {
    public ArcAbilityStatePacket(int grenade,int melee,int busy,boolean charged,int grenadeType,int meleeType){this(grenade,melee,busy,charged,grenadeType,meleeType,charged?30:0);}
    public static final Type<ArcAbilityStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:arc_ability_state"));
    public static final StreamCodec<ByteBuf,ArcAbilityStatePacket> STREAM_CODEC=StreamCodec.of((b,p)->{
        ByteBufCodecs.VAR_INT.encode(b,p.grenade());ByteBufCodecs.VAR_INT.encode(b,p.melee());
        ByteBufCodecs.VAR_INT.encode(b,p.busy());b.writeBoolean(p.charged());
        ByteBufCodecs.VAR_INT.encode(b,p.grenadeType());ByteBufCodecs.VAR_INT.encode(b,p.meleeType());
        ByteBufCodecs.VAR_INT.encode(b,p.sprintTicks());
    },b->new ArcAbilityStatePacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),
        ByteBufCodecs.VAR_INT.decode(b),b.readBoolean(),ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b)));
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ArcAbilityStatePacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.AbilityClient.receive(p);}
}
