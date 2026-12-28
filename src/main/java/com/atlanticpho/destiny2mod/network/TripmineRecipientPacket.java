package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Only an actual accepted C2E137 health recipient. No native actor handle or guessed NPC kind. */
public record TripmineRecipientPacket(int ownerId,long castIdentity,int targetId,UUID targetUuid,long serverTick,
        float healthBefore,float healthAfter,float maximumHealth,float shieldBefore,float shieldAfter,float overshieldBefore,float overshieldAfter,int guardianClass) implements CustomPacketPayload {
    public static final Type<TripmineRecipientPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:tripmine_recipient"));
    public static final StreamCodec<ByteBuf,TripmineRecipientPacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public TripmineRecipientPacket decode(ByteBuf b){return new TripmineRecipientPacket(
            ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_INT.decode(b),
            new UUID(b.readLong(),b.readLong()),ByteBufCodecs.VAR_LONG.decode(b),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),ByteBufCodecs.VAR_INT.decode(b));}
        @Override public void encode(ByteBuf b,TripmineRecipientPacket p){ByteBufCodecs.VAR_INT.encode(b,p.ownerId());ByteBufCodecs.VAR_LONG.encode(b,p.castIdentity());
            ByteBufCodecs.VAR_INT.encode(b,p.targetId());b.writeLong(p.targetUuid().getMostSignificantBits());b.writeLong(p.targetUuid().getLeastSignificantBits());
            ByteBufCodecs.VAR_LONG.encode(b,p.serverTick());b.writeFloat(p.healthBefore());b.writeFloat(p.healthAfter());b.writeFloat(p.maximumHealth());b.writeFloat(p.shieldBefore());b.writeFloat(p.shieldAfter());b.writeFloat(p.overshieldBefore());b.writeFloat(p.overshieldAfter());ByteBufCodecs.VAR_INT.encode(b,p.guardianClass());}
    };
    public GuardianDamageReceipt damage(){
        return new GuardianDamageReceipt(targetId,targetUuid,guardianClass,healthBefore,healthAfter,maximumHealth,shieldBefore,shieldAfter,overshieldBefore,overshieldAfter);
    }
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(TripmineRecipientPacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeTripmineGrenadePresentation.receiveRecipient(p);}
}
