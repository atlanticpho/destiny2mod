package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** View choice only. Position, target, range and collision remain server derived. */
public record GuardianCameraViewPacket(boolean shoulder) implements CustomPacketPayload {
    public static final Type<GuardianCameraViewPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_camera_view"));
    public static final StreamCodec<ByteBuf,GuardianCameraViewPacket> STREAM_CODEC=new StreamCodec<>() {
        public GuardianCameraViewPacket decode(ByteBuf buffer){return new GuardianCameraViewPacket(buffer.readBoolean());}
        public void encode(ByteBuf buffer,GuardianCameraViewPacket value){buffer.writeBoolean(value.shoulder());}
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianCameraViewPacket packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)
            com.atlanticpho.destiny2mod.combat.NativeThirdPersonView.receive(player,packet.shoulder());
    }
}
