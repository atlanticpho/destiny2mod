package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.ArcAbilities;
import com.atlanticpho.destiny2mod.ability.FistsAbilities;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Movement intent for an accepted shoulder action. The server retains the
 * event clock, hit result, energy, action transition and observer publication. */
public record GuardianActionMovementPacket(long instance,long start,int forward,int left) implements CustomPacketPayload {
    public static final Type<GuardianActionMovementPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_action_movement"));
    public static final StreamCodec<ByteBuf,GuardianActionMovementPacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_LONG,GuardianActionMovementPacket::instance,ByteBufCodecs.VAR_LONG,GuardianActionMovementPacket::start,
        ByteBufCodecs.VAR_INT,GuardianActionMovementPacket::forward,ByteBufCodecs.VAR_INT,GuardianActionMovementPacket::left,GuardianActionMovementPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public boolean matches(GuardianActionPacket action){
        return action!=null&&instance==action.instance()&&start==action.start()
            &&forward>=-1&&forward<=1&&left>=-1&&left<=1;
    }
    public boolean moving(){return forward!=0||left!=0;}
    public static void handle(GuardianActionMovementPacket packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player){
            ArcAbilities.movementInput(player,packet);
            FistsAbilities.movementInput(player,packet);
        }
}
}
