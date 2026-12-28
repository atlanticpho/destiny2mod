package com.atlanticpho.destiny2mod.mobility;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record EmotePacket(UUID player, int kind, String variant, long start, float facingYaw) implements CustomPacketPayload {
    public EmotePacket {
        if (!Float.isFinite(facingYaw)) throw new IllegalArgumentException("Invalid emote facing");
        facingYaw = net.minecraft.util.Mth.wrapDegrees(facingYaw);
    }
    public static final Type<EmotePacket> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:emote_state_v2"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EmotePacket> CODEC = StreamCodec.of(
        (b,p)->{b.writeUUID(p.player);b.writeInt(p.kind);b.writeUtf(p.variant,16);b.writeLong(p.start);b.writeFloat(p.facingYaw);},
        b->new EmotePacket(b.readUUID(),b.readInt(),b.readUtf(16),b.readLong(),b.readFloat()));
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(EmotePacket p, IPayloadContext c){com.atlanticpho.destiny2mod.client.mobility.EmoteClient.receive(p);}

    public record Action(int kind) implements CustomPacketPayload {
        public static final Type<Action> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:emote_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Action> CODEC=StreamCodec.of((b,p)->b.writeInt(p.kind),b->new Action(b.readInt()));
        public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(Action p,IPayloadContext c){if(c.player() instanceof ServerPlayer player)EmoteService.request(player,p.kind);}
    }
}
