package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.ArrayList;
import java.util.List;

/** Server-confirmed chain strike centers, ordered exactly as the existing damage loop visited them. */
public record ChainLightningPathPacket(int casterId,long serverTime,Vec3 origin,List<Vec3> hitPoints) implements CustomPacketPayload {
    public static final int DURATION_TICKS=ChainLightningPathRules.DURATION_TICKS;
    public static final Type<ChainLightningPathPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:chain_lightning_path"));

    public ChainLightningPathPacket {
        if(!ChainLightningPathRules.valid(casterId,serverTime,origin,hitPoints))throw new IllegalArgumentException("Invalid chain lightning visual path");
        hitPoints=List.copyOf(hitPoints);
    }

    public int duration() { return DURATION_TICKS; }

    public static final StreamCodec<ByteBuf,ChainLightningPathPacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public ChainLightningPathPacket decode(ByteBuf buffer) {
            try {
                int caster=ByteBufCodecs.VAR_INT.decode(buffer);
                long time=ByteBufCodecs.VAR_LONG.decode(buffer);
                Vec3 origin=readPoint(buffer);
                int size=ByteBufCodecs.VAR_INT.decode(buffer);
                // Bound before allocation and before reading any target coordinates.
                if(size<1||size>ChainLightningPathRules.MAX_HITS)throw new DecoderException("Chain lightning hit count must be in [1,5]");
                var hits=new ArrayList<Vec3>(size);
                for(int i=0;i<size;i++)hits.add(readPoint(buffer));
                return new ChainLightningPathPacket(caster,time,origin,hits);
            }catch(IllegalArgumentException|IndexOutOfBoundsException exception) {
                throw new DecoderException("Invalid or truncated chain lightning visual path",exception);
            }
        }

        @Override public void encode(ByteBuf buffer,ChainLightningPathPacket packet) {
            ByteBufCodecs.VAR_INT.encode(buffer,packet.casterId());
            ByteBufCodecs.VAR_LONG.encode(buffer,packet.serverTime());
            writePoint(buffer,packet.origin());
            ByteBufCodecs.VAR_INT.encode(buffer,packet.hitPoints().size());
            for(var point:packet.hitPoints())writePoint(buffer,point);
        }
    };

    private static Vec3 readPoint(ByteBuf buffer) { return new Vec3(buffer.readDouble(),buffer.readDouble(),buffer.readDouble()); }
    private static void writePoint(ByteBuf buffer,Vec3 point) { buffer.writeDouble(point.x);buffer.writeDouble(point.y);buffer.writeDouble(point.z); }

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(ChainLightningPathPacket packet,IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.effects.SkillVfxPrototypes.receive(packet);
    }
}
