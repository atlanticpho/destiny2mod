package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual server facts for one paid Fists owner. Source phase selection remains
 * an explicit MC host bridge; these action values are not native D2 selectors. */
public record NativeFistsHostFactPacket(int ownerId,UUID ownerUuid,long paidIdentity,
    long actionIdentity,long eventSequence,int kind,int mcAction,long actionStart,
    int actionDuration,int remainingSuperTicks,long serverTick,int targetId,UUID targetUuid,Vec3 ownerPosition,
    Vec3 point,Vec3 aim,boolean hasSurfaceNormal,Vec3 surfaceNormal,
    boolean damageAccepted,boolean airborneAtRequest,AABB actualTargetBounds) implements CustomPacketPayload {
    public static final UUID NO_TARGET = new UUID(0, 0);
    public static final int PAID_START=1,ACTION=2,CONTACT=3,STARTUP_IMPACT=4,
        LANDED=5,AFTERSHOCK=6,NATURAL_END=7,HARD_STOP=8,LAUNCHED=9;
    public static final Type<NativeFistsHostFactPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:fists_host_fact_v2"));
    public static final StreamCodec<ByteBuf,NativeFistsHostFactPacket> STREAM_CODEC=new StreamCodec<>(){
        public NativeFistsHostFactPacket decode(ByteBuf b){return new NativeFistsHostFactPacket(b.readInt(),uuid(b),b.readLong(),b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readLong(),b.readInt(),b.readInt(),b.readLong(),b.readInt(),uuid(b),vec(b),vec(b),vec(b),b.readBoolean(),vec(b),b.readBoolean(),b.readBoolean(),bounds(b));}
        public void encode(ByteBuf b,NativeFistsHostFactPacket p){b.writeInt(p.ownerId());uuid(b,p.ownerUuid());b.writeLong(p.paidIdentity());b.writeLong(p.actionIdentity());b.writeLong(p.eventSequence());b.writeInt(p.kind());b.writeInt(p.mcAction());b.writeLong(p.actionStart());b.writeInt(p.actionDuration());b.writeInt(p.remainingSuperTicks());b.writeLong(p.serverTick());b.writeInt(p.targetId());uuid(b,p.targetUuid());vec(b,p.ownerPosition());vec(b,p.point());vec(b,p.aim());b.writeBoolean(p.hasSurfaceNormal());vec(b,p.surfaceNormal());b.writeBoolean(p.damageAccepted());b.writeBoolean(p.airborneAtRequest());bounds(b,p.actualTargetBounds());}
        private AABB bounds(ByteBuf b){if(!b.readBoolean())return null;return new AABB(b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble());}
        private void bounds(ByteBuf b,AABB a){b.writeBoolean(a!=null);if(a!=null){b.writeDouble(a.minX);b.writeDouble(a.minY);b.writeDouble(a.minZ);b.writeDouble(a.maxX);b.writeDouble(a.maxY);b.writeDouble(a.maxZ);}}
        private UUID uuid(ByteBuf b){return new UUID(b.readLong(),b.readLong());}private void uuid(ByteBuf b,UUID v){b.writeLong(v.getMostSignificantBits());b.writeLong(v.getLeastSignificantBits());}
        private Vec3 vec(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}private void vec(ByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
    };
    public NativeFistsHostFactPacket {
        if(ownerId<0||ownerUuid==null||!GuardianActionIdentity.valid(paidIdentity)||!GuardianActionIdentity.valid(actionIdentity)
            ||GuardianActionIdentity.cast(paidIdentity)!=GuardianActionIdentity.cast(actionIdentity)||eventSequence<1||kind<PAID_START||kind>LAUNCHED
            ||remainingSuperTicks<0||remainingSuperTicks>com.atlanticpho.destiny2mod.ability.FistsRules.DURATION||actionStart<0||serverTick<actionStart||actionDuration<0||targetId< -1||targetUuid==null||!finite(ownerPosition)||!finite(point)||!finite(aim)||!finite(surfaceNormal))throw new IllegalArgumentException("Actual paid Fists server fact required");
        if(kind==CONTACT){if(targetId<0||actualTargetBounds==null||!finite(actualTargetBounds))throw new IllegalArgumentException("Actual CONTACT target geometry required");}
        else if(actualTargetBounds!=null)throw new IllegalArgumentException("Only a real CONTACT carries target geometry");
        if(kind==LAUNCHED&&(mcAction!=12||targetId!=-1))throw new IllegalArgumentException("Actual slam launch fact required");
        if(targetId<0&&!targetUuid.equals(NO_TARGET))throw new IllegalArgumentException("Absent target has no entity identity");
        if(hasSurfaceNormal&&surfaceNormal.lengthSqr()==0)throw new IllegalArgumentException("Actual block face normal required");
    }
    private static boolean finite(AABB a){return Double.isFinite(a.minX)&&Double.isFinite(a.minY)&&Double.isFinite(a.minZ)&&Double.isFinite(a.maxX)&&Double.isFinite(a.maxY)&&Double.isFinite(a.maxZ);}
    private static boolean finite(Vec3 v){return v!=null&&Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(NativeFistsHostFactPacket p,IPayloadContext c){c.enqueueWork(()->com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts.receive(p));}
}
