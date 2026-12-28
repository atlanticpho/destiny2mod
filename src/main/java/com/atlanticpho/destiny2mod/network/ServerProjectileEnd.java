package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The final accepted sweep can fit entirely between spawn and despawn.
 * It closes the existing emitter by entity id, without replaying a shot. */
public record ServerProjectileEnd(int entity, ResourceLocation gun, Vec3 from, Vec3 hit)
        implements CustomPacketPayload {
    public static final Type<ServerProjectileEnd> TYPE=new Type<>(
        ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"projectile_end"));
    public static final StreamCodec<ByteBuf,ServerProjectileEnd> CODEC=new StreamCodec<>(){
        private Vec3 point(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
        public ServerProjectileEnd decode(ByteBuf b){
            return new ServerProjectileEnd(b.readInt(),ResourceLocation.STREAM_CODEC.decode(b),point(b),point(b));
        }
        public void encode(ByteBuf b,ServerProjectileEnd e){
            b.writeInt(e.entity);ResourceLocation.STREAM_CODEC.encode(b,e.gun);
            b.writeDouble(e.from.x).writeDouble(e.from.y).writeDouble(e.from.z);
            b.writeDouble(e.hit.x).writeDouble(e.hit.y).writeDouble(e.hit.z);
        }
    };
    @Override public Type<ServerProjectileEnd> type(){return TYPE;}
    public static void handle(ServerProjectileEnd e,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects.finish(e);
    }
}
