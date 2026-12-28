package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Authoritative placed construct state. No client-invented HP or placement. */
public record BarricadeLifecyclePacket(int ownerId,long castIdentity,long inventoryHash,int barrierId,int kind,
        long serverTick,long birthTick,long deadline,Vec3 position,Vec3 normal,float health,float maxHealth,float width,float height)
        implements CustomPacketPayload {
    public static final int PLACED=0,HURT=1,TERMINAL=2;
    public static final Type<BarricadeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:barricade_lifecycle"));
    public static final StreamCodec<ByteBuf,BarricadeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public BarricadeLifecyclePacket decode(ByteBuf b){return new BarricadeLifecyclePacket(b.readInt(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),
            b.readLong(),b.readLong(),b.readLong(),point(b),point(b),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat());}
        @Override public void encode(ByteBuf b,BarricadeLifecyclePacket p){b.writeInt(p.ownerId());b.writeLong(p.castIdentity());b.writeLong(p.inventoryHash());b.writeInt(p.barrierId());b.writeInt(p.kind());
            b.writeLong(p.serverTick());b.writeLong(p.birthTick());b.writeLong(p.deadline());point(b,p.position());point(b,p.normal());b.writeFloat(p.health());b.writeFloat(p.maxHealth());b.writeFloat(p.width());b.writeFloat(p.height());}
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        private void point(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(BarricadeLifecyclePacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeBarricadePresentation.receive(
            new com.atlanticpho.destiny2mod.client.render.NativeBarricadePresentation.Event(p.ownerId(),p.castIdentity(),p.inventoryHash(),p.barrierId(),p.kind(),
                p.serverTick(),p.birthTick(),p.deadline(),p.position(),p.normal(),p.health(),p.maxHealth(),p.width(),p.height()));}
}
