package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual MC Incendiary Grenade cast/projectile/field association; no original-engine handle is transmitted. */
public record IncendiaryGrenadeLifecyclePacket(int ownerId,long castIdentity,int phase,long serverTick,long deadline,
        int projectileId,long fieldIdentity,Vec3 position,Vec3 direction,Vec3 normal,float radius,boolean released,int fuseTicks)
        implements CustomPacketPayload {
    public static final long INVENTORY_HASH=2581086849L;
    public static final int CAST=0,RELEASE=1,FIELD=2,CAST_END=3,STOP=4,NATURAL_STOP=5,DETONATE=6,BURST=7;
    public static final Type<IncendiaryGrenadeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:incendiary_grenade_lifecycle"));
    public static final StreamCodec<ByteBuf,IncendiaryGrenadeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public IncendiaryGrenadeLifecyclePacket decode(ByteBuf b) {
            return new IncendiaryGrenadeLifecyclePacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                    ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                    ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),point(b),point(b),point(b),
                    ByteBufCodecs.FLOAT.decode(b),ByteBufCodecs.BOOL.decode(b),ByteBufCodecs.VAR_INT.decode(b));
        }
        @Override public void encode(ByteBuf b,IncendiaryGrenadeLifecyclePacket p) {
            ByteBufCodecs.VAR_INT.encode(b,p.ownerId());ByteBufCodecs.VAR_LONG.encode(b,p.castIdentity());
            ByteBufCodecs.VAR_INT.encode(b,p.phase());ByteBufCodecs.VAR_LONG.encode(b,p.serverTick());
            ByteBufCodecs.VAR_LONG.encode(b,p.deadline());ByteBufCodecs.VAR_INT.encode(b,p.projectileId());
            ByteBufCodecs.VAR_LONG.encode(b,p.fieldIdentity());point(b,p.position());point(b,p.direction());point(b,p.normal());
            ByteBufCodecs.FLOAT.encode(b,p.radius());ByteBufCodecs.BOOL.encode(b,p.released());ByteBufCodecs.VAR_INT.encode(b,p.fuseTicks());
        }
        private Vec3 point(ByteBuf b) { return new Vec3(b.readDouble(),b.readDouble(),b.readDouble()); }
        private void point(ByteBuf b,Vec3 p) { b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z); }
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(IncendiaryGrenadeLifecyclePacket p,IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.render.NativeIncendiaryGrenadePresentation.receive(p);
    }
}
