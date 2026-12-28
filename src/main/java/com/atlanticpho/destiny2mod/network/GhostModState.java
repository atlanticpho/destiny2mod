package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GhostModState(int revision,int xp,int tracker,int economic,int activity) implements CustomPacketPayload {
    public static final Type<GhostModState> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:ghost_mod_state"));
    public static final StreamCodec<ByteBuf,GhostModState> CODEC=StreamCodec.composite(
            ByteBufCodecs.VAR_INT,GhostModState::revision,ByteBufCodecs.VAR_INT,GhostModState::xp,
            ByteBufCodecs.VAR_INT,GhostModState::tracker,ByteBufCodecs.VAR_INT,GhostModState::economic,
            ByteBufCodecs.VAR_INT,GhostModState::activity,GhostModState::new);
    public Type<GhostModState> type(){return TYPE;}
    public static void handle(GhostModState s,IPayloadContext ctx){
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if(player==null)return;
        var prior=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GHOST_MODS.get());
        if(!prior.isEmpty()&&prior.getFirst()>s.revision)return;
        player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GHOST_MODS.get(),
                java.util.List.of(s.revision,s.xp,s.tracker,s.economic,s.activity));
        com.atlanticpho.destiny2mod.client.gui.ArmorModsScreen.ghostState(s);
    }
}
