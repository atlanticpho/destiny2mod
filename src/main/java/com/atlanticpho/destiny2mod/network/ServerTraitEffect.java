package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server trajectory segments, with absolute world time and a stable id for each seeking actor. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public record ServerTraitEffect(Phase phase, long id, Vec3 from, Vec3 to, long start, long end) implements CustomPacketPayload {
    @net.neoforged.bus.api.SubscribeEvent
    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event){
        event.registrar("destiny2mod_traits").versioned("3").playToClient(TYPE,STREAM_CODEC,ServerTraitEffect::handle);
    }
    public enum Phase { HATCH, MOVE, IMPACT, STOP, FUSE, FLASH, BLOOM, BLOOM_ORIGIN, SUMMON_BURST }
    public static final Type<ServerTraitEffect> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"trait_effect"));
    public static final StreamCodec<ByteBuf,ServerTraitEffect> STREAM_CODEC=new StreamCodec<>(){
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        public ServerTraitEffect decode(ByteBuf b){
            int phase=b.readUnsignedByte();
            var phases=Phase.values();
            if(phase>=phases.length)throw new IllegalArgumentException("Unknown trait effect");
            return new ServerTraitEffect(phases[phase],b.readLong(),point(b),point(b),b.readLong(),b.readLong());
        }
        public void encode(ByteBuf b,ServerTraitEffect p){
            b.writeByte(p.phase.ordinal()).writeLong(p.id);
            b.writeDouble(p.from.x).writeDouble(p.from.y).writeDouble(p.from.z);
            b.writeDouble(p.to.x).writeDouble(p.to.y).writeDouble(p.to.z);
            b.writeLong(p.start).writeLong(p.end);
        }
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void send(ServerLevel level,Phase phase,long id,Vec3 from,Vec3 to,int life){
        send(level,phase,id,from,to,life,null);
    }
    public static void send(ServerLevel level,Phase phase,long id,Vec3 from,Vec3 to,int life,java.util.Set<java.util.UUID> viewers){
        long now=level.getGameTime();
        var packet=new ServerTraitEffect(phase,id,from,to,now,now+life);
        for(var p:level.players()){
            if(p instanceof net.neoforged.neoforge.common.util.FakePlayer)continue;
            if(p.distanceToSqr(to)>=4096&&(viewers==null||phase!=Phase.STOP&&phase!=Phase.IMPACT||!viewers.contains(p.getUUID())))continue;
            NetworkHandler.sendToClientPlayer(packet,p);
            if(viewers!=null)viewers.add(p.getUUID());
        }
    }
    public static void handle(ServerTraitEffect packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeTraitActors.receive(packet);
    }
}
