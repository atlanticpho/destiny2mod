package com.atlanticpho.destiny2mod.range;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid="destiny2mod",bus=EventBusSubscriber.Bus.MOD)
public record RangePacket(CompoundTag data,boolean open) implements CustomPacketPayload {
    public static final Type<RangePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:range_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf,RangePacket> CODEC=StreamCodec.of((b,p)->{b.writeNbt(p.data);b.writeBoolean(p.open);},b->new RangePacket(b.readNbt(),b.readBoolean()));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(RangePacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.range.RangeScreen.receive(p.data,p.open);}
    public record Action(int op,String selection) implements CustomPacketPayload {
        public Action(int op){this(op,"");}
        public static final Type<Action> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:range_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Action> CODEC=StreamCodec.of((b,p)->{b.writeVarInt(p.op);b.writeUtf(p.selection,256);},b->new Action(b.readVarInt(),b.readUtf(256)));
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
        public static void handle(Action p,IPayloadContext c){if(c.player() instanceof ServerPlayer player){if(p.op==11)RangeService.select(player,p.selection);else RangeService.action(player,p.op);}}
    }
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){var r=event.registrar("destiny2mod_range").versioned("1");r.playToClient(TYPE,CODEC,RangePacket::handle);r.playToServer(Action.TYPE,Action.CODEC,Action::handle);}
}
