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

/** The actual delayed impact point can follow a target after the volley has ended. */
public record ServerAreaEffect(ResourceLocation gun,Vec3 point,float radius,int ticks) implements CustomPacketPayload {
    public static final Type<ServerAreaEffect> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"weapon_area_effect"));
    public static final StreamCodec<ByteBuf,ServerAreaEffect> STREAM_CODEC=new StreamCodec<>(){
        public ServerAreaEffect decode(ByteBuf b){
            return new ServerAreaEffect(ResourceLocation.STREAM_CODEC.decode(b),
                new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat(),b.readInt());
        }
        public void encode(ByteBuf b,ServerAreaEffect p){
            ResourceLocation.STREAM_CODEC.encode(b,p.gun);
            b.writeDouble(p.point.x).writeDouble(p.point.y).writeDouble(p.point.z).writeFloat(p.radius).writeInt(p.ticks);
        }
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void publish(ServerPlayer owner,ItemStack stack,Vec3 point,float radius,int ticks){
        var gun=IGun.getIGunOrNull(stack);
        if(gun!=null)NetworkHandler.sendToPlayersNear(owner.serverLevel(),point,new ServerAreaEffect(gun.getGunId(stack),point,radius,ticks));
    }
    public static void handle(ServerAreaEffect packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeAreaEffect.receive(packet);
    }
}
