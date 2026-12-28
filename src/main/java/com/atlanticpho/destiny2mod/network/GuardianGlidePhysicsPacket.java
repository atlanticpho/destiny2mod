package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Owner-only S2C command already integrated by the server's native glide step.
 * firstCatch describes that command; the client must not apply the catch again. */
public record GuardianGlidePhysicsPacket(long instance,long start,long inventoryHash,double entryY,
        Vec3 velocity,float gravityScale,boolean firstCatch,long serverTick) implements CustomPacketPayload {
    public static final Type<GuardianGlidePhysicsPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_glide_physics"));
    public static final StreamCodec<ByteBuf,GuardianGlidePhysicsPacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public GuardianGlidePhysicsPacket decode(ByteBuf buffer){
            return new GuardianGlidePhysicsPacket(ByteBufCodecs.VAR_LONG.decode(buffer),ByteBufCodecs.VAR_LONG.decode(buffer),
                ByteBufCodecs.VAR_LONG.decode(buffer),buffer.readDouble(),
                new Vec3(buffer.readDouble(),buffer.readDouble(),buffer.readDouble()),buffer.readFloat(),
                buffer.readBoolean(),ByteBufCodecs.VAR_LONG.decode(buffer));
        }
        @Override public void encode(ByteBuf buffer,GuardianGlidePhysicsPacket packet){
            ByteBufCodecs.VAR_LONG.encode(buffer,packet.instance());ByteBufCodecs.VAR_LONG.encode(buffer,packet.start());
            ByteBufCodecs.VAR_LONG.encode(buffer,packet.inventoryHash());buffer.writeDouble(packet.entryY());
            buffer.writeDouble(packet.velocity().x);buffer.writeDouble(packet.velocity().y);buffer.writeDouble(packet.velocity().z);
            buffer.writeFloat(packet.gravityScale());buffer.writeBoolean(packet.firstCatch());ByteBufCodecs.VAR_LONG.encode(buffer,packet.serverTick());
        }
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianGlidePhysicsPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeWarlockGlideClient.receive(packet);
    }
}
