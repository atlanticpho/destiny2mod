package com.atlanticpho.destiny2mod.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.List;
import java.util.UUID;

/** Server acquisition/launch feedback only. The client never supplies a target or lock progress. */
@EventBusSubscriber(modid="destiny2mod",bus=EventBusSubscriber.Bus.MOD)
public final class SourceRocketPackets {
    /** A target's own dwell fraction; acquired targets keep 1 throughout retention. */
    public record Target(int entityId,UUID uuid,float progress,boolean acquired) {
        public Target {
            if(entityId<0||uuid==null||!Float.isFinite(progress)||progress<0||progress>1||acquired&&progress!=1)
                throw new IllegalArgumentException("Rocket target progress");
        }
    }
    public record State(int entityId,String instance,long tick,float progress,List<Integer> targets,boolean fired,List<Target> markers)
            implements CustomPacketPayload {
        public State {
            targets=List.copyOf(targets);markers=List.copyOf(markers);
            boolean valid=targets.size()<=16&&markers.size()<=16&&Float.isFinite(progress)&&progress>=0&&progress<=1;
            int confirmed=0;
            for(int i=0;valid&&i<markers.size();i++){
                Target current=markers.get(i);
                if(current.acquired()){
                    if(confirmed>=targets.size()||targets.get(confirmed)!=current.entityId()){
                        valid=false;
                        break;
                    }
                    confirmed++;
                }
                for(int j=0;j<i;j++){
                    Target earlier=markers.get(j);
                    if(current.entityId()==earlier.entityId()||current.uuid().equals(earlier.uuid())){
                        valid=false;
                        break;
                    }
                }
            }
            if(!valid||confirmed!=targets.size())throw new IllegalArgumentException("Rocket acquisition state");
        }
        public static final Type<State> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:source_rocket_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf,State> CODEC=StreamCodec.of(
            (b,p)->{b.writeVarInt(p.entityId);b.writeUtf(p.instance,64);b.writeVarLong(p.tick);b.writeFloat(p.progress);
                b.writeVarInt(p.targets.size());for(int id:p.targets)b.writeVarInt(id);b.writeBoolean(p.fired);
                b.writeVarInt(p.markers.size());for(var t:p.markers){b.writeVarInt(t.entityId);b.writeUUID(t.uuid);b.writeFloat(t.progress);b.writeBoolean(t.acquired);}},
            b->{int entity=b.readVarInt();String instance=b.readUtf(64);long tick=b.readVarLong();float progress=b.readFloat();
                int count=b.readVarInt();if(count<0||count>16||!Float.isFinite(progress)||progress<0||progress>1)
                    throw new IllegalArgumentException("Rocket acquisition state");
                var targets=new java.util.ArrayList<Integer>(count);for(int i=0;i<count;i++)targets.add(b.readVarInt());
                boolean fired=b.readBoolean();int markerCount=b.readVarInt();
                if(markerCount<0||markerCount>16)throw new IllegalArgumentException("Rocket target count");
                var markers=new java.util.ArrayList<Target>(markerCount);
                for(int i=0;i<markerCount;i++)markers.add(new Target(b.readVarInt(),b.readUUID(),b.readFloat(),b.readBoolean()));
                return new State(entity,instance,tick,progress,targets,fired,markers);});
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    }

    public static void send(ServerPlayer p,String instance,float progress,List<Integer> targets,boolean fired,List<Target> markers){
        NetworkHandler.sendToTrackingEntityAndSelf(new State(p.getId(),instance,p.level().getGameTime(),progress,targets,fired,markers),p);
    }
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
        event.registrar("destiny2mod_rocket").versioned("2").playToClient(State.TYPE,State.CODEC,
            (packet,context)->com.atlanticpho.destiny2mod.client.render.SourceRocketVisualState.receive(packet));
    }
    private SourceRocketPackets(){}
}
