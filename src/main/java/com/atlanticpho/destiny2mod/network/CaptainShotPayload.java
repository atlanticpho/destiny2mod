package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.client.render.enemy.CaptainShotEffects;
import com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Ballistic launch and exact endpoint. A guided Cabal missile may also send a
 * sparse bend with the same shot id and negative flight tick in the actor slot. */
public record CaptainShotPayload(int id,int actor,CaptainRound round,Vec3 position,Vec3 velocity,boolean hit,int surface) implements CustomPacketPayload {
    // Former hit byte: 0 miss, 1 common impact, 2..9 common + surface response.
    public CaptainShotPayload(int id,int actor,CaptainRound round,Vec3 position,Vec3 velocity,boolean hit){
        this(id,actor,round,position,velocity,hit,0);
    }
    public CaptainShotPayload {
        if(hit&&velocity!=null||round==CaptainRound.DETONATION&&!hit||surface<0||surface>8||surface!=0&&(!hit||!round.airborne()||round==CaptainRound.DETONATION))
            throw new IllegalArgumentException("Unexpected Fallen surface");
    }
    public static final Type<CaptainShotPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","captain_shot"));
    public static final StreamCodec<ByteBuf,CaptainShotPayload> CODEC=new StreamCodec<>() {
        public void encode(ByteBuf b,CaptainShotPayload p) {
            b.writeInt(p.id).writeByte(p.round.ordinal()).writeByte(p.hit?1+p.surface:0).writeBoolean(p.velocity!=null);
            b.writeDouble(p.position.x).writeDouble(p.position.y).writeDouble(p.position.z);
            if(p.velocity!=null)b.writeInt(p.actor).writeFloat((float)p.velocity.x).writeFloat((float)p.velocity.y).writeFloat((float)p.velocity.z);
        }
        public CaptainShotPayload decode(ByteBuf b) {
            int id=b.readInt();
            var round=CaptainRound.byId(b.readUnsignedByte());
            int code=b.readUnsignedByte();boolean hit=code!=0,launch=b.readBoolean();
            var at=new Vec3(b.readDouble(),b.readDouble(),b.readDouble());
            int actor=launch?b.readInt():0;
            var velocity=launch?new Vec3(b.readFloat(),b.readFloat(),b.readFloat()):null;
            if(!Double.isFinite(at.lengthSqr())||(launch&&!Double.isFinite(velocity.lengthSqr())))
                throw new IllegalArgumentException("Invalid shot");
            return new CaptainShotPayload(id,actor,round,at,velocity,hit,hit?code-1:0);
        }
    };
    @Override public Type<CaptainShotPayload> type(){return TYPE;}
    public static void handle(CaptainShotPayload packet,IPayloadContext context) {
        CaptainShotEffects.accept(packet);
    }
}
