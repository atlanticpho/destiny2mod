package com.atlanticpho.destiny2mod.network;
import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record GuardianJumpPacket() implements CustomPacketPayload {
    public static final Type<GuardianJumpPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_jump"));
    public static final StreamCodec<ByteBuf,GuardianJumpPacket> STREAM_CODEC=StreamCodec.unit(new GuardianJumpPacket());
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianJumpPacket packet,IPayloadContext context){if(context.player() instanceof ServerPlayer p)GuardianMovementEvents.requestJump(p);}
}
