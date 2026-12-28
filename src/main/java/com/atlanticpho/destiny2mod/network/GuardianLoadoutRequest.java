package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client intent only: inventory identities and all costs are validated on the server. */
public record GuardianLoadoutRequest(int action,int slot,long value) implements CustomPacketPayload {
    public static final int QUERY=0,ELEMENT=1,ASPECT=2,FRAGMENT=3,FRAGMENT_SLOT=4;
    public static final Type<GuardianLoadoutRequest> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_loadout_request"));
    public static final StreamCodec<ByteBuf,GuardianLoadoutRequest> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,GuardianLoadoutRequest::action,ByteBufCodecs.VAR_INT,GuardianLoadoutRequest::slot,
        ByteBufCodecs.VAR_LONG,GuardianLoadoutRequest::value,GuardianLoadoutRequest::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianLoadoutRequest request,IPayloadContext context){
        if(context.player() instanceof ServerPlayer p)apply(p,request);
    }
    public static void apply(ServerPlayer p,GuardianLoadoutRequest request){
        if(request.action==QUERY){if(GuardianLoadouts.canSynchronize(p)){GuardianSkillSelection.sync(p);com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.sendState(p);}return;}
        GuardianLoadouts.Result result;
        if(request.action==ELEMENT&&request.slot==0&&request.value>=0&&request.value<GuardianElement.values().length)
            result=GuardianLoadouts.selectElement(p,GuardianElement.values()[(int)request.value]);
        else if(request.action==ASPECT)result=GuardianLoadouts.selectAspect(p,request.slot,request.value);
        else if(request.action==FRAGMENT&&(request.slot==0||request.slot==1))result=GuardianLoadouts.selectFragment(p,request.value,request.slot==1);
        else if(request.action==FRAGMENT_SLOT&&request.slot>=0&&request.slot<GuardianLoadout.MAX_FRAGMENTS)
            result=GuardianLoadouts.selectFragment(p,request.value,true,request.slot);
        else result=new GuardianLoadouts.Result(false,"无效的技能配置请求");
        GuardianLoadoutStatePacket.send(p,result.notice());
        if(result.accepted()&&request.action==ELEMENT)com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.sendState(p);
    }
}
