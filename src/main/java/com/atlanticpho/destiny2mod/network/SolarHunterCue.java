package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.GuardianElementFx;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One-shot feedback. Only a throw is audible to other players. Marks and
 * charge transitions are private and are never replayed on start tracking. */
public record SolarHunterCue(int owner,long event,int kind) implements CustomPacketPayload {
    public static final int MARK_ONE=1,MARK_TWO=2,MARK_THREE=3,READY=4,THROW=5;
    public static final Type<SolarHunterCue> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:solar_hunter_cue"));
    public static final StreamCodec<ByteBuf,SolarHunterCue> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,SolarHunterCue::owner,ByteBufCodecs.VAR_LONG,SolarHunterCue::event,
        ByteBufCodecs.VAR_INT,SolarHunterCue::kind,SolarHunterCue::new);
    public SolarHunterCue {
        if(owner<0||event<=0||kind<MARK_ONE||kind>THROW)throw new IllegalArgumentException("Invalid Solar Hunter cue");
    }
    public Type<SolarHunterCue> type(){return TYPE;}
    public static void send(ServerPlayer owner,int kind){
        var cue=new SolarHunterCue(owner.getId(),GuardianElementFx.nextId(),kind);
        if(kind!=THROW){
            if(!(owner instanceof net.neoforged.neoforge.common.util.FakePlayer)&&owner.connection.hasChannel(TYPE))
                NetworkHandler.sendToClientPlayer(cue,owner);
            return;
        }
        for(var player:owner.serverLevel().players()){
            if(player!=owner&&player.distanceToSqr(owner)>=96*96)continue;
            if(!(player instanceof net.neoforged.neoforge.common.util.FakePlayer)&&player.connection.hasChannel(TYPE))
                NetworkHandler.sendToClientPlayer(cue,player);
        }
    }
    public static void handle(SolarHunterCue cue,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.hunter(cue);
    }
}
