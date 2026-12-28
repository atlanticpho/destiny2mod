package com.atlanticpho.destiny2mod.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One owner, one live pickup or carry. Held and dropped positions are mutually exclusive. */
public record StasisLanceState(int id,UUID owner,boolean held,Vec3 drop) implements CustomPacketPayload {
    public static final Type<StasisLanceState> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:stasis_lance"));
    public static final StreamCodec<FriendlyByteBuf,StasisLanceState> STREAM_CODEC=StreamCodec.of(
        (b,v)->{
            b.writeVarInt(v.id());b.writeUUID(v.owner());b.writeBoolean(v.held());
            b.writeBoolean(v.drop()!=null);
            if(v.drop()!=null)b.writeVec3(v.drop());
        },
        b->new StasisLanceState(b.readVarInt(),b.readUUID(),b.readBoolean(),b.readBoolean()?b.readVec3():null));
    public Type<StasisLanceState> type(){return TYPE;}
    public static void send(ServerPlayer p,boolean held,Vec3 point){
        if(!p.hasDisconnected()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer))
            NetworkHandler.sendToTrackingEntityAndSelf(new StasisLanceState(p.getId(),p.getUUID(),held,point),p);
    }
    public static void handle(StasisLanceState packet,IPayloadContext ctx){
        com.atlanticpho.destiny2mod.client.render.StasisLanceView.receive(packet);
    }
}
