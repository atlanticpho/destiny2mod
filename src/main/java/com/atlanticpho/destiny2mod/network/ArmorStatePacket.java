package com.atlanticpho.destiny2mod.network;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ArmorStatePacket(GuardianClass guardianClass,String notice) implements CustomPacketPayload {
    public static final Type<ArmorStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:armor_state"));
    public static final StreamCodec<ByteBuf,ArmorStatePacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.fromCodec(GuardianClass.CODEC),ArmorStatePacket::guardianClass,
        ByteBufCodecs.stringUtf8(256),ArmorStatePacket::notice,ArmorStatePacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ArmorStatePacket packet,IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen.receive(packet);
    }
}
