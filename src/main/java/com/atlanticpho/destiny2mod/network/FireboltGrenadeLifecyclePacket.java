package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual MC Firebolt Grenade cast/projectile/field association; no original-engine handle is transmitted. */
public record FireboltGrenadeLifecyclePacket(int ownerId,long castIdentity,int phase,long serverTick,long deadline,
        int projectileId,long fieldIdentity,Vec3 position,Vec3 direction,Vec3 normal,float radius,boolean released,
        int targetId,Vec3 targetPoint)
        implements CustomPacketPayload {
    /** Non-child phases have no selected target. A target point is a dated
     * server creation snapshot, never an assertion of a live client position. */
    public FireboltGrenadeLifecyclePacket(int ownerId,long castIdentity,int phase,long serverTick,long deadline,
            int projectileId,long fieldIdentity,Vec3 position,Vec3 direction,Vec3 normal,float radius,boolean released) {
        this(ownerId,castIdentity,phase,serverTick,deadline,projectileId,fieldIdentity,position,direction,normal,radius,released,-1,Vec3.ZERO);
    }
    public static final int BOLTS=5;
    // Preserve the original three launch/removal pairs on the wire.
    public static int launchPhase(int index){return index<4?8+index:15;}
    public static int removalPhase(int index){return index<3?12+index:13+index;}
    public static final long INVENTORY_HASH=2202441959L;
    public static final int CAST=0,RELEASE=1,FIELD=2,CAST_END=3,STOP=4,NATURAL_STOP=5,DETONATE=6,BURST=7;
    public static final Type<FireboltGrenadeLifecyclePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:firebolt_grenade_lifecycle"));
    public static final StreamCodec<ByteBuf,FireboltGrenadeLifecyclePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public FireboltGrenadeLifecyclePacket decode(ByteBuf b) {
            return new FireboltGrenadeLifecyclePacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                    ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                    ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),point(b),point(b),point(b),
                    ByteBufCodecs.FLOAT.decode(b),ByteBufCodecs.BOOL.decode(b),ByteBufCodecs.VAR_INT.decode(b),point(b));
        }
        @Override public void encode(ByteBuf b,FireboltGrenadeLifecyclePacket p) {
            ByteBufCodecs.VAR_INT.encode(b,p.ownerId());ByteBufCodecs.VAR_LONG.encode(b,p.castIdentity());
            ByteBufCodecs.VAR_INT.encode(b,p.phase());ByteBufCodecs.VAR_LONG.encode(b,p.serverTick());
            ByteBufCodecs.VAR_LONG.encode(b,p.deadline());ByteBufCodecs.VAR_INT.encode(b,p.projectileId());
            ByteBufCodecs.VAR_LONG.encode(b,p.fieldIdentity());point(b,p.position());point(b,p.direction());point(b,p.normal());
            ByteBufCodecs.FLOAT.encode(b,p.radius());ByteBufCodecs.BOOL.encode(b,p.released());
            ByteBufCodecs.VAR_INT.encode(b,p.targetId());point(b,p.targetPoint());
        }
        private Vec3 point(ByteBuf b) { return new Vec3(b.readDouble(),b.readDouble(),b.readDouble()); }
        private void point(ByteBuf b,Vec3 p) { b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z); }
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(FireboltGrenadeLifecyclePacket p,IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.render.NativeFireboltGrenadePresentation.receive(p);
    }
}
