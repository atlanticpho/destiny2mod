package com.atlanticpho.destiny2mod.patrol;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PatrolPacket(CompoundTag data) implements CustomPacketPayload {
    public static final Type<PatrolPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","patrol_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf,PatrolPacket> CODEC=StreamCodec.of((b,p)->b.writeNbt(p.data),b->new PatrolPacket(b.readNbt()));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(PatrolPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.patrol.PatrolClient.receive(p.data);}
    public record Action(int operation,java.util.UUID site) implements CustomPacketPayload {
        public static final Type<Action> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","patrol_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Action> CODEC=StreamCodec.of((b,p)->{b.writeVarInt(p.operation);b.writeUUID(p.site);},b->new Action(b.readVarInt(),b.readUUID()));
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(Action p,IPayloadContext c){if(c.player() instanceof ServerPlayer player)PatrolService.action(player,p.site,p.operation);}
    }
}
