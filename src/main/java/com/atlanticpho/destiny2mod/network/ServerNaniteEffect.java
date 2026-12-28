package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A swept server segment, or a replacement snapshot of the target's real stacks. */
public record ServerNaniteEffect(ResourceLocation gun,Vec3 from,Vec3 to,int target,int stacks,long end)
        implements CustomPacketPayload {
    public static final Type<ServerNaniteEffect> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"nanite_effect"));
    public static final StreamCodec<ByteBuf,ServerNaniteEffect> STREAM_CODEC=new StreamCodec<>(){
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        public ServerNaniteEffect decode(ByteBuf b){
            return new ServerNaniteEffect(ResourceLocation.STREAM_CODEC.decode(b),point(b),point(b),b.readInt(),b.readUnsignedByte(),b.readLong());
        }
        public void encode(ByteBuf b,ServerNaniteEffect p){
            ResourceLocation.STREAM_CODEC.encode(b,p.gun);
            b.writeDouble(p.from.x).writeDouble(p.from.y).writeDouble(p.from.z);
            b.writeDouble(p.to.x).writeDouble(p.to.y).writeDouble(p.to.z);
            b.writeInt(p.target).writeByte(p.stacks).writeLong(p.end);
        }
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void publish(ServerPlayer owner,ShotContext shot,Vec3 from,Vec3 to,int target,int stacks,long end){
        var stack=shot.weaponSnapshot();
        var gun=IGun.getIGunOrNull(stack);
        if(gun==null||owner.serverLevel().players().isEmpty())return;
        NetworkHandler.sendToPlayersNear(owner.serverLevel(),to,new ServerNaniteEffect(gun.getGunId(stack),from,to,target,stacks,end));
    }
    public static void handle(ServerNaniteEffect packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativePerkParticles.receive(packet);
    }
}
