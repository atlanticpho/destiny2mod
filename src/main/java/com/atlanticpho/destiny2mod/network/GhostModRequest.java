package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ghost.GhostMods;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public record GhostModRequest(int revision,int slot,int hash) implements CustomPacketPayload {
    public static final Type<GhostModRequest> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:ghost_mod_set"));
    public static final StreamCodec<ByteBuf,GhostModRequest> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,GhostModRequest::revision,
            ByteBufCodecs.VAR_INT,GhostModRequest::slot,ByteBufCodecs.VAR_INT,GhostModRequest::hash,GhostModRequest::new);
    public Type<GhostModRequest> type(){return TYPE;}
    @net.neoforged.bus.api.SubscribeEvent
    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event){
        var registrar=event.registrar("ghost_mod_2").optional();
        registrar.playToServer(GhostModRequest.TYPE,GhostModRequest.CODEC,GhostModRequest::handle);
        registrar.playToClient(GhostModState.TYPE,GhostModState.CODEC,GhostModState::handle);
    }
    public static void handle(GhostModRequest q,IPayloadContext ctx){
        if(!(ctx.player() instanceof ServerPlayer p))return;
        GhostMods.apply(p,q.revision,q.slot,q.hash);
        var s=GhostMods.state(p);
        NetworkHandler.sendToClientPlayer(new GhostModState(s.get(0),s.get(1),s.get(2),s.get(3),s.get(4)),p);
    }
}
