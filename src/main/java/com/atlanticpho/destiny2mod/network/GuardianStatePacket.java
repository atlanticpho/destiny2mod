package com.atlanticpho.destiny2mod.network;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record GuardianStatePacket(GuardianClass guardianClass,boolean chosen,float shield,int jumps,String notice) implements CustomPacketPayload {
    public static final Type<GuardianStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_state"));
    public static final StreamCodec<ByteBuf,GuardianStatePacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.fromCodec(GuardianClass.CODEC),GuardianStatePacket::guardianClass,ByteBufCodecs.BOOL,GuardianStatePacket::chosen,
        ByteBufCodecs.FLOAT,GuardianStatePacket::shield,ByteBufCodecs.VAR_INT,GuardianStatePacket::jumps,
        ByteBufCodecs.stringUtf8(256),GuardianStatePacket::notice,GuardianStatePacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianStatePacket packet,IPayloadContext context){com.atlanticpho.destiny2mod.client.GuardianClient.receive(packet);}
}
