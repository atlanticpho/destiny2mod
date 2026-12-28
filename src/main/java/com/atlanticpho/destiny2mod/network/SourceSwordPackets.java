package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid="destiny2mod", bus=EventBusSubscriber.Bus.MOD)
public final class SourceSwordPackets {
    public static final int LIGHT = 0, HEAVY = 1, GUARD_ON = 2, GUARD_OFF = 3, HEAVY_UP=4;
    public record Input(int operation, int slot, String instance) implements CustomPacketPayload {
        public static final Type<Input> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:source_sword_input"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Input> CODEC = StreamCodec.of(
            (b,p) -> { b.writeVarInt(p.operation); b.writeVarInt(p.slot); b.writeUtf(p.instance,64); },
            b -> new Input(b.readVarInt(),b.readVarInt(),b.readUtf(64)));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(Input packet, IPayloadContext context) {
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.getMainHandItem().getItem() instanceof SourceSwordItem
                        ||player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem)
                    || packet.slot != player.getInventory().selected
                    || packet.instance.isEmpty() || !packet.instance.equals(ShotContext.weaponId(player.getMainHandItem()))) return;
            if(player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem) {
                com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.input(player,packet.operation);return;
            }
            switch (packet.operation) {
                case LIGHT -> SourceSwordCombat.attack(player, false);
                case HEAVY -> {
                    if(com.atlanticpho.destiny2mod.combat.RenegadesExotics.is(player.getMainHandItem(),com.atlanticpho.destiny2mod.combat.RenegadesExotics.PRAXIC))
                        com.atlanticpho.destiny2mod.combat.PraxicBladeCombat.heavy(player,true);
                    else SourceSwordCombat.attack(player,true);
                }
                case HEAVY_UP -> com.atlanticpho.destiny2mod.combat.PraxicBladeCombat.heavy(player,false);
                case GUARD_ON -> SourceSwordCombat.guard(player, true);
                case GUARD_OFF -> SourceSwordCombat.guard(player, false);
                default -> { }
            }
        }
    }
    public record State(int entityId, String instance, String action, long startTick,
                        double durationSeconds, boolean guarding, double energy) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:source_sword_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.of(
            (b,p) -> { b.writeVarInt(p.entityId); b.writeUtf(p.instance,64); b.writeUtf(p.action,128);
                b.writeVarLong(p.startTick); b.writeDouble(p.durationSeconds); b.writeBoolean(p.guarding); b.writeDouble(p.energy); },
            b -> new State(b.readVarInt(),b.readUtf(64),b.readUtf(128),b.readVarLong(),b.readDouble(),b.readBoolean(),b.readDouble()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        public static void handle(State packet, IPayloadContext context) {
            com.atlanticpho.destiny2mod.client.input.SourceSwordInput.receive(packet);
        }
    }
    public static void send(ServerPlayer player, String instance, String action, double duration, boolean guard, double energy) {
        NetworkHandler.sendToTrackingEntityAndSelf(new State(player.getId(),instance,action,
            player.level().getGameTime(),duration,guard,energy), player);
    }
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("destiny2mod_sword").versioned("1");
        registrar.playToServer(Input.TYPE,Input.CODEC,Input::handle);
        registrar.playToClient(State.TYPE,State.CODEC,State::handle);
    }
    private SourceSwordPackets() { }
}
