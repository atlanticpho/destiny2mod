package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Authoritative contact, one per pellet or accepted hitscan trace. In-flight visibility is independent. */
public record ServerPelletImpact(ResourceLocation gun,Vec3 point,int surface,int variant) implements CustomPacketPayload {
    public static final Type<ServerPelletImpact> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"pellet_impact"));
    public static final StreamCodec<ByteBuf,ServerPelletImpact> CODEC=new StreamCodec<>(){
        public ServerPelletImpact decode(ByteBuf b){
            return new ServerPelletImpact(ResourceLocation.STREAM_CODEC.decode(b),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
                    b.readUnsignedByte(),b.readUnsignedByte());
        }
        public void encode(ByteBuf b,ServerPelletImpact p){
            ResourceLocation.STREAM_CODEC.encode(b,p.gun);
            b.writeDouble(p.point.x).writeDouble(p.point.y).writeDouble(p.point.z).writeByte(p.surface).writeByte(p.variant);
        }
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ServerPelletImpact packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativePerkParticles.receive(packet);
    }
}
